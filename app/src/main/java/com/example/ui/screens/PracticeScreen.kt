package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.PdfExportPayload
import com.example.core.UiState
import com.example.data.ai.GeneratedFlashcard
import com.example.data.ai.GeneratedMockQuestion
import com.example.data.local.PyqPaperEntity
import com.example.data.remote.FlashcardRecord
import com.example.data.remote.TestAttemptRecord
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiThinkingIndicator
import com.example.ui.components.CitationBadge
import com.example.ui.components.EditorialCard
import com.example.ui.components.OfflineBadge
import com.example.ui.viewmodel.MockGenState
import com.example.ui.viewmodel.NyayaAiViewModel

@Composable
fun PracticeScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    pyqPapers: List<PyqPaperEntity>,
    attemptsState: UiState<List<TestAttemptRecord>>,
    flashcardsState: UiState<List<FlashcardRecord>>,
    aiViewModel: NyayaAiViewModel,
    onStartPyq: (PyqPaperEntity) -> Unit,
    onStartGeneratedMock: (subject: String, difficulty: String, questions: List<GeneratedMockQuestion>) -> Unit,
    onAddManualCard: (subject: String, front: String, back: String, citation: String) -> Unit,
    onSaveAiCards: (subject: String, cards: List<GeneratedFlashcard>) -> Unit,
    onReviewCard: (cardId: String, masteryLevel: Long) -> Unit,
    onDeleteCard: (cardId: String) -> Unit,
    onDownloadPyqPdf: (PyqPaperEntity) -> Unit,
    onDownloadPdf: (PdfExportPayload) -> Unit
) {
    val tabs = listOf("Tests", "Analytics", "Flashcards")

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Practice & Revision",
                style = MaterialTheme.typography.headlineMedium
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                tabs.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = selectedTab == idx,
                        onClick = { onSelectTab(idx) },
                        shape = SegmentedButtonDefaults.itemShape(idx, tabs.size),
                        modifier = Modifier.testTag("practice_tab_$idx")
                    ) {
                        Text(label, maxLines = 1)
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> MockAndPyqPane(
                pyqPapers = pyqPapers,
                aiViewModel = aiViewModel,
                onStartPyq = onStartPyq,
                onStartGeneratedMock = onStartGeneratedMock,
                onDownloadPyqPdf = onDownloadPyqPdf
            )
            1 -> AnalyticsPane(
                attemptsState = attemptsState,
                onDownloadPdf = onDownloadPdf
            )
            else -> FlashcardsPane(
                flashcardsState = flashcardsState,
                aiViewModel = aiViewModel,
                onAddManualCard = onAddManualCard,
                onSaveAiCards = onSaveAiCards,
                onReviewCard = onReviewCard,
                onDeleteCard = onDeleteCard,
                onDownloadPdf = onDownloadPdf
            )
        }
    }
}

@Composable
private fun MockAndPyqPane(
    pyqPapers: List<PyqPaperEntity>,
    aiViewModel: NyayaAiViewModel,
    onStartPyq: (PyqPaperEntity) -> Unit,
    onStartGeneratedMock: (String, String, List<GeneratedMockQuestion>) -> Unit,
    onDownloadPyqPdf: (PyqPaperEntity) -> Unit
) {
    val mockState by aiViewModel.mockGenState.collectAsStateWithLifecycle()
    var subject by remember { mutableStateOf("Constitutional Law") }
    var difficulty by remember { mutableStateOf("Moderate") }
    var questionCount by remember { mutableIntStateOf(5) }

    val subjects = listOf("Constitutional Law", "BNS / IPC", "BNSS / CrPC", "BSA / Evidence", "CPC", "Contract Act", "Mixed Judiciary")
    val difficulties = listOf("Easy", "Moderate", "Hard")
    val counts = listOf(3, 5, 8)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // AI Mock Test Generator
        item {
            EditorialCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("AI Mock Test Generator", style = MaterialTheme.typography.titleLarge)
                        CitationBadge(label = "ADAPTIVE")
                    }
                    Text(
                        text = "Build a custom timed Judiciary Prelims test on any subject and difficulty.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(subjects) { item ->
                            FilterChip(selected = subject == item, onClick = { subject = item }, label = { Text(item) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        difficulties.forEach { d ->
                            FilterChip(selected = difficulty == d, onClick = { difficulty = d }, label = { Text(d) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        counts.forEach { c ->
                            FilterChip(selected = questionCount == c, onClick = { questionCount = c }, label = { Text("$c Qs") })
                        }
                    }
                    Button(
                        onClick = { aiViewModel.generateMockTest(subject, difficulty, questionCount) },
                        enabled = mockState !is MockGenState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("generate_mock_test_button")
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Generate & Start Mock Test")
                    }

                    when (val ms = mockState) {
                        is MockGenState.Loading -> AiThinkingIndicator("Drafting $questionCount Judiciary MCQs…")
                        is MockGenState.Error -> AiErrorBanner(ms.message)
                        is MockGenState.Success -> {
                            androidx.compose.runtime.LaunchedEffect(ms) {
                                onStartGeneratedMock(ms.subject, ms.difficulty, ms.questions)
                                aiViewModel.resetMockGenState()
                            }
                        }
                        MockGenState.Idle -> {}
                    }
                }
            }
        }

        // Offline PYQ Papers
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Previous Year Papers", style = MaterialTheme.typography.titleLarge)
                OfflineBadge()
            }
        }

        items(pyqPapers, key = { it.id }) { paper ->
            EditorialCard(onClick = { onStartPyq(paper) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CitationBadge(label = "${paper.examName.uppercase()} • ${paper.year}")
                        }
                        Text(paper.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${paper.subject} • ${paper.questionCount} Qs • ${paper.durationMinutes} min • ${paper.difficulty}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onDownloadPyqPdf(paper) },
                            modifier = Modifier.testTag("download_pyq_${paper.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Download,
                                contentDescription = "Download PYQ PDF with answer key",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Button(
                            onClick = { onStartPyq(paper) },
                            modifier = Modifier.height(48.dp).testTag("start_pyq_${paper.id}")
                        ) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text("Start")
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
