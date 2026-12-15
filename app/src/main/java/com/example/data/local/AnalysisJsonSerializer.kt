package com.example.data.local

import com.example.data.model.MatchAnalysis
import org.json.JSONArray
import org.json.JSONObject

/**
 * Utilidad para serializar y deserializar listas de [MatchAnalysis] en formato JSON
 * para su almacenamiento seguro en Room.
 */
object AnalysisJsonSerializer {

    /** Convierte una lista de análisis a una cadena JSON estructurada. */
    fun toJson(analyses: List<MatchAnalysis>): String {
        val array = JSONArray()
        analyses.forEach { item ->
            val obj = JSONObject().apply {
                put("partido", item.matchTitle)
                put("equipo_local", item.resolvedHomeTeam)
                put("equipo_visitante", item.resolvedAwayTeam)
                put("liga", item.leagueName)
                put("fecha", item.matchDate)
                put("seleccion", item.selection)
                put("confianza", item.confidencePercent)
                put("nota_confianza", item.confidenceNote)
                put("marcador_exacto", item.exactScore)
                put("riesgo", item.riskLevel)
                put("limitacion", item.limitationNote)
                val reasonsArray = JSONArray()
                item.reasoning.forEach { bullet -> reasonsArray.put(bullet) }
                put("razonamiento", reasonsArray)
            }
            array.put(obj)
        }
        return array.toString()
    }

    /** Reconstruye la lista de análisis desde una cadena JSON almacenada o devuelta por la IA. */
    fun fromJsonArrayString(jsonArrayString: String): List<MatchAnalysis> {
        val array = JSONArray(jsonArrayString)
        return parseArray(array)
    }

    /** Parsea un [JSONArray] de objetos de análisis al modelo de dominio [MatchAnalysis]. */
    fun parseArray(array: JSONArray, defaultDate: String = ""): List<MatchAnalysis> {
        val result = mutableListOf<MatchAnalysis>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val matchTitle = obj.optString("partido", "Partido ${i + 1}")
            val homeTeam = obj.optString("equipo_local", "")
            val awayTeam = obj.optString("equipo_visitante", "")
            val leagueName = obj.optString("liga", "")
            val matchDate = obj.optString("fecha", defaultDate).ifBlank { defaultDate }
            val selection = obj.optString("seleccion", "EVITAR")
            val confidence = obj.optInt("confianza", 50).coerceIn(1, 100)
            val confidenceNote = obj.optString("nota_confianza", "estimación del modelo")
                .ifBlank { "estimación del modelo" }
            val exactScore = obj.optString("marcador_exacto", "0–0")
            val riskLevel = obj.optString(
                "riesgo",
                when {
                    confidence >= 70 && !selection.contains("EVITAR", ignoreCase = true) -> "Bajo"
                    confidence >= 55 && !selection.contains("EVITAR", ignoreCase = true) -> "Moderado"
                    else -> "Alto"
                }
            )
            val limitationNote = obj.optString(
                "limitacion",
                "No se han verificado alineaciones definitivas ni cuotas en vivo; el porcentaje es orientativo."
            ).ifBlank {
                "No se han verificado alineaciones definitivas ni cuotas en vivo; el porcentaje es orientativo."
            }

            val reasonsJson = obj.optJSONArray("razonamiento")
            val reasons = mutableListOf<String>()
            if (reasonsJson != null) {
                for (j in 0 until reasonsJson.length()) {
                    val text = reasonsJson.optString(j).trim()
                    if (text.isNotEmpty()) {
                        reasons.add(text)
                    }
                }
            }
            if (reasons.isEmpty()) {
                reasons.add("Análisis conservador basado en equilibrio táctico.")
            }
            result.add(
                MatchAnalysis(
                    matchTitle = matchTitle,
                    selection = selection,
                    confidencePercent = confidence,
                    exactScore = exactScore,
                    reasoning = reasons.take(3),
                    homeTeam = homeTeam,
                    awayTeam = awayTeam,
                    leagueName = leagueName,
                    matchDate = matchDate,
                    confidenceNote = confidenceNote,
                    riskLevel = riskLevel,
                    limitationNote = limitationNote
                )
            )
        }
        return result
    }
}
