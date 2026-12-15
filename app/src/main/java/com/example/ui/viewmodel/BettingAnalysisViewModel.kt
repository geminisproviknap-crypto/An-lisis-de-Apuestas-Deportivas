package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.EnrichedMatchInput
import com.example.data.ai.GeminiAnalysisService
import com.example.data.local.AnalysisRepository
import com.example.data.local.AppDatabase
import com.example.data.model.AnalysisUiState
import com.example.data.model.FootballCatalog
import com.example.data.model.FootballLeague
import com.example.data.model.FootballTeam
import com.example.data.model.SavedAnalysis
import com.example.data.model.ScheduledMatch
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "BettingAnalysisVM"

/**
 * Estado de la pantalla principal (Home) respaldado por la base de datos local Room.
 */
data class HomeUiState(
    val selectedDateMillis: Long,
    val selectedDateLabel: String,
    val leagues: List<FootballLeague> = FootballCatalog.initialLeagues,
    val selectedLeague: FootballLeague = FootballCatalog.initialLeagues.first(),
    val allTeams: List<FootballTeam> = emptyList(),
    val teamsForSelectedLeague: List<FootballTeam> = emptyList(),
    val selectedHomeTeam: FootballTeam? = null,
    val selectedAwayTeam: FootballTeam? = null,
    val scheduledMatches: List<ScheduledMatch> = emptyList(),
    val validationError: String? = null
)

private data class HomeSelectionState(
    val selectedDateMillis: Long,
    val selectedDateLabel: String,
    val selectedLeagueId: String,
    val selectedHomeTeamName: String,
    val selectedAwayTeamName: String,
    val validationError: String?
)

/**
 * ViewModel principal que conecta la base de datos local de ligas/equipos,
 * los partidos del día, el análisis con Gemini y el historial guardado en Room.
 */
class BettingAnalysisViewModel(
    private val repository: AnalysisRepository,
    private val aiService: GeminiAnalysisService
) : ViewModel() {

    private val initialDateMillis = currentUtcMidnightMillis()
    private val initialLeague = FootballCatalog.initialLeagues.first()
    private val initialTeams = FootballCatalog.initialTeams.filter { it.leagueId == initialLeague.id }

    private val _selectionState = MutableStateFlow(
        HomeSelectionState(
            selectedDateMillis = initialDateMillis,
            selectedDateLabel = formatUtcDate(initialDateMillis),
            selectedLeagueId = initialLeague.id,
            selectedHomeTeamName = initialTeams.getOrNull(0)?.name.orEmpty(),
            selectedAwayTeamName = initialTeams.getOrNull(1)?.name.orEmpty(),
            validationError = null
        )
    )

    init {
        // Poblar la base de datos local Room con todas las ligas y equipos al arrancar
        viewModelScope.launch {
            try {
                repository.ensureDatabaseSeeded()
            } catch (e: Exception) {
                Log.e(TAG, "Error al inicializar semilla de base de datos", e)
            }
        }
    }

    /** Estado combinado en tiempo real desde Room (ligas, equipos, partidos del día) y selección. */
    val homeUiState: StateFlow<HomeUiState> = combine(
        _selectionState,
        repository.leaguesFlow,
        repository.allTeamsFlow,
        repository.scheduledMatchesFlow
    ) { selection, dbLeagues, dbTeams, dbMatches ->
        val effectiveLeagues = dbLeagues.ifEmpty { FootballCatalog.initialLeagues }
        val effectiveTeams = dbTeams.ifEmpty { FootballCatalog.initialTeams }
        val activeLeague = effectiveLeagues.find { it.id == selection.selectedLeagueId }
            ?: effectiveLeagues.first()
        val leagueTeams = effectiveTeams.filter { it.leagueId == activeLeague.id }
            .sortedBy { it.name }

        val homeTeam = effectiveTeams.find {
            it.leagueId == activeLeague.id && it.name == selection.selectedHomeTeamName
        } ?: effectiveTeams.find { it.name == selection.selectedHomeTeamName }
            ?: leagueTeams.getOrNull(0)

        val awayTeam = effectiveTeams.find {
            it.leagueId == activeLeague.id && it.name == selection.selectedAwayTeamName
        } ?: effectiveTeams.find { it.name == selection.selectedAwayTeamName }
            ?: leagueTeams.getOrNull(1)
            ?: leagueTeams.getOrNull(0)

        HomeUiState(
            selectedDateMillis = selection.selectedDateMillis,
            selectedDateLabel = selection.selectedDateLabel,
            leagues = effectiveLeagues,
            selectedLeague = activeLeague,
            allTeams = effectiveTeams,
            teamsForSelectedLeague = leagueTeams,
            selectedHomeTeam = homeTeam,
            selectedAwayTeam = awayTeam,
            scheduledMatches = dbMatches,
            validationError = selection.validationError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HomeUiState(
            selectedDateMillis = initialDateMillis,
            selectedDateLabel = formatUtcDate(initialDateMillis),
            leagues = FootballCatalog.initialLeagues,
            selectedLeague = initialLeague,
            allTeams = FootballCatalog.initialTeams,
            teamsForSelectedLeague = initialTeams,
            selectedHomeTeam = initialTeams.getOrNull(0),
            selectedAwayTeam = initialTeams.getOrNull(1)
        )
    )

    private val _analysisUiState = MutableStateFlow<AnalysisUiState>(AnalysisUiState.Idle)
    val analysisUiState: StateFlow<AnalysisUiState> = _analysisUiState.asStateFlow()

    private val _isCurrentResultSaved = MutableStateFlow(false)
    val isCurrentResultSaved: StateFlow<Boolean> = _isCurrentResultSaved.asStateFlow()

    private val _selectedHistoryDetail = MutableStateFlow<SavedAnalysis?>(null)
    val selectedHistoryDetail: StateFlow<SavedAnalysis?> = _selectedHistoryDetail.asStateFlow()

    /** Flujo reactivo del historial guardado en Room. */
    val historyList: StateFlow<List<SavedAnalysis>> = repository.historyFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    /** Actualiza la fecha seleccionada desde el DatePicker de Material 3. */
    fun onDateSelected(utcMillis: Long) {
        _selectionState.update { state ->
            state.copy(
                selectedDateMillis = utcMillis,
                selectedDateLabel = formatUtcDate(utcMillis)
            )
        }
    }

    /** Cambia la liga seleccionada y carga sus equipos por defecto. */
    fun onLeagueSelected(league: FootballLeague) {
        val teamsInLeague = homeUiState.value.allTeams
            .filter { it.leagueId == league.id }
            .sortedBy { it.name }
        val firstTeam = teamsInLeague.getOrNull(0)?.name.orEmpty()
        val secondTeam = teamsInLeague.getOrNull(1)?.name ?: firstTeam
        _selectionState.update { state ->
            state.copy(
                selectedLeagueId = league.id,
                selectedHomeTeamName = firstTeam,
                selectedAwayTeamName = secondTeam,
                validationError = null
            )
        }
    }

    /** Selecciona el equipo local (incluso si proviene de búsqueda global). */
    fun onHomeTeamSelected(team: FootballTeam) {
        _selectionState.update { state ->
            state.copy(
                selectedHomeTeamName = team.name,
                validationError = null
            )
        }
    }

    /** Selecciona el equipo visitante (incluso si proviene de búsqueda global). */
    fun onAwayTeamSelected(team: FootballTeam) {
        _selectionState.update { state ->
            state.copy(
                selectedAwayTeamName = team.name,
                validationError = null
            )
        }
    }

    /** Crea y guarda un equipo personalizado en Room y lo asigna como local o visitante. */
    fun addCustomTeamAndSelect(teamName: String, isHomeSlot: Boolean) {
        val cleanName = teamName.trim()
        if (cleanName.isEmpty()) return
        val leagueId = homeUiState.value.selectedLeague.id

        viewModelScope.launch {
            try {
                val created = repository.addCustomTeam(leagueId, cleanName)
                _selectionState.update { state ->
                    if (isHomeSlot) {
                        state.copy(selectedHomeTeamName = created.name, validationError = null)
                    } else {
                        state.copy(selectedAwayTeamName = created.name, validationError = null)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error al guardar equipo personalizado en Room", e)
            }
        }
    }

    /** Intercambia el equipo local con el visitante. */
    fun swapTeams() {
        _selectionState.update { state ->
            state.copy(
                selectedHomeTeamName = state.selectedAwayTeamName,
                selectedAwayTeamName = state.selectedHomeTeamName,
                validationError = null
            )
        }
    }

    /** Agrega el partido configurado a la tabla persistente de partidos del día en Room. */
    fun addMatch(sameTeamError: String, duplicateMatchError: String) {
        val current = homeUiState.value
        val homeName = current.selectedHomeTeam?.name.orEmpty()
        val awayName = current.selectedAwayTeam?.name.orEmpty()
        if (homeName.isBlank() || awayName.isBlank()) return

        if (homeName.equals(awayName, ignoreCase = true)) {
            _selectionState.update { it.copy(validationError = sameTeamError) }
            return
        }
        val alreadyExists = current.scheduledMatches.any { existing ->
            existing.homeTeam.equals(homeName, ignoreCase = true) &&
                existing.awayTeam.equals(awayName, ignoreCase = true)
        }
        if (alreadyExists) {
            _selectionState.update { it.copy(validationError = duplicateMatchError) }
            return
        }

        val newMatch = ScheduledMatch(
            leagueName = current.selectedLeague.name,
            homeTeam = homeName,
            awayTeam = awayName
        )
        _selectionState.update { it.copy(validationError = null) }
        viewModelScope.launch {
            repository.addScheduledMatch(newMatch)
        }
    }

    /** Elimina un partido específico de la lista persistente del día en Room. */
    fun removeMatch(matchId: String) {
        _selectionState.update { it.copy(validationError = null) }
        viewModelScope.launch {
            repository.removeScheduledMatch(matchId)
        }
    }

    /** Ejecuta el análisis de todos los partidos agregados enriquecidos con la base de datos local. */
    fun analyzeScheduledMatches() {
        val snapshot = homeUiState.value
        if (snapshot.scheduledMatches.isEmpty()) return

        _isCurrentResultSaved.value = false
        _analysisUiState.value = AnalysisUiState.Loading

        viewModelScope.launch {
            try {
                // Consultar los perfiles tácticos de cada equipo desde la base de datos Room
                val enrichedInputs = snapshot.scheduledMatches.map { match ->
                    EnrichedMatchInput(
                        match = match,
                        homeProfile = repository.findTeamProfile(match.homeTeam),
                        awayProfile = repository.findTeamProfile(match.awayTeam)
                    )
                }

                val results = aiService.analyzeMatches(
                    selectedDate = snapshot.selectedDateLabel,
                    matches = enrichedInputs,
                    onStreamingProgress = { charCount ->
                        if (_analysisUiState.value is AnalysisUiState.Loading ||
                            _analysisUiState.value is AnalysisUiState.Streaming
                        ) {
                            _analysisUiState.value = AnalysisUiState.Streaming(charCount)
                        }
                    }
                )
                _analysisUiState.value = AnalysisUiState.Success(
                    dateLabel = snapshot.selectedDateLabel,
                    analyses = results
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Tiempo de espera agotado al analizar partidos", e)
                _analysisUiState.value = AnalysisUiState.Error(
                    "El análisis tardó demasiado en responder. Verifica tu conexión e inténtalo de nuevo."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error durante el análisis de partidos con Gemini", e)
                _analysisUiState.value = AnalysisUiState.Error(mapFriendlyErrorMessage(e))
            }
        }
    }

    /** Guarda el resultado actual en la base de datos local Room. */
    fun saveCurrentAnalysisToHistory(onSaved: () -> Unit) {
        val successState = _analysisUiState.value as? AnalysisUiState.Success ?: return
        if (_isCurrentResultSaved.value) return

        viewModelScope.launch {
            try {
                repository.saveAnalysis(
                    dateLabel = successState.dateLabel,
                    analyses = successState.analyses
                )
                _isCurrentResultSaved.value = true
                onSaved()
            } catch (e: Exception) {
                Log.e(TAG, "No se pudo guardar el análisis en Room", e)
            }
        }
    }

    /** Carga una entrada del historial por su ID para mostrarla en la pantalla de detalle. */
    fun loadHistoryDetail(id: Long) {
        viewModelScope.launch {
            _selectedHistoryDetail.value = repository.getAnalysisById(id)
        }
    }

    /** Elimina un análisis guardado del historial local. */
    fun deleteHistoryEntry(id: Long, onDeleted: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteById(id)
                if (_selectedHistoryDetail.value?.id == id) {
                    _selectedHistoryDetail.value = null
                }
                onDeleted()
            } catch (e: Exception) {
                Log.e(TAG, "Error al eliminar entrada del historial id=$id", e)
            }
        }
    }

    private fun mapFriendlyErrorMessage(e: Exception): String {
        val raw = e.localizedMessage.orEmpty()
        val lower = raw.lowercase()
        return when {
            e is RequestTimeoutException || "timeout" in lower ->
                "La conexión con la IA tardó demasiado. Inténtalo nuevamente en unos segundos."
            e is QuotaExceededException || "429" in lower || "quota" in lower ->
                "Se alcanzó temporalmente el límite de consultas. Espera un momento e inténtalo de nuevo."
            "403" in lower || "app check" in lower ->
                "No se pudo verificar la autorización de seguridad de la app (App Check)."
            e is ServerException ->
                "El servicio de análisis no está disponible temporalmente. Inténtalo más tarde."
            "network" in lower || "unable to resolve host" in lower || "connect" in lower ->
                "No hay conexión a internet o la red es inestable. Revisa tu conexión."
            else ->
                raw.ifBlank { "Ocurrió un error inesperado al analizar los partidos." }
        }
    }

    companion object {
        private fun currentUtcMidnightMillis(): Long {
            val localCal = Calendar.getInstance()
            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(
                    localCal.get(Calendar.YEAR),
                    localCal.get(Calendar.MONTH),
                    localCal.get(Calendar.DAY_OF_MONTH),
                    0,
                    0,
                    0
                )
            }
            return utcCal.timeInMillis
        }

        private fun formatUtcDate(utcMillis: Long): String {
            val formatter = SimpleDateFormat("dd/MM/yyyy", Locale("es", "ES")).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            return formatter.format(Date(utcMillis))
        }

        fun provideFactory(application: Application): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val db = AppDatabase.getInstance(application)
                    val repository = AnalysisRepository(
                        historyDao = db.analysisHistoryDao(),
                        catalogDao = db.footballCatalogDao()
                    )
                    val aiService = GeminiAnalysisService()
                    return BettingAnalysisViewModel(repository, aiService) as T
                }
            }
        }
    }
}
