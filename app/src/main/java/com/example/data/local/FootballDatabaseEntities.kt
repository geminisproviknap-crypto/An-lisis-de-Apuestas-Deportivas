package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad Room que almacena las ligas y competiciones disponibles.
 */
@Entity(tableName = "leagues")
data class LeagueEntity(
    @PrimaryKey val id: String,
    val name: String,
    val countryLabel: String,
    val sortOrder: Int
)

/**
 * Entidad Room que almacena cada club o selección junto con sus métricas tácticas
 * utilizadas para contextualizar el análisis con la IA.
 */
@Entity(tableName = "teams")
data class TeamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val leagueId: String,
    val name: String,
    val attackRating: Int,
    val defenseRating: Int,
    val playingStyle: String,
    val tacticalNote: String,
    val isCustom: Boolean = false
)

/**
 * Entidad Room para persistir la lista de partidos programados del día por el usuario.
 */
@Entity(tableName = "scheduled_matches")
data class ScheduledMatchEntity(
    @PrimaryKey val id: String,
    val leagueName: String,
    val homeTeam: String,
    val awayTeam: String,
    val createdAt: Long = System.currentTimeMillis()
)
