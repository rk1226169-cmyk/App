package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class NoteRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "General Law",
    val content: String = "",
    val citation: String = "",
    val source: String = "manual",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FlashcardRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "General Law",
    val front: String = "",
    val back: String = "",
    val citation: String = "",
    val masteryLevel: Long = 0L,
    val reviewCount: Long = 0L,
    val aiGenerated: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlannerTaskRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "General Law",
    val dueDateLabel: String = "Today",
    val priority: String = "Medium",
    val targetMinutes: Long = 45L,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestAttemptRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val paperTitle: String = "",
    val subject: String = "Mixed Law",
    val mode: String = "pyq",
    val totalQuestions: Long = 0L,
    val correctCount: Long = 0L,
    val accuracyPercent: Long = 0L,
    val timeSpentSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookmarkRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetId: String = "",
    val targetType: String = "section",
    val title: String = "",
    val subtitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
