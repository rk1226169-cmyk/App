package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.UiState
import com.example.data.local.BareActEntity
import com.example.data.local.CurrentAffairEntity
import com.example.data.local.LectureEntity
import com.example.data.remote.BookmarkRecord
import com.example.data.remote.FlashcardRecord
import com.example.data.remote.NoteRecord
import com.example.data.remote.PlannerTaskRecord
import com.example.data.remote.TestAttemptRecord
import com.example.ui.components.CitationBadge
import com.example.ui.components.EditorialCard
import com.example.ui.components.NyayaAssetImage
import com.example.ui.components.OfflineBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.AntiqueGoldBright
import com.example.ui.theme.JudicialNavyDark
import com.example.ui.theme.VerdictEmerald

@Composable
fun HomeScreen(
    displayName: String,
    bareActs: List<BareActEntity>,
    currentAffairs: List<CurrentAffairEntity>,
    lectures: List<LectureEntity>,
    tasksState: UiState<List<PlannerTaskRecord>>,
    attemptsState: UiState<List<TestAttemptRecord>>,
    notesState: UiState<List<NoteRecord>>,
    flashcardsState: UiState<List<FlashcardRecord>>,
    bookmarksState: UiState<List<BookmarkRecord>>,
    onOpenLibrary: (String?) -> Unit,
    onOpenLectures: (String) -> Unit,
    onOpenAiTool: (Int) -> Unit,
    onOpenPracticeTab: (Int) -> Unit,
    onOpenPlannerTab: (Int) -> Unit,
    onToggleAffairBookmark: (CurrentAffairEntity, Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    val tasks = (tasksState as? UiState.Success)?.data.orEmpty()
    val completedTasks = tasks.count { it.completed }
    val attempts = (attemptsState as? UiState.Success)?.data.orEmpty()
    val avgAccuracy = if (attempts.isEmpty()) 0 else attempts.map { it.accuracyPercent }.average().toInt()
    val notesCount = (notesState as? UiState.Success)?.data?.size ?: 0
    val cardsCount = (flashcardsState as? UiState.Success)?.data?.size ?: 0
    val bookmarkedAffairIds = (bookmarksState as? UiState.Success)?.data
        ?.filter { it.targetType == "affair" }
        ?.map { it.targetId }
        ?.toSet()
        .orEmpty()

    val firstName = displayName.substringBefore(" ").ifBlank { "Counsel" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Greeting Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CHAMBERS OF $firstName".uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Nyaya Prep",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Logout,
                        contentDescription = stringResource(R.string.sign_out),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onOpenLibrary(null) }
                    .testTag("home_hero_banner")
            ) {
                NyayaAssetImage(
                    drawableRes = R.drawable.img_hero_library,
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.10f),
                                    JudicialNavyDark.copy(alpha = 0.90f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OfflineBadge()
                        CitationBadge(
                            label = "BNS • BNSS • BSA • CONST.",
                            containerColor = AntiqueGold.copy(alpha = 0.92f),
                            contentColor = Color.White
                        )
                    }
                    Text(
                        text = "Seamless Judiciary Prep",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = "${bareActs.size} core Bare Acts bundled offline • AI Teacher & PYQs ready",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // KPI Readiness Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiTile(
                    label = "ACCURACY",
                    value = if (attempts.isEmpty()) "—" else "$avgAccuracy%",
                    caption = "${attempts.size} tests",
                    accentColor = VerdictEmerald,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenPracticeTab(1) }
                )
                KpiTile(
                    label = "PLANNER",
                    value = "$completedTasks/${tasks.size}",
                    caption = "tasks done",
                    accentColor = AntiqueGold,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenPlannerTab(0) }
                )
                KpiTile(
                    label = "REVISION",
                    value = "${notesCount + cardsCount}",
                    caption = "notes & cards",
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenPracticeTab(2) }
                )
            }
        }

        // AI Command Suite Grid
        item {
            SectionHeader(
                title = "AI Study Suite",
                subtitle = "Voice, photo & section-wise legal tutors"
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickToolCard(
                    title = "AI Teacher",
                    subtitle = "Section-wise + Speak",
                    icon = Icons.Outlined.AutoAwesome,
                    onClick = { onOpenAiTool(0) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_ai_teacher_card")
                )
                QuickToolCard(
                    title = "Problem Solver",
                    subtitle = "Upload photo / mic",
                    icon = Icons.Outlined.CameraAlt,
                    onClick = { onOpenAiTool(1) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_problem_solver_card")
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickToolCard(
                    title = "Notes Bot",
                    subtitle = "High-yield outlines",
                    icon = Icons.Outlined.EditNote,
                    onClick = { onOpenAiTool(2) },
                    modifier = Modifier.weight(1f)
                )
                QuickToolCard(
                    title = "Mock Builder",
                    subtitle = "AI Prelims MCQs",
                    icon = Icons.Outlined.Quiz,
                    onClick = { onOpenPracticeTab(0) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Bare Acts Quick Shelf
        item {
            SectionHeader(
                title = "Bare Acts (Offline)",
                subtitle = "Read statutory text & ask AI Teacher",
                actionLabel = "View all",
                onAction = { onOpenLibrary(null) }
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(bareActs.take(6), key = { it.id }) { act ->
                    Surface(
                        onClick = { onOpenLibrary(act.id) },
                        shape = RoundedCornerShape(16.dp),
                        color = Color(act.accentHex),
                        modifier = Modifier.width(156.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MenuBook,
                                    contentDescription = null,
                                    tint = AntiqueGoldBright,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = act.year,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }
                            Text(
                                text = act.shortTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = act.oldEquivalent,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Daily Current Affairs Highlight
        item {
            SectionHeader(
                title = "Daily Current Affairs",
                subtitle = "Judgments, amendments & legal GK",
                actionLabel = "Archive",
                onAction = { onOpenPlannerTab(2) }
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                currentAffairs.take(2).forEach { affair ->
                    val saved = affair.id in bookmarkedAffairIds
                    EditorialCard(onClick = { onOpenPlannerTab(2) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    CitationBadge(label = affair.category.uppercase())
                                    Text(
                                        text = affair.dateLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { onToggleAffairBookmark(affair, saved) }
                                ) {
                                    Icon(
                                        imageVector = if (saved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = if (saved) "Remove bookmark" else "Bookmark update",
                                        tint = if (saved) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = affair.headline,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = affair.keyTakeaway,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Video Lectures Featured Card
        item {
            val featured = lectures.firstOrNull()
            if (featured != null) {
                SectionHeader(
                    title = "Featured Lecture",
                    subtitle = "Audio-narrated offline masterclasses",
                    actionLabel = "All lectures",
                    onAction = { onOpenLectures(featured.id) }
                )
                Spacer(Modifier.height(8.dp))
                EditorialCard(
                    onClick = { onOpenLectures(featured.id) },
                    contentPadding = 0.dp
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 7.5f)
                        ) {
                            NyayaAssetImage(
                                drawableRes = R.drawable.img_lecture_banner,
                                contentDescription = stringResource(R.string.cd_lecture_banner),
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.32f))
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.92f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PlayCircle,
                                    contentDescription = "Play lecture",
                                    tint = JudicialNavyDark,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            CitationBadge(
                                label = featured.durationLabel.uppercase(),
                                containerColor = JudicialNavyDark.copy(alpha = 0.85f),
                                contentColor = Color.White,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(10.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = featured.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${featured.instructor} • ${featured.subject}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Daily Progress Banner
        if (tasks.isNotEmpty()) {
            item {
                val progress = completedTasks.toFloat() / tasks.size.toFloat()
                EditorialCard(
                    onClick = { onOpenPlannerTab(0) },
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = VerdictEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Study Plan Progress",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = VerdictEmerald
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = VerdictEmerald,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun KpiTile(
    label: String,
    value: String,
    caption: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    EditorialCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = 12.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = accentColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickToolCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    EditorialCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = 14.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
