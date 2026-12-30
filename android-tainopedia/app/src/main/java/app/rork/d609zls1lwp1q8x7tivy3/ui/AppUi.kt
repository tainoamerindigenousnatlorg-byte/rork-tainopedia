package app.rork.d609zls1lwp1q8x7tivy3.ui

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import app.rork.d609zls1lwp1q8x7tivy3.R
import app.rork.d609zls1lwp1q8x7tivy3.data.Art
import app.rork.d609zls1lwp1q8x7tivy3.data.Catalog
import app.rork.d609zls1lwp1q8x7tivy3.data.GeoPoint
import app.rork.d609zls1lwp1q8x7tivy3.data.LText
import app.rork.d609zls1lwp1q8x7tivy3.data.SitePhoto
import java.text.Collator
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** What every screen needs: content, bookmarks and navigation, without knowing where they come from. */
class AppUi(
    val catalog: Catalog,
    val saved: List<String>,
    val adTurn: Int,
    val go: (String) -> Unit,
    val back: () -> Unit,
    val toggleSaved: (String) -> Unit,
    val message: (String) -> Unit,
    val openLink: (String) -> Unit,
)

val LocalApp = compositionLocalOf<AppUi> { error("AppUi is provided by AppShell") }

@Composable
fun currentLocale(): Locale = LocalConfiguration.current.locales[0]

@Composable
fun LText.text(): String = inLanguage(currentLocale().language)

/** Orders by the label people read, in their language, so accented letters sort where they expect. */
@Composable
inline fun <T> Iterable<T>.alphabetical(label: @Composable (T) -> String): List<T> {
    val collator = Collator.getInstance(currentLocale())
    return map { it to label(it) }.sortedWith { a, b -> collator.compare(a.second, b.second) }.map { it.first }
}

val Art.drawable: Int
    get() = when (this) {
        Art.BOHIO -> R.drawable.emblem_bohio
        Art.STONE -> R.drawable.emblem_stone
        Art.POTTERY -> R.drawable.emblem_pottery
        Art.CEIBA -> R.drawable.emblem_ceiba
        Art.BOOK -> R.drawable.emblem_book
        Art.GRADCAP -> R.drawable.emblem_gradcap
        Art.HARVEST -> R.drawable.emblem_harvest
        Art.MAP -> R.drawable.emblem_map
        Art.MUSIC -> R.drawable.emblem_music
        Art.JEWELRY -> R.drawable.emblem_jewelry
        Art.SCROLL -> R.drawable.emblem_scroll
        Art.HEALTHCARE -> R.drawable.emblem_healthcare
        Art.VALLEY -> R.drawable.photo_valley
        Art.COAST -> R.drawable.photo_coast
        Art.CRAFT -> R.drawable.photo_craft
        Art.CONUCO -> R.drawable.art_conuco
        Art.LIBRARY -> R.drawable.art_library
        Art.CAMPUS_A -> R.drawable.campus_a
        Art.CAMPUS_B -> R.drawable.campus_b
        Art.CAMPUS_C -> R.drawable.campus_c
    }

val SitePhoto.drawable: Int
    get() = when (this) {
        SitePhoto.CAGUANA -> R.drawable.site_caguana
        SitePhoto.TIBES -> R.drawable.site_tibes
        SitePhoto.AMERICAN_INDIAN_MUSEUM -> R.drawable.site_nmai
        SitePhoto.HOMBRE_DOMINICANO -> R.drawable.site_hombre_dominicano
    }

/** The in-app guidance page for an address. Addresses hold commas, "&" and accents, so every part is encoded. */
fun directionsRoute(address: String, name: String? = null, point: GeoPoint? = null): String =
    "directions?address=${Uri.encode(address)}&name=${Uri.encode(name.orEmpty())}&point=${point?.let { "${it.latitude}_${it.longitude}" }.orEmpty()}"

/** Scenes fill their frame; emblems sit inside it. */
val Art.isScene get() = this >= Art.VALLEY

fun formatDateRange(start: LocalDate, end: LocalDate, locale: Locale): String {
    val spanish = locale.language == "es"
    val full = DateTimeFormatter.ofPattern(if (spanish) "d 'de' MMMM 'de' yyyy" else "MMMM d, yyyy", locale)
    if (start == end) return full.format(start)
    if (start.month == end.month && start.year == end.year) {
        val month = DateTimeFormatter.ofPattern("MMMM", locale).format(start)
        return if (spanish) "${start.dayOfMonth}–${end.dayOfMonth} de $month de ${start.year}" else "$month ${start.dayOfMonth}–${end.dayOfMonth}, ${start.year}"
    }
    return "${full.format(start)} – ${full.format(end)}"
}
