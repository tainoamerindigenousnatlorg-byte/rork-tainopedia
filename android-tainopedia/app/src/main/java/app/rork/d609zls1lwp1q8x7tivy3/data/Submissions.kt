package app.rork.d609zls1lwp1q8x7tivy3.data

import app.rork.d609zls1lwp1q8x7tivy3.data.SubmitField.*
import java.time.LocalDate

enum class FieldInput { LINE, LONG, LINKS, LINK, EMAIL, PHONE, DATE }

enum class FormSection(val label: LText) {
    MAIN(LText("Information", "Información")),
    PLACE(LText("Location", "Ubicación")),
    CONTACT(LText("Public contact", "Contacto público")),
    SOURCES(LText("Supporting sources", "Fuentes de respaldo")),
    SUBMITTER(LText("About you (optional)", "Sobre usted (opcional)")),
}

private val yesNo = listOf("yes" to LText("Yes", "Sí"), "no" to LText("No", "No"), "unknown" to LText("Not sure", "No lo sé"))

/** Keys, limits and choices match submit_contribution() in supabase/migrations/0001_submissions.sql, which checks them again. */
enum class SubmitField(
    val key: String,
    val label: LText,
    val section: FormSection,
    val max: Int,
    val input: FieldInput = FieldInput.LINE,
    val isDetail: Boolean = false,
    val options: List<Pair<String, LText>> = emptyList(),
) {
    TITLE("title", LText("Subject", "Asunto"), FormSection.MAIN, 160),
    NAME("name", LText("Name", "Nombre"), FormSection.MAIN, 160),
    LISTING_CATEGORY("listing_category", LText("Category", "Categoría"), FormSection.MAIN, 60, isDetail = true, options = DirectoryCategory.entries.map { it.name to it.label }),
    PROGRAM("program", LText("Academic program", "Programa académico"), FormSection.MAIN, 160, isDetail = true),
    PUBLISHED("published", LText("Publisher and year", "Editorial y año"), FormSection.MAIN, 80, isDetail = true),
    STARTS_ON("starts_on", LText("First day", "Primer día"), FormSection.MAIN, 10, FieldInput.DATE, true),
    ENDS_ON("ends_on", LText("Last day", "Último día"), FormSection.MAIN, 10, FieldInput.DATE, true),
    CLASSIFICATION("classification", LText("Healthcare classification", "Clasificación de salud"), FormSection.MAIN, 40, isDetail = true, options = HealthGroup.entries.map { it.name.lowercase() to it.label }),
    TRIBAL_OWNERSHIP("tribal_ownership", LText("Tribally owned or operated", "Propiedad u operación tribal"), FormSection.MAIN, 20, isDetail = true, options = yesNo),
    NATIVE_OWNERSHIP("native_ownership", LText("Native American-owned", "De propietarios indígenas"), FormSection.MAIN, 20, isDetail = true, options = yesNo),
    ELIGIBILITY("eligibility", LText("Who can receive care", "Quién puede recibir atención"), FormSection.MAIN, 20, isDetail = true, options = listOf("public" to LText("Open to the public", "Abierto al público"), "restricted" to LText("Restricted eligibility", "Elegibilidad restringida"), "unknown" to LText("Not sure", "No lo sé"))),
    ENROLLMENT("enrollment", LText("Tribal enrollment", "Inscripción tribal"), FormSection.MAIN, 20, isDetail = true, options = listOf("required" to LText("Required", "Requerida"), "not_required" to LText("Not required", "No requerida"), "unknown" to LText("Not sure", "No lo sé"))),
    SERVICES("services", LText("Services offered", "Servicios ofrecidos"), FormSection.MAIN, 1500, FieldInput.LONG, true),
    RELATIONSHIP("relationship", LText("Your connection to this", "Su relación con esto"), FormSection.MAIN, 500, FieldInput.LONG, true),
    DESCRIPTION("description", LText("Detailed description", "Descripción detallada"), FormSection.MAIN, 4000, FieldInput.LONG),
    ADDRESS("address", LText("Public street address", "Dirección pública"), FormSection.PLACE, 300, isDetail = true),
    CITY("city", LText("City or municipality", "Ciudad o municipio"), FormSection.PLACE, 80),
    REGION("region", LText("State, province or territory", "Estado, provincia o territorio"), FormSection.PLACE, 80),
    COUNTRY("country", LText("Country", "País"), FormSection.PLACE, 80),
    WEBSITE("website", LText("Public website", "Sitio web público"), FormSection.CONTACT, 300, FieldInput.LINK),
    PHONE("phone", LText("Public telephone", "Teléfono público"), FormSection.CONTACT, 40, FieldInput.PHONE),
    EMAIL("email", LText("Public email", "Correo público"), FormSection.CONTACT, 160, FieldInput.EMAIL),
    SOCIAL("social", LText("Social media links, one per line", "Enlaces de redes sociales, uno por línea"), FormSection.CONTACT, 3000, FieldInput.LINKS),
    SOURCES("sources", LText("Reference links, one per line", "Enlaces de referencia, uno por línea"), FormSection.SOURCES, 3000, FieldInput.LINKS),
    SUBMITTER_NAME("submitter_name", LText("Your name", "Su nombre"), FormSection.SUBMITTER, 120),
    SUBMITTER_EMAIL("submitter_email", LText("Your email", "Su correo"), FormSection.SUBMITTER, 160, FieldInput.EMAIL),
    SUBMITTER_PHONE("submitter_phone", LText("Your telephone", "Su teléfono"), FormSection.SUBMITTER, 40, FieldInput.PHONE),
    ;

    /** Whether the database would take [value]. Empty passes; the form checks required fields itself. */
    fun accepts(value: String): Boolean = value.isBlank() || when (input) {
        FieldInput.EMAIL -> EMAIL_SHAPE.matches(value.trim())
        FieldInput.PHONE -> PHONE_SHAPE.matches(value.trim()) && value.count { it in '0'..'9' } >= 7
        FieldInput.LINK -> LINK_SHAPE.matches(value.asLink())
        FieldInput.LINKS -> value.asLinks().let { links -> links.size <= 10 && links.all { it.length <= 300 && LINK_SHAPE.matches(it) } }
        FieldInput.DATE -> runCatching { LocalDate.parse(value) }.isSuccess
        FieldInput.LINE, FieldInput.LONG -> true
    }
}

private val EMAIL_SHAPE = Regex("[^\\s@,;]+@[^\\s@,;]+\\.[^\\s@,;]{2,}")
private val PHONE_SHAPE = Regex("[0-9 +().,/x-]+")
private val LINK_SHAPE = Regex("https?://[^\\s/]+\\.\\S+", RegexOption.IGNORE_CASE)

/** People type "example.org"; the database wants the full address. */
fun String.asLink(): String = trim().let { if (it.isEmpty() || "://" in it) it else "https://$it" }

fun String.asLinks(): List<String> = lines().map { it.asLink() }.filter { it.isNotEmpty() }

private val place = listOf(CITY, REGION, COUNTRY)
private val contact = listOf(WEBSITE, PHONE, EMAIL, SOCIAL)
private val report = listOf(TITLE, DESCRIPTION, SOURCES)
private val listingInQuestion = LText("Listing or page", "Ficha o página")

/** One form, fifteen shapes. [required] matches public.submission_categories. */
enum class SubmissionType(
    val code: String,
    val label: LText,
    fields: List<SubmitField>,
    val required: Set<SubmitField>,
    private val names: Map<SubmitField, LText> = emptyMap(),
    /** A reminder that matters for this category only. */
    val caution: LText? = null,
) {
    LISTING("listing", LText("Suggest a listing", "Sugerir una ficha"), listOf(NAME, LISTING_CATEGORY, DESCRIPTION, ADDRESS, SOURCES) + place + contact, setOf(NAME, LISTING_CATEGORY, DESCRIPTION)),
    ORGANIZATION(
        "organization", LText("Organization or tribal community", "Organización o comunidad tribal"), listOf(NAME, DESCRIPTION, ADDRESS, SOURCES) + place + contact, setOf(NAME, COUNTRY, DESCRIPTION),
        mapOf(NAME to LText("Organization or community name", "Nombre de la organización o comunidad")),
        LText("Do not include membership or enrollment records.", "No incluya registros de membresía ni de inscripción."),
    ),
    SITE(
        "site", LText("Historical or cultural site", "Sitio histórico o cultural"), listOf(NAME, DESCRIPTION, ADDRESS, WEBSITE, PHONE, SOURCES) + place, setOf(NAME, COUNTRY, DESCRIPTION),
        mapOf(NAME to LText("Site name", "Nombre del sitio")),
        LText("Share only sites already open to the public. Never give the location of a protected sacred site or burial place.", "Comparta solo sitios ya abiertos al público. Nunca indique la ubicación de un sitio sagrado protegido o de un lugar de entierro."),
    ),
    EVENT(
        "event", LText("Event, Areíto or Indigenous gathering", "Evento, Areíto o encuentro indígena"), listOf(TITLE, NAME, STARTS_ON, ENDS_ON, DESCRIPTION, ADDRESS, SOURCES) + place + contact, setOf(TITLE, STARTS_ON, COUNTRY, DESCRIPTION),
        mapOf(TITLE to LText("Event name", "Nombre del evento"), NAME to LText("Organizer", "Organizador")),
        LText("Do not describe restricted ceremonies or private gatherings.", "No describa ceremonias restringidas ni encuentros privados."),
    ),
    HEALTHCARE(
        "healthcare", LText("Healthcare provider", "Proveedor de salud"), listOf(NAME, CLASSIFICATION, TRIBAL_OWNERSHIP, NATIVE_OWNERSHIP, ELIGIBILITY, ENROLLMENT, SERVICES, ADDRESS, WEBSITE, PHONE, SOURCES) + place, setOf(NAME, CLASSIFICATION, ELIGIBILITY, SERVICES, COUNTRY, SOURCES),
        mapOf(NAME to LText("Facility name", "Nombre del centro"), WEBSITE to LText("Official website", "Sitio web oficial"), SOURCES to LText("Verification links, one per line", "Enlaces de verificación, uno por línea")),
        LText("Describe the facility only. Never include patient records, diagnoses, insurance numbers or anyone's health information. An administrator must verify every provider before it is listed.", "Describa solo el centro. Nunca incluya expedientes de pacientes, diagnósticos, números de seguro ni información de salud de nadie. Un administrador debe verificar cada proveedor antes de publicarlo."),
    ),
    PRACTITIONER(
        "practitioner", LText("Cultural practitioner", "Practicante cultural"), listOf(NAME, DESCRIPTION, SOURCES) + place + contact, setOf(NAME, DESCRIPTION),
        mapOf(DESCRIPTION to LText("Their practice and work", "Su práctica y su trabajo")),
        LText("Submit another person only with their permission.", "Proponga a otra persona solo con su permiso."),
    ),
    ELDER(
        "elder", LText("Elder or knowledge keeper", "Persona mayor o guardián del conocimiento"), listOf(NAME, RELATIONSHIP, DESCRIPTION, SOURCES) + place, setOf(NAME, RELATIONSHIP, DESCRIPTION),
        mapOf(RELATIONSHIP to LText("Your connection to this person", "Su relación con esta persona")),
        LText("Submit only with the permission of the elder or their family. Do not include home addresses or restricted teachings.", "Envíe solo con el permiso de la persona mayor o de su familia. No incluya direcciones de hogar ni enseñanzas restringidas."),
    ),
    EDUCATION(
        "education", LText("Educational institution or academic program", "Institución educativa o programa académico"), listOf(NAME, PROGRAM, DESCRIPTION, ADDRESS, WEBSITE, PHONE, EMAIL, SOURCES) + place, setOf(NAME, DESCRIPTION),
        mapOf(NAME to LText("Institution name", "Nombre de la institución")),
    ),
    PUBLICATION(
        "publication", LText("Book or scholarly publication", "Libro o publicación académica"), listOf(TITLE, NAME, PUBLISHED, DESCRIPTION, WEBSITE, SOURCES), setOf(TITLE, DESCRIPTION),
        mapOf(TITLE to LText("Title", "Título"), NAME to LText("Author or authors", "Autor o autores"), WEBSITE to LText("Publisher or library page", "Página de la editorial o biblioteca")),
    ),
    LANGUAGE(
        "language", LText("Language or linguistic resource", "Idioma o recurso lingüístico"), listOf(TITLE, NAME, DESCRIPTION, WEBSITE, SOURCES), setOf(TITLE, DESCRIPTION),
        mapOf(TITLE to LText("Word or resource title", "Palabra o título del recurso"), NAME to LText("Author or community", "Autor o comunidad"), DESCRIPTION to LText("Meaning, use or contents", "Significado, uso o contenido")),
    ),
    CORRECTION(
        "correction", LText("Request a correction", "Solicitar una corrección"), report, setOf(TITLE, DESCRIPTION),
        mapOf(TITLE to listingInQuestion, DESCRIPTION to LText("What is wrong and what it should say", "Qué está mal y qué debería decir")),
    ),
    REMOVAL(
        "removal", LText("Request removal of a listing", "Solicitar la eliminación de una ficha"), listOf(TITLE, RELATIONSHIP, DESCRIPTION), setOf(TITLE, RELATIONSHIP, DESCRIPTION),
        mapOf(TITLE to LText("Listing, page or reference number", "Ficha, página o número de referencia"), DESCRIPTION to LText("What should be removed and why", "Qué se debe eliminar y por qué")),
        LText("Leave a way to reach you below if you would like an administrator to follow up. Do not send identity documents.", "Deje abajo una forma de contactarle si desea que un administrador le dé seguimiento. No envíe documentos de identidad."),
    ),
    INACCURATE(
        "inaccurate", LText("Report inaccurate information", "Reportar información inexacta"), report, setOf(TITLE, DESCRIPTION),
        mapOf(TITLE to listingInQuestion, DESCRIPTION to LText("What is inaccurate", "Qué es inexacto")),
    ),
    INAPPROPRIATE(
        "inappropriate", LText("Report inappropriate content", "Reportar contenido inapropiado"), listOf(TITLE, DESCRIPTION), setOf(TITLE, DESCRIPTION),
        mapOf(TITLE to listingInQuestion, DESCRIPTION to LText("What is disrespectful or harmful", "Qué es irrespetuoso o dañino")),
    ),
    GENERAL(
        "general", LText("General inquiry or feedback", "Consulta general o comentarios"), listOf(TITLE, DESCRIPTION), setOf(TITLE, DESCRIPTION),
        mapOf(DESCRIPTION to LText("Your message", "Su mensaje")),
    ),
    ;

    /** In the order of [SubmitField], so every category reads the same way. */
    val fields: List<SubmitField> = (fields + listOf(SUBMITTER_NAME, SUBMITTER_EMAIL, SUBMITTER_PHONE)).sorted()

    fun labelOf(field: SubmitField): LText = names[field] ?: field.label
}
