package app.rork.d609zls1lwp1q8x7tivy3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import app.rork.d609zls1lwp1q8x7tivy3.R
import app.rork.d609zls1lwp1q8x7tivy3.data.*
import app.rork.d609zls1lwp1q8x7tivy3.domain.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.LocalApp
import app.rork.d609zls1lwp1q8x7tivy3.ui.alphabetical
import app.rork.d609zls1lwp1q8x7tivy3.ui.components.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.text

@Composable
fun SearchScreen() {
    val app = LocalApp.current
    val all = remember(app.catalog) { app.catalog.items() }
    var query by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf<ItemType?>(null) }
    val idle = query.isBlank() && type == null
    val results = remember(all, query, type) { if (idle) emptyList() else all.search(query, type) }
    Page(stringResource(R.string.search), showBack = true) {
        item { SearchField(query, { query = it }, stringResource(R.string.search_app)) }
        item { ChipRow(listOf<ItemType?>(null) + ItemType.entries.alphabetical { it.label.text() }, type, { it?.label?.text() ?: stringResource(R.string.all) }) { type = it } }
        when {
            idle -> item { EmptyState(stringResource(R.string.search_start), stringResource(R.string.search_start_body), Art.CEIBA) }
            results.isEmpty() -> item { EmptyState(stringResource(R.string.no_results), stringResource(R.string.no_results_body), Art.STONE) }
            else -> item { SectionHeading(stringResource(R.string.results_count, results.size)) }
        }
        items(results, key = { it.key }) { ItemRow(it, "${it.type.label.text()} · ${it.subtitle.text()}") }
    }
}

@Composable
fun SavedScreen() {
    val app = LocalApp.current
    var query by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf<ItemType?>(null) }
    val saved = remember(app.catalog, app.saved) { app.catalog.items().associateBy { it.key }.let { byKey -> app.saved.asReversed().mapNotNull(byKey::get) } }
    val types = ItemType.entries.filter { kind -> saved.any { it.type == kind } }.alphabetical { it.label.text() }
    // A category disappears when its last item is removed, so fall back to everything.
    val active = type.takeIf { it in types }
    val groups = saved.search(query, active).groupBy { it.type }
    Page(stringResource(R.string.tab_saved), stringResource(R.string.saved_subtitle)) {
        if (saved.isEmpty()) {
            item { EmptyState(stringResource(R.string.nothing_saved), stringResource(R.string.nothing_saved_body), Art.BOOK, stringResource(R.string.browse_categories)) { app.go("categories") } }
        } else {
            item { SearchField(query, { query = it }, stringResource(R.string.search_saved)) }
            item { ChipRow(listOf<ItemType?>(null) + types, active, { it?.label?.text() ?: stringResource(R.string.all) }) { type = it } }
            if (groups.isEmpty()) item { EmptyState(stringResource(R.string.no_results), stringResource(R.string.no_results_body), Art.STONE) }
            types.forEach { kind ->
                val rows = groups[kind] ?: return@forEach
                item(key = "group-$kind") { SectionHeading(kind.label.text()) }
                items(rows, key = { it.key }) { ItemRow(it) }
            }
        }
    }
}
