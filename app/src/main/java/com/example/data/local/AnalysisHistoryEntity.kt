package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad de Room que representa una sesión de análisis guardada en el historial local.
 */
@Entity(tableName = "analysis_history")
data class AnalysisHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val matchDate: String,
    val matchesSummary: String,
    val resultsJson: String,
    val createdAt: Long = System.currentTimeMillis()
)
