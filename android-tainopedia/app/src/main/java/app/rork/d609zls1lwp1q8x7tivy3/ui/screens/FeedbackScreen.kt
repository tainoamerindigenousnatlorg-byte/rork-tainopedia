package app.rork.d609zls1lwp1q8x7tivy3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.rork.d609zls1lwp1q8x7tivy3.R
import app.rork.d609zls1lwp1q8x7tivy3.data.*
import app.rork.d609zls1lwp1q8x7tivy3.domain.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.LocalApp
import app.rork.d609zls1lwp1q8x7tivy3.ui.alphabetical
import app.rork.d609zls1lwp1q8x7tivy3.ui.components.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.text

private enum class Form(val id: String, val title: Int, val intro: Int, val isListing: Boolean = false) {
    SUGGEST("suggest", R.string.suggest_listing, R.string.form_suggest_intro, true),
    SUBMIT("submit", R.string.submit_listing, R.string.form_submit_intro, true),
    CORRECTION("correction", R.string.form_correction, R.string.form_correction_intro),
    REPORT("report", R.string.form_report, R.string.form_report_intro),
    REMOVAL("removal", R.string.form_removal, R.string.form_removal_intro),
}

/** Checks what was typed, then says plainly that nothing left the phone. The shared backend adds the real send. */
@Composable
fun FeedbackScreen(kind: String, subject: String) {
    val app = LocalApp.current
    val form = Form.entries.firstOrNull { it.id == kind } ?: return NotFound()
    val item = remember(subject) { app.catalog.items().firstOrNull { it.key == subject } }
    var name by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(subject.takeIf { it == ItemType.HEALTHCARE.name }) }
    var place by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var source by rememberSaveable { mutableStateOf("") }
    var details by rememberSaveable { mutableStateOf("") }
    var tried by rememberSaveable { mutableStateOf(false) }
    var done by rememberSaveable { mutableStateOf(false) }
    val required = stringResource(R.string.required)
    val valid = details.isNotBlank() && (!form.isListing || (name.isNotBlank() && category != null))

    Page(stringResource(form.title), item?.title?.text(), showBack = true) {
        if (done) {
            item { Box(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) { EmptyState(stringResource(R.string.form_done), stringResource(R.string.form_done_body), Art.SCROLL, stringResource(R.string.back), app.back) } }
            return@Page
        }
        item { Text(stringResource(form.intro), style = MaterialTheme.typography.bodyLarge) }
        item { Notice(stringResource(R.string.form_demo)) }
        if (form.isListing) {
            item { FormField(stringResource(R.string.field_name), name, { name = it }, error = required.takeIf { tried && name.isBlank() }) }
            item {
                Column {
                    FilterDropdown(stringResource(R.string.field_category), category, (DirectoryCategory.entries.map { it.name to it.label.text() } + (ItemType.HEALTHCARE.name to ItemType.HEALTHCARE.label.text())).alphabetical { it.second }, { category = it }, Modifier.fillMaxWidth(), stringResource(R.string.field_category))
                    if (tried && category == null) Text(required, Modifier.padding(start = 16.dp, top = 4.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
            item { FormField(stringResource(R.string.field_place), place, { place = it }) }
            item {
                Column {
                    FormField(stringResource(R.string.field_address), address, { address = it })
                    if (address.isNotBlank()) AddressLink(address.trim(), name.trim().ifBlank { null })
                }
            }
        }
        item { FormField(stringResource(if (form.isListing) R.string.field_about else R.string.field_details), details, { details = it }, lines = 5, error = required.takeIf { tried && details.isBlank() }) }
        if (form.isListing || form == Form.CORRECTION) item { FormField(stringResource(R.string.field_source), source, { source = it }, lines = 2) }
        item { PrimaryButton(stringResource(R.string.form_check)) { tried = true; done = valid } }
    }
}
