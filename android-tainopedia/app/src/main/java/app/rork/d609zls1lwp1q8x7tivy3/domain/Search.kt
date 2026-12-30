package app.rork.d609zls1lwp1q8x7tivy3.domain

import app.rork.d609zls1lwp1q8x7tivy3.data.Art
import app.rork.d609zls1lwp1q8x7tivy3.data.Catalog
import app.rork.d609zls1lwp1q8x7tivy3.data.CulturalEvent
import app.rork.d609zls1lwp1q8x7tivy3.data.Access
import app.rork.d609zls1lwp1q8x7tivy3.data.HealthGroup
import app.rork.d609zls1lwp1q8x7tivy3.data.HealthProvider
import app.rork.d609zls1lwp1q8x7tivy3.data.Institution
import app.rork.d609zls1lwp1q8x7tivy3.data.ItemType
import app.rork.d609zls1lwp1q8x7tivy3.data.LText
import app.rork.d609zls1lwp1q8x7tivy3.data.Listing
import app.rork.d609zls1lwp1q8x7tivy3.data.Resource
import app.rork.d609zls1lwp1q8x7tivy3.data.WordEntry
import java.text.Normalizer

/** Accent-insensitive, so "areito" finds "Areíto". */
fun String.normalized(): String = Normalizer.normalize(this, Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "").lowercase()

fun matches(query: String, vararg fields: String?): Boolean {
    val words = query.normalized().split(' ').filter { it.isNotBlank() }
    if (words.isEmpty()) return true
    val haystack = fields.filterNotNull().joinToString(" ").normalized()
    return words.all { it in haystack }
}

enum class Facet { COUNTRY, TERRITORY, STATE, CITY, COMMUNITY, ORGANIZATION, SPECIALTY, SERVICE }

fun Listing.facet(facet: Facet): List<LText> = when (facet) {
    Facet.COUNTRY -> listOf(country)
    Facet.TERRITORY -> listOfNotNull(territory)
    Facet.STATE -> listOfNotNull(state)
    Facet.CITY -> listOfNotNull(city)
    Facet.COMMUNITY -> listOfNotNull(community)
    Facet.ORGANIZATION -> listOfNotNull(organization)
    Facet.SPECIALTY -> specialties
    Facet.SERVICE -> services
}

val Listing.placeName: LText
    get() {
        val region = state ?: territory ?: country
        return city?.let { LText("${it.en}, ${region.en}", "${it.inLanguage("es")}, ${region.inLanguage("es")}") } ?: region
    }

fun Listing.matchesQuery(query: String) = matches(
    query, name.searchable, category.label.searchable, biography.searchable, address,
    *Facet.entries.flatMap { facet(it) }.map { it.searchable }.toTypedArray(),
)

fun List<Listing>.filtered(query: String, categories: Set<app.rork.d609zls1lwp1q8x7tivy3.data.DirectoryCategory>, facets: Map<Facet, String>) = filter { listing ->
    (categories.isEmpty() || listing.category in categories) &&
        facets.all { (facet, value) -> listing.facet(facet).any { it.en == value } } &&
        listing.matchesQuery(query)
}

/** One shape for anything that can be found by search or bookmarked. */
data class CatalogItem(val type: ItemType, val id: String, val title: LText, val subtitle: LText, val art: Art, val route: String, val text: String) {
    val key get() = "$type:$id"
}

fun Listing.toItem() = CatalogItem(category.type, id, name, LText("${category.label.en} · ${placeName.en}", "${category.label.inLanguage("es")} · ${placeName.inLanguage("es")}"), category.art, "listing/$id", biography.searchable + " " + address.orEmpty() + " " + Facet.entries.flatMap { facet(it) }.joinToString(" ") { it.searchable })
fun CulturalEvent.toItem() = CatalogItem(ItemType.EVENT, id, title, location, art, "event/$id", "${category.label.searchable} ${host.searchable} ${description.searchable} ${address.orEmpty()}")
fun Resource.toItem() = CatalogItem(if (isBook) ItemType.BOOK else ItemType.RESOURCE, id, title, author?.let { LText(it) } ?: section.label, section.art, "resource/$id", "${section.label.searchable} ${description.searchable} ${author.orEmpty()}")
fun WordEntry.toItem() = CatalogItem(ItemType.WORD, id, LText(word), LText(english, spanish), Art.POTTERY, "word/$id", "$english $spanish ${alternatives.joinToString(" ")}")
fun Institution.toItem() = CatalogItem(ItemType.UNIVERSITY, id, LText(name), location, art, "institution/$id", "university universidad ${address.orEmpty()}")

private val HealthProvider.searchText get() = "healthcare health salud ${address.orEmpty()} ${services?.searchable.orEmpty()} ${(groups.map { it.label } + access.map { it.label }).joinToString(" ") { it.searchable }}"
fun HealthProvider.toItem() = CatalogItem(ItemType.HEALTHCARE, id, LText(name), place, Art.HEALTHCARE, "health/$id", searchText)

/** A provider whose access is unknown is only found under "requires confirmation", never as open. */
fun List<HealthProvider>.filteredHealth(query: String, group: HealthGroup?, state: String?, access: Access?) = filter { provider ->
    (group == null || group in provider.groups) &&
        (state == null || provider.state?.en == state) &&
        (access == null || access in provider.access || (access == Access.UNKNOWN && provider.access.isEmpty())) &&
        matches(query, provider.name, provider.place.searchable, provider.searchText)
}

/** "251-368-9136 ext. 2300" dials the number, pauses, then enters the extension. */
fun String.dialLink(): String = "tel:" + split(" ext. ").joinToString(",") { part -> part.filter { it.isDigit() } }

fun Catalog.items(): List<CatalogItem> = listings.map { it.toItem() } + events.map { it.toItem() } + resources.map { it.toItem() } + words.map { it.toItem() } + institutions.map { it.toItem() } + healthcare.map { it.toItem() }

fun List<CatalogItem>.search(query: String, type: ItemType?) = filter { (type == null || it.type == type) && matches(query, it.title.searchable, it.subtitle.searchable, it.text) }
