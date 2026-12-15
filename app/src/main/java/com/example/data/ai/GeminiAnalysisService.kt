package com.example.data.ai

import android.util.Log
import com.example.data.local.AnalysisJsonSerializer
import com.example.data.model.FootballTeam
import com.example.data.model.MatchAnalysis
import com.example.data.model.ScheduledMatch
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiAnalysisService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

/**
 * Empaqueta un partido programado junto con los perfiles tácticos obtenidos de la base de datos local.
 */
data class EnrichedMatchInput(
    val match: ScheduledMatch,
    val homeProfile: FootballTeam? = null,
    val awayProfile: FootballTeam? = null
)

/**
 * Servicio encargado de consultar los modelos Gemini mediante Firebase AI Logic
 * usando salida JSON estructurada, streaming y conmutación automática ante fallos transitorios.
 */
class GeminiAnalysisService {

    // Esquema estricto para cada partido analizado con formato detallado de presentación
    private val matchAnalysisSchema = Schema.obj(
        properties = mapOf(
            "partido" to Schema.string(
                description = "Nombre del partido en formato Equipo A vs. Equipo B"
            ),
            "equipo_local" to Schema.string(
                description = "Nombre del equipo local"
            ),
            "equipo_visitante" to Schema.string(
                description = "Nombre del equipo visitante"
            ),
            "liga" to Schema.string(
                description = "Nombre de la liga o competición"
            ),
            "seleccion" to Schema.enumeration(
                values = listOf(
                    "1X – Local o Empate",
                    "X2 – Visitante o Empate",
                    "1 – Victoria Local",
                    "2 – Victoria Visitante",
                    "12 – Victoria Local o Visitante",
                    "Más/Menos goles",
                    "Hándicap",
                    "Ambos Anotan",
                    "EVITAR"
                ),
                description = "Una única opción recomendada de menor riesgo"
            ),
            "confianza" to Schema.integer(
                description = "Porcentaje entero realista entre 35 y 90 según el riesgo real: <55 si el partido es incierto (usar EVITAR), 55-69 si es riesgo moderado, 70-90 si hay ventaja clara de bajo riesgo"
            ),
            "nota_confianza" to Schema.string(
                description = "Etiqueta corta entre paréntesis, por ejemplo: estimación preliminar o modelo táctico interno"
            ),
            "marcador_exacto" to Schema.string(
                description = "Marcador exacto proyectado en formato X–X"
            ),
            "riesgo" to Schema.enumeration(
                values = listOf("Bajo", "Moderado", "Alto"),
                description = "Nivel de riesgo del pronóstico"
            ),
            "razonamiento" to Schema.array(
                items = Schema.string(description = "Viñeta corta y precisa en español"),
                description = "Exactamente 3 viñetas cortas: 1) rendimiento/estadísticas, 2) localía/visitante/H2H, 3) bajas/motivación/riesgos"
            ),
            "limitacion" to Schema.string(
                description = "Nota breve y honesta indicando que alineaciones definitivas o cuotas en vivo no han sido verificadas"
            )
        )
    )

    private val responseRootSchema = Schema.obj(
        properties = mapOf(
            "analisis" to Schema.array(
                items = matchAnalysisSchema,
                description = "Lista con el análisis de cada partido solicitado"
            )
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = responseRootSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL)
        )
    }

    /**
     * Construye el prompt interno exacto enriquecido con los perfiles de la base de datos local.
     * Este texto nunca se muestra directamente al usuario.
     */
    private fun buildInternalPrompt(
        selectedDate: String,
        enrichedMatches: List<EnrichedMatchInput>
    ): String {
        val matchesList = enrichedMatches.joinToString(separator = "\n") { item ->
            val match = item.match
            val homeInfo = item.homeProfile?.let {
                "ATQ:${it.attackRating}/DEF:${it.defenseRating}, ${it.playingStyle}"
            } ?: "Sin datos previos"
            val awayInfo = item.awayProfile?.let {
                "ATQ:${it.attackRating}/DEF:${it.defenseRating}, ${it.playingStyle}"
            } ?: "Sin datos previos"
            "- ${match.displayTitle} [${match.leagueName}] | Local ($homeInfo) vs Visitante ($awayInfo)"
        }
        return """
            Eres un apostador deportivo profesional con más de 40 años de experiencia. 
            La fecha de hoy es $selectedDate. Te pegaré partidos de fútbol programados para $selectedDate junto con su referencia táctica de nuestra base de datos. 
            Analiza únicamente los partidos que te dé.

            Por cada partido, proporciona exactamente esta estructura:

            Partido: [Equipo A vs. Equipo B]
            Selección: (elige UNA única opción de menor riesgo: 1X – Local o Empate, X2 – Visitante o Empate, 1 – Victoria Local, 2 – Victoria Visitante, 12 – Victoria Local o Visitante, Más/Menos goles, Hándicap, Ambos Anotan, o EVITAR)
            Confianza: [XX % (probabilidad estimada)]
            Marcador exacto: [X–X]
            Riesgo: [Bajo, Moderado o Alto]
            Razonamiento: exactamente 3 viñetas cortas cubriendo:
            - Rendimiento reciente y estadísticas relevantes.
            - Desempeño local, visitante y enfrentamientos directos.
            - Bajas, motivación y factores de riesgo.
            Limitación: indica brevemente que alineaciones definitivas y cuotas vigentes deben verificarse antes de apostar.

            Prioriza información precisa, evita porcentajes injustificadamente elevados y prefiere selecciones de bajo riesgo cuando no estés seguro. Cuando no exista evidencia suficiente o el partido sea muy incierto, asigna confianza menor a 55% y selecciona EVITAR.

            Partidos a analizar:
            $matchesList
        """.trimIndent()
    }

    /**
     * Envía los partidos enriquecidos con la base de datos local a Gemini mediante streaming.
     */
    suspend fun analyzeMatches(
        selectedDate: String,
        matches: List<EnrichedMatchInput>,
        onStreamingProgress: (Int) -> Unit
    ): List<MatchAnalysis> {
        val prompt = buildInternalPrompt(selectedDate, matches)

        val jsonText = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onStreamingProgress(buffer.length)
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("El modelo devolvió una respuesta vacía.")
        }

        val root = JSONObject(jsonText)
        val array = root.optJSONArray("analisis")
            ?: throw IllegalStateException("Formato de análisis inesperado en la respuesta.")
        val parsed = AnalysisJsonSerializer.parseArray(array, defaultDate = selectedDate)
        if (parsed.isEmpty()) {
            throw IllegalStateException("No se recibieron análisis para los partidos enviados.")
        }
        return parsed.mapIndexed { index, item ->
            val sourceMatch = matches.getOrNull(index)?.match
            item.copy(
                homeTeam = item.homeTeam.ifBlank { sourceMatch?.homeTeam.orEmpty() },
                awayTeam = item.awayTeam.ifBlank { sourceMatch?.awayTeam.orEmpty() },
                leagueName = item.leagueName.ifBlank { sourceMatch?.leagueName.orEmpty() },
                matchDate = item.matchDate.ifBlank { selectedDate }
            )
        }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Modelo principal excedió ${PRIMARY_TIMEOUT_MS}ms; cambiando a respaldo", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Fallo transitorio en modelo principal; cambiando a respaldo", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }
}
