package app.rork.d609zls1lwp1q8x7tivy3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.rork.d609zls1lwp1q8x7tivy3.R
import app.rork.d609zls1lwp1q8x7tivy3.data.*
import app.rork.d609zls1lwp1q8x7tivy3.domain.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.LocalApp
import app.rork.d609zls1lwp1q8x7tivy3.ui.alphabetical
import app.rork.d609zls1lwp1q8x7tivy3.ui.components.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.text
import app.rork.d609zls1lwp1q8x7tivy3.ui.theme.Brand

private const val FIND_HEALTH_CENTER = "https://findahealthcenter.hrsa.gov/"

@Composable
fun HealthcareScreen() {
    val app = LocalApp.current
    var query by rememberSaveable { mutableStateOf("") }
    var group by rememberSaveable { mutableStateOf<HealthGroup?>(null) }
    var state by rememberSaveable { mutableStateOf<String?>(null) }
    var access by rememberSaveable { mutableStateOf<Access?>(null) }
    val providers = app.catalog.healthcare
    val results = remember(providers, query, group, state, access) { providers.filteredHealth(query, group, state, access) }
    val sections = remember(results) { results.groupBy { it.state } }
    val filtered = query.isNotBlank() || group != null || state != null || access != null
    val clear = { query = ""; group = null; state = null; access = null }

    Page(stringResource(R.string.health_title), stringResource(R.string.health_intro), showBack = true) {
        item(key = "emergency") { Notice(stringResource(R.string.health_emergency)) }
        item(key = "search") { SearchField(query, { query = it }, stringResource(R.string.health_search)) }
        item(key = "groups") { ChipRow(listOf<HealthGroup?>(null) + HealthGroup.entries.alphabetical { it.label.text() }, group, { it?.label?.text() ?: stringResource(R.string.all) }) { group = it } }
        item(key = "filters") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterDropdown(stringResource(R.string.health_state), state, Healthcare.states.map { place -> place.en to "${place.text()} (${providers.count { it.state == place }})" }, { state = it }, Modifier.fillMaxWidth())
                FilterDropdown(stringResource(R.string.health_access), access?.name, Access.entries.map { it.name to it.label.text() }, { name -> access = Access.entries.firstOrNull { it.name == name } }, Modifier.fillMaxWidth())
            }
        }
        item(key = "count") { SectionHeading(stringResource(R.string.results_count, results.size), if (filtered) stringResource(R.string.clear_filters) else null, clear) }
        if (results.isEmpty()) {
            val emptyPlace = state != null && providers.none { it.state?.en == state }
            item(key = "empty") { EmptyState(stringResource(if (emptyPlace) R.string.health_none_here else R.string.no_results), stringResource(if (emptyPlace) R.string.health_none_here_body else R.string.no_results_body), Art.HEALTHCARE) }
            if (emptyPlace) item(key = "public-care") { SecondaryButton(stringResource(R.string.health_public_care), external = true) { app.openLink(FIND_HEALTH_CENTER) } }
        }
        sections.forEach { (place, rows) ->
            item(key = "state-${place?.en}") { SectionHeading(place?.text() ?: stringResource(R.string.health_nationwide)) }
            items(rows, key = { it.id }) { provider ->
                LinkRow(null, provider.name, listOfNotNull(provider.place.text(), provider.services?.text()).joinToString(" · "), { app.go("health/${provider.id}") }, tag = { ProviderTags(provider) })
            }
        }
        item(key = "suggest") { SecondaryButton(stringResource(R.string.health_suggest)) { app.go("feedback/suggest/${ItemType.HEALTHCARE.name}") } }
        item(key = "disclaimer") { Notice(stringResource(R.string.health_disclaimer)) }
    }
}

@Composable
private fun ProviderTags(provider: HealthProvider, full: Boolean = false) {
    TagRow {
        Access.entries.filter { it in provider.access }.forEach { Tag(it.label.text(), if (it == Access.RESTRICTED) Brand.GoldSoft else Brand.Leaf) }
        if (full) provider.groups.forEach { Tag(it.label.text(), Brand.Field) } else if (!provider.isClinical) provider.groups.first { !it.isClinical }.let { Tag(it.label.text(), Brand.Field) }
        VerificationTag(provider.verification)
    }
}

@Composable
fun HealthProviderScreen(id: String) {
    val app = LocalApp.current
    val provider = app.catalog.healthcare.firstOrNull { it.id == id } ?: return NotFound()
    val key = provider.toItem().key
    Page(showBack = true) {
        item {
            Card(Modifier.fillMaxWidth(), color = Brand.Field) { ArtImage(Art.HEALTHCARE, Modifier.fillMaxWidth().height(180.dp).padding(16.dp)) }
            Text(stringResource(R.string.photo_pending), Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodySmall, color = Brand.InkSoft)
        }
        item { DetailHeader(provider.name, provider.place.text(), key) }
        item { ProviderTags(provider, full = true) }
        if (!provider.isClinical) item { Notice(stringResource(R.string.health_not_clinic)) }
        provider.note?.let { note -> item { Notice(note.text()) } }
        items(provider.phones) { phone -> PrimaryButton(stringResource(R.string.health_call, phone)) { app.openLink(phone.dialLink()) } }
        provider.website?.let { url -> item { SecondaryButton(stringResource(R.string.visit_website), external = true) { app.openLink(url) } } }
        provider.email?.let { email -> item { SecondaryButton(stringResource(R.string.health_email, email), external = true) { app.openLink("mailto:$email") } } }
        items(provider.links) { (label, url) -> SecondaryButton(label.text(), external = true) { app.openLink(url) } }
        item { AddressCard(provider.address, provider.name) }
        item {
            FactCard(
                listOf(
                    stringResource(R.string.health_access) to (provider.eligibility?.text() ?: stringResource(R.string.health_access_unknown)),
                    stringResource(R.string.services) to provider.services?.text(),
                    stringResource(R.string.health_class) to (provider.groups.map { it.label.text() }.joinToString().ifBlank { null } ?: stringResource(R.string.health_class_unknown)),
                    stringResource(R.string.health_payment) to stringResource(R.string.health_payment_unknown),
                    stringResource(R.string.website) to provider.website,
                    stringResource(R.string.verification) to provider.verification.meaning.text(),
                ),
            )
        }
        provider.eligibilitySource?.let { url -> item { SecondaryButton(stringResource(R.string.health_access_source), external = true) { app.openLink(url) } } }
        item { Notice(stringResource(R.string.health_disclaimer)) }
        item { ContentActions(key) }
    }
}
