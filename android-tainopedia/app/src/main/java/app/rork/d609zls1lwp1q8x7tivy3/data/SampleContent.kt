package app.rork.d609zls1lwp1q8x7tivy3.data

import java.math.BigDecimal
import java.time.LocalDate

/**
 * Demonstration content. Entries named "Sample" are invented placeholders and flagged isDemo.
 * Real books, places and people carry only widely documented facts; anything unconfirmed stays null.
 */
object SampleContent {
    private val PR = LText("Puerto Rico")
    private val DR = LText("Dominican Republic", "República Dominicana")
    private val US = LText("United States", "Estados Unidos")
    private val CUBA = LText("Cuba")
    private val MD = LText("Maryland")
    private val NY = LText("New York", "Nueva York")
    private val FL = LText("Florida")
    private val community = LText("Sample Community", "Comunidad de muestra")
    private val circle = LText("Sample Language Circle", "Círculo de idioma de muestra")
    private val workshops = LText("Workshops", "Talleres")
    private val talks = LText("Talks", "Charlas")
    private val commissions = LText("Commissioned work", "Trabajos por encargo")
    private val performances = LText("Performances", "Presentaciones")
    private val research = LText("Research help", "Ayuda con investigación")
    private val visits = LText("Visits", "Visitas")

    private fun demo(
        id: String, en: String, es: String, category: DirectoryCategory, country: LText, city: String, specialtyEn: String, specialtyEs: String,
        service: LText, state: LText? = null, territory: LText? = null, organization: LText? = null, communityId: String? = null, affiliation: LText? = null,
    ) = Listing(
        id = id, name = LText(en, es), category = category, country = country, state = state, territory = territory, city = LText(city),
        biography = LText(
            "This is a demonstration listing. It shows where an approved biography, written and confirmed by the listed person or organization, will appear.",
            "Esta es una ficha de demostración. Muestra dónde aparecerá una biografía aprobada, escrita y confirmada por la persona u organización.",
        ),
        specialties = listOf(LText(specialtyEn, specialtyEs)), services = listOf(service), organization = organization, community = affiliation, communityId = communityId,
    )

    private val listings = listOf(
        demo("sample-community", "Sample Community", "Comunidad de muestra", DirectoryCategory.TRIBAL_COMMUNITY, US, "Utuado", "Community life", "Vida comunitaria", visits, territory = PR, communityId = "c1", affiliation = community),
        demo("sample-regalia", "Sample Regalia Maker", "Creador de atuendos de muestra", DirectoryCategory.REGALIA_MAKER, DR, "Samaná", "Regalia", "Atuendos", commissions),
        demo("sample-circle", "Sample Language Circle", "Círculo de idioma de muestra", DirectoryCategory.CULTURAL_ORGANIZATION, US, "Silver Spring", "Language", "Idioma", workshops, state = MD, organization = circle, communityId = "c2"),
        demo("sample-elder", "Sample Elder", "Persona anciana de muestra", DirectoryCategory.ELDER, US, "Utuado", "Oral history", "Historia oral", talks, territory = PR, affiliation = community),
        demo("sample-keeper", "Sample Knowledge Keeper", "Guardián del conocimiento de muestra", DirectoryCategory.KNOWLEDGE_KEEPER, CUBA, "Baracoa", "Plant knowledge", "Conocimiento de plantas", talks),
        demo("sample-leader", "Sample Community Leader", "Líder comunitario de muestra", DirectoryCategory.COMMUNITY_LEADER, US, "New York City", "Community organizing", "Organización comunitaria", talks, state = NY, affiliation = community),
        demo("sample-educator", "Sample Cultural Educator", "Educador cultural de muestra", DirectoryCategory.CULTURAL_EDUCATOR, US, "Orlando", "School programs", "Programas escolares", workshops, state = FL),
        demo("sample-historian", "Sample Historian", "Historiador de muestra", DirectoryCategory.HISTORIAN, DR, "Santo Domingo", "Caribbean history", "Historia del Caribe", research),
        demo("sample-linguist", "Sample Linguist", "Lingüista de muestra", DirectoryCategory.LINGUIST, US, "Silver Spring", "Language", "Idioma", research, state = MD, organization = circle),
        demo("sample-genealogist", "Sample Genealogist", "Genealogista de muestra", DirectoryCategory.GENEALOGIST, US, "San Juan", "Family records", "Registros familiares", research, territory = PR),
        demo("sample-author", "Sample Author", "Autor de muestra", DirectoryCategory.AUTHOR, US, "Miami", "Children's books", "Libros infantiles", talks, state = FL),
        demo("sample-singer", "Sample Singer", "Cantante de muestra", DirectoryCategory.SINGER, US, "Ponce", "Song", "Canto", performances, territory = PR),
        demo("sample-recording", "Sample Recording Artist", "Artista de grabación de muestra", DirectoryCategory.RECORDING_ARTIST, US, "New York City", "Recorded music", "Música grabada", performances, state = NY),
        demo("sample-drummer", "Sample Drummer", "Tamborero de muestra", DirectoryCategory.DRUMMER, DR, "Samaná", "Percussion", "Percusión", performances),
        demo("sample-dancer", "Sample Dancer", "Danzante de muestra", DirectoryCategory.DANCER, US, "Baltimore", "Dance", "Danza", performances, state = MD),
        demo("sample-headdress", "Sample Headdress Designer", "Diseñador de tocados de muestra", DirectoryCategory.HEADDRESS_DESIGNER, US, "Ponce", "Regalia", "Atuendos", commissions, territory = PR),
        demo("sample-jewelry", "Sample Jewelry Maker", "Joyero de muestra", DirectoryCategory.JEWELRY_MAKER, CUBA, "Baracoa", "Jewelry", "Joyería", commissions),
        demo("sample-instruments", "Sample Instrument Maker", "Creador de instrumentos de muestra", DirectoryCategory.INSTRUMENT_MAKER, US, "Utuado", "Percussion", "Percusión", commissions, territory = PR),
        demo("sample-artisan", "Sample Potter", "Alfarero de muestra", DirectoryCategory.ARTISAN, DR, "Santo Domingo", "Pottery", "Alfarería", commissions),
        demo("sample-business", "Sample Indigenous Business", "Negocio indígena de muestra", DirectoryCategory.INDIGENOUS_BUSINESS, US, "Orlando", "Traditional foods", "Alimentos tradicionales", LText("Retail", "Venta"), state = FL),
        demo("sample-performers", "Sample Performance Group", "Grupo artístico de muestra", DirectoryCategory.CULTURAL_PERFORMER, US, "New York City", "Dance", "Danza", performances, state = NY),
        demo("sample-museum", "Sample Museum", "Museo de muestra", DirectoryCategory.MUSEUM, DR, "Santo Domingo", "Collections", "Colecciones", visits),
        Listing("caguana", LText("Caguana Indigenous Ceremonial Center", "Centro Ceremonial Indígena de Caguana"), DirectoryCategory.HISTORICAL_SITE, US, LText("A historic site in Utuado, Puerto Rico. Visitor details, history and sources will be added after review.", "Un sitio histórico en Utuado, Puerto Rico. Los detalles de visita, la historia y las fuentes se añadirán tras su revisión."), territory = PR, city = LText("Utuado"), address = "Carr. 111 Km 12.4, Bo. Caguana, Utuado, PR 00641", addressSource = "Discover Puerto Rico", point = GeoPoint(18.29487, -66.780974), photo = SitePhoto.CAGUANA, services = listOf(visits), isDemo = false),
        Listing("tibes", LText("Tibes Indigenous Ceremonial Center", "Centro Ceremonial Indígena de Tibes"), DirectoryCategory.HISTORICAL_SITE, US, LText("A historic site in Ponce, Puerto Rico. Visitor details, history and sources will be added after review.", "Un sitio histórico en Ponce, Puerto Rico. Los detalles de visita, la historia y las fuentes se añadirán tras su revisión."), territory = PR, city = LText("Ponce"), address = "Carr. PR-503 Km 2.2, Ponce, Puerto Rico", addressSource = "topuertorico.org", point = GeoPoint(18.041456, -66.619963), photo = SitePhoto.TIBES, services = listOf(visits), isDemo = false),
        Listing("hombre-dominicano", LText("Museo del Hombre Dominicano"), DirectoryCategory.MUSEUM, DR, LText("A museum in Santo Domingo with collections from the first inhabitants of the island of Hispaniola. Hours, exhibitions and history will be added after review.", "Un museo en Santo Domingo con colecciones de los primeros habitantes de la isla La Española. El horario, las exposiciones y la historia se añadirán tras su revisión."), city = LText("Santo Domingo"), website = "https://museosrd.gob.do/museos/museo-del-hombre-dominicano/", address = "Plaza de la Cultura, Av. Pedro Henríquez Ureña, Santo Domingo, República Dominicana", addressSource = "museosrd.gob.do", photo = SitePhoto.HOMBRE_DOMINICANO, services = listOf(visits), isDemo = false),
        Listing("american-indian-museum", LText("National Museum of the American Indian", "Museo Nacional del Indígena Americano"), DirectoryCategory.MUSEUM, US, LText("A Smithsonian museum on the National Mall in Washington, D.C. Hours, exhibitions and history will be added after review.", "Un museo del Smithsonian en el National Mall de Washington, D.C. El horario, las exposiciones y la historia se añadirán tras su revisión."), state = LText("D.C."), city = LText("Washington"), website = "https://americanindian.si.edu/visit/dc", address = "Fourth Street & Independence Avenue SW, Washington, DC 20560", addressSource = "americanindian.si.edu", photo = SitePhoto.AMERICAN_INDIAN_MUSEUM, services = listOf(visits), isDemo = false),
        Listing("museo-americas", LText("Museo de las Américas"), DirectoryCategory.MUSEUM, US, LText("A museum in the Cuartel de Ballajá in Old San Juan, Puerto Rico. Hours, exhibitions and history will be added after review.", "Un museo en el Cuartel de Ballajá, en el Viejo San Juan, Puerto Rico. El horario, las exposiciones y la historia se añadirán tras su revisión."), territory = PR, city = LText("San Juan"), address = "Cuartel de Ballajá, San Juan, PR 00901", services = listOf(visits), isDemo = false),
        Listing("museo-barrio", LText("El Museo del Barrio"), DirectoryCategory.MUSEUM, US, LText("A museum in East Harlem, New York City. Hours, exhibitions and history will be added after review.", "Un museo en East Harlem, ciudad de Nueva York. El horario, las exposiciones y la historia se añadirán tras su revisión."), state = NY, city = LText("New York City"), website = "https://elmuseo.org", address = "1230 5th Avenue, New York, NY 10029", addressSource = "elmuseo.org", services = listOf(visits), isDemo = false),
        Listing("centro-leon", LText("Centro León"), DirectoryCategory.MUSEUM, DR, LText("A cultural center and museum in Santiago, Dominican Republic. Hours, exhibitions and history will be added after review.", "Un centro cultural y museo en Santiago, República Dominicana. El horario, las exposiciones y la historia se añadirán tras su revisión."), city = LText("Santiago"), website = "https://centroleon.org.do", address = "Av. 27 de Febrero 146, Villa Progreso, Santiago, República Dominicana", addressSource = "centroleon.org.do", services = listOf(visits), isDemo = false),
    )

    private val demoEvent = LText("This is a demonstration event showing how a hosting organization can describe its program.", "Este es un evento de demostración que muestra cómo una organización puede describir su programa.")
    private val demoHost = LText("Sample host", "Anfitrión de muestra")
    private val demoAdmission = LText("Sample: free admission", "Muestra: entrada gratuita")
    private fun demoEvent(id: String, en: String, es: String, category: EventCategory, date: LocalDate, days: Long, location: LText, art: Art) =
        CulturalEvent(id, LText(en, es), category, date, date.plusDays(days - 1), location, demoHost, demoEvent, EventStatus.PLANNED, art, demoAdmission)
    private val online = LText("Online", "En línea")

    private val events = listOf(
        CulturalEvent(
            id = "areito-yukayu-guayiga", title = LText("Areíto Yukayú Guáyiga"), category = EventCategory.AREITO,
            start = LocalDate.of(2027, 4, 24), end = LocalDate.of(2027, 4, 25), location = LText("Montgomery County, Maryland"), host = LText("T.A.I.N.O."),
            description = LText("An Areíto planned for April 24–25, 2027 in Montgomery County, Maryland, hosted by T.A.I.N.O. The program, venue, admission and registration details will be added once the host confirms them.", "Un Areíto planificado para el 24 y 25 de abril de 2027 en Montgomery County, Maryland, organizado por T.A.I.N.O. El programa, el lugar, la entrada y la inscripción se añadirán cuando el anfitrión los confirme."),
            status = EventStatus.PLANNED, art = Art.COAST, isFeatured = true,
        ),
        demoEvent("sample-language-workshop", "Sample Language Workshop", "Taller de idioma de muestra", EventCategory.WORKSHOP, LocalDate.of(2027, 2, 20), 1, LText("Silver Spring, Maryland"), Art.LIBRARY),
        demoEvent("sample-virtual-talk", "Sample Virtual Genealogy Talk", "Charla virtual de genealogía de muestra", EventCategory.VIRTUAL, LocalDate.of(2027, 3, 13), 1, online, Art.LIBRARY),
        demoEvent("sample-powwow", "Sample Intertribal Powwow", "Powwow intertribal de muestra", EventCategory.POWWOW, LocalDate.of(2027, 5, 15), 2, LText("Baltimore, Maryland"), Art.VALLEY),
        demoEvent("sample-celebration", "Sample Taíno Cultural Celebration", "Celebración cultural taína de muestra", EventCategory.CELEBRATION, LocalDate.of(2027, 6, 19), 1, LText("Utuado, Puerto Rico"), Art.VALLEY),
        demoEvent("sample-conference", "Sample Caribbean Studies Conference", "Conferencia de estudios caribeños de muestra", EventCategory.CONFERENCE, LocalDate.of(2027, 9, 10), 3, LText("San Juan, Puerto Rico"), Art.COAST),
        demoEvent("sample-gathering", "Sample Community Conuco Day", "Día comunitario del conuco de muestra", EventCategory.GATHERING, LocalDate.of(2027, 5, 8), 1, LText("Utuado, Puerto Rico"), Art.CONUCO),
    )

    private fun placeholder(section: LearnSection, en: String, es: String) = Resource(
        id = "sample-${section.name.lowercase().replace('_', '-')}", title = LText("Sample entry: $en", "Entrada de muestra: $es"), section = section, isDemo = true,
        description = LText("This demonstration entry holds the place of a reviewed resource. It contains no historical claims.", "Esta entrada de demostración reserva el lugar de un recurso revisado. No contiene afirmaciones históricas."),
    )
    private val hispaniola = LText("Hispaniola", "La Española")

    private val resources = listOf(
        Resource("abeyno", LText("Cacique Abeyno", "Cacique Abeyno"), LearnSection.CACIQUES, LText("Research pending. No biography is published here until documented sources have been reviewed.", "Investigación pendiente. No se publicará una biografía hasta revisar fuentes documentadas."), addedOn = LocalDate.of(2026, 12, 20)),
        Resource("anacaona", LText("Anacaona"), LearnSection.CACIQUES, LText("A cacica associated with Jaragua, on the island of Hispaniola. A full biography will follow once sources have been reviewed.", "Una cacica asociada con Jaragua, en la isla La Española. La biografía completa se añadirá tras revisar las fuentes."), place = hispaniola),
        Resource("hatuey", LText("Hatuey"), LearnSection.CACIQUES, LText("A cacique from Hispaniola remembered for resisting the Spanish conquest of Cuba in the early 1500s. A full biography will follow once sources have been reviewed.", "Un cacique de La Española recordado por resistir la conquista española de Cuba a inicios del siglo XVI. La biografía completa se añadirá tras revisar las fuentes."), place = LText("Hispaniola and Cuba", "La Española y Cuba")),
        Resource("enriquillo", LText("Enriquillo"), LearnSection.CACIQUES, LText("A cacique remembered for leading an uprising in the Bahoruco mountains of Hispaniola in the early 1500s. A full biography will follow once sources have been reviewed.", "Un cacique recordado por encabezar una rebelión en la sierra de Bahoruco, La Española, a inicios del siglo XVI. La biografía completa se añadirá tras revisar las fuentes."), place = hispaniola),
        Resource("rouse", LText("The Tainos: Rise and Decline of the People Who Greeted Columbus"), LearnSection.SCHOLARLY, LText("An archaeological study of the Taíno and their ancestors. Its title reflects the scholarship of its time; Taíno communities are living today.", "Un estudio arqueológico sobre los taínos y sus antepasados. Su título refleja la visión académica de su época; las comunidades taínas viven hoy."), author = "Irving Rouse", published = "1992", citation = "Rouse, Irving. The Tainos: Rise and Decline of the People Who Greeted Columbus. Yale University Press, 1992.", place = LText("Caribbean", "Caribe"), isBook = true, verification = Verification.ACADEMICALLY_PUBLISHED, addedOn = LocalDate.of(2026, 12, 18)),
        Resource("pane", LText("An Account of the Antiquities of the Indians"), LearnSection.HISTORY, LText("A modern edition, with a study and notes by José Juan Arrom, of Fray Ramón Pané's account from the 1490s. It is a colonial source and should be read with that in mind.", "Una edición moderna, con estudio y notas de José Juan Arrom, del relato de fray Ramón Pané de la década de 1490. Es una fuente colonial y debe leerse como tal."), author = "Ramón Pané, ed. José Juan Arrom", published = "1999", citation = "Pané, Ramón. An Account of the Antiquities of the Indians. Edited by José Juan Arrom. Duke University Press, 1999.", place = hispaniola, isBook = true, verification = Verification.ACADEMICALLY_PUBLISHED, addedOn = LocalDate.of(2026, 12, 19)),
        Resource("stevens-arroyo", LText("Cave of the Jagua: The Mythological World of the Taínos"), LearnSection.SCHOLARLY, LText("A scholarly study of Taíno mythology and religious thought.", "Un estudio académico sobre la mitología y el pensamiento religioso taíno."), author = "Antonio M. Stevens-Arroyo", published = "1988", citation = "Stevens-Arroyo, Antonio M. Cave of the Jagua: The Mythological World of the Taínos. University of New Mexico Press, 1988.", place = LText("Caribbean", "Caribe"), isBook = true, verification = Verification.ACADEMICALLY_PUBLISHED, addedOn = LocalDate.of(2026, 12, 17)),
        placeholder(LearnSection.CHILDREN, "Picture book", "Libro ilustrado").copy(isBook = true),
        placeholder(LearnSection.LANGUAGE, "Pronunciation guide", "Guía de pronunciación"),
        placeholder(LearnSection.GENEALOGY, "Starting a family tree", "Cómo iniciar un árbol familiar"),
        placeholder(LearnSection.ORAL_HISTORY, "Community testimony", "Testimonio comunitario"),
        placeholder(LearnSection.MAPS, "Island map", "Mapa de una isla"),
        placeholder(LearnSection.AGRICULTURE, "Growing yuca", "Cultivo de yuca"),
        placeholder(LearnSection.LANDMARKS, "Museum guide", "Guía de museo"),
        placeholder(LearnSection.PROCLAMATIONS, "Public proclamation", "Proclama pública"),
        placeholder(LearnSection.ACCOUNTABILITY, "Correcting a common claim", "Corregir una afirmación común"),
        placeholder(LearnSection.HIGHER_EDUCATION, "Applying to college", "Solicitar ingreso a la universidad"),
        placeholder(LearnSection.REVITALIZATION, "Community practice today", "Práctica comunitaria hoy"),
    )

    private val words = listOf(
        WordEntry("conuco", "Conuco", "koh-NOO-koh", "A cultivated garden or farm plot", "Un huerto o parcela de cultivo", listOf("Konuko")),
        WordEntry("areito", "Areíto", "ah-reh-EE-toh", "A communal ceremony of song and dance", "Una ceremonia comunitaria de canto y danza", listOf("Areyto")),
        WordEntry("batey", "Batey", "bah-TAY", "A plaza or court used for gatherings and ball games", "Una plaza usada para reuniones y juegos de pelota"),
        WordEntry("bohio", "Bohío", "boh-EE-oh", "A house", "Una casa", listOf("Buhío")),
        WordEntry("cacique", "Cacique", "kah-SEE-keh", "A leader or chief", "Un líder o jefe", listOf("Kasike")),
        WordEntry("canoa", "Canoa", "kah-NOH-ah", "A canoe", "Una canoa", listOf("Kanoa")),
        WordEntry("casabe", "Casabe", "kah-SAH-beh", "Flatbread made from yuca", "Pan plano hecho de yuca", listOf("Cazabe")),
        WordEntry("hamaca", "Hamaca", "ah-MAH-kah", "A hammock", "Una hamaca", listOf("Hamaka")),
        WordEntry("huracan", "Huracán", "oo-rah-KAHN", "A hurricane or great storm", "Un huracán o gran tormenta"),
        WordEntry("yuca", "Yuca", "YOO-kah", "Cassava, a staple root crop", "Yuca, un cultivo básico de raíz"),
    )

    private val institutions = listOf(
        Institution("uf", "University of Florida", LText("Gainesville, Florida"), "https://www.ufl.edu", Art.CAMPUS_A, address = "UF Welcome Center, Museum Road and Reitz Union Drive, Gainesville, FL 32611"),
        Institution("upr", "University of Puerto Rico", LText("Puerto Rico"), "https://www.upr.edu", Art.CAMPUS_A),
        Institution("hunter", "Hunter College", LText("New York City, New York", "Ciudad de Nueva York, Nueva York"), "https://hunter.cuny.edu", Art.CAMPUS_B, address = "695 Park Avenue, New York, NY 10065"),
        Institution("bmcc", "Borough of Manhattan Community College", LText("New York City, New York", "Ciudad de Nueva York, Nueva York"), "https://www.bmcc.cuny.edu", Art.CAMPUS_B, address = "199 Chambers Street, New York, NY 10007"),
        Institution("miami", "University of Miami", LText("Coral Gables, Florida"), "https://www.miami.edu", Art.CAMPUS_A),
        Institution("yale", "Yale University", LText("New Haven, Connecticut"), "https://www.yale.edu", Art.CAMPUS_C, address = "Yale Visitor Center, 149 Elm Street, New Haven, CT"),
    )

    private val programs = ProgramCategory.entries.map {
        Program("sample-program-${it.name.lowercase()}", LText("Sample: ${it.label.en}", "Muestra: ${it.label.es}"), it, LText("Shows where confirmed entries of this kind will appear. It is not offered by any school.", "Muestra dónde aparecerán entradas confirmadas de este tipo. Ninguna institución lo ofrece."))
    }

    private val communities = listOf(
        CommunitySpace("c1", "sample-community", community, LText("Sample text: this community describes its own eligibility here.", "Texto de muestra: la comunidad describe aquí sus propios requisitos."), listOf(
            MembershipCategory("c1-individual", LText("Individual", "Individual"), MembershipKind.PAID, BigDecimal("100.00"), PriceBasis.PER_YEAR, listOf(LText("Sample benefit: member newsletter", "Beneficio de muestra: boletín para miembros"), LText("Sample benefit: gatherings", "Beneficio de muestra: encuentros"))),
            MembershipCategory("c1-elder", LText("Elder, complimentary", "Persona anciana, de cortesía"), MembershipKind.COMPLIMENTARY, BigDecimal.ZERO, PriceBasis.WHOLE_TERM, listOf(LText("Sample benefit: all activities", "Beneficio de muestra: todas las actividades"))),
            MembershipCategory("c1-lifetime", LText("Lifetime", "Vitalicia"), MembershipKind.LIFETIME, BigDecimal("500.00"), PriceBasis.WHOLE_TERM, listOf(LText("Sample benefit: no renewals", "Beneficio de muestra: sin renovaciones"))),
        )),
        CommunitySpace("c2", "sample-circle", circle, LText("Sample text: this organization is open to language learners.", "Texto de muestra: la organización está abierta a estudiantes del idioma."), listOf(
            MembershipCategory("c2-learner", LText("Learner", "Estudiante"), MembershipKind.PAID, BigDecimal("8.00"), PriceBasis.PER_MONTH, listOf(LText("Sample benefit: study group", "Beneficio de muestra: grupo de estudio"))),
            MembershipCategory("c2-friend", LText("Friend, free", "Amistad, gratuita"), MembershipKind.FREE, BigDecimal.ZERO, PriceBasis.WHOLE_TERM, listOf(LText("Sample benefit: announcements", "Beneficio de muestra: anuncios"))),
        )),
    )

    private val today: LocalDate = LocalDate.now()
    private fun campaign(id: String, days: Set<LocalDate>, headline: LText, approved: Boolean = true) =
        Campaign(id, "Sample advertiser", headline, LText("Sample sponsor message", "Mensaje de patrocinador de muestra"), Art.CRAFT, days, approved, "menu/advertise")
    private val campaigns = listOf(
        campaign("ad-1", (0L..30L).map { today.plusDays(it) }.toSet(), LText("Your banner could be here", "Su anuncio podría estar aquí")),
    ) + (2..6).map { n -> campaign("ad-$n", setOf(today.plusDays(4), today.plusDays(3L + n)), LText("Sample banner $n", "Anuncio de muestra $n"), approved = false) }

    private val slides = listOf(
        Slide("living", LText("Living heritage, living people", "Herencia viva, gente viva"), LText("Explore Taíno history and culture", "Explore la historia y cultura taína"), Art.VALLEY, "learn-hub"),
        Slide("areito", LText("Areíto Yukayú Guáyiga"), LText("April 24–25, 2027 · Maryland", "24 y 25 de abril de 2027 · Maryland"), Art.COAST, "event/areito-yukayu-guayiga"),
        Slide("study", LText("Learn from the roots", "Aprenda desde la raíz"), LText("Higher education and study", "Educación superior y estudio"), Art.LIBRARY, "highered"),
    )

    val catalog = Catalog(listings, events, resources, words, institutions, Healthcare.providers, programs, communities, campaigns, slides, wordOfTheDayId = "conuco")
}
