package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.VoiceAssistantController
import com.example.data.local.ActSectionEntity
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiThinkingIndicator
import com.example.ui.components.CitationBadge
import com.example.ui.components.EditorialCard
import com.example.ui.components.EmptyPlaceholderCard
import com.example.ui.components.NyayaAssetImage
import com.example.ui.components.RichLegalText
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ObjectionCrimson
import com.example.ui.viewmodel.AiStreamState
import com.example.ui.viewmodel.NyayaAiViewModel

private fun decodeScaledBitmap(context: android.content.Context, uri: Uri, maxDim: Int = 1024): Bitmap? {
    return try {
        val original = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, _, _ ->
                decoder.isMutableRequired = false
            }
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
        val ratio = minOf(maxDim.toFloat() / original.width, maxDim.toFloat() / original.height, 1f)
        if (ratio < 1f) {
            Bitmap.createScaledBitmap(
                original,
                (original.width * ratio).toInt().coerceAtLeast(1),
                (original.height * ratio).toInt().coerceAtLeast(1),
                true
            )
        } else {
            original
        }
    } catch (_: Exception) {
        null
    }
}

@Composable
fun AiBenchScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    sections: List<ActSectionEntity>,
    aiViewModel: NyayaAiViewModel,
    voiceController: VoiceAssistantController,
    onSaveNote: (title: String, subject: String, content: String, citation: String, source: String) -> Unit
) {
    val context = LocalContext.current
    val isSpeaking by voiceController.isSpeaking.collectAsStateWithLifecycle()
    val speakingId by voiceController.speakingId.collectAsStateWithLifecycle()
    val isListening by voiceController.isListening.collectAsStateWithLifecycle()
    val voiceError by voiceController.voiceError.collectAsStateWithLifecycle()

    var pendingVoiceAction by remember { mutableStateOf<((String) -> Unit)?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingVoiceAction?.let { callback ->
                voiceController.startListening(callback)
            }
        }
        pendingVoiceAction = null
    }

    fun launchVoiceInput(onResult: (String) -> Unit) {
        if (isListening) {
            voiceController.stopListening()
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            voiceController.startListening(onResult)
        } else {
            pendingVoiceAction = onResult
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val tabs = listOf("AI Teacher", "Problem Solver", "Notes Bot")

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NyayaAssetImage(
                    drawableRes = R.drawable.img_ai_tutor_avatar,
                    contentDescription = stringResource(R.string.cd_ai_avatar),
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI Bench",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Justice Nyaya • Voice, photo & notes assistants",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                tabs.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = selectedTab == index,
                        onClick = { onSelectTab(index) },
                        shape = SegmentedButtonDefaults.itemShape(index, tabs.size),
                        modifier = Modifier.testTag("ai_tab_$index")
                    ) {
                        Text(label, maxLines = 1)
                    }
                }
            }

            if (!voiceError.isNullOrBlank()) {
                AiErrorBanner(message = voiceError!!)
            }
        }

        when (selectedTab) {
            0 -> AiTeacherPane(
                sections = sections,
                aiViewModel = aiViewModel,
                isSpeaking = isSpeaking,
                speakingId = speakingId,
                isListening = isListening,
                onSpeak = { id, text -> voiceController.speak(text, id) },
                onMic = { cb -> launchVoiceInput(cb) },
                onSaveNote = onSaveNote
            )
            1 -> ProblemSolverPane(
                aiViewModel = aiViewModel,
                isSpeaking = isSpeaking,
                speakingId = speakingId,
                isListening = isListening,
                onSpeak = { id, text -> voiceController.speak(text, id) },
                onMic = { cb -> launchVoiceInput(cb) },
                onSaveNote = onSaveNote
            )
            else -> NotesBotPane(
                aiViewModel = aiViewModel,
                isSpeaking = isSpeaking,
                speakingId = speakingId,
                onSpeak = { id, text -> voiceController.speak(text, id) },
                onSaveNote = onSaveNote
            )
        }
    }
}

@Composable
private fun AiTeacherPane(
    sections: List<ActSectionEntity>,
    aiViewModel: NyayaAiViewModel,
    isSpeaking: Boolean,
    speakingId: String?,
    isListening: Boolean,
    onSpeak: (String, String) -> Unit,
    onMic: ((String) -> Unit) -> Unit,
    onSaveNote: (String, String, String, String, String) -> Unit
) {
    val messages by aiViewModel.teacherMessages.collectAsStateWithLifecycle()
    val state by aiViewModel.teacherState.collectAsStateWithLifecycle()
    val selectedContext by aiViewModel.selectedTeacherContext.collectAsStateWithLifecycle()
    var input by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "PICK A SECTION TO TEACH",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(sections.take(10), key = { it.id }) { sec ->
                        val label = "${sec.actId.uppercase()} • ${sec.numberLabel}"
                        FilterChip(
                            selected = selectedContext == label,
                            onClick = {
                                aiViewModel.setTeacherContext(label)
                                aiViewModel.askTeacher(
                                    "Teach me ${sec.numberLabel}: ${sec.title} step-by-step with ingredients, cases, illustration, and exam traps.",
                                    label
                                )
                            },
                            label = { Text(label, maxLines = 1) }
                        )
                    }
                }
            }

            if (messages.isEmpty()) {
                item {
                    EmptyPlaceholderCard(
                        icon = Icons.Outlined.AutoAwesome,
                        title = "Section-Wise AI Teacher",
                        message = "Tap any Bare Act section above, speak a question with the microphone, or type your doubt below."
                    )
                }
            }

            items(messages, key = { it.id }) { msg ->
                if (msg.fromUser) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp),
                            modifier = Modifier.fillMaxWidth(0.84f)
                        ) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                } else {
                    EditorialCard(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CitationBadge(label = "JUSTICE NYAYA • $selectedContext")
                                Row {
                                    val active = isSpeaking && speakingId == msg.id
                                    IconButton(onClick = { onSpeak(msg.id, msg.text) }) {
                                        Icon(
                                            imageVector = if (active) Icons.Rounded.StopCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = if (active) "Stop reading" else "Speak lesson aloud",
                                            tint = if (active) ObjectionCrimson else AntiqueGold
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            onSaveNote(
                                                "Lesson: $selectedContext",
                                                selectedContext.substringBefore(" •"),
                                                msg.text,
                                                selectedContext,
                                                "ai_teacher"
                                            )
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.BookmarkAdd,
                                            contentDescription = "Save lesson to My Notes",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                            RichLegalText(raw = msg.text)
                        }
                    }
                }
            }

            if (state is AiStreamState.Loading) {
                item { AiThinkingIndicator("Preparing section-wise lecture…") }
            }
            if (state is AiStreamState.Error) {
                item { AiErrorBanner((state as AiStreamState.Error).message) }
            }

            if (messages.isNotEmpty()) {
                item {
                    OutlinedButton(
                        onClick = { aiViewModel.clearTeacherChat() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Clear conversation")
                    }
                }
            }
        }

        // Composer with Microphone + Send
        Surface(
            tonalElevation = 2.dp,
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = {
                        onMic { transcript ->
                            input = transcript
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isListening) ObjectionCrimson.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.secondaryContainer
                        )
                        .testTag("teacher_mic_button")
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Outlined.Stop else Icons.Outlined.Mic,
                        contentDescription = if (isListening) "Stop listening" else "Speak question",
                        tint = if (isListening) ObjectionCrimson else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = {
                        Text(if (isListening) "Listening…" else "Ask about any section or case…")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("teacher_input"),
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp)
                )
                IconButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            aiViewModel.askTeacher(input, selectedContext)
                            input = ""
                        }
                    },
                    enabled = input.isNotBlank() && state !is AiStreamState.Loading,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .testTag("teacher_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send question",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun ProblemSolverPane(
    aiViewModel: NyayaAiViewModel,
    isSpeaking: Boolean,
    speakingId: String?,
    isListening: Boolean,
    onSpeak: (String, String) -> Unit,
    onMic: ((String) -> Unit) -> Unit,
    onSaveNote: (String, String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    val solverState by aiViewModel.solverState.collectAsStateWithLifecycle()
    var questionText by remember { mutableStateOf("") }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Zero-permission Android Photo Picker per Play Policy
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedBitmap = decodeScaledBitmap(context, uri)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "IRAC Problem Solver",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Upload a photo of any MCQ, past paper, or hypothetical case problem, or ask with your microphone.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (selectedBitmap != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(14.dp))
                        ) {
                            Image(
                                bitmap = selectedBitmap!!.asImageBitmap(),
                                contentDescription = "Uploaded legal question",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                onClick = { selectedBitmap = null },
                                shape = CircleShape,
                                color = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Remove image",
                                    tint = androidx.compose.ui.graphics.Color.White,
                                    modifier = Modifier.padding(10.dp).size(18.dp)
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("solver_upload_photo_button")
                        ) {
                            Icon(Icons.Outlined.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Upload Photo")
                        }
                        OutlinedButton(
                            onClick = {
                                onMic { transcript ->
                                    questionText = if (questionText.isBlank()) transcript else "$questionText $transcript"
                                }
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isListening) ObjectionCrimson else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("solver_mic_button")
                        ) {
                            Icon(
                                imageVector = if (isListening) Icons.Outlined.Stop else Icons.Outlined.Mic,
                                contentDescription = null,
                                tint = if (isListening) ObjectionCrimson else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (isListening) "Listening…" else "Use Mic")
                        }
                    }

                    OutlinedTextField(
                        value = questionText,
                        onValueChange = { questionText = it },
                        label = { Text("Legal question or fact pattern") },
                        placeholder = { Text("e.g., A hits B with a stick intending injury…") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("solver_question_input"),
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(14.dp)
                    )

                    Button(
                        onClick = { aiViewModel.solveProblem(questionText, selectedBitmap) },
                        enabled = solverState !is AiStreamState.Loading && (questionText.isNotBlank() || selectedBitmap != null),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("solver_submit_button")
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Solve with IRAC Analysis")
                    }
                }
            }
        }

        when (val s = solverState) {
            is AiStreamState.Loading -> item { AiThinkingIndicator("Analyzing facts & statutes…") }
            is AiStreamState.Error -> item { AiErrorBanner(s.message) }
            is AiStreamState.Streaming, is AiStreamState.Success -> {
                val text = if (s is AiStreamState.Streaming) s.text else (s as AiStreamState.Success).text
                item {
                    EditorialCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CitationBadge(label = "IRAC SOLUTION")
                                Row {
                                    val active = isSpeaking && speakingId == "solver_out"
                                    IconButton(onClick = { onSpeak("solver_out", text) }) {
                                        Icon(
                                            imageVector = if (active) Icons.Rounded.StopCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = if (active) "Stop reading" else "Read aloud",
                                            tint = if (active) ObjectionCrimson else AntiqueGold
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            onSaveNote(
                                                questionText.take(60).ifBlank { "Solved Legal Problem" },
                                                "Problem Analysis",
                                                text,
                                                "IRAC Bot",
                                                "ai_solver"
                                            )
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.BookmarkAdd,
                                            contentDescription = "Save solution to My Notes",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                            RichLegalText(raw = text)
                        }
                    }
                }
            }
            AiStreamState.Idle -> {}
        }
    }
}

@Composable
private fun NotesBotPane(
    aiViewModel: NyayaAiViewModel,
    isSpeaking: Boolean,
    speakingId: String?,
    onSpeak: (String, String) -> Unit,
    onSaveNote: (String, String, String, String, String) -> Unit
) {
    val notesState by aiViewModel.notesBotState.collectAsStateWithLifecycle()
    var topic by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Constitutional") }
    var style by remember { mutableStateOf("Concise Exam") }

    val subjects = listOf("Constitutional", "BNS / IPC", "BNSS / CrPC", "BSA / Evidence", "CPC", "Contract")
    val styles = listOf("Concise Exam", "Mains Framework", "One-Liner Prelims")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Notes Making Bot", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Transform any topic or bare act section into structured revision notes and save them straight to My Notes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(subjects) { item ->
                            FilterChip(
                                selected = subject == item,
                                onClick = { subject = item },
                                label = { Text(item) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = topic,
                        onValueChange = { topic = it },
                        label = { Text("Topic or Section") },
                        placeholder = { Text("e.g., Dying Declaration (BSA Sec. 26)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("notes_bot_topic_input"),
                        shape = RoundedCornerShape(14.dp)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(styles) { item ->
                            FilterChip(
                                selected = style == item,
                                onClick = { style = item },
                                label = { Text(item) }
                            )
                        }
                    }
                    Button(
                        onClick = { aiViewModel.generateNotes(topic, subject, style) },
                        enabled = notesState !is AiStreamState.Loading && topic.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("notes_bot_generate_button")
                    ) {
                        Icon(Icons.Outlined.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Generate Revision Notes")
                    }
                }
            }
        }

        when (val s = notesState) {
            is AiStreamState.Loading -> item { AiThinkingIndicator("Drafting structured notes…") }
            is AiStreamState.Error -> item { AiErrorBanner(s.message) }
            is AiStreamState.Streaming, is AiStreamState.Success -> {
                val text = if (s is AiStreamState.Streaming) s.text else (s as AiStreamState.Success).text
                item {
                    EditorialCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CitationBadge(label = "$subject • $style".uppercase())
                                val active = isSpeaking && speakingId == "notes_out"
                                IconButton(onClick = { onSpeak("notes_out", text) }) {
                                    Icon(
                                        imageVector = if (active) Icons.Rounded.StopCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = if (active) "Stop reading" else "Read notes aloud",
                                        tint = if (active) ObjectionCrimson else AntiqueGold
                                    )
                                }
                            }
                            RichLegalText(raw = text)
                            Button(
                                onClick = {
                                    onSaveNote(
                                        topic.ifBlank { "$subject Revision Note" },
                                        subject,
                                        text,
                                        subject,
                                        "ai_notes"
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("notes_bot_save_button")
                            ) {
                                Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Save to My Notes")
                            }
                        }
                    }
                }
            }
            AiStreamState.Idle -> {}
        }
    }
}
