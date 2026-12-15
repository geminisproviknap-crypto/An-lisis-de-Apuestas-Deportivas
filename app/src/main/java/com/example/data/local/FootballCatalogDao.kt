package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * DAO para consultar ligas, clubes, agregar equipos personalizados y administrar partidos del día.
 */
@Dao
interface FootballCatalogDao {

    @Query("SELECT * FROM leagues ORDER BY sortOrder ASC")
    fun observeLeagues(): Flow<List<LeagueEntity>>

    @Query("SELECT COUNT(*) FROM leagues")
    suspend fun getLeagueCount(): Int

    @Query("SELECT COUNT(*) FROM teams")
    suspend fun getTeamCount(): Int

    @Query("SELECT * FROM teams ORDER BY name ASC")
    fun observeAllTeams(): Flow<List<TeamEntity>>

    @Query("SELECT * FROM teams WHERE leagueId = :leagueId ORDER BY name ASC")
    fun observeTeamsByLeague(leagueId: String): Flow<List<TeamEntity>>

    @Query("SELECT * FROM teams WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun findTeamByName(name: String): TeamEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM teams WHERE leagueId = :leagueId AND LOWER(name) = LOWER(:name))")
    suspend fun teamExistsInLeague(leagueId: String, name: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeagues(leagues: List<LeagueEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeams(teams: List<TeamEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeam(team: TeamEntity): Long

    @Query("SELECT * FROM scheduled_matches ORDER BY createdAt ASC")
    fun observeScheduledMatches(): Flow<List<ScheduledMatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduledMatch(match: ScheduledMatchEntity)

    @Query("DELETE FROM scheduled_matches WHERE id = :id")
    suspend fun deleteScheduledMatchById(id: String)
}
