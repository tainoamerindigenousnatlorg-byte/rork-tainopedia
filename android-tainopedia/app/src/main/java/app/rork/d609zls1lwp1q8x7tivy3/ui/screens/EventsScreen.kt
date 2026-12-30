package app.rork.d609zls1lwp1q8x7tivy3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.rork.d609zls1lwp1q8x7tivy3.R
import app.rork.d609zls1lwp1q8x7tivy3.data.*
import app.rork.d609zls1lwp1q8x7tivy3.domain.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.LocalApp
import app.rork.d609zls1lwp1q8x7tivy3.ui.alphabetical
import app.rork.d609zls1lwp1q8x7tivy3.ui.components.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.currentLocale
import app.rork.d609zls1lwp1q8x7tivy3.ui.formatDateRange
import app.rork.d609zls1lwp1q8x7tivy3.ui.text
import app.rork.d609zls1lwp1q8x7tivy3.ui.theme.Brand
import java.time.LocalDate

private enum class DateFilter(val label: Int) { CALENDAR(R.string.dates_calendar), NEXT_30(R.string.dates_30), NEXT_90(R.string.dates_90), ALL(R.string.dates_all) }

@Composable
fun EventsScreen() {
    val app = LocalApp.current
    val events = app.catalog.events
    val today = remember { LocalDate.now() }
    var query by rememberSaveable { mutableStateOf("") }
    var week by rememberSaveable { mutableStateOf(false) }
    var category by rememberSaveable { mutableStateOf<EventCategory?>(null) }
    var place by rememberSaveable { mutableStateOf<String?>(null) }
    var dates by rememberSaveable { mutableStateOf(DateFilter.CALENDAR) }
    var day by rememberSaveable { mutableStateOf<LocalDate?>(null) }
    var anchor by rememberSaveable { mutableStateOf(events.filter { it.isFeatured && !it.end.isBefore(today) }.minOfOrNull { it.start } ?: today) }

    val filtered = remember(events, query, category, place) {
        events.filter { (category == null || it.category == category) && (place == null || it.location.en == place) && matches(query, it.title.searchable, it.location.searchable, it.host.searchable, it.category.label.searchable, it.description.searchable) }.sortedBy { it.start }
    }
    val first = if (week) anchor.weekStart() else anchor.withDayOfMonth(1)
    val last = if (week) first.plusDays(6) else first.plusMonths(1).minusDays(1)
    val picked = day
    val shown = filtered.filter {
        when {
            picked != null -> it.isOn(picked)
            dates == DateFilter.NEXT_30 -> it.overlaps(today, today.plusDays(30))
            dates == DateFilter.NEXT_90 -> it.overlaps(today, today.plusDays(90))
            // Words typed in search look through every date, not only the visible month.
            dates == DateFilter.ALL || query.isNotBlank() -> true
            else -> it.overlaps(first, last)
        }
    }
    val locale = currentLocale()

    Page(stringResource(R.string.tab_events)) {
        item { SearchField(query, { query = it }, stringResource(R.string.search_events)) }
        item { Segmented(listOf(false, true), week, { stringResource(if (it) R.string.week else R.string.month) }) { week = it; day = null } }
        item { ChipRow(listOf<EventCategory?>(null) + EventCategory.entries.alphabetical { it.label.text() }, category, { it?.label?.text() ?: stringResource(R.string.all) }) { category = it } }
        item {
            CalendarCard(
                anchor = anchor, week = week, onAnchor = { anchor = it; day = null; dates = DateFilter.CALENDAR },
                marked = { date -> filtered.any { it.isOn(date) } }, selected = { it == day },
                onDay = { day = if (day == it) null else it; anchor = it },
                describe = { date -> filtered.filter { it.isOn(date) }.map { it.title.text() }.joinToString() },
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterDropdown(stringResource(R.string.dates_calendar), dates.takeIf { it != DateFilter.CALENDAR }?.name, DateFilter.entries.drop(1).map { it.name to stringResource(it.label) }, { dates = it?.let(DateFilter::valueOf) ?: DateFilter.CALENDAR; day = null }, Modifier.weight(1f), stringResource(R.string.dates_calendar))
                FilterDropdown(stringResource(R.string.location), place, events.map { it.location }.distinctBy { it.en }.map { it.en to it.text() }.sortedBy { it.second }, { place = it }, Modifier.weight(1f))
            }
        }
        if (picked != null) item { SectionHeading(formatDateRange(picked, picked, locale), stringResource(R.string.clear_day)) { day = null } }
        if (shown.isEmpty()) item {
            EmptyState(stringResource(R.string.no_events), stringResource(R.string.no_events_body), Art.MUSIC, stringResource(R.string.show_all_events)) { query = ""; category = null; place = null; day = null; dates = DateFilter.ALL }
        }
        items(shown, key = { it.id }) { EventCard(it) }
    }
}

@Composable
fun EventScreen(id: String) {
    val app = LocalApp.current
    val event = app.catalog.events.firstOrNull { it.id == id } ?: return NotFound()
    Page(showBack = true) {
        item { ArtImage(event.art, Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(MaterialTheme.shapes.medium)) }
        item { DetailHeader(event.title.text(), event.category.label.text(), event.toItem().key) }
        item { TagRow { Tag(event.status.label.text()); if (event.isDemo) Tag(stringResource(R.string.demo), Brand.GoldSoft); VerificationTag(event.verification) } }
        item { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { EventFacts(event) } } }
        item { AddressCard(event.address, event.title.text()) }
        item { Text(event.description.text(), style = MaterialTheme.typography.bodyLarge) }
        item { FactCard(listOf(stringResource(R.string.admission) to event.admission?.text(), stringResource(R.string.registration) to (event.registrationUrl ?: stringResource(R.string.registration_none)))) }
        event.registrationUrl?.let { url -> item { SecondaryButton(stringResource(R.string.register), external = true) { app.openLink(url) } } }
        item { ContentActions(event.toItem().key) }
    }
}
