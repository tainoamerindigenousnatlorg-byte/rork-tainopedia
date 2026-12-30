package app.rork.d609zls1lwp1q8x7tivy3.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.rork.d609zls1lwp1q8x7tivy3.data.BookmarkRepository
import app.rork.d609zls1lwp1q8x7tivy3.data.Catalog
import app.rork.d609zls1lwp1q8x7tivy3.data.ContentRepository
import app.rork.d609zls1lwp1q8x7tivy3.domain.CommunityAccess
import app.rork.d609zls1lwp1q8x7tivy3.domain.CommunityMember
import app.rork.d609zls1lwp1q8x7tivy3.domain.CommunityPermission
import app.rork.d609zls1lwp1q8x7tivy3.domain.CommunityRole
import app.rork.d609zls1lwp1q8x7tivy3.domain.Standing
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed interface ContentState {
    data object Loading : ContentState
    data object Failed : ContentState
    data class Ready(val catalog: Catalog) : ContentState
}

class AppViewModel(private val content: ContentRepository, private val bookmarks: BookmarkRepository) : ViewModel() {
    private val state = MutableStateFlow<ContentState>(ContentState.Loading)
    val contentState = state.asStateFlow()
    val saved = bookmarks.saved
    /** Changes which sponsor leads on each launch. */
    val adTurn = Random.nextInt(0, 10_000)

    init { load() }

    fun load() {
        state.value = ContentState.Loading
        viewModelScope.launch {
            state.value = try {
                ContentState.Ready(content.load())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ContentState.Failed
            }
        }
    }

    fun toggleSaved(key: String) = bookmarks.toggle(key)
}

/** In-memory demonstration of community administration. Closing the app resets it. */
class CommunityViewModel : ViewModel() {
    private val roster = MutableStateFlow(
        listOf("c1", "c2").flatMap { community ->
            listOf(
                CommunityMember(community, "owner", "Sample Owner", CommunityRole.OWNER),
                CommunityMember(community, "p1", "Sample Member A", if (community == "c1") CommunityRole.ADMINISTRATOR else CommunityRole.MEMBER),
                CommunityMember(community, "p2", "Sample Member B", if (community == "c1") CommunityRole.MEMBER else CommunityRole.MODERATOR),
                CommunityMember(community, "p3", "Sample Member C", CommunityRole.MEMBER),
            )
        },
    )
    val members = roster.asStateFlow()
    private fun owner(all: List<CommunityMember>, id: String) = all.first { it.communityId == id && it.role == CommunityRole.OWNER }

    fun setStanding(communityId: String, personId: String, standing: Standing) =
        roster.update { CommunityAccess.setStanding(it, owner(it, communityId), personId, standing) }

    fun setRole(communityId: String, personId: String, role: CommunityRole) =
        roster.update { CommunityAccess.setRole(it, owner(it, communityId), personId, role) }

    fun togglePermission(communityId: String, personId: String, permission: CommunityPermission) =
        roster.update { CommunityAccess.togglePermission(it, owner(it, communityId), personId, permission) }
}
