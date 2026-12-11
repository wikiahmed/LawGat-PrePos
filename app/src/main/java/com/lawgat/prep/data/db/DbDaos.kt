package com.lawgat.prep.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LawGatDao {

    // --- COMPLETED TOPICS ---
    @Query("SELECT * FROM completed_topics ORDER BY completedAt DESC")
    fun getAllCompletedTopics(): Flow<List<CompletedTopicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletedTopic(completedTopic: CompletedTopicEntity)

    @Query("DELETE FROM completed_topics WHERE id = :id")
    suspend fun deleteCompletedTopicById(id: String)

    @Query("DELETE FROM completed_topics")
    suspend fun clearCompletedTopics()


    // --- BOOKMARKS ---
    @Query("SELECT * FROM bookmarks ORDER BY timestamp DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE id = :id LIMIT 1)")
    fun isBookmarkedFlow(id: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE id = :id LIMIT 1)")
    suspend fun isBookmarkedDirect(id: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: String)


    // --- QUIZ HISTORY ---
    @Query("SELECT * FROM quiz_history ORDER BY timestamp DESC")
    fun getAllQuizHistory(): Flow<List<UserQuizHistoryEntity>>

    @Query("SELECT SUM(score) FROM quiz_history")
    fun getTotalScoreFlow(): Flow<Int?>

    @Query("SELECT SUM(totalQuestions) FROM quiz_history")
    fun getTotalQuestionsFlow(): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizHistory(historyEntry: UserQuizHistoryEntity)

    @Query("DELETE FROM quiz_history")
    suspend fun clearQuizHistory()


    // --- SAVED MCQ ANSWERS & CONFIDENCE ---
    @Query("SELECT * FROM saved_mcq_answers")
    fun getAllSavedMcqAnswers(): Flow<List<SavedAnswerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedAnswer(answer: SavedAnswerEntity)

    @Query("DELETE FROM saved_mcq_answers WHERE mcqId = :mcqId")
    suspend fun deleteSavedAnswer(mcqId: String)

    @Query("DELETE FROM saved_mcq_answers")
    suspend fun clearSavedAnswers()


    // --- USER STUDY PLAN ---
    @Query("SELECT * FROM user_study_plan WHERE id = 'active_plan' LIMIT 1")
    fun getUserStudyPlanFlow(): Flow<UserStudyPlanEntity?>

    @Query("SELECT * FROM user_study_plan WHERE id = 'active_plan' LIMIT 1")
    suspend fun getUserStudyPlan(): UserStudyPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateStudyPlan(plan: UserStudyPlanEntity)


    // --- FLAGGED QUESTIONS ---
    @Query("SELECT * FROM flagged_questions ORDER BY timestamp DESC")
    fun getAllFlaggedQuestions(): Flow<List<FlaggedQuestionEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM flagged_questions WHERE questionId = :qId LIMIT 1)")
    fun isQuestionFlagged(qId: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlaggedQuestion(flag: FlaggedQuestionEntity)

    @Query("DELETE FROM flagged_questions WHERE questionId = :qId")
    suspend fun deleteFlaggedQuestion(qId: String)


    // --- REPORTED ISSUES ---
    @Query("SELECT * FROM reported_issues ORDER BY timestamp DESC")
    fun getAllReportedIssues(): Flow<List<ReportedIssueEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReportedIssue(issue: ReportedIssueEntity)

    @Query("DELETE FROM reported_issues WHERE id = :id")
    suspend fun deleteReportedIssue(id: String)

    @Query("DELETE FROM reported_issues")
    suspend fun clearAllReportedIssues()

    // --- MASTERED FLASHCARDS ---
    @Query("SELECT * FROM mastered_flashcards")
    fun getAllMasteredFlashcards(): Flow<List<MasteredFlashcardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMasteredFlashcard(entity: MasteredFlashcardEntity)

    @Query("DELETE FROM mastered_flashcards WHERE flashcardId = :id")
    suspend fun deleteMasteredFlashcard(id: String)

    // --- ADMIN CUSTOM TOPICS ---
    @Query("SELECT * FROM custom_topics ORDER BY lastUpdated DESC")
    fun getAllCustomTopics(): Flow<List<CustomTopicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateCustomTopic(topic: CustomTopicEntity)

    @Query("DELETE FROM custom_topics WHERE id = :id")
    suspend fun deleteCustomTopic(id: String)

    @Query("UPDATE custom_topics SET isDeleted = 1 WHERE id = :id")
    suspend fun markTopicDeleted(id: String)

    // --- ADMIN CUSTOM MCQS ---
    @Query("SELECT * FROM custom_mcqs ORDER BY lastUpdated DESC")
    fun getAllCustomMcqs(): Flow<List<CustomMcqEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateCustomMcq(mcq: CustomMcqEntity)

    @Query("DELETE FROM custom_mcqs WHERE id = :id")
    suspend fun deleteCustomMcq(id: String)

    @Query("UPDATE custom_mcqs SET isDeleted = 1 WHERE id = :id")
    suspend fun markMcqDeleted(id: String)

    // --- ADMIN CUSTOM PAST PAPERS ---
    @Query("SELECT * FROM custom_past_papers ORDER BY lastUpdated DESC")
    fun getAllCustomPastPapers(): Flow<List<CustomPastPaperEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateCustomPastPaper(pastPaper: CustomPastPaperEntity)

    @Query("DELETE FROM custom_past_papers WHERE id = :id")
    suspend fun deleteCustomPastPaper(id: String)

    @Query("UPDATE custom_past_papers SET isDeleted = 1 WHERE id = :id")
    suspend fun markPastPaperDeleted(id: String)

    // --- ADMIN CUSTOM FLASHCARDS ---
    @Query("SELECT * FROM custom_flashcards ORDER BY lastUpdated DESC")
    fun getAllCustomFlashcards(): Flow<List<CustomFlashcardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateCustomFlashcard(flashcard: CustomFlashcardEntity)

    @Query("DELETE FROM custom_flashcards WHERE id = :id")
    suspend fun deleteCustomFlashcard(id: String)

    @Query("UPDATE custom_flashcards SET isDeleted = 1 WHERE id = :id")
    suspend fun markFlashcardDeleted(id: String)

    // --- ADMIN CUSTOM VIDEO LECTURES ---
    @Query("SELECT * FROM custom_video_lectures ORDER BY orderIndex ASC, lastUpdated DESC")
    fun getAllCustomVideoLectures(): Flow<List<CustomVideoLectureEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateCustomVideoLecture(lecture: CustomVideoLectureEntity)

    @Query("DELETE FROM custom_video_lectures WHERE id = :id")
    suspend fun deleteCustomVideoLecture(id: String)

    // --- WATCHED VIDEO LECTURES ---
    @Query("SELECT * FROM watched_lectures ORDER BY watchedAt DESC")
    fun getAllWatchedLectures(): Flow<List<WatchedLectureEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchedLecture(entity: WatchedLectureEntity)

    @Query("DELETE FROM watched_lectures WHERE lectureId = :lectureId")
    suspend fun deleteWatchedLecture(lectureId: String)

    // Reset all customizations
    @Query("DELETE FROM custom_topics")
    suspend fun clearAllCustomTopics()

    @Query("DELETE FROM custom_mcqs")
    suspend fun clearAllCustomMcqs()

    @Query("DELETE FROM custom_past_papers")
    suspend fun clearAllCustomPastPapers()

    @Query("DELETE FROM custom_flashcards")
    suspend fun clearAllCustomFlashcards()

    @Query("DELETE FROM custom_video_lectures")
    suspend fun clearAllCustomVideoLectures()
}
