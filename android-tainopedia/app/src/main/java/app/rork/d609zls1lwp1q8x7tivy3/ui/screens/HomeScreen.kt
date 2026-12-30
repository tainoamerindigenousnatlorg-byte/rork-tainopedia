package app.rork.d609zls1lwp1q8x7tivy3.ui.screens

import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.rork.d609zls1lwp1q8x7tivy3.R
import app.rork.d609zls1lwp1q8x7tivy3.data.*
import app.rork.d609zls1lwp1q8x7tivy3.domain.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.LocalApp
import app.rork.d609zls1lwp1q8x7tivy3.ui.alphabetical
import app.rork.d609zls1lwp1q8x7tivy3.ui.components.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.text
import app.rork.d609zls1lwp1q8x7tivy3.ui.theme.Brand
import app.rork.d609zls1lwp1q8x7tivy3.ui.theme.Serif
import java.time.LocalDate
import kotlinx.coroutines.delay

private enum class Topic(val label: Int, val art: Art, val route: String) {
    COMMUNITIES(R.string.topic_communities, Art.BOHIO, "browse/communities"),
    SITES(R.string.topic_sites, Art.STONE, "browse/sites"),
    LANGUAGE(R.string.topic_language, Art.POTTERY, "language"),
    GENEALOGY(R.string.topic_genealogy, Art.CEIBA, "section/GENEALOGY"),
    BOOKS(R.string.topic_books, Art.BOOK, "books"),
    EDUCATION(R.string.topic_education, Art.GRADCAP, "highered"),
    HEALTHCARE(R.string.topic_healthcare, Art.HEALTHCARE, "healthcare"),
}

@Composable
fun HomeScreen() {
    val app = LocalApp.current
    val catalog = app.catalog
    val today = remember { LocalDate.now() }
    val slides = remember(catalog) { Advertising.slides(catalog.slides, catalog.campaigns, today, app.adTurn) }
    val communities = remember(catalog) { catalog.listings.filter { it.communityId != null } }
    val upcoming = remember(catalog) { catalog.events.filter { !it.end.isBefore(today) }.sortedWith(compareBy({ !it.isFeatured }, { it.start })).take(3) }
    val recent = remember(catalog) { catalog.resources.sortedByDescending { it.addedOn }.take(3) }
    Page {
        item { SearchLauncher(stringResource(R.string.search_app)) { app.go("search") } }
        item { Carousel(slides) }
        item { SectionHeading(stringResource(R.string.browse_by_topic), stringResource(R.string.view_all_categories)) { app.go("categories") } }
        item { TopicGrid() }
        catalog.words.firstOrNull { it.id == catalog.wordOfTheDayId }?.let { word -> item { WordOfTheDay(word) } }
        item { SectionHeading(stringResource(R.string.featured_communities), stringResource(R.string.see_all)) { app.go("browse/communities") } }
        items(communities, key = { "listing-${it.id}" }) { ListingCard(it) }
        item { SectionHeading(stringResource(R.string.upcoming_events), stringResource(R.string.see_all)) { app.go("events") } }
        upcoming.forEachIndexed { index, event -> item(key = "event-${event.id}") { if (index == 0) EventCard(event) else ItemRow(event.toItem()) } }
        item { SectionHeading(stringResource(R.string.recent_resources), stringResource(R.string.see_all)) { app.go("learn") } }
        items(recent, key = { "resource-${it.id}" }) { ItemRow(it.toItem()) { VerificationTag(it.verification) } }
    }
}

/** Turns by itself, and holds still while touched, when paused, with TalkBack or with animations turned off. */
@Composable
private fun Carousel(slides: List<Slide>) {
    if (slides.isEmpty()) return
    val app = LocalApp.current
    val context = LocalContext.current
    val still = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f ||
            context.getSystemService(AccessibilityManager::class.java)?.isTouchExplorationEnabled == true
    }
    var paused by rememberSaveable { mutableStateOf(still) }
    val loops = if (slides.size > 1) 400 else 1
    val pager = rememberPagerState(initialPage = slides.size * (loops / 2)) { slides.size * loops }
    val dragged by pager.interactionSource.collectIsDraggedAsState()
    LaunchedEffect(pager.settledPage, dragged, paused) {
        if (!dragged && !paused && pager.settledPage < pager.pageCount - 1) {
            delay(6_000)
            pager.animateScrollToPage(pager.settledPage + 1)
        }
    }
    Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(MaterialTheme.shapes.medium)) {
        HorizontalPager(pager, Modifier.fillMaxSize()) { page ->
            val slide = slides[page % slides.size]
            Box(Modifier.fillMaxSize().clickableRole { app.go(slide.route) }) {
                ArtImage(slide.art, Modifier.fillMaxSize())
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(.35f to Color.Transparent, 1f to Brand.ForestDeep.copy(alpha = .9f))))
                if (slide.sponsored) Tag(stringResource(R.string.sponsored), Brand.GoldSoft, Modifier.align(Alignment.TopStart).padding(12.dp))
                Column(Modifier.align(Alignment.BottomStart).padding(start = 18.dp, end = 56.dp, bottom = 34.dp)) {
                    Text(slide.headline.text(), style = MaterialTheme.typography.headlineSmall, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(slide.line.text(), style = MaterialTheme.typography.bodyLarge, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        if (slides.size > 1) {
            Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                slides.indices.forEach { Box(Modifier.size(10.dp).background(if (it == pager.currentPage % slides.size) Brand.Gold else Color.White.copy(alpha = .6f), CircleShape)) }
            }
            IconButton(onClick = { paused = !paused }, modifier = Modifier.align(Alignment.BottomEnd)) {
                Icon(if (paused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause, stringResource(if (paused) R.string.carousel_play else R.string.carousel_pause), tint = Color.White)
            }
        }
    }
}

@Composable
private fun TopicGrid() {
    val app = LocalApp.current
    val columns = if (LocalDensity.current.fontScale > 1.3f) 2 else 3
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Topic.entries.alphabetical { stringResource(it.label) }.chunked(columns).forEach { row ->
            Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { topic ->
                    Card(Modifier.weight(1f).fillMaxHeight(), onClick = { app.go(topic.route) }) {
                        ArtImage(topic.art, Modifier.fillMaxWidth().height(98.dp).padding(start = 6.dp, end = 6.dp, top = 6.dp))
                        Text(stringResource(topic.label), Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 10.dp), style = MaterialTheme.typography.titleMedium.copy(fontSize = MaterialTheme.typography.titleSmall.fontSize), color = Brand.ForestDeep, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
fun WordOfTheDay(word: WordEntry) {
    val app = LocalApp.current
    val roomy = LocalDensity.current.fontScale <= 1.3f
    Card(Modifier.fillMaxWidth(), onClick = { app.go("word/${word.id}") }) {
        Box(Modifier.fillMaxWidth()) {
            if (roomy) Box(Modifier.matchParentSize(), contentAlignment = Alignment.CenterEnd) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(.6f)) {
                    ArtImage(Art.CONUCO, Modifier.fillMaxSize())
                    Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(0f to Brand.Paper, .55f to Color.Transparent)))
                }
            }
            Column(Modifier.fillMaxWidth(if (roomy) .62f else .8f).padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(stringResource(R.string.word_of_the_day), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, color = Brand.ForestDeep)
                Text(word.word, style = MaterialTheme.typography.displaySmall, color = Brand.ForestDeep)
                Text(word.phonetic, style = MaterialTheme.typography.titleMedium.copy(fontFamily = Serif, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Normal))
                Text(LText(word.english, word.spanish).text(), style = MaterialTheme.typography.bodyMedium)
            }
            AudioButton(word, Modifier.align(Alignment.TopEnd).padding(10.dp))
        }
    }
}

/** Approved recordings do not exist yet, so the control explains that instead of playing a synthetic voice. */
@Composable
fun AudioButton(word: WordEntry, modifier: Modifier = Modifier) {
    val app = LocalApp.current
    val none = stringResource(R.string.audio_unavailable)
    Surface(onClick = { word.audioUrl?.let(app.openLink) ?: app.message(none) }, modifier = modifier.size(50.dp), shape = CircleShape, color = Brand.ForestDeep) {
        Box(contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Outlined.VolumeUp, stringResource(R.string.audio_button, word.word), tint = Brand.Paper) }
    }
}
