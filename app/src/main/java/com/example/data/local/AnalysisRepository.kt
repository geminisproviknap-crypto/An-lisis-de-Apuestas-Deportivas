package com.example.data.local

import android.util.Log
import com.example.data.model.FootballCatalog
import com.example.data.model.FootballLeague
import com.example.data.model.FootballTeam
import com.example.data.model.MatchAnalysis
import com.example.data.model.SavedAnalysis
import com.example.data.model.ScheduledMatch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val TAG = "AnalysisRepository"

/**
 * Repositorio central que coordina la base de datos local Room:
 * - Catálogo de ligas y equipos (con métricas tácticas y creación de clubes personalizados).
 * - Lista persistente de partidos del día.
 * - Historial de análisis guardados.
 */
class AnalysisRepository(
    private val historyDao: AnalysisHistoryDao,
    private val catalogDao: FootballCatalogDao
) {

    /** Flujo reactivo con todas las ligas ordenadas. */
    val leaguesFlow: Flow<List<FootballLeague>> = catalogDao.observeLeagues().map { list ->
        list.map { it.toDomain() }
    }

    /** Flujo reactivo con todos los equipos almacenados en la base de datos. */
    val allTeamsFlow: Flow<List<FootballTeam>> = catalogDao.observeAllTeams().map { list ->
        list.map { it.toDomain() }
    }

    /** Flujo reactivo de partidos agregados para la jornada actual. */
    val scheduledMatchesFlow: Flow<List<ScheduledMatch>> =
        catalogDao.observeScheduledMatches().map { list ->
            list.map { entity ->
                ScheduledMatch(
                    id = entity.id,
                    leagueName = entity.leagueName,
                    homeTeam = entity.homeTeam,
                    awayTeam = entity.awayTeam
                )
            }
        }

    /** Flujo reactivo con todas las sesiones de análisis guardadas por el usuario. */
    val historyFlow: Flow<List<SavedAnalysis>> = historyDao.observeAll().map { entities ->
        entities.map { entity -> entity.toDomain() }
    }

    /**
     * Inicializa la base de datos local con las ligas y más de 260 equipos predefinidos
     * si aún no han sido sembrados.
     */
    suspend fun ensureDatabaseSeeded() {
        val leagueCount = catalogDao.getLeagueCount()
        val teamCount = catalogDao.getTeamCount()
        if (leagueCount < FootballCatalog.initialLeagues.size) {
            catalogDao.insertLeagues(
                FootballCatalog.initialLeagues.map { league ->
                    LeagueEntity(
                        id = league.id,
                        name = league.name,
                        countryLabel = league.countryLabel,
                        sortOrder = league.sortOrder
                    )
                }
            )
        }
        if (teamCount == 0) {
            catalogDao.insertTeams(
                FootballCatalog.initialTeams.map { team ->
                    TeamEntity(
                        leagueId = team.leagueId,
                        name = team.name,
                        attackRating = team.attackRating,
                        defenseRating = team.defenseRating,
                        playingStyle = team.playingStyle,
                        tacticalNote = team.tacticalNote,
                        isCustom = false
                    )
                }
            )
            Log.d(TAG, "Base de datos de equipos sembrada (${FootballCatalog.initialTeams.size} clubes).")
        } else if (leagueCount < FootballCatalog.initialLeagues.size) {
            val missingTeams = FootballCatalog.initialTeams.filter { team ->
                !catalogDao.teamExistsInLeague(team.leagueId, team.name)
            }
            if (missingTeams.isNotEmpty()) {
                catalogDao.insertTeams(
                    missingTeams.map { team ->
                        TeamEntity(
                            leagueId = team.leagueId,
                            name = team.name,
                            attackRating = team.attackRating,
                            defenseRating = team.defenseRating,
                            playingStyle = team.playingStyle,
                            tacticalNote = team.tacticalNote,
                            isCustom = false
                        )
                    }
                )
            }
        }
    }

    /** Agrega un equipo personalizado de forma permanente en la base de datos local. */
    suspend fun addCustomTeam(leagueId: String, rawName: String): FootballTeam {
        val cleanName = rawName.trim()
        val exists = catalogDao.teamExistsInLeague(leagueId, cleanName)
        if (!exists) {
            val entity = TeamEntity(
                leagueId = leagueId,
                name = cleanName,
                attackRating = 75,
                defenseRating = 75,
                playingStyle = "Perfil personalizado",
                tacticalNote = "Equipo agregado manualmente por el usuario",
                isCustom = true
            )
            val newId = catalogDao.insertTeam(entity)
            return entity.copy(id = newId).toDomain()
        }
        return catalogDao.findTeamByName(cleanName)?.toDomain()
            ?: FootballTeam(leagueId = leagueId, name = cleanName, isCustom = true)
    }

    /** Busca la ficha táctica de un equipo en la base de datos para enriquecer el prompt de IA. */
    suspend fun findTeamProfile(teamName: String): FootballTeam? {
        return catalogDao.findTeamByName(teamName)?.toDomain()
    }

    /** Guarda un partido en la lista persistente del día en Room. */
    suspend fun addScheduledMatch(match: ScheduledMatch) {
        catalogDao.insertScheduledMatch(
            ScheduledMatchEntity(
                id = match.id,
                leagueName = match.leagueName,
                homeTeam = match.homeTeam,
                awayTeam = match.awayTeam
            )
        )
    }

    /** Elimina un partido de la lista persistente del día. */
    suspend fun removeScheduledMatch(matchId: String) {
        catalogDao.deleteScheduledMatchById(matchId)
    }

    /** Guarda un conjunto de análisis para una fecha determinada y devuelve el ID generado. */
    suspend fun saveAnalysis(dateLabel: String, analyses: List<MatchAnalysis>): Long {
        val summary = analyses.joinToString(separator = " • ") { it.matchTitle }
        val json = AnalysisJsonSerializer.toJson(analyses)
        return historyDao.insert(
            AnalysisHistoryEntity(
                matchDate = dateLabel,
                matchesSummary = summary,
                resultsJson = json
            )
        )
    }

    /** Obtiene un análisis guardado por su ID o null si no existe. */
    suspend fun getAnalysisById(id: Long): SavedAnalysis? {
        return historyDao.getById(id)?.toDomain()
    }

    /** Elimina una entrada del historial por su identificador. */
    suspend fun deleteById(id: Long) {
        historyDao.deleteById(id)
    }

    private fun LeagueEntity.toDomain() = FootballLeague(
        id = id,
        name = name,
        countryLabel = countryLabel,
        sortOrder = sortOrder
    )

    private fun TeamEntity.toDomain() = FootballTeam(
        id = id,
        leagueId = leagueId,
        name = name,
        attackRating = attackRating,
        defenseRating = defenseRating,
        playingStyle = playingStyle,
        tacticalNote = tacticalNote,
        isCustom = isCustom
    )

    private fun AnalysisHistoryEntity.toDomain(): SavedAnalysis {
        val parsedAnalyses = try {
            AnalysisJsonSerializer.fromJsonArrayString(resultsJson)
        } catch (e: Exception) {
            Log.e(TAG, "Error al parsear historial guardado id=$id", e)
            emptyList()
        }
        return SavedAnalysis(
            id = id,
            matchDate = matchDate,
            matchesSummary = matchesSummary,
            analyses = parsedAnalyses,
            createdAt = createdAt
        )
    }
}
