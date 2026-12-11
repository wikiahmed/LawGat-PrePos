package com.lawgat.prep.data.model

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

enum class HecAssessmentArea(val areaName: String, val totalWeightMarks: Int) {
    CONSTITUTION("Constitution of Pakistan & International Law", 20),
    JURISPRUDENCE("English & Islamic Jurisprudence", 10),
    CIVIL_PROCEDURE("Civil Procedure Code (CPC 1908)", 20),
    CRIMINAL_LAW("Criminal Law (PPC & CrPC)", 20),
    LAW_OF_EVIDENCE("Law of Evidence / Qanoon-e-Shahadat 1984", 20),
    PROFESSIONAL_ETHICS("Professional Ethics (Bar Council Rules 1976)", 10)
}

data class Subject(
    val id: String,
    val name: String,
    val weight: String, // e.g. "10%", "20%"
    val description: String,
    val iconName: String, // e.g. "gavel", "book", "shield", "balance", "mosque", "language"
    val gradientStart: Long,
    val gradientEnd: Long,
    val hecArea: HecAssessmentArea = HecAssessmentArea.CIVIL_PROCEDURE,
    val officialMarks: Int = 10,
    val topics: List<Topic> = emptyList()
)

data class Topic(
    val id: String,
    val subjectId: String,
    val title: String,
    val overview: String,
    val keyConcepts: List<String>,
    val importantSections: List<SectionArticle>,
    val examTips: List<String>,
    val mcqs: List<Mcq>,
    val pastPapers: List<PastPaperQuestion>,
    val videoLectures: List<VideoLecture> = emptyList()
)

data class VideoLecture(
    val id: String,
    val topicId: String,
    val subjectId: String,
    val title: String,
    val youtubeUrlOrId: String,
    val instructor: String = "Academy Faculty",
    val durationLabel: String = "18 min",
    val description: String = "",
    val orderIndex: Int = 0
)

data class SectionArticle(
    val reference: String, // e.g. "Article 45" or "Section 302"
    val title: String,
    val description: String
)

enum class QuestionConfidence {
    CONFIDENT, // "I knew it"
    UNSURE,    // "50/50"
    GUESSED    // "Random guess"
}

data class Mcq(
    val id: String, // e.g. "mcq_const_01"
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val citation: String = "", // e.g. "Order 6 Rule 17 CPC", "Article 164 QSO 1984"
    val distractorRationales: Map<Int, String> = emptyMap() // Index -> reason why wrong/right
)

data class PastPaperQuestion(
    val id: String,
    val question: String,
    val year: String, // e.g. "LAW-GAT 2023", "LAW-GAT 2022"
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val citation: String = "",
    val distractorRationales: Map<Int, String> = emptyMap()
)

enum class UserRole {
    STUDENT,
    ADMIN
}

enum class AppThemeMode {
    LIGHT, DARK, SYSTEM
}

enum class StudyPlanType(val title: String, val days: Int, val description: String, val dailyMinutes: Int) {
    INTENSIVE_15_DAYS(
        title = "15-Day Fast-Track Sprint",
        days = 15,
        description = "High-intensity focus on 40% High-Yield topics (CPC + Evidence + Criminal Law). Ideal for upcoming exam dates.",
        dailyMinutes = 45
    ),
    STANDARD_30_DAYS(
        title = "30-Day Comprehensive Track",
        days = 30,
        description = "Balanced, in-depth mastery covering all 10 modules with scheduled revision intervals and full mocks.",
        dailyMinutes = 30
    ),
    SELF_PACED(
        title = "Self-Paced Mastery",
        days = 60,
        description = "Flexible preparation designed around your own schedule with topical diagnostic check-ins.",
        dailyMinutes = 20
    )
}

data class StudyPlanDay(
    val dayNumber: Int,
    val title: String,
    val subjectId: String,
    val topicId: String,
    val taskType: String, // "LESSON_AND_PRACTICE", "MOCK_EXAM", "WEAK_AREA_REVISION"
    val targetMinutes: Int,
    val taskSummary: String
)

data class ReportedIssue(
    val id: String,
    val questionId: String,
    val questionStem: String,
    val category: String, // "TYPO", "INCORRECT_ANSWER_KEY", "UNCLEAR_EXPLANATION", "WRONG_CITATION"
    val userComment: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class Flashcard(
    val id: String,
    val subjectId: String,
    val subjectName: String,
    val sectionRef: String,
    val title: String,
    val keyRule: String,
    val fullExplanation: String,
    val mnemonicTip: String = "",
    val landmarkCitation: String = "",
    val isKnown: Boolean = false
)

data class BareActSectionItem(
    val id: String,
    val subjectId: String,
    val subjectName: String,
    val statuteName: String,
    val sectionNumber: String, // e.g. "Section 9", "Article 199", "Order 39 Rule 1"
    val heading: String,
    val corePrinciple: String,
    val highYieldNotes: String
)

