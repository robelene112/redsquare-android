package nl.davidengelen.redsquare.feed

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import nl.davidengelen.redsquare.chat.ChatSelection
import nl.davidengelen.redsquare.saito.FeedPost
import nl.davidengelen.redsquare.saito.AuthorActionKind
import java.util.UUID

internal sealed interface BrowseDestination {
    class Search(val view: SearchViewState = SearchViewState()) : BrowseDestination
    data object Notifications : BrowseDestination
    data class Reference(val target: String, val view: ConversationViewState = ConversationViewState()) : BrowseDestination
    data class PrivateConversation(val contact: String) : BrowseDestination {
        val selection = ChatSelection(mutableStateOf(contact))
    }
    data class Conversation(val post: FeedPost, val view: ConversationViewState = ConversationViewState()) : BrowseDestination
    data class Quote(val post: FeedPost, val editor: String = UUID.randomUUID().toString()) : BrowseDestination
    data class Author(val post: FeedPost, val kind: AuthorActionKind) : BrowseDestination
    class Profile(val author: String, val view: ProfileViewState = ProfileViewState()) : BrowseDestination
}

/** Keep the exact reply target through recreation without saving image payloads in the Activity bundle. */
internal class ConversationViewState {
    data class Reply(val post: FeedPost, val editor: String = UUID.randomUUID().toString())
    var replyingTo by mutableStateOf<Reply?>(null)
}

/** Keeps the selected public context across activity recreation, scoped by wallet and server. */
internal class FeedNavigationMemory : ViewModel() {
    val destinations = mutableStateListOf<BrowseDestination>()
    val visitedProfiles = mutableStateListOf<String>()
    val searchView = SearchViewState()
    val activityView = ActivityViewState()
    val ownProfileView = ProfileViewState()
}
