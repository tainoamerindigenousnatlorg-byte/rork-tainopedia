package app.rork.d609zls1lwp1q8x7tivy3.data

import java.math.BigDecimal
import java.time.LocalDate

/** Text supplied with content. Spanish falls back to English until a reviewed translation exists. */
data class LText(val en: String, val es: String? = null) {
    fun inLanguage(language: String): String = if (language == "es") es ?: en else en
    val searchable: String get() = "$en ${es.orEmpty()}"
}

enum class Verification(val label: LText, val meaning: LText) {
    ORGANIZATION_VERIFIED(LText("Organization verified", "Verificado por la organización"), LText("Confirmed directly by the organization it describes.", "Confirmado directamente por la organización descrita.")),
    PUBLICLY_DOCUMENTED(LText("Publicly documented", "Documentado públicamente"), LText("Supported by public records that anyone can consult.", "Respaldado por registros públicos que cualquiera puede consultar.")),
    ACADEMICALLY_PUBLISHED(LText("Academically published", "Publicado académicamente"), LText("Published by an academic press or journal.", "Publicado por una editorial o revista académica.")),
    COMMUNITY_DOCUMENTED(LText("Community documented", "Documentado por la comunidad"), LText("Shared and documented by a community with its consent.", "Compartido y documentado por una comunidad con su consentimiento.")),
    HISTORICALLY_DOCUMENTED(LText("Historically documented", "Documentado históricamente"), LText("Appears in cited historical sources.", "Aparece en fuentes históricas citadas.")),
    RECONSTRUCTED(LText("Reconstructed", "Reconstruido"), LText("Rebuilt from related languages or partial evidence.", "Reconstruido a partir de lenguas afines o evidencia parcial.")),
    PENDING(LText("Pending verification", "Pendiente de verificación"), LText("Not yet reviewed. Do not rely on it as a confirmed source.", "Aún sin revisar. No lo use como fuente confirmada.")),
    MEMORIAL(LText("Memorial", "Memorial"), LText("Honors a person who has passed on.", "Honra a una persona fallecida.")),
    ARCHIVED(LText("Archived", "Archivado"), LText("Kept for the record and no longer updated.", "Conservado como registro y ya no se actualiza.")),
}

/** Key for an illustration. The interface decides which artwork it draws. */
enum class Art { BOHIO, STONE, POTTERY, CEIBA, BOOK, GRADCAP, HARVEST, MAP, MUSIC, JEWELRY, SCROLL, HEALTHCARE, VALLEY, COAST, CRAFT, CONUCO, LIBRARY, CAMPUS_A, CAMPUS_B, CAMPUS_C }

enum class ItemType(val label: LText) {
    COMMUNITY(LText("Communities", "Comunidades")),
    PERSON(LText("People", "Personas")),
    PRACTITIONER(LText("Practitioners", "Practicantes")),
    EVENT(LText("Events", "Eventos")),
    BOOK(LText("Books", "Libros")),
    RESOURCE(LText("Educational resources", "Recursos educativos")),
    SITE(LText("Historical sites", "Sitios históricos")),
    WORD(LText("Language entries", "Entradas de idioma")),
    UNIVERSITY(LText("Universities", "Universidades")),
    HEALTHCARE(LText("Healthcare", "Salud")),
}

enum class DirectoryCategory(val label: LText, val art: Art, val type: ItemType) {
    TRIBAL_COMMUNITY(LText("Tribal communities", "Comunidades tribales"), Art.BOHIO, ItemType.COMMUNITY),
    CULTURAL_ORGANIZATION(LText("Cultural organizations", "Organizaciones culturales"), Art.CEIBA, ItemType.COMMUNITY),
    ELDER(LText("Elders", "Ancianos y ancianas"), Art.CEIBA, ItemType.PERSON),
    KNOWLEDGE_KEEPER(LText("Knowledge keepers", "Guardianes del conocimiento"), Art.BOOK, ItemType.PERSON),
    COMMUNITY_LEADER(LText("Community leaders", "Líderes comunitarios"), Art.BOHIO, ItemType.PERSON),
    CULTURAL_EDUCATOR(LText("Cultural educators", "Educadores culturales"), Art.GRADCAP, ItemType.PRACTITIONER),
    HISTORIAN(LText("Historians", "Historiadores"), Art.SCROLL, ItemType.PRACTITIONER),
    LINGUIST(LText("Linguists", "Lingüistas"), Art.BOOK, ItemType.PRACTITIONER),
    GENEALOGIST(LText("Genealogists", "Genealogistas"), Art.CEIBA, ItemType.PRACTITIONER),
    AUTHOR(LText("Authors", "Autores"), Art.BOOK, ItemType.PERSON),
    SINGER(LText("Singers", "Cantantes"), Art.MUSIC, ItemType.PRACTITIONER),
    RECORDING_ARTIST(LText("Recording artists", "Artistas de grabación"), Art.MUSIC, ItemType.PRACTITIONER),
    DRUMMER(LText("Drummers", "Tamboreros"), Art.MUSIC, ItemType.PRACTITIONER),
    DANCER(LText("Dancers", "Danzantes"), Art.MUSIC, ItemType.PRACTITIONER),
    REGALIA_MAKER(LText("Regalia makers", "Creadores de atuendos"), Art.JEWELRY, ItemType.PRACTITIONER),
    HEADDRESS_DESIGNER(LText("Headdress designers", "Diseñadores de tocados"), Art.JEWELRY, ItemType.PRACTITIONER),
    JEWELRY_MAKER(LText("Jewelry makers", "Joyeros"), Art.JEWELRY, ItemType.PRACTITIONER),
    INSTRUMENT_MAKER(LText("Traditional instrument makers", "Creadores de instrumentos tradicionales"), Art.MUSIC, ItemType.PRACTITIONER),
    ARTISAN(LText("Artisans", "Artesanos"), Art.POTTERY, ItemType.PRACTITIONER),
    INDIGENOUS_BUSINESS(LText("Indigenous businesses", "Negocios indígenas"), Art.HARVEST, ItemType.COMMUNITY),
    CULTURAL_PERFORMER(LText("Cultural performers", "Intérpretes culturales"), Art.MUSIC, ItemType.PRACTITIONER),
    MUSEUM(LText("Museums", "Museos"), Art.SCROLL, ItemType.SITE),
    HISTORICAL_SITE(LText("Historical sites", "Sitios históricos"), Art.STONE, ItemType.SITE),
}

/** A sourced map position, for road-kilometer addresses that an address lookup cannot place reliably. */
data class GeoPoint(val latitude: Double, val longitude: Double)

/** Freely licensed photographs of the real place. The interface maps each one to its file and always shows the credit. */
enum class SitePhoto(val credit: String, val license: String, val licenseUrl: String, val sourceUrl: String) {
    CAGUANA("Jimmy Rivera", "CC0 1.0", CC0, "https://commons.wikimedia.org/wiki/File:Caguana_Ceremonial_Ball_Courts_Site,_Utuado,_Puerto_Rico.jpg"),
    TIBES("Ligocsicnarf89", "CC0 1.0", CC0, "https://commons.wikimedia.org/wiki/File:Tibes_Indigenous_Ceremonial_Center_(1).jpg"),
    AMERICAN_INDIAN_MUSEUM("Kurt Kaiser", "CC0 1.0", CC0, "https://commons.wikimedia.org/wiki/File:National_Museum_of_the_American_Indian_3.jpg"),
    HOMBRE_DOMINICANO("Jerrye & Roy Klotz, MD", "CC BY-SA 3.0", "https://creativecommons.org/licenses/by-sa/3.0/", "https://commons.wikimedia.org/wiki/File:MUSEUM_OF_THE_DOMINICAN_MAN,_SANTO_DOMINGO,_DOMINICAN_REPUBLIC.jpg"),
}

private const val CC0 = "https://creativecommons.org/publicdomain/zero/1.0/"

data class Listing(
    val id: String,
    val name: LText,
    val category: DirectoryCategory,
    val country: LText,
    val biography: LText,
    val territory: LText? = null,
    val state: LText? = null,
    val city: LText? = null,
    val community: LText? = null,
    val organization: LText? = null,
    val specialties: List<LText> = emptyList(),
    val services: List<LText> = emptyList(),
    /** Only contact details the listed party approved for publication. */
    val publicContact: String? = null,
    val website: String? = null,
    val social: List<String> = emptyList(),
    val verification: Verification = Verification.PENDING,
    val isDemo: Boolean = true,
    /** Links to the community's own profile and membership space, when it has one. */
    val communityId: String? = null,
    /** Physical street address. Null until a published source or the listed party confirms it. */
    val address: String? = null,
    val addressSource: String? = null,
    val point: GeoPoint? = null,
    val photo: SitePhoto? = null,
)

/** Areítos and other nations' powwows are deliberately separate categories. */
enum class EventCategory(val label: LText) {
    AREITO(LText("Areítos", "Areítos")),
    POWWOW(LText("Powwows", "Powwows")),
    WORKSHOP(LText("Workshops", "Talleres")),
    CELEBRATION(LText("Cultural celebrations", "Celebraciones culturales")),
    CONFERENCE(LText("Conferences", "Conferencias")),
    VIRTUAL(LText("Virtual events", "Eventos virtuales")),
    GATHERING(LText("Community gatherings", "Encuentros comunitarios")),
}

enum class EventStatus(val label: LText) {
    PLANNED(LText("Planned", "Planificado")),
    CONFIRMED(LText("Confirmed", "Confirmado")),
    CANCELLED(LText("Cancelled", "Cancelado")),
}

data class CulturalEvent(
    val id: String,
    val title: LText,
    val category: EventCategory,
    val start: LocalDate,
    val end: LocalDate,
    val location: LText,
    val host: LText,
    val description: LText,
    val status: EventStatus,
    val art: Art,
    val admission: LText? = null,
    val registrationUrl: String? = null,
    val isFeatured: Boolean = false,
    /** Venue street address, once the host confirms it. */
    val address: String? = null,
    val verification: Verification = Verification.PENDING,
    val isDemo: Boolean = true,
) {
    fun isOn(date: LocalDate) = !date.isBefore(start) && !date.isAfter(end)
    fun overlaps(from: LocalDate, to: LocalDate) = !end.isBefore(from) && !start.isAfter(to)
}

enum class LearnSection(val label: LText, val art: Art) {
    HISTORY(LText("Arawak Taíno history and archaeology", "Historia y arqueología arahuaca taína"), Art.POTTERY),
    CACIQUES(LText("Historical Caciques and Indigenous leadership", "Caciques históricos y liderazgo indígena"), Art.STONE),
    SCHOLARLY(LText("Scholarly publications and academic research", "Publicaciones e investigación académica"), Art.BOOK),
    CHILDREN(LText("Children's books and educational resources", "Libros infantiles y recursos educativos"), Art.BOOK),
    LANGUAGE(LText("Language and linguistics", "Idioma y lingüística"), Art.POTTERY),
    GENEALOGY(LText("Genealogy and DNA education", "Genealogía y educación sobre ADN"), Art.CEIBA),
    ORAL_HISTORY(LText("Oral histories and living testimonies", "Historias orales y testimonios vivos"), Art.BOHIO),
    MAPS(LText("Historical maps and ancestral territories", "Mapas históricos y territorios ancestrales"), Art.MAP),
    AGRICULTURE(LText("Indigenous agriculture and traditional foods", "Agricultura indígena y alimentos tradicionales"), Art.HARVEST),
    LANDMARKS(LText("Museums and historical landmarks", "Museos y lugares históricos"), Art.STONE),
    PROCLAMATIONS(LText("Governmental acknowledgments and proclamations", "Reconocimientos y proclamas gubernamentales"), Art.SCROLL),
    ACCOUNTABILITY(LText("Historical accountability and misinformation", "Responsabilidad histórica y desinformación"), Art.SCROLL),
    HIGHER_EDUCATION(LText("Native American and Indigenous higher education", "Educación superior nativa americana e indígena"), Art.GRADCAP),
    REVITALIZATION(LText("Contemporary Taíno cultural revitalization", "Revitalización cultural taína contemporánea"), Art.MUSIC),
}

data class Resource(
    val id: String,
    val title: LText,
    val section: LearnSection,
    val description: LText,
    val author: String? = null,
    val published: String? = null,
    val citation: String? = null,
    val link: String? = null,
    val place: LText? = null,
    val isBook: Boolean = false,
    val verification: Verification = Verification.PENDING,
    val isDemo: Boolean = false,
    val addedOn: LocalDate = LocalDate.of(2026, 12, 1),
)

enum class VocabularyClass(val label: LText) {
    HISTORICAL(LText("Historical vocabulary", "Vocabulario histórico")),
    RECONSTRUCTED(LText("Reconstructed vocabulary", "Vocabulario reconstruido")),
    UNCLASSIFIED(LText("Classification pending", "Clasificación pendiente")),
}

data class WordEntry(
    val id: String,
    val word: String,
    val phonetic: String,
    val english: String,
    val spanish: String,
    val alternatives: List<String> = emptyList(),
    val regional: LText? = null,
    val source: String? = null,
    val sourceAuthor: String? = null,
    val sourcePublication: String? = null,
    val vocabulary: VocabularyClass = VocabularyClass.UNCLASSIFIED,
    val verification: Verification = Verification.PENDING,
    /** Set only when an approved recording exists. */
    val audioUrl: String? = null,
)

/** What a higher-education entry actually is, so a single course never reads as a degree. */
enum class ProgramKind(val label: LText) {
    DEGREE(LText("Degree program", "Programa de grado")),
    COURSE(LText("Individual course", "Curso individual")),
    RESEARCH(LText("Research group", "Grupo de investigación")),
    TEACHING(LText("Teaching resource", "Recurso de enseñanza")),
    CREDENTIAL(LText("Certificate or minor", "Certificado o concentración menor")),
    FUNDING(LText("Funding", "Financiamiento")),
}

enum class ProgramCategory(val label: LText, val kind: ProgramKind) {
    ASSOCIATE(LText("Associate degrees", "Grados asociados"), ProgramKind.DEGREE),
    BACHELOR(LText("Bachelor's degrees", "Bachilleratos"), ProgramKind.DEGREE),
    MASTER(LText("Master's degrees", "Maestrías"), ProgramKind.DEGREE),
    DOCTORAL(LText("Doctoral programs", "Programas doctorales"), ProgramKind.DEGREE),
    CERTIFICATE(LText("Certificates", "Certificados"), ProgramKind.CREDENTIAL),
    MINOR(LText("Academic minors", "Concentraciones menores"), ProgramKind.CREDENTIAL),
    COURSE(LText("Individual courses", "Cursos individuales"), ProgramKind.COURSE),
    CONTINUING(LText("Continuing education", "Educación continua"), ProgramKind.COURSE),
    ONLINE(LText("Online education", "Educación en línea"), ProgramKind.COURSE),
    RESEARCH(LText("Research groups", "Grupos de investigación"), ProgramKind.RESEARCH),
    SCHOLARSHIP(LText("Scholarships", "Becas"), ProgramKind.FUNDING),
    FREE_RESOURCE(LText("Free educational resources", "Recursos educativos gratuitos"), ProgramKind.TEACHING),
}

data class Institution(
    val id: String,
    val name: String,
    val location: LText,
    val website: String,
    val art: Art,
    val address: String? = null,
    val verification: Verification = Verification.PENDING,
)

/** [institutionId] stays null for demonstration programs so nothing is attributed to a real school. */
data class Program(
    val id: String,
    val title: LText,
    val category: ProgramCategory,
    val description: LText,
    val institutionId: String? = null,
    val isDemo: Boolean = true,
)

enum class PriceBasis { WHOLE_TERM, PER_MONTH, PER_YEAR }
enum class DurationUnit { MONTHS, YEARS }
enum class MembershipKind { PAID, LIFETIME, FREE, COMPLIMENTARY }

/** Set by each organization, never by TAINOPEDIA. */
data class MembershipCategory(
    val id: String,
    val name: LText,
    val kind: MembershipKind,
    val price: BigDecimal,
    val basis: PriceBasis,
    val benefits: List<LText>,
)

data class CommunitySpace(
    val id: String,
    val listingId: String,
    val name: LText,
    val eligibility: LText,
    val categories: List<MembershipCategory>,
)

data class Campaign(
    val id: String,
    val advertiser: String,
    val headline: LText,
    val line: LText,
    val art: Art,
    val dates: Set<LocalDate>,
    val approved: Boolean,
    val destination: String,
    val isDemo: Boolean = true,
)

data class Slide(val id: String, val headline: LText, val line: LText, val art: Art, val route: String, val sponsored: Boolean = false)

data class Catalog(
    val listings: List<Listing>,
    val events: List<CulturalEvent>,
    val resources: List<Resource>,
    val words: List<WordEntry>,
    val institutions: List<Institution>,
    val healthcare: List<HealthProvider>,
    val programs: List<Program>,
    val communities: List<CommunitySpace>,
    val campaigns: List<Campaign>,
    val slides: List<Slide>,
    val wordOfTheDayId: String,
)
