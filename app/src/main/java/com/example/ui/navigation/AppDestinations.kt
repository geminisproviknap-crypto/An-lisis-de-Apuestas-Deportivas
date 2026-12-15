package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

/**
 * Rutas únicas de navegación utilizadas en Navigation Compose.
 */
object AppRoutes {
    const val HOME = "home"
    const val RESULTS = "resultados"
    const val HISTORY = "historial"
    const val HISTORY_DETAIL = "historial_detalle/{analysisId}"

    fun historyDetailRoute(analysisId: Long): String = "historial_detalle/$analysisId"
}

/**
 * Elementos principales de la barra de navegación inferior (y lateral en pantallas anchas).
 */
enum class BottomNavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(
        route = AppRoutes.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.SportsSoccer,
        unselectedIcon = Icons.Outlined.SportsSoccer,
        testTag = "nav_home_item"
    ),
    RESULTS(
        route = AppRoutes.RESULTS,
        labelRes = R.string.nav_results,
        selectedIcon = Icons.Filled.Analytics,
        unselectedIcon = Icons.Outlined.Analytics,
        testTag = "nav_results_item"
    ),
    HISTORY(
        route = AppRoutes.HISTORY,
        labelRes = R.string.nav_history,
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_history_item"
    )
}
