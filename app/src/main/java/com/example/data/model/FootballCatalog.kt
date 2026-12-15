package com.example.data.model

/**
 * Representa una competición o liga de fútbol almacenada en la base de datos local.
 */
data class FootballLeague(
    val id: String,
    val name: String,
    val countryLabel: String,
    val sortOrder: Int = 0
)

/**
 * Representa un club o selección con métricas tácticas base en la base de datos local
 * para enriquecer el análisis de los partidos con la IA.
 */
data class FootballTeam(
    val id: Long = 0L,
    val leagueId: String,
    val name: String,
    val attackRating: Int = 78,
    val defenseRating: Int = 76,
    val playingStyle: String = "Equilibrado",
    val tacticalNote: String = "Equipo competitivo en su categoría",
    val isCustom: Boolean = false
)

/**
 * Datos semilla iniciales para poblar la base de datos local Room con ligas completas
 * y clubes de todo el mundo.
 */
object FootballCatalog {

    val initialLeagues: List<FootballLeague> = listOf(
        FootballLeague("la_liga", "La Liga", "España", 1),
        FootballLeague("premier_league", "Premier League", "Inglaterra", 2),
        FootballLeague("champions_league", "Champions League", "Europa", 3),
        FootballLeague("europa_league", "Europa / Conference League", "Europa", 4),
        FootballLeague("serie_a", "Serie A", "Italia", 5),
        FootballLeague("bundesliga", "Bundesliga", "Alemania", 6),
        FootballLeague("ligue_1", "Ligue 1", "Francia", 7),
        FootballLeague("liga_mx", "Liga MX", "México", 8),
        FootballLeague("mls", "MLS", "EE. UU. / Canadá", 9),
        FootballLeague("liga_argentina", "Liga Profesional", "Argentina", 10),
        FootballLeague("brasileirao", "Brasileirão Serie A", "Brasil", 11),
        FootballLeague("eredivisie_portugal", "Eredivisie y Liga Portugal", "Países Bajos / Portugal", 12),
        FootballLeague("efl_championship", "EFL Championship", "Inglaterra (2.ª)", 13),
        FootballLeague("selecciones", "Selecciones Nacionales", "Internacional", 14)
    )

    private fun team(
        leagueId: String,
        name: String,
        atk: Int,
        def: Int,
        style: String,
        note: String
    ) = FootballTeam(
        leagueId = leagueId,
        name = name,
        attackRating = atk,
        defenseRating = def,
        playingStyle = style,
        tacticalNote = note
    )

    val initialTeams: List<FootballTeam> = buildList {
        // 1. La Liga (20 equipos completos + históricos recientes)
        addAll(
            listOf(
                team("la_liga", "Real Madrid", 91, 84, "Transición vertical", "Alta pegada ofensiva y jerarquía en cierres"),
                team("la_liga", "Barcelona", 90, 81, "Posesión y presión alta", "Alto volumen de goles y línea defensiva adelantada"),
                team("la_liga", "Atlético de Madrid", 84, 86, "Bloque compacto y contragolpe", "Solidez defensiva como local y balón parado"),
                team("la_liga", "Athletic Club", 82, 82, "Ritmo intenso y bandas", "Muy fuerte en San Mamés con presión tras pérdida"),
                team("la_liga", "Villarreal", 82, 77, "Juego asociativo", "Partidos abiertos con tendencia a goles en ambas áreas"),
                team("la_liga", "Betis", 79, 78, "Control técnico", "Buen trato de balón y rendimiento sólido en casa"),
                team("la_liga", "Real Sociedad", 78, 80, "Posesión estructurada", "Marcadores ajustados y control del mediocampo"),
                team("la_liga", "Girona", 80, 76, "Fútbol ofensivo", "Propuesta alegre, vulnerable en transiciones"),
                team("la_liga", "Mallorca", 74, 79, "Orden defensivo", "Partidos cerrados de pocos goles"),
                team("la_liga", "Osasuna", 76, 77, "Juego directo", "Fuerte en El Sadar y eficaz en centros laterales"),
                team("la_liga", "Celta de Vigo", 78, 74, "Ofensivo por bandas", "Genera ocasiones pero concede espacios atrás"),
                team("la_liga", "Sevilla", 76, 76, "Competitivo y físico", "Irregular, fuerte en duelos divididos"),
                team("la_liga", "Rayo Vallecano", 75, 76, "Presión intensa", "Incómodo en Vallecas con transiciones rápidas"),
                team("la_liga", "Getafe", 72, 79, "Bloque bajo y fricción", "Ritmo trabado y baja anotación"),
                team("la_liga", "Espanyol", 73, 74, "Contragolpe ordenado", "Mejor rendimiento como local"),
                team("la_liga", "Alavés", 73, 75, "Juego físico", "Defensa zonal y transiciones directas"),
                team("la_liga", "Las Palmas", 74, 73, "Salida limpia", "Busca posesión pero sufre sin balón"),
                team("la_liga", "Valencia", 74, 75, "Bloque medio", "Prioriza orden táctico antes que arriesgar"),
                team("la_liga", "Leganés", 71, 75, "Repliegue intenso", "Marcadores cortos frente a rivales superiores"),
                team("la_liga", "Valladolid", 70, 72, "Directo", "Le cuesta sostener portería en cero"),
                team("la_liga", "Elche", 72, 73, "Posicional", "Ordenado en casa"),
                team("la_liga", "Levante", 73, 72, "Vertical", "Buena llegada desde segunda línea"),
                team("la_liga", "Real Oviedo", 72, 74, "Equilibrado", "Fuerte apoyo local y orden defensivo")
            )
        )

        // 2. Premier League (20 equipos completos + recién ascendidos/históricos)
        addAll(
            listOf(
                team("premier_league", "Liverpool", 91, 86, "Presión y ritmo vertical", "Regularidad alta en casa y fuera"),
                team("premier_league", "Arsenal", 88, 88, "Control y balón parado", "Defensa muy sólida y dominio territorial"),
                team("premier_league", "Manchester City", 90, 84, "Posesión dominante", "Alto volumen ofensivo y control del balón"),
                team("premier_league", "Chelsea", 85, 80, "Ataque dinámico", "Gran poderío ofensivo y partidos con goles"),
                team("premier_league", "Newcastle", 83, 81, "Intensidad física", "Muy fuerte en St. James' Park"),
                team("premier_league", "Aston Villa", 82, 79, "Transiciones rápidas", "Fuerte de local y efectivo al espacio"),
                team("premier_league", "Nottingham Forest", 79, 82, "Contragolpe letal", "Bloque sólido y eficacia en transición"),
                team("premier_league", "Brighton", 81, 77, "Salida elaborada", "Partidos dinámicos con ambos anotando"),
                team("premier_league", "Bournemouth", 80, 78, "Presión alta", "Ritmo alto y constantes llegadas"),
                team("premier_league", "Tottenham", 84, 75, "Línea muy alta", "Muchos goles a favor y en contra"),
                team("premier_league", "Manchester United", 80, 77, "Transición mixta", "Irregular en consistencia defensiva"),
                team("premier_league", "Fulham", 78, 78, "Equilibrado", "Competitivo ante rivales directos"),
                team("premier_league", "Brentford", 79, 75, "Directo y táctica fija", "Muy peligroso como local"),
                team("premier_league", "West Ham", 77, 75, "Juego físico", "Dependiente de transiciones y balón parado"),
                team("premier_league", "Crystal Palace", 76, 77, "Repliegue y velocidad", "Peligró al contragolpe"),
                team("premier_league", "Everton", 73, 79, "Bloque bajo", "Partidos cerrados y físicos"),
                team("premier_league", "Wolverhampton", 76, 73, "Ataque por bandas", "Concede ocasiones con facilidad"),
                team("premier_league", "Ipswich Town", 73, 72, "Intensidad y entrega", "Sufre ante ataques de élite"),
                team("premier_league", "Leicester City", 74, 72, "Transición rápida", "Vulnerable en defensa aérea"),
                team("premier_league", "Southampton", 72, 71, "Posesión arriesgada", "Comete errores en salida de balón"),
                team("premier_league", "Leeds United", 76, 73, "Ritmo frenético", "Presión constante y partidos abiertos"),
                team("premier_league", "Burnley", 73, 76, "Orden táctico", "Control defensivo"),
                team("premier_league", "Sunderland", 74, 74, "Verticalidad", "Empuje fuerte como local")
            )
        )

        // 3. Champions League (36+ clubes)
        addAll(
            listOf(
                team("champions_league", "Real Madrid", 91, 84, "Jerarquía europea", "Rendimiento diferencial en noches europeas"),
                team("champions_league", "Barcelona", 90, 81, "Posesión ofensiva", "Alto promedio goleador"),
                team("champions_league", "Atlético de Madrid", 84, 86, "Solidez táctica", "Difícil de superar en el Metropolitano"),
                team("champions_league", "Girona", 80, 76, "Propuesta valiente", "Sufre ante jerarquía europea"),
                team("champions_league", "Liverpool", 91, 86, "Ritmo total", "Consistente en casa y visitante"),
                team("champions_league", "Arsenal", 88, 88, "Bloque sólido", "Control de ritmo y pelota parada"),
                team("champions_league", "Manchester City", 90, 84, "Control absoluto", "Alta posesión y generación"),
                team("champions_league", "Aston Villa", 82, 79, "Eficacia al espacio", "Fuerte en Villa Park"),
                team("champions_league", "Inter de Milán", 88, 88, "3-5-2 equilibrado", "Uno de los bloques más fiables de Europa"),
                team("champions_league", "AC Milan", 83, 80, "Desequilibrio por banda", "Capaz de golpear en transición"),
                team("champions_league", "Juventus", 81, 85, "Rigor defensivo", "Baja concesión de goles"),
                team("champions_league", "Atalanta", 86, 80, "Marcaje hombre a hombre", "Fútbol intenso y goleador"),
                team("champions_league", "Bologna", 77, 77, "Presión ordenada", "Marcadores ajustados"),
                team("champions_league", "Bayern Múnich", 90, 82, "Dominio ofensivo", "Presión constante y gran pegada"),
                team("champions_league", "Bayer Leverkusen", 87, 83, "Posesión dinámica", "Fútbol fluido y constante peligro"),
                team("champions_league", "Borussia Dortmund", 84, 78, "Verticalidad", "Muy fuerte en el Signal Iduna Park"),
                team("champions_league", "RB Leipzig", 82, 79, "Presión tras pérdida", "Transiciones muy rápidas"),
                team("champions_league", "Stuttgart", 81, 77, "Juego asociativo", "Ritmo alto y ocasiones en ambos arcos"),
                team("champions_league", "PSG", 88, 82, "Velocidad exterior", "Dominio individual y desequilibrio"),
                team("champions_league", "Mónaco", 82, 78, "Ataque directo", "Fresco y vertical"),
                team("champions_league", "Lille", 80, 80, "Orden competitivo", "Rinde bien ante grandes"),
                team("champions_league", "Brest", 77, 78, "Físico y práctico", "Sorprendente solidez táctica"),
                team("champions_league", "PSV Eindhoven", 83, 76, "Ofensivo total", "Partidos con alta tasa de goles"),
                team("champions_league", "Feyenoord", 80, 76, "Presión alta", "Fuerte en Róterdam"),
                team("champions_league", "Sporting CP", 84, 80, "3-4-3 dinámico", "Muy efectivo en campo contrario"),
                team("champions_league", "Benfica", 82, 79, "Amplitud y técnica", "Fuerte como local en Lisboa"),
                team("champions_league", "Celtic", 78, 74, "Empuje local", "Muy intenso en Glasgow"),
                team("champions_league", "Club Brujas", 78, 76, "Contragolpe ordenado", "Competitivo en casa"),
                team("champions_league", "Shakhtar Donetsk", 76, 73, "Técnico", "Vulnerable atrás en Europa"),
                team("champions_league", "Dinamo Zagreb", 75, 73, "Competitivo de local", "Sufre de visitante"),
                team("champions_league", "Estrella Roja", 75, 72, "Ambiente hostil local", "Concede goles fuera de casa"),
                team("champions_league", "Sparta Praga", 75, 74, "Físico", "Ordenado en bloque medio"),
                team("champions_league", "Slovan Bratislava", 71, 69, "Repliegue", "Dificultades frente a élite"),
                team("champions_league", "Sturm Graz", 73, 72, "Presión directa", "Le cuesta sostener ventajas"),
                team("champions_league", "Red Bull Salzburgo", 75, 71, "Juventud y ritmo", "Irregular defensivamente"),
                team("champions_league", "Young Boys", 73, 70, "Césped artificial", "Sufre ante posesión rival")
            )
        )

        // 4. Europa / Conference League
        addAll(
            listOf(
                team("europa_league", "Manchester United", 82, 78, "Transición", "Favorito por plantilla pero irregular"),
                team("europa_league", "Tottenham", 84, 76, "Ataque constante", "Alta producción goleadora"),
                team("europa_league", "Athletic Club", 82, 82, "Intensidad vasca", "Candidato sólido en casa"),
                team("europa_league", "Real Sociedad", 78, 80, "Control de balón", "Poca concesión de goles"),
                team("europa_league", "Roma", 79, 78, "Oficio europeo", "Fuerte en el Olímpico"),
                team("europa_league", "Lazio", 82, 80, "Juego directo", "Buen momento colectivo"),
                team("europa_league", "Fiorentina", 81, 79, "Posesión dinámica", "Experiencia en rondas europeas"),
                team("europa_league", "Chelsea", 86, 81, "Superioridad técnica", "Gran profundidad de plantilla"),
                team("europa_league", "Betis", 79, 78, "Control técnico", "Fuerte en el Villamarín"),
                team("europa_league", "Eintracht Frankfurt", 83, 78, "Contragolpe veloz", "Muy peligroso en campo abierto"),
                team("europa_league", "Hoffenheim", 77, 73, "Ofensivo", "Partidos con varios goles"),
                team("europa_league", "Lyon", 81, 76, "Ataque vertical", "Tendencia a marcar y recibir"),
                team("europa_league", "Niza", 78, 78, "Equilibrio táctico", "Duro en la Costa Azul"),
                team("europa_league", "Ajax", 82, 77, "Posicional", "Recuperando solidez ofensiva"),
                team("europa_league", "AZ Alkmaar", 78, 76, "Cantera dinámica", "Buen ritmo local"),
                team("europa_league", "Twente", 77, 75, "Ordenado", "Competitivo en casa"),
                team("europa_league", "Porto", 82, 80, "Jerarquía competitiva", "Muy fuerte en Do Dragão"),
                team("europa_league", "Braga", 78, 76, "Ofensivo", "Suele anotar en casa"),
                team("europa_league", "Galatasaray", 83, 76, "Presión ambiental", "Partidos intensos y con goles"),
                team("europa_league", "Fenerbahçe", 82, 78, "Oficio táctico", "Fuerte en Estambul"),
                team("europa_league", "Besiktas", 78, 74, "Empuje local", "Irregular fuera"),
                team("europa_league", "Olympiacos", 79, 77, "Intensidad griega", "Sólido en El Pireo"),
                team("europa_league", "PAOK", 77, 75, "Físico", "Fuerte en Salónica"),
                team("europa_league", "Rangers", 77, 75, "Ritmo británico", "Peligroso de local"),
                team("europa_league", "Anderlecht", 77, 75, "Técnico", "Competitivo en Bruselas"),
                team("europa_league", "Union Saint-Gilloise", 77, 76, "Presión alta", "Difícil de vencer"),
                team("europa_league", "Bodø/Glimt", 78, 74, "Ritmo nórdico", "Muy fuerte en casa"),
                team("europa_league", "Ferencváros", 75, 73, "Práctico", "Sufre ante ligas top"),
                team("europa_league", "Viktoria Plzen", 75, 75, "Disciplina táctica", "Marcadores ajustados")
            )
        )

        // 5. Serie A (20 equipos completos)
        addAll(
            listOf(
                team("serie_a", "Inter de Milán", 88, 88, "3-5-2 dominante", "Máxima fiabilidad táctica en Italia"),
                team("serie_a", "Napoli", 84, 85, "Orden y pegada", "Equilibrio defensivo y contundencia"),
                team("serie_a", "Atalanta", 87, 80, "Presión constante", "Ataque demoledor en Bérgamo y fuera"),
                team("serie_a", "Juventus", 81, 86, "Solidez defensiva", "Muy difícil de batir, pocos goles en contra"),
                team("serie_a", "AC Milan", 83, 79, "Ataque exterior", "Capaz de generar peligro por bandas"),
                team("serie_a", "Lazio", 82, 79, "Ritmo fluido", "Fuerte en el Olímpico"),
                team("serie_a", "Fiorentina", 81, 80, "Juego combinativo", "Sólida en ambos lados del campo"),
                team("serie_a", "Bologna", 78, 78, "Presión media", "Competitivo en Renato Dall'Ara"),
                team("serie_a", "Roma", 79, 78, "Transición", "Busca regularidad en casa"),
                team("serie_a", "Udinese", 76, 76, "Físico y directo", "Fuerte en juego aéreo"),
                team("serie_a", "Torino", 75, 78, "Marcaje estricto", "Tendencia a marcadores bajos"),
                team("serie_a", "Empoli", 73, 77, "Repliegue rápido", "Complica a rivales grandes"),
                team("serie_a", "Genoa", 74, 75, "Intensidad local", "Competitivo en Marassi"),
                team("serie_a", "Parma", 76, 72, "Contragolpe veloz", "Genera peligro pero concede atrás"),
                team("serie_a", "Como", 75, 72, "Posesión alegre", "Propuesta ofensiva abierta"),
                team("serie_a", "Cagliari", 74, 73, "Juego directo", "Más fuerte en Cerdeña"),
                team("serie_a", "Verona", 74, 71, "Verticalidad", "Defensa vulnerable"),
                team("serie_a", "Lecce", 71, 74, "Orden bajo", "Baja producción goleadora"),
                team("serie_a", "Monza", 72, 74, "Posicional", "Le cuesta cerrar partidos"),
                team("serie_a", "Venezia", 71, 71, "Transiciones", "Dificultades defensivas de visitante")
            )
        )

        // 6. Bundesliga (18 equipos completos + históricos)
        addAll(
            listOf(
                team("bundesliga", "Bayern Múnich", 91, 83, "Presión asfixiante", "Dominio absoluto en Múnich y alto goleo"),
                team("bundesliga", "Bayer Leverkusen", 87, 83, "Control dinámico", "Gran capacidad para remontar y generar"),
                team("bundesliga", "Eintracht Frankfurt", 84, 78, "Contragolpe letal", "Muy eficaz en transiciones"),
                team("bundesliga", "RB Leipzig", 82, 80, "Velocidad vertical", "Presión alta y ataques rápidos"),
                team("bundesliga", "Borussia Dortmund", 84, 77, "Ofensivo en casa", "Muy fiable en Dortmund, irregular fuera"),
                team("bundesliga", "Friburgo", 78, 79, "Disciplina táctica", "Fuerte en balón parado"),
                team("bundesliga", "Stuttgart", 82, 77, "Juego asociativo", "Partidos atractivos con goles"),
                team("bundesliga", "Mainz 05", 78, 77, "Presión física", "Incómodo para cualquier rival"),
                team("bundesliga", "Borussia Mönchengladbach", 79, 75, "Ataque directo", "Fuerte en casa"),
                team("bundesliga", "Wolfsburg", 79, 76, "Transiciones", "Pegada interesante al espacio"),
                team("bundesliga", "Werder Bremen", 78, 75, "Ofensivo equilibrado", "Suele ver ambos anotan"),
                team("bundesliga", "Augsburgo", 75, 75, "Físico y directo", "Duro como local"),
                team("bundesliga", "Union Berlin", 74, 78, "Bloque compacto", "Partidos cerrados"),
                team("bundesliga", "Hoffenheim", 77, 72, "Abierto", "Concede muchas ocasiones"),
                team("bundesliga", "St. Pauli", 72, 76, "Orden colectivo", "Marcadores ajustados"),
                team("bundesliga", "Heidenheim", 74, 73, "Entrega física", "Sufre con doble competencia"),
                team("bundesliga", "Holstein Kiel", 73, 69, "Vertical", "Defensa frágil"),
                team("bundesliga", "Bochum", 71, 70, "Juego directo", "Le cuesta sumar de visitante"),
                team("bundesliga", "Hamburgo", 76, 74, "Ofensivo", "Gran empuje de local"),
                team("bundesliga", "Colonia", 75, 74, "Intensidad", "Fuerte en el RheinEnergieStadion")
            )
        )

        // 7. Ligue 1 (18 equipos completos)
        addAll(
            listOf(
                team("ligue_1", "PSG", 90, 84, "Dominio territorial", "Clara superioridad técnica en Francia"),
                team("ligue_1", "Mónaco", 83, 79, "Ataque vertical", "Alto volumen ofensivo"),
                team("ligue_1", "Marsella", 83, 78, "Presión agresiva", "Muy intenso, partidos con goles"),
                team("ligue_1", "Lille", 81, 81, "Equilibrio sólido", "Bien trabajado en todas las líneas"),
                team("ligue_1", "Lyon", 82, 76, "Juego ofensivo", "Gran poder arriba pero concede espacios"),
                team("ligue_1", "Niza", 79, 80, "Control defensivo", "Sólido en casa"),
                team("ligue_1", "Lens", 78, 79, "Presión hombre a hombre", "Fuerte en Bollaert"),
                team("ligue_1", "Reims", 77, 76, "Transiciones rápidas", "Competitivo ante grandes"),
                team("ligue_1", "Auxerre", 77, 75, "Contragolpe eficaz", "Muy fuerte como local"),
                team("ligue_1", "Toulouse", 76, 76, "Orden táctico", "Equilibrado en mediocampo"),
                team("ligue_1", "Estrasburgo", 78, 74, "Juventud ofensiva", "Partidos dinámicos con goles"),
                team("ligue_1", "Brest", 77, 77, "Juego físico", "Fuerte en duelos aéreos"),
                team("ligue_1", "Rennes", 77, 75, "Posesión", "Buscando regularidad"),
                team("ligue_1", "Nantes", 74, 75, "Repliegue", "Depende de transiciones"),
                team("ligue_1", "Angers", 73, 73, "Bloque medio", "Ordenado sin balón"),
                team("ligue_1", "Saint-Étienne", 73, 72, "Empuje local", "Frágil de visitante"),
                team("ligue_1", "Le Havre", 71, 73, "Defensivo", "Baja cuota goleadora"),
                team("ligue_1", "Montpellier", 73, 70, "Directo", "Defensa muy permeable")
            )
        )

        // 8. Liga MX (18 equipos completos)
        addAll(
            listOf(
                team("liga_mx", "América", 86, 82, "Jerarquía y posesión", "Plantilla profunda y fuerte en liguilla/local"),
                team("liga_mx", "Cruz Azul", 86, 83, "Presión y toque", "Alto volumen ofensivo y orden"),
                team("liga_mx", "Toluca", 85, 79, "Ofensivo en altura", "Muy peligroso en el Nemesio Diez"),
                team("liga_mx", "Tigres", 83, 82, "Oficio y experiencia", "Difícil de vencer en el Volcán"),
                team("liga_mx", "Monterrey", 84, 80, "Plantilla estelar", "Fuerte de local con pegada"),
                team("liga_mx", "Pumas", 80, 79, "Intensidad en CU", "Rendimiento notable al mediodía en casa"),
                team("liga_mx", "Chivas", 79, 78, "Dinamismo por bandas", "Competitivo ante rivales medios"),
                team("liga_mx", "Atlético de San Luis", 79, 76, "Transiciones rápidas", "Muy sólido en el Alfonso Lastras"),
                team("liga_mx", "Tijuana", 78, 74, "Césped sintético", "Fuerte de local, vulnerable fuera"),
                team("liga_mx", "Pachuca", 79, 75, "Juventud y velocidad", "Partidos abiertos de ida y vuelta"),
                team("liga_mx", "León", 77, 75, "Juego asociativo", "Competitivo en casa"),
                team("liga_mx", "Atlas", 75, 76, "Orden y pelota parada", "Marcadores ajustados"),
                team("liga_mx", "Necaxa", 76, 74, "Contragolpe", "Irregular en defensa"),
                team("liga_mx", "Juárez", 74, 72, "Directo", "Concede ocasiones con frecuencia"),
                team("liga_mx", "Mazatlán", 73, 74, "Repliegue", "Baja anotación"),
                team("liga_mx", "Puebla", 73, 72, "Bloque bajo", "Le cuesta sostener partidos"),
                team("liga_mx", "Querétaro", 72, 73, "Físico", "Dificultades fuera de casa"),
                team("liga_mx", "Santos Laguna", 72, 71, "Transición", "Fragilidad defensiva reciente")
            )
        )

        // 9. MLS (30 equipos completos)
        addAll(
            listOf(
                team("mls", "Inter Miami", 87, 75, "Posesión y talento", "Enorme capacidad goleadora, partidos abiertos"),
                team("mls", "LAFC", 84, 79, "Transición veloz", "Muy fiable en casa"),
                team("mls", "LA Galaxy", 85, 76, "Ataque fluido", "Partidos con alta probabilidad de ambos anotan"),
                team("mls", "Columbus Crew", 84, 80, "Posesión organizada", "Uno de los sistemas mejor trabajados"),
                team("mls", "FC Cincinnati", 81, 78, "Presión media", "Fuerte en TQL Stadium"),
                team("mls", "Orlando City", 80, 77, "Equilibrado", "Sólido en casa"),
                team("mls", "New York Red Bulls", 79, 78, "Presión intensa", "Físico y vertical"),
                team("mls", "New York City FC", 79, 77, "Control técnico", "Fuerte de local"),
                team("mls", "Seattle Sounders", 79, 81, "Orden defensivo", "Difícil de batir en casa"),
                team("mls", "Atlanta United", 79, 74, "Ofensivo en césped rápido", "Partidos con goles"),
                team("mls", "Charlotte FC", 77, 79, "Bloque sólido", "Muy fuerte como local"),
                team("mls", "Houston Dynamo", 78, 78, "Posesión paciente", "Control de ritmo en casa"),
                team("mls", "Minnesota United", 79, 75, "Contragolpe", "Verticalidad y goles"),
                team("mls", "Real Salt Lake", 80, 76, "Altura y ritmo", "Fuerte en Utah"),
                team("mls", "Colorado Rapids", 78, 74, "Ataque directo", "Altura favorece ritmo ofensivo"),
                team("mls", "Portland Timbers", 80, 73, "Ofensivo total", "Marca y recibe con facilidad"),
                team("mls", "Vancouver Whitecaps", 78, 76, "Transiciones", "Competitivo en BC Place"),
                team("mls", "Austin FC", 75, 75, "Posicional", "Mejor en casa"),
                team("mls", "FC Dallas", 76, 74, "Velocidad", "Irregular atrás"),
                team("mls", "Nashville SC", 74, 77, "Repliegue", "Marcadores cerrados"),
                team("mls", "Philadelphia Union", 78, 75, "Físico y directo", "Tendencia a goles"),
                team("mls", "D.C. United", 76, 72, "Directo", "Fragilidad defensiva"),
                team("mls", "CF Montréal", 76, 73, "Asociativo", "Fuerte en casa"),
                team("mls", "Toronto FC", 75, 73, "Mixto", "Irregularidad fuera"),
                team("mls", "New England Revolution", 74, 73, "Transición", "Concede espacios"),
                team("mls", "Chicago Fire", 74, 72, "Directo", "Le cuesta mantener ventajas"),
                team("mls", "Sporting Kansas City", 75, 72, "Posesión", "Vulnerable al contragolpe"),
                team("mls", "St. Louis City SC", 77, 73, "Presión alta", "Partidos intensos y abiertos"),
                team("mls", "San Jose Earthquakes", 74, 69, "Abierto", "Alta concesión de goles"),
                team("mls", "San Diego FC", 76, 74, "Expansión dinámica", "Propuesta equilibrada de local")
            )
        )

        // 10. Liga Profesional Argentina (28 equipos)
        addAll(
            listOf(
                team("liga_argentina", "River Plate", 85, 82, "Posesión y presión", "Muy fuerte en el Monumental"),
                team("liga_argentina", "Boca Juniors", 82, 81, "Jerarquía y empuje", "Fuerte en La Bombonera"),
                team("liga_argentina", "Racing Club", 84, 80, "Ataque vertical", "Gran momento ofensivo"),
                team("liga_argentina", "Vélez Sarsfield", 83, 81, "Ritmo e intensidad", "Regularidad táctica"),
                team("liga_argentina", "Talleres", 81, 79, "Transición rápida", "Peligroso de local y fuera"),
                team("liga_argentina", "Huracán", 79, 80, "Orden y contragolpe", "Solidez defensiva"),
                team("liga_argentina", "Estudiantes LP", 80, 79, "Oficio copero", "Fuerte en La Plata"),
                team("liga_argentina", "Independiente", 78, 79, "Bloque medio", "Competitivo en Avellaneda"),
                team("liga_argentina", "San Lorenzo", 75, 79, "Cierre defensivo", "Partidos de pocos goles"),
                team("liga_argentina", "Rosario Central", 78, 77, "Empuje local", "Fuerte en el Gigante de Arroyito"),
                team("liga_argentina", "Lanús", 78, 76, "Juego directo", "Peligroso en casa"),
                team("liga_argentina", "Godoy Cruz", 77, 77, "Presión", "Sólido en Mendoza"),
                team("liga_argentina", "Argentinos Juniors", 78, 76, "Tenencia", "Fuerte en La Paternal"),
                team("liga_argentina", "Defensa y Justicia", 77, 75, "Dinámico", "Partidos abiertos"),
                team("liga_argentina", "Belgrano", 76, 76, "Físico", "Fuerte en Córdoba"),
                team("liga_argentina", "Unión", 75, 77, "Ordenado", "Duro en Santa Fe"),
                team("liga_argentina", "Atlético Tucumán", 75, 75, "Intensidad local", "Fuerte en el norte"),
                team("liga_argentina", "Platense", 74, 77, "Repliegue sólido", "Baja anotación"),
                team("liga_argentina", "Instituto", 76, 75, "Vertical", "Competitivo de local"),
                team("liga_argentina", "Newell's Old Boys", 74, 75, "Mixto", "Irregular fuera"),
                team("liga_argentina", "Gimnasia LP", 74, 75, "Físico", "Fuerte en el Bosque"),
                team("liga_argentina", "Tigre", 75, 74, "Asociativo", "Mejora como local"),
                team("liga_argentina", "Banfield", 73, 74, "Repliegue", "Marcadores ajustados"),
                team("liga_argentina", "Central Córdoba", 74, 74, "Contragolpe", "Sorprende al espacio"),
                team("liga_argentina", "Independiente Rivadavia", 74, 74, "Directo", "Empuje en Mendoza"),
                team("liga_argentina", "Deportivo Riestra", 72, 76, "Fricción y orden", "Muy duro de local"),
                team("liga_argentina", "Barracas Central", 72, 74, "Bloque bajo", "Baja anotación"),
                team("liga_argentina", "Sarmiento", 71, 74, "Defensivo", "Pocos goles")
            )
        )

        // 11. Brasileirão Serie A (20 equipos)
        addAll(
            listOf(
                team("brasileirao", "Botafogo", 86, 83, "Transición y pegada", "Gran solidez y ritmo competitivo"),
                team("brasileirao", "Palmeiras", 86, 85, "Rigor táctico", "El equipo más regular en Brasil"),
                team("brasileirao", "Flamengo", 86, 81, "Dominio ofensivo", "Gran calidad individual"),
                team("brasileirao", "Fortaleza", 82, 81, "Orden colectivo", "Fortaleza inexpugnable en casa"),
                team("brasileirao", "Internacional", 82, 80, "Equilibrio", "Buen juego asociativo"),
                team("brasileirao", "São Paulo", 80, 81, "Control en Morumbí", "Sólido defensivamente"),
                team("brasileirao", "Cruzeiro", 79, 78, "Posesión", "Fuerte en Belo Horizonte"),
                team("brasileirao", "Bahia", 80, 77, "Toque ofensivo", "Propuesta abierta"),
                team("brasileirao", "Corinthians", 80, 76, "Empuje local", "Fuerte en Neo Química Arena"),
                team("brasileirao", "Atlético Mineiro", 82, 77, "Pegada individual", "Peligroso arriba"),
                team("brasileirao", "Vasco da Gama", 77, 75, "Contragolpe", "Fuerte en São Januário"),
                team("brasileirao", "Grêmio", 78, 75, "Oficio", "Fuerte de local"),
                team("brasileirao", "Fluminense", 77, 76, "Posesión corta", "Buscando solidez"),
                team("brasileirao", "Juventude", 75, 74, "Intensidad local", "Duro en Caxias do Sul"),
                team("brasileirao", "Vitória", 75, 74, "Directo", "Compite bien en Salvador"),
                team("brasileirao", "Athletico Paranaense", 76, 75, "Sintético rápido", "Fuerte en Curitiba"),
                team("brasileirao", "Red Bull Bragantino", 76, 75, "Presión joven", "Partidos dinámicos"),
                team("brasileirao", "Criciúma", 74, 73, "Localía fuerte", "Sufre de visita"),
                team("brasileirao", "Cuiabá", 71, 74, "Repliegue", "Poca anotación"),
                team("brasileirao", "Atlético Goianiense", 72, 71, "Transición", "Concede ocasiones")
            )
        )

        // 12. Eredivisie y Liga Portugal
        addAll(
            listOf(
                team("eredivisie_portugal", "PSV Eindhoven", 86, 80, "Ofensivo dominante", "Goleador implacable en casa"),
                team("eredivisie_portugal", "Ajax", 83, 79, "Posesión ofensiva", "Solidez recuperada"),
                team("eredivisie_portugal", "Feyenoord", 82, 78, "Presión alta", "Ritmo constante en Róterdam"),
                team("eredivisie_portugal", "Utrecht", 78, 77, "Equilibrado", "Buena temporada en casa"),
                team("eredivisie_portugal", "AZ Alkmaar", 79, 76, "Dinamismo", "Partidos con goles"),
                team("eredivisie_portugal", "Twente", 78, 76, "Ordenado", "Sólido en Enschede"),
                team("eredivisie_portugal", "Sporting CP", 86, 82, "3-4-3 efectivo", "Máxima contundencia en Portugal"),
                team("eredivisie_portugal", "Benfica", 84, 80, "Amplitud ofensiva", "Muy dominante en Da Luz"),
                team("eredivisie_portugal", "Porto", 83, 81, "Competitividad alta", "Fuerte en casa y balón parado"),
                team("eredivisie_portugal", "Braga", 79, 76, "Ofensivo", "Buen pie en mediocampo"),
                team("eredivisie_portugal", "Vitória Guimarães", 77, 77, "Intensidad", "Duro en su estadio")
            )
        )

        // 13. Selecciones Nacionales
        addAll(
            listOf(
                team("selecciones", "España", 89, 85, "Posesión y extremos", "Control del juego y desborde joven"),
                team("selecciones", "Argentina", 89, 86, "Control y jerarquía", "Gran fiabilidad colectiva y pegada"),
                team("selecciones", "Francia", 88, 84, "Transición potente", "Velocidad letal al espacio"),
                team("selecciones", "Inglaterra", 86, 83, "Talento ofensivo", "Superioridad técnica en eliminatorias"),
                team("selecciones", "Brasil", 85, 80, "Desequilibrio", "Talento individual arriba"),
                team("selecciones", "Alemania", 86, 82, "Presión organizada", "Buen ritmo y llegada"),
                team("selecciones", "Portugal", 86, 82, "Posesión técnica", "Variantes ofensivas constantes"),
                team("selecciones", "Países Bajos", 84, 82, "Físico y orden", "Sólido en transiciones"),
                team("selecciones", "Italia", 81, 84, "Orden táctico", "Control defensivo"),
                team("selecciones", "Colombia", 83, 81, "Intensidad y pelota parada", "Muy sólida en casa y neutral"),
                team("selecciones", "Uruguay", 83, 82, "Presión garra", "Dura en duelos y transiciones"),
                team("selecciones", "México", 78, 77, "Dinámica física", "Fuerte en CONCACAF"),
                team("selecciones", "Estados Unidos", 79, 77, "Ritmo atlético", "Verticalidad por bandas"),
                team("selecciones", "Bélgica", 81, 77, "Transición", "En recambio generacional"),
                team("selecciones", "Croacia", 80, 81, "Control de mediocampo", "Oficio competitivo"),
                team("selecciones", "Suiza", 79, 80, "Disciplina táctica", "Difícil de derrotar"),
                team("selecciones", "Marruecos", 80, 83, "Bloque compacto", "Excelente organización defensiva"),
                team("selecciones", "Japón", 81, 79, "Velocidad y disciplina", "Muy efectivo en contragolpe"),
                team("selecciones", "Ecuador", 78, 81, "Físico y altura", "Muy fuerte en Quito"),
                team("selecciones", "Chile", 75, 75, "Intensidad", "Irregular en ofensiva"),
                team("selecciones", "Perú", 73, 76, "Orden bajo", "Baja producción goleadora"),
                team("selecciones", "Canadá", 78, 75, "Velocidad pura", "Transiciones rápidas")
            )
        )

        // 14. EFL Championship (Inglaterra 2.ª división, incluyendo Hull City)
        addAll(
            listOf(
                team("efl_championship", "Hull City", 74, 75, "Solidez en casa", "Fuerte racha invicta en el Estadio MKM"),
                team("efl_championship", "Sheffield United", 79, 79, "Orden y pegada", "Candidato firme al ascenso directo"),
                team("efl_championship", "Middlesbrough", 78, 74, "Ataque fluido", "Partidos dinámicos y con goles"),
                team("efl_championship", "West Bromwich", 76, 77, "Bloque compacto", "Marcadores ajustados en casa"),
                team("efl_championship", "Norwich City", 77, 73, "Posesión ofensiva", "Genera peligro pero concede atrás"),
                team("efl_championship", "Blackburn Rovers", 75, 76, "Transición rápida", "Competitivo en Ewood Park"),
                team("efl_championship", "Watford", 76, 73, "Verticalidad", "Fuerte de local, irregular fuera"),
                team("efl_championship", "Coventry City", 76, 74, "Presión media", "Tendencia a ambos anotan"),
                team("efl_championship", "Millwall", 73, 76, "Juego físico", "Duro en The Den"),
                team("efl_championship", "Bristol City", 74, 75, "Equilibrado", "Partidos cerrados"),
                team("efl_championship", "Stoke City", 73, 74, "Directo", "Irregular en ofensiva"),
                team("efl_championship", "Swansea City", 74, 73, "Posicional", "Control de balón sin contundencia"),
                team("efl_championship", "Queens Park Rangers", 73, 73, "Repliegue", "Mejora como local"),
                team("efl_championship", "Preston North End", 72, 74, "Orden defensivo", "Baja anotación"),
                team("efl_championship", "Cardiff City", 72, 72, "Físico", "Sufre de visitante"),
                team("efl_championship", "Derby County", 74, 74, "Intensidad local", "Fuerte en Pride Park"),
                team("efl_championship", "Portsmouth", 73, 72, "Empuje local", "Partidos abiertos en Fratton Park"),
                team("efl_championship", "Oxford United", 72, 72, "Contragolpe", "Competitivo en casa")
            )
        )
    }
}
