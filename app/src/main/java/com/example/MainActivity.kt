package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.performGoogleSignOut
import com.example.core.PdfExportGenerator
import com.example.core.VoiceAssistantController
import com.example.core.configureAppCheck
import com.example.core.rememberPdfDownloader
import kotlinx.coroutines.launch
import com.example.data.local.NyayaDatabase
import com.example.data.local.OfflineLibraryRepository
import com.example.data.remote.NyayaCloudRepository
import com.example.ui.screens.AiBenchScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PlannerScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.QuizRunnerOverlay
import com.example.ui.theme.NyayaPrepTheme
import com.example.ui.viewmodel.NyayaAiViewModel
import com.example.ui.viewmodel.NyayaDataViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // MUST run before setContent, ViewModels, or any Firebase operations.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            NyayaPrepTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NyayaRootApp()
                }
            }
        }
    }
}

private data class NavDestination(
    val index: Int,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val NAV_DESTINATIONS = listOf(
    NavDestination(0, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination(1, R.string.nav_library, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_library"),
    NavDestination(2, R.string.nav_ai, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai"),
    NavDestination(3, R.string.nav_practice, Icons.Rounded.Quiz, Icons.Outlined.Quiz, "nav_practice"),
    NavDestination(4, R.string.nav_planner, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_planner")
)

@Composable
private fun NyayaRootApp(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            NyayaAuthenticatedWorkspace(user = user)
        }
    }
}

@Composable
private fun NyayaAuthenticatedWorkspace(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val voiceController = remember(context) { VoiceAssistantController(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    DisposableEffect(voiceController) {
        onDispose { voiceController.release() }
    }

    val dataViewModel: NyayaDataViewModel = viewModel(
        key = "data_${user.uid}",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val firestore = FirebaseFirestore.getInstance(databaseId)
                val roomDb = NyayaDatabase.getInstance(app)
                NyayaDataViewModel(
                    offlineRepo = OfflineLibraryRepository(roomDb.nyayaDao()),
                    cloudRepo = NyayaCloudRepository(firestore),
                    currentUserId = user.uid
                )
            }
        }
    )

    val aiViewModel: NyayaAiViewModel = viewModel(
        key = "ai_${user.uid}",
        factory = viewModelFactory {
            initializer { NyayaAiViewModel() }
        }
    )

    // Collected states
    val bareActs by dataViewModel.bareActs.collectAsStateWithLifecycle()
    val allSections by dataViewModel.allSections.collectAsStateWithLifecycle()
    val books by dataViewModel.studyBooks.collectAsStateWithLifecycle()
    val pyqPapers by dataViewModel.pyqPapers.collectAsStateWithLifecycle()
    val currentAffairs by dataViewModel.currentAffairs.collectAsStateWithLifecycle()
    val lectures by dataViewModel.lectures.collectAsStateWithLifecycle()

    val notesState by dataViewModel.notesState.collectAsStateWithLifecycle()
    val flashcardsState by dataViewModel.flashcardsState.collectAsStateWithLifecycle()
    val tasksState by dataViewModel.tasksState.collectAsStateWithLifecycle()
    val attemptsState by dataViewModel.testAttemptsState.collectAsStateWithLifecycle()
    val bookmarksState by dataViewModel.bookmarksState.collectAsStateWithLifecycle()

    val activeQuiz by dataViewModel.activeQuiz.collectAsStateWithLifecycle()
    val statusMessage by dataViewModel.statusMessage.collectAsStateWithLifecycle()
    val downloadPdf = rememberPdfDownloader { msg -> dataViewModel.showStatus(msg) }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            dataViewModel.clearStatusMessage()
        }
    }

    var currentNav by remember { mutableIntStateOf(0) }
    var libraryInitialTab by remember { mutableIntStateOf(0) }
    var libraryInitialActId by remember { mutableStateOf<String?>(null) }
    var libraryInitialLectureId by remember { mutableStateOf<String?>(null) }
    var aiSelectedTab by remember { mutableIntStateOf(0) }
    var practiceSelectedTab by remember { mutableIntStateOf(0) }
    var plannerSelectedTab by remember { mutableIntStateOf(0) }

    if (currentNav != 0 && activeQuiz == null) {
        BackHandler { currentNav = 0 }
    }

    if (activeQuiz != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            QuizRunnerOverlay(
                session = activeQuiz!!,
                onComplete = { correct, elapsed ->
                    dataViewModel.recordQuizCompletion(activeQuiz!!, correct, elapsed)
                },
                onExit = { dataViewModel.closeActiveQuiz() }
            )
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        NAV_DESTINATIONS.forEach { dest ->
                            val selected = currentNav == dest.index
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentNav = dest.index },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        NAV_DESTINATIONS.forEach { dest ->
                            val selected = currentNav == dest.index
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentNav = dest.index },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (currentNav) {
                        0 -> HomeScreen(
                            displayName = user.displayName ?: user.email?.substringBefore("@") ?: "Counsel",
                            bareActs = bareActs,
                            currentAffairs = currentAffairs,
                            lectures = lectures,
                            tasksState = tasksState,
                            attemptsState = attemptsState,
                            notesState = notesState,
                            flashcardsState = flashcardsState,
                            bookmarksState = bookmarksState,
                            onOpenLibrary = { actId ->
                                libraryInitialTab = 0
                                libraryInitialActId = actId
                                libraryInitialLectureId = null
                                currentNav = 1
                            },
                            onOpenLectures = { lecId ->
                                libraryInitialTab = 2
                                libraryInitialActId = null
                                libraryInitialLectureId = lecId
                                currentNav = 1
                            },
                            onOpenAiTool = { tab ->
                                aiSelectedTab = tab
                                currentNav = 2
                            },
                            onOpenPracticeTab = { tab ->
                                practiceSelectedTab = tab
                                currentNav = 3
                            },
                            onOpenPlannerTab = { tab ->
                                plannerSelectedTab = tab
                                currentNav = 4
                            },
                            onToggleAffairBookmark = { affair, saved ->
                                dataViewModel.toggleBookmark(
                                    affair.id,
                                    "affair",
                                    affair.headline,
                                    affair.category,
                                    saved
                                )
                            },
                            onSignOut = {
                                voiceController.stopSpeaking()
                                voiceController.stopListening()
                                performGoogleSignOut(credentialManager, scope)
                            }
                        )

                        1 -> LibraryScreen(
                            bareActs = bareActs,
                            allSections = allSections,
                            books = books,
                            lectures = lectures,
                            bookmarksState = bookmarksState,
                            initialTab = libraryInitialTab,
                            initialActId = libraryInitialActId,
                            initialLectureId = libraryInitialLectureId,
                            voiceController = voiceController,
                            onAskTeacherForSection = { sec ->
                                val label = "${sec.actId.uppercase()} • ${sec.numberLabel}"
                                aiSelectedTab = 0
                                currentNav = 2
                                aiViewModel.askTeacher(
                                    "Teach me ${sec.numberLabel}: ${sec.title} step-by-step with essential ingredients, landmark cases, illustration, and exam traps.",
                                    label
                                )
                            },
                            onSaveNote = dataViewModel::saveNote,
                            onAddFlashcard = { subject, front, back, citation ->
                                dataViewModel.addFlashcard(subject, front, back, citation, false)
                            },
                            onToggleSectionBookmark = { sec, saved ->
                                dataViewModel.toggleBookmark(
                                    sec.id,
                                    "section",
                                    sec.numberLabel,
                                    sec.title,
                                    saved
                                )
                            },
                            onDownloadPdf = downloadPdf
                        )

                        2 -> AiBenchScreen(
                            selectedTab = aiSelectedTab,
                            onSelectTab = { aiSelectedTab = it },
                            sections = allSections,
                            aiViewModel = aiViewModel,
                            voiceController = voiceController,
                            onSaveNote = dataViewModel::saveNote
                        )

                        3 -> PracticeScreen(
                            selectedTab = practiceSelectedTab,
                            onSelectTab = { practiceSelectedTab = it },
                            pyqPapers = pyqPapers,
                            attemptsState = attemptsState,
                            flashcardsState = flashcardsState,
                            aiViewModel = aiViewModel,
                            onStartPyq = dataViewModel::startPyqPaper,
                            onStartGeneratedMock = dataViewModel::startGeneratedMockQuiz,
                            onAddManualCard = { subject, front, back, citation ->
                                dataViewModel.addFlashcard(subject, front, back, citation, false)
                            },
                            onSaveAiCards = dataViewModel::saveGeneratedFlashcards,
                            onReviewCard = dataViewModel::reviewFlashcard,
                            onDeleteCard = dataViewModel::deleteFlashcard,
                            onDownloadPyqPdf = { paper ->
                                scope.launch {
                                    val qs = dataViewModel.getQuestionsForPaper(paper.id)
                                    downloadPdf(PdfExportGenerator.pyqPayload(paper, qs))
                                }
                            },
                            onDownloadPdf = downloadPdf
                        )

                        else -> PlannerScreen(
                            selectedTab = plannerSelectedTab,
                            onSelectTab = { plannerSelectedTab = it },
                            tasksState = tasksState,
                            notesState = notesState,
                            currentAffairs = currentAffairs,
                            bookmarksState = bookmarksState,
                            onAddTask = dataViewModel::addPlannerTask,
                            onToggleTask = dataViewModel::togglePlannerTask,
                            onDeleteTask = dataViewModel::deletePlannerTask,
                            onSaveNote = dataViewModel::saveNote,
                            onUpdateNote = dataViewModel::updateNote,
                            onDeleteNote = dataViewModel::deleteNote,
                            onToggleAffairBookmark = { affair, saved ->
                                dataViewModel.toggleBookmark(
                                    affair.id,
                                    "affair",
                                    affair.headline,
                                    affair.category,
                                    saved
                                )
                            },
                            onAskTeacher = { prompt ->
                                aiSelectedTab = 0
                                currentNav = 2
                                aiViewModel.askTeacher(prompt, "Current Affairs")
                            },
                            onDownloadPdf = downloadPdf
                        )
                    }
                }
            }
        }
    }
}
