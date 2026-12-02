package nl.davidengelen.redsquare.spaces.service

import kotlinx.coroutines.runBlocking
import nl.davidengelen.redsquare.saito.SaitoWallet
import nl.davidengelen.redsquare.spaces.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class SpacePresentationTest {
    @get:Rule val files = TemporaryFolder()
    private val clock = Clock.fixed(Instant.ofEpochMilli(1_700_000_000_000), ZoneOffset.UTC)
    private val owner = SaitoWallet.fromPrivateKey("0".repeat(63) + "1")
    private val service = SaitoWallet.fromPrivateKey("0".repeat(63) + "2")
    private val member = SaitoWallet.fromPrivateKey("0".repeat(63) + "3")

    @Test(timeout = 45_000) fun aFreshPresentationKeepsPermissionsPrivateFilteringAndReadingWorkTogether() = runBlocking<Unit> {
        SpacesServiceStore(files.newFolder("presentation-service").toPath(), service, clock).use { remote ->
            SqliteClientFixture(files.newFile("presentation-owner.sqlite").absolutePath).use { ownerStore ->
                SqliteClientFixture(files.newFile("presentation-member.sqlite").absolutePath).use { memberStore ->
                    val creator = SpaceClient(owner, "fixture-node", service.publicKey, ownerStore, clock) { remote.exchange(it.envelope()) }
                    val observed = InventoryReads(memberStore)
                    val reader = SpaceClient(member, "fixture-node", service.publicKey, observed, clock) { remote.exchange(it.envelope()) }
                    val space = creator.create(SpaceProfile("A coherent community", visibility = SpaceVisibility.PUBLIC)); creator.flush(space)
                    val general = creator.community(space).channel
                    assertTrue(creator.hasRegisteredSpace(space))
                    assertFalse(reader.hasRegisteredSpace(space))
                    assertNull(reader.nextRegisteredSpace(after = null, excluding = null))
                    assertNull(creator.nextRegisteredSpace(after = null, excluding = space))
                    assertEquals(general, creator.selectedChannelId(space))
                    reader.openPublic(space)
                    assertFalse(reader.hasRegisteredSpace(space))
                    assertNull(reader.nextRegisteredSpace(after = null, excluding = null))
                    reader.joinPublic(space); reader.flush(space); creator.refresh(space)
                    val hidden = creator.createPrivateChannel(space, SpaceChannelProfile("Staff notes"), emptySet()); creator.flush(space)
                    creator.selectChannel(space, hidden)
                    assertEquals(hidden, creator.selectedChannelId(space))
                    creator.selectChannel(space, general)
                    creator.send(space, "An independently received message"); creator.flush(space); reader.refresh(space)
                    reader.saveDraft(space, "Keep writing through management changes")
                    val received = reader.timeline(space).single()
                    val anchor = SpaceClient.ReadingAnchor(received.id, requireNotNull(received.position), 19, 0)
                    reader.saveReadingAnchor(space, general, anchor)
                    val notificationPolicy = SpaceNotificationPolicy(SpaceNotificationMode.SILENT, allowEveryone = false)
                    reader.setNotificationPolicy(space, notificationPolicy, general)
                    val first = reader.presentation(space)
                    assertEquals(listOf(space), first.communities.map { it.id })
                    assertEquals("A coherent community", first.profiles.getValue(space).name)
                    assertEquals(general, first.current?.channel)
                    assertFalse(requireNotNull(first.current).canManage)
                    assertTrue(requireNotNull(first.current).canSend)
                    assertEquals(SpaceRole.MEMBER, first.members.single { it.publicKey == member.publicKey }.role)
                    assertFalse(first.channels.any { it.id == hidden })
                    assertEquals(listOf("An independently received message"), first.messages.mapNotNull { it.text })
                    assertTrue(requireNotNull(first.window).loaded)
                    assertEquals("Keep writing through management changes", first.draft)
                    assertEquals(anchor, first.anchor)
                    val beforeDetails = observed.transactions
                    val withDetails = reader.presentation(space, includeConversationDetails = true)
                    assertEquals(1, observed.transactions - beforeDetails)
                    assertEquals(first, withDetails.copy(conversationDetails = null))
                    val details = requireNotNull(withDetails.conversationDetails)
                    assertEquals(notificationPolicy, details.notificationPolicy)
                    assertEquals(reader.savedContentCheckedAt(space, general), details.savedContentCheckedAt)
                    assertEquals(reader.pinStatus(space, general), details.pins)
                    val unrelated = reader.create(SpaceProfile("Another community", visibility = SpaceVisibility.PUBLIC))
                    assertEquals(setOf(space, unrelated), reader.communityIds().toSet())
                    observed.keys.clear()
                    observed.limits.clear()
                    assertTrue(reader.hasRegisteredSpace(space))
                    assertTrue(reader.hasRegisteredSpace(unrelated))
                    val unknown = "f".repeat(64)
                    assertFalse(reader.hasRegisteredSpace(unknown))
                    assertEquals(listOf(space, unrelated, unknown).map { "communities/$it" }, observed.keys)
                    assertTrue(observed.limits.isEmpty())
                    val (firstId, lastId) = listOf(space, unrelated).sorted()
                    assertEquals(firstId, reader.nextRegisteredSpace(after = null, excluding = null))
                    assertEquals(lastId, reader.nextRegisteredSpace(after = firstId, excluding = null))
                    assertEquals(firstId, reader.nextRegisteredSpace(after = lastId, excluding = null))
                    assertEquals(lastId, reader.nextRegisteredSpace(after = null, excluding = firstId))
                    observed.limits.clear()
                    assertEquals(lastId, reader.nextRegisteredSpace(after = lastId, excluding = firstId))
                    assertEquals(listOf(2, 2), observed.limits)
                    assertEquals(firstId, reader.nextRegisteredSpace(after = unknown, excluding = null))
                    val differentOwner = SpaceClient(owner, "fixture-node", service.publicKey, observed, clock) {
                        error("A lookup must also validate the local owner without using the peer")
                    }
                    assertThrows(IllegalArgumentException::class.java) {
                        differentOwner.nextRegisteredSpace(after = null, excluding = null)
                    }
                    val malformedKey = "communities/$unknown"
                    memberStore.transaction { put(malformedKey, space.toByteArray(Charsets.UTF_8)) }
                    try {
                        assertThrows(IllegalStateException::class.java) {
                            reader.nextRegisteredSpace(after = lastId, excluding = null)
                        }
                    } finally {
                        memberStore.transaction { remove(malformedKey) }
                    }
                    assertEquals(firstId, reader.nextRegisteredSpace(after = lastId, excluding = null))
                    assertEquals(setOf(space, unrelated), reader.presentation(space).profiles.keys)
                    assertEquals(first.copy(communities = emptyList()), reader.presentation(space, includeCommunities = false))
                    try { reader.presentation("f".repeat(64)); fail("An unknown Space cannot produce a presentation") }
                    catch (_: IllegalArgumentException) { }
                    creator.setAdministrator(space, member.publicKey, true); creator.flush(space); reader.refresh(space)
                    val promoted = reader.presentation(space)
                    assertEquals(SpaceRole.ADMIN, promoted.members.single { it.publicKey == member.publicKey }.role)
                    assertTrue(requireNotNull(promoted.current).canManage)
                    assertEquals(anchor, promoted.anchor)
                    creator.setAdministrator(space, member.publicKey, false); creator.flush(space); reader.refresh(space)
                    val demoted = reader.presentation(space, includeCommunities = false)
                    assertFalse(requireNotNull(demoted.current).canManage)
                    assertFalse(demoted.channels.any { it.id == hidden })
                    assertEquals(SpaceRole.MEMBER, demoted.members.single { it.publicKey == member.publicKey }.role)
                    assertEquals("Keep writing through management changes", demoted.draft)
                    assertEquals(anchor, demoted.anchor)
                    assertTrue("An earlier returned snapshot stays an immutable observation", requireNotNull(promoted.current).canManage)

                    val planning = creator.createChannel(space, SpaceChannelProfile("Planning"))
                    creator.flush(space)
                    val pinned = creator.send(space, "A confirmed planning entry", planning)
                    creator.flush(space)
                    creator.pinMessage(space, requireNotNull(creator.message(space, pinned, planning)), true, planning)
                    creator.flush(space)
                    reader.refresh(space, planning)
                    val planningPolicy = SpaceNotificationPolicy(SpaceNotificationMode.ALL, allowEveryone = true)
                    reader.setNotificationPolicy(space, planningPolicy, planning)
                    val beforePlanning = observed.transactions
                    val planningView = reader.presentation(space, planning, includeCommunities = false, includeConversationDetails = true)
                    assertEquals(1, observed.transactions - beforePlanning)
                    assertEquals(planning, requireNotNull(planningView.current).channel)
                    assertTrue(planningView.messages.single { it.id == pinned }.pinned)
                    val planningDetails = requireNotNull(planningView.conversationDetails)
                    assertEquals(true, planningDetails.pins.hasPins)
                    assertEquals(planningPolicy, planningDetails.notificationPolicy)
                    val generalDetails = requireNotNull(reader.presentation(space, general,
                        includeConversationDetails = true).conversationDetails)
                    assertEquals(false, generalDetails.pins.hasPins)
                    assertEquals(notificationPolicy, generalDetails.notificationPolicy)
                }
            }
        }
    }

    private class InventoryReads(private val store: SpaceClientStore) : SpaceClientStore {
        val keys = mutableListOf<String>()
        val limits = mutableListOf<Int>()
        var transactions = 0
            private set

        override fun <T> transaction(action: SpaceClientStore.Transaction.() -> T): T {
            transactions++
            return store.transaction {
                val backing = this
                action(object : SpaceClientStore.Transaction by backing {
                    override fun get(key: String): ByteArray? {
                        if (key.startsWith("communities/")) keys.add(key)
                        return backing.get(key)
                    }

                    override fun page(prefix: String, cursor: String, limit: Int): List<SpaceClientStore.Entry> {
                        if (prefix == "communities/") limits.add(limit)
                        return backing.page(prefix, cursor, limit)
                    }
                })
            }
        }
    }
}
