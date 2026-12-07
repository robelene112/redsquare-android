package nl.davidengelen.redsquare.registry

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import nl.davidengelen.redsquare.saito.*

internal val LocalRegistryAuthority = staticCompositionLocalOf { SaitoRegistry.REGISTRAR }
internal enum class IdentityNameOrigin { GENERATED, REGISTRAR, SELECTED_NODE, DIRECTORY }
internal data class RegisteredIdentityLabel(val name: String, val saveError: Boolean = false,
    val origin: IdentityNameOrigin = IdentityNameOrigin.REGISTRAR,
    val cached: Boolean = false, val checkedAt: Long? = null, val browserSnapshot: Boolean = false)
private val LocalIdentities = staticCompositionLocalOf<RegisteredIdentities?> { null }
/** The signed ownership cache is current for one day after the selected backend confirmed it. */
internal const val REGISTERED_NAME_FRESHNESS_MILLIS = 24 * 60 * 60 * 1000L

internal fun registeredNameIsCurrent(saved: RegisteredNameStore.Saved, backend: SaitoBackend, nowMillis: Long): Boolean =
    saved.backend == backend && saved.checkedAt <= nowMillis &&
        nowMillis - saved.checkedAt <= REGISTERED_NAME_FRESHNESS_MILLIS

/** One wallet/backend scope shares labels across navigation and batches visible authors. */
@Composable
internal fun RegisteredIdentityScope(wallet: SaitoWallet?, endpoint: String, backend: SaitoBackend,
    directoryEndpoint: String? = null, ownedBrowserCacheFixture: Boolean = false, content: @Composable () -> Unit) {
    val context = LocalContext.current.applicationContext
    val registrar = LocalRegistryAuthority.current
    val scope = rememberCoroutineScope()
    val identities = remember(wallet, endpoint, backend, registrar, directoryEndpoint, ownedBrowserCacheFixture) {
        val lifetime = CoroutineScope(scope.coroutineContext + SupervisorJob(scope.coroutineContext[Job]))
        RegisteredIdentities(context, wallet, endpoint, backend, registrar, lifetime, directoryEndpoint,
            endpoint == SaitoBackend.OFFICIAL.peerUrl || ownedBrowserCacheFixture)
    }
    DisposableEffect(identities) { onDispose { identities.close() } }
    LaunchedEffect(identities) { identities.discover() }
    CompositionLocalProvider(LocalIdentities provides identities, content = content)
}

/** Anonymous labels render immediately; cache and signed discovery never gate content. */
@Composable
internal fun registeredIdentity(publicKey: String, observe: Boolean = true): RegisteredIdentityLabel {
    val identities = requireNotNull(LocalIdentities.current)
    if (observe) ObserveRegisteredIdentity(identities, publicKey)
    return remember(identities, publicKey) {
        val anonymous = RegisteredIdentityLabel("Anon-${publicKey.take(6)}", origin = IdentityNameOrigin.GENERATED)
        derivedStateOf(structuralEqualityPolicy()) {
            identities.labels[publicKey] ?: identities.directoryLabels[publicKey] ?: anonymous
        }
    }.value
}

@Composable
internal fun ObserveRegisteredIdentity(publicKey: String) {
    ObserveRegisteredIdentity(requireNotNull(LocalIdentities.current), publicKey)
}

@Composable
private fun ObserveRegisteredIdentity(identities: RegisteredIdentities, publicKey: String) {
    DisposableEffect(identities, publicKey) {
        identities.retain(publicKey)
        onDispose { identities.release(publicKey) }
    }
}

/** Searches known display labels without adding new directory requests. */
@Composable
internal fun knownRegisteredIdentities(publicKeys: Set<String>): Map<String, RegisteredIdentityLabel> {
    val identities = requireNotNull(LocalIdentities.current)
    LaunchedEffect(identities, publicKeys) { identities.loadCached(publicKeys) }
    return identities.directoryLabels.toMap() + identities.labels.toMap()
}

private class RegisteredIdentities(
    private val context: Context,
    private val wallet: SaitoWallet?,
    private val endpoint: String,
    private val backend: SaitoBackend,
    private val registrar: String,
    private val scope: CoroutineScope,
    private val directoryEndpoint: String?,
    selectedBrowserSnapshot: Boolean,
) {
    val labels = mutableStateMapOf<String, RegisteredIdentityLabel>()
    val directoryLabels = mutableStateMapOf<String, RegisteredIdentityLabel>()
    private val inFlight = mutableSetOf<String>()
    private val directoryInFlight = mutableSetOf<String>()
    private val visible = mutableMapOf<String, Int>()
    private val directoryRetry = VisibleNameRetry(scope, { it in visible && it !in labels }, ::requestDirectory)
    private val selectedRetry = VisibleNameRetry(scope, { it in visible && it !in labels }, ::request)
    private val selectedBrowserCache = if (selectedBrowserSnapshot) RegistryBrowserCache() else null
    private val directoryBrowserCache = if (directoryEndpoint == SaitoBackend.OFFICIAL.peerUrl) {
        selectedBrowserCache?.takeIf { endpoint == directoryEndpoint } ?: RegistryBrowserCache()
    } else null
    private val displayStores = buildMap {
        wallet?.publicKey?.let { owner ->
            put(IdentityNameOrigin.SELECTED_NODE, DirectoryNameStore(context, owner, backend, registrar,
                endpoint, IdentityNameOrigin.SELECTED_NODE))
            directoryEndpoint?.let { provider ->
                put(IdentityNameOrigin.DIRECTORY, DirectoryNameStore(context, owner, backend, registrar,
                    provider, IdentityNameOrigin.DIRECTORY))
            }
        }
    }
    private val proofInFlight = mutableSetOf<String>()
    private val proofLimit = Semaphore(4)


    fun close() { scope.cancel(); selectedRetry.close(); directoryRetry.close() }

    fun retain(publicKey: String) {
        val existing = visible[publicKey]
        if (existing != null) {
            visible[publicKey] = existing + 1
            // Another visible row shares this author's lookup and retry. A
            // failed proof save remains eligible for an immediate fresh read.
            if (labels[publicKey]?.saveError == true) request(publicKey)
            return
        }
        if (!SaitoWallet.isPublicKey(publicKey)) return
        visible[publicKey] = 1
        request(publicKey)
    }

    fun release(publicKey: String) {
        val remaining = (visible[publicKey] ?: 1) - 1
        if (remaining > 0) visible[publicKey] = remaining
        else {
            visible.remove(publicKey)
            directoryRetry.release(publicKey)
            selectedRetry.release(publicKey)
        }
    }

    private fun requestDirectory(publicKey: String) {
        if (wallet != null && directoryEndpoint != null && publicKey !in labels &&
            directoryInFlight.add(publicKey)) directoryRetry.enqueue(publicKey)
    }

    suspend fun loadCached(publicKeys: Set<String>) {
        val missing = publicKeys.filter { it !in labels }
        val saved = withContext(Dispatchers.IO) {
            missing.mapNotNull { key ->
                try {
                    cache(key).load()?.takeIf { registeredNameIsCurrent(it, backend, System.currentTimeMillis()) }
                        ?.name?.identifier?.let { key to RegisteredIdentityLabel(it) }
                }
                catch (cancelled: CancellationException) { throw cancelled }
                catch (_: Exception) { null }
            }
        }
        // A visible row can have obtained a newer proof while disk validation was suspended.
        saved.forEach { (key, label) -> if (key !in labels) labels[key] = label }
    }

    // Called only for a key validated at its first retain.
    private fun request(publicKey: String) {
        // A newly mounted view can retry a failed save. Other repeated rows share one result.
        if (labels[publicKey]?.saveError == false || !inFlight.add(publicKey)) return
        scope.launch {
            val cached = try {
                withContext(Dispatchers.IO) {
                    cache(publicKey).load()?.takeIf { registeredNameIsCurrent(it, backend, System.currentTimeMillis()) }
                        ?.name?.identifier
                }
            }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { null }
            if (cached != null) {
                labels[publicKey] = RegisteredIdentityLabel(cached)
                inFlight.remove(publicKey)
            } else {
                if (!directoryRetry.isScheduled(publicKey)) requestDirectory(publicKey)
                if (wallet != null) selectedRetry.enqueue(publicKey) else inFlight.remove(publicKey)
            }
        }
    }

    suspend fun discover() = coroutineScope {
        for (store in displayStores.values) {
            try {
                val saved = withContext(Dispatchers.IO) { store.load() }
                saved.forEach { showDirectoryLabel(it, cached = true) }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { /* One unavailable display cache cannot hide the other provider's names. */ }
        }
        if (directoryEndpoint != null) launch { discoverDirectory() }
        discoverSelected()
    }

    private fun acceptsDirectoryLabel(saved: DirectoryNameStore.Saved): Boolean {
        val previous = directoryLabels[saved.key] ?: return true
        return if (previous.browserSnapshot != saved.browserSnapshot || previous.origin == saved.origin) {
            shouldReplaceDisplayLabel(saved.browserSnapshot, saved.checkedAt, previous.browserSnapshot,
                previous.checkedAt ?: 0)
        } else saved.origin == IdentityNameOrigin.DIRECTORY
    }

    private fun showDirectoryLabel(saved: DirectoryNameStore.Saved, cached: Boolean) {
        if (!acceptsDirectoryLabel(saved)) return
        directoryLabels[saved.key] = RegisteredIdentityLabel(saved.name, origin = saved.origin,
            cached = cached, checkedAt = saved.checkedAt, browserSnapshot = saved.browserSnapshot)
        while (directoryLabels.size > DirectoryNameStore.LIMIT) {
            val discard = directoryLabels.keys.firstOrNull { it !in visible } ?: directoryLabels.keys.first()
            directoryLabels.remove(discard)
        }
    }

    private suspend fun receiveDirectoryLabels(names: Map<String, String>, origin: IdentityNameOrigin,
        checkedAt: Long = System.currentTimeMillis(), browserSnapshot: Boolean = false,
        cached: Boolean = false) = withContext(Dispatchers.Main.immediate) {
        val saved = names.map { (key, name) -> DirectoryNameStore.Saved(key, name, origin, checkedAt, browserSnapshot) }
        if (saved.isEmpty()) return@withContext
        // A browser snapshot supplies a label only. Targeted results can start a separate registrar check.
        if (origin == IdentityNameOrigin.SELECTED_NODE && !browserSnapshot) {
            saved.forEach { verifyHint(it.key, it.name) }
        }
        try { withContext(Dispatchers.IO) {
            val commitJob = currentCoroutineContext().job
            synchronized(SaitoLocalState.lock) {
                commitJob.ensureActive()
                displayStores.getValue(origin).save(saved)
            }
        } }
        catch (cancelled: CancellationException) { throw cancelled }
        catch (_: Exception) { /* The reported label remains useful even when its disposable cache cannot be written. */ }
        saved.forEach { showDirectoryLabel(it, cached) }
    }

    private suspend fun receiveBrowserLabels(labels: RegistryBrowserLabels, origin: IdentityNameOrigin) =
        receiveDirectoryLabels(labels.names, origin, labels.checkedAt,
            browserSnapshot = true, cached = labels.retainedAfterFailure)

    private suspend fun discoverDirectory() = directoryRetry.discover(directoryInFlight,
        { it in visible && it !in labels }) { keys ->
        withContext(Dispatchers.IO) {
            // A disposable read-only peer identity is separate from the user's account wallet.
            SaitoPeer(SaitoWallet.create(), requireNotNull(directoryEndpoint)).use { peer ->
                RegistryLookup(peer, registrar).authorHints(keys, directoryBrowserCache,
                    onBrowser = { receiveBrowserLabels(it, IdentityNameOrigin.DIRECTORY) },
                    onLive = { receiveDirectoryLabels(it, IdentityNameOrigin.DIRECTORY) })
            }
        }
    }

    private suspend fun discoverSelected() = selectedRetry.discover(inFlight,
        { it in visible && labels[it]?.saveError != false }) { keys ->
        // Separate leases share the authenticated socket. A failed map can only cancel its own callbacks.
        SaitoPeer(requireNotNull(wallet), endpoint).use { peer ->
            withContext(Dispatchers.IO) {
                RegistryLookup(peer, registrar).authorHints(keys, selectedBrowserCache,
                    onBrowser = { receiveBrowserLabels(it, IdentityNameOrigin.SELECTED_NODE) },
                    onLive = { receiveDirectoryLabels(it, IdentityNameOrigin.SELECTED_NODE) })
            }
        }
    }

    private fun verifyHint(publicKey: String, name: String) {
        if (!proofInFlight.add(publicKey)) return
        scope.launch(Dispatchers.IO, start = CoroutineStart.UNDISPATCHED) {
            try {
                proofLimit.withPermit {
                    if (!withContext(Dispatchers.Main.immediate) {
                        publicKey in visible && labels[publicKey]?.saveError != false
                    }) return@withPermit
                    val record = SaitoPeer(requireNotNull(wallet), endpoint).use {
                        RegistryLookup(it, registrar).namecheck(name)
                    } ?: return@withPermit
                    require(record.publicKey == publicKey && record.active)
                    val commitJob = currentCoroutineContext().job
                    val saveError = try {
                        synchronized(SaitoLocalState.lock) {
                            commitJob.ensureActive()
                            cache(publicKey).save(record, backend)
                        }
                        false
                    }
                    catch (cancelled: CancellationException) { throw cancelled }
                    catch (_: Exception) { true }
                    withContext(Dispatchers.Main) {
                        labels[publicKey] = RegisteredIdentityLabel(record.identifier, saveError)
                    }
                }
            } catch (_: TimeoutCancellationException) { currentCoroutineContext().ensureActive() }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { /* Display labels do not become ownership evidence after a failed proof. */ }
            finally { withContext(NonCancellable + Dispatchers.Main) {
                proofInFlight.remove(publicKey)
            } }
        }
    }

    private fun cache(publicKey: String) = RegisteredNameStore(context, publicKey, registrar)
}

/** Both read-only lookup sources share bounded backoff; only retained rows keep retries alive. */
private class VisibleNameRetry(private val scope: CoroutineScope, private val needed: (String) -> Boolean,
    private val request: (String) -> Unit) {
    private val jobs = mutableMapOf<String, Job>()
    private val failures = mutableMapOf<String, Int>()
    private val singletonRetryKeys = mutableSetOf<String>()
    private val batches = Channel<String>(Channel.UNLIMITED)
    private val singles = Channel<String>(Channel.UNLIMITED)

    fun enqueue(key: String) {
        val queue = if (key in singletonRetryKeys) singles else batches
        queue.trySend(key)
    }

    fun close() { batches.close(); singles.close() }

    fun isScheduled(key: String): Boolean = key in jobs

    fun release(key: String) {
        jobs.remove(key)?.cancel()
        failures.remove(key)
        singletonRetryKeys.remove(key)
    }

    suspend fun discover(inFlight: MutableSet<String>, shouldRead: (String) -> Boolean,
        fetch: suspend (List<String>) -> Unit) = coroutineScope {
        suspend fun read(keys: List<String>) {
            val (visibleKeys, dropped) = keys.partition(shouldRead)
            dropped.forEach { inFlight.remove(it) }
            if (visibleKeys.isEmpty()) return
            var successful = false
            var isolateBatch = false
            try {
                fetch(visibleKeys)
                successful = true
            } catch (_: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                isolateBatch = true
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: SaitoNameDirectory.BatchError) { isolateBatch = true }
            catch (_: Exception) { /* An unavailable peer never changes author identity or ownership. */ }
            finally {
                visibleKeys.forEach { inFlight.remove(it) }
                afterRead(visibleKeys, successful, isolateBatch)
            }
        }
        // Bound fallback requests without delaying fresh authors behind missing callbacks.
        repeat(4) { launch { for (key in singles) read(listOf(key)) } }
        for (first in batches) {
            val keys = mutableListOf(first)
            delay(20)
            while (keys.size < 50) keys += batches.tryReceive().getOrNull() ?: break
            read(keys)
        }
    }

    private fun afterRead(keys: Collection<String>, successful: Boolean, isolateBatch: Boolean) {
        keys.forEach { key ->
            if (!needed(key) || !scope.isActive) { release(key); return@forEach }
            jobs.remove(key)?.cancel()
            if (isolateBatch && keys.size > 1) singletonRetryKeys.add(key)
            if (successful) singletonRetryKeys.remove(key)
            val pause = if (successful) { failures.remove(key); 5 * 60_000L }
                else {
                    val attempt = ((failures[key] ?: 0) + 1).coerceAtMost(7)
                    failures[key] = attempt
                    (1_000L shl (attempt - 1)).coerceAtMost(60_000L)
                }
            jobs[key] = scope.launch {
                delay(pause)
                jobs.remove(key)
                if (needed(key)) request(key)
            }
        }
    }
}
