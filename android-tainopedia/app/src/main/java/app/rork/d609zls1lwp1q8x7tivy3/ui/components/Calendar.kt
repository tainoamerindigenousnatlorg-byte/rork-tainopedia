package app.rork.d609zls1lwp1q8x7tivy3.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.rork.d609zls1lwp1q8x7tivy3.R
import app.rork.d609zls1lwp1q8x7tivy3.ui.currentLocale
import app.rork.d609zls1lwp1q8x7tivy3.ui.formatDateRange
import app.rork.d609zls1lwp1q8x7tivy3.ui.theme.Brand
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle

fun LocalDate.weekStart(): LocalDate = minusDays((dayOfWeek.value % 7).toLong())

/** Month or week grid, Sunday first. [marked] days are gold; [selected] days carry a green ring. */
@Composable
fun CalendarCard(
    anchor: LocalDate, week: Boolean, onAnchor: (LocalDate) -> Unit, marked: (LocalDate) -> Boolean, selected: (LocalDate) -> Boolean,
    onDay: (LocalDate) -> Unit, enabled: (LocalDate) -> Boolean = { true }, describe: @Composable (LocalDate) -> String = { "" },
) {
    val locale = currentLocale()
    val first = if (week) anchor.weekStart() else anchor.withDayOfMonth(1)
    val title = if (week) formatDateRange(first, first.plusDays(6), locale)
    else DateTimeFormatter.ofPattern("LLLL yyyy", locale).format(anchor).replaceFirstChar { it.titlecase(locale) }
    val gridStart = first.weekStart()
    val rows = if (week) 1 else ((first.dayOfWeek.value % 7) + anchor.lengthOfMonth() + 6) / 7
    val cell = with(LocalDensity.current) { 46.dp + (4.dp * (fontScale - 1f).coerceAtLeast(0f)) }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 8.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onAnchor(if (week) anchor.minusWeeks(1) else anchor.withDayOfMonth(1).minusMonths(1)) }) {
                    Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, stringResource(if (week) R.string.previous_week else R.string.previous_month), Modifier.size(30.dp))
                }
                Text(title, Modifier.weight(1f), style = if (week) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall, color = Brand.ForestDeep, textAlign = TextAlign.Center)
                IconButton(onClick = { onAnchor(if (week) anchor.plusWeeks(1) else anchor.withDayOfMonth(1).plusMonths(1)) }) {
                    Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, stringResource(if (week) R.string.next_week else R.string.next_month), Modifier.size(30.dp))
                }
            }
            Row(Modifier.clearAndSetSemantics {}) {
                (0..6).forEach { i ->
                    val day = DayOfWeek.of(if (i == 0) 7 else i)
                    Text(day.getDisplayName(TextStyle.NARROW, locale), Modifier.weight(1f).padding(vertical = 6.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium, color = Brand.InkSoft)
                }
            }
            repeat(rows) { row ->
                Row {
                    repeat(7) { column ->
                        val date = gridStart.plusDays((row * 7 + column).toLong())
                        if (!week && date.month != anchor.month) Box(Modifier.weight(1f).height(cell))
                        else DayCell(date, marked(date), selected(date), enabled(date), "${formatDateRange(date, date, locale)}. ${describe(date)}", Modifier.weight(1f).height(cell)) { onDay(date) }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(date: LocalDate, marked: Boolean, selected: Boolean, enabled: Boolean, description: String, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.clip(CircleShape).clickable(enabled = enabled, role = Role.Button, onClick = onClick).semantics { contentDescription = description; this.selected = selected },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(42.dp).background(if (marked) Brand.Gold else Color.Transparent, CircleShape).border(if (selected) 2.5.dp else 0.dp, if (selected) Brand.Forest else Color.Transparent, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("${date.dayOfMonth}", Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.titleSmall, color = if (enabled) Brand.Ink else Brand.Ink.copy(alpha = .35f))
        }
    }
}
