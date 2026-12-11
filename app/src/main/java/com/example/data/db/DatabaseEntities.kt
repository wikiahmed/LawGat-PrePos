package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "completed_topics")
data class CompletedTopicEntity(
    @PrimaryKey val id: String, // topicId
    val subjectId: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String, // format: "topic_<topicId>" or "mcq_<mcqId>" or "pp_<ppId>"
    val type: String, // "topic", "mcq", "past_paper"
    val itemId: String, // the actual raw id of the topic, mcq, or past paper
    val title: String,
    val subtitle: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_history")
data class UserQuizHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val testType: String, // "MOCK_TEST", "DAILY_QUIZ", "SUBJECT_QUIZ"
    val subjectId: String?, // null for comprehensive tests
    val score: Int,
    val totalQuestions: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_mcq_answers")
data class SavedAnswerEntity(
    @PrimaryKey val mcqId: String,
    val selectedAnswerIndex: Int,
    val isCorrect: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
