package app.rork.d609zls1lwp1q8x7tivy3.data

/** Ownership, purpose and eligibility stay separate: a provider's group never implies who it accepts. */
enum class HealthGroup(val label: LText, val isClinical: Boolean = true) {
    NATIVE_FOCUSED(LText("Native-focused, open to the public", "Enfoque indígena, abierto al público")),
    TRIBAL(LText("Tribal healthcare", "Salud tribal")),
    NATIVE_SPECIFIC(LText("Native-specific", "Específico para indígenas")),
    FEDERAL(LText("Federal Indigenous healthcare", "Salud indígena federal")),
    NATIVE_OWNED(LText("Native American-owned", "De propietarios indígenas")),
    SUPPORT(LText("Community support and referrals", "Apoyo comunitario y referidos"), isClinical = false),
    BUSINESS(LText("Medical supplies and staffing", "Suministros y personal médico"), isClinical = false),
    NATIONAL(LText("National organizations", "Organizaciones nacionales"), isClinical = false),
}

enum class Access(val label: LText) {
    OPEN(LText("Open to the General Public", "Abierto al público general")),
    NO_ENROLLMENT(LText("No Tribal Enrollment Required", "No requiere inscripción tribal")),
    RESTRICTED(LText("Published eligibility requirements", "Requisitos de elegibilidad publicados")),
    UNKNOWN(LText("Eligibility requires confirmation", "Elegibilidad por confirmar")),
}

data class HealthProvider(
    val id: String,
    val name: String,
    /** Null for national organizations and businesses that serve no single state. */
    val state: LText? = null,
    val city: String? = null,
    val address: String? = null,
    val phones: List<String> = emptyList(),
    val website: String? = null,
    val email: String? = null,
    val groups: Set<HealthGroup> = emptySet(),
    val services: LText? = null,
    /** Empty means unknown, never "not accepted". */
    val access: Set<Access> = emptySet(),
    val eligibility: LText? = null,
    val eligibilitySource: String? = null,
    val note: LText? = null,
    val links: List<Pair<LText, String>> = emptyList(),
    val verification: Verification = Verification.PENDING,
) {
    val isClinical get() = groups.none { !it.isClinical }
    val place: LText get() = when {
        state == null -> LText("United States", "Estados Unidos")
        city == null -> state
        else -> LText("$city, ${state.en}", "$city, ${state.inLanguage("es")}")
    }
}

/** Starting records supplied by the owner on 2026-12-27. Access badges were read on the provider's own website the same day. */
object Healthcare {
    private val spanishNames = mapOf(
        "Hawaii" to "Hawái", "Louisiana" to "Luisiana", "Michigan" to "Míchigan", "Mississippi" to "Misisipi", "Missouri" to "Misuri", "New Hampshire" to "Nuevo Hampshire",
        "New Jersey" to "Nueva Jersey", "New Mexico" to "Nuevo México", "New York" to "Nueva York", "North Carolina" to "Carolina del Norte", "North Dakota" to "Dakota del Norte",
        "Oregon" to "Oregón", "Pennsylvania" to "Pensilvania", "South Carolina" to "Carolina del Sur", "South Dakota" to "Dakota del Sur", "West Virginia" to "Virginia Occidental",
        "U.S. Virgin Islands" to "Islas Vírgenes de EE. UU.",
    )

    val states: List<LText> = (
        "Alabama,Alaska,Arizona,Arkansas,California,Colorado,Connecticut,Delaware,Florida,Georgia,Hawaii,Idaho,Illinois,Indiana,Iowa,Kansas,Kentucky,Louisiana,Maine,Maryland," +
            "Massachusetts,Michigan,Minnesota,Mississippi,Missouri,Montana,Nebraska,Nevada,New Hampshire,New Jersey,New Mexico,New York,North Carolina,North Dakota,Ohio,Oklahoma,Oregon," +
            "Pennsylvania,Puerto Rico,Rhode Island,South Carolina,South Dakota,Tennessee,Texas,U.S. Virgin Islands,Utah,Vermont,Virginia,Washington,Washington D.C.,West Virginia,Wisconsin,Wyoming"
        ).split(',').map { LText(it, spanishNames[it]) }

    private val open = setOf(Access.OPEN)
    private val openNoEnrollment = setOf(Access.OPEN, Access.NO_ENROLLMENT)
    private val focused = setOf(HealthGroup.NATIVE_FOCUSED)
    private val tribal = setOf(HealthGroup.TRIBAL)
    private val federal = setOf(HealthGroup.FEDERAL)
    private val support = setOf(HealthGroup.SUPPORT)
    private val business = setOf(HealthGroup.NATIVE_OWNED, HealthGroup.BUSINESS)
    private val national = setOf(HealthGroup.NATIONAL)

    private val wellness = LText("Mental health, recovery and wellness resources", "Recursos de salud mental, recuperación y bienestar")
    private val recovery = LText("Addiction recovery and wellness", "Recuperación de adicciones y bienestar")
    private val dental = LText("Dental care", "Atención dental")
    private val behavioral = LText("Behavioral health", "Salud conductual")
    private val notClinic = LText("Listed as a community assistance and referral resource, not a hospital or medical clinic.", "Figura como recurso de asistencia comunitaria y referidos, no como hospital ni clínica médica.")

    private fun at(
        id: String, name: String, state: String, city: String? = null, address: String? = null, phone: String? = null, website: String? = null, groups: Set<HealthGroup> = emptySet(),
        services: LText? = null, access: Set<Access> = emptySet(), eligibility: LText? = null, source: String? = null, note: LText? = null, phones: List<String> = listOfNotNull(phone),
        links: List<Pair<LText, String>> = emptyList(),
    ) = HealthProvider(
        id, name, states.first { it.en == state }, city, address, phones, website, null, groups, services, access, eligibility, source, note, links,
    )

    private const val UMT = "https://www.umitribe.org/health-care"
    private const val UMT_CITY = "King William / Aylett"
    private const val SEMINOLE = "https://www.semtribe.com/services/health-and-human-services/integrative-health"
    private const val LIFELINES = "https://nativeamericanlifelines.org/"
    private const val NAHC = "https://www.nativehealth.org/"
    private const val NAHC_SOURCE = "https://www.nativehealth.org/member-services/new-patients/"
    private const val CREEK = "https://www.creekhealth.org/"

    private val nahcAccess = LText("The provider states that it is open to everyone in the community regardless of tribal affiliation or ethnicity.", "El proveedor indica que está abierto a toda la comunidad sin importar la afiliación tribal ni la etnia.")
    private val creekAccess = LText("The provider states that this hospital serves both tribal citizens and the general public.", "El proveedor indica que este hospital atiende tanto a ciudadanos tribales como al público general.")

    private val local = listOf(
        at("buford-rolin", "Buford L. Rolin Health Clinic", "Alabama", "Atmore", "429 Buford L. Rolin Drive, Atmore, AL 36502", "251-368-9136 ext. 2300", "https://pcihealthdepartment.com/"),
        at("anmc", "Alaska Native Medical Center", "Alaska", "Anchorage", "4315 Diplomacy Drive, Anchorage, AK 99508", website = "https://anmc.org/", groups = tribal,
            phones = listOf("907-563-2662", "907-729-1395"), note = LText("907-729-1395 is the Eligibility Office. Ask about eligibility exceptions.", "907-729-1395 es la Oficina de Elegibilidad. Pregunte por las excepciones de elegibilidad.")),
        at("searhc", "SouthEast Alaska Regional Health Consortium", "Alaska", website = "https://searhc.org/", groups = tribal),
        at("native-health-central", "NATIVE HEALTH Central", "Arizona", "Phoenix", "4041 North Central Avenue, Building C, Phoenix, AZ 85012", "602-279-5262", "https://www.nativehealthphoenix.org/", focused,
            LText("Primary medical, dental and behavioral health; WIC; community wellness programs", "Atención médica primaria, dental y conductual; WIC; programas comunitarios de bienestar"), open,
            LText("The provider states that it serves all individuals.", "El proveedor indica que atiende a todas las personas."), "https://www.nativehealthphoenix.org/about-us/"),
        at("naca-flagstaff", "Native Americans for Community Action", "Arizona", "Flagstaff", "2717 North Steves Boulevard, Suite 11, Flagstaff, AZ 86004", "928-526-2968", "https://nacainc.org/"),
        at("tucson-indian-center", "Tucson Indian Center", "Arizona", "Tucson", "160 North Stone Avenue, Tucson, AZ 85701", "520-884-7131", "https://ticenter.org/"),
        at("native-american-connections", "Native American Connections", "Arizona", "Phoenix", "4520 North Central Avenue, Suite 600, Phoenix, AZ 85012", "602-254-3247", "https://www.nativeconnections.org/"),
        at("pascua-yaqui-dental", "Pascua Yaqui Tribe Dental Center", "Arizona", "Tucson", website = "https://www.pascuayaqui-nsn.gov/health-services/health/dental-for-patients/", groups = setOf(HealthGroup.TRIBAL, HealthGroup.NATIVE_SPECIFIC), services = dental, access = setOf(Access.RESTRICTED),
            eligibility = LText("The published policy requires enrollment in the Pascua Yaqui Tribe, or being a dependent child, up to age 19, of an enrolled member. Contact the center for the full rules.", "La política publicada exige estar inscrito en la tribu Pascua Yaqui o ser hijo o hija dependiente, hasta los 19 años, de un miembro inscrito. Consulte al centro las reglas completas."),
            source = "https://www.pascuayaqui-nsn.gov/health-services/health/dental-for-patients/"),
        at("thundermaker", "Thundermaker Wellness Center", "Arizona", "Prescott", "1045 Whipple Street, Prescott, AZ 86305", "928-531-1930", "https://www.thundermakerwellness.com/", setOf(HealthGroup.NATIVE_OWNED), LText("Indigenous addiction recovery and behavioral healthcare", "Recuperación indígena de adicciones y salud conductual")),
        at("nahc-oakland", "Native American Health Center, Oakland", "California", "Oakland", "2950 International Boulevard, Oakland, CA 94601", "510-535-4400", NAHC, focused, access = openNoEnrollment, eligibility = nahcAccess, source = NAHC_SOURCE),
        at("nahc-san-francisco", "Native American Health Center, San Francisco", "California", "San Francisco", "160 Capp Street, San Francisco, CA 94110", "415-417-3501", NAHC, focused, access = openNoEnrollment, eligibility = nahcAccess, source = NAHC_SOURCE),
        at("bakersfield-aihp", "Bakersfield American Indian Health Project", "California", "Bakersfield", "1617 30th Street, Bakersfield, CA 93301", "661-327-4030", "https://bakersfieldaihp.org/"),
        at("fresno-aihp", "Fresno American Indian Health Project", "California", "Fresno", "1551 East Shaw Avenue, Suite 139, Fresno, CA 93710", "559-320-0490", "https://faihp.org/"),
        at("uaii", "United American Indian Involvement", "California", "Los Angeles", "1453 West Temple Street, Los Angeles, CA 90026", "213-202-3970", "https://uaii.org/"),
        at("snahc", "Sacramento Native American Health Center", "California", "Sacramento", "2020 J Street, Sacramento, CA 95811", "916-341-0575", "https://snahc.org/"),
        at("sdaihc", "San Diego American Indian Health Center", "California", "San Diego", "2630 First Avenue, San Diego, CA 92103", "619-234-2158", "https://sdaihc.org/"),
        at("ihc-santa-clara", "Indian Health Center of Santa Clara Valley", "California", "San Jose", "1333 Meridian Avenue, San Jose, CA 95125", "408-445-3400", "https://indianhealthcenter.org/"),
        at("aihs-santa-barbara", "American Indian Health and Services", "California", "Santa Barbara", "4141 State Street, Suite B-2, Santa Barbara, CA 93110", "805-681-7356", "https://aihscorp.org/"),
        at("indian-health-council", "Indian Health Council", "California", phone = "760-749-1410", website = "https://www.indianhealth.com/"),
        at("friendship-house", "Friendship House Association of American Indians", "California", "San Francisco", "56 Julian Avenue, San Francisco, CA 94103", "415-865-0964", "https://friendshiphousesf.org/", services = wellness),
        at("dihfs", "Denver Indian Health and Family Services", "Colorado", "Denver", "2880 West Holden Place, Denver, CO 80204", "303-953-6600", "https://dihfs.org/"),
        at("mashantucket", "Mashantucket Pequot Tribal Health", "Connecticut", "Mashantucket", "75 Route 2, Mashantucket, CT 06338", "860-312-8000", "https://mashantucketpequottribalhealth.com/"),
        at("nanticoke", "Nanticoke Indian Association", "Delaware", "Millsboro", phone = "302-945-3400", website = "https://www.nanticokeindians.org/", groups = support, services = LText("Healthcare support, elder assistance and mental health resources", "Apoyo en salud, asistencia a personas mayores y recursos de salud mental")),
        at("seminole-hollywood", "Seminole Tribe of Florida: Hollywood Health Center", "Florida", "Hollywood", phone = "954-962-2009", website = SEMINOLE, groups = tribal),
        at("seminole-big-cypress", "Seminole Tribe of Florida: Big Cypress Health Center", "Florida", "Big Cypress", phone = "863-983-5798", website = SEMINOLE, groups = tribal),
        at("seminole-immokalee", "Seminole Tribe of Florida: Immokalee Health Center", "Florida", "Immokalee", phone = "239-867-3400", website = SEMINOLE, groups = tribal),
        at("papa-ola-lokahi", "Papa Ola Lōkahi", "Hawaii", phone = "808-597-6550", website = "https://www.papaolalokahi.org/", note = LText("Native Hawaiian health resource. Native Hawaiian communities have their own distinct identity.", "Recurso de salud nativo hawaiano. Las comunidades nativas hawaianas tienen su propia identidad.")),
        at("fort-hall", "Fort Hall Service Unit", "Idaho", "Fort Hall", "33 North Mission Road, Fort Hall, ID 83203", "208-238-5400"),
        at("aihs-chicago", "American Indian Health Services of Chicago", "Illinois", "Chicago", "4326 West Montrose Avenue, Chicago, IL 60641", "773-883-9100", "https://aihschgo.org/"),
        at("aici", "American Indian Center of Indiana", "Indiana", "Indianapolis", "1145 East 22nd Street, Suite 205, Indianapolis, IN 46202", "317-917-8000", "https://americanindiancenter.org/"),
        at("meskwaki", "Meskwaki Health Clinic", "Iowa", "Tama", "1646 305th Street, Tama, IA 52339", "641-484-4094", "https://www.meskwaki.org/"),
        at("hunter-health", "Hunter Health", "Kansas", "Wichita", "527 North Grove, Wichita, KS 67214", "316-262-2415", "https://hunterhealth.org/"),
        at("haskell", "Haskell Indian Health Center", "Kansas", "Lawrence", "2415 Massachusetts Street, Lawrence, KS 66046", "785-843-3750"),
        at("chitimacha", "Chitimacha Health Clinic", "Louisiana", "Charenton", "3231 Chitimacha Trail, Charenton, LA 70523", "337-923-9955", "https://www.chitimacha.gov/"),
        at("wabanaki", "Wabanaki Public Health and Wellness", "Maine", "Bangor", phone = "844-844-2622", website = "https://www.wabanakiphw.org/"),
        at("lifelines-baltimore", "Native American LifeLines of Baltimore", "Maryland", "Baltimore", phone = "410-837-2258", website = LIFELINES, services = LText("Dental care, outreach, referrals, healthcare navigation and preventive health education", "Atención dental, alcance comunitario, referidos, orientación y educación preventiva"),
            note = LText("Published directories give different street addresses. Call for the current one; directions stay off until it is confirmed.", "Los directorios publicados dan direcciones distintas. Llame para saber la actual; las indicaciones quedan desactivadas hasta confirmarla.")),
        at("baltimore-aic", "Baltimore American Indian Center", "Maryland", "Baltimore", phone = "410-675-3535", website = "https://www.baltimoreamericanindiancenter.org/", groups = support, note = notClinic),
        at("lifelines-boston", "Native American LifeLines of Boston", "Massachusetts", "West Roxbury", "2077 Centre Street, West Roxbury, MA 02132", "857-203-9680", LIFELINES),
        at("aihfs", "American Indian Health and Family Services", "Michigan", "Detroit", "4880 Lawndale Street, Detroit, MI 48210", "313-846-3718", "https://aihfs.org/", focused, wellness, openNoEnrollment,
            LText("The provider states that it serves all people in need regardless of ethnicity, nationality or race. No-cost services are limited to enrolled members of federally recognized tribes and their first- or second-degree descendants.", "El proveedor indica que atiende a toda persona que lo necesite, sin importar etnia, nacionalidad ni raza. Los servicios sin costo se limitan a miembros inscritos de tribus con reconocimiento federal y a sus descendientes de primer o segundo grado."), "https://aihfs.org/faqs-resources/"),
        at("ihb-minneapolis", "Indian Health Board of Minneapolis", "Minnesota", "Minneapolis", "1315 East 24th Street, Minneapolis, MN 55404", "612-721-9800", "https://indianhealthboard.com/"),
        at("juel-fairbanks", "Juel Fairbanks Recovery Services", "Minnesota", "Saint Paul", "806 North Albert Street, Saint Paul, MN 55104", "651-644-6204", "https://juelfairbanks.org/", services = recovery),
        at("red-lake", "Red Lake Hospital", "Minnesota", "Red Lake", "24760 Hospital Drive, Red Lake, MN 56671", "218-679-0260"),
        at("choctaw-health-center", "Choctaw Health Center", "Mississippi", "Philadelphia", "210 Hospital Circle, Philadelphia, MS 39350", "601-389-4500", "https://choctawhealthcenter.org/", tribal),
        at("kc-indian-center", "Kansas City Indian Center", "Missouri", "Kansas City", "600 West 39th Street, Kansas City, MO 64111", "816-421-7608", "https://kcindiancenter.org/"),
        at("billings", "Billings Urban Indian Health and Wellness Center", "Montana", "Billings", "1230 North 30th Street, Billings, MT 59101", "406-534-4558", "https://billingsurbanindianhealth.org/"),
        at("butte", "Butte Native Wellness Center", "Montana", "Butte", "55 East Galena, Butte, MT 59701", "406-782-0461", "https://buttenwc.org/"),
        at("great-falls", "Indian Family Health Clinic", "Montana", "Great Falls", "1220 Central Avenue, Suite 2B, Great Falls, MT 59401", "406-268-1510", "https://www.ifhcgf.org/"),
        at("helena", "Helena Indian Alliance", "Montana", "Helena", "501 Euclid Avenue, Helena, MT 59601", "406-449-5796", "https://www.hia-mt.org/"),
        at("all-nations", "All Nations Health Center", "Montana", "Missoula", "830 West Central Avenue, Missoula, MT 59801", "406-829-9515", "https://www.allnations.health/"),
        at("nuihc", "Nebraska Urban Indian Health Coalition", "Nebraska", "Omaha", "2240 Landon Court, Omaha, NE 68102", "402-346-0902", "https://nuihc.com/"),
        at("nevada-urban", "Nevada Urban Indians", "Nevada", "Reno", "6512 South McCarran Boulevard, Suite A, Reno, NV 89509", "775-788-7600", "https://nevadaurbanindians.org/"),
        at("first-nations", "First Nations Community HealthSource", "New Mexico", "Albuquerque", "5608 Zuni Road SE, Albuquerque, NM 87108", "505-262-2481", "https://www.fnch.org/"),
        at("new-york-indian-council", "New York Indian Council", "New York", "Long Island City", "21-25 44th Avenue, Suite 102, Long Island City, NY 11101", "718-215-8417", "https://www.newyorkindiancouncil.org/", support, LText("Behavioral health referrals, healthcare coordination, prevention, screenings and case management", "Referidos de salud conductual, coordinación de atención, prevención, pruebas de detección y manejo de casos")),
        at("nacs-buffalo", "Native American Community Services of Erie and Niagara Counties", "New York", "Buffalo", "1005 Grant Street, Buffalo, NY 14207", "716-874-4460", "https://nacswny.org/"),
        at("seneca", "Seneca Nation Health System", "New York", phone = "716-532-5582", website = "https://www.senecahealth.org/eligibility", groups = tribal, source = "https://www.senecahealth.org/eligibility"),
        at("cherokee-hospital", "Cherokee Indian Hospital", "North Carolina", "Cherokee", "1 Hospital Road, Cherokee, NC 28719", "828-497-9163", "https://cherokeehospital.org/", tribal),
        at("sacred-pipe", "Sacred Pipe Resource Center", "North Dakota", "Mandan", "400 West Main Street, Mandan, ND 58554", "701-663-3886", "https://sacredpipe.net/"),
        at("burdick", "Quentin N. Burdick Memorial Health Care Facility", "North Dakota", "Belcourt", phone = "701-477-8444", website = "https://www.ihs.gov/GreatPlains/healthcarefacilities/turtlemountain/", groups = federal, note = LText("The number listed is for the West Clinic.", "El número indicado es el de West Clinic.")),
        at("okcic", "Oklahoma City Indian Clinic", "Oklahoma", "Oklahoma City", "4913 West Reno Avenue, Oklahoma City, OK 73127", "405-948-4900", "https://okcic.com/"),
        at("ihcrc", "Indian Health Care Resource Center", "Oklahoma", "Tulsa", "550 South Peoria Avenue, Tulsa, OK 74120", "918-588-1900", "https://ihcrc.org/"),
        at("muscogee-medical", "Muscogee Nation Medical Center", "Oklahoma", "Okmulgee", "1401 Morris Drive, Okmulgee, OK 74447", "918-756-4233", CREEK, setOf(HealthGroup.TRIBAL, HealthGroup.NATIVE_FOCUSED), LText("Hospital care", "Atención hospitalaria"), open, creekAccess, "https://www.creekhealth.org/community-hospitals/okmulgee-medical-center/"),
        at("creek-community", "Creek Nation Community Hospital", "Oklahoma", "Okemah", "1800 East Coplin Road, Okemah, OK 74859", "918-623-1424", CREEK, setOf(HealthGroup.TRIBAL, HealthGroup.NATIVE_FOCUSED), LText("Hospital care", "Atención hospitalaria"), open, creekAccess, "https://www.creekhealth.org/community-hospitals/creek-nation-community-hospital/"),
        at("cherokee-nation", "Cherokee Nation Health Services", "Oklahoma", "Tahlequah", phone = "918-458-3100", website = "https://www.cherokee.org/", groups = tribal),
        at("choctaw-nation", "Choctaw Nation Health Services Authority", "Oklahoma", website = "https://www.choctawnation.com/about/health/", groups = tribal, phones = listOf("918-567-7000", "800-349-7026")),
        at("chickasaw-ada", "Chickasaw Nation Ada Behavioral Health Clinic", "Oklahoma", "Ada", "1921 Stonecipher Boulevard, Ada, OK 74820", "580-421-4591", "https://chickasaw.net/", tribal, behavioral),
        at("nara", "Native American Rehabilitation Association of the Northwest", "Oregon", "Portland", "1776 Southwest Madison Street, Portland, OR 97205", "503-224-1044", "https://naranorthwest.org/", services = wellness),
        at("warm-springs", "Warm Springs Health and Wellness Center", "Oregon", "Warm Springs", phone = "541-553-1196", website = "https://www.ihs.gov/Portland/healthcarefacilities/warmsprings/", groups = federal),
        at("narragansett", "Narragansett Indian Health Center", "Rhode Island", "Charlestown", "51 Old Mill Road, Charlestown, RI 02813", "401-364-1268"),
        at("catawba", "Catawba Service Unit", "South Carolina", "Rock Hill", "2893 Sturgis Road, Rock Hill, SC 29730", "803-366-9090"),
        at("sduih", "South Dakota Urban Indian Health", "South Dakota", "Pierre", "1714 Abbey Road, Pierre, SD 57501", "605-224-8841", "https://sduih.org/"),
        at("pine-ridge", "Pine Ridge Hospital", "South Dakota", "Pine Ridge", "East Highway 18, Pine Ridge, SD 57770", "605-867-5131"),
        at("oyate", "Oyate Health Center", "South Dakota", "Rapid City", phone = "605-355-2500", website = "https://www.greatplainstribalhealth.org/"),
        at("naia-tennessee", "Native American Indian Association of Tennessee", "Tennessee", phone = "615-232-9179", website = "https://naiatn.org/", groups = support, note = notClinic),
        at("uitct", "Urban Inter-Tribal Center of Texas", "Texas", "Dallas", "1261 Record Crossing Road, Dallas, TX 75235", "214-941-1050", "https://uitct.org/"),
        at("ait-san-antonio", "American Indians in Texas at the Spanish Colonial Missions", "Texas", "San Antonio", "1313 Guadalupe Street, Suite 204, San Antonio, TX 78207", "210-227-4940", "https://aitscm.org/"),
        at("salt-lake", "Urban Indian Center of Salt Lake", "Utah", "Salt Lake City", "120 West 1300 South, Salt Lake City, UT 84115", "801-486-4877", "https://www.uicsl.org/"),
        at("mid-atlantic", "Mid-Atlantic Tribal Health Center", "Virginia", "Charles City", "2401 Roxbury Road, Charles City, VA 23030", website = "https://www.ihs.gov/Nashville/healthcarefacilities/mid-atlantic/", groups = setOf(HealthGroup.FEDERAL, HealthGroup.NATIVE_SPECIFIC), access = setOf(Access.RESTRICTED), phones = listOf("804-622-0011", "804-622-0012"),
            eligibility = LText("Serves citizens of federally recognized tribal nations.", "Atiende a ciudadanos de naciones tribales con reconocimiento federal."), source = "https://www.ihs.gov/Nashville/healthcarefacilities/mid-atlantic/"),
        at("aylett-wellness", "Upper Mattaponi: Aylett Family Wellness", "Virginia", UMT_CITY, phone = "804-769-0041", website = UMT, groups = tribal, services = LText("Family wellness", "Bienestar familiar")),
        at("aylett-dentistry", "Upper Mattaponi: Aylett Family Dentistry", "Virginia", UMT_CITY, phone = "804-769-0041", website = UMT, groups = tribal, services = dental),
        at("umt-behavioral", "Upper Mattaponi: UMT Behavioral Health", "Virginia", UMT_CITY, phone = "804-769-0041", website = UMT, groups = tribal, services = behavioral),
        at("umt-pharmacy", "Upper Mattaponi: UMT Pharmacy", "Virginia", UMT_CITY, phone = "804-769-0041", website = UMT, groups = tribal, services = LText("Pharmacy", "Farmacia")),
        at("sihb", "Seattle Indian Health Board", "Washington", "Seattle", "611 12th Avenue South, Seattle, WA 98144", "206-324-9360", "https://www.sihb.org/", focused, LText("Medical, mental and behavioral health services", "Servicios médicos, de salud mental y conductual"), openNoEnrollment,
            LText("The provider states that most primary care services are available to everyone. Some services and programs are for eligible Native patients only.", "El proveedor indica que la mayoría de los servicios de atención primaria están disponibles para todos. Algunos servicios y programas son solo para pacientes indígenas elegibles."), "https://www.sihb.org/about/"),
        at("native-project", "The NATIVE Project", "Washington", "Spokane", "1803 West Maxwell, Spokane, WA 99201", "509-325-5502", "https://nativeproject.org/"),
        at("tulalip", "Tulalip Health System", "Washington", "Tulalip", "7520 Totem Beach Road, Tulalip, WA 98271", "360-716-4511", "https://www.tulaliphealthsystem.com/", tribal),
        at("ignace", "Gerald L. Ignace Indian Health Center", "Wisconsin", "Milwaukee", "930 West Historic Mitchell Street, Milwaukee, WI 53204", "414-383-9526", "https://gliihc.net/"),
        at("oneida", "Oneida Community Health Center", "Wisconsin", phone = "920-869-2711", groups = tribal),
        at("warm-valley", "Warm Valley Health Care", "Wyoming", "Fort Washakie", "9 Black Coal Drive, Fort Washakie, WY 82514", "307-332-7300", note = LText("Wind River Service Unit.", "Unidad de servicio Wind River.")),
    )

    private fun company(id: String, name: String, website: String, en: String, es: String, phone: String? = null, email: String? = null) =
        HealthProvider(id, name, website = website, services = LText(en, es), phones = listOfNotNull(phone), email = email, groups = business)

    private val businesses = listOf(
        company("buy-indian-medical", "Buy Indian Medical", "https://www.buyindianmedical.com/about", "Medical, dental and laboratory equipment", "Equipo médico, dental y de laboratorio", "800-965-7786"),
        company("arrowhead", "Arrowhead Medical Supply", "https://arrowheadmedicalsupply.com/", "Medical supplies and healthcare equipment", "Suministros médicos y equipo de salud"),
        company("bb-health", "B&B Health Services", "https://www.bandbhealth.com/", "Medical supplies, orthopedic bracing and healthcare products", "Suministros médicos, soportes ortopédicos y productos de salud", "256-444-4740"),
        company("tribal-staffing", "Tribal Staffing", "https://tribalstaffing.com/", "Healthcare recruitment and staffing", "Reclutamiento y personal de salud", "512-922-5105", "kaine@tribalstaffing.com"),
        company("worldwide-staffing", "Worldwide Medical Staffing", "https://www.wwmedical.com/", "Clinical staffing and healthcare workforce services", "Personal clínico y servicios de fuerza laboral en salud", "480-878-2484", "info@wwmedical.com"),
        company("si-staffing", "SI Medical Staffing", "https://www.simedicalstaffing.com/", "Healthcare staffing and rural medical workforce support", "Personal de salud y apoyo médico rural", "308-360-1552", "meg@simedicalstaffing.com"),
    )

    private val organizations = listOf(
        HealthProvider("ihs", "Indian Health Service", website = "https://www.ihs.gov/", groups = national + HealthGroup.FEDERAL, services = LText("Federal Indigenous healthcare", "Salud indígena federal"),
            links = listOf(LText("Patient resources", "Recursos para pacientes") to "https://www.ihs.gov/forpatients/", LText("Eligibility information", "Información de elegibilidad") to "https://www.ihs.gov/AboutIHS/eligibility/")),
        HealthProvider("ncuih", "National Council of Urban Indian Health", website = "https://ncuih.org/", groups = national, services = LText("National Indigenous healthcare advocacy and resources", "Defensa y recursos nacionales de salud indígena"),
            links = listOf(LText("Urban Indian Organization Directory", "Directorio de organizaciones indígenas urbanas") to "https://ncuih.org/uio-directory/")),
        HealthProvider("nihb", "National Indian Health Board", website = "https://www.nihb.org/", phones = listOf("202-507-4070"), groups = national, services = LText("Tribal public health and healthcare advocacy", "Salud pública tribal y defensa de la atención médica")),
        HealthProvider("uihi", "Urban Indian Health Institute", website = "https://www.uihi.org/", groups = national, services = LText("Indigenous healthcare research and epidemiology", "Investigación y epidemiología en salud indígena"),
            links = listOf(LText("Healthcare organization profiles", "Perfiles de organizaciones de salud") to "https://www.uihi.org/urban-indian-health/urban-indian-organization-profiles/")),
        HealthProvider("aaip", "Association of American Indian Physicians", website = "https://www.aaip.org/", phones = listOf("405-946-7072"), groups = national, services = LText("Native American physicians and medical education", "Médicos indígenas y educación médica")),
        HealthProvider("aicaf", "American Indian Cancer Foundation", website = "https://americanindiancancer.org/", groups = national, services = LText("Indigenous cancer prevention, education and support", "Prevención, educación y apoyo sobre el cáncer")),
        HealthProvider("anthc", "Alaska Native Tribal Health Consortium", website = "https://anthc.org/", groups = national + HealthGroup.TRIBAL, services = LText("Tribal healthcare, medical research and specialty care", "Salud tribal, investigación médica y atención especializada")),
        HealthProvider("nanaina", "National Alaska Native American Indian Nurses Association", website = "https://nanainanurses.org/", groups = national, services = LText("Indigenous nursing and professional education", "Enfermería indígena y educación profesional")),
    )

    val providers: List<HealthProvider> = local + organizations + businesses
}
