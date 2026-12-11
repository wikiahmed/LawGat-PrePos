package com.lawgat.prep.data.db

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
    val testType: String, // "MOCK_TEST", "DAILY_QUIZ", "SUBJECT_QUIZ", "DIAGNOSTIC", "RESCUE_15MIN"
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
    val confidence: String? = null, // "CONFIDENT", "UNSURE", "GUESSED"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_study_plan")
data class UserStudyPlanEntity(
    @PrimaryKey val id: String = "active_plan",
    val planType: String = "STANDARD_30_DAYS",
    val currentDay: Int = 1,
    val targetExamDate: String = "Upcoming LAW-GAT Exam",
    val isDiagnosticCompleted: Boolean = false,
    val diagnosticScore: Int = 0,
    val diagnosticTotal: Int = 0,
    val lastActiveDate: Long = System.currentTimeMillis()
)

@Entity(tableName = "flagged_questions")
data class FlaggedQuestionEntity(
    @PrimaryKey val questionId: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "reported_issues")
data class ReportedIssueEntity(
    @PrimaryKey val id: String,
    val questionId: String,
    val questionStem: String,
    val category: String, // "TYPO", "INCORRECT_KEY", "UNCLEAR_EXPLANATION", "WRONG_CITATION"
    val userComment: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "mastered_flashcards")
data class MasteredFlashcardEntity(
    @PrimaryKey val flashcardId: String,
    val masteredAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_topics")
data class CustomTopicEntity(
    @PrimaryKey val id: String, // topicId e.g. "topic_cpc_01" or custom UUID
    val subjectId: String,
    val title: String,
    val overview: String,
    val keyConceptsRaw: String = "", // newline separated
    val examTipsRaw: String = "", // newline separated
    val importantSectionsJson: String = "", // serialized ref|title|desc
    val isDeleted: Boolean = false,
    val isCustom: Boolean = true,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_mcqs")
data class CustomMcqEntity(
    @PrimaryKey val id: String,
    val topicId: String,
    val subjectId: String,
    val question: String,
    val optionsRaw: String, // newline separated options
    val correctIndex: Int,
    val explanation: String,
    val citation: String = "",
    val isDeleted: Boolean = false,
    val isCustom: Boolean = true,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_past_papers")
data class CustomPastPaperEntity(
    @PrimaryKey val id: String,
    val year: String, // e.g. "LAW-GAT 2025"
    val subjectId: String,
    val question: String,
    val optionsRaw: String,
    val correctIndex: Int,
    val explanation: String,
    val citation: String = "",
    val isDeleted: Boolean = false,
    val isCustom: Boolean = true,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_flashcards")
data class CustomFlashcardEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val sectionRef: String,
    val title: String,
    val keyRule: String,
    val fullExplanation: String,
    val mnemonicTip: String = "",
    val landmarkCitation: String = "",
    val isDeleted: Boolean = false,
    val isCustom: Boolean = true,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_video_lectures")
data class CustomVideoLectureEntity(
    @PrimaryKey val id: String,
    val topicId: String,
    val subjectId: String,
    val title: String,
    val youtubeUrlOrId: String,
    val instructor: String = "Academy Faculty",
    val durationLabel: String = "18 min",
    val description: String = "",
    val orderIndex: Int = 0,
    val isDeleted: Boolean = false,
    val isCustom: Boolean = true,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "watched_lectures")
data class WatchedLectureEntity(
    @PrimaryKey val lectureId: String,
    val topicId: String,
    val subjectId: String,
    val watchedAt: Long = System.currentTimeMillis()
)

