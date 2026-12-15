package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AnalysisRepository
import com.example.data.local.AppDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: AnalysisRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = AnalysisRepository(
            historyDao = database.analysisHistoryDao(),
            catalogDao = database.footballCatalogDao()
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Análisis Deportivo", appName)
    }

    @Test
    fun `seed database populates all leagues and custom team persists`() = runTest {
        repository.ensureDatabaseSeeded()

        val leagues = repository.leaguesFlow.first()
        val teams = repository.allTeamsFlow.first()

        assertTrue(leagues.size >= 13)
        assertTrue(teams.size >= 250)

        val custom = repository.addCustomTeam("la_liga", "Deportivo de La Coruña")
        assertTrue(custom.isCustom)

        val found = repository.findTeamProfile("Deportivo de La Coruña")
        assertNotNull(found)
        assertEquals("Deportivo de La Coruña", found?.name)
    }

    @Test
    fun `feasibility verdict evaluates confidence and evitar correctly`() {
        val highConfidence = com.example.data.model.MatchAnalysis(
            matchTitle = "Real Madrid vs Sevilla",
            selection = "Victoria Local",
            confidencePercent = 78,
            exactScore = "2–0",
            reasoning = listOf("Superioridad en casa", "Sólida defensa")
        )
        val mediumConfidence = com.example.data.model.MatchAnalysis(
            matchTitle = "Betis vs Villarreal",
            selection = "Ambos Anotan",
            confidencePercent = 62,
            exactScore = "1–1",
            reasoning = listOf("Ataques parejos", "Equilibrio")
        )
        val lowOrAvoid = com.example.data.model.MatchAnalysis(
            matchTitle = "Getafe vs Mallorca",
            selection = "EVITAR",
            confidencePercent = 48,
            exactScore = "0–0",
            reasoning = listOf("Partido muy cerrado")
        )

        assertEquals(com.example.data.model.BettingFeasibility.FACTIBLE, highConfidence.feasibility)
        assertTrue(highConfidence.shouldBet)
        assertEquals(com.example.data.model.BettingFeasibility.CAUTELA, mediumConfidence.feasibility)
        assertTrue(mediumConfidence.shouldBet)
        assertEquals(com.example.data.model.BettingFeasibility.NO_FACTIBLE, lowOrAvoid.feasibility)
        assertTrue(!lowOrAvoid.shouldBet)
    }
}
