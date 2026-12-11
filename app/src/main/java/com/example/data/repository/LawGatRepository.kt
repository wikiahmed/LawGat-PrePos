package com.example.data.repository

import com.example.data.db.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LawGatRepository(private val dao: LawGatDao) {

    // --- STATIC SEED CONTENT ---
    fun getSubjects(): List<Subject> = LawGatContent.subjects

    fun getSubjectById(id: String): Subject? =
        LawGatContent.subjects.find { it.id == id }

    fun getTopic(subjectId: String, topicId: String): Topic? =
        getSubjectById(subjectId)?.topics?.find { it.id == topicId }

    fun getAllMcqs(): List<Mcq> = LawGatContent.allMcqs

    fun getAllPastPapers(): List<PastPaperQuestion> = LawGatContent.allPastPapers


    // --- ROOM DATABASE WRAPPERS ---

    // Completed Topics
    val completedTopics: Flow<List<CompletedTopicEntity>> = dao.getAllCompletedTopics()

    suspend fun setTopicCompleted(topicId: String, subjectId: String, completed: Boolean) {
        if (completed) {
            dao.insertCompletedTopic(
                CompletedTopicEntity(id = topicId, subjectId = subjectId)
            )
        } else {
            dao.deleteCompletedTopicById(topicId)
        }
    }

    // Bookmarks
    val bookmarks: Flow<List<BookmarkEntity>> = dao.getAllBookmarks()

    fun isBookmarkedFlow(id: String): Flow<Boolean> = dao.isBookmarkedFlow(id)

    suspend fun toggleBookmark(
        id: String, // format: "topic_<topicId>" or "mcq_<mcqId>" or "pp_<ppId>"
        type: String, // "topic", "mcq", "past_paper"
        itemId: String,
        title: String,
        subtitle: String
    ) {
        val exists = dao.isBookmarkedDirect(id)
        if (exists) {
            dao.deleteBookmarkById(id)
        } else {
            dao.insertBookmark(
                BookmarkEntity(
                    id = id,
                    type = type,
                    itemId = itemId,
                    title = title,
                    subtitle = subtitle
                )
            )
        }
    }

    // Quiz History
    val quizHistory: Flow<List<UserQuizHistoryEntity>> = dao.getAllQuizHistory()
    val totalScore: Flow<Int> = dao.getTotalScoreFlow().map { it ?: 0 }
    val totalQuestionsAnswered: Flow<Int> = dao.getTotalQuestionsFlow().map { it ?: 0 }

    suspend fun saveQuizResult(testType: String, subjectId: String?, score: Int, total: Int) {
        dao.insertQuizHistory(
            UserQuizHistoryEntity(
                testType = testType,
                subjectId = subjectId,
                score = score,
                totalQuestions = total
            )
        )
    }

    suspend fun clearAllHistory() {
        dao.clearQuizHistory()
    }

    // Saved MCQ Responses
    val savedAnswers: Flow<List<SavedAnswerEntity>> = dao.getAllSavedMcqAnswers()

    suspend fun saveAnswer(mcqId: String, selectedIndex: Int, isCorrect: Boolean) {
        dao.insertSavedAnswer(
            SavedAnswerEntity(
                mcqId = mcqId,
                selectedAnswerIndex = selectedIndex,
                isCorrect = isCorrect
            )
        )
    }

    suspend fun clearSavedAnswers() {
        dao.clearSavedAnswers()
    }
}
