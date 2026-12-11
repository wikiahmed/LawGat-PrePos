package com.example.data.model

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

data class Subject(
    val id: String,
    val name: String,
    val weight: String, // e.g. "10%", "20%"
    val description: String,
    val iconName: String, // e.g. "gavel", "book", "shield", "balance", "mosque", "language"
    val gradientStart: Long,
    val gradientEnd: Long,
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
    val pastPapers: List<PastPaperQuestion>
)

data class SectionArticle(
    val reference: String, // e.g. "Article 45" or "Section 302"
    val title: String,
    val description: String
)

data class Mcq(
    val id: String, // e.g. "mcq_const_01"
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class PastPaperQuestion(
    val id: String,
    val question: String,
    val year: String, // e.g. "LAW-GAT 2023", "LAW-GAT 2022"
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

enum class AppThemeMode {
    LIGHT, DARK, SYSTEM
}
