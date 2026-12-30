package app.rork.d609zls1lwp1q8x7tivy3.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.unit.dp
import app.rork.d609zls1lwp1q8x7tivy3.BuildConfig
import app.rork.d609zls1lwp1q8x7tivy3.R
import app.rork.d609zls1lwp1q8x7tivy3.data.*
import app.rork.d609zls1lwp1q8x7tivy3.domain.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.LocalApp
import app.rork.d609zls1lwp1q8x7tivy3.ui.components.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.text

@Composable
fun MenuScreen(id: String) {
    when (id) {
        "account" -> NotConnected(R.string.my_account, R.string.account_body, Art.CEIBA, listOf(R.string.account_1, R.string.account_2, R.string.no_citizenship))
        "communities" -> CommunitiesScreen()
        "dashboard" -> DashboardPicker()
        "memberships" -> MembershipsScreen()
        "messages" -> NotConnected(R.string.messages, R.string.messages_body, Art.BOHIO, emptyList())
        "notifications" -> NotConnected(R.string.notifications, R.string.notifications_body, Art.MUSIC, emptyList())
        "advertise" -> AdvertiseScreen()
        "directions" -> DirectionsScreen()
        "submit" -> FeedbackScreen("submit", "general")
        "language" -> LanguageSettings()
        "help" -> HelpScreen()
        "about" -> AboutScreen()
        "privacy" -> TextScreen(R.string.privacy, listOf(R.string.privacy_phone_title to R.string.privacy_phone, R.string.privacy_location_title to R.string.privacy_location, R.string.privacy_forms_title to R.string.privacy_forms, R.string.privacy_sensitive_title to R.string.privacy_sensitive, R.string.privacy_terms_title to R.string.privacy_terms))
        else -> NotFound()
    }
}

@Composable
private fun NotConnected(title: Int, body: Int, art: Art, notes: List<Int>) {
    Page(stringResource(title), showBack = true) {
        item { EmptyState(stringResource(R.string.not_connected), stringResource(body), art) }
        items(notes) { Notice(stringResource(it)) }
    }
}

@Composable
private fun CommunitiesScreen() {
    val app = LocalApp.current
    Page(stringResource(R.string.my_communities), stringResource(R.string.my_communities_subtitle), showBack = true) {
        item { Notice(stringResource(R.string.my_communities_demo)) }
        items(app.catalog.listings.filter { it.communityId != null }, key = { it.id }) { ListingCard(it) }
        item { Notice(stringResource(R.string.no_citizenship)) }
    }
}

@Composable
private fun DashboardPicker() {
    val app = LocalApp.current
    Page(stringResource(R.string.community_dashboard), stringResource(R.string.dashboard_pick), showBack = true) {
        item { Notice(stringResource(R.string.dashboard_demo)) }
        items(app.catalog.communities, key = { it.id }) { LinkRow(Art.BOHIO, it.name.text(), onClick = { app.go("dashboard/${it.id}/overview") }) }
    }
}

@Composable
private fun MembershipsScreen() {
    val app = LocalApp.current
    Page(stringResource(R.string.memberships), stringResource(R.string.memberships_subtitle), showBack = true) {
        item { PrimaryButton(stringResource(R.string.calculator)) { app.go("calculator") } }
        app.catalog.communities.forEach { space ->
            item(key = "h-${space.id}") { SectionHeading(space.name.text()) }
            item(key = "c-${space.id}") { MembershipCategories(space) }
        }
    }
}

private tailrec fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}

@Composable
private fun LanguageSettings() {
    val context = LocalContext.current
    val current = remember { LanguagePreference.get(context) }
    val options = listOf(null to stringResource(R.string.language_phone), "en" to "English", "es" to "Español")
    Page(stringResource(R.string.language_settings), showBack = true) {
        item {
            Card(Modifier.fillMaxWidth().selectableGroup()) {
                options.forEach { (code, label) ->
                    Row(
                        Modifier.fillMaxWidth().selectable(selected = code == current, role = Role.RadioButton) {
                            if (code != current) { LanguagePreference.set(context, code); context.activity()?.recreate() }
                        }.heightIn(min = 58.dp).padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        RadioButton(selected = code == current, onClick = null)
                        Text(label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
        item { Notice(stringResource(R.string.language_note)) }
    }
}

@Composable
private fun HelpScreen() {
    val app = LocalApp.current
    Page(stringResource(R.string.help), showBack = true) {
        item { SectionHeading(stringResource(R.string.verification_guide)) }
        item { Text(stringResource(R.string.verification_intro), style = MaterialTheme.typography.bodyLarge) }
        item { FactCard(Verification.entries.map { it.label.text() to it.meaning.text() }) }
        item { SectionHeading(stringResource(R.string.help_content)) }
        item { ContentActions("general") }
        item { SectionHeading(stringResource(R.string.memberships)) }
        item { LinkRow(null, stringResource(R.string.calculator), onClick = { app.go("calculator") }) }
        item { Notice(stringResource(R.string.support_none)) }
    }
}

@Composable
private fun AboutScreen() {
    Page(stringResource(R.string.about), showBack = true) {
        item { ArtImage(Art.VALLEY, Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(MaterialTheme.shapes.medium)) }
        item { Text(stringResource(R.string.about_mission), style = MaterialTheme.typography.bodyLarge) }
        item { Text(stringResource(R.string.about_living), style = MaterialTheme.typography.bodyLarge) }
        item { FactCard(listOf(stringResource(R.string.founder) to "Denyzio Laboy", stringResource(R.string.version) to BuildConfig.VERSION_NAME)) }
        item { Notice(stringResource(R.string.about_demo)) }
    }
}

@Composable
private fun TextScreen(title: Int, sections: List<Pair<Int, Int>>) {
    Page(stringResource(title), showBack = true) {
        sections.forEach { (heading, body) ->
            item { SectionHeading(stringResource(heading)) }
            item { Text(stringResource(body), style = MaterialTheme.typography.bodyLarge) }
        }
    }
}
