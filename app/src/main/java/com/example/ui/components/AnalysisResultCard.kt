package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BettingFeasibility
import com.example.data.model.MatchAnalysis
import com.example.ui.theme.JetBrainsMonoFontFamily

private data class FeasibilityVisualStyle(
    val accentColor: Color,
    val containerColor: Color,
    val icon: ImageVector,
    val badgeShortText: String,
    val verdictTitle: String,
    val verdictDescription: String
)

@Composable
private fun rememberFeasibilityStyle(analysis: MatchAnalysis): FeasibilityVisualStyle {
    return when (analysis.feasibility) {
        BettingFeasibility.FACTIBLE -> FeasibilityVisualStyle(
            accentColor = MaterialTheme.colorScheme.primary,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            icon = Icons.Rounded.CheckCircle,
            badgeShortText = "SÍ APOSTAR",
            verdictTitle = stringResource(R.string.verdict_bet_yes),
            verdictDescription = stringResource(R.string.verdict_desc_yes, analysis.confidencePercent)
        )
        BettingFeasibility.CAUTELA -> FeasibilityVisualStyle(
            accentColor = MaterialTheme.colorScheme.tertiary,
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            icon = Icons.Rounded.WarningAmber,
            badgeShortText = "CAUTELA",
            verdictTitle = stringResource(R.string.verdict_bet_caution),
            verdictDescription = stringResource(R.string.verdict_desc_caution, analysis.confidencePercent)
        )
        BettingFeasibility.NO_FACTIBLE -> FeasibilityVisualStyle(
            accentColor = MaterialTheme.colorScheme.error,
            containerColor = MaterialTheme.colorScheme.errorContainer,
            icon = Icons.Rounded.Block,
            badgeShortText = "NO APOSTAR",
            verdictTitle = stringResource(R.string.verdict_bet_no),
            verdictDescription = stringResource(R.string.verdict_desc_no, analysis.confidencePercent)
        )
    }
}

/**
 * Cuadro resumen de la jornada que indica cuántos partidos son factibles para apostar,
 * cuántos requieren cautela y cuáles no deben apostarse.
 */
@Composable
fun FeasibilitySummaryCard(
    analyses: List<MatchAnalysis>,
    modifier: Modifier = Modifier
) {
    if (analyses.isEmpty()) return

    val feasibleCount = analyses.count { it.feasibility == BettingFeasibility.FACTIBLE }
    val cautionCount = analyses.count { it.feasibility == BettingFeasibility.CAUTELA }
    val avoidCount = analyses.count { it.feasibility == BettingFeasibility.NO_FACTIBLE }
    val avgConfidence = analyses.map { it.confidencePercent }.average().toInt()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("feasibility_summary_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Insights,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.summary_card_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = stringResource(R.string.summary_avg_confidence, avgConfidence),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryStatBox(
                    count = feasibleCount,
                    label = stringResource(R.string.summary_feasible_count),
                    accentColor = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.weight(1f)
                )
                SummaryStatBox(
                    count = cautionCount,
                    label = stringResource(R.string.summary_caution_count),
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.weight(1f)
                )
                SummaryStatBox(
                    count = avoidCount,
                    label = stringResource(R.string.summary_avoid_count),
                    accentColor = MaterialTheme.colorScheme.error,
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = stringResource(R.string.confidence_scale_legend),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SummaryStatBox(
    count: Int,
    label: String,
    accentColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * Tarjeta editorial de resultado de partido diseñada para ofrecer una lectura clara y profesional:
 * - Cabecera visual de enfrentamiento (Local vs Visitante con escudos monograma)
 * - Cuadro de decisión "¿Apostar o No Apostar?" según la factibilidad y confianza
 * - Bloque estructurado: Fecha, Selección, Confianza, Marcador exacto proyectado y Riesgo
 * - Viñetas de Razonamiento y nota de Limitación
 */
@Composable
fun AnalysisResultCard(
    analysis: MatchAnalysis,
    modifier: Modifier = Modifier
) {
    val style = rememberFeasibilityStyle(analysis)
    val riskColor = when {
        analysis.riskLevel.equals("Bajo", ignoreCase = true) -> MaterialTheme.colorScheme.primary
        analysis.riskLevel.equals("Alto", ignoreCase = true) -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.tertiary
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("analysis_result_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(
            width = 1.dp,
            color = style.accentColor.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Título superior con ícono de partido y badge de decisión
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsSoccer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = analysis.matchTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = style.containerColor,
                    border = BorderStroke(1.dp, style.accentColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = style.badgeShortText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = style.accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // 2. Tarjeta visual de enfrentamiento (Local vs Visitante) similar al diseño deportivo
            MatchupShowcaseBox(
                homeTeam = analysis.resolvedHomeTeam,
                awayTeam = analysis.resolvedAwayTeam,
                leagueName = analysis.leagueName,
                matchDate = analysis.matchDate
            )

            // 3. Cuadro de Decisión: ¿Apostar o No Apostar? (Factibilidad)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("feasibility_verdict_box"),
                shape = RoundedCornerShape(14.dp),
                color = style.containerColor.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, style.accentColor.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = style.icon,
                        contentDescription = null,
                        tint = style.accentColor,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(22.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.verdict_question_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = style.verdictTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = style.accentColor,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = style.verdictDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            // 4. Bloque estructurado de datos clave (Fecha, Selección, Confianza, Marcador, Riesgo)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (analysis.matchDate.isNotBlank()) {
                        StructuredInfoRow(
                            icon = Icons.Outlined.CalendarMonth,
                            iconTint = MaterialTheme.colorScheme.secondary,
                            label = stringResource(R.string.label_result_date),
                            value = analysis.matchDate
                        )
                    }

                    StructuredInfoRow(
                        icon = Icons.Rounded.TrackChanges,
                        iconTint = style.accentColor,
                        label = stringResource(R.string.label_result_selection),
                        value = analysis.selection,
                        valueColor = style.accentColor,
                        boldValue = true
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        StructuredInfoRow(
                            icon = Icons.Rounded.QueryStats,
                            iconTint = style.accentColor,
                            label = stringResource(R.string.label_result_confidence),
                            value = "${analysis.confidencePercent}% (${analysis.confidenceNote})",
                            valueColor = MaterialTheme.colorScheme.onSurface
                        )
                        LinearProgressIndicator(
                            progress = { (analysis.confidencePercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 28.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = style.accentColor,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    }

                    StructuredInfoRow(
                        icon = Icons.Rounded.Numbers,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        label = stringResource(R.string.label_result_exact_score),
                        value = analysis.exactScore,
                        useMonospace = true,
                        boldValue = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(riskColor)
                            )
                        }
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                ) {
                                    append(stringResource(R.string.label_result_risk))
                                    append(" ")
                                }
                                withStyle(
                                    SpanStyle(
                                        fontWeight = FontWeight.Medium,
                                        color = riskColor
                                    )
                                ) {
                                    append(analysis.riskLevel)
                                }
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // 5. Razonamiento en viñetas
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.label_result_reasoning),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                analysis.reasoning.forEach { bullet ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 7.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(style.accentColor)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = bullet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 6. Nota de Limitación / Transparencia al pie de la tarjeta
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(17.dp)
                    )
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            ) {
                                append(stringResource(R.string.label_result_limitation))
                                append(" ")
                            }
                            withStyle(
                                SpanStyle(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) {
                                append(analysis.limitationNote)
                            }
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchupShowcaseBox(
    homeTeam: String,
    awayTeam: String,
    leagueName: String,
    matchDate: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (leagueName.isNotBlank()) leagueName else "Encuentro de fútbol",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (matchDate.isNotBlank()) {
                    Text(
                        text = matchDate,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TeamCrestColumn(
                    teamName = homeTeam,
                    isHome = true,
                    modifier = Modifier.weight(1f)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Text(
                            text = "VS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "Local · Visitante",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                TeamCrestColumn(
                    teamName = awayTeam.ifBlank { "Visitante" },
                    isHome = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TeamCrestColumn(
    teamName: String,
    isHome: Boolean,
    modifier: Modifier = Modifier
) {
    val monogram = remember(teamName) {
        val words = teamName.trim().split(Regex("\\s+")).filter {
            it.isNotEmpty() && it.lowercase() !in setOf("de", "del", "la", "fc", "cf", "cfc")
        }
        when {
            words.size >= 2 -> "${words[0].first()}${words[1].first()}".uppercase()
            words.size == 1 -> words[0].take(3).uppercase()
            else -> "EQ"
        }
    }
    val gradientColors = if (isHome) {
        listOf(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.secondaryContainer
        )
    } else {
        listOf(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.surfaceContainer
        )
    }
    val borderColor = if (isHome) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            modifier = Modifier.size(46.dp),
            shape = CircleShape,
            border = BorderStroke(1.5.dp, borderColor),
            color = Color.Transparent
        ) {
            Box(
                modifier = Modifier
                    .background(Brush.linearGradient(gradientColors)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = monogram,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Text(
            text = teamName,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StructuredInfoRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    useMonospace: Boolean = false,
    boldValue: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    append(label)
                    append(" ")
                }
                withStyle(
                    SpanStyle(
                        fontWeight = if (boldValue) FontWeight.Bold else FontWeight.Normal,
                        fontFamily = if (useMonospace) JetBrainsMonoFontFamily else null,
                        color = valueColor
                    )
                ) {
                    append(value)
                }
            },
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
