package app.rork.d609zls1lwp1q8x7tivy3.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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

private fun Resource.matchesQuery(query: String) = matches(query, title.searchable, description.searchable, author, section.label.searchable, place?.searchable)

@Composable
fun LearnScreen(showBack: Boolean) {
    val app = LocalApp.current
    var query by rememberSaveable { mutableStateOf("") }
    val sections = LearnSection.entries.filter { matches(query, it.label.searchable) }.alphabetical { it.label.text() }
    val found = if (query.isBlank()) emptyList() else app.catalog.resources.filter { it.matchesQuery(query) }
    Page(stringResource(R.string.tab_learn), stringResource(R.string.learn_subtitle), showBack) {
        item { SearchField(query, { query = it }, stringResource(R.string.search_library)) }
        if (query.isBlank()) {
            item { LinkRow(Art.POTTERY, stringResource(R.string.dictionary), stringResource(R.string.dictionary_subtitle), onClick = { app.go("language") }) }
            item { LinkRow(Art.GRADCAP, stringResource(R.string.higher_education), stringResource(R.string.higher_subtitle), onClick = { app.go("highered") }) }
            item { SectionHeading(stringResource(R.string.library)) }
        } else if (sections.isEmpty() && found.isEmpty()) {
            item { EmptyState(stringResource(R.string.no_results), stringResource(R.string.no_results_body), Art.BOOK, stringResource(R.string.clear_search)) { query = "" } }
        }
        items(sections, key = { it.name }) { section ->
            val count = app.catalog.resources.count { it.section == section }
            LinkRow(section.art, section.label.text(), stringResource(R.string.entries_count, count), onClick = { app.go("section/${section.name}") })
        }
        if (found.isNotEmpty()) item { SectionHeading(stringResource(R.string.resources)) }
        items(found, key = { "r-${it.id}" }) { ItemRow(it.toItem()) { VerificationTag(it.verification) } }
    }
}

@Composable
fun SectionScreen(id: String) {
    val app = LocalApp.current
    val section = LearnSection.entries.firstOrNull { it.name == id } ?: return NotFound()
    val link = when (section) {
        LearnSection.LANGUAGE -> R.string.dictionary to "language"
        LearnSection.HIGHER_EDUCATION -> R.string.higher_education to "highered"
        LearnSection.LANDMARKS -> R.string.topic_sites to "browse/sites"
        LearnSection.GENEALOGY -> R.string.find_genealogists to "browse/GENEALOGIST"
        else -> null
    }
    val all = remember(app.catalog, section) { app.catalog.resources.filter { it.section == section } }
    ResourceList(section.label.text(), all, if (section == LearnSection.GENEALOGY) stringResource(R.string.dna_notice) else null, link?.let { stringResource(it.first) to it.second }, section.art)
}

@Composable
fun BooksScreen() {
    val app = LocalApp.current
    val books = remember(app.catalog) { app.catalog.resources.filter { it.isBook } }
    ResourceList(stringResource(R.string.topic_books), books, null, null, Art.BOOK)
}

@Composable
private fun ResourceList(title: String, all: List<Resource>, notice: String?, link: Pair<String, String>?, art: Art) {
    val app = LocalApp.current
    var query by rememberSaveable { mutableStateOf("") }
    val shown = all.filter { it.matchesQuery(query) }
    Page(title, showBack = true) {
        item { SearchField(query, { query = it }, stringResource(R.string.search_section)) }
        if (notice != null) item { Notice(notice) }
        if (link != null) item { LinkRow(art, link.first, onClick = { app.go(link.second) }) }
        if (shown.isEmpty()) item { EmptyState(stringResource(R.string.no_results), stringResource(R.string.no_results_body), art) }
        items(shown, key = { it.id }) { resource ->
            ItemRow(resource.toItem(), resource.author ?: resource.place?.text() ?: resource.section.label.text()) {
                TagRow { if (resource.isDemo) Tag(stringResource(R.string.demo), Brand.GoldSoft); VerificationTag(resource.verification) }
            }
        }
    }
}

@Composable
fun LanguageScreen() {
    val app = LocalApp.current
    var query by rememberSaveable { mutableStateOf("") }
    var kind by rememberSaveable { mutableStateOf<VocabularyClass?>(null) }
    val shown = app.catalog.words.filter { (kind == null || it.vocabulary == kind) && matches(query, it.word, it.english, it.spanish, it.alternatives.joinToString(" ")) }.sortedBy { it.word.normalized() }
    Page(stringResource(R.string.dictionary), stringResource(R.string.dictionary_subtitle), showBack = true) {
        item { SearchField(query, { query = it }, stringResource(R.string.search_words)) }
        item { ChipRow(listOf<VocabularyClass?>(null) + VocabularyClass.entries, kind, { it?.label?.text() ?: stringResource(R.string.all) }) { kind = it } }
        if (query.isBlank() && kind == null) app.catalog.words.firstOrNull { it.id == app.catalog.wordOfTheDayId }?.let { item { WordOfTheDay(it) } }
        item { Notice(stringResource(R.string.word_notice)) }
        if (shown.isEmpty()) item { EmptyState(stringResource(R.string.no_words), stringResource(R.string.no_words_body), Art.POTTERY) }
        items(shown, key = { it.id }) { word ->
            LinkRow(null, word.word, "${word.phonetic}\n${LText(word.english, word.spanish).text()}", onClick = { app.go("word/${word.id}") }) { BookmarkButton(word.toItem().key, word.word) }
        }
        item { LinkRow(Art.BOOK, LearnSection.LANGUAGE.label.text(), onClick = { app.go("section/LANGUAGE") }) }
    }
}

private enum class SchoolFilter(val label: Int, val kind: ProgramKind?) {
    ALL(R.string.all, null), DEGREES(R.string.degrees, ProgramKind.DEGREE), COURSES(R.string.courses, ProgramKind.COURSE), RESEARCH(R.string.research_groups, ProgramKind.RESEARCH),
    FUNDING(R.string.scholarships, ProgramKind.FUNDING), CREDENTIALS(R.string.credentials, ProgramKind.CREDENTIAL), TEACHING(R.string.teaching_resources, ProgramKind.TEACHING),
}

@Composable
fun HigherEducationScreen() {
    val app = LocalApp.current
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(SchoolFilter.ALL) }
    var category by rememberSaveable { mutableStateOf<ProgramCategory?>(null) }
    val open = filter == SchoolFilter.ALL && category == null
    val schools = if (open) app.catalog.institutions.filter { matches(query, it.name, it.location.searchable) } else emptyList()
    val programs = app.catalog.programs.filter { (filter.kind == null || it.category.kind == filter.kind) && (category == null || it.category == category) && matches(query, it.title.searchable, it.category.label.searchable, it.category.kind.label.searchable) }
    Page(showBack = true) {
        item {
            Box(Modifier.fillMaxWidth().heightIn(min = 190.dp).clip(MaterialTheme.shapes.medium), contentAlignment = Alignment.CenterStart) {
                ArtImage(Art.LIBRARY, Modifier.matchParentSize())
                Box(Modifier.matchParentSize().background(Brush.horizontalGradient(0f to Brand.ForestDeep.copy(alpha = .85f), .8f to Color.Transparent)))
                Column(Modifier.fillMaxWidth(.72f).padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.higher_education), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text(stringResource(R.string.higher_subtitle), style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
            }
        }
        item { SearchField(query, { query = it }, stringResource(R.string.search_schools)) }
        item { ChipRow(listOf(SchoolFilter.ALL) + SchoolFilter.entries.filter { it != SchoolFilter.ALL }.alphabetical { stringResource(it.label) }, filter, { stringResource(it.label) }) { filter = it; category = null } }
        item {
            FilterDropdown(stringResource(R.string.program_type), category?.name, ProgramCategory.entries.filter { filter.kind == null || it.kind == filter.kind }.alphabetical { it.label.text() }.map { it.name to it.label.text() }, { category = it?.let(ProgramCategory::valueOf) }, Modifier.fillMaxWidth())
        }
        if (schools.isEmpty() && programs.isEmpty()) item { EmptyState(stringResource(R.string.no_results), stringResource(R.string.no_results_body), Art.GRADCAP) }
        if (schools.isNotEmpty()) item { SectionHeading(stringResource(R.string.institutions)) }
        items(schools, key = { it.id }) { ItemRow(it.toItem(), stringResource(R.string.details_pending)) }
        if (programs.isNotEmpty()) {
            item { SectionHeading(stringResource(R.string.program_examples)) }
            item { Notice(stringResource(R.string.program_notice)) }
        }
        items(programs, key = { it.id }) { program ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(program.title.text(), style = MaterialTheme.typography.titleLarge, color = Brand.ForestDeep)
                    TagRow { Tag(program.category.kind.label.text()); if (program.isDemo) Tag(stringResource(R.string.demo), Brand.GoldSoft) }
                    Text(program.description.text(), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
