package com.example.data.db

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


    // --- SAVED MCQ ANSWERS ---
    @Query("SELECT * FROM saved_mcq_answers")
    fun getAllSavedMcqAnswers(): Flow<List<SavedAnswerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedAnswer(answer: SavedAnswerEntity)

    @Query("DELETE FROM saved_mcq_answers WHERE mcqId = :mcqId")
    suspend fun deleteSavedAnswer(mcqId: String)

    @Query("DELETE FROM saved_mcq_answers")
    suspend fun clearSavedAnswers()
}
