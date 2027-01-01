package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import com.example.core.PdfExportGenerator
import com.example.core.PdfExportPayload
import com.example.core.UiState
import com.example.data.remote.TestAttemptRecord
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.CitationBadge
import com.example.ui.components.EditorialCard
import com.example.ui.components.EmptyPlaceholderCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.ObjectionCrimson
import com.example.ui.theme.VerdictEmerald

@Composable
fun AnalyticsPane(
    attemptsState: UiState<List<TestAttemptRecord>>,
    onDownloadPdf: (PdfExportPayload) -> Unit
) {
    when (attemptsState) {
        is UiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading analytics…", style = MaterialTheme.typography.bodyMedium)
            }
        }
        is UiState.Error -> {
            Box(Modifier.padding(16.dp)) { AiErrorBanner(attemptsState.message) }
        }
        is UiState.Success -> {
            val attempts = attemptsState.data
            if (attempts.isEmpty()) {
                Box(Modifier.padding(16.dp)) {
                    EmptyPlaceholderCard(
                        icon = Icons.Outlined.Insights,
                        title = "No Test Data Yet",
                        message = "Complete any PYQ paper or AI Mock Test to unlock your accuracy trend, subject mastery bars, and weak-area diagnostics."
                    )
                }
                return
            }

            val totalQuestions = attempts.sumOf { it.totalQuestions }
            val totalCorrect = attempts.sumOf { it.correctCount }
            val overallPct = if (totalQuestions > 0) ((totalCorrect * 100) / totalQuestions).toInt() else 0
            val bestPct = attempts.maxOfOrNull { it.accuracyPercent }?.toInt() ?: 0

            val bySubject = attempts.groupBy { it.subject }
                .mapValues { (_, list) ->
                    val tq = list.sumOf { it.totalQuestions }
                    val tc = list.sumOf { it.correctCount }
                    if (tq > 0) ((tc * 100) / tq).toInt() else 0
                }
                .entries
                .sortedBy { it.value }

            val trendPoints = attempts.reversed().takeLast(8).map { it.accuracyPercent.toFloat() }
            val lineColor = MaterialTheme.colorScheme.primary
            val gridColor = MaterialTheme.colorScheme.outlineVariant

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AnalyticsStatCard("OVERALL", "$overallPct%", "$totalCorrect/$totalQuestions right", VerdictEmerald, Modifier.weight(1f))
                        AnalyticsStatCard("BEST SCORE", "$bestPct%", "${attempts.size} attempts", AntiqueGold, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { onDownloadPdf(PdfExportGenerator.analyticsPayload(attempts)) },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("download_analytics_pdf")
                    ) {
                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Download Performance Report (PDF)")
                    }
                }

                // Accuracy Trend Line Chart
                item {
                    EditorialCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Accuracy Trend", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Recent ${trendPoints.size} completed papers",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                            ) {
                                val w = size.width
                                val h = size.height
                                listOf(0f, 0.5f, 1f).forEach { frac ->
                                    val y = h * (1f - frac)
                                    drawLine(
                                        color = gridColor,
                                        start = Offset(0f, y),
                                        end = Offset(w, y),
                                        strokeWidth = 2f
                                    )
                                }
                                if (trendPoints.size == 1) {
                                    val y = h * (1f - (trendPoints[0] / 100f).coerceIn(0f, 1f))
                                    drawCircle(color = AntiqueGold, radius = 10f, center = Offset(w / 2f, y))
                                } else {
                                    val path = Path()
                                    val stepX = w / (trendPoints.size - 1).coerceAtLeast(1)
                                    trendPoints.forEachIndexed { i, pct ->
                                        val x = i * stepX
                                        val y = h * (1f - (pct / 100f).coerceIn(0f, 1f))
                                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                    }
                                    drawPath(
                                        path = path,
                                        color = lineColor,
                                        style = Stroke(width = 6f, cap = StrokeCap.Round)
                                    )
                                    trendPoints.forEachIndexed { i, pct ->
                                        val x = i * stepX
                                        val y = h * (1f - (pct / 100f).coerceIn(0f, 1f))
                                        drawCircle(color = AntiqueGold, radius = 9f, center = Offset(x, y))
                                    }
                                }
                            }
                        }
                    }
                }

                // Subject Mastery Bars
                item {
                    EditorialCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Subject Mastery", style = MaterialTheme.typography.titleMedium)
                            bySubject.forEach { (subject, pct) ->
                                val barColor = when {
                                    pct >= 75 -> VerdictEmerald
                                    pct >= 50 -> CautionAmber
                                    else -> ObjectionCrimson
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(subject, style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            text = "$pct%",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = barColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { (pct / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = barColor,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Weak area focus recommendation
                bySubject.firstOrNull()?.let { (weakest, weakPct) ->
                    item {
                        EditorialCard(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                CitationBadge(label = "FOCUS RECOMMENDATION")
                                Text(
                                    text = "Prioritize $weakest ($weakPct%)",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Review its Bare Act provisions offline and generate a quick 5-question AI mock drill to lift accuracy above 75%.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item {
                    Text("Attempt History", style = MaterialTheme.typography.titleMedium)
                }

                items(attempts, key = { it.id }) { att ->
                    EditorialCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                CitationBadge(label = if (att.mode == "ai_mock") "AI MOCK" else "PYQ PAPER")
                                Text(att.paperTitle, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${att.subject} • ${att.correctCount}/${att.totalQuestions} • ${att.timeSpentSeconds}s",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${att.accuracyPercent}%",
                                style = MaterialTheme.typography.headlineSmall,
                                color = if (att.accuracyPercent >= 70) VerdictEmerald else CautionAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun AnalyticsStatCard(
    label: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    EditorialCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.displayMedium, color = accent)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
