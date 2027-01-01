package com.example.data.remote

import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class NyayaCloudRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(expectedUid: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to save and sync your data.")
        if (expectedUid != null) {
            check(uid == expectedUid) { "Active account changed. Please retry." }
        }
        return uid
    }

    private fun <T> observeUserCollection(
        userId: String,
        collectionName: String,
        clazz: Class<T>
    ): Flow<List<T>> = flow {
        val path = "users/$userId/$collectionName"
        emitAll(
            db.collection("users").document(userId).collection(collectionName)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // --- Notes ---
    fun observeNotes(userId: String): Flow<List<NoteRecord>> =
        observeUserCollection(userId, "notes", NoteRecord::class.java)

    suspend fun createNote(
        userId: String,
        title: String,
        subject: String,
        content: String,
        citation: String = "",
        source: String = "manual"
    ): Result<Unit> {
        var path = "users/$userId/notes"
        return try {
            val uid = requireUserId(userId)
            val cleanTitle = title.trim().take(160)
            val cleanSubject = subject.trim().ifBlank { "General Law" }.take(60)
            val cleanContent = content.trim().take(12000)
            val cleanCitation = citation.trim().take(200)
            val validSource = if (source in setOf("manual", "ai_notes", "ai_teacher", "ai_solver")) source else "manual"
            require(cleanTitle.isNotEmpty()) { "Note title is required." }
            require(cleanContent.isNotEmpty()) { "Note content cannot be empty." }

            val docRef = db.collection("users").document(uid).collection("notes").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to cleanTitle,
                    "subject" to cleanSubject,
                    "content" to cleanContent,
                    "citation" to cleanCitation,
                    "source" to validSource,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateNote(
        userId: String,
        noteId: String,
        title: String,
        subject: String,
        content: String,
        citation: String
    ): Result<Unit> {
        val path = "users/$userId/notes/$noteId"
        return try {
            val uid = requireUserId(userId)
            require(noteId.isNotBlank()) { "Invalid note ID." }
            val cleanTitle = title.trim().take(160)
            val cleanSubject = subject.trim().ifBlank { "General Law" }.take(60)
            val cleanContent = content.trim().take(12000)
            val cleanCitation = citation.trim().take(200)
            require(cleanTitle.isNotEmpty() && cleanContent.isNotEmpty()) { "Title and content are required." }

            db.collection("users").document(uid).collection("notes").document(noteId)
                .update(
                    mapOf(
                        "title" to cleanTitle,
                        "subject" to cleanSubject,
                        "content" to cleanContent,
                        "citation" to cleanCitation,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(userId: String, noteId: String): Result<Unit> {
        val path = "users/$userId/notes/$noteId"
        return try {
            val uid = requireUserId(userId)
            require(noteId.isNotBlank()) { "Invalid note ID." }
            db.collection("users").document(uid).collection("notes").document(noteId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Flashcards ---
    fun observeFlashcards(userId: String): Flow<List<FlashcardRecord>> =
        observeUserCollection(userId, "flashcards", FlashcardRecord::class.java)

    suspend fun createFlashcard(
        userId: String,
        subject: String,
        front: String,
        back: String,
        citation: String = "",
        aiGenerated: Boolean = false
    ): Result<Unit> {
        var path = "users/$userId/flashcards"
        return try {
            val uid = requireUserId(userId)
            val cleanSubject = subject.trim().ifBlank { "General Law" }.take(60)
            val cleanFront = front.trim().take(600)
            val cleanBack = back.trim().take(1500)
            val cleanCitation = citation.trim().take(160)
            require(cleanFront.isNotEmpty() && cleanBack.isNotEmpty()) { "Question and answer are required." }

            val docRef = db.collection("users").document(uid).collection("flashcards").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "subject" to cleanSubject,
                    "front" to cleanFront,
                    "back" to cleanBack,
                    "citation" to cleanCitation,
                    "masteryLevel" to 0L,
                    "reviewCount" to 0L,
                    "aiGenerated" to aiGenerated,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reviewFlashcard(
        userId: String,
        cardId: String,
        masteryLevel: Long
    ): Result<Unit> {
        val path = "users/$userId/flashcards/$cardId"
        return try {
            val uid = requireUserId(userId)
            require(cardId.isNotBlank()) { "Invalid card ID." }
            val bounded = masteryLevel.coerceIn(0L, 2L)
            db.collection("users").document(uid).collection("flashcards").document(cardId)
                .update(
                    mapOf(
                        "masteryLevel" to bounded,
                        "reviewCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteFlashcard(userId: String, cardId: String): Result<Unit> {
        val path = "users/$userId/flashcards/$cardId"
        return try {
            val uid = requireUserId(userId)
            require(cardId.isNotBlank()) { "Invalid card ID." }
            db.collection("users").document(uid).collection("flashcards").document(cardId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Study Planner Tasks ---
    fun observePlannerTasks(userId: String): Flow<List<PlannerTaskRecord>> =
        observeUserCollection(userId, "planner_tasks", PlannerTaskRecord::class.java)

    suspend fun createPlannerTask(
        userId: String,
        title: String,
        subject: String,
        dueDateLabel: String,
        priority: String,
        targetMinutes: Long
    ): Result<Unit> {
        var path = "users/$userId/planner_tasks"
        return try {
            val uid = requireUserId(userId)
            val cleanTitle = title.trim().take(200)
            val cleanSubject = subject.trim().ifBlank { "General Law" }.take(60)
            val cleanDue = dueDateLabel.trim().ifBlank { "Today" }.take(40)
            val validPriority = if (priority in setOf("High", "Medium", "Low")) priority else "Medium"
            val boundedMins = targetMinutes.coerceIn(5L, 600L)
            require(cleanTitle.isNotEmpty()) { "Task title is required." }

            val docRef = db.collection("users").document(uid).collection("planner_tasks").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to cleanTitle,
                    "subject" to cleanSubject,
                    "dueDateLabel" to cleanDue,
                    "priority" to validPriority,
                    "targetMinutes" to boundedMins,
                    "completed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun togglePlannerTask(
        userId: String,
        taskId: String,
        completed: Boolean
    ): Result<Unit> {
        val path = "users/$userId/planner_tasks/$taskId"
        return try {
            val uid = requireUserId(userId)
            require(taskId.isNotBlank()) { "Invalid task ID." }
            db.collection("users").document(uid).collection("planner_tasks").document(taskId)
                .update(
                    mapOf(
                        "completed" to completed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePlannerTask(userId: String, taskId: String): Result<Unit> {
        val path = "users/$userId/planner_tasks/$taskId"
        return try {
            val uid = requireUserId(userId)
            require(taskId.isNotBlank()) { "Invalid task ID." }
            db.collection("users").document(uid).collection("planner_tasks").document(taskId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Test Attempts & Analytics ---
    fun observeTestAttempts(userId: String): Flow<List<TestAttemptRecord>> =
        observeUserCollection(userId, "test_attempts", TestAttemptRecord::class.java)

    suspend fun recordTestAttempt(
        userId: String,
        paperTitle: String,
        subject: String,
        mode: String,
        totalQuestions: Long,
        correctCount: Long,
        timeSpentSeconds: Long
    ): Result<Unit> {
        var path = "users/$userId/test_attempts"
        return try {
            val uid = requireUserId(userId)
            val safeTotal = totalQuestions.coerceIn(1L, 100L)
            val safeCorrect = correctCount.coerceIn(0L, safeTotal)
            val accuracy = ((safeCorrect * 100L) / safeTotal).coerceIn(0L, 100L)
            val validMode = if (mode in setOf("pyq", "ai_mock")) mode else "pyq"
            val docRef = db.collection("users").document(uid).collection("test_attempts").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "paperTitle" to paperTitle.trim().ifBlank { "Practice Test" }.take(160),
                    "subject" to subject.trim().ifBlank { "Mixed Law" }.take(60),
                    "mode" to validMode,
                    "totalQuestions" to safeTotal,
                    "correctCount" to safeCorrect,
                    "accuracyPercent" to accuracy,
                    "timeSpentSeconds" to timeSpentSeconds.coerceIn(0L, 18000L),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Bookmarks ---
    fun observeBookmarks(userId: String): Flow<List<BookmarkRecord>> =
        observeUserCollection(userId, "bookmarks", BookmarkRecord::class.java)

    suspend fun toggleBookmark(
        userId: String,
        targetId: String,
        targetType: String,
        title: String,
        subtitle: String,
        currentlyBookmarked: Boolean
    ): Result<Unit> {
        val docId = "${targetType}_${targetId}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val path = "users/$userId/bookmarks/$docId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(docId)
            if (currentlyBookmarked) {
                docRef.delete().await()
            } else {
                val validType = if (targetType in setOf("section", "affair")) targetType else "section"
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "targetId" to targetId.trim().take(120),
                        "targetType" to validType,
                        "title" to title.trim().ifBlank { "Saved Item" }.take(200),
                        "subtitle" to subtitle.trim().take(200),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
