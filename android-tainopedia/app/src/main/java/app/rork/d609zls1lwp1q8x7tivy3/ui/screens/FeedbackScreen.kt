package app.rork.d609zls1lwp1q8x7tivy3.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.rork.d609zls1lwp1q8x7tivy3.R
import app.rork.d609zls1lwp1q8x7tivy3.data.*
import app.rork.d609zls1lwp1q8x7tivy3.domain.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.LocalApp
import app.rork.d609zls1lwp1q8x7tivy3.ui.SubmissionViewModel
import app.rork.d609zls1lwp1q8x7tivy3.ui.alphabetical
import app.rork.d609zls1lwp1q8x7tivy3.ui.components.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.currentLocale
import app.rork.d609zls1lwp1q8x7tivy3.ui.formatDateRange
import app.rork.d609zls1lwp1q8x7tivy3.ui.text
import app.rork.d609zls1lwp1q8x7tivy3.ui.theme.Brand
import org.koin.androidx.compose.koinViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** Everything a visitor can send, listed by its name in the reader's language. */
@Composable
fun SubmitScreen() {
    val app = LocalApp.current
    val types = SubmissionType.entries.alphabetical { it.label.text() }
    Page(stringResource(R.string.submit_listing), stringResource(R.string.submit_choose), showBack = true) {
        item { Notice(stringResource(R.string.submit_review_note)) }
        items(types, key = { it.code }) { type -> LinkRow(null, type.label.text(), onClick = { app.go("feedback/${type.code}/general") }) }
    }
}

/** One form for every category. It reports success only when the database has answered with a reference. */
@Composable
fun FeedbackScreen(kind: String, subject: String) {
    val app = LocalApp.current
    val type = SubmissionType.entries.firstOrNull { it.code == kind } ?: return NotFound()
    val model: SubmissionViewModel = koinViewModel()
    val item = remember(subject) { app.catalog.items().firstOrNull { it.key == subject } }
    val itemTitle = item?.title?.text()
    LaunchedEffect(Unit) { model.prefill(itemTitle.takeIf { SubmitField.TITLE in type.fields }) }
    val language = if (currentLocale().language == "es") "es" else "en"
    var leaving by rememberSaveable { mutableStateOf(false) }
    val leave = { if (model.isDirty) leaving = true else app.back() }
    BackHandler(enabled = model.isDirty) { leaving = true }
    if (leaving) LeaveDialog(onStay = { leaving = false }, onLeave = { leaving = false; app.back() })

    val missing = model.missing(type)
    val wrong = model.wrong(type)
    Page(type.label.text(), itemTitle, showBack = true, onBack = leave) {
        val reference = model.reference
        if (reference != null) {
            item { Accepted(reference, app.back) }
            return@Page
        }
        if (model.mode == "closed") item { Notice(stringResource(R.string.submit_closed)) }
        if (model.mode == "testing") item { Notice(stringResource(R.string.submit_testing)) }
        item { Text(stringResource(R.string.submit_review_note), style = MaterialTheme.typography.bodyLarge) }
        item { Notice(stringResource(R.string.submit_protected)) }
        type.caution?.let { caution -> item { Notice(caution.text()) } }
        item { RequiredProgress(type.required.size - missing.size, type.required.size) }
        FormSection.entries.forEach { section ->
            val fields = type.fields.filter { it.section == section }
            if (fields.isEmpty()) return@forEach
            item(key = section.name) { Text(section.label.text(), Modifier.padding(top = 8.dp).semantics { heading() }, style = MaterialTheme.typography.titleLarge, color = Brand.ForestDeep) }
            if (section == FormSection.SUBMITTER) item(key = "submitter-note") { Text(stringResource(R.string.submit_about_you), style = MaterialTheme.typography.bodyMedium, color = Brand.InkSoft) }
            items(fields, key = { it.key }) { field ->
                val error = when {
                    model.values[field.key].orEmpty().trim().length > field.max -> stringResource(R.string.submit_too_long, field.max)
                    model.problem?.field == field.key -> stringResource(R.string.submit_check_field)
                    !model.tried -> null
                    field in missing -> stringResource(R.string.required)
                    field in wrong -> wrongText(field)
                    else -> null
                }
                FieldEditor(type, field, model.values[field.key].orEmpty(), error, !model.isSending) { model.edit(field, it) }
            }
        }
        item(key = "privacy") { PrivacyNote { app.go("menu/privacy") } }
        item(key = "consent") { Consent(model.consent, model.tried && !model.consent, model::agree) }
        val failed = model.problem
        val incomplete = model.tried && (missing.isNotEmpty() || wrong.isNotEmpty() || !model.consent)
        if (failed != null || incomplete) item(key = "problem") {
            val labels = (type.fields.filter { it in missing || it in wrong }).map { type.labelOf(it).text() }
            val words = when {
                failed != null -> stringResource(problemText(failed.code))
                labels.isEmpty() -> stringResource(R.string.submit_need_consent)
                else -> stringResource(R.string.submit_fix, labels.joinToString(", "))
            }
            Text(words, Modifier.semantics { liveRegion = LiveRegionMode.Assertive }, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
        }
        if (model.isSending) item(key = "sending") {
            Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                Text(stringResource(R.string.submit_sending), style = MaterialTheme.typography.bodyMedium)
            }
        }
        item(key = "send") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val words = if (failed != null && failed.code in retryable) R.string.submit_retry else R.string.submit_send
                PrimaryButton(stringResource(words), enabled = !model.isSending && model.mode != "closed") { model.send(type, item?.key, language) }
                SecondaryButton(stringResource(R.string.submit_cancel), onClick = leave)
            }
        }
    }
}

private val retryable = setOf("offline", "server", "rate_limited")

private fun problemText(code: String): Int = when (code) {
    "offline" -> R.string.submit_offline
    "closed" -> R.string.submit_closed
    "duplicate" -> R.string.submit_duplicate
    "rate_limited" -> R.string.submit_limited
    "sensitive" -> R.string.submit_sensitive
    "links" -> R.string.submit_links
    "server" -> R.string.submit_failed
    else -> R.string.submit_check_marked
}

@Composable
private fun wrongText(field: SubmitField): String = stringResource(
    when (field.input) {
        FieldInput.EMAIL -> R.string.submit_bad_email
        FieldInput.PHONE -> R.string.submit_bad_phone
        FieldInput.LINK -> R.string.submit_bad_link
        FieldInput.LINKS -> R.string.submit_bad_links
        FieldInput.DATE -> R.string.submit_bad_dates
        else -> R.string.submit_check_field
    },
)

@Composable
private fun RequiredProgress(done: Int, total: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(stringResource(R.string.submit_progress, done, total), style = MaterialTheme.typography.labelLarge)
        LinearProgressIndicator(progress = { if (total == 0) 1f else done / total.toFloat() }, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun FieldEditor(type: SubmissionType, field: SubmitField, value: String, error: String?, enabled: Boolean, onChange: (String) -> Unit) {
    val name = type.labelOf(field).text()
    val label = if (field in type.required) stringResource(R.string.submit_required_label, name) else name
    when {
        field.options.isNotEmpty() -> Labeled(label, error) {
            val options = field.options.map { it.first to it.second.text() }
            val ordered = if (field == SubmitField.LISTING_CATEGORY) options.alphabetical { it.second } else options
            val choose = stringResource(R.string.submit_choose_one)
            FilterDropdown(choose, value.ifEmpty { null }, ordered, { if (enabled) onChange(it.orEmpty()) }, Modifier.fillMaxWidth(), choose)
        }
        field.input == FieldInput.DATE -> Labeled(label, error) { DateField(value, enabled, onChange) }
        else -> FormField(
            label, value, onChange, error = error,
            lines = when (field.input) { FieldInput.LONG -> 4; FieldInput.LINKS -> 2; else -> 1 },
            keyboard = when (field.input) {
                FieldInput.EMAIL -> KeyboardOptions(keyboardType = KeyboardType.Email)
                FieldInput.PHONE -> KeyboardOptions(keyboardType = KeyboardType.Phone)
                // The web keyboard has no new-line key on some phones, so lists of links keep the normal one.
                FieldInput.LINK -> KeyboardOptions(keyboardType = KeyboardType.Uri)
                FieldInput.LINKS -> KeyboardOptions(capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false)
                FieldInput.LONG -> KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                else -> KeyboardOptions(capitalization = KeyboardCapitalization.Words)
            },
        )
    }
}

@Composable
private fun Labeled(label: String, error: String?, content: @Composable () -> Unit) {
    Column(Modifier.semantics(mergeDescendants = false) {}, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        content()
        if (error != null) Text(error, Modifier.padding(start = 16.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateField(value: String, enabled: Boolean, onChange: (String) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    val date = remember(value) { runCatching { LocalDate.parse(value) }.getOrNull() }
    Surface(onClick = { open = true }, enabled = enabled, shape = MaterialTheme.shapes.small, color = if (date != null) Brand.Leaf else Brand.Paper, border = BorderStroke(1.dp, Brand.Hairline), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.heightIn(min = 50.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(date?.let { formatDateRange(it, it, currentLocale()) } ?: stringResource(R.string.submit_choose_date), Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
            Icon(Icons.Outlined.CalendarMonth, null, Modifier.size(22.dp))
        }
    }
    if (open) {
        // The picker counts days in UTC.
        val picker = rememberDatePickerState(initialSelectedDateMillis = date?.atStartOfDay()?.toInstant(ZoneOffset.UTC)?.toEpochMilli())
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = {
                TextButton(onClick = {
                    onChange(picker.selectedDateMillis?.let { Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString() }.orEmpty())
                    open = false
                }) { Text(stringResource(R.string.submit_use_date)) }
            },
            dismissButton = { TextButton(onClick = { open = false }) { Text(stringResource(R.string.submit_cancel)) } },
        ) { DatePicker(picker) }
    }
}

@Composable
private fun PrivacyNote(onOpen: () -> Unit) {
    Column {
        Text(stringResource(R.string.submit_privacy_title), Modifier.padding(top = 8.dp).semantics { heading() }, style = MaterialTheme.typography.titleLarge, color = Brand.ForestDeep)
        Text(stringResource(R.string.privacy_forms), Modifier.padding(top = 6.dp), style = MaterialTheme.typography.bodyMedium)
        TextButton(onClick = onOpen, contentPadding = PaddingValues(vertical = 12.dp)) { Text(stringResource(R.string.privacy)) }
    }
}

@Composable
private fun Consent(checked: Boolean, isMissing: Boolean, onChange: (Boolean) -> Unit) {
    Column {
        Row(
            Modifier.fillMaxWidth().toggleable(checked, role = Role.Checkbox, onValueChange = onChange).heightIn(min = 48.dp).padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Checkbox(checked, onCheckedChange = null)
            Text(stringResource(R.string.submit_consent), style = MaterialTheme.typography.bodyLarge)
        }
        if (isMissing) Text(stringResource(R.string.required), Modifier.padding(start = 36.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun Accepted(reference: String, onDone: () -> Unit) {
    Column(Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ArtImage(Art.SCROLL, Modifier.size(130.dp))
        Text(stringResource(R.string.submit_success), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Text(stringResource(R.string.submit_reference), style = MaterialTheme.typography.labelLarge, color = Brand.InkSoft)
        SelectionContainer { Text(reference, style = MaterialTheme.typography.headlineMedium, color = Brand.ForestDeep) }
        Text(stringResource(R.string.submit_keep_reference), style = MaterialTheme.typography.bodyMedium, color = Brand.InkSoft, textAlign = TextAlign.Center)
        SecondaryButton(stringResource(R.string.back), onClick = onDone)
    }
}

@Composable
private fun LeaveDialog(onStay: () -> Unit, onLeave: () -> Unit) {
    AlertDialog(
        onDismissRequest = onStay,
        title = { Text(stringResource(R.string.submit_leave_title)) },
        text = { Text(stringResource(R.string.submit_leave_body)) },
        confirmButton = { TextButton(onClick = onLeave) { Text(stringResource(R.string.submit_leave)) } },
        dismissButton = { TextButton(onClick = onStay) { Text(stringResource(R.string.submit_stay)) } },
    )
}
