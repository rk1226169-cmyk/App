package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.core.PdfExportGenerator
import com.example.core.PdfExportPayload
import com.example.core.UiState
import com.example.data.local.CurrentAffairEntity
import com.example.data.remote.BookmarkRecord
import com.example.data.remote.NoteRecord
import com.example.data.remote.PlannerTaskRecord
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.CitationBadge
import com.example.ui.components.EditorialCard
import com.example.ui.components.EmptyPlaceholderCard
import com.example.ui.components.OfflineBadge
import com.example.ui.components.RichLegalText
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.ObjectionCrimson
import com.example.ui.theme.VerdictEmerald

@Composable
fun PlannerScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    tasksState: UiState<List<PlannerTaskRecord>>,
    notesState: UiState<List<NoteRecord>>,
    currentAffairs: List<CurrentAffairEntity>,
    bookmarksState: UiState<List<BookmarkRecord>>,
    onAddTask: (title: String, subject: String, dueDateLabel: String, priority: String, targetMinutes: Long) -> Unit,
    onToggleTask: (PlannerTaskRecord) -> Unit,
    onDeleteTask: (String) -> Unit,
    onSaveNote: (title: String, subject: String, content: String, citation: String, source: String) -> Unit,
    onUpdateNote: (id: String, title: String, subject: String, content: String, citation: String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onToggleAffairBookmark: (CurrentAffairEntity, Boolean) -> Unit,
    onAskTeacher: (topic: String) -> Unit,
    onDownloadPdf: (PdfExportPayload) -> Unit
) {
    val tabs = listOf("Planner", "My Notes", "Affairs")

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Study Hub",
                style = MaterialTheme.typography.headlineMedium
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                tabs.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = selectedTab == idx,
                        onClick = { onSelectTab(idx) },
                        shape = SegmentedButtonDefaults.itemShape(idx, tabs.size),
                        modifier = Modifier.testTag("planner_tab_$idx")
                    ) {
                        Text(label, maxLines = 1)
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> StudyPlannerPane(
                tasksState = tasksState,
                onAddTask = onAddTask,
                onToggleTask = onToggleTask,
                onDeleteTask = onDeleteTask
            )
            1 -> MyNotesPane(
                notesState = notesState,
                onSaveNote = onSaveNote,
                onUpdateNote = onUpdateNote,
                onDeleteNote = onDeleteNote,
                onDownloadPdf = onDownloadPdf
            )
            else -> CurrentAffairsPane(
                currentAffairs = currentAffairs,
                bookmarksState = bookmarksState,
                onToggleAffairBookmark = onToggleAffairBookmark,
                onSaveNote = onSaveNote,
                onAskTeacher = onAskTeacher,
                onDownloadPdf = onDownloadPdf
            )
        }
    }
}

@Composable
private fun StudyPlannerPane(
    tasksState: UiState<List<PlannerTaskRecord>>,
    onAddTask: (String, String, String, String, Long) -> Unit,
    onToggleTask: (PlannerTaskRecord) -> Unit,
    onDeleteTask: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf("All") }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var subject by remember { mutableStateOf("Constitutional") }
        var due by remember { mutableStateOf("Today") }
        var priority by remember { mutableStateOf("High") }
        var mins by remember { mutableStateOf("60") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Study Target") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Study Goal") }, placeholder = { Text("e.g., Revise BNSS Arrest Rules") })
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = due, onValueChange = { due = it }, label = { Text("When") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = mins, onValueChange = { mins = it.filter(Char::isDigit) }, label = { Text("Minutes") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("High", "Medium", "Low").forEach { p ->
                            FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddTask(title, subject, due, priority, (mins.toLongOrNull() ?: 45L).coerceIn(5L, 600L))
                            showAddDialog = false
                        }
                    }
                ) { Text("Add Task") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }

    when (tasksState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Syncing planner…") }
        is UiState.Error -> Box(Modifier.padding(16.dp)) { AiErrorBanner(tasksState.message) }
        is UiState.Success -> {
            val allTasks = tasksState.data
            val done = allTasks.count { it.completed }
            val progress = if (allTasks.isEmpty()) 0f else done.toFloat() / allTasks.size.toFloat()
            val totalMinsLeft = allTasks.filter { !it.completed }.sumOf { it.targetMinutes }

            val visibleTasks = when (filter) {
                "Pending" -> allTasks.filter { !it.completed }
                "Done" -> allTasks.filter { it.completed }
                else -> allTasks
            }

            val trackColor = MaterialTheme.colorScheme.surfaceVariant
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    EditorialCard(containerColor = MaterialTheme.colorScheme.primary) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "STUDY SCHEDULE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AntiqueGold
                                )
                                Text(
                                    text = "$done of ${allTasks.size} Completed",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Text(
                                    text = "$totalMinsLeft mins remaining across active targets",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                )
                            }
                            Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawArc(
                                        color = trackColor.copy(alpha = 0.35f),
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = 10f, cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        color = AntiqueGold,
                                        startAngle = -90f,
                                        sweepAngle = progress * 360f,
                                        useCenter = false,
                                        style = Stroke(width = 10f, cap = StrokeCap.Round)
                                    )
                                }
                                Text(
                                    text = "${(progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("All", "Pending", "Done").forEach { f ->
                                FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f) })
                            }
                        }
                        Button(
                            onClick = { showAddDialog = true },
                            modifier = Modifier.height(48.dp).testTag("add_planner_task_button")
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add")
                        }
                    }
                }

                if (visibleTasks.isEmpty()) {
                    item {
                        EmptyPlaceholderCard(
                            icon = Icons.Outlined.CalendarToday,
                            title = "No Targets Listed",
                            message = "Add Bare Act revisions, mock test slots, or Mains answer-writing goals to stay exam-ready."
                        )
                    }
                }

                items(visibleTasks, key = { it.id }) { task ->
                    val priorityColor = when (task.priority) {
                        "High" -> ObjectionCrimson
                        "Medium" -> CautionAmber
                        else -> VerdictEmerald
                    }
                    EditorialCard(contentPadding = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = task.completed,
                                onCheckedChange = { onToggleTask(task) }
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    textDecoration = if (task.completed) TextDecoration.LineThrough else null,
                                    color = if (task.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    CitationBadge(label = task.subject.uppercase())
                                    Text(
                                        text = "${task.dueDateLabel} • ${task.targetMinutes}m • ${task.priority}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = priorityColor
                                    )
                                }
                            }
                            IconButton(onClick = { onDeleteTask(task.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Delete task",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun MyNotesPane(
    notesState: UiState<List<NoteRecord>>,
    onSaveNote: (String, String, String, String, String) -> Unit,
    onUpdateNote: (String, String, String, String, String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onDownloadPdf: (PdfExportPayload) -> Unit
) {
    var editingNote by remember { mutableStateOf<NoteRecord?>(null) }
    var showNewDialog by remember { mutableStateOf(false) }

    if (showNewDialog || editingNote != null) {
        val current = editingNote
        var title by remember(current) { mutableStateOf(current?.title.orEmpty()) }
        var subject by remember(current) { mutableStateOf(current?.subject ?: "Constitutional") }
        var citation by remember(current) { mutableStateOf(current?.citation.orEmpty()) }
        var content by remember(current) { mutableStateOf(current?.content.orEmpty()) }

        AlertDialog(
            onDismissRequest = {
                showNewDialog = false
                editingNote = null
            },
            title = { Text(if (current == null) "New Study Note" else "Edit Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true)
                    OutlinedTextField(value = citation, onValueChange = { citation = it }, label = { Text("Section / Case") }, singleLine = true)
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Note Content") }, minLines = 4, maxLines = 8)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && content.isNotBlank()) {
                            if (current == null) {
                                onSaveNote(title, subject, content, citation, "manual")
                            } else {
                                onUpdateNote(current.id, title, subject, content, citation)
                            }
                            showNewDialog = false
                            editingNote = null
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showNewDialog = false
                        editingNote = null
                    }
                ) { Text("Cancel") }
            }
        )
    }

    when (notesState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Syncing notes…") }
        is UiState.Error -> Box(Modifier.padding(16.dp)) { AiErrorBanner(notesState.message) }
        is UiState.Success -> {
            val notes = notesState.data
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Saved Notes (${notes.size})", style = MaterialTheme.typography.titleLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (notes.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = { onDownloadPdf(PdfExportGenerator.allNotesPayload(notes)) },
                                    modifier = Modifier.height(48.dp).testTag("download_all_notes_pdf")
                                ) {
                                    Icon(Icons.Outlined.Download, contentDescription = "Download all notes PDF", modifier = Modifier.size(16.dp))
                                }
                            }
                            Button(
                                onClick = { showNewDialog = true },
                                modifier = Modifier.height(48.dp).testTag("new_note_button")
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("New")
                            }
                        }
                    }
                }

                if (notes.isEmpty()) {
                    item {
                        EmptyPlaceholderCard(
                            icon = Icons.Outlined.EditNote,
                            title = "No Notes Saved Yet",
                            message = "Save notes from Bare Acts, Lectures, AI Teacher, or the Notes Making Bot — all synced offline and in the cloud."
                        )
                    }
                }

                items(notes, key = { it.id }) { note ->
                    val badge = when (note.source) {
                        "ai_notes" -> "NOTES BOT"
                        "ai_teacher" -> "AI TEACHER"
                        "ai_solver" -> "IRAC SOLVER"
                        else -> "MANUAL"
                    }
                    EditorialCard {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    CitationBadge(label = note.subject.uppercase())
                                    CitationBadge(label = badge)
                                }
                                Row {
                                    IconButton(onClick = { onDownloadPdf(PdfExportGenerator.notePayload(note)) }) {
                                        Icon(Icons.Outlined.Download, contentDescription = "Download note PDF", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { editingNote = note }) {
                                        Icon(Icons.Outlined.Edit, contentDescription = "Edit note", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { onDeleteNote(note.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete note", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            Text(note.title, style = MaterialTheme.typography.titleMedium)
                            if (note.citation.isNotBlank()) {
                                Text(note.citation, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            }
                            RichLegalText(raw = note.content.take(420) + if (note.content.length > 420) "…" else "")
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun CurrentAffairsPane(
    currentAffairs: List<CurrentAffairEntity>,
    bookmarksState: UiState<List<BookmarkRecord>>,
    onToggleAffairBookmark: (CurrentAffairEntity, Boolean) -> Unit,
    onSaveNote: (String, String, String, String, String) -> Unit,
    onAskTeacher: (String) -> Unit,
    onDownloadPdf: (PdfExportPayload) -> Unit
) {
    var category by remember { mutableStateOf("All") }
    val categories = listOf("All", "Supreme Court", "Legislation", "Appointments")
    val savedIds = (bookmarksState as? UiState.Success)?.data
        ?.filter { it.targetType == "affair" }
        ?.map { it.targetId }
        ?.toSet()
        .orEmpty()

    val filtered = currentAffairs.filter { category == "All" || it.category == category }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Judicial Current Affairs", style = MaterialTheme.typography.titleLarge)
                OfflineBadge()
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyPlaceholderCard(
                    icon = Icons.Outlined.Newspaper,
                    title = "No Updates in Category",
                    message = "Switch categories to read all offline legal briefings."
                )
            }
        }

        items(filtered, key = { it.id }) { affair ->
            val saved = affair.id in savedIds
            EditorialCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            CitationBadge(label = affair.category.uppercase())
                            Text(
                                text = "${affair.dateLabel} • ${affair.readMinutes} min",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onToggleAffairBookmark(affair, saved) }) {
                            Icon(
                                imageVector = if (saved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (saved) "Remove bookmark" else "Bookmark update",
                                tint = if (saved) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(affair.headline, style = MaterialTheme.typography.titleMedium)
                    Text(affair.summary, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = affair.keyTakeaway,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Related: ${affair.relatedProvisions}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onAskTeacher("Explain exam significance of: ${affair.headline} (${affair.relatedProvisions})") },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ask AI Teacher", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onDownloadPdf(PdfExportGenerator.affairPayload(affair)) },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Outlined.Download, contentDescription = "Download briefing PDF", modifier = Modifier.size(18.dp))
                        }
                        OutlinedButton(
                            onClick = {
                                onSaveNote(
                                    affair.headline,
                                    "Current Affairs",
                                    "${affair.summary}\n\n${affair.keyTakeaway}",
                                    affair.relatedProvisions,
                                    "manual"
                                )
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Outlined.BookmarkAdd, contentDescription = "Save to notes", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
