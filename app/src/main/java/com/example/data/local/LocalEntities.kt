package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bare_acts")
data class BareActEntity(
    @PrimaryKey val id: String,
    val shortTitle: String,
    val fullTitle: String,
    val category: String, // Constitutional, Criminal, Civil, Commercial, Procedural
    val year: String,
    val oldEquivalent: String, // e.g. "Replaces IPC 1860"
    val description: String,
    val totalSectionsLabel: String,
    val accentHex: Long,
    val offlineReady: Boolean = true
)

@Entity(tableName = "act_sections")
data class ActSectionEntity(
    @PrimaryKey val id: String,
    val actId: String,
    val numberLabel: String, // e.g. "Article 21", "Section 103"
    val title: String,
    val bareText: String,
    val explanation: String,
    val landmarkCases: String,
    val examTip: String,
    val sortOrder: Int
)

@Entity(tableName = "study_books")
data class StudyBookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val subject: String,
    val edition: String,
    val chapterCount: Int,
    val summary: String,
    val keyChapters: String, // pipe-delimited "Chapter 1: ...|Chapter 2: ..."
    val readingMinutes: Int,
    val offlineReady: Boolean = true
)

@Entity(tableName = "pyq_papers")
data class PyqPaperEntity(
    @PrimaryKey val id: String,
    val title: String,
    val examName: String,
    val year: String,
    val subject: String,
    val durationMinutes: Int,
    val difficulty: String,
    val questionCount: Int
)

@Entity(tableName = "pyq_questions")
data class PyqQuestionEntity(
    @PrimaryKey val id: String,
    val paperId: String,
    val subject: String,
    val prompt: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctIndex: Int,
    val explanation: String,
    val citation: String,
    val sortOrder: Int
)

@Entity(tableName = "current_affairs")
data class CurrentAffairEntity(
    @PrimaryKey val id: String,
    val headline: String,
    val dateLabel: String,
    val category: String, // Supreme Court, Legislation, Appointments, International, Legal GK
    val summary: String,
    val keyTakeaway: String,
    val relatedProvisions: String,
    val readMinutes: Int,
    val sortOrder: Int
)

@Entity(tableName = "video_lectures")
data class LectureEntity(
    @PrimaryKey val id: String,
    val title: String,
    val instructor: String,
    val subject: String,
    val durationLabel: String,
    val level: String,
    val description: String,
    val chaptersDelimited: String, // "00:00|Intro;;04:30|Core Rule;;..."
    val transcript: String,
    val sortOrder: Int
)
