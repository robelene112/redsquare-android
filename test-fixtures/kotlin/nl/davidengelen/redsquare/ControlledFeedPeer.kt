package nl.davidengelen.redsquare

import nl.davidengelen.redsquare.saito.SaitoEnvelope
import nl.davidengelen.redsquare.saito.SaitoTransaction

import com.google.gson.JsonParser
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import nl.davidengelen.redsquare.saito.SaitoWallet
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString.Companion.toByteString
import org.junit.Assert.assertTrue
import java.nio.ByteBuffer
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Actual binary socket boundary; signed posts are independent WASM fixtures. */
internal class ControlledFeedPeer(@Volatile var rows: String,
    private val onTransaction: ((ByteArray) -> Unit)? = null,
    private val quoteArchiveResponse: ((com.google.gson.JsonObject) -> String)? = null,
    private val profileArchiveResponse: ((com.google.gson.JsonObject) -> String)? = null,
    private val registryResponse: ((com.google.gson.JsonObject) -> String)? = null,
    private val reportResponse: ((ByteArray) -> String)? = null,
    private val relayResponse: ((com.google.gson.JsonObject) -> String)? = null,
    private val advertisedServices: String? = null,
    private val onArchiveResponse: ((com.google.gson.JsonObject, String, Boolean) -> Unit)? = null,
    private val relayResponseExecutor: java.util.concurrent.Executor? = null,
    private val peer: SaitoWallet = SaitoWallet.fromPrivateKey("0".repeat(63) + "1"),
    private val archiveResponse: ((com.google.gson.JsonObject) -> String)? = null) {
    @Volatile var spacesResponse: ((SaitoTransaction) -> String)? = null
    val spacesRequests = java.util.concurrent.CopyOnWriteArrayList<SaitoTransaction>()
    @Volatile var withholdSpacesReply = false
    var withheldSpacesContentKind = "message"
    private val holdNextArticleRead = java.util.concurrent.atomic.AtomicBoolean()
    private val holdNextDestinationRead = java.util.concurrent.atomic.AtomicBoolean()
    private data class HeldSpacesReply(val request: String, val index: Int, val send: () -> Boolean)
    private val heldArticleReply = java.util.concurrent.atomic.AtomicReference<HeldSpacesReply?>(null)
    private val releasedArticleRead = java.util.concurrent.atomic.AtomicReference<Pair<String, Int>?>(null)
    private val heldDestinationReply = java.util.concurrent.atomic.AtomicReference<HeldSpacesReply?>(null)
    private class ContentReadGate(val caller: String, val channel: String, val afterControl: String) {
        val controlDelivered = java.util.concurrent.atomic.AtomicBoolean()
    }
    private val contentReadGate = java.util.concurrent.atomic.AtomicReference<ContentReadGate?>(null)
    private val heldContentReply = java.util.concurrent.atomic.AtomicReference<HeldSpacesReply?>(null)
    fun holdNextSpacesArticleRead() {
        check(heldArticleReply.get() == null && holdNextArticleRead.compareAndSet(false, true))
        releasedArticleRead.set(null)
    }
    fun heldSpacesArticleRead(): Pair<String, Int>? = heldArticleReply.get()?.let { it.request to it.index }
    fun releasedSpacesArticleRead(): Pair<String, Int>? = releasedArticleRead.get()
    fun releaseSpacesArticleRead(): Boolean {
        val reply = heldArticleReply.getAndSet(null) ?: return false
        if (!reply.send()) return false
        releasedArticleRead.set(reply.request to reply.index)
        return true
    }
    fun holdNextSpacesDestinationRead() {
        check(heldDestinationReply.get() == null && holdNextDestinationRead.compareAndSet(false, true))
    }
    fun heldSpacesDestinationRead(): Pair<String, Int>? = heldDestinationReply.get()?.let { it.request to it.index }
    fun releaseSpacesDestinationRead(): Boolean = heldDestinationReply.getAndSet(null)?.send?.invoke() == true
    fun holdRecreatedSpacesDestinationRead() {
        check(heldDestinationReply.getAndSet(null) != null)
        holdNextSpacesDestinationRead()
    }
    fun holdSpacesMessagesAfterControl(caller: String, channel: String, control: String) {
        check(heldContentReply.get() == null && contentReadGate.compareAndSet(null, ContentReadGate(caller, channel, control)))
    }
    fun heldSpacesContentReadId(): String? = heldContentReply.get()?.request
    fun releaseSpacesContentRead(): Boolean {
        contentReadGate.set(null)
        return heldContentReply.getAndSet(null)?.send?.invoke() == true
    }

    private fun holdScopedContentRead(caller: String?, scope: com.google.gson.JsonObject?, response: String): Boolean {
        val gate = contentReadGate.get() ?: return false
        if (caller != gate.caller || scope == null) return false
        if (scope.get("stream")?.asString == "control" && !gate.controlDelivered.get()) {
            val signed = SaitoEnvelope.decode(response).body
            if (signed.getAsJsonArray("items")?.any { item ->
                    val receipt = SaitoEnvelope.decode(item.asString).body
                    receipt.get("event")?.asString?.let(SaitoEnvelope::decode)?.id == gate.afterControl
                } == true) gate.controlDelivered.set(true)
        }
        return gate.controlDelivered.get() && scope.get("stream")?.asString == "messages" &&
            scope.get("channel_id")?.asString == gate.channel && !scope.has("destination_kind") && contentReadGate.compareAndSet(gate, null)
    }
    val withholdNextSpacesReadReply = java.util.concurrent.atomic.AtomicBoolean(false)
    val withheldSpacesReads = java.util.concurrent.CopyOnWriteArrayList<String>()
    val withholdNextSpacesControlReply = java.util.concurrent.atomic.AtomicReference<String?>(null)
    val withheldSpacesControls = java.util.concurrent.CopyOnWriteArrayList<String>()
    @Volatile var vaultUploadResponseExecutor: java.util.concurrent.Executor? = null
    @Volatile var vaultUploadResponse: ((nl.davidengelen.redsquare.saito.SignedSaitoMessage) -> String)? = null
    val vaultUploads = java.util.concurrent.CopyOnWriteArrayList<nl.davidengelen.redsquare.saito.SignedSaitoMessage>()
    private val expectedClosedVaultUploadReplies = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()
    val observedClosedVaultUploadReplies = java.util.concurrent.CopyOnWriteArrayList<String>()
    fun expectClosedVaultUploadReply(requestId: String) {
        require(requestId.matches(Regex("[0-9a-f]{128}")))
        check(expectedClosedVaultUploadReplies.add(requestId))
    }
    @Volatile var withholdStoreReply = false
    @Volatile var disconnectAfterStoreWithdrawal = false
    @Volatile var storeResponseExecutor: java.util.concurrent.Executor? = null
    @Volatile var storeResponse: ((com.google.gson.JsonObject) -> String)? = null
    val storeRequests = java.util.concurrent.CopyOnWriteArrayList<com.google.gson.JsonObject>()
    @Volatile var cryptoResponse: ((nl.davidengelen.redsquare.saito.SignedSaitoMessage) -> String)? = null
    val cryptoRequests = java.util.concurrent.CopyOnWriteArrayList<nl.davidengelen.redsquare.saito.SignedSaitoMessage>()
    @Volatile var disconnectAfterCryptoReservation = false

    @Volatile var vaultResponse: ((nl.davidengelen.redsquare.saito.SignedSaitoMessage) -> String)? = null
    val vaultRequests = java.util.concurrent.CopyOnWriteArrayList<nl.davidengelen.redsquare.saito.SignedSaitoMessage>()
    @Volatile var registryFallbackBeforeNamecheck = false
    @Volatile var withholdRegistryReply: ((com.google.gson.JsonObject) -> Boolean)? = null
    @Volatile var registryResponseExecutor: java.util.concurrent.Executor? = null
    val registryFallbackPairsSent = java.util.concurrent.atomic.AtomicInteger()
    @Volatile var disconnectAfterTransaction = false
    @Volatile var withholdCloseReplies = false
    private val closeRepliesLock = Any()
    private val withheldClosingSockets = java.util.concurrent.ConcurrentHashMap<WebSocket, Pair<Int, String>>()

    /** Release sockets deliberately held past the client's transport deadline. */
    fun releaseWithheldCloseReplies() {
        val pending = synchronized(closeRepliesLock) {
            withholdCloseReplies = false
            withheldClosingSockets.entries.map { it.key to it.value }.also { withheldClosingSockets.clear() }
        }
        pending.forEach { (socket, response) ->
            // Server-side upgraded sockets have no client Call to cancel.
            // Answer their retained close frame so MockWebServer can drain.
            socket.close(response.first, response.second)
        }
    }
    @Volatile var disconnectAfterReport = false
    @Volatile var withholdReportReply = false
    // Test broker only: exercise the reader's unchanged receive cap with a real RFC frame.
    // OkHttp 5.4's public send refuses >16MiB before it reaches the client. Keep its
    // original writer queue/thread and framing, bypassing only this broker's send cap.
    @Volatile var sendOversizedArchiveFrames = false
    private fun sendArchive(socket: WebSocket, frame: okio.ByteString): Boolean {
        if (!sendOversizedArchiveFrames || socket.queueSize() + frame.size <= 16 * 1024 * 1024) return socket.send(frame)
        val type = Class.forName("okhttp3.internal.ws.RealWebSocket")
        check(type.isInstance(socket))
        synchronized(socket) {
            if (type.getDeclaredField("failed").apply { isAccessible = true }.getBoolean(socket) ||
                type.getDeclaredField("enqueuedClose").apply { isAccessible = true }.getBoolean(socket)) return false
            val size = type.getDeclaredField("queueSize").apply { isAccessible = true }
            val queue = type.getDeclaredField("messageAndCloseQueue").apply { isAccessible = true }
            val message = Class.forName("okhttp3.internal.ws.RealWebSocket\$Message")
                .getDeclaredConstructor(Int::class.javaPrimitiveType, okio.ByteString::class.java)
                .newInstance(2, frame)
            @Suppress("UNCHECKED_CAST")
            (queue.get(socket) as java.util.ArrayDeque<Any>).add(message)
            size.setLong(socket, Math.addExact(size.getLong(socket), frame.size.toLong()))
            type.getDeclaredMethod("runWriter").apply { isAccessible = true }.invoke(socket)
        }
        return true
    }
    val archiveObservations = java.util.concurrent.CopyOnWriteArrayList<com.google.gson.JsonObject>()
    private fun observeArchive(value: com.google.gson.JsonObject) {
        if (archiveObservations.size >= 256) archiveObservations.removeAt(0)
        archiveObservations.add(value)
    }
    @Volatile var withholdArchiveReply = false
    @Volatile var retainWithheldArchiveReplies = false
    private val archiveReplyLock = Any()
    private val withheldArchiveReplies = java.util.concurrent.ConcurrentLinkedQueue<Pair<WebSocket, okio.ByteString>>()
    fun releaseWithheldArchiveReplies(requestIndex: Int? = null): Int {
        val pending = synchronized(archiveReplyLock) {
            val selected = mutableListOf<Pair<WebSocket, okio.ByteString>>()
            val retained = mutableListOf<Pair<WebSocket, okio.ByteString>>()
            while (true) {
                val item = withheldArchiveReplies.poll() ?: break
                val index = ByteBuffer.wrap(item.second.substring(1, 5).toByteArray()).int
                if (requestIndex == null || index == requestIndex) selected.add(item) else retained.add(item)
            }
            retained.forEach(withheldArchiveReplies::add)
            selected
        }
        var count = 0
        for ((socket, response) in pending) {
            val sent = sendArchive(socket, response)
            observeArchive(com.google.gson.JsonObject().apply {
                addProperty("event", "release"); addProperty("at", System.currentTimeMillis())
                addProperty("index", ByteBuffer.wrap(response.substring(1, 5).toByteArray()).int)
                addProperty("bytes", response.size); addProperty("queued", sent)
            })
            if (sent) count++
        }
        return count
    }
    @Volatile var rejectedArchiveKinds: Set<String> = emptySet()
    @Volatile var rejectedArchiveAuthors: Set<String> = emptySet()
    @Volatile var disconnectedArchiveAuthors: Set<String> = emptySet()
    @Volatile var reportReplyIsError = false
    @Volatile private var offline = false
    @Volatile var rejectNewConnections = false
        set(value) {
            if (!value) offline = false
            field = value
        }
    @Volatile var rejectionDelayMillis = 0L
    @Volatile var withholdHandshakeReplies = false
    private val releaseHandshakeReplies = CountDownLatch(1)
    val heldHandshakeEntries = java.util.concurrent.atomic.AtomicInteger()
    private val counter = ByteArray(32) { 7 }
    private val received = CountDownLatch(1)
    val requests = java.util.concurrent.atomic.AtomicInteger()
    val connectionAttempts = java.util.concurrent.atomic.AtomicInteger()
    val servedChallenges = java.util.concurrent.atomic.AtomicInteger()
    val clientKeys = java.util.concurrent.CopyOnWriteArrayList<String>()
    val transactions = java.util.concurrent.CopyOnWriteArrayList<ByteArray>()
    val reports = java.util.concurrent.CopyOnWriteArrayList<ByteArray>()
    val relayRecipients = java.util.concurrent.CopyOnWriteArrayList<List<String>>()
    val relayedMessages = java.util.concurrent.CopyOnWriteArrayList<com.google.gson.JsonObject>()
    data class AuthenticatedRegistryQuery(val authenticatedKey: String, val query: com.google.gson.JsonObject)
    private val registryRequests = java.util.concurrent.CopyOnWriteArrayList<AuthenticatedRegistryQuery>()
    val authenticatedRegistryQueries get() = registryRequests.toList()
    val registryQueries get() = registryRequests.map { it.query }
    @Volatile var incomingTransaction: ByteArray? = null
    val incomingAcknowledgements = java.util.concurrent.CopyOnWriteArrayList<ByteArray>()
    private val openSockets = java.util.concurrent.CopyOnWriteArrayList<WebSocket>()
    private val authenticatedSockets = java.util.concurrent.CopyOnWriteArrayList<WebSocket>()
    private val connectionSequence=java.util.concurrent.atomic.AtomicInteger()
    private val connectionIds=java.util.concurrent.ConcurrentHashMap<WebSocket,Int>()
    private val incomingRequestIds=java.util.concurrent.ConcurrentHashMap.newKeySet<Int>().apply{add(777)}
    val admittedConnectionCount: Int get() = openSockets.size
    val authenticatedConnectionIds:Set<Int> get()=authenticatedSockets.mapNotNull{connectionIds[it]}.toSet()
    @Volatile private var failure: Throwable? = null

    /** Deliver after history loading, through actual still-connected authenticated sockets. */
    fun sendIncoming(transaction: ByteArray,requestId:Int=777) {
        require(requestId>0)
        incomingRequestIds.add(requestId)
        val frame = (byteArrayOf(12) + ByteBuffer.allocate(4).putInt(requestId).array() + transaction).toByteString()
        authenticatedSockets.forEach { it.send(frame) }
    }

    /** Deliver an unchanged wire frame only to the positively identified test sockets. */
    fun sendIncomingTo(ids: Set<Int>, transaction: ByteArray, requestId: Int): Set<Int> {
        require(requestId > 0)
        incomingRequestIds.add(requestId)
        val frame = (byteArrayOf(12) + ByteBuffer.allocate(4).putInt(requestId).array() + transaction).toByteString()
        return authenticatedSockets.mapNotNull { socket ->
            connectionIds[socket]?.takeIf { it in ids && socket.send(frame) }
        }.toSet()
    }

    /** Actual owned outage: reject new upgrades and stop already admitted transports.
     * New-upgrade-only rejection remains separately available. Setting it false
     * restores service for the existing recovery controls in native fixtures.
     */
    fun goOffline() {
        offline = true
        rejectNewConnections = true
        openSockets.toList().forEach { it.close(1001, "Controlled node outage") }
    }

    /** Interrupt only this isolated server's authenticated sockets. */
    fun disconnectAuthenticatedSockets():Set<Int> {
        val sockets=authenticatedSockets.toList()
        val interrupted=sockets.mapNotNull{connectionIds[it]}.toSet()
        sockets.forEach{it.close(1001,"Controlled reception interruption")}
        return interrupted
    }

    fun releaseWithheldHandshakeReplies() { releaseHandshakeReplies.countDown() }

    fun start(port: Int = 0): MockWebServer {
        val server = MockWebServer()
        server.dispatcher = object : mockwebserver3.Dispatcher() {
            override fun dispatch(request: mockwebserver3.RecordedRequest): MockResponse {
                connectionAttempts.incrementAndGet()
                return if (rejectNewConnections) MockResponse.Builder().code(503)
                    .headersDelay(rejectionDelayMillis, TimeUnit.MILLISECONDS).build() else response()
            }
        }
        server.start(java.net.InetAddress.getByName("127.0.0.1"), port)
        return server
    }

    /** Independent strict zero-fund RPC decoding for the bounded large Vault test route. */
    private fun verifyVaultUpload(frame: ByteArray, author: String): nl.davidengelen.redsquare.saito.SignedSaitoMessage {
        val wire = frame.copyOfRange(5, frame.size)
        require(wire.size in 211..(8 * 1024 * 1024 + 211))
        val header = ByteBuffer.wrap(wire)
        require(header.getInt(0) == 1 && header.getInt(4) == 1 && header.getInt(12) == 0 &&
            header.getInt(88) == 1 && wire[92] == 0.toByte() && header.getLong(80) >= 0)
        val length = header.getInt(8)
        require(length > 0 && wire.size == 211 + length)
        val message = wire.copyOfRange(211, wire.size)
        val body = JsonParser.parseString(message.decodeToString()).asJsonObject
        require(body.keySet() == setOf("request", "data") && body.get("request").asString == "vault add file")
        val nested = body.get("data").asString
        val file = SaitoEnvelope.decode(nested)
        require(file.author == author && file.body.get("request").asString == "vault add file")
        val nestedHeader = java.util.Base64.getDecoder().decode(JsonParser.parseString(nested).asJsonObject.get("t").asString)
        val point = nestedHeader.copyOfRange(93, 126)
        val preimage = ByteBuffer.allocate(102 + length).putLong(header.getLong(80))
        repeat(2) { index ->
            val offset = 93 + 59 * index
            require(wire.copyOfRange(offset, offset + 33).contentEquals(point))
            require(wire.copyOfRange(offset + 33, offset + 59).all { it == 0.toByte() })
            preimage.put(wire, offset, 41).put(wire, offset + 57, 2)
        }
        preimage.putInt(1).putInt(0).put(message)
        val signature = wire.copyOfRange(16, 80).joinToString("") { "%02x".format(it) }
        require(SaitoWallet.verify(preimage.array(), signature, author))
        return nl.davidengelen.redsquare.saito.SignedSaitoMessage(signature, author, header.getLong(80), body, listOf(author))
    }

    private fun response() = MockResponse.Builder().webSocketUpgrade(object : WebSocketListener() {
        private var authenticated = false
        private var authenticatedKey = ""
        private var interrupted = false
        override fun onOpen(webSocket: WebSocket, response: okhttp3.Response) {
            openSockets.addIfAbsent(webSocket)
            if (offline) webSocket.close(1001, "Controlled node outage")
        }
        override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
            openSockets.remove(webSocket)
            authenticatedSockets.remove(webSocket)
            connectionIds.remove(webSocket)
            val withheld = synchronized(closeRepliesLock) {
                if (withholdCloseReplies) {
                    withheldClosingSockets[webSocket] = code to reason
                    true
                } else false
            }
            if (!withheld) webSocket.close(code, reason)
        }
        override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
            openSockets.remove(webSocket)
            withheldClosingSockets.remove(webSocket)
            authenticatedSockets.remove(webSocket)
            connectionIds.remove(webSocket)
        }
        override fun onFailure(webSocket: WebSocket, t: Throwable, response: okhttp3.Response?) {
            openSockets.remove(webSocket)
            withheldClosingSockets.remove(webSocket)
            authenticatedSockets.remove(webSocket)
            connectionIds.remove(webSocket)
        }
        override fun onMessage(webSocket: WebSocket, bytes: okio.ByteString) {
            openSockets.addIfAbsent(webSocket)
            if (offline) { webSocket.close(1001, "Controlled node outage"); return }
            try {
                val frame = bytes.toByteArray()
                when (frame[0].toInt()) {
                    20 -> advertisedServices?.let {
                        require(frame.size == 1)
                        webSocket.send((byteArrayOf(9) + it.toByteArray(Charsets.UTF_8)).toByteString())
                    }
                    1 -> {
                        require(frame.size == 33)
                        if (withholdHandshakeReplies && releaseHandshakeReplies.count > 0L) {
                            heldHandshakeEntries.incrementAndGet()
                            check(releaseHandshakeReplies.await(15, TimeUnit.SECONDS))
                        }
                        if (offline) { webSocket.close(1001, "Controlled node outage"); return }
                        var number = java.math.BigInteger.ZERO
                        val alphabet = "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz"
                        peer.publicKey.forEach { digit -> number = number * java.math.BigInteger.valueOf(58) + java.math.BigInteger.valueOf(alphabet.indexOf(digit).toLong()) }
                        val key = number.toByteArray().also { require(it.size == 33) }
                        val signature = peer.sign(frame.copyOfRange(1, 33)).chunked(2).map { it.toInt(16).toByte() }.toByteArray()
                        if (webSocket.send((byteArrayOf(2) + key + signature + counter).toByteString())) {
                            servedChallenges.incrementAndGet()
                        }
                    }
                    2 -> {
                        require(frame.size == 130)
                        require(frame.copyOfRange(98, 130).all { it == 0.toByte() })
                        var keyNumber = java.math.BigInteger(1, frame.copyOfRange(1, 34))
                        val alphabet = "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz"
                        var clientKey = ""
                        while (keyNumber.signum() > 0) {
                            val parts = keyNumber.divideAndRemainder(java.math.BigInteger.valueOf(58))
                            clientKey = alphabet[parts[1].toInt()] + clientKey
                            keyNumber = parts[0]
                        }
                        val answer = frame.copyOfRange(34, 98).joinToString("") { "%02x".format(it) }
                        require(SaitoWallet.verify(counter, answer, clientKey))
                        authenticatedKey = clientKey
                        clientKeys.add(clientKey)
                        authenticated = true
                        connectionIds.computeIfAbsent(webSocket){connectionSequence.incrementAndGet()}
                        authenticatedSockets.addIfAbsent(webSocket)
                        incomingTransaction?.let { transaction ->
                            webSocket.send((byteArrayOf(12) + ByteBuffer.allocate(4).putInt(777).array() + transaction).toByteString())
                        }
                    }
                    13, 14 -> {
                        require(authenticated && frame.size >= 5 && ByteBuffer.wrap(frame, 1, 4).int in incomingRequestIds)
                        incomingAcknowledgements.add(frame)
                    }
                    4 -> {
                        require(authenticated)
                        transactions.add(frame)
                        onTransaction?.invoke(frame)
                        if (disconnectAfterTransaction) {
                            interrupted = true
                            webSocket.close(1001, "Controlled post interruption")
                        }
                    }
                    12 -> {
                        if (interrupted) return
                        require(authenticated)
                        val bodyLength = ByteBuffer.wrap(frame, 13, 4).int
                        val inputs = ByteBuffer.wrap(frame, 5, 4).int
                        val outputs = ByteBuffer.wrap(frame, 9, 4).int
                        val offset = 5 + 93 + 59 * (inputs + outputs)
                        val body = JsonParser.parseString(String(frame, offset, bodyLength, Charsets.UTF_8)).asJsonObject
                        if (body.get("module")?.asString == "Spaces") {
                            val original = SaitoTransaction.restore(java.util.Base64.getEncoder().encodeToString(frame.copyOfRange(5, frame.size)))
                            require(SaitoEnvelope.decode(original.envelope()).author == authenticatedKey)
                            spacesRequests.add(original)
                            val response = requireNotNull(spacesResponse)(original)
                            val heldReply = if (body.get("request")?.asString == "read") {
                                val scope = body.getAsJsonObject("scope")
                                when {
                                    scope?.has("article_id") == true && holdNextArticleRead.compareAndSet(true, false) -> heldArticleReply
                                    scope?.has("destination_kind") == true && holdNextDestinationRead.compareAndSet(true, false) -> heldDestinationReply
                                    holdScopedContentRead(authenticatedKey, scope, response) -> heldContentReply
                                    else -> null
                                }
                            } else null
                            if (heldReply != null) {
                                val frameBytes = (byteArrayOf(13) + frame.copyOfRange(1, 5) + response.toByteArray()).toByteString()
                                val index = ByteBuffer.wrap(frame, 1, 4).int
                                check(heldReply.compareAndSet(null, HeldSpacesReply(original.id, index) { webSocket.send(frameBytes) }))
                                return
                            }
                            val dropRead = body.get("request")?.asString == "read" && withholdNextSpacesReadReply.compareAndSet(true, false)
                            if (dropRead) withheldSpacesReads.add(original.id)
                            val control = withholdNextSpacesControlReply.get()
                            val dropControl = control != null && body.get("request")?.asString == "event" &&
                                body.get("kind")?.asString == control && withholdNextSpacesControlReply.compareAndSet(control, null)
                            if (dropControl) withheldSpacesControls.add(original.id)
                            val holdContent = withholdSpacesReply && body.get("request")?.asString == "event" &&
                                body.get("kind")?.asString == "content" && body.get("content_kind")?.asString == withheldSpacesContentKind
                            if (!holdContent && !dropRead && !dropControl) check(webSocket.send((byteArrayOf(13) + frame.copyOfRange(1, 5) + response.toByteArray()).toByteString()))
                            return
                        }
                        if (body.get("request").asString == "vault add file") {
                            val signed = verifyVaultUpload(frame, requireNotNull(authenticatedKey))
                            vaultUploads.add(signed)
                            val respond = Runnable {
                                try {
                                    val response = requireNotNull(vaultUploadResponse)(signed)
                                    val queued = webSocket.send((byteArrayOf(13) + frame.copyOfRange(1, 5) + response.toByteArray()).toByteString())
                                    if (expectedClosedVaultUploadReplies.remove(signed.id)) {
                                        check(!queued) { "The declared closed upload reply was unexpectedly queued" }
                                        observedClosedVaultUploadReplies.add(signed.id)
                                    } else check(queued)
                                } catch (problem: Throwable) { recordFailure(problem) }
                            }
                            val executor = vaultUploadResponseExecutor
                            if (executor == null) respond.run() else executor.execute(respond)
                            return
                        }
                        if (body.get("request").asString in setOf("vault access file", "vault access rental", "vault checkout rental", "vault rental capabilities", "vault restore rental")) {
                            val original = SaitoTransaction.restore(java.util.Base64.getEncoder().encodeToString(frame.copyOfRange(5, frame.size)))
                            val signed = SaitoEnvelope.decode(original.envelope())
                            require(signed.author == authenticatedKey)
                            vaultRequests.add(signed)
                            val response = requireNotNull(vaultResponse)(signed)
                            check(webSocket.send((byteArrayOf(13) + frame.copyOfRange(1, 5) + response.toByteArray()).toByteString()))
                            return
                        }
                        val criteria = body.getAsJsonObject("data")
                        if ((body.get("request").asString.startsWith("buysaito ") && criteria.get("module")?.asString == "Mixin") ||
                            (body.get("request").asString == "store-web3-status" && criteria.get("module")?.asString == "Store")) {
                            val original = SaitoTransaction.restore(java.util.Base64.getEncoder().encodeToString(frame.copyOfRange(5, frame.size)))
                            val signed = SaitoEnvelope.decode(original.envelope())
                            require(signed.author == authenticatedKey)
                            cryptoRequests.add(signed)
                            val response = requireNotNull(cryptoResponse)(signed)
                            if (disconnectAfterCryptoReservation && signed.body.get("request").asString == "buysaito reserve address") {
                                webSocket.close(1001, "Controlled original invoice interruption")
                                return
                            }
                            check(webSocket.send((byteArrayOf(13) + frame.copyOfRange(1, 5) + response.toByteArray()).toByteString()))
                            return
                        }
                        if (body.get("request").asString in setOf("load-listings", "load-listing", "load-seller-inventory", "load-listing-spend", "submit-listing", "load-web3-proceeds", "store-withdrawal-quote", "store-withdrawal") &&
                            criteria.get("module")?.asString == "Store") {
                            if (body.get("request").asString in setOf("load-listing-spend", "submit-listing", "load-web3-proceeds", "store-withdrawal-quote", "store-withdrawal")) {
                                val signed = SaitoTransaction.restore(java.util.Base64.getEncoder().encodeToString(frame.copyOfRange(5, frame.size)))
                                require(SaitoEnvelope.decode(signed.envelope()).author == authenticatedKey)
                            }
                            storeRequests.add(body.deepCopy())
                            if (withholdStoreReply) return
                            val respond = Runnable {
                                try {
                                    val response = requireNotNull(storeResponse)(body)
                                    if (disconnectAfterStoreWithdrawal && body.get("request").asString == "store-withdrawal") {
                                        webSocket.close(1001, "Controlled original seller withdrawal interruption")
                                    } else check(webSocket.send((byteArrayOf(13) + frame.copyOfRange(1, 5) + response.toByteArray()).toByteString()))
                                } catch (problem: Throwable) { recordFailure(problem) }
                            }
                            val executor = storeResponseExecutor
                            if (executor == null) respond.run() else executor.execute(respond)
                            return
                        }
                        if (body.get("request").asString == "relay peer message") {
                            val relay = JsonParser.parseString(String(java.util.Base64.getDecoder().decode(
                                criteria.get("buffer").asString), Charsets.UTF_8)).asJsonObject
                            val original = if (relay.get("module").asString in setOf("Stun", "Videocall") ||
                                (relay.get("module").asString == "Relay" && relay.get("request").asString in setOf(
                                    "stun-connection-request", "stun-connection-request-cancel", "stun-connection-accepted",
                                    "stun-connection-rejected", "stun-connection-ping")) ||
                                (relay.get("module").asString == "Relay" && relay.get("request").asString in setOf(
                                    "query file permission", "grant file permission", "deny file permission", "stop file transfer")) ||
                                (relay.get("module").asString == "Chat" && relay.get("request").asString == "chat group")) {
                                SaitoEnvelope.decode(SaitoEnvelope.fromSignedJson(criteria))
                                criteria
                            } else {
                                require(relay.get("module").asString == "Relay" && relay.get("request").asString == "chat relay")
                                relay.getAsJsonObject("data")
                            }
                            relayRecipients.add(criteria.getAsJsonArray("to").map{it.asJsonObject.get("publicKey").asString})
                            relayedMessages.add(original.deepCopy())
                            // A held RPC reply must not hold the reader needed for incoming ACKs.
                            // The opting-in fixture owns and terminates its response executor.
                            val respond = Runnable {
                                try {
                                    val response = relayResponse?.invoke(original) ?: "{\"err\":\"\",\"success\":1}"
                                    webSocket.send((byteArrayOf(13) + frame.copyOfRange(1, 5) + response.toByteArray()).toByteString())
                                } catch (problem: Throwable) { recordFailure(problem) }
                            }
                            if (relayResponseExecutor == null) respond.run() else relayResponseExecutor.execute(respond)
                            return
                        }
                        if (body.get("request").asString == "flag tweet") {
                            require(body.get("module").asString == "RedSquare")
                            require(criteria.keySet() == setOf("signature"))
                            require(criteria.get("signature").asString.matches(Regex("[0-9a-f]{128}")))
                            reports.add(frame)
                            val response = reportResponse?.invoke(frame) ?: "{}"
                            if (disconnectAfterReport) {
                                webSocket.close(1001, "Controlled report interruption")
                                return
                            }
                            if (withholdReportReply) return
                            webSocket.send((byteArrayOf(if (reportReplyIsError) 14.toByte() else 13.toByte()) +
                                frame.copyOfRange(1, 5) + response.toByteArray()).toByteString())
                            return
                        }
                        if (body.get("request").asString == "registry query" ||
                            (body.get("request").asString == "registry" && criteria.get("request").asString == "cached keys")) {
                            when (criteria.get("request").asString) {
                                "cached keys" -> {
                                    require(body.get("request").asString == "registry")
                                    require(criteria.keySet() == setOf("request"))
                                }
                                "registry namecheck" -> require(criteria.get("identifier").asString.matches(Regex("[A-Za-z0-9]{1,45}@saito")))
                                "registry query" -> {
                                    val keys = criteria.getAsJsonArray("keys")
                                    require(keys.size() in 1..50)
                                    require(keys.all { it.asString.matches(Regex("[1-9A-HJ-NP-Za-km-z]{43,45}")) })
                                }
                                else -> error("Unexpected Registry request")
                            }
                            registryRequests.add(AuthenticatedRegistryQuery(authenticatedKey, criteria.deepCopy()))
                            if (withholdRegistryReply?.invoke(criteria) == true) return
                            val respond = Runnable {
                                try {
                                    val response = registryResponse?.invoke(criteria) ?:
                                        if (criteria.get("request").asString == "registry query") "{}" else "{\"err\":\"no response\"}"
                                    val prefix = byteArrayOf(13) + frame.copyOfRange(1, 5)
                                    if (registryFallbackBeforeNamecheck && criteria.get("request").asString == "registry namecheck") {
                                        // Same callback index and order observed on the public registrar relay.
                                        check(webSocket.send((prefix + "{\"err\":\"no response\"}".toByteArray()).toByteString()))
                                        check(webSocket.send((prefix + response.toByteArray()).toByteString()))
                                        registryFallbackPairsSent.incrementAndGet()
                                    } else webSocket.send((prefix + response.toByteArray()).toByteString())
                                } catch (problem: Throwable) { recordFailure(problem) }
                            }
                            val executor = registryResponseExecutor
                            if (executor == null) respond.run() else executor.execute(respond)
                            return
                        }
                        require(body.get("request").asString == "archive")
                        require(criteria.get("request").asString == "load")
                        val startedArchiveAt = System.currentTimeMillis()
                        val response = if (criteria.get("field1")?.asString == "Profile") {
                            require(criteria.get("field2").asString.matches(Regex("[1-9A-HJ-NP-Za-km-z]{43,45}")))
                            require(criteria.get("limit").asInt in 1..100)
                            profileArchiveResponse?.invoke(criteria) ?: "[]"
                        } else if (criteria.get("field1")?.asString == "RedSquareRetweet" && !criteria.has("sig")) {
                            require(criteria.get("flagged_ne").asInt == 1)
                            require(criteria.get("limit").asInt in 1..100)
                            quoteArchiveResponse?.invoke(criteria) ?: "[]"
                        } else if (criteria.get("field1")?.asString == "RedSquareLike") {
                            if (criteria.has("sig")) {
                                // Receipt queries intentionally contain no history limit/cursor.
                                require(criteria.get("sig").asString.matches(Regex("[0-9a-f]{128}")))
                            } else {
                                require(criteria.has("field2") xor criteria.has("field3"))
                                val identity = criteria.get(if (criteria.has("field2")) "field2" else "field3").asString
                                require(identity.matches(Regex("[1-9A-HJ-NP-Za-km-z]{43,45}")))
                                require(criteria.get("limit").asInt in 1..100)
                                require(criteria.get("created_earlier_than").asLong >= 0)
                                if (criteria.has("field3") || criteria.has("flagged_ne")) require(criteria.get("flagged_ne").asInt == 1)
                            }
                            archiveResponse?.invoke(criteria) ?: "[]"
                        } else archiveResponse?.invoke(criteria) ?: run {
                            require(criteria.get("field1").asString == "RedSquare") {
                                "Unexpected archive request: $criteria"
                            }
                            require(criteria.get("field4").asString == "")
                            require(criteria.get("flagged_ne").asInt == 1)
                            rows
                        }
                        val socialAuthor = criteria.get("field2")?.asString.takeIf {
                            criteria.get("field1")?.asString in setOf("RedSquare", "RedSquareRetweet") }
                        if (socialAuthor in disconnectedArchiveAuthors) {
                            observeArchive(com.google.gson.JsonObject().apply {
                                addProperty("event", "disconnect"); addProperty("at", System.currentTimeMillis())
                                addProperty("index", ByteBuffer.wrap(frame, 1, 4).int)
                                addProperty("connection", connectionIds[webSocket] ?: 0)
                            })
                            webSocket.close(1011, "Controlled author read interruption")
                            return
                        }
                        val archiveReply = (byteArrayOf(if (criteria.get("field1")?.asString in rejectedArchiveKinds ||
                            socialAuthor in rejectedArchiveAuthors) 14.toByte() else 13.toByte()) +
                            frame.copyOfRange(1, 5) + response.toByteArray()).toByteString()
                        val withheld = synchronized(archiveReplyLock) {
                            withholdArchiveReply.also { held ->
                                if (held && retainWithheldArchiveReplies) withheldArchiveReplies.add(webSocket to archiveReply)
                            }
                        }
                        val queued = !withheld && sendArchive(webSocket, archiveReply)
                        if (criteria.get("field1")?.asString in setOf("RedSquare", "RedSquareRetweet")) {
                            observeArchive(com.google.gson.JsonObject().apply {
                                addProperty("event", "reply"); addProperty("started", startedArchiveAt)
                                addProperty("at", System.currentTimeMillis())
                                addProperty("index", ByteBuffer.wrap(frame, 1, 4).int)
                                addProperty("connection", connectionIds[webSocket] ?: 0)
                                addProperty("kind", criteria.get("field1").asString)
                                addProperty("authorFiltered", criteria.has("field2"))
                                for (key in listOf("limit", "id", "created_at", "created_earlier_than", "ascending"))
                                    criteria.get(key)?.let { add(key, it.deepCopy()) }
                                addProperty("bytes", archiveReply.size); addProperty("withheld", withheld); addProperty("queued", queued)
                            })
                        }
                        onArchiveResponse?.invoke(criteria.deepCopy(), response, queued)
                        requests.incrementAndGet()
                        received.countDown()
                    }
                }
            } catch (problem: Throwable) { recordFailure(problem) }
        }
    }).build()

    private fun recordFailure(problem: Throwable) { failure = problem; received.countDown() }
    fun assertRequestObserved() { assertTrue("Archive request was not observed", received.await(5, TimeUnit.SECONDS)); assertHealthy() }
    fun assertHealthy() {
        failure?.let { throw AssertionError("Controlled peer rejected the request", it) }
        check(expectedClosedVaultUploadReplies.isEmpty()) { "A declared closed Vault reply was never observed" }
    }
}
