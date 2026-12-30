package app.rork.d609zls1lwp1q8x7tivy3.domain

/** Platform-wide roles. They never imply a role inside any community. A guest holds none. */
enum class PlatformRole { REGISTERED_USER, CONTENT_CONTRIBUTOR, ADVERTISER, SUPER_ADMINISTRATOR }

/** Ordered by authority inside one community. None of these grant tribal citizenship, enrollment or recognition. */
enum class CommunityRole { MEMBER, MODERATOR, ADMINISTRATOR, OWNER }

enum class CommunityPermission { REVIEW_APPLICATIONS, MANAGE_MEMBERSHIPS, SEND_NEWSLETTERS, MANAGE_EVENTS, MODERATE_MEMBERS, VIEW_REPORTS, ASSIGN_ROLES }

enum class Standing { GOOD, WARNED, MUTED, RESTRICTED, SUSPENDED, REMOVED, REVOKED }

/** One person in one community. The same person has a separate, unrelated record in every other community. */
data class CommunityMember(
    val communityId: String,
    val personId: String,
    val displayName: String,
    val role: CommunityRole,
    val standing: Standing = Standing.GOOD,
    val granted: Set<CommunityPermission> = emptySet(),
)

/**
 * Rules the interface previews today. The production server must enforce the same rules itself and
 * record each decision in an audit log; a phone is never the authority.
 */
object CommunityAccess {
    fun can(member: CommunityMember, permission: CommunityPermission): Boolean {
        if (member.standing in setOf(Standing.SUSPENDED, Standing.REMOVED, Standing.REVOKED)) return false
        return when (member.role) {
            CommunityRole.OWNER -> true
            CommunityRole.ADMINISTRATOR -> permission != CommunityPermission.ASSIGN_ROLES || permission in member.granted
            CommunityRole.MODERATOR -> permission == CommunityPermission.MODERATE_MEMBERS || permission in member.granted
            CommunityRole.MEMBER -> permission in member.granted
        }
    }

    fun canModerate(actor: CommunityMember, target: CommunityMember): Boolean =
        actor.communityId == target.communityId && actor.personId != target.personId &&
            can(actor, CommunityPermission.MODERATE_MEMBERS) && actor.role > target.role

    /** Changes standing in the actor's own community only; every other record is returned untouched. */
    fun setStanding(all: List<CommunityMember>, actor: CommunityMember, personId: String, standing: Standing): List<CommunityMember> = all.map {
        if (it.communityId == actor.communityId && it.personId == personId && canModerate(actor, it)) it.copy(standing = standing) else it
    }

    /** Ownership is never handed over here; extra permissions start again with each new role. */
    fun setRole(all: List<CommunityMember>, actor: CommunityMember, personId: String, role: CommunityRole): List<CommunityMember> = all.map {
        if (it.communityId == actor.communityId && it.personId == personId && actor.role > it.role && actor.role > role && can(actor, CommunityPermission.ASSIGN_ROLES)) {
            it.copy(role = role, granted = emptySet())
        } else it
    }

    fun togglePermission(all: List<CommunityMember>, actor: CommunityMember, personId: String, permission: CommunityPermission): List<CommunityMember> = all.map {
        if (it.communityId == actor.communityId && it.personId == personId && actor.role > it.role && can(actor, CommunityPermission.ASSIGN_ROLES)) {
            it.copy(granted = if (permission in it.granted) it.granted - permission else it.granted + permission)
        } else it
    }
}
