package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.PdfExportGenerator
import com.example.core.PdfExportPayload
import com.example.core.UiState
import com.example.data.ai.GeneratedFlashcard
import com.example.data.remote.FlashcardRecord
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiThinkingIndicator
import com.example.ui.components.CitationBadge
import com.example.ui.components.EditorialCard
import com.example.ui.components.EmptyPlaceholderCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.ObjectionCrimson
import com.example.ui.theme.VerdictEmerald
import com.example.ui.viewmodel.FlashcardGenState
import com.example.ui.viewmodel.NyayaAiViewModel

@Composable
fun FlashcardsPane(
    flashcardsState: UiState<List<FlashcardRecord>>,
    aiViewModel: NyayaAiViewModel,
    onAddManualCard: (subject: String, front: String, back: String, citation: String) -> Unit,
    onSaveAiCards: (subject: String, cards: List<GeneratedFlashcard>) -> Unit,
    onReviewCard: (cardId: String, masteryLevel: Long) -> Unit,
    onDeleteCard: (cardId: String) -> Unit,
    onDownloadPdf: (PdfExportPayload) -> Unit
) {
    val genState by aiViewModel.flashcardGenState.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }
    var aiTopic by remember { mutableStateOf("") }
    var aiSubject by remember { mutableStateOf("Constitutional") }
    var deckIndex by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }

    val subjects = listOf("Constitutional", "BNS / IPC", "BNSS / CrPC", "BSA / Evidence", "CPC", "Contract")

    if (showCreateDialog) {
        var subject by remember { mutableStateOf("Constitutional") }
        var front by remember { mutableStateOf("") }
        var back by remember { mutableStateOf("") }
        var citation by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Flashcard") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true)
                    OutlinedTextField(value = front, onValueChange = { front = it }, label = { Text("Question / Prompt") }, minLines = 2)
                    OutlinedTextField(value = back, onValueChange = { back = it }, label = { Text("Answer / Legal Rule") }, minLines = 2)
                    OutlinedTextField(value = citation, onValueChange = { citation = it }, label = { Text("Citation (Optional)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (front.isNotBlank() && back.isNotBlank()) {
                            onAddManualCard(subject, front, back, citation)
                            showCreateDialog = false
                        }
                    }
                ) { Text("Save Card") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // AI Flashcard Generator
        item {
            EditorialCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Flashcard Studio", style = MaterialTheme.typography.titleLarge)
                        OutlinedButton(
                            onClick = { showCreateDialog = true },
                            modifier = Modifier.height(48.dp).testTag("new_flashcard_button")
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Manual")
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(subjects) { item ->
                            FilterChip(
                                selected = aiSubject == item,
                                onClick = { aiSubject = item },
                                label = { Text(item) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = aiTopic,
                        onValueChange = { aiTopic = it },
                        label = { Text("Topic to generate 4 flashcards") },
                        placeholder = { Text("e.g., Writs under Article 32 & 226") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("flashcard_ai_topic_input")
                    )
                    Button(
                        onClick = { aiViewModel.generateFlashcards(aiSubject, aiTopic, 4) },
                        enabled = genState !is FlashcardGenState.Loading && aiTopic.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("flashcard_ai_generate_button")
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Generate with AI")
                    }

                    when (val gs = genState) {
                        is FlashcardGenState.Loading -> AiThinkingIndicator("Creating active-recall deck…")
                        is FlashcardGenState.Error -> AiErrorBanner(gs.message)
                        is FlashcardGenState.Success -> {
                            androidx.compose.runtime.LaunchedEffect(gs) {
                                onSaveAiCards(gs.subject, gs.cards)
                                aiViewModel.resetFlashcardGenState()
                                aiTopic = ""
                            }
                        }
                        FlashcardGenState.Idle -> {}
                    }
                }
            }
        }

        when (flashcardsState) {
            is UiState.Loading -> item { Text("Loading your flashcards…") }
            is UiState.Error -> item { AiErrorBanner(flashcardsState.message) }
            is UiState.Success -> {
                val cards = flashcardsState.data
                if (cards.isEmpty()) {
                    item {
                        EmptyPlaceholderCard(
                            icon = Icons.Outlined.Style,
                            title = "Your Deck Is Empty",
                            message = "Create a manual flashcard or enter any Bare Act topic above to generate a revision deck instantly."
                        )
                    }
                } else {
                    val safeIdx = deckIndex.coerceIn(0, cards.lastIndex)
                    val activeCard = cards[safeIdx]

                    // Active 3D flip revision card
                    item {
                        val rotation by animateFloatAsState(
                            targetValue = if (flipped) 180f else 0f,
                            animationSpec = tween(durationMillis = 320),
                            label = "card_flip"
                        )
                        EditorialCard(
                            onClick = { flipped = !flipped },
                            containerColor = if (rotation <= 90f) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.primary,
                            borderColor = AntiqueGold,
                            modifier = Modifier
                                .height(220.dp)
                                .graphicsLayer {
                                    rotationY = rotation
                                    cameraDistance = 12f * density
                                }
                                .testTag("active_flashcard")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        if (rotation > 90f) rotationY = 180f
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CitationBadge(
                                        label = "${activeCard.subject.uppercase()} • ${if (rotation <= 90f) "QUESTION" else "ANSWER"} (${safeIdx + 1}/${cards.size})"
                                    )
                                    Text(
                                        text = if (rotation <= 90f) activeCard.front else activeCard.back,
                                        style = if (rotation <= 90f) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge,
                                        color = if (rotation <= 90f) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = if (rotation <= 90f) "Tap card to reveal answer" else activeCard.citation,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (rotation <= 90f) MaterialTheme.colorScheme.onSurfaceVariant else AntiqueGold
                                    )
                                }
                            }
                        }
                    }

                    // Confidence Rating Buttons
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onReviewCard(activeCard.id, 0L)
                                    flipped = false
                                    deckIndex = (safeIdx + 1) % cards.size
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ObjectionCrimson),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("Again") }
                            Button(
                                onClick = {
                                    onReviewCard(activeCard.id, 1L)
                                    flipped = false
                                    deckIndex = (safeIdx + 1) % cards.size
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CautionAmber),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("Good") }
                            Button(
                                onClick = {
                                    onReviewCard(activeCard.id, 2L)
                                    flipped = false
                                    deckIndex = (safeIdx + 1) % cards.size
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = VerdictEmerald),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("Mastered") }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("All Cards (${cards.size})", style = MaterialTheme.typography.titleMedium)
                            OutlinedButton(
                                onClick = { onDownloadPdf(PdfExportGenerator.flashcardsPayload(cards)) },
                                modifier = Modifier.height(48.dp).testTag("download_flashcards_pdf")
                            ) {
                                Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Export PDF")
                            }
                        }
                    }

                    items(cards, key = { it.id }) { card ->
                        val masteryLabel = when (card.masteryLevel) {
                            2L -> "MASTERED"
                            1L -> "GOOD"
                            else -> "LEARNING"
                        }
                        EditorialCard(
                            onClick = {
                                deckIndex = cards.indexOfFirst { it.id == card.id }.coerceAtLeast(0)
                                flipped = false
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        CitationBadge(label = card.subject.uppercase())
                                        CitationBadge(label = masteryLabel)
                                    }
                                    Text(card.front, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "Reviewed ${card.reviewCount}×",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteCard(card.id) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Delete flashcard",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
