package app.rork.d609zls1lwp1q8x7tivy3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.rork.d609zls1lwp1q8x7tivy3.R
import app.rork.d609zls1lwp1q8x7tivy3.data.*
import app.rork.d609zls1lwp1q8x7tivy3.domain.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.LocalApp
import app.rork.d609zls1lwp1q8x7tivy3.ui.alphabetical
import app.rork.d609zls1lwp1q8x7tivy3.ui.components.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.text
import app.rork.d609zls1lwp1q8x7tivy3.ui.theme.Brand

private val quickCategories = listOf(DirectoryCategory.TRIBAL_COMMUNITY, DirectoryCategory.CULTURAL_ORGANIZATION, DirectoryCategory.ARTISAN)

@get:androidx.annotation.StringRes
private val Facet.label: Int
    get() = when (this) {
        Facet.COUNTRY -> R.string.country
        Facet.TERRITORY -> R.string.territory
        Facet.STATE -> R.string.state
        Facet.CITY -> R.string.city
        Facet.COMMUNITY -> R.string.tribal_community
        Facet.ORGANIZATION -> R.string.organization
        Facet.SPECIALTY -> R.string.specialty
        Facet.SERVICE -> R.string.services
    }

/** [group] is null for the tab, "communities", "sites", or the name of one [DirectoryCategory]. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DirectoryScreen(group: String?) {
    val app = LocalApp.current
    val single = DirectoryCategory.entries.firstOrNull { it.name == group }
    val scope = remember(group) {
        when {
            single != null -> listOf(single)
            group == "communities" -> DirectoryCategory.entries.filter { it.type == ItemType.COMMUNITY }
            group == "sites" -> DirectoryCategory.entries.filter { it.type == ItemType.SITE }
            else -> DirectoryCategory.entries
        }
    }
    val base = remember(app.catalog, scope) { app.catalog.listings.filter { it.category in scope } }
    var query by rememberSaveable { mutableStateOf("") }
    var chosen by rememberSaveable { mutableStateOf(emptySet<DirectoryCategory>()) }
    var facets by rememberSaveable { mutableStateOf(emptyMap<Facet, String>()) }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    val results = remember(base, query, chosen, facets) { base.filtered(query, chosen, facets) }
    val clear = { query = ""; chosen = emptySet(); facets = emptyMap() }
    val setFacet = { facet: Facet, value: String? -> facets = if (value == null) facets - facet else facets + (facet to value) }
    val title = when {
        single != null -> single.label.text()
        group == "communities" -> stringResource(R.string.topic_communities)
        group == "sites" -> stringResource(R.string.topic_sites)
        else -> stringResource(R.string.community_directory)
    }

    Page(title, if (group == null) stringResource(R.string.directory_subtitle) else null, showBack = group != null) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SearchField(query, { query = it }, stringResource(R.string.search_directory), Modifier.weight(1f))
                Surface(onClick = { showFilters = true }, shape = MaterialTheme.shapes.small, color = Brand.Leaf, modifier = Modifier.size(54.dp)) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Tune, stringResource(R.string.all_filters), tint = Brand.ForestDeep) }
                }
            }
        }
        if (scope.size > 1) item {
            val quick = if (group == null) quickCategories else scope
            val options = listOf<DirectoryCategory?>(null) + (quick + chosen.filter { it !in quick }).alphabetical { it.label.text() }
            ChipRow(options, if (chosen.size == 1) chosen.first() else null, { it?.label?.text() ?: stringResource(R.string.all) }) { chosen = setOfNotNull(it) }
        }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(Facet.COUNTRY, Facet.CITY, Facet.SPECIALTY).forEach { FacetDropdown(it, base, facets[it], { value -> setFacet(it, value) }, Modifier.weight(1f).widthIn(min = 108.dp)) }
            }
        }
        if (query.isNotBlank() || chosen.isNotEmpty() || facets.isNotEmpty()) item {
            SectionHeading(stringResource(R.string.results_count, results.size), stringResource(R.string.clear_filters), clear)
        }
        if (results.isEmpty()) item { EmptyState(stringResource(R.string.no_listings), stringResource(R.string.no_results_body), Art.BOHIO, stringResource(R.string.clear_filters), clear) }
        items(results, key = { it.id }) { ListingCard(it) }
        item { SecondaryButton(stringResource(R.string.suggest_listing)) { app.go("feedback/suggest/general") } }
    }
    if (showFilters) FilterSheet(base, scope, chosen, { chosen = it }, facets, setFacet, results.size, clear) { showFilters = false }
}

@Composable
private fun FacetDropdown(facet: Facet, listings: List<Listing>, value: String?, onChange: (String?) -> Unit, modifier: Modifier = Modifier) {
    val options = listings.flatMap { it.facet(facet) }.distinctBy { it.en }.map { it.en to it.text() }.sortedBy { it.second }
    FilterDropdown(stringResource(facet.label), value, options, onChange, modifier)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FilterSheet(
    listings: List<Listing>, categories: List<DirectoryCategory>, chosen: Set<DirectoryCategory>, onChosen: (Set<DirectoryCategory>) -> Unit,
    facets: Map<Facet, String>, onFacet: (Facet, String?) -> Unit, count: Int, onClear: () -> Unit, onClose: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Brand.Ivory) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SectionHeading(stringResource(R.string.all_filters), stringResource(R.string.clear_filters), onClear)
            Facet.entries.forEach { facet ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(facet.label), style = MaterialTheme.typography.labelMedium, color = Brand.InkSoft)
                    FacetDropdown(facet, listings, facets[facet], { onFacet(facet, it) }, Modifier.fillMaxWidth())
                }
            }
            if (categories.size > 1) {
                Text(stringResource(R.string.categories), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.alphabetical { it.label.text() }.forEach { FilterChip(selected = it in chosen, onClick = { onChosen(if (it in chosen) chosen - it else chosen + it) }, label = { Text(it.label.text()) }) }
                }
            }
            PrimaryButton(stringResource(R.string.show_results, count), onClick = onClose)
        }
    }
}

private class CategoryLink(val art: Art, val label: String, val route: String, val detail: String? = null)

@Composable
fun CategoriesScreen() {
    val app = LocalApp.current
    val directory = (DirectoryCategory.entries.map { CategoryLink(it.art, it.label.text(), "browse/${it.name}") } +
        CategoryLink(Art.HEALTHCARE, stringResource(R.string.topic_healthcare), "healthcare", stringResource(R.string.health_title)))
        .alphabetical { it.label }
    val library = (LearnSection.entries.map { CategoryLink(it.art, it.label.text(), "section/${it.name}") } + listOf(
        CategoryLink(Art.POTTERY, stringResource(R.string.dictionary), "language"),
        CategoryLink(Art.BOOK, stringResource(R.string.topic_books), "books"),
        CategoryLink(Art.GRADCAP, stringResource(R.string.higher_education), "highered"),
    )).alphabetical { it.label }
    Page(stringResource(R.string.all_categories), showBack = true) {
        item { SectionHeading(stringResource(R.string.tab_directory)) }
        items(directory, key = { it.route }) { LinkRow(it.art, it.label, it.detail, onClick = { app.go(it.route) }) }
        item { SectionHeading(stringResource(R.string.library)) }
        items(library, key = { it.route }) { LinkRow(it.art, it.label, it.detail, onClick = { app.go(it.route) }) }
    }
}
