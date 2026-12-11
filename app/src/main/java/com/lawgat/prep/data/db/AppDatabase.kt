package com.lawgat.prep.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CompletedTopicEntity::class,
        BookmarkEntity::class,
        UserQuizHistoryEntity::class,
        SavedAnswerEntity::class,
        UserStudyPlanEntity::class,
        FlaggedQuestionEntity::class,
        ReportedIssueEntity::class,
        MasteredFlashcardEntity::class,
        CustomTopicEntity::class,
        CustomMcqEntity::class,
        CustomPastPaperEntity::class,
        CustomFlashcardEntity::class,
        CustomVideoLectureEntity::class,
        WatchedLectureEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun lawGatDao(): LawGatDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "law_gat_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
