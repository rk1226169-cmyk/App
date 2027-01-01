package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.CitationBadge
import com.example.ui.components.EditorialCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ObjectionCrimson
import com.example.ui.theme.ObjectionCrimsonContainer
import com.example.ui.theme.VerdictEmerald
import com.example.ui.theme.VerdictEmeraldContainer
import com.example.ui.viewmodel.ActiveQuizSession
import kotlinx.coroutines.delay

@Composable
fun QuizRunnerOverlay(
    session: ActiveQuizSession,
    onComplete: (correctCount: Int, elapsedSeconds: Long) -> Unit,
    onExit: () -> Unit
) {
    BackHandler { onExit() }

    val answers = remember(session) { mutableStateMapOf<Int, Int>() }
    var currentIndex by remember(session) { mutableIntStateOf(0) }
    var submitted by remember(session) { mutableStateOf(false) }
    var elapsedSeconds by remember(session) { mutableIntStateOf(0) }
    val totalSecondsLimit = session.durationMinutes * 60

    LaunchedEffect(session, submitted) {
        while (!submitted && elapsedSeconds < totalSecondsLimit) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    val remaining = (totalSecondsLimit - elapsedSeconds).coerceAtLeast(0)
    val mins = remaining / 60
    val secs = remaining % 60

    if (submitted) {
        val correctCount = session.questions.indices.count { answers[it] == session.questions[it].correctIndex }
        val pct = (correctCount * 100) / session.questions.size.coerceAtLeast(1)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                EditorialCard(
                    containerColor = MaterialTheme.colorScheme.primary,
                    borderColor = MaterialTheme.colorScheme.primary
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = AntiqueGold,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "$pct% Accuracy",
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "$correctCount of ${session.questions.size} correct • ${elapsedSeconds}s spent",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        )
                        Button(
                            onClick = onExit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .height(48.dp)
                                .testTag("quiz_done_button")
                        ) {
                            Text("Back to Practice & Analytics")
                        }
                    }
                }
            }

            item {
                Text("Answer Key & Explanations", style = MaterialTheme.typography.titleLarge)
            }

            itemsIndexed(session.questions) { idx, q ->
                val userChoice = answers[idx]
                val isCorrect = userChoice == q.correctIndex
                EditorialCard(
                    borderColor = if (isCorrect) VerdictEmerald else ObjectionCrimson
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CitationBadge(label = "Q${idx + 1} • ${q.citation}")
                            Text(
                                text = if (isCorrect) "CORRECT" else "REVIEW",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isCorrect) VerdictEmerald else ObjectionCrimson,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(q.prompt, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Correct: ${q.options[q.correctIndex]}",
                            style = MaterialTheme.typography.bodySmall,
                            color = VerdictEmerald,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (userChoice != null && !isCorrect) {
                            Text(
                                text = "Your Answer: ${q.options[userChoice]}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ObjectionCrimson
                            )
                        }
                        Text(
                            text = q.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        return
    }

    val currentQuestion = session.questions[currentIndex]
    val progress = (currentIndex + 1).toFloat() / session.questions.size.toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onExit) {
                Icon(Icons.Outlined.Close, contentDescription = "Close quiz")
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1
                )
                Text(
                    text = "Question ${currentIndex + 1} of ${session.questions.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                color = if (remaining < 60) ObjectionCrimsonContainer else MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Timer,
                        contentDescription = null,
                        tint = if (remaining < 60) ObjectionCrimson else MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "%02d:%02d".format(mins, secs),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (remaining < 60) ObjectionCrimson else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp),
            color = AntiqueGold
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CitationBadge(label = "${currentQuestion.subject.uppercase()} • ${currentQuestion.citation}")
                Spacer(Modifier.height(10.dp))
                Text(
                    text = currentQuestion.prompt,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            itemsIndexed(currentQuestion.options) { optIdx, text ->
                val selected = answers[currentIndex] == optIdx
                Surface(
                    onClick = { answers[currentIndex] = optIdx },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = listOf("A", "B", "C", "D").getOrElse(optIdx) { "?" },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Bottom Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { if (currentIndex > 0) currentIndex-- },
                enabled = currentIndex > 0,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text("Previous")
            }
            if (currentIndex < session.questions.lastIndex) {
                Button(
                    onClick = { currentIndex++ },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text("Next Question")
                }
            } else {
                Button(
                    onClick = {
                        val correctCount = session.questions.indices.count {
                            answers[it] == session.questions[it].correctIndex
                        }
                        submitted = true
                        onComplete(correctCount, elapsedSeconds.toLong())
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("quiz_submit_button")
                ) {
                    Text("Submit Test")
                }
            }
        }
    }
}
