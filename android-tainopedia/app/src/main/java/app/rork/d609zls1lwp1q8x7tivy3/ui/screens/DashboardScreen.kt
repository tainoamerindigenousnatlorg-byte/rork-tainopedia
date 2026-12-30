package app.rork.d609zls1lwp1q8x7tivy3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.rork.d609zls1lwp1q8x7tivy3.R
import app.rork.d609zls1lwp1q8x7tivy3.data.*
import app.rork.d609zls1lwp1q8x7tivy3.domain.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.CommunityViewModel
import app.rork.d609zls1lwp1q8x7tivy3.ui.LocalApp
import app.rork.d609zls1lwp1q8x7tivy3.ui.components.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.text
import app.rork.d609zls1lwp1q8x7tivy3.ui.theme.Brand

private enum class Tool(val label: Int, val body: Int) {
    PROFILE(R.string.tool_profile, R.string.tool_profile_body), APPLICATIONS(R.string.tool_applications, R.string.tool_applications_body),
    CATEGORIES(R.string.tool_categories, R.string.tool_categories_body), RENEWALS(R.string.tool_renewals, R.string.tool_renewals_body),
    MEMBERS(R.string.tool_members, R.string.tool_members_body), PERMISSIONS(R.string.tool_permissions, R.string.tool_permissions_body),
    MODERATION(R.string.tool_moderation, R.string.tool_moderation_body), NEWSLETTERS(R.string.tool_newsletters, R.string.tool_newsletters_body),
    CHATS(R.string.tool_chats, R.string.tool_chats_body), ANNOUNCEMENTS(R.string.tool_announcements, R.string.tool_announcements_body),
    EVENTS(R.string.tool_events, R.string.tool_events_body), DONATIONS(R.string.tool_donations, R.string.tool_donations_body),
    FUNDRAISING(R.string.tool_fundraising, R.string.tool_fundraising_body), REPORTS(R.string.tool_reports, R.string.tool_reports_body),
}

private val CommunityRole.label: Int
    get() = when (this) {
        CommunityRole.MEMBER -> R.string.role_member
        CommunityRole.MODERATOR -> R.string.role_moderator
        CommunityRole.ADMINISTRATOR -> R.string.role_administrator
        CommunityRole.OWNER -> R.string.role_owner
    }
private val Standing.label: Int
    get() = when (this) {
        Standing.GOOD -> R.string.standing_good
        Standing.WARNED -> R.string.standing_warned
        Standing.MUTED -> R.string.standing_muted
        Standing.RESTRICTED -> R.string.standing_restricted
        Standing.SUSPENDED -> R.string.standing_suspended
        Standing.REMOVED -> R.string.standing_removed
        Standing.REVOKED -> R.string.standing_revoked
    }
private val CommunityPermission.label: Int
    get() = when (this) {
        CommunityPermission.REVIEW_APPLICATIONS -> R.string.perm_applications
        CommunityPermission.MANAGE_MEMBERSHIPS -> R.string.perm_memberships
        CommunityPermission.SEND_NEWSLETTERS -> R.string.perm_newsletters
        CommunityPermission.MANAGE_EVENTS -> R.string.perm_events
        CommunityPermission.MODERATE_MEMBERS -> R.string.perm_moderate
        CommunityPermission.VIEW_REPORTS -> R.string.perm_reports
        CommunityPermission.ASSIGN_ROLES -> R.string.perm_roles
    }

/** [section] is "overview" or the name of a [Tool]. */
@Composable
fun DashboardSectionScreen(community: String, section: String, viewModel: CommunityViewModel) {
    val app = LocalApp.current
    val space = app.catalog.communities.firstOrNull { it.id == community } ?: return NotFound()
    val tool = Tool.entries.firstOrNull { it.name == section }
    val everyone by viewModel.members.collectAsStateWithLifecycle()
    val members = everyone.filter { it.communityId == community }
    if (tool == null) {
        Page(stringResource(R.string.community_dashboard), space.name.text(), showBack = true) {
            item { Notice(stringResource(R.string.dashboard_demo)) }
            item { SectionHeading(stringResource(R.string.manage)) }
            items(Tool.entries, key = { it.name }) { LinkRow(null, stringResource(it.label), stringResource(it.body), onClick = { app.go("dashboard/$community/${it.name}") }) }
        }
        return
    }
    Page(stringResource(tool.label), space.name.text(), showBack = true) {
        item { Text(stringResource(tool.body), style = MaterialTheme.typography.bodyLarge) }
        when (tool) {
            Tool.PROFILE -> {
                item { FactCard(listOf(stringResource(R.string.field_name) to space.name.text(), stringResource(R.string.eligibility) to space.eligibility.text(), stringResource(R.string.branding) to null)) }
                item { SecondaryButton(stringResource(R.string.view_profile)) { app.go("listing/${space.listingId}") } }
            }
            Tool.CATEGORIES -> item { MembershipCategories(space) }
            Tool.RENEWALS -> {
                items(space.categories.filter { it.kind == MembershipKind.PAID }, key = { it.id }) { category ->
                    val unit = if (category.basis == PriceBasis.PER_MONTH) DurationUnit.MONTHS else DurationUnit.YEARS
                    MembershipPricing.quote(category.kind, category.price, category.basis, java.math.BigInteger.ONE, unit)?.let { quote ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("${category.name.text()} · ${category.priceText()}", style = MaterialTheme.typography.titleMedium)
                                MoneyLine(stringResource(R.string.line_membership), quote.base)
                                MoneyLine(stringResource(R.string.line_fee), quote.platformFee)
                                MoneyLine(stringResource(R.string.line_total_renewal), quote.total, strong = true)
                            }
                        }
                    }
                }
                item { Text(stringResource(R.string.fee_note), style = MaterialTheme.typography.bodyMedium) }
            }
            Tool.MEMBERS -> items(members, key = { it.personId }) { MemberCard(it) {} }
            Tool.PERMISSIONS -> items(members, key = { it.personId }) { member -> MemberCard(member) { PermissionControls(member, viewModel) } }
            Tool.MODERATION -> {
                item { Notice(stringResource(R.string.moderation_isolated)) }
                items(members, key = { it.personId }) { member -> MemberCard(member) { StandingControls(member, viewModel) } }
            }
            else -> item { EmptyState(stringResource(R.string.tool_empty), stringResource(R.string.tool_empty_body), Art.BOHIO) }
        }
    }
}

@Composable
private fun MemberCard(member: CommunityMember, controls: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(member.displayName, style = MaterialTheme.typography.titleLarge, color = Brand.ForestDeep)
            TagRow {
                Tag(stringResource(member.role.label))
                Tag(stringResource(member.standing.label), if (member.standing == Standing.GOOD) Brand.Field else Brand.GoldSoft)
            }
            controls()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StandingControls(member: CommunityMember, viewModel: CommunityViewModel) {
    if (member.role == CommunityRole.OWNER) return Text(stringResource(R.string.owner_fixed), style = MaterialTheme.typography.bodyMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Standing.entries.forEach { standing ->
            val label = if (standing == Standing.GOOD && member.standing != Standing.GOOD) R.string.reinstate else standing.label
            FilterChip(selected = member.standing == standing, onClick = { viewModel.setStanding(member.communityId, member.personId, standing) }, label = { Text(stringResource(label)) })
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PermissionControls(member: CommunityMember, viewModel: CommunityViewModel) {
    if (member.role == CommunityRole.OWNER) return Text(stringResource(R.string.owner_all), style = MaterialTheme.typography.bodyMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CommunityRole.entries.filter { it != CommunityRole.OWNER }.forEach { role ->
            FilterChip(selected = member.role == role, onClick = { viewModel.setRole(member.communityId, member.personId, role) }, label = { Text(stringResource(role.label)) })
        }
    }
    CommunityPermission.entries.forEach { permission ->
        val on = CommunityAccess.can(member, permission)
        // Rights that come with the role cannot be switched off one by one.
        val editable = !on || permission in member.granted
        Row(
            Modifier.fillMaxWidth().toggleable(value = on, enabled = editable, role = Role.Switch) { viewModel.togglePermission(member.communityId, member.personId, permission) }.heightIn(min = 52.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(permission.label), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Switch(checked = on, onCheckedChange = null, enabled = editable)
        }
    }
}
