package com.example.data.model

import java.util.UUID

/**
 * Representa un partido programado por el usuario para analizar en la jornada seleccionada.
 */
data class ScheduledMatch(
    val id: String = UUID.randomUUID().toString(),
    val leagueName: String,
    val homeTeam: String,
    val awayTeam: String
) {
    /** Formato legible "Equipo Local vs Equipo Visitante" usado en pantalla y en el prompt. */
    val displayTitle: String
        get() = "$homeTeam vs $awayTeam"
}

/**
 * Nivel de factibilidad para decidir si conviene apostar o no según la selección y confianza.
 */
enum class BettingFeasibility {
    /** Confianza >= 70% y selección distinta de EVITAR. */
    FACTIBLE,
    /** Confianza entre 55% y 69% y selección distinta de EVITAR. */
    CAUTELA,
    /** Selección EVITAR o confianza menor al 55%. */
    NO_FACTIBLE
}

/**
 * Representa el análisis estructurado completo generado por la IA para un partido específico,
 * incluyendo encabezado de encuentro, riesgo, confianza, marcador proyectado y limitación.
 */
data class MatchAnalysis(
    val matchTitle: String,
    val selection: String,
    val confidencePercent: Int,
    val exactScore: String,
    val reasoning: List<String>,
    val homeTeam: String = "",
    val awayTeam: String = "",
    val leagueName: String = "",
    val matchDate: String = "",
    val confidenceNote: String = "estimación del modelo",
    val riskLevel: String = "Moderado",
    val limitationNote: String = "No se han verificado alineaciones definitivas ni cuotas en vivo; el porcentaje es orientativo."
) {
    /** Nombre resuelto del equipo local (extraído de matchTitle si no viene explícito). */
    val resolvedHomeTeam: String
        get() = homeTeam.ifBlank {
            matchTitle.split(Regex("\\s+vs\\.?\\s+", RegexOption.IGNORE_CASE))
                .firstOrNull()?.trim().orEmpty().ifBlank { matchTitle }
        }

    /** Nombre resuelto del equipo visitante (extraído de matchTitle si no viene explícito). */
    val resolvedAwayTeam: String
        get() = awayTeam.ifBlank {
            matchTitle.split(Regex("\\s+vs\\.?\\s+", RegexOption.IGNORE_CASE))
                .getOrNull(1)?.trim().orEmpty()
        }

    /** Determina si el partido es factible para apostar o si debe evitarse. */
    val feasibility: BettingFeasibility
        get() = when {
            selection.contains("EVITAR", ignoreCase = true) || confidencePercent < 55 ->
                BettingFeasibility.NO_FACTIBLE
            confidencePercent < 70 || riskLevel.equals("Alto", ignoreCase = true) ->
                BettingFeasibility.CAUTELA
            else ->
                BettingFeasibility.FACTIBLE
        }

    /** Indica directamente si se recomienda apostar (factible o cautela) o no apostar. */
    val shouldBet: Boolean
        get() = feasibility != BettingFeasibility.NO_FACTIBLE
}

/**
 * Estado de la pantalla de resultados durante la inferencia con Gemini.
 */
sealed interface AnalysisUiState {
    data object Idle : AnalysisUiState
    data object Loading : AnalysisUiState
    data class Streaming(val partialCharacters: Int) : AnalysisUiState
    data class Success(
        val dateLabel: String,
        val analyses: List<MatchAnalysis>
    ) : AnalysisUiState
    data class Error(val message: String) : AnalysisUiState
}

/**
 * Modelo de dominio para una entrada guardada en el historial local (Room).
 */
data class SavedAnalysis(
    val id: Long,
    val matchDate: String,
    val matchesSummary: String,
    val analyses: List<MatchAnalysis>,
    val createdAt: Long
)
