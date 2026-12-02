package nl.davidengelen.redsquare.feed

import nl.davidengelen.redsquare.registry.LocalRegistryAuthority
import nl.davidengelen.redsquare.moderation.LocalPersonalControls
import nl.davidengelen.redsquare.moderation.PersonalControlsStatus
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.lifecycle.ViewModelProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Icon
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import nl.davidengelen.redsquare.ui.ReadingHeader
import nl.davidengelen.redsquare.ui.rememberReadingHeaderState
import nl.davidengelen.redsquare.ui.readingNavigation
import nl.davidengelen.redsquare.ui.refreshAction
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import nl.davidengelen.redsquare.notifications.SocialPush
import nl.davidengelen.redsquare.notifications.NotificationRoutes
import nl.davidengelen.redsquare.ui.InlineStatus
import nl.davidengelen.redsquare.ui.StatusTone
import nl.davidengelen.redsquare.ui.rememberReadingAnchorModifier
import nl.davidengelen.redsquare.ui.ModuleNavigation
import nl.davidengelen.redsquare.ui.AppSpacing
import nl.davidengelen.redsquare.ui.SingleOwnerReveal
import nl.davidengelen.redsquare.ui.PrimaryDestination
import nl.davidengelen.redsquare.R
import nl.davidengelen.redsquare.saito.*
import java.util.UUID

private enum class FeedOverlay { QUEUE, AUTHOR_CHANGES, COMPOSER }

private data class ManualFeedRefresh(val generation: Int, val topPost: String?)

private data class FeedArchiveRead(
    val wallet: SaitoWallet?,
    val cacheReady: Boolean,
    val refresh: Int,
    val internet: InternetStatus,
    val followingView: Boolean,
    val followingReady: Boolean,
    val followingAccounts: Set<String>,
)

@Composable
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
internal fun FeedScreen(wallet: SaitoWallet?, walletUnavailable: Boolean, endpoint: String, backend: SaitoBackend,
    lifecycle: Lifecycle, modifier: Modifier, canReportDrawn: Boolean,
    notificationRoutes: NotificationRoutes? = null, allowPushRoute: Boolean = true,
    initialProtectedInvitation: String? = null, onProtectedInvitationConsumed: () -> Unit = {},
    externalReturnDepth: Int? = null, onExternalBack: () -> Unit = {}, onExternalNavigate: () -> Unit = {},
    chrome: @Composable (home: Boolean, compactWriting: Boolean, inlineCall: Boolean) -> Unit = { _, _, _ -> },
    inlineWritingCall: @Composable () -> Unit = {},
    onWalletMetadata: suspend (SaitoWallet, SaitoWallet) -> Unit,
    onDrawn: () -> Unit) {
    val activity = requireNotNull(LocalActivity.current) as ComponentActivity
    val context = activity.applicationContext
    val scope = rememberCoroutineScope()
    val avatars = LocalProfileAvatars.current
    val personal = LocalPersonalControls.current
    val social = remember(wallet, backend, endpoint) { wallet?.let { SocialState(context, it, backend, endpoint, scope) } }
    val quotes = remember(wallet, backend, endpoint) { QuoteState(context, wallet, backend, endpoint, scope) }
    val following = remember(wallet?.publicKey) { wallet?.let { FollowingState(context, it.publicKey, scope) } }
    LaunchedEffect(following) { following?.load() }
    var followingView by rememberSaveable { mutableStateOf(false) }
    val followingOwner = if (followingView) wallet?.publicKey else null
    val cache = remember(backend, followingOwner) { AndroidFeedCache(context, backend, followingOwner = followingOwner) }
    val archivePolicy = remember(wallet?.publicKey, endpoint) { ArchiveReadPolicy() }
    val archiveContinuations = remember(wallet?.publicKey, endpoint, followingView) {
        mutableMapOf<String, Pair<com.google.gson.JsonObject, ArchiveReadCursor>>()
    }
    val revisions = remember(backend) { AndroidPostRevisions(context, backend) }
    val connection = remember { AndroidInternetStatus(context) }
    DisposableEffect(connection) { onDispose { connection.close() } }
    val observedInternet by connection.state.collectAsState()
    // A controlled loopback peer does not depend on the emulator's public internet.
    val internet = if (endpoint.startsWith("ws://127.0.0.1:")) InternetStatus(true, true, 0) else observedInternet
    var posts by remember(cache) { mutableStateOf<List<FeedPost>>(emptyList()) }
    var cacheReady by remember(cache) { mutableStateOf(false) }
    var cacheWarning by remember(cache) { mutableStateOf(false) }
    var loading by remember(cache) { mutableStateOf(true) }
    var failed by remember(cache) { mutableStateOf(false) }
    var followingPartial by remember(cache) { mutableStateOf(false) }
    var unreadablePage by remember { mutableStateOf(false) }
    var recovered by remember { mutableStateOf(false) }
    var hadOutage by rememberSaveable { mutableStateOf(false) }
    var refresh by remember { mutableIntStateOf(0) }
    var manualPull by remember(cache, wallet?.publicKey, endpoint) { mutableStateOf<ManualFeedRefresh?>(null) }
    val pullRefreshing = manualPull != null
    fun restartFeedRead() {
        manualPull = null
        refresh++
    }
    var pullRefreshSucceeded by remember(cache, wallet?.publicKey, endpoint) { mutableStateOf(false) }
    var composing by rememberSaveable { mutableStateOf(false) }
    // The feed owns this visit even if the animated editor body is remounted.
    val newPostEditor = if (composing) rememberSaveable { UUID.randomUUID().toString() } else null
    var reviewingQueue by rememberSaveable { mutableStateOf(false) }
    var reviewingChanges by rememberSaveable { mutableStateOf(false) }
    var reviewingChat by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(initialProtectedInvitation) {
        if (initialProtectedInvitation != null) reviewingChat = true
    }
    // Wallet loading is transient. Keep the bound reference until identity can be checked.
    var chatAlertUri by rememberSaveable { mutableStateOf<String?>(null) }
    val restoredChatAlert = nl.davidengelen.redsquare.chat.ChatAlertReference.parse(chatAlertUri?.let(android.net.Uri::parse))
    val chatAlert = restoredChatAlert?.takeIf { it.owner == wallet?.publicKey && it.backend == backend }
    var chatAlertGeneration by rememberSaveable { mutableLongStateOf(0L) }
    var fileAlertUri by rememberSaveable { mutableStateOf<String?>(null) }
    val fileAlert = nl.davidengelen.redsquare.fileshare.FileTransferReference.parse(fileAlertUri?.let(android.net.Uri::parse))
        ?.takeIf { it.owner == wallet?.publicKey && it.backend == backend }
    // The module owns this route while the conversation layout is detached.
    val chatSelection = nl.davidengelen.redsquare.chat.rememberChatSelection(wallet?.publicKey, backend,
        fileAlert?.contact ?: chatAlert?.privateContact, chatAlert?.groupId, chatAlertGeneration)
    LaunchedEffect(wallet?.publicKey, backend, fileAlertUri) {
        if (wallet != null && fileAlertUri != null && fileAlert == null) fileAlertUri = null
    }
    LaunchedEffect(wallet?.publicKey, backend, chatAlertUri) {
        if (wallet != null && chatAlertUri != null && chatAlert == null) chatAlertUri = null
    }
    val navigationMemory = remember(activity, wallet?.publicKey, backend) {
        ViewModelProvider(activity)["browse:${wallet?.publicKey.orEmpty()}:${backend.id}", FeedNavigationMemory::class.java]
    }
    val navigation = navigationMemory.destinations
    var queueWarning by remember { mutableStateOf(false) }
    LaunchedEffect(wallet, backend, endpoint) {
        if (wallet == null) return@LaunchedEffect
        try { withContext(Dispatchers.IO) { PostQueueScheduling.enqueue(context, wallet.publicKey, backend, endpoint)
            nl.davidengelen.redsquare.chat.ChatQueueScheduling.enqueue(context,wallet,backend,endpoint) } }
        catch (cancelled: CancellationException) { throw cancelled }
        catch (_: Exception) { queueWarning = true }
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (currentCoroutineContext().isActive) {
                queueWarning = try {
                    withContext(Dispatchers.IO) { resumeQueuedPosts(context, wallet, backend, endpoint)
                        nl.davidengelen.redsquare.chat.resumeQueuedChats(context,wallet,backend,endpoint) }
                    false
                } catch (cancelled: CancellationException) { throw cancelled }
                catch (_: Exception) { true }
                delay(5_000)
            }
        }
    }
    fun openProfile(author: String) {
        if (author !in navigationMemory.visitedProfiles) {
            if (navigationMemory.visitedProfiles.size == 1000) navigationMemory.visitedProfiles.removeAt(0)
            navigationMemory.visitedProfiles.add(author)
        }
        if ((navigation.lastOrNull() as? BrowseDestination.Profile)?.author != author) {
            navigation.add(BrowseDestination.Profile(author))
        }
    }
    fun back() {
        if (navigation.isNotEmpty()) navigation.removeAt(navigation.lastIndex)
        if (externalReturnDepth != null && navigation.size <= externalReturnDepth) onExternalBack()
    }
    fun abandonSpaceReturn() {
        val depth = externalReturnDepth ?: return
        while (navigation.size > depth) navigation.removeAt(navigation.lastIndex)
        onExternalNavigate()
    }
    val authorActions = remember(wallet?.publicKey, navigation) {
        wallet?.let { current -> PostAuthorActions(current.publicKey) { post, kind ->
            if (post.author == current.publicKey) navigation.add(BrowseDestination.Author(post, kind))
        } }
    }
    val position = rememberLazyListState()
    var readingEndSpace by rememberSaveable(wallet?.publicKey, backend, followingOwner) { mutableIntStateOf(0) }
    val baseEndPaddingPx by rememberUpdatedState(with(LocalDensity.current) { 88.dp.roundToPx() })
    LaunchedEffect(position, cache) {
        snapshotFlow { position.layoutInfo }.collect { layout ->
            // Once the end is outside the viewport, removing its spare space cannot
            // clamp the reader. Keep it while the short cached ending is visible.
            if (readingEndSpace > 0 && layout.visibleItemsInfo.lastOrNull()?.index?.let {
                    it < layout.totalItemsCount - 1
                } == true) readingEndSpace = 0
        }
    }
    val formNavigation = requireNotNull(LocalPostNavigation.current)
    val navigationNotice = remember { SnackbarHostState() }
    var submittedPosts by remember(wallet?.publicKey, backend) { mutableIntStateOf(0) }
    var announcedPosts by remember(wallet?.publicKey, backend) { mutableIntStateOf(0) }
    val submittedMessage = stringResource(R.string.post_submitted_notice)
    val navigationFailureMessage = stringResource(R.string.navigation_save_failed)
    val keyboardVisible = nl.davidengelen.redsquare.ui.keyboardOccupiesWindow()
    LaunchedEffect(submittedPosts, keyboardVisible) {
        if (submittedPosts > announcedPosts && !keyboardVisible) {
            announcedPosts = submittedPosts
            navigationNotice.showSnackbar(submittedMessage)
        }
    }
    LaunchedEffect(keyboardVisible) {
        if (keyboardVisible) navigationNotice.currentSnackbarData?.dismiss()
    }
    val registrar = LocalRegistryAuthority.current
    val pendingTap by notificationRoutes?.pending?.collectAsState() ?: remember { mutableStateOf<android.os.Bundle?>(null) }
    var tapRetry by remember { mutableIntStateOf(0) }
    var tapFailed by remember(pendingTap) { mutableStateOf(false) }
    LaunchedEffect(pendingTap, wallet?.publicKey, personal?.ready, personal?.saving, allowPushRoute,
        formNavigation.saveCurrent, registrar, tapRetry) {
        val delivery = pendingTap ?: return@LaunchedEffect
        val routes = notificationRoutes ?: return@LaunchedEffect
        val currentWallet = wallet ?: return@LaunchedEffect
        if (!allowPushRoute || personal?.ready != true || personal.saving) return@LaunchedEffect
        val fileReference = NotificationRoutes.fileReference(delivery)
        if (fileReference != null) {
            tapFailed = false
            try {
                formNavigation.awaitSettled()
                val opened = formNavigation.navigate {
                    val permitted = withContext(Dispatchers.IO) { fileReference.canOpen(context) }
                    if (!permitted || !routes.current(delivery) || !allowPushRoute || personal.saving) false
                    else {
                        abandonSpaceReturn()
                        composing = false; reviewingQueue = false; reviewingChanges = false
                        chatAlertUri = null; fileAlertUri = fileReference.uri().toString()
                        chatAlertGeneration = delivery.getLong("generation")
                        reviewingChat = true; routes.consume(delivery); true
                    }
                }
                tapFailed = !opened
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { tapFailed = true }
            return@LaunchedEffect
        }
        val chatReference = NotificationRoutes.chatReference(delivery)
        if (chatReference != null) {
            tapFailed = false
            try {
                if (chatReference.owner != currentWallet.publicKey || chatReference.backend != backend) {
                    chatRouteObservation("binding refused")
                    tapFailed = true
                    return@LaunchedEffect
                }
                // A restarted effect can arrive before the cancelled attempt's finally releases navigation.
                formNavigation.awaitSettled()
                currentCoroutineContext().ensureActive()
                if (!routes.current(delivery)) return@LaunchedEffect
                chatRouteObservation("entry busy=" + formNavigation.transitioning +
                    " saver=" + (formNavigation.saveCurrent?.javaClass?.name ?: "none") +
                    " guarded=" + (formNavigation.guardedCurrent != null))
                val opened = formNavigation.navigate {
                    val permitted = withContext(Dispatchers.IO) { chatReference.canOpen(context) }
                    currentCoroutineContext().ensureActive()
                    if (!permitted || !routes.current(delivery) || !allowPushRoute || personal.saving) {
                        chatRouteObservation(if (!permitted) "retained original or policy refused"
                            else if (!routes.current(delivery)) "delivery superseded" else "presentation busy")
                        false
                    } else {
                        abandonSpaceReturn()
                        composing = false; reviewingQueue = false; reviewingChanges = false
                        chatAlertUri = chatReference.uri().toString()
                        fileAlertUri = null
                        chatAlertGeneration = delivery.getLong("generation")
                        reviewingChat = true
                        routes.consume(delivery)
                        true
                    }
                }
                chatRouteObservation(if (opened) "destination opened" else "navigation refused")
                tapFailed = !opened
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (failure: Exception) {
                chatRouteObservation("exception " + failure.javaClass.simpleName)
                tapFailed = true
            }
            return@LaunchedEffect
        }
        val reference = NotificationRoutes.socialReference(delivery) ?: return@LaunchedEffect
        tapFailed = false
        try {
            if (reference.owner != currentWallet.publicKey || reference.backend != backend) {
                tapFailed = true
                return@LaunchedEffect
            }
            formNavigation.awaitSettled()
            currentCoroutineContext().ensureActive()
            if (!routes.current(delivery)) return@LaunchedEffect
            val target = SocialPush.resolveTap(context, reference, endpoint,
                fixtureRegistrar = registrar != SaitoRegistry.REGISTRAR)
            if (target == null || !routes.current(delivery)) { tapFailed = true; return@LaunchedEffect }
            val opened = formNavigation.navigate {
                currentCoroutineContext().ensureActive()
                if (!routes.current(delivery) || !allowPushRoute || personal.saving || personal.hidesPosts(target.author)) false
                else {
                    val permitted = withContext(Dispatchers.IO) { SocialPush.canOpen(context, reference, target) }
                    currentCoroutineContext().ensureActive()
                    if (!permitted || !routes.current(delivery) || personal.saving || personal.hidesPosts(target.author)) false
                    else {
                        abandonSpaceReturn()
                        composing = false; reviewingChat = false; chatAlertUri = null; reviewingQueue = false; reviewingChanges = false
                        chatSelection.clear()
                        navigation.add(BrowseDestination.Conversation(target))
                        routes.consume(delivery)
                        true
                    }
                }
            }
            tapFailed = !opened
        } catch (cancelled: CancellationException) { throw cancelled }
        catch (_: Exception) { tapFailed = true }
    }
    LaunchedEffect(cache) {
        val saved = withContext(Dispatchers.IO) { cache.load() }
        posts = saved.posts
        cacheWarning = saved.unreadable
        cacheReady = true
    }
    val archiveRead by rememberUpdatedState(FeedArchiveRead(wallet, cacheReady, refresh, internet, followingView,
        followingView && following?.ready == true, if (followingView) following?.accounts.orEmpty() else emptySet()))
    val activeSocial by rememberUpdatedState(social)
    LaunchedEffect(lifecycle, archivePolicy, cache) {
        // One owner watches actual input changes. A repeated Compose pass with the
        // same network, wallet and refresh request leaves its read in progress.
        snapshotFlow { archiveRead }.collectLatest { request ->
            fun ownedManualPull() = manualPull?.takeIf { refresh == request.refresh && it.generation == request.refresh }
            fun finishManualPull(): ManualFeedRefresh? {
                val owned = ownedManualPull()
                if (owned != null) manualPull = null
                return owned
            }
            if (!request.internet.available) { hadOutage = true; recovered = false }
            val readWallet = request.wallet ?: return@collectLatest
            if (!request.cacheReady) return@collectLatest
            if (request.followingView && (!request.followingReady || request.followingAccounts.isEmpty())) {
                loading = false
                finishManualPull()
                return@collectLatest
            }
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (currentCoroutineContext().isActive) {
                    if (!request.internet.available) {
                        loading = false
                        finishManualPull()
                        hadOutage = true
                        recovered = false
                        delay(1000)
                        continue
                    }
                    loading = true
                    try {
                        var authorFailure = false
                        var readSucceeded = false
                        val retryContinuations = ownedManualPull() != null
                        withContext(Dispatchers.IO) {
                            if (retryContinuations) archivePolicy.retryContinuations()
                            val authors = if (request.followingView) request.followingAccounts.sorted() else listOf<String?>(null)
                            var rowCount = 0
                            var validCount = 0
                            var continuationUnavailable = false
                            for (author in authors) {
                                try {
                                    BoundedArchiveReader(readWallet, endpoint, archivePolicy).use { archive ->
                                        val criteria = com.google.gson.JsonObject().apply {
                                            addProperty("request", "load"); addProperty("field1", "RedSquare")
                                            addProperty("field4", ""); addProperty("flagged_ne", 1); addProperty("limit", 20)
                                            addProperty("created_earlier_than", System.currentTimeMillis())
                                            if (author != null) addProperty("field2", author)
                                        }
                                        suspend fun publish(page: ArchiveFeedPage) {
                                            val accepted = if (author == null) page else page.copy(posts = page.posts.filter { it.author == author })
                                            rowCount += accepted.rowCount
                                            validCount += accepted.posts.size
                                            if (accepted.posts.isEmpty() && accepted.deletions.isEmpty()) {
                                                withContext(Dispatchers.Main.immediate) { unreadablePage = continuationUnavailable || (rowCount > 0 && validCount == 0) }
                                                return
                                            }
                                            val known = withContext(Dispatchers.Main.immediate) { posts.toList() }
                                            revisions.reconcileDeletions(archive.peer, accepted.deletions, accepted.posts + known)
                                            withContext(Dispatchers.Main.immediate) {
                                                activeSocial?.observe(accepted.posts)
                                                val applied = withContext(Dispatchers.IO) {
                                                    accepted.posts.forEach(revisions::observe)
                                                    revisions.apply(RedSquareFeed.newest(accepted.posts + posts))
                                                }
                                                val merged = applied.posts
                                                    .filter { !request.followingView || it.author in request.followingAccounts }
                                                    .sortedWith(compareByDescending<FeedPost> { it.createdAt }.thenByDescending { it.id })
                                                    .take(AndroidFeedCache.MAX_POSTS)
                                                cacheWarning = withContext(Dispatchers.IO) {
                                                    try { cache.save(merged); applied.unreadable } catch (_: Exception) { true }
                                                }
                                                if (merged.size > posts.size && !position.isScrollInProgress &&
                                                    !position.canScrollBackward && !position.canScrollForward) {
                                                    val layout = position.layoutInfo
                                                    val last = layout.visibleItemsInfo.lastOrNull()
                                                    if (last != null) {
                                                        // A short cache has unused viewport space. Preserve
                                                        // that space in the same measure as prepended posts,
                                                        // so LazyColumn does not clamp the old key downward.
                                                        val required = (layout.viewportEndOffset - last.offset -
                                                            last.size - baseEndPaddingPx).coerceIn(0, layout.viewportSize.height)
                                                        // Repeated pages may see the same not-yet-measured
                                                        // layout. Set a bounded target instead of adding it.
                                                        readingEndSpace = maxOf(readingEndSpace, required)
                                                            .coerceAtMost(layout.viewportSize.height)
                                                    }
                                                }
                                                posts = merged
                                                unreadablePage = continuationUnavailable || (rowCount > 0 && validCount == 0)
                                            }
                                        }
                                        suspend fun readStream(base: com.google.gson.JsonObject, decode: (String) -> ArchiveFeedPage) {
                                            val key = base.get("field1").asString + ":" + author.orEmpty()
                                            val retained = archiveContinuations[key]
                                            val query = retained?.first ?: base
                                            var cursor = retained?.second
                                            val seen = mutableSetOf<String>()
                                            // Bound each foreground turn; an unfinished tie resumes on the
                                            // next poll without losing the node, verified cards or viewport.
                                            repeat(16) {
                                                val page = archive.next(query, cursor)
                                                val decoded = decode(page.response)
                                                publish(decoded)
                                                if (page.pagingUnavailable && page.adapted) {
                                                    archiveContinuations.remove(key)
                                                    withContext(Dispatchers.Main.immediate) { continuationUnavailable = true; unreadablePage = true }
                                                    return
                                                }
                                                seen.addAll(decoded.posts.map { it.id })
                                                cursor = page.next
                                                if (cursor == null || (cursor is ArchiveReadCursor.Before &&
                                                        (!page.adapted || seen.size >= 20))) {
                                                    archiveContinuations.remove(key)
                                                    return
                                                }
                                                archiveContinuations[key] = query to requireNotNull(cursor)
                                            }
                                        }
                                        readStream(criteria, RedSquareFeed::readArchive)
                                        readSucceeded = true
                                        val quoteCriteria = criteria.deepCopy().apply {
                                            addProperty("field1", "RedSquareRetweet"); remove("field4")
                                        }
                                        readStream(quoteCriteria, RedSquareFeed::readCurrentQuotes)
                                    }
                                } catch (failure: TimeoutCancellationException) {
                                    currentCoroutineContext().ensureActive()
                                    if (author == null) throw failure
                                    authorFailure = true
                                } catch (cancelled: CancellationException) { throw cancelled }
                                catch (failure: Exception) {
                                    if (author == null) throw failure
                                    authorFailure = true
                                }
                            }
                        }
                        if (refresh != request.refresh) return@repeatOnLifecycle
                        failed = authorFailure
                        followingPartial = authorFailure && readSucceeded
                        finishManualPull()?.let { completed ->
                            // A pull from the top asks to see the new leading posts. Stable lazy
                            // keys otherwise keep the former first post in view, leaving new posts above it.
                            // If the reader moved while waiting, retain their chosen position.
                            if (completed.topPost != null && position.firstVisibleItemScrollOffset == 0 &&
                                position.layoutInfo.visibleItemsInfo.firstOrNull()?.key == completed.topPost)
                                position.requestScrollToItem(0)
                            pullRefreshSucceeded = !authorFailure
                        }
                        if (authorFailure) { recovered = false; hadOutage = !readSucceeded }
                        else if (hadOutage) { recovered = true; hadOutage = false }
                    } catch (_: TimeoutCancellationException) {
                        // The request's own deadline must not cancel the foreground polling loop.
                        currentCoroutineContext().ensureActive()
                        if (refresh != request.refresh) return@repeatOnLifecycle
                        finishManualPull()
                        failed = true; followingPartial = false; hadOutage = true; recovered = false
                    } catch (cancelled: CancellationException) { throw cancelled }
                    catch (_: Exception) {
                        if (refresh != request.refresh) return@repeatOnLifecycle
                        finishManualPull()
                        failed = true; followingPartial = false; hadOutage = true; recovered = false
                    }
                    finally { if (currentCoroutineContext().isActive && refresh == request.refresh) loading = false }
                    delay(if (failed) 5_000 else 30_000)
                }
            }
        }
    }
    LaunchedEffect(recovered) { if (recovered) { delay(3_000); recovered = false } }
    LaunchedEffect(pullRefreshSucceeded) { if (pullRefreshSucceeded) { delay(2_500); pullRefreshSucceeded = false } }
    val externalRoute = externalReturnDepth != null && navigation.size > externalReturnDepth
    val visibleNavigation = if (externalRoute) navigation.drop(requireNotNull(externalReturnDepth)) else navigation
    val home = !externalRoute && !reviewingChat && !reviewingQueue && !reviewingChanges && !composing && navigation.isEmpty()
    val primary = when {
        (!externalRoute && reviewingChat) || visibleNavigation.lastOrNull() is BrowseDestination.PrivateConversation -> PrimaryDestination.CHAT
        visibleNavigation.firstOrNull() is BrowseDestination.Search -> PrimaryDestination.SEARCH
        visibleNavigation.firstOrNull() is BrowseDestination.Notifications -> PrimaryDestination.NOTIFICATIONS
        (visibleNavigation.firstOrNull() as? BrowseDestination.Profile)?.author == wallet?.publicKey && wallet != null -> PrimaryDestination.PROFILE
        else -> PrimaryDestination.HOME
    }
    val currentWalletKey by rememberUpdatedState(wallet?.publicKey)
    val header = rememberReadingHeaderState(home, position)
    val readingAnchor = key(wallet?.publicKey, backend.id) {
        rememberReadingAnchorModifier(position, enabled = !header.inMotion, relativeToRoot = true)
    }
    val content: @Composable () -> Unit = content@{
        val childModifier = Modifier.fillMaxSize()
        if (!externalRoute && reviewingChat && wallet != null) {
            CompositionLocalProvider(nl.davidengelen.redsquare.media.LocalGiphyConfiguration provides
                nl.davidengelen.redsquare.media.LocalChatGiphyConfiguration.current) {
                key(chatAlertGeneration) {
                    nl.davidengelen.redsquare.chat.ChatScreen(wallet, endpoint, backend, childModifier, onWalletMetadata,
                        initialContact = fileAlert?.contact ?: chatAlert?.privateContact, initialGroup = chatAlert?.groupId,
                        initialProtectedInvitation = initialProtectedInvitation,
                        onProtectedInvitationConsumed = onProtectedInvitationConsumed, chatSelection = chatSelection,
                        onInitialDestinationClosed = { chatAlertUri = null; fileAlertUri = null }) {
                            reviewingChat = false; chatAlertUri = null; fileAlertUri = null
                            chatSelection.clear()
                        }
                }
            }
            return@content
        }
        if (!externalRoute && reviewingQueue && wallet != null) {
            QueuedPostsScreen(wallet, endpoint, backend, childModifier) { reviewingQueue = false }
            return@content
        }
        if (!externalRoute && reviewingChanges && wallet != null) {
            SavedAuthorActionsScreen(wallet, endpoint, backend, childModifier) { reviewingChanges = false; restartFeedRead() }
            return@content
        }
        if (!externalRoute && newPostEditor != null && wallet != null) {
            PostComposerScreen(wallet, endpoint, backend, childModifier, newPostEditor) { composing = false; restartFeedRead() }
            return@content
        }
        when (val destination = navigation.lastOrNull()) {
            is BrowseDestination.Notifications -> {
                NotificationsScreen(wallet, endpoint, backend, posts, following?.accounts.orEmpty(), lifecycle, navigationMemory.activityView, childModifier, onBack = { back() },
                    onPost = { navigation.add(BrowseDestination.Conversation(it)) },
                    onIdentity = { openProfile(it) },
                    onReference = { navigation.add(BrowseDestination.Reference(it)) })
                return@content
            }
            is BrowseDestination.Search -> {
                SearchScreen(wallet, endpoint, backend, destination.view, childModifier,
                    knownAccounts = following?.accounts.orEmpty() + navigationMemory.visitedProfiles,
                    onBack = { back() }, onPost = { navigation.add(BrowseDestination.Conversation(it)) },
                    onIdentity = { openProfile(it) }, social = social, quotes = quotes,
                    onQuote = { navigation.add(BrowseDestination.Quote(it)) }, authorActions = authorActions)
                return@content
            }
            is BrowseDestination.PrivateConversation -> {
                if (wallet != null) CompositionLocalProvider(nl.davidengelen.redsquare.media.LocalGiphyConfiguration provides
                    nl.davidengelen.redsquare.media.LocalChatGiphyConfiguration.current) {
                    nl.davidengelen.redsquare.chat.ChatScreen(wallet, endpoint, backend, childModifier, onWalletMetadata,
                        initialContact = destination.contact, chatSelection = destination.selection,
                        onInitialDestinationClosed = { back() }, onBack = { back() })
                }
                return@content
            }
            is BrowseDestination.Profile -> {
                ProfileScreen(wallet, endpoint, backend, destination.author, destination.view, following, childModifier,
                    onBack = { back() }, onPost = { navigation.add(BrowseDestination.Conversation(it)) },
                    onIdentity = { openProfile(it) }, social = social, quotes = quotes, onQuote = { navigation.add(BrowseDestination.Quote(it)) }, authorActions = authorActions,
                    onMessage = { contact -> formNavigation.navigate {
                        nl.davidengelen.redsquare.chat.retainChatContact(requireNotNull(wallet), contact, onWalletMetadata)
                        navigation.add(BrowseDestination.PrivateConversation(contact))
                        true
                    } })
                return@content
            }
            is BrowseDestination.Reference -> {
                NotificationReferenceScreen(wallet, endpoint, backend, destination.target, quotes, childModifier,
                    onBack = { back() }, onIdentity = { openProfile(it) },
                    onPost = { navigation.add(BrowseDestination.Conversation(it)) }, social = social,
                    onQuote = { navigation.add(BrowseDestination.Quote(it)) }, authorActions = authorActions,
                    conversation = destination.view)
                return@content
            }
            is BrowseDestination.Conversation -> {
                ConversationScreen(wallet, endpoint, backend, destination.post, childModifier,
                    onBack = { back(); restartFeedRead() }, onIdentity = { openProfile(it) },
                    onPost = { navigation.add(BrowseDestination.Conversation(it)) }, social = social, quotes = quotes,
                    onQuote = { navigation.add(BrowseDestination.Quote(it)) }, authorActions = authorActions, view = destination.view)
                return@content
            }
            is BrowseDestination.Author -> {
                if (wallet != null && wallet.publicKey == destination.post.author) {
                    AuthorEditScreen(wallet, endpoint, backend, destination.post, childModifier, destination.kind) {
                        back(); restartFeedRead()
                    }
                    return@content
                }
            }
            is BrowseDestination.Quote -> {
                if (wallet != null) {
                    PostComposerScreen(wallet, endpoint, backend, childModifier, destination.editor, quote = destination.post) { back(); restartFeedRead() }
                    return@content
                }
            }
            null -> Unit
        }
        Column(childModifier) {
            InlineStatus(if (queueWarning) stringResource(R.string.post_queue_storage_error) else null, StatusTone.ERROR)
            val noInternet = !internet.available || (failed && !internet.validated)
            val connectionSummary = when {
                noInternet -> stringResource(R.string.no_internet)
                followingPartial -> stringResource(R.string.following_partial_error)
                failed -> stringResource(R.string.server_unavailable)
                recovered -> stringResource(R.string.back_online)
                else -> null
            }
            InlineStatus(connectionSummary, when {
                noInternet -> StatusTone.ERROR
                failed -> StatusTone.ERROR
                else -> StatusTone.SUCCESS
            }, details = when {
                noInternet -> listOf(stringResource(R.string.status_offline_guidance))
                followingPartial -> listOf(stringResource(R.string.following_partial_details), stringResource(R.string.status_selected_node_retained))
                failed -> listOf(stringResource(R.string.feed_error), stringResource(R.string.status_selected_node_retained))
                recovered -> listOf(stringResource(R.string.status_connection_recovered))
                else -> emptyList()
            }, actionLabel = if (failed && !noInternet) stringResource(R.string.retry) else null,
                actionEnabled = !loading, onAction = ::restartFeedRead)
            FeedToolbar(followingView = followingView, onFollowing = { next ->
                if (followingView != next && manualPull != null) restartFeedRead()
                followingView = next
            },
                maintenanceEnabled = wallet != null, onQueue = { reviewingQueue = true },
                onChanges = { reviewingChanges = true }, modifier = Modifier.testTag("feed-tabs"))
            val visiblePosts = posts.filter { post -> personal?.hidesPosts(post.author) == false &&
                (!followingView || post.author in following?.accounts.orEmpty()) }
            val visiblePostIds = visiblePosts.map { it.id }.toSet()
            val feedInteractive = canReportDrawn && LocalWindowInfo.current.isWindowFocused
            LaunchedEffect(feedInteractive, cacheReady, personal?.ready, visiblePostIds, position) {
                if (feedInteractive && cacheReady && personal?.ready == true && visiblePostIds.isNotEmpty()) {
                    snapshotFlow {
                        val layout = position.layoutInfo
                        layout.visibleItemsInfo.any { item -> item.key in visiblePostIds &&
                            minOf(item.offset + item.size, layout.viewportEndOffset) > maxOf(item.offset, layout.viewportStartOffset) }
                    }.first { it }
                    withFrameNanos { }; withFrameNanos { }; onDrawn()
                }
            }
            PersonalControlsStatus(personal)
            FollowingStatus(following)
            if (followingView) {
                Text(stringResource(R.string.following_local), style = MaterialTheme.typography.bodySmall)
                if (following == null || following.loading) Text(stringResource(R.string.following_loading))
                else if (following.ready && following.accounts.isEmpty()) Text(stringResource(R.string.following_empty))
                else if (following.ready && visiblePosts.isEmpty() && !loading) Text(stringResource(R.string.following_no_posts))
            }
            InlineStatus(if (cacheWarning) stringResource(R.string.feed_cache_warning) else null, StatusTone.WARNING)
            // Resolve the local cache before showing an empty-feed notice.
            // Its initial exit must not offset a restored cached reading position.
            val feedNotice = when {
                failed || !cacheReady -> null
                posts.isEmpty() && loading && !walletUnavailable -> R.string.feed_loading
                posts.isEmpty() && !internet.available -> R.string.feed_offline_empty
                unreadablePage -> R.string.feed_unreadable
                else -> null
            }
            InlineStatus(feedNotice?.let { stringResource(it) }, when (feedNotice) {
                R.string.feed_loading -> StatusTone.WORKING
                R.string.feed_unreadable -> StatusTone.WARNING
                else -> StatusTone.INFO
            })
            if (feedNotice == null && !failed && posts.isEmpty() && !loading && wallet != null)
                Text(stringResource(R.string.feed_empty))
            // Keep a restored list position until the asynchronous cache read has finished.
            val canRefresh = wallet != null && !pullRefreshing && (!loading || visiblePosts.isNotEmpty())
            val refreshContent: () -> Unit = {
                if (wallet != null && manualPull == null) {
                    val topPost = if (position.firstVisibleItemIndex == 0 && position.firstVisibleItemScrollOffset == 0)
                        position.layoutInfo.visibleItemsInfo.firstOrNull()?.key as? String else null
                    val generation = refresh + 1
                    manualPull = ManualFeedRefresh(generation, topPost)
                    pullRefreshSucceeded = false
                    refresh = generation
                    avatars?.refresh()
                }
            }
            if (cacheReady && personal?.ready == true) PullToRefreshBox(
                isRefreshing = pullRefreshing,
                onRefresh = refreshContent,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                LazyColumn(Modifier.fillMaxSize().testTag("feed-post-list").refreshAction(canRefresh, refreshContent).then(readingAnchor), state = position,
                    contentPadding = PaddingValues(bottom = 88.dp + with(LocalDensity.current) { readingEndSpace.toDp() })) {
                    items(visiblePosts, key = { it.id }) { post ->
                        PostCard(post, backend, onIdentity = { openProfile(it) },
                            onPost = { navigation.add(BrowseDestination.Conversation(it)) }, social = social, quotes = quotes,
                            onQuote = { navigation.add(BrowseDestination.Quote(it)) }, authorActions = authorActions)
                        HorizontalDivider()
                    }
                }
                // Attach to the viewport edge without moving an existing reading
                // position or intercepting a post tap during transient feedback.
                InlineStatus(if (pullRefreshSucceeded) stringResource(R.string.feed_refresh_success) else null,
                    StatusTone.SUCCESS, modifier = Modifier.align(Alignment.TopCenter).testTag("feed-refresh-feedback"),
                    passThrough = true, verticalSpacing = 0.dp)
            }
            else Spacer(Modifier.weight(1f))
        }
    }
    val composerActive = remember { mutableStateOf(false) }
    val compactHeight = compactPostWindow()
    val compactWriting = compactHeight && composerActive.value
    val dockCompose = home && wallet != null && (compactHeight || LocalDensity.current.fontScale > 1.3f)
    BoxWithConstraints(modifier.nestedScroll(header.connection).readingNavigation(header)) {
        val inlineCall = compactWriting && compactTypingViewport(maxHeight, keyboardVisible)
        Column(Modifier.fillMaxSize()) {
            ReadingHeader(header) {
                chrome(home, compactWriting, inlineCall)
            }
            AnimatedVisibility(pendingTap != null && tapFailed,
                enter = fadeIn(tween(AppSpacing.transitionMillis)), exit = fadeOut(tween(AppSpacing.transitionMillis))) {
                Column(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.screen)) {
                    Text(stringResource(R.string.social_push_open_failed), style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error)
                    Row {
                        TextButton(enabled = pendingTap != null && tapFailed && !formNavigation.transitioning,
                            onClick = { tapRetry++ }) { Text(stringResource(R.string.retry)) }
                        TextButton(enabled = pendingTap != null && tapFailed && !formNavigation.transitioning,
                            onClick = { pendingTap?.let { notificationRoutes?.consume(it) } }) {
                            Text(stringResource(R.string.social_push_dismiss))
                        }
                    }
                }
            }
            val revealTarget: Any = when {
                externalRoute -> requireNotNull(navigation.lastOrNull())
                reviewingChat -> PrimaryDestination.CHAT to chatAlertGeneration
                reviewingQueue -> FeedOverlay.QUEUE
                reviewingChanges -> FeedOverlay.AUTHOR_CHANGES
                composing -> FeedOverlay.COMPOSER
                else -> navigation.lastOrNull() ?: PrimaryDestination.HOME
            }
            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = AppSpacing.screen)) {
                SingleOwnerReveal(revealTarget, Modifier.fillMaxSize()) {
                    Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.Bottom) {
                        Box(Modifier.weight(1f).fillMaxHeight()) {
                            CompositionLocalProvider(LocalPostSubmissionNotice provides { submittedPosts++ },
                                LocalPostComposerActive provides composerActive) { content() }
                            if (home && wallet != null && !dockCompose) ComposePostButton(
                                Modifier.align(Alignment.BottomEnd).padding(bottom = AppSpacing.screen).size(56.dp)) { composing = true }
                        }
                        if (inlineCall) inlineWritingCall()
                    }
                }
            }

            val destination = navigation.lastOrNull()
            val writingReply = destination is BrowseDestination.Conversation && formNavigation.saveCurrent != null
            if (!keyboardVisible && !inlineCall && (externalRoute || (!composing && !reviewingQueue && !reviewingChanges)) && !writingReply &&
                destination !is BrowseDestination.Quote && destination !is BrowseDestination.Author) {
                SnackbarHost(navigationNotice, Modifier.padding(horizontal = AppSpacing.screen))
                HorizontalDivider()
                ModuleNavigation(PrimaryDestination.entries, primary, wallet != null && !formNavigation.transitioning,
                    trailingAction = if (dockCompose) { { ComposePostButton(Modifier.size(48.dp)) { composing = true } } } else null,
                    onSelect = select@{ destination ->
                    val rootDestination = visibleNavigation.singleOrNull()
                    val atPrimaryRoot = when (destination) {
                        PrimaryDestination.HOME -> home
                        PrimaryDestination.CHAT -> !externalRoute && reviewingChat
                        PrimaryDestination.SEARCH -> rootDestination is BrowseDestination.Search
                        PrimaryDestination.NOTIFICATIONS -> rootDestination is BrowseDestination.Notifications
                        PrimaryDestination.PROFILE -> (rootDestination as? BrowseDestination.Profile)?.author == wallet?.publicKey
                    }
                    if (destination == primary && atPrimaryRoot) return@select
                    val owner = wallet?.publicKey ?: return@select
                    scope.launch {
                        val moved = formNavigation.navigate {
                            if (owner != currentWalletKey) return@navigate false
                            onExternalNavigate()
                            reviewingChat = false; reviewingQueue = false; reviewingChanges = false
                            chatAlertUri = null
                            chatSelection.clear()
                            navigation.clear()
                            when (destination) {
                                PrimaryDestination.HOME -> Unit
                                PrimaryDestination.SEARCH -> navigation.add(BrowseDestination.Search(navigationMemory.searchView))
                                PrimaryDestination.NOTIFICATIONS -> navigation.add(BrowseDestination.Notifications)
                                PrimaryDestination.CHAT -> reviewingChat = true
                                PrimaryDestination.PROFILE -> navigation.add(BrowseDestination.Profile(owner, navigationMemory.ownProfileView))
                            }
                            true
                        }
                        if (moved) navigationNotice.currentSnackbarData?.dismiss()
                        else if (owner == currentWalletKey && navigationNotice.currentSnackbarData == null)
                            navigationNotice.showSnackbar(navigationFailureMessage)
                    }
                })
            }
        }
    }
}

/** Debug lifecycle diagnosis contains no identity, message, URI or exception content. */
private fun chatRouteObservation(result: String) {
    if (nl.davidengelen.redsquare.BuildConfig.DEBUG) android.util.Log.d("ChatAlertRoute", result)
}

/** One accessible writing action, floating normally and docked clear of large-text reading. */
@Composable
private fun ComposePostButton(modifier: Modifier, onClick: () -> Unit) {
    val label = stringResource(R.string.post_new)
    FloatingActionButton(onClick = onClick, modifier = modifier.semantics { text = AnnotatedString(label) },
        containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary) {
        Icon(painterResource(R.drawable.ic_compose), contentDescription = null)
    }
}
