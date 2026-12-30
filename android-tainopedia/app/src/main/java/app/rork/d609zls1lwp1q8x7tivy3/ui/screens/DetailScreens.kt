package app.rork.d609zls1lwp1q8x7tivy3.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.rork.d609zls1lwp1q8x7tivy3.R
import app.rork.d609zls1lwp1q8x7tivy3.data.*
import app.rork.d609zls1lwp1q8x7tivy3.domain.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.LocalApp
import app.rork.d609zls1lwp1q8x7tivy3.ui.components.*
import app.rork.d609zls1lwp1q8x7tivy3.ui.currentLocale
import app.rork.d609zls1lwp1q8x7tivy3.ui.formatDateRange
import app.rork.d609zls1lwp1q8x7tivy3.ui.text
import app.rork.d609zls1lwp1q8x7tivy3.ui.theme.Brand

@Composable
fun NotFound() {
    val app = LocalApp.current
    Page(showBack = true) { item { EmptyState(stringResource(R.string.not_found), stringResource(R.string.not_found_body), action = stringResource(R.string.back), onAction = app.back) } }
}

@Composable
fun DetailHeader(title: String, subtitle: String, itemKey: String) {
    Row(verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge, color = Brand.ForestDeep)
            Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = Brand.InkSoft)
        }
        BookmarkButton(itemKey, title)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagRow(content: @Composable () -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
}

/** Correction, report and removal, offered wherever content can be wrong or unwelcome. */
@Composable
fun ContentActions(subject: String) {
    val app = LocalApp.current
    Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LinkRow(null, stringResource(R.string.form_correction), onClick = { app.go("feedback/correction/$subject") })
        LinkRow(null, stringResource(R.string.form_report), onClick = { app.go("feedback/report/$subject") })
        LinkRow(null, stringResource(R.string.form_removal), onClick = { app.go("feedback/removal/$subject") })
    }
}

@Composable
fun ListingScreen(id: String) {
    val app = LocalApp.current
    val listing = app.catalog.listings.firstOrNull { it.id == id } ?: return NotFound()
    val space = app.catalog.communities.firstOrNull { it.id == listing.communityId }
    Page(showBack = true) {
        item {
            if (listing.photo != null) {
                CreditedPhoto(listing.photo, listing.name.text())
            } else {
                Card(Modifier.fillMaxWidth(), color = Brand.Field) { ArtImage(listing.category.art, Modifier.fillMaxWidth().height(200.dp).padding(16.dp)) }
                if (!listing.isDemo) Text(stringResource(R.string.photo_pending), Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodySmall, color = Brand.InkSoft)
            }
        }
        item { DetailHeader(listing.name.text(), listing.category.label.text(), listing.toItem().key) }
        item { TagRow { if (listing.isDemo) Tag(stringResource(R.string.demo_listing), Brand.GoldSoft); VerificationTag(listing.verification) } }
        item { AddressCard(listing.address, listing.name.text(), listing.point, listing.addressSource) }
        item { Text(listing.biography.text(), style = MaterialTheme.typography.bodyLarge) }
        item {
            FactCard(
                listOf(
                    stringResource(R.string.country) to listing.country.text(), stringResource(R.string.territory) to listing.territory?.text(),
                    stringResource(R.string.state) to listing.state?.text(), stringResource(R.string.city) to listing.city?.text(),
                    stringResource(R.string.tribal_community) to listing.community?.text(), stringResource(R.string.organization) to listing.organization?.text(),
                ).filter { it.second != null } + listOf(
                    stringResource(R.string.specialty) to listing.specialties.map { it.text() }.joinToString().ifBlank { null },
                    stringResource(R.string.services) to listing.services.map { it.text() }.joinToString().ifBlank { null },
                    stringResource(R.string.public_contact) to listing.publicContact,
                    stringResource(R.string.website) to listing.website,
                    stringResource(R.string.social_media) to listing.social.joinToString().ifBlank { null },
                    stringResource(R.string.verification) to listing.verification.meaning.text(),
                ),
            )
        }
        listing.website?.let { url -> item { SecondaryButton(stringResource(R.string.visit_website), external = true) { app.openLink(url) } } }
        if (space != null) {
            item { SectionHeading(stringResource(R.string.membership)) }
            item { MembershipCategories(space) }
            item { SecondaryButton(stringResource(R.string.preview_dashboard)) { app.go("dashboard/${space.id}/overview") } }
        }
        item { ContentActions(listing.toItem().key) }
    }
}

@Composable
fun MembershipCategories(space: CommunitySpace) {
    val app = LocalApp.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(space.eligibility.text(), style = MaterialTheme.typography.bodyMedium)
        space.categories.forEach { category ->
            Card(Modifier.fillMaxWidth(), onClick = { app.go("calculator?category=${category.id}") }) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(category.name.text(), style = MaterialTheme.typography.titleLarge, color = Brand.ForestDeep)
                    Text(category.priceText(), style = MaterialTheme.typography.titleSmall, color = Brand.Turquoise)
                    category.benefits.forEach { Text(it.text(), style = MaterialTheme.typography.bodyMedium) }
                    Text(stringResource(R.string.open_calculator), style = MaterialTheme.typography.labelMedium, color = Brand.Turquoise)
                }
            }
        }
        Notice(stringResource(R.string.no_citizenship))
    }
}

@Composable
fun ResourceScreen(id: String) {
    val app = LocalApp.current
    val resource = app.catalog.resources.firstOrNull { it.id == id } ?: return NotFound()
    val locale = currentLocale()
    Page(showBack = true) {
        item { Card(Modifier.fillMaxWidth(), color = Brand.Field) { ArtImage(resource.section.art, Modifier.fillMaxWidth().height(180.dp).padding(16.dp)) } }
        item { DetailHeader(resource.title.text(), resource.section.label.text(), resource.toItem().key) }
        item { TagRow { if (resource.isDemo) Tag(stringResource(R.string.demo), Brand.GoldSoft); VerificationTag(resource.verification) } }
        item { Text(resource.description.text(), style = MaterialTheme.typography.bodyLarge) }
        item {
            FactCard(
                listOf(
                    stringResource(R.string.author) to resource.author, stringResource(R.string.published) to resource.published, stringResource(R.string.citation) to resource.citation,
                    stringResource(R.string.place_association) to resource.place?.text(), stringResource(R.string.verification) to resource.verification.meaning.text(),
                    stringResource(R.string.added_on) to formatDateRange(resource.addedOn, resource.addedOn, locale),
                ),
            )
        }
        resource.link?.let { url -> item { SecondaryButton(stringResource(R.string.open_reference), external = true) { app.openLink(url) } } }
        item { ContentActions(resource.toItem().key) }
    }
}

@Composable
fun WordScreen(id: String) {
    val app = LocalApp.current
    val word = app.catalog.words.firstOrNull { it.id == id } ?: return NotFound()
    Page(showBack = true) {
        item { DetailHeader(word.word, word.phonetic, word.toItem().key) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                AudioButton(word)
                Text(stringResource(if (word.audioUrl == null) R.string.audio_unavailable else R.string.audio_listen), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            }
        }
        item { TagRow { Tag(word.vocabulary.label.text(), Brand.Field); VerificationTag(word.verification) } }
        item {
            FactCard(
                listOf(
                    stringResource(R.string.english) to word.english, stringResource(R.string.spanish) to word.spanish, stringResource(R.string.pronunciation) to word.phonetic,
                    stringResource(R.string.alternatives) to word.alternatives.joinToString().ifBlank { null }, stringResource(R.string.regional) to word.regional?.text(),
                    stringResource(R.string.published_source) to word.source, stringResource(R.string.author) to word.sourceAuthor, stringResource(R.string.published) to word.sourcePublication,
                ),
            )
        }
        item { Notice(stringResource(R.string.word_notice)) }
        item { ContentActions(word.toItem().key) }
    }
}

@Composable
fun InstitutionScreen(id: String) {
    val app = LocalApp.current
    val school = app.catalog.institutions.firstOrNull { it.id == id } ?: return NotFound()
    val programs = app.catalog.programs.filter { it.institutionId == id }
    Page(showBack = true) {
        item { ArtImage(school.art, Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(MaterialTheme.shapes.medium)) }
        item { DetailHeader(school.name, school.location.text(), school.toItem().key) }
        item { TagRow { VerificationTag(school.verification) } }
        item { AddressCard(school.address, school.name) }
        item { Notice(stringResource(R.string.school_notice)) }
        item { SecondaryButton(stringResource(R.string.visit_website), external = true) { app.openLink(school.website) } }
        item { SectionHeading(stringResource(R.string.programs)) }
        item {
            FactCard(ProgramKind.entries.map { kind ->
                kind.label.text() to (programs.filter { it.category.kind == kind }.map { it.title.text() }.joinToString("\n").ifBlank { null } ?: stringResource(R.string.pending_programs))
            })
        }
        item { ContentActions(school.toItem().key) }
    }
}
