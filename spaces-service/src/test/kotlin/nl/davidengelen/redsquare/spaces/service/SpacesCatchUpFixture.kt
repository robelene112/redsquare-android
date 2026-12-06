package nl.davidengelen.redsquare.spaces.service

import com.google.gson.JsonObject
import nl.davidengelen.redsquare.saito.SaitoEnvelope
import nl.davidengelen.redsquare.saito.SaitoTransaction
import nl.davidengelen.redsquare.saito.SaitoWallet
import nl.davidengelen.redsquare.spaces.SpaceChannelKind
import nl.davidengelen.redsquare.spaces.SpaceChannelProfile
import nl.davidengelen.redsquare.spaces.SpaceClient
import nl.davidengelen.redsquare.spaces.SpaceClientStore
import nl.davidengelen.redsquare.spaces.SpaceDestination
import nl.davidengelen.redsquare.spaces.SpaceProfile
import nl.davidengelen.redsquare.spaces.SpacePublicReference
import nl.davidengelen.redsquare.spaces.SpaceVisibility
import java.nio.file.Path
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.time.Clock
import java.util.concurrent.atomic.AtomicInteger

internal class SpacesCatchUpFixture(private val root: Path, node: SaitoWallet, private val other: SpaceClient,
    private val authorityView: SpaceClientStore, private val service: SpacesServiceStore, private val clock: Clock) : AutoCloseable {
    private val nodeUrl = "https://saito.davidengelen.nl"
    private val authority = node.publicKey
    private val nativeWallet = SaitoWallet.fromPrivateKey("0".repeat(63) + "4")
    private val secondWallet = SaitoWallet.fromPrivateKey("0".repeat(63) + "5")
    private val viewportAuthor = SaitoWallet.fromPrivateKey("0".repeat(63) + "6")
    private val viewportProfileQueries = AtomicInteger()
    private val nativeStore = SqliteClientFixture(root.resolve("catch-up-native-author.sqlite").toString())
    private val secondStore = SqliteClientFixture(root.resolve("catch-up-reply-author.sqlite").toString())
    private val sender = SpaceClient(nativeWallet, nodeUrl, authority, nativeStore, clock) { service.exchange(it.envelope()) }
    private val second = SpaceClient(secondWallet, nodeUrl, authority, secondStore, clock) { service.exchange(it.envelope()) }
    private lateinit var space: String
    private lateinit var channel: String
    private lateinit var first: String
    private lateinit var secondThread: String
    private lateinit var hidden: SpaceDestination
    private var latest: SpaceDestination? = null
    private var revocableSearchChannel: String? = null
    private var revocableSearchMessage: String? = null
    private var otherSearchSpace: String? = null
    private var compactReading: Pair<String, String>? = null
    private var motionReading: Pair<String, String>? = null
    private val motionPictureAsked = CountDownLatch(1)
    private val motionPictureReady = CountDownLatch(1)
    @Volatile private var motionPicture: String? = null
    private var announcement: SpaceDestination? = null
    @Volatile private var compactReadingOwner: String? = null

    suspend fun seed() {
        space = other.create(SpaceProfile("Catch up proof Space", visibility = SpaceVisibility.PUBLIC), listOf(SpaceChannelProfile("General")))
        other.flush(space)
        other.refresh(space)
        channel = other.channels(space).single().id
        val hiddenChannel = other.createPrivateChannel(space, SpaceChannelProfile("Restricted proof channel"), emptySet())
        other.flush(space)
        other.refresh(space, channel = hiddenChannel)
        val secret = other.send(space, "Needle that must stay private", hiddenChannel)
        other.flush(space)
        hidden = address(hiddenChannel, secret)
        for (member in listOf(sender, second)) {
            member.openPublic(space)
            member.joinPublic(space)
            member.flush(space)
            member.refresh(space, channel = channel)
        }
        first = sender.send(space, "First proof Needle", channel)
        secondThread = sender.send(space, "Separate proof conversation", channel)
        sender.flush(space)
    }

    fun config() = JsonObject().apply {
        addProperty("link", other.publicLink(space))
        addProperty("nativeWallet", nativeWallet.publicKey)
        addProperty("privateLink", hidden.link())
        addProperty("space", space)
        addProperty("channel", channel)
        addProperty("service", authority)
    }

    suspend fun seedAnnouncement(): JsonObject {
        check(announcement == null)
        val community = other.create(SpaceProfile("Announcement proof Space", visibility = SpaceVisibility.PUBLIC),
            listOf(SpaceChannelProfile("General"), SpaceChannelProfile("Announcements", SpaceChannelKind.ANNOUNCEMENT)))
        other.flush(community)
        val announcements = other.channels(community).single { it.profile.kind == SpaceChannelKind.ANNOUNCEMENT }.id
        sender.openPublic(community)
        sender.joinPublic(community)
        sender.flush(community)
        other.refresh(community)
        check(other.members(community).single { it.publicKey == nativeWallet.publicKey }.role.name == "MEMBER")
        val original = other.send(community, "An announcement from the owner", announcements)
        other.flush(community)
        announcement = SpaceDestination(SpacePublicReference(nodeUrl, authority, community), announcements,
            SpaceDestination.Kind.MESSAGE, original)
        return JsonObject().apply {
            addProperty("link", other.publicLink(community))
            addProperty("nativeWallet", nativeWallet.publicKey)
        }
    }

    suspend fun observeAnnouncementReply(): JsonObject {
        val target = requireNotNull(announcement)
        val community = target.community.spaceId
        other.refresh(community, channel = target.channel)
        val rows = other.timeline(community, channel = target.channel)
        val parent = rows.single { it.id == target.record }
        other.refreshThread(community, parent, target.channel)
        val replies = other.thread(community, parent, channel = target.channel)
        return JsonObject().apply {
            addProperty("root", parent.id)
            addProperty("onlyOwnerAnnouncement", rows.size == 1 && parent.text == "An announcement from the owner")
            addProperty("onlyMemberReply", replies.size == 1 &&
                replies.single().author == nativeWallet.publicKey && replies.single().text == "A corrected reply from a member")
            replies.singleOrNull()?.let { addProperty("reply", it.id) }
        }
    }

    suspend fun seedCompactReading(): JsonObject {
        check(compactReading == null)
        val community = other.create(SpaceProfile("Compact reading proof", visibility = SpaceVisibility.PUBLIC))
        other.flush(community)
        val destination = other.selectedChannelId(community)
        for (member in listOf(sender, second)) {
            member.openPublic(community)
            member.joinPublic(community)
            member.flush(community)
        }
        other.refresh(community)
        compactReadingOwner = other.members(community).single { it.role.name == "OWNER" }.publicKey
        repeat(5) { second.send(community, "Earlier compact proof ${it + 1}", destination) }
        second.send(community, "An initial compact message", destination)
        second.flush(community)
        compactReading = community to destination
        return JsonObject().apply { addProperty("link", other.publicLink(community)) }
    }

    suspend fun sendCompactReadingMessage(): JsonObject {
        val (community, destination) = checkNotNull(compactReading)
        val text = "A new compact proof message"
        val original = second.send(community, text, destination)
        second.flush(community)
        other.refresh(community, channel = destination)
        check(other.timeline(community, channel = destination).single { it.id == original }.text == text)
        return JsonObject().apply { addProperty("text", text); addProperty("original", original) }
    }

    suspend fun prepareMotionReading(): JsonObject {
        check(motionReading == null)
        val community = other.create(SpaceProfile("Scrolling proof Space", visibility = SpaceVisibility.PUBLIC))
        other.flush(community)
        val destination = other.selectedChannelId(community)
        for (member in listOf(sender, second)) {
            member.openPublic(community)
            member.joinPublic(community)
            member.flush(community)
        }
        second.refresh(community, channel = destination)
        repeat(24) { second.send(community, "Scrolling proof message $it", destination) }
        second.flush(community)
        motionReading = community to destination
        val image = java.awt.image.BufferedImage(32, 32, java.awt.image.BufferedImage.TYPE_INT_RGB)
        image.createGraphics().let { graphics ->
            try {
                graphics.color = java.awt.Color(40, 190, 100)
                graphics.fillRect(0, 0, image.width, image.height)
            } finally { graphics.dispose() }
        }
        val encoded = java.io.ByteArrayOutputStream().use { out ->
            check(javax.imageio.ImageIO.write(image, "png", out))
            java.util.Base64.getEncoder().encodeToString(out.toByteArray())
        }
        val profile = SaitoTransaction.create(secondWallet, JsonObject().apply {
            addProperty("module", "Profile"); addProperty("request", "update profile"); addProperty("snapshot", 1)
            add("data", JsonObject().apply { addProperty("image", "data:image/png;base64,$encoded") })
        }, clock.millis())
        motionPicture = JsonObject().apply {
            addProperty("tx", profile.envelope()); addProperty("field1", "Profile"); addProperty("field2", secondWallet.publicKey)
        }.let { "[$it]" }
        return JsonObject().apply {
            addProperty("link", other.publicLink(community))
            addProperty("service", authority)
            addProperty("space", community)
            addProperty("channel", destination)
        }
    }

    fun profileArchive(author: String?): String {
        if (author == viewportAuthor.publicKey) viewportProfileQueries.incrementAndGet()
        val picture = motionPicture?.takeIf { author == secondWallet.publicKey } ?: return "[]"
        motionPictureAsked.countDown()
        return if (motionPictureReady.await(10, TimeUnit.SECONDS)) picture else "[]"
    }

    fun motionPictureRequested() = JsonObject().apply { addProperty("held", motionPictureAsked.count == 0L) }

    suspend fun deliverMotionReading(): JsonObject {
        check(motionPictureAsked.count == 0L && motionPictureReady.count == 1L)
        val (community, destination) = checkNotNull(motionReading)
        val text = "Signed history arrived during scrolling"
        val original = second.send(community, text, destination)
        second.flush(community)
        other.refresh(community, channel = destination)
        check(other.timeline(community, channel = destination).single { it.id == original }.text == text)
        motionPictureReady.countDown()
        return JsonObject().apply {
            addProperty("accepted", original); addProperty("text", text); addProperty("author", secondWallet.publicKey)
        }
    }

    suspend fun seedAuthorViewport(): JsonObject {
        val label = "Author viewport proof"
        val readingSpace = other.create(SpaceProfile(label, visibility = SpaceVisibility.PUBLIC))
        other.flush(readingSpace)
        other.refresh(readingSpace)
        val readingChannel = other.channels(readingSpace).single().id
        sender.openPublic(readingSpace)
        sender.joinPublic(readingSpace)
        sender.flush(readingSpace)
        val markerIndex = 4
        SqliteClientFixture(root.resolve("catch-up-viewport-author.sqlite").toString()).use { store ->
            val author = SpaceClient(viewportAuthor, nodeUrl, authority, store, clock) { service.exchange(it.envelope()) }
            author.openPublic(readingSpace)
            author.joinPublic(readingSpace)
            author.flush(readingSpace)
            author.refresh(readingSpace, channel = readingChannel)
            repeat(14) { index ->
                val writer = if (index == markerIndex || index == markerIndex - 1) author else other
                writer.send(readingSpace, "Viewport proof message $index", readingChannel)
                writer.flush(readingSpace)
            }
        }
        return JsonObject().apply {
            addProperty("link", other.publicLink(readingSpace))
            addProperty("markerIndex", markerIndex)
        }
    }

    fun namedCompactOwner(criteria: JsonObject): String = JsonObject().apply {
        val owner = compactReadingOwner
        if (owner != null && criteria.get("request").asString == "registry query" &&
            criteria.getAsJsonArray("keys").any { it.asString == owner }) {
            addProperty(owner, "ProtocolArchiveCoordinatorOfTheCommunity@saito")
        }
    }.toString()

    fun viewportAuthorQueries(registryQueries: List<JsonObject>) = JsonObject().apply {
        addProperty("profile", viewportProfileQueries.get())
        addProperty("registry", registryQueries.count { query ->
            query.getAsJsonArray("keys")?.any { it.asString == viewportAuthor.publicKey } == true
        })
    }

    suspend fun createOtherSearchSpace(): JsonObject {
        check(otherSearchSpace == null)
        val background = other.create(SpaceProfile("Other Search proof Space", visibility = SpaceVisibility.PUBLIC))
        other.flush(background)
        sender.openPublic(background)
        sender.joinPublic(background)
        sender.flush(background)
        other.refresh(background)
        other.setAdministrator(background, nativeWallet.publicKey, administrator = true)
        other.flush(background)
        other.send(background, "Other Space discussion")
        other.flush(background)
        otherSearchSpace = background
        return JsonObject().apply {
            addProperty("space", background)
            addProperty("link", other.publicLink(background))
        }
    }

    suspend fun changeOtherSearchSpaceRole(): JsonObject {
        val background = requireNotNull(otherSearchSpace)
        val control = other.setAdministrator(background, nativeWallet.publicKey, administrator = false)
        other.flush(background)
        val role = other.members(background).single { it.publicKey == nativeWallet.publicKey }.role
        check(role.name == "MEMBER")
        return JsonObject().apply { addProperty("control", control); addProperty("role", role.name) }
    }

    suspend fun createRevocableSearchChannel(): JsonObject {
        check(revocableSearchChannel == null)
        other.refresh(space, channel = channel)
        revocableSearchChannel = other.createPrivateChannel(space, SpaceChannelProfile("Temporary search channel"), setOf(nativeWallet.publicKey))
        other.flush(space)
        return JsonObject().apply { addProperty("channel", revocableSearchChannel) }
    }

    suspend fun admitSearchDevice(requests: List<SaitoTransaction>): JsonObject {
        val target = requireNotNull(revocableSearchChannel)
        val joinIds = requests.asSequence().map { SaitoEnvelope.decode(it.envelope()) }.filter { original ->
            original.author == nativeWallet.publicKey && original.body.get("kind")?.asString == "join-channel" &&
                original.body.get("channel_id")?.asString == target
        }.map { it.id }.toSet()
        if (joinIds.isNotEmpty() && revocableSearchMessage == null) {
            other.admitPending(space)
            other.flush(space)
            val admitted = authorityView.transaction {
                page("$space/control/").any { row ->
                    val receipt = SaitoEnvelope.decode(row.value.toString(Charsets.UTF_8))
                    check(receipt.author == authority)
                    val event = SaitoEnvelope.decode(receipt.body.get("event").asString).body
                    event.get("kind")?.asString == "admit" && event.get("channel_id")?.asString == target &&
                        SaitoEnvelope.decode(event.get("join").asString).id in joinIds
                }
            }
            if (admitted) {
                revocableSearchMessage = other.send(space, "Temporary authorized Needle", target)
                other.flush(space)
            }
        }
        return JsonObject().apply { addProperty("ready", revocableSearchMessage != null) }
    }

    suspend fun revokeSearchChannel(hold: (String, String, String) -> Unit): JsonObject {
        val target = requireNotNull(revocableSearchChannel)
        check(revocableSearchMessage != null)
        val control = other.revokeChannelAccess(space, target, nativeWallet.publicKey)
        hold(nativeWallet.publicKey, channel, control)
        other.flush(space)
        return JsonObject().apply { addProperty("control", control); addProperty("channel", target) }
    }

    suspend fun initialReplies(): JsonObject {
        check(latest == null)
        reply(other, first, "Earlier proof reply")
        reply(second, secondThread, "Unrelated proof reply")
        return JsonObject().apply { addProperty("delivered", 2) }
    }

    suspend fun latestReply(): JsonObject {
        check(latest == null)
        latest = address(channel, reply(second, first, "Latest exact proof reply"), first)
        return observe()
    }

    suspend fun observe(): JsonObject {
        val target = requireNotNull(latest)
        val observed = requireNotNull(other.openDestination(target)?.record)
        check(observed.id == target.record && observed.author == secondWallet.publicKey && observed.text == "Latest exact proof reply")
        val hiddenDenied = runCatching { sender.openDestination(hidden) }.exceptionOrNull() is SpaceClient.ReadDenied
        check(hiddenDenied)
        return JsonObject().apply {
            addProperty("link", target.link())
            addProperty("reply", observed.id)
            addProperty("root", first)
            addProperty("privateDenied", hiddenDenied)
        }
    }

    private fun address(channel: String, record: String, thread: String? = null) =
        SpaceDestination(SpacePublicReference(nodeUrl, authority, space), channel, SpaceDestination.Kind.MESSAGE, record, thread)

    private suspend fun reply(author: SpaceClient, root: String, text: String): String {
        author.refresh(space, channel = channel)
        val result = author.reply(space, requireNotNull(author.message(space, root, channel)), text, channel)
        author.flush(space)
        return result
    }

    override fun close() {
        nativeStore.close()
        secondStore.close()
    }
}
