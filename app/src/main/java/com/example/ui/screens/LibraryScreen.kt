package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.PdfExportGenerator
import com.example.core.PdfExportPayload
import com.example.core.UiState
import com.example.core.VoiceAssistantController
import com.example.data.local.ActSectionEntity
import com.example.data.local.BareActEntity
import com.example.data.local.LectureEntity
import com.example.data.local.StudyBookEntity
import com.example.data.remote.BookmarkRecord
import com.example.ui.components.CitationBadge
import com.example.ui.components.EditorialCard
import com.example.ui.components.EmptyPlaceholderCard
import com.example.ui.components.NyayaAssetImage
import com.example.ui.components.OfflineBadge
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.JudicialNavyDark
import com.example.ui.theme.ObjectionCrimson

@Composable
fun LibraryScreen(
    bareActs: List<BareActEntity>,
    allSections: List<ActSectionEntity>,
    books: List<StudyBookEntity>,
    lectures: List<LectureEntity>,
    bookmarksState: UiState<List<BookmarkRecord>>,
    initialTab: Int,
    initialActId: String?,
    initialLectureId: String?,
    voiceController: VoiceAssistantController,
    onAskTeacherForSection: (ActSectionEntity) -> Unit,
    onSaveNote: (title: String, subject: String, content: String, citation: String, source: String) -> Unit,
    onAddFlashcard: (subject: String, front: String, back: String, citation: String) -> Unit,
    onToggleSectionBookmark: (ActSectionEntity, Boolean) -> Unit,
    onDownloadPdf: (PdfExportPayload) -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var activeActId by remember(initialActId) { mutableStateOf(initialActId) }
    var activeLectureId by remember(initialLectureId) { mutableStateOf(initialLectureId) }
    var searchQuery by remember { mutableStateOf("") }

    val isSpeaking by voiceController.isSpeaking.collectAsStateWithLifecycle()
    val speakingId by voiceController.speakingId.collectAsStateWithLifecycle()

    val bookmarkedSectionIds = (bookmarksState as? UiState.Success)?.data
        ?.filter { it.targetType == "section" }
        ?.map { it.targetId }
        ?.toSet()
        .orEmpty()

    val activeAct = bareActs.firstOrNull { it.id == activeActId }
    val activeLecture = lectures.firstOrNull { it.id == activeLectureId }

    // Detail view for a selected Bare Act
    if (activeAct != null) {
        BackHandler { activeActId = null }
        val actSections = remember(activeAct.id, allSections, searchQuery) {
            allSections
                .filter { it.actId == activeAct.id }
                .filter {
                    searchQuery.isBlank() ||
                        it.title.contains(searchQuery, ignoreCase = true) ||
                        it.numberLabel.contains(searchQuery, ignoreCase = true) ||
                        it.bareText.contains(searchQuery, ignoreCase = true) ||
                        it.landmarkCases.contains(searchQuery, ignoreCase = true)
                }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(activeAct.accentHex))
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { activeActId = null }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Bare Acts",
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeAct.fullTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${activeAct.oldEquivalent} • ${activeAct.totalSectionsLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OfflineBadge(modifier = Modifier.padding(end = 2.dp))
                IconButton(
                    onClick = {
                        val allActSections = allSections.filter { it.actId == activeAct.id }
                        onDownloadPdf(PdfExportGenerator.bareActPayload(activeAct, allActSections))
                    },
                    modifier = Modifier.testTag("download_act_pdf_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Download,
                        contentDescription = "Download Bare Act PDF",
                        tint = Color.White
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                placeholder = { Text("Search section, keyword, or case…") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (actSections.isEmpty()) {
                    item {
                        EmptyPlaceholderCard(
                            icon = Icons.Outlined.MenuBook,
                            title = "No matching sections",
                            message = "Try another keyword or clear your search filter."
                        )
                    }
                }
                items(actSections, key = { it.id }) { sec ->
                    val saved = sec.id in bookmarkedSectionIds
                    val readingAloud = isSpeaking && speakingId == sec.id
                    EditorialCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                CitationBadge(label = sec.numberLabel.uppercase())
                                Row {
                                    IconButton(
                                        onClick = {
                                            voiceController.speak(
                                                "${sec.numberLabel}. ${sec.title}. ${sec.bareText}. Explanation: ${sec.explanation}",
                                                sec.id
                                            )
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (readingAloud) Icons.Rounded.StopCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = if (readingAloud) "Stop reading" else "Read section aloud",
                                            tint = if (readingAloud) ObjectionCrimson else AntiqueGold
                                        )
                                    }
                                    IconButton(onClick = { onToggleSectionBookmark(sec, saved) }) {
                                        Icon(
                                            imageVector = if (saved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                            contentDescription = if (saved) "Remove bookmark" else "Bookmark section",
                                            tint = if (saved) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Text(
                                text = sec.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = sec.bareText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            Text(
                                text = sec.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text(
                                text = "Landmark Cases: ${sec.landmarkCases}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Exam Tip: ${sec.examTip}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Spacer(Modifier.height(2.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onAskTeacherForSection(sec) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("teach_section_${sec.id}")
                                ) {
                                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("AI Teacher", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = {
                                        onAddFlashcard(
                                            activeAct.shortTitle,
                                            "${sec.numberLabel}: ${sec.title} — state rule & key case.",
                                            "${sec.explanation}\nCases: ${sec.landmarkCases}",
                                            sec.numberLabel
                                        )
                                    },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Outlined.Style, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Card", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = {
                                        onSaveNote(
                                            "${activeAct.shortTitle} ${sec.numberLabel}: ${sec.title}",
                                            activeAct.shortTitle,
                                            "${sec.bareText}\n\nExplanation:\n${sec.explanation}\n\nCases: ${sec.landmarkCases}\n\nTip: ${sec.examTip}",
                                            sec.numberLabel,
                                            "manual"
                                        )
                                    },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Outlined.BookmarkAdd, contentDescription = "Save as note", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
        return
    }

    // Detail view for an offline Audio/Video Lecture
    if (activeLecture != null) {
        BackHandler {
            voiceController.stopSpeaking()
            activeLectureId = null
        }
        val chapters = remember(activeLecture.id) {
            activeLecture.chaptersDelimited.split(";;").mapNotNull { entry ->
                val parts = entry.split("|")
                if (parts.size == 2) parts[0] to parts[1] else null
            }
        }
        val playing = isSpeaking && speakingId == activeLecture.id

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                ) {
                    NyayaAssetImage(
                        drawableRes = R.drawable.img_lecture_banner,
                        contentDescription = stringResource(R.string.cd_lecture_banner),
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.42f))
                    )
                    IconButton(
                        onClick = {
                            voiceController.stopSpeaking()
                            activeLectureId = null
                        },
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to lectures",
                            tint = Color.White
                        )
                    }
                    Surface(
                        onClick = { voiceController.speak(activeLecture.transcript, activeLecture.id) },
                        shape = CircleShape,
                        color = AntiqueGold,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (playing) Icons.Rounded.StopCircle else Icons.Outlined.PlayCircle,
                                contentDescription = if (playing) "Stop lecture narration" else "Play lecture narration",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    CitationBadge(
                        label = if (playing) "NARRATING OFFLINE" else "${activeLecture.durationLabel.uppercase()} • AUDIO LECTURE",
                        containerColor = JudicialNavyDark.copy(alpha = 0.88f),
                        contentColor = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CitationBadge(label = activeLecture.subject.uppercase())
                        OfflineBadge()
                    }
                    Text(activeLecture.title, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "${activeLecture.instructor} • ${activeLecture.level}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(activeLecture.description, style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { voiceController.speak(activeLecture.transcript, activeLecture.id) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = if (playing) Icons.Rounded.StopCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(if (playing) "Pause Narration" else "Listen Offline")
                        }
                        OutlinedButton(
                            onClick = { onDownloadPdf(PdfExportGenerator.lecturePayload(activeLecture)) },
                            modifier = Modifier.height(48.dp).testTag("download_lecture_pdf_button")
                        ) {
                            Icon(Icons.Outlined.Download, contentDescription = "Download lecture PDF", modifier = Modifier.size(18.dp))
                        }
                        OutlinedButton(
                            onClick = {
                                onSaveNote(
                                    activeLecture.title,
                                    activeLecture.subject,
                                    activeLecture.transcript,
                                    activeLecture.instructor,
                                    "manual"
                                )
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save Notes")
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Lecture Chapters", style = MaterialTheme.typography.titleMedium)
                    EditorialCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            chapters.forEach { (time, title) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CitationBadge(label = time)
                                    Text(title, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Full Study Transcript", style = MaterialTheme.typography.titleMedium)
                    EditorialCard {
                        Text(
                            text = activeLecture.transcript,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        return
    }

    // Main Library Screen with 3 tabs
    val tabs = listOf("Bare Acts", "Books", "Lectures")
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Constitutional", "Criminal", "Procedural", "Civil", "Commercial")

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Offline Library",
                    style = MaterialTheme.typography.headlineMedium
                )
                OfflineBadge()
            }
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                tabs.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        shape = SegmentedButtonDefaults.itemShape(idx, tabs.size),
                        modifier = Modifier.testTag("library_tab_$idx")
                    ) {
                        Text(label, maxLines = 1)
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> {
                val filteredActs = bareActs.filter {
                    selectedCategory == "All" || it.category.equals(selectedCategory, ignoreCase = true)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(categories) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat) }
                                )
                            }
                        }
                    }
                    items(filteredActs, key = { it.id }) { act ->
                        EditorialCard(
                            onClick = {
                                searchQuery = ""
                                activeActId = act.id
                            },
                            modifier = Modifier.testTag("bare_act_${act.id}")
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(act.accentHex)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.MenuBook,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CitationBadge(label = act.category.uppercase())
                                        Text(
                                            text = act.year,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = act.fullTitle,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "${act.oldEquivalent} • ${act.totalSectionsLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val actSecs = allSections.filter { it.actId == act.id }
                                        onDownloadPdf(PdfExportGenerator.bareActPayload(act, actSecs))
                                    },
                                    modifier = Modifier.testTag("download_card_${act.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Download,
                                        contentDescription = "Download ${act.shortTitle} PDF",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }

            1 -> {
                var expandedBookId by remember { mutableStateOf<String?>(null) }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(books, key = { it.id }) { book ->
                        val expanded = expandedBookId == book.id
                        EditorialCard(onClick = { expandedBookId = if (expanded) null else book.id }) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        CitationBadge(label = book.subject.uppercase())
                                        OfflineBadge()
                                    }
                                    Icon(
                                        imageVector = Icons.Outlined.AutoStories,
                                        contentDescription = null,
                                        tint = AntiqueGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(book.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${book.author} • ${book.edition} • ${book.readingMinutes} min read",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(book.summary, style = MaterialTheme.typography.bodyMedium)
                                AnimatedVisibility(visible = expanded) {
                                    Column(
                                        modifier = Modifier
                                            .padding(top = 8.dp)
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("KEY CHAPTERS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                        book.keyChapters.split("|").forEach { chapter ->
                                            Text("• $chapter", style = MaterialTheme.typography.bodySmall)
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = {
                                                    onSaveNote(
                                                        "Digest: ${book.title}",
                                                        book.subject,
                                                        "${book.summary}\n\nChapters:\n" + book.keyChapters.split("|").joinToString("\n- ", "- "),
                                                        book.author,
                                                        "manual"
                                                    )
                                                },
                                                modifier = Modifier.weight(1f).height(48.dp)
                                            ) {
                                                Text("Save to Notes", maxLines = 1)
                                            }
                                            Button(
                                                onClick = { onDownloadPdf(PdfExportGenerator.bookPayload(book)) },
                                                modifier = Modifier.weight(1f).height(48.dp).testTag("download_book_${book.id}")
                                            ) {
                                                Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("PDF", maxLines = 1)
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

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(lectures, key = { it.id }) { lec ->
                        EditorialCard(
                            onClick = { activeLectureId = lec.id },
                            contentPadding = 0.dp
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 7f)
                                ) {
                                    NyayaAssetImage(
                                        drawableRes = R.drawable.img_lecture_banner,
                                        contentDescription = lec.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.36f))
                                    )
                                    Icon(
                                        imageVector = Icons.Outlined.PlayCircle,
                                        contentDescription = "Open lecture",
                                        tint = Color.White,
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .size(44.dp)
                                    )
                                    CitationBadge(
                                        label = lec.durationLabel.uppercase(),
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
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        CitationBadge(label = lec.subject.uppercase())
                                        CitationBadge(label = lec.level.uppercase())
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(lec.title, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                text = lec.instructor,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onDownloadPdf(PdfExportGenerator.lecturePayload(lec)) }) {
                                            Icon(
                                                imageVector = Icons.Outlined.Download,
                                                contentDescription = "Download transcript PDF",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}
