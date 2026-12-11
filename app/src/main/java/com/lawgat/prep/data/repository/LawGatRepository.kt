package com.lawgat.prep.data.repository

import com.lawgat.prep.data.db.*
import com.lawgat.prep.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LawGatRepository(private val dao: LawGatDao) {

    // --- STATIC SEED CONTENT & DYNAMIC SYNC ---
    val customTopicsFlow: Flow<List<CustomTopicEntity>> = dao.getAllCustomTopics()
    val customMcqsFlow: Flow<List<CustomMcqEntity>> = dao.getAllCustomMcqs()
    val customPastPapersFlow: Flow<List<CustomPastPaperEntity>> = dao.getAllCustomPastPapers()
    val customFlashcardsFlow: Flow<List<CustomFlashcardEntity>> = dao.getAllCustomFlashcards()
    val customVideoLecturesFlow: Flow<List<CustomVideoLectureEntity>> = dao.getAllCustomVideoLectures()
    val watchedLecturesFlow: Flow<List<WatchedLectureEntity>> = dao.getAllWatchedLectures()
    val reportedIssues: Flow<List<ReportedIssueEntity>> = dao.getAllReportedIssues()

    fun getSubjects(
        customTopics: List<CustomTopicEntity> = emptyList(),
        customMcqs: List<CustomMcqEntity> = emptyList(),
        customPastPapers: List<CustomPastPaperEntity> = emptyList(),
        customVideoLectures: List<CustomVideoLectureEntity> = emptyList()
    ): List<Subject> {
        val deletedTopicIds = customTopics.filter { it.isDeleted }.map { it.id }.toSet()
        val customTopicMap = customTopics.filter { !it.isDeleted }.associateBy { it.id }

        val deletedMcqIds = customMcqs.filter { it.isDeleted }.map { it.id }.toSet()
        val customMcqMap = customMcqs.filter { !it.isDeleted }.associateBy { it.id }

        val deletedPastPaperIds = customPastPapers.filter { it.isDeleted }.map { it.id }.toSet()
        val customPastPaperMap = customPastPapers.filter { !it.isDeleted }.associateBy { it.id }

        val deletedVideoIds = customVideoLectures.filter { it.isDeleted }.map { it.id }.toSet()
        val customVideoMap = customVideoLectures.filter { !it.isDeleted }.associateBy { it.id }

        return LawGatContent.subjects.map { subject ->
            // Base topics for this subject
            val baseTopics = subject.topics.filter { !deletedTopicIds.contains(it.id) }.map { topic ->
                val customOverride = customTopicMap[topic.id]
                if (customOverride != null) {
                    val keyConcepts = decodeStrings(customOverride.keyConceptsRaw)
                    val examTips = decodeStrings(customOverride.examTipsRaw)
                    val sections = decodeSectionArticles(customOverride.importantSectionsJson)
                    topic.copy(
                        title = customOverride.title,
                        overview = customOverride.overview,
                        keyConcepts = if (keyConcepts.isNotEmpty()) keyConcepts else topic.keyConcepts,
                        examTips = if (examTips.isNotEmpty()) examTips else topic.examTips,
                        importantSections = if (sections.isNotEmpty()) sections else topic.importantSections
                    )
                } else {
                    topic
                }
            }.toMutableList()

            // Append purely custom new topics for this subject
            val newCustomTopicsForSubject = customTopics.filter {
                it.subjectId == subject.id && !it.isDeleted && subject.topics.none { t -> t.id == it.id }
            }.map { ct ->
                Topic(
                    id = ct.id,
                    subjectId = ct.subjectId,
                    title = ct.title,
                    overview = ct.overview,
                    keyConcepts = decodeStrings(ct.keyConceptsRaw),
                    importantSections = decodeSectionArticles(ct.importantSectionsJson),
                    examTips = decodeStrings(ct.examTipsRaw),
                    mcqs = emptyList(),
                    pastPapers = emptyList()
                )
            }
            baseTopics.addAll(newCustomTopicsForSubject)

            // Update topics with custom MCQs and Past papers
            val resolvedTopics = baseTopics.map { topic ->
                val topicMcqs = topic.mcqs.filter { !deletedMcqIds.contains(it.id) }.map { mcq ->
                    customMcqMap[mcq.id]?.let { cm ->
                        val opts = decodeOptions(cm.optionsRaw)
                        mcq.copy(
                            question = cm.question,
                            options = if (opts.isNotEmpty()) opts else mcq.options,
                            correctIndex = cm.correctIndex,
                            explanation = cm.explanation,
                            citation = cm.citation
                        )
                    } ?: mcq
                }.toMutableList()

                // Add new custom MCQs for this topic
                val newCustomMcqs = customMcqs.filter {
                    it.topicId == topic.id && !it.isDeleted && topic.mcqs.none { m -> m.id == it.id }
                }.map { cm ->
                    val opts = decodeOptions(cm.optionsRaw)
                    Mcq(
                        id = cm.id,
                        question = cm.question,
                        options = if (opts.isNotEmpty()) opts else listOf("Option A", "Option B", "Option C", "Option D"),
                        correctIndex = cm.correctIndex,
                        explanation = cm.explanation,
                        citation = cm.citation
                    )
                }
                topicMcqs.addAll(newCustomMcqs)

                val topicPastPapers = topic.pastPapers.filter { !deletedPastPaperIds.contains(it.id) }.map { pp ->
                    customPastPaperMap[pp.id]?.let { cp ->
                        val opts = decodeOptions(cp.optionsRaw)
                        pp.copy(
                            year = cp.year,
                            question = cp.question,
                            options = if (opts.isNotEmpty()) opts else pp.options,
                            correctIndex = cp.correctIndex,
                            explanation = cp.explanation,
                            citation = cp.citation
                        )
                    } ?: pp
                }.toMutableList()

                // Add new custom past papers for this topic's subject
                val newCustomPastPapers = customPastPapers.filter {
                    it.subjectId == subject.id && !it.isDeleted && topic.pastPapers.none { p -> p.id == it.id }
                }.map { cp ->
                    val opts = decodeOptions(cp.optionsRaw)
                    PastPaperQuestion(
                        id = cp.id,
                        question = cp.question,
                        year = cp.year,
                        options = if (opts.isNotEmpty()) opts else listOf("Option A", "Option B", "Option C", "Option D"),
                        correctIndex = cp.correctIndex,
                        explanation = cp.explanation,
                        citation = cp.citation
                    )
                }
                topicPastPapers.addAll(newCustomPastPapers)

                // Merge seed Academy Video Lectures + Admin custom/edited/deleted lectures
                val seedLectures = if (topic.videoLectures.isNotEmpty()) {
                    topic.videoLectures
                } else {
                    VideoLectureCatalog.getSeedLecturesForTopic(topic.id)
                }

                val topicVideos = seedLectures
                    .filter { !deletedVideoIds.contains(it.id) }
                    .mapNotNull { vid ->
                        val custom = customVideoMap[vid.id]
                        if (custom != null) {
                            if (custom.topicId != topic.id) {
                                null
                            } else {
                                VideoLecture(
                                    id = custom.id,
                                    topicId = custom.topicId,
                                    subjectId = custom.subjectId,
                                    title = custom.title,
                                    youtubeUrlOrId = custom.youtubeUrlOrId,
                                    instructor = custom.instructor,
                                    durationLabel = custom.durationLabel,
                                    description = custom.description,
                                    orderIndex = custom.orderIndex
                                )
                            }
                        } else {
                            vid
                        }
                    }
                    .toMutableList()

                val newCustomVideos = customVideoLectures.filter { cv ->
                    !cv.isDeleted && cv.topicId == topic.id && topicVideos.none { it.id == cv.id }
                }.map { cv ->
                    VideoLecture(
                        id = cv.id,
                        topicId = cv.topicId,
                        subjectId = cv.subjectId,
                        title = cv.title,
                        youtubeUrlOrId = cv.youtubeUrlOrId,
                        instructor = cv.instructor,
                        durationLabel = cv.durationLabel,
                        description = cv.description,
                        orderIndex = cv.orderIndex
                    )
                }
                topicVideos.addAll(newCustomVideos)

                topic.copy(
                    mcqs = topicMcqs,
                    pastPapers = topicPastPapers,
                    videoLectures = topicVideos.sortedBy { it.orderIndex }
                )
            }

            subject.copy(topics = resolvedTopics)
        }
    }

    fun getSubjectById(id: String, customTopics: List<CustomTopicEntity> = emptyList()): Subject? =
        getSubjects(customTopics).find { it.id == id }

    fun getTopic(subjectId: String, topicId: String, customTopics: List<CustomTopicEntity> = emptyList()): Topic? =
        getSubjectById(subjectId, customTopics)?.topics?.find { it.id == topicId }

    fun getAllMcqs(
        customTopics: List<CustomTopicEntity> = emptyList(),
        customMcqs: List<CustomMcqEntity> = emptyList()
    ): List<Mcq> = getSubjects(customTopics, customMcqs).flatMap { it.topics }.flatMap { it.mcqs }

    fun getAllPastPapers(
        customTopics: List<CustomTopicEntity> = emptyList(),
        customPastPapers: List<CustomPastPaperEntity> = emptyList()
    ): List<PastPaperQuestion> = getSubjects(customTopics, customPastPapers = customPastPapers).flatMap { it.topics }.flatMap { it.pastPapers }.distinctBy { it.id }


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

    // Saved MCQ Responses & Confidence
    val savedAnswers: Flow<List<SavedAnswerEntity>> = dao.getAllSavedMcqAnswers()

    suspend fun saveAnswer(mcqId: String, selectedIndex: Int, isCorrect: Boolean, confidence: QuestionConfidence? = null) {
        dao.insertSavedAnswer(
            SavedAnswerEntity(
                mcqId = mcqId,
                selectedAnswerIndex = selectedIndex,
                isCorrect = isCorrect,
                confidence = confidence?.name
            )
        )
    }

    suspend fun clearSavedAnswers() {
        dao.clearSavedAnswers()
    }

    // --- USER STUDY PLAN ---
    val userStudyPlan: Flow<UserStudyPlanEntity?> = dao.getUserStudyPlanFlow()

    suspend fun getStudyPlanDirect(): UserStudyPlanEntity? = dao.getUserStudyPlan()

    suspend fun saveStudyPlan(planType: StudyPlanType, targetExamDate: String = "Upcoming LAW-GAT Exam") {
        val existing = dao.getUserStudyPlan()
        val updated = (existing ?: UserStudyPlanEntity()).copy(
            planType = planType.name,
            targetExamDate = targetExamDate,
            lastActiveDate = System.currentTimeMillis()
        )
        dao.insertOrUpdateStudyPlan(updated)
    }

    suspend fun updateDiagnosticResult(score: Int, total: Int) {
        val existing = dao.getUserStudyPlan() ?: UserStudyPlanEntity()
        dao.insertOrUpdateStudyPlan(
            existing.copy(
                isDiagnosticCompleted = true,
                diagnosticScore = score,
                diagnosticTotal = total,
                lastActiveDate = System.currentTimeMillis()
            )
        )
    }

    suspend fun advanceStudyPlanDay() {
        val existing = dao.getUserStudyPlan() ?: UserStudyPlanEntity()
        dao.insertOrUpdateStudyPlan(
            existing.copy(
                currentDay = existing.currentDay + 1,
                lastActiveDate = System.currentTimeMillis()
            )
        )
    }

    // --- FLAGGED QUESTIONS ---
    val flaggedQuestions: Flow<List<FlaggedQuestionEntity>> = dao.getAllFlaggedQuestions()

    fun isQuestionFlaggedFlow(questionId: String): Flow<Boolean> = dao.isQuestionFlagged(questionId)

    suspend fun toggleFlagQuestion(questionId: String, shouldFlag: Boolean) {
        if (shouldFlag) {
            dao.insertFlaggedQuestion(FlaggedQuestionEntity(questionId))
        } else {
            dao.deleteFlaggedQuestion(questionId)
        }
    }

    // --- REPORTED ISSUES ---
    suspend fun reportQuestionIssue(questionId: String, stem: String, category: String, comment: String) {
        dao.insertReportedIssue(
            ReportedIssueEntity(
                id = java.util.UUID.randomUUID().toString(),
                questionId = questionId,
                questionStem = stem,
                category = category,
                userComment = comment
            )
        )
    }

    // --- MASTERED FLASHCARDS ---
    val masteredFlashcards: Flow<List<MasteredFlashcardEntity>> = dao.getAllMasteredFlashcards()

    suspend fun toggleFlashcardMastery(flashcardId: String, isMastered: Boolean) {
        if (isMastered) {
            dao.insertMasteredFlashcard(MasteredFlashcardEntity(flashcardId))
        } else {
            dao.deleteMasteredFlashcard(flashcardId)
        }
    }

    fun getAllFlashcards(
        customTopics: List<CustomTopicEntity> = emptyList(),
        customFlashcards: List<CustomFlashcardEntity> = emptyList()
    ): List<Flashcard> {
        val deletedCardIds = customFlashcards.filter { it.isDeleted }.map { it.id }.toSet()
        val customMap = customFlashcards.filter { !it.isDeleted }.associateBy { it.id }

        val list = mutableListOf<Flashcard>()
        var counter = 1
        for (subject in getSubjects(customTopics)) {
            for (topic in subject.topics) {
                for (sec in topic.importantSections) {
                    val cardId = "fc_${subject.id}_${counter++}"
                    if (!deletedCardIds.contains(cardId)) {
                        val custom = customMap[cardId]
                        if (custom != null) {
                            list.add(
                                Flashcard(
                                    id = custom.id,
                                    subjectId = custom.subjectId,
                                    subjectName = subject.name,
                                    sectionRef = custom.sectionRef,
                                    title = custom.title,
                                    keyRule = custom.keyRule,
                                    fullExplanation = custom.fullExplanation,
                                    mnemonicTip = custom.mnemonicTip,
                                    landmarkCitation = custom.landmarkCitation
                                )
                            )
                        } else {
                            list.add(
                                Flashcard(
                                    id = cardId,
                                    subjectId = subject.id,
                                    subjectName = subject.name,
                                    sectionRef = sec.reference,
                                    title = sec.title,
                                    keyRule = sec.description,
                                    fullExplanation = "${sec.reference}: ${sec.description}. Important for HEC LAW-GAT under topic '${topic.title}'.",
                                    mnemonicTip = topic.examTips.firstOrNull() ?: "Memorize exact statutory wording and landmark precedents.",
                                    landmarkCitation = if (topic.keyConcepts.isNotEmpty()) topic.keyConcepts.first() else ""
                                )
                            )
                        }
                    }
                }
            }
        }

        // Add newly created custom flashcards
        val newCustomCards = customFlashcards.filter { it.isCustom && !it.isDeleted && list.none { c -> c.id == it.id } }
        for (custom in newCustomCards) {
            val subName = getSubjects(customTopics).find { it.id == custom.subjectId }?.name ?: "LAW-GAT"
            list.add(
                Flashcard(
                    id = custom.id,
                    subjectId = custom.subjectId,
                    subjectName = subName,
                    sectionRef = custom.sectionRef,
                    title = custom.title,
                    keyRule = custom.keyRule,
                    fullExplanation = custom.fullExplanation,
                    mnemonicTip = custom.mnemonicTip,
                    landmarkCitation = custom.landmarkCitation
                )
            )
        }

        return list
    }

    fun getAllBareActSections(
        customTopics: List<CustomTopicEntity> = emptyList()
    ): List<BareActSectionItem> {
        val list = mutableListOf<BareActSectionItem>()
        var counter = 1
        for (subject in getSubjects(customTopics)) {
            for (topic in subject.topics) {
                for (sec in topic.importantSections) {
                    list.add(
                        BareActSectionItem(
                            id = "ba_${counter++}",
                            subjectId = subject.id,
                            subjectName = subject.name,
                            statuteName = subject.name,
                            sectionNumber = sec.reference,
                            heading = sec.title,
                            corePrinciple = sec.description,
                            highYieldNotes = topic.examTips.joinToString(" • ")
                        )
                    )
                }
            }
        }
        return list
    }

    // --- ADMIN CRUD ACTIONS ---
    suspend fun saveCustomTopic(
        id: String = "top_cust_${System.currentTimeMillis()}",
        subjectId: String,
        title: String,
        overview: String,
        keyConcepts: List<String>,
        examTips: List<String>,
        importantSections: List<SectionArticle>
    ) {
        dao.insertOrUpdateCustomTopic(
            CustomTopicEntity(
                id = id,
                subjectId = subjectId,
                title = title,
                overview = overview,
                keyConceptsRaw = encodeStrings(keyConcepts),
                examTipsRaw = encodeStrings(examTips),
                importantSectionsJson = encodeSectionArticles(importantSections),
                isDeleted = false,
                isCustom = true,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteTopic(topicId: String) {
        dao.markTopicDeleted(topicId)
    }

    suspend fun saveCustomMcq(
        id: String = "mcq_cust_${System.currentTimeMillis()}",
        topicId: String,
        subjectId: String,
        question: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String,
        citation: String = ""
    ) {
        dao.insertOrUpdateCustomMcq(
            CustomMcqEntity(
                id = id,
                topicId = topicId,
                subjectId = subjectId,
                question = question,
                optionsRaw = encodeOptions(options),
                correctIndex = correctIndex,
                explanation = explanation,
                citation = citation,
                isDeleted = false,
                isCustom = true,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteMcq(mcqId: String) {
        dao.markMcqDeleted(mcqId)
    }

    suspend fun saveCustomPastPaper(
        id: String = "pp_cust_${System.currentTimeMillis()}",
        year: String,
        subjectId: String,
        question: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String,
        citation: String = ""
    ) {
        dao.insertOrUpdateCustomPastPaper(
            CustomPastPaperEntity(
                id = id,
                year = year,
                subjectId = subjectId,
                question = question,
                optionsRaw = encodeOptions(options),
                correctIndex = correctIndex,
                explanation = explanation,
                citation = citation,
                isDeleted = false,
                isCustom = true,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun deletePastPaper(pastPaperId: String) {
        dao.markPastPaperDeleted(pastPaperId)
    }

    suspend fun saveCustomFlashcard(
        id: String = "fc_cust_${System.currentTimeMillis()}",
        subjectId: String,
        sectionRef: String,
        title: String,
        keyRule: String,
        fullExplanation: String = "",
        mnemonicTip: String = "",
        landmarkCitation: String = ""
    ) {
        dao.insertOrUpdateCustomFlashcard(
            CustomFlashcardEntity(
                id = id,
                subjectId = subjectId,
                sectionRef = sectionRef,
                title = title,
                keyRule = keyRule,
                fullExplanation = if (fullExplanation.isNotBlank()) fullExplanation else "$sectionRef: $keyRule",
                mnemonicTip = mnemonicTip,
                landmarkCitation = landmarkCitation,
                isDeleted = false,
                isCustom = true,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteFlashcard(flashcardId: String) {
        dao.markFlashcardDeleted(flashcardId)
    }

    suspend fun saveCustomVideoLecture(
        id: String = "vid_cust_${System.currentTimeMillis()}",
        topicId: String,
        subjectId: String,
        title: String,
        youtubeUrlOrId: String,
        instructor: String = "Academy Faculty",
        durationLabel: String = "18 min",
        description: String = "",
        orderIndex: Int = 0
    ) {
        dao.insertOrUpdateCustomVideoLecture(
            CustomVideoLectureEntity(
                id = id,
                topicId = topicId,
                subjectId = subjectId,
                title = title,
                youtubeUrlOrId = youtubeUrlOrId,
                instructor = instructor.ifBlank { "Academy Faculty" },
                durationLabel = durationLabel.ifBlank { "18 min" },
                description = description,
                orderIndex = orderIndex,
                isDeleted = false,
                isCustom = true,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteVideoLecture(lecture: VideoLecture) {
        dao.insertOrUpdateCustomVideoLecture(
            CustomVideoLectureEntity(
                id = lecture.id,
                topicId = lecture.topicId,
                subjectId = lecture.subjectId,
                title = lecture.title,
                youtubeUrlOrId = lecture.youtubeUrlOrId,
                instructor = lecture.instructor,
                durationLabel = lecture.durationLabel,
                description = lecture.description,
                orderIndex = lecture.orderIndex,
                isDeleted = true,
                isCustom = true,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun setLectureWatched(lecture: VideoLecture, watched: Boolean) {
        if (watched) {
            dao.insertWatchedLecture(
                WatchedLectureEntity(
                    lectureId = lecture.id,
                    topicId = lecture.topicId,
                    subjectId = lecture.subjectId
                )
            )
        } else {
            dao.deleteWatchedLecture(lecture.id)
        }
    }

    suspend fun resolveReportedIssue(issueId: String) {
        dao.deleteReportedIssue(issueId)
    }

    suspend fun resetAllContentToDefaults() {
        dao.clearAllCustomTopics()
        dao.clearAllCustomMcqs()
        dao.clearAllCustomPastPapers()
        dao.clearAllCustomFlashcards()
        dao.clearAllCustomVideoLectures()
    }

    // --- SERIALIZATION HELPERS ---
    companion object {
        fun encodeStrings(list: List<String>): String = list.joinToString("\n")

        fun decodeStrings(raw: String): List<String> =
            raw.split("\n").map { it.trim() }.filter { it.isNotEmpty() }

        fun encodeOptions(list: List<String>): String = list.joinToString("|||")

        fun decodeOptions(raw: String): List<String> =
            raw.split("|||").map { it.trim() }.filter { it.isNotEmpty() }

        fun encodeSectionArticles(list: List<SectionArticle>): String =
            list.joinToString("###") { "${it.reference};;;${it.title};;;${it.description}" }

        fun decodeSectionArticles(raw: String): List<SectionArticle> {
            if (raw.isBlank()) return emptyList()
            return raw.split("###").mapNotNull { chunk ->
                val parts = chunk.split(";;;")
                if (parts.size >= 3) {
                    SectionArticle(
                        reference = parts[0],
                        title = parts[1],
                        description = parts[2]
                    )
                } else null
            }
        }
    }
}
