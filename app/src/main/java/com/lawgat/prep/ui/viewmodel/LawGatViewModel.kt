package com.lawgat.prep.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lawgat.prep.data.db.*
import com.lawgat.prep.data.model.*
import com.lawgat.prep.config.AppConfig
import com.lawgat.prep.data.repository.LawGatRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface Screen {
    object Home : Screen
    data class SubjectDetails(val subjectId: String) : Screen
    data class TopicDetails(val subjectId: String, val topicId: String) : Screen
    data class MockTestSetup(val subjectId: String? = null) : Screen
    data class ActiveQuizRun(val quizType: QuizType, val subjectId: String? = null) : Screen
    data class FlashcardsDeck(val subjectId: String? = null) : Screen
    data class PastPapersArchive(val initialYear: String? = null, val initialSubjectId: String? = null) : Screen
    data class BareActNavigator(val subjectId: String? = null) : Screen
    object SavedBookmarks : Screen
    object Statistics : Screen
    object SearchScreen : Screen
    object StudyPlanOverview : Screen
    object HecCurriculumDetail : Screen
    object RevisionQueue : Screen
    object Login : Screen
    object AccessRequest : Screen

    // Admin Screens
    object AdminDashboard : Screen
    data class AdminManageTopics(val selectedSubjectId: String? = null) : Screen
    data class AdminManageMcqs(val selectedSubjectId: String? = null, val selectedTopicId: String? = null) : Screen
    data class AdminManagePastPapers(val selectedSubjectId: String? = null, val selectedYear: String? = null) : Screen
    data class AdminManageFlashcards(val selectedSubjectId: String? = null) : Screen
    data class AdminManageLectures(val selectedSubjectId: String? = null, val selectedTopicId: String? = null) : Screen
    object AdminReportedIssues : Screen
}

enum class QuizType {
    MOCK_TEST,
    DAILY_QUIZ,
    PRACTICE,
    DIAGNOSTIC,
    HEC_FULL_MOCK,
    RESCUE_15MIN,
    PAST_PAPER_YEAR
}

data class QuizState(
    val id: String = UUID.randomUUID().toString(),
    val quizType: QuizType,
    val subjectId: String? = null,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswers: Map<String, Int> = emptyMap(), // questionId -> chosenIndex
    val questionConfidences: Map<String, QuestionConfidence> = emptyMap(), // questionId -> confidence
    val flaggedQuestionIds: Set<String> = emptySet(),
    val secondsRemaining: Int = 0,
    val totalSecondsAllocated: Int = 0,
    val isFinished: Boolean = false,
    val ratingResult: QuizRating? = null,
    val passingThreshold: Int = 50
)

data class QuizQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val citation: String = "",
    val distractorRationales: Map<Int, String> = emptyMap(),
    val subjectName: String,
    val isPastPaper: Boolean = false,
    val pastPaperYear: String? = null
)

data class QuizRating(
    val score: Int,
    val total: Int,
    val percentage: Float,
    val emoji: String,
    val text: String
)

data class WeakArea(
    val subject: Subject,
    val topic: Topic,
    val incorrectCount: Int,
    val questions: List<QuizQuestion>
)

class LawGatViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = LawGatRepository(db.lawGatDao())

    // --- NAVIGATION & ROLE ---
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Home)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _currentUserRole = MutableStateFlow(UserRole.STUDENT)
    val currentUserRole: StateFlow<UserRole> = _currentUserRole.asStateFlow()

    fun switchRole(role: UserRole) {
        // Student builds have no in-app admin (Phase 1). Academy admin
        // uses the authenticated web panel; no PIN/backdoor entry.
        if (role == UserRole.ADMIN && !AppConfig.ADMIN_UI_ENABLED) return
        _currentUserRole.value = role
        if (role == UserRole.ADMIN) {
            navigateTo(Screen.AdminDashboard)
        } else {
            clearBackStackAndNavigateHome()
        }
    }

    private val backStack = mutableListOf<Screen>()

    fun navigateTo(screen: Screen) {
        val isAdminScreen = screen is Screen.AdminDashboard ||
            screen is Screen.AdminManageTopics || screen is Screen.AdminManageMcqs ||
            screen is Screen.AdminManagePastPapers || screen is Screen.AdminManageFlashcards ||
            screen is Screen.AdminManageLectures || screen is Screen.AdminReportedIssues
        if (isAdminScreen && !AppConfig.ADMIN_UI_ENABLED) return
        backStack.add(_currentScreen.value)
        _currentScreen.value = screen
    }

    fun navigateBack(): Boolean {
        if (backStack.isNotEmpty()) {
            _currentScreen.value = backStack.removeAt(backStack.size - 1)
            return true
        }
        return false // Exits app
    }

    fun clearBackStackAndNavigateHome() {
        resetQuizState()
        backStack.clear()
        _currentScreen.value = Screen.Home
    }

    // --- DARK MODE THEME STATE ---
    private val _themeMode = MutableStateFlow(AppThemeMode.DARK) // Premium Dark aesthetic default
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    fun toggleTheme() {
        _themeMode.value = if (_themeMode.value == AppThemeMode.DARK) AppThemeMode.LIGHT else AppThemeMode.DARK
    }

    // --- SEARCH ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Dynamic search results
    val searchResults: StateFlow<List<TopicSearchResult>> = _searchQuery
        .debounce(200)
        .map { query ->
            if (query.isBlank()) return@map emptyList()
            val results = mutableListOf<TopicSearchResult>()
            val q = query.lowercase().trim()

            repository.getSubjects().forEach { subject ->
                subject.topics.forEach { topic ->
                    val titleMatch = topic.title.lowercase().contains(q)
                    val overviewMatch = topic.overview.lowercase().contains(q)
                    val conceptMatch = topic.keyConcepts.any { it.lowercase().contains(q) }
                    val articleMatch = topic.importantSections.any {
                        it.reference.lowercase().contains(q) || it.title.lowercase().contains(q) || it.description.lowercase().contains(q)
                    }

                    if (titleMatch || overviewMatch || conceptMatch || articleMatch) {
                        results.add(
                            TopicSearchResult(
                                subject = subject,
                                topic = topic,
                                matchedField = when {
                                    titleMatch -> "Title matches search"
                                    articleMatch -> "Matches inside Articles & Sections"
                                    conceptMatch -> "Matches Key Concepts"
                                    else -> "Matches Overview information"
                                }
                            )
                        )
                    }
                }
            }
            results
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- DATABASE FLOWS ---
    val completedTopics: StateFlow<List<CompletedTopicEntity>> = repository.completedTopics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizHistory: StateFlow<List<UserQuizHistoryEntity>> = repository.quizHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedMcqAnswers: StateFlow<List<SavedAnswerEntity>> = repository.savedAnswers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userStudyPlan: StateFlow<UserStudyPlanEntity?> = repository.userStudyPlan
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val flaggedQuestionsList: StateFlow<List<FlaggedQuestionEntity>> = repository.flaggedQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Admin Custom Data Flows
    val customTopics: StateFlow<List<CustomTopicEntity>> = repository.customTopicsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customMcqs: StateFlow<List<CustomMcqEntity>> = repository.customMcqsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customPastPapers: StateFlow<List<CustomPastPaperEntity>> = repository.customPastPapersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customFlashcards: StateFlow<List<CustomFlashcardEntity>> = repository.customFlashcardsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customVideoLectures: StateFlow<List<CustomVideoLectureEntity>> = repository.customVideoLecturesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val watchedLectures: StateFlow<List<WatchedLectureEntity>> = repository.watchedLecturesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val watchedLectureIds: StateFlow<Set<String>> = watchedLectures
        .map { list -> list.map { it.lectureId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val reportedIssuesList: StateFlow<List<ReportedIssueEntity>> = repository.reportedIssues
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dynamic Live Content with Admin Customizations applied
    val dynamicSubjects: StateFlow<List<Subject>> = combine(
        customTopics,
        customMcqs,
        customPastPapers,
        customVideoLectures
    ) { ct, cm, cp, cv ->
        repository.getSubjects(ct, cm, cp, cv)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.getSubjects())

    val dynamicFlashcards: StateFlow<List<Flashcard>> = combine(
        customTopics,
        customFlashcards
    ) { ct, cf ->
        repository.getAllFlashcards(ct, cf)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.getAllFlashcards())

    val dynamicBareActs: StateFlow<List<BareActSectionItem>> = customTopics.map { ct ->
        repository.getAllBareActSections(ct)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.getAllBareActSections())

    // Active Study Plan Days generator
    val studyPlanDays: StateFlow<List<StudyPlanDay>> = userStudyPlan.map { plan ->
        val planType = try {
            StudyPlanType.valueOf(plan?.planType ?: StudyPlanType.STANDARD_30_DAYS.name)
        } catch (e: Exception) {
            StudyPlanType.STANDARD_30_DAYS
        }
        generateStudyPlanDays(planType)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), generateStudyPlanDays(StudyPlanType.STANDARD_30_DAYS))

    val currentStudyPlanDay: StateFlow<StudyPlanDay?> = combine(userStudyPlan, studyPlanDays) { plan, days ->
        val currentDayNum = plan?.currentDay ?: 1
        days.find { it.dayNumber == currentDayNum } ?: days.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val weakAreas: StateFlow<List<WeakArea>> = savedMcqAnswers
        .map { answers ->
            val incorrectAnswers = answers.filter { !it.isCorrect }
            if (incorrectAnswers.isEmpty()) return@map emptyList<WeakArea>()

            val mcqLookup = mutableMapOf<String, Pair<Subject, Topic>>()
            val subjectTopics = repository.getSubjects()
            
            subjectTopics.forEach { subject ->
                subject.topics.forEach { topic ->
                    topic.mcqs.forEach { mcq ->
                        mcqLookup[mcq.id] = Pair(subject, topic)
                    }
                    topic.pastPapers.forEach { pp ->
                        mcqLookup[pp.id] = Pair(subject, topic)
                    }
                }
            }

            val incorrectByTopic = incorrectAnswers.groupBy { entity ->
                mcqLookup[entity.mcqId]?.second?.id
            }

            incorrectByTopic.mapNotNull { (topicId, list) ->
                if (topicId == null) return@mapNotNull null
                val firstMatched = mcqLookup.values.find { it.second.id == topicId } ?: return@mapNotNull null
                val subject = firstMatched.first
                val topic = firstMatched.second
                
                val topicQuestions = mutableListOf<QuizQuestion>()
                topic.mcqs.forEach { mcq ->
                    topicQuestions.add(
                        QuizQuestion(
                            id = mcq.id,
                            question = mcq.question,
                            options = mcq.options,
                            correctIndex = mcq.correctIndex,
                            explanation = mcq.explanation,
                            citation = mcq.citation,
                            distractorRationales = mcq.distractorRationales,
                            subjectName = subject.name,
                            isPastPaper = false
                        )
                    )
                }
                topic.pastPapers.forEach { pp ->
                    topicQuestions.add(
                        QuizQuestion(
                            id = pp.id,
                            question = pp.question,
                            options = pp.options,
                            correctIndex = pp.correctIndex,
                            explanation = pp.explanation,
                            citation = pp.citation,
                            distractorRationales = pp.distractorRationales,
                            subjectName = subject.name,
                            isPastPaper = true,
                            pastPaperYear = pp.year
                        )
                    )
                }

                WeakArea(
                    subject = subject,
                    topic = topic,
                    incorrectCount = list.size,
                    questions = topicQuestions
                )
            }.sortedByDescending { it.incorrectCount }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Spaced Revision Queue: questions that are either incorrect, unsure/guessed, or flagged
    val revisionQueueQuestions: StateFlow<List<QuizQuestion>> = combine(
        savedMcqAnswers,
        flaggedQuestionsList
    ) { answers, flagged ->
        val reviewIds = mutableSetOf<String>()
        answers.filter { !it.isCorrect || it.confidence == QuestionConfidence.UNSURE.name || it.confidence == QuestionConfidence.GUESSED.name }
            .forEach { reviewIds.add(it.mcqId) }
        flagged.forEach { reviewIds.add(it.questionId) }

        val allAvailable = getAllQuizQuestionsPool()
        allAvailable.filter { reviewIds.contains(it.id) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- MASTERED FLASHCARDS STATE ---
    val masteredFlashcards: StateFlow<List<MasteredFlashcardEntity>> = repository.masteredFlashcards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val masteredFlashcardIds: StateFlow<Set<String>> = masteredFlashcards
        .map { list -> list.map { it.flashcardId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    fun toggleFlashcardMastery(flashcardId: String, isMastered: Boolean) {
        viewModelScope.launch {
            repository.toggleFlashcardMastery(flashcardId, isMastered)
        }
    }

    fun getAllFlashcards(subjectId: String? = null): List<Flashcard> {
        val all = repository.getAllFlashcards(customTopics.value, customFlashcards.value)
        return if (subjectId != null) all.filter { it.subjectId == subjectId } else all
    }

    fun getAllBareActSections(subjectId: String? = null): List<BareActSectionItem> {
        val all = repository.getAllBareActSections(customTopics.value)
        return if (subjectId != null) all.filter { it.subjectId == subjectId } else all
    }

    // --- HEC READINESS & PERFORMANCE MATRIX ---
    data class HecAreaPerformance(
        val hecArea: HecAssessmentArea,
        val totalMarksWeight: Int,
        val attemptedCount: Int,
        val correctCount: Int,
        val accuracyPercent: Int,
        val masteryStatus: String // "STRONG", "COMPETENT", "NEEDS_WORK", "NOT_STARTED"
    )

    val hecAreaPerformances: StateFlow<List<HecAreaPerformance>> = savedMcqAnswers
        .map { answers ->
            val mcqMap = mutableMapOf<String, HecAssessmentArea>()
            repository.getSubjects().forEach { sub ->
                sub.topics.forEach { top ->
                    top.mcqs.forEach { mcq -> mcqMap[mcq.id] = sub.hecArea }
                    top.pastPapers.forEach { pp -> mcqMap[pp.id] = sub.hecArea }
                }
            }

            HecAssessmentArea.values().map { area ->
                val answersInArea = answers.filter { mcqMap[it.mcqId] == area }
                val attempted = answersInArea.size
                val correct = answersInArea.count { it.isCorrect }
                val accuracy = if (attempted > 0) (correct.toFloat() / attempted * 100).toInt() else 0
                val status = when {
                    attempted == 0 -> "NOT_STARTED"
                    accuracy >= 70 -> "STRONG"
                    accuracy >= 50 -> "COMPETENT"
                    else -> "NEEDS_WORK"
                }
                HecAreaPerformance(
                    hecArea = area,
                    totalMarksWeight = area.totalWeightMarks,
                    attemptedCount = attempted,
                    correctCount = correct,
                    accuracyPercent = accuracy,
                    masteryStatus = status
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hecReadinessScore: StateFlow<Int> = combine(savedMcqAnswers, quizHistory, completedTopics) { answers, history, completed ->
        if (answers.isEmpty() && history.isEmpty() && completed.isEmpty()) return@combine 15 // Baseline
        
        val totalMcqs = answers.size
        val correctMcqs = answers.count { it.isCorrect }
        val mcqAcc = if (totalMcqs > 0) (correctMcqs.toFloat() / totalMcqs * 100) else 0f
        
        val totalTopics = repository.getSubjects().flatMap { it.topics }.size
        val coverage = if (totalTopics > 0) (completed.size.toFloat() / totalTopics * 100) else 0f
        
        val mockHistory = history.filter { it.testType == "MOCK_TEST" || it.testType == "HEC_FULL_MOCK" }
        val mockScoreAvg = if (mockHistory.isNotEmpty()) {
            mockHistory.map { (it.score.toFloat() / it.totalQuestions.coerceAtLeast(1)) * 100 }.average().toFloat()
        } else {
            mcqAcc
        }

        // Weighted Readiness formula: 50% mock score average + 30% overall accuracy + 20% syllabus topic coverage
        val weighted = (mockScoreAvg * 0.5f) + (mcqAcc * 0.3f) + (coverage * 0.2f)
        weighted.toInt().coerceIn(0, 100)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 20)

    fun startPastPaperExam(year: String? = null, subjectId: String? = null) {
        timerJob?.cancel()
        val allPast = repository.getAllPastPapers()
        val filtered = allPast.filter { pp ->
            (year == null || pp.year.contains(year, ignoreCase = true)) &&
            (subjectId == null || repository.getSubjects().find { it.id == subjectId }?.topics?.any { t -> t.pastPapers.any { it.id == pp.id } } == true)
        }

        val questions = (if (filtered.isNotEmpty()) filtered else allPast).map { pp ->
            val subName = repository.getSubjects().find { s -> s.topics.any { t -> t.pastPapers.any { it.id == pp.id } } }?.name ?: "LAW-GAT"
            QuizQuestion(
                id = pp.id,
                question = pp.question,
                options = pp.options,
                correctIndex = pp.correctIndex,
                explanation = pp.explanation,
                citation = pp.citation,
                distractorRationales = pp.distractorRationales,
                subjectName = subName,
                isPastPaper = true,
                pastPaperYear = pp.year
            )
        }.shuffled()

        val count = questions.size.coerceAtMost(30)
        val timeLimit = (count * 72) // 72 seconds per MCQ

        _activeQuiz.value = QuizState(
            quizType = QuizType.PAST_PAPER_YEAR,
            subjectId = subjectId,
            questions = questions.take(count),
            secondsRemaining = timeLimit,
            totalSecondsAllocated = timeLimit,
            isFinished = false,
            passingThreshold = 50
        )

        navigateTo(Screen.ActiveQuizRun(QuizType.PAST_PAPER_YEAR, subjectId))
        startTimer()
    }

    // Bookmarked item check mapping
    fun isItemIdBookmarked(id: String): Flow<Boolean> = repository.isBookmarkedFlow(id)

    // --- BOOKMARK MUTATIONS ---
    fun toggleBookmark(id: String, type: String, itemId: String, title: String, subtitle: String) {
        viewModelScope.launch {
            repository.toggleBookmark(id, type, itemId, title, subtitle)
        }
    }

    // --- TOPIC STATUS MUTATIONS ---
    fun setTopicCompletedState(topicId: String, subjectId: String, completed: Boolean) {
        viewModelScope.launch {
            repository.setTopicCompleted(topicId, subjectId, completed)
        }
    }

    // --- MCQ PROGRESSIVE UPDATE ---
    fun submitIndividualMcq(mcqId: String, selectedIndex: Int, correctIndex: Int, confidence: QuestionConfidence? = null) {
        viewModelScope.launch {
            repository.saveAnswer(mcqId, selectedIndex, selectedIndex == correctIndex, confidence)
        }
    }

    // --- ACTIVE TIMED QUIZ RUNNING ENGINE ---
    private val _activeQuiz = MutableStateFlow<QuizState?>(null)
    val activeQuiz: StateFlow<QuizState?> = _activeQuiz.asStateFlow()

    private var timerJob: Job? = null

    // Helper to gather all questions across all subjects
    private fun getAllQuizQuestionsPool(): List<QuizQuestion> {
        val pool = mutableListOf<QuizQuestion>()
        repository.getSubjects().forEach { sub ->
            sub.topics.forEach { topic ->
                topic.mcqs.forEach { mcq ->
                    pool.add(
                        QuizQuestion(
                            id = mcq.id,
                            question = mcq.question,
                            options = mcq.options,
                            correctIndex = mcq.correctIndex,
                            explanation = mcq.explanation,
                            citation = mcq.citation,
                            distractorRationales = mcq.distractorRationales,
                            subjectName = sub.name,
                            isPastPaper = false
                        )
                    )
                }
                topic.pastPapers.forEach { pp ->
                    pool.add(
                        QuizQuestion(
                            id = pp.id,
                            question = pp.question,
                            options = pp.options,
                            correctIndex = pp.correctIndex,
                            explanation = pp.explanation,
                            citation = pp.citation,
                            distractorRationales = pp.distractorRationales,
                            subjectName = sub.name,
                            isPastPaper = true,
                            pastPaperYear = pp.year
                        )
                    )
                }
            }
        }
        return pool
    }

    // --- 1. START DIAGNOSTIC ASSESSMENT ---
    fun startDiagnosticQuiz() {
        timerJob?.cancel()
        val subjects = repository.getSubjects()
        val diagnosticQuestions = mutableListOf<QuizQuestion>()

        // Take 1-2 questions from each subject module for a balanced 15-question diagnostic
        subjects.forEach { sub ->
            val subQuestions = mutableListOf<QuizQuestion>()
            sub.topics.forEach { topic ->
                topic.mcqs.forEach { mcq ->
                    subQuestions.add(
                        QuizQuestion(
                            id = mcq.id,
                            question = mcq.question,
                            options = mcq.options,
                            correctIndex = mcq.correctIndex,
                            explanation = mcq.explanation,
                            citation = mcq.citation,
                            distractorRationales = mcq.distractorRationales,
                            subjectName = sub.name,
                            isPastPaper = false
                        )
                    )
                }
            }
            diagnosticQuestions.addAll(subQuestions.shuffled().take(2))
        }

        val finalQuestions = diagnosticQuestions.shuffled().take(15)
        val timeLimitSeconds = 15 * 60

        _activeQuiz.value = QuizState(
            quizType = QuizType.DIAGNOSTIC,
            subjectId = null,
            questions = finalQuestions,
            secondsRemaining = timeLimitSeconds,
            totalSecondsAllocated = timeLimitSeconds,
            isFinished = false,
            passingThreshold = 50
        )

        navigateTo(Screen.ActiveQuizRun(QuizType.DIAGNOSTIC, null))
        startTimer()
    }

    // --- 2. START HEC 100-MARK WEIGHTED MOCK EXAM ---
    fun startHecWeightedMock(questionCount: Int = 100, durationMinutes: Int = 120) {
        timerJob?.cancel()
        val allPool = getAllQuizQuestionsPool()
        val weightedQuestions = mutableListOf<QuizQuestion>()

        val subjects = repository.getSubjects()
        val cpcQuestions = allPool.filter { it.subjectName.contains("Civil Procedure", ignoreCase = true) }.shuffled()
        val qsoQuestions = allPool.filter { it.subjectName.contains("Evidence", ignoreCase = true) || it.subjectName.contains("Qanoon", ignoreCase = true) || it.subjectName.contains("Shahadat", ignoreCase = true) }.shuffled()
        val constQuestions = allPool.filter { it.subjectName.contains("Constitution", ignoreCase = true) && !it.subjectName.contains("History", ignoreCase = true) }.shuffled()
        val ppcQuestions = allPool.filter { it.subjectName.contains("Penal Code", ignoreCase = true) }.shuffled()
        val crpcQuestions = allPool.filter { it.subjectName.contains("Criminal Procedure", ignoreCase = true) }.shuffled()
        val ethicsQuestions = allPool.filter { it.subjectName.contains("Ethics", ignoreCase = true) }.shuffled()
        val constHistQuestions = allPool.filter { it.subjectName.contains("History", ignoreCase = true) }.shuffled()
        val intLawQuestions = allPool.filter { it.subjectName.contains("International", ignoreCase = true) }.shuffled()
        val englishJurQuestions = allPool.filter { it.subjectName.contains("English Jurisprudence", ignoreCase = true) || it.subjectName.contains("Jurisprudence", ignoreCase = true) }.shuffled()
        val islamicJurQuestions = allPool.filter { it.subjectName.contains("Islamic Jurisprudence", ignoreCase = true) || it.subjectName.contains("Islamic", ignoreCase = true) }.shuffled()

        if (questionCount >= 50) {
            // Full scale or half scale proportional
            val factor = questionCount / 100f
            weightedQuestions.addAll(cpcQuestions.take((20 * factor).toInt().coerceAtLeast(4)))
            weightedQuestions.addAll(qsoQuestions.take((20 * factor).toInt().coerceAtLeast(4)))
            weightedQuestions.addAll(constQuestions.take((10 * factor).toInt().coerceAtLeast(2)))
            weightedQuestions.addAll(ppcQuestions.take((10 * factor).toInt().coerceAtLeast(2)))
            weightedQuestions.addAll(crpcQuestions.take((10 * factor).toInt().coerceAtLeast(2)))
            weightedQuestions.addAll(ethicsQuestions.take((10 * factor).toInt().coerceAtLeast(2)))
            weightedQuestions.addAll(constHistQuestions.take((5 * factor).toInt().coerceAtLeast(1)))
            weightedQuestions.addAll(intLawQuestions.take((5 * factor).toInt().coerceAtLeast(1)))
            weightedQuestions.addAll(englishJurQuestions.take((5 * factor).toInt().coerceAtLeast(1)))
            weightedQuestions.addAll(islamicJurQuestions.take((5 * factor).toInt().coerceAtLeast(1)))
        }

        // Fill any gap to reach target count
        val remainingNeeded = questionCount - weightedQuestions.size
        if (remainingNeeded > 0) {
            val unused = allPool.filter { q -> weightedQuestions.none { it.id == q.id } }.shuffled()
            weightedQuestions.addAll(unused.take(remainingNeeded))
        }

        val finalQuestions = weightedQuestions.shuffled().take(questionCount)
        val timeLimitSeconds = durationMinutes * 60

        _activeQuiz.value = QuizState(
            quizType = QuizType.HEC_FULL_MOCK,
            subjectId = null,
            questions = finalQuestions,
            secondsRemaining = timeLimitSeconds,
            totalSecondsAllocated = timeLimitSeconds,
            isFinished = false,
            passingThreshold = 50
        )

        navigateTo(Screen.ActiveQuizRun(QuizType.HEC_FULL_MOCK, null))
        startTimer()
    }

    // --- 3. START 15-MINUTE WEAK-AREA RESCUE SESSION ---
    fun start15MinuteRescueSession() {
        timerJob?.cancel()
        val reviewQueue = revisionQueueQuestions.value
        val pool = getAllQuizQuestionsPool()

        val rescueQuestions = if (reviewQueue.isNotEmpty()) {
            val prioritized = reviewQueue.shuffled().take(10).toMutableList()
            if (prioritized.size < 10) {
                val fillers = pool.filter { q -> prioritized.none { it.id == q.id } }.shuffled()
                prioritized.addAll(fillers.take(10 - prioritized.size))
            }
            prioritized
        } else {
            // Pick 10 high-yield CPC and Evidence questions
            pool.filter { it.subjectName.contains("Civil", ignoreCase = true) || it.subjectName.contains("Evidence", ignoreCase = true) }
                .shuffled()
                .take(10)
        }

        val timeLimitSeconds = 15 * 60

        _activeQuiz.value = QuizState(
            quizType = QuizType.RESCUE_15MIN,
            subjectId = null,
            questions = rescueQuestions,
            secondsRemaining = timeLimitSeconds,
            totalSecondsAllocated = timeLimitSeconds,
            isFinished = false,
            passingThreshold = 50
        )

        navigateTo(Screen.ActiveQuizRun(QuizType.RESCUE_15MIN, null))
        startTimer()
    }

    // --- 4. GENERAL QUIZ RUNNER ---
    fun startQuiz(type: QuizType, subjectId: String? = null, questionCount: Int = 15, timeLimitMinutes: Int = 15, passingPct: Int = 50) {
        if (type == QuizType.HEC_FULL_MOCK) {
            startHecWeightedMock(questionCount, timeLimitMinutes)
            return
        }
        if (type == QuizType.DIAGNOSTIC) {
            startDiagnosticQuiz()
            return
        }
        if (type == QuizType.RESCUE_15MIN) {
            start15MinuteRescueSession()
            return
        }

        timerJob?.cancel()
        
        val questionsList = mutableListOf<QuizQuestion>()
        val subjectsToQuery = if (subjectId != null) {
            listOfNotNull(repository.getSubjectById(subjectId))
        } else {
            repository.getSubjects()
        }

        subjectsToQuery.forEach { sub ->
            sub.topics.forEach { topic ->
                topic.mcqs.forEach { mcq ->
                    questionsList.add(
                        QuizQuestion(
                            id = mcq.id,
                            question = mcq.question,
                            options = mcq.options,
                            correctIndex = mcq.correctIndex,
                            explanation = mcq.explanation,
                            citation = mcq.citation,
                            distractorRationales = mcq.distractorRationales,
                            subjectName = sub.name,
                            isPastPaper = false
                        )
                    )
                }
                topic.pastPapers.forEach { pp ->
                    questionsList.add(
                        QuizQuestion(
                            id = pp.id,
                            question = pp.question,
                            options = pp.options,
                            correctIndex = pp.correctIndex,
                            explanation = pp.explanation,
                            citation = pp.citation,
                            distractorRationales = pp.distractorRationales,
                            subjectName = sub.name,
                            isPastPaper = true,
                            pastPaperYear = pp.year
                        )
                    )
                }
            }
        }

        questionsList.shuffle()
        val finalQuestions = when (type) {
            QuizType.MOCK_TEST -> questionsList.take(questionCount)
            QuizType.DAILY_QUIZ -> questionsList.take(5)
            QuizType.PRACTICE -> questionsList.take(10)
            else -> questionsList.take(questionCount)
        }

        val secondsLimit = when (type) {
            QuizType.MOCK_TEST -> timeLimitMinutes * 60
            QuizType.DAILY_QUIZ -> 3 * 60
            QuizType.PRACTICE -> 10 * 60
            else -> timeLimitMinutes * 60
        }

        _activeQuiz.value = QuizState(
            quizType = type,
            subjectId = subjectId,
            questions = finalQuestions,
            secondsRemaining = secondsLimit,
            totalSecondsAllocated = secondsLimit,
            isFinished = false,
            passingThreshold = passingPct
        )

        navigateTo(Screen.ActiveQuizRun(type, subjectId))
        startTimer()
    }

    private fun startTimer() {
        val current = _activeQuiz.value ?: return
        if (current.questions.isEmpty()) return

        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val state = _activeQuiz.value ?: break
                if (state.isFinished) break

                if (state.secondsRemaining <= 1) {
                    _activeQuiz.value = state.copy(secondsRemaining = 0)
                    finishQuiz()
                    break
                } else {
                    _activeQuiz.value = state.copy(secondsRemaining = state.secondsRemaining - 1)
                }
            }
        }
    }

    fun answerQuizQuestion(questionId: String, chosenIndex: Int) {
        val current = _activeQuiz.value ?: return
        val updatedAnswers = current.selectedAnswers.toMutableMap()
        updatedAnswers[questionId] = chosenIndex
        _activeQuiz.value = current.copy(selectedAnswers = updatedAnswers)
    }

    fun setQuestionConfidence(questionId: String, confidence: QuestionConfidence) {
        val current = _activeQuiz.value ?: return
        val updatedConfidences = current.questionConfidences.toMutableMap()
        updatedConfidences[questionId] = confidence
        _activeQuiz.value = current.copy(questionConfidences = updatedConfidences)
    }

    fun toggleQuestionFlag(questionId: String) {
        val current = _activeQuiz.value ?: return
        val updatedFlags = current.flaggedQuestionIds.toMutableSet()
        val willFlag = if (updatedFlags.contains(questionId)) {
            updatedFlags.remove(questionId)
            false
        } else {
            updatedFlags.add(questionId)
            true
        }
        _activeQuiz.value = current.copy(flaggedQuestionIds = updatedFlags)

        viewModelScope.launch {
            repository.toggleFlagQuestion(questionId, willFlag)
        }
    }

    fun reportQuestionIssue(questionId: String, stem: String, category: String, comment: String) {
        viewModelScope.launch {
            repository.reportQuestionIssue(questionId, stem, category, comment)
        }
    }

    fun nextQuizQuestion() {
        val current = _activeQuiz.value ?: return
        if (current.currentIndex < current.questions.lastIndex) {
            _activeQuiz.value = current.copy(currentIndex = current.currentIndex + 1)
        }
    }

    fun previousQuizQuestion() {
        val current = _activeQuiz.value ?: return
        if (current.currentIndex > 0) {
            _activeQuiz.value = current.copy(currentIndex = current.currentIndex - 1)
        }
    }

    fun jumpToQuestion(index: Int) {
        val current = _activeQuiz.value ?: return
        if (index in current.questions.indices) {
            _activeQuiz.value = current.copy(currentIndex = index)
        }
    }

    fun finishQuiz() {
        timerJob?.cancel()
        val current = _activeQuiz.value ?: return
        if (current.isFinished) return

        // Calculate score
        var correctCount = 0
        current.questions.forEach { q ->
            val chosen = current.selectedAnswers[q.id]
            val confidence = current.questionConfidences[q.id]
            if (chosen == q.correctIndex) {
                correctCount++
                viewModelScope.launch {
                    repository.saveAnswer(q.id, chosen, true, confidence)
                }
            } else if (chosen != null) {
                viewModelScope.launch {
                    repository.saveAnswer(q.id, chosen, false, confidence)
                }
            }
        }

        val pct = if (current.questions.isNotEmpty()) {
            (correctCount.toFloat() / current.questions.size) * 100f
        } else {
            0f
        }

        val rating = when {
            pct >= 85 -> QuizRating(correctCount, current.questions.size, pct, "🏆", "Distinguished! LAW-GAT Ready")
            pct >= current.passingThreshold -> QuizRating(correctCount, current.questions.size, pct, "⚔️", "Passed! Official Threshold Met (≥50%)")
            else -> QuizRating(correctCount, current.questions.size, pct, "📚", "Unsatisfied! Target Weak Areas in Revision")
        }

        _activeQuiz.value = current.copy(
            isFinished = true,
            ratingResult = rating
        )

        // Save into Room History
        viewModelScope.launch {
            repository.saveQuizResult(
                testType = current.quizType.name,
                subjectId = current.subjectId,
                score = correctCount,
                total = current.questions.size
            )

            if (current.quizType == QuizType.DIAGNOSTIC) {
                repository.updateDiagnosticResult(correctCount, current.questions.size)
            }
        }
    }

    fun resetQuizState() {
        timerJob?.cancel()
        _activeQuiz.value = null
    }

    fun startPracticeQuizWithQuestions(questionsToUse: List<QuizQuestion>) {
        timerJob?.cancel()
        val finalQuestions = questionsToUse.shuffled()
        
        _activeQuiz.value = QuizState(
            quizType = QuizType.PRACTICE,
            subjectId = null,
            questions = finalQuestions,
            secondsRemaining = 10 * 60,
            totalSecondsAllocated = 10 * 60,
            isFinished = false,
            passingThreshold = 50
        )
        
        navigateTo(Screen.ActiveQuizRun(QuizType.PRACTICE, null))
        startTimer()
    }

    fun startWeakAreasPracticeQuiz(topicId: String? = null) {
        timerJob?.cancel()
        
        val questionsToUse = if (topicId != null) {
            val matchedArea = weakAreas.value.find { it.topic.id == topicId }
            matchedArea?.questions?.shuffled() ?: emptyList()
        } else {
            weakAreas.value.flatMap { it.questions }.distinctBy { it.id }.shuffled()
        }
        
        val finalQuestions = questionsToUse.take(10)
        
        _activeQuiz.value = QuizState(
            quizType = QuizType.PRACTICE,
            subjectId = null,
            questions = finalQuestions,
            secondsRemaining = 10 * 60,
            totalSecondsAllocated = 10 * 60,
            isFinished = false,
            passingThreshold = 50
        )
        
        navigateTo(Screen.ActiveQuizRun(QuizType.PRACTICE, null))
        startTimer()
    }

    // --- STUDY PLAN ACTIONS ---
    fun selectStudyPlan(planType: StudyPlanType, targetExamDate: String = "Upcoming LAW-GAT Exam") {
        viewModelScope.launch {
            repository.saveStudyPlan(planType, targetExamDate)
        }
    }

    fun advanceStudyPlanDay() {
        viewModelScope.launch {
            repository.advanceStudyPlanDay()
        }
    }

    fun clearStatsData() {
        viewModelScope.launch {
            repository.clearAllHistory()
            repository.clearSavedAnswers()
        }
    }

    private fun generateStudyPlanDays(planType: StudyPlanType): List<StudyPlanDay> {
        val days = mutableListOf<StudyPlanDay>()
        when (planType) {
            StudyPlanType.INTENSIVE_15_DAYS -> {
                days.add(StudyPlanDay(1, "CPC Jurisdiction & Res Judicata", "cpc", "cpc_01", "LESSON_AND_PRACTICE", 45, "Study Sections 9-11 and solve 10 MCQs on Competency."))
                days.add(StudyPlanDay(2, "Pleadings & Plaint (Order 6 & 7)", "cpc", "cpc_02", "LESSON_AND_PRACTICE", 45, "Review Rule 17 Amendment of Pleadings and Rejection of Plaint."))
                days.add(StudyPlanDay(3, "Written Statement & Set-off (Order 8)", "cpc", "cpc_03", "LESSON_AND_PRACTICE", 40, "Analyze time limits to file Written Statement and Counter-claims."))
                days.add(StudyPlanDay(4, "Relevancy of Facts (QSO Arts 18-29)", "qanoon_shahadat", "qs_01", "LESSON_AND_PRACTICE", 45, "Master Admissions, Confessions, and Exclusionary Rules."))
                days.add(StudyPlanDay(5, "Competency of Witnesses & Tazkiya", "qanoon_shahadat", "qs_02", "LESSON_AND_PRACTICE", 40, "Learn Article 3 Competency, Article 17 Number of Witnesses."))
                days.add(StudyPlanDay(6, "High-Yield 40% Milestone Mock", "cpc", "cpc_01", "MOCK_EXAM", 50, "Sit for a 30-Question CPC & Evidence Weighted Assessment."))
                days.add(StudyPlanDay(7, "PPC General Explanations & Defenses", "ppc", "ppc_01", "LESSON_AND_PRACTICE", 45, "Study Private Defense (Sec 96-106) and Insanity/Infancy."))
                days.add(StudyPlanDay(8, "PPC Qatl & Hurt Provisions", "ppc", "ppc_02", "LESSON_AND_PRACTICE", 45, "Focus on Qatl-i-Amd (Sec 302), Qatl-i-Shibh-i-Amd, and Diyat."))
                days.add(StudyPlanDay(9, "CrPC FIR & Police Investigation", "crpc", "crpc_01", "LESSON_AND_PRACTICE", 45, "Review Sec 154 (FIR), Sec 161 Statements, and Sec 173 Challan."))
                days.add(StudyPlanDay(10, "CrPC Bail Provisions (Sec 496-498)", "crpc", "crpc_02", "LESSON_AND_PRACTICE", 45, "Distinguish Bailable vs Non-Bailable and Pre-Arrest Protective Bail."))
                days.add(StudyPlanDay(11, "Constitution Fundamental Rights (Arts 8-28)", "const_law", "cl_02", "LESSON_AND_PRACTICE", 45, "Memorize Articles 9, 10-A (Fair Trial), 19, and 25 (Equality)."))
                days.add(StudyPlanDay(12, "Supreme Court & Writ Jurisdiction", "const_law", "const_judicature", "LESSON_AND_PRACTICE", 45, "Differentiate Art 184(3) Original SC from Art 199 High Court Writs."))
                days.add(StudyPlanDay(13, "Professional Ethics & Bar Conduct Rules", "canons_ethics", "ce_01", "LESSON_AND_PRACTICE", 40, "Read Duties of Advocates towards Court, Client, and Opponents."))
                days.add(StudyPlanDay(14, "Jurisprudence & Public International Law", "eng_jurisp", "ej_01", "LESSON_AND_PRACTICE", 40, "Review Salmond Sources of Law, Custom, and ICJ Statute Art 38."))
                days.add(StudyPlanDay(15, "Official Full 100-Mark LAW-GAT Simulation", "cpc", "cpc_01", "MOCK_EXAM", 120, "Sit the authentic 100-MCQ timed exam under official test conditions."))
            }
            StudyPlanType.STANDARD_30_DAYS -> {
                days.add(StudyPlanDay(1, "Constitution Preamble & Objectives Resolution", "const_law", "cl_01", "LESSON_AND_PRACTICE", 30, "Sovereignty of Allah, sacred trust, and federal democratic structure."))
                days.add(StudyPlanDay(2, "Fundamental Rights Part I (Articles 8-18)", "const_law", "cl_02", "LESSON_AND_PRACTICE", 30, "Security of person, safeguards on arrest, and fair trial (Art 10-A)."))
                days.add(StudyPlanDay(3, "Fundamental Rights Part II (Articles 19-28)", "const_law", "cl_02", "LESSON_AND_PRACTICE", 30, "Freedom of speech, religion, and equality before law (Art 25)."))
                days.add(StudyPlanDay(4, "The Parliament (Articles 50-89)", "const_law", "const_parliament", "LESSON_AND_PRACTICE", 30, "Composition of NA and Senate, Money Bills, and quorum rules."))
                days.add(StudyPlanDay(5, "The Judicature & Supreme Court (Arts 175-191)", "const_law", "const_judicature", "LESSON_AND_PRACTICE", 30, "Art 184(3) Original jurisdiction and advisory jurisdiction (Art 186)."))
                days.add(StudyPlanDay(6, "High Courts & Writ Jurisdiction (Art 199)", "const_law", "const_judicature", "LESSON_AND_PRACTICE", 30, "Writs of Habeas Corpus, Mandamus, Prohibition, Quo Warranto, Certiorari."))
                days.add(StudyPlanDay(7, "Constitutional History of Pakistan", "const_history", "ch_01", "LESSON_AND_PRACTICE", 30, "Government of India Act 1935, 1956/1962 Constitutions, Maulvi Tamizuddin case."))
                days.add(StudyPlanDay(8, "Public International Law Foundations", "intl_law", "il_01", "LESSON_AND_PRACTICE", 30, "Sources of International Law (ICJ Art 38), Treaties, Custom, UN Organs."))
                days.add(StudyPlanDay(9, "English Jurisprudence: Schools of Law", "eng_jurisp", "ej_01", "LESSON_AND_PRACTICE", 30, "Analytical, Historical, Natural, and Sociological schools (Austin, Salmond)."))
                days.add(StudyPlanDay(10, "English Jurisprudence: Sources & Legal Rights", "eng_jurisp", "ej_02", "LESSON_AND_PRACTICE", 30, "Legislation, Precedent (Stare Decisis), Custom, Ownership, and Possession."))
                days.add(StudyPlanDay(11, "Islamic Jurisprudence: Primary Sources", "islamic_jurisp", "ij_01", "LESSON_AND_PRACTICE", 30, "Quran, Sunnah, Ijma (Consensus), and Qiyas (Analogical Deduction)."))
                days.add(StudyPlanDay(12, "Islamic Jurisprudence: Secondary Concepts", "islamic_jurisp", "ij_02", "LESSON_AND_PRACTICE", 30, "Ijtihad, Istihsan, Maslahah Mursalah, and Hukm Shari."))
                days.add(StudyPlanDay(13, "First Comprehensive Milestone Mock", "const_law", "cl_01", "MOCK_EXAM", 60, "Evaluate Constitutional, International Law, and Jurisprudence topics."))
                days.add(StudyPlanDay(14, "CPC: Jurisdiction & Place of Suing (Sec 9-20)", "cpc", "cpc_01", "LESSON_AND_PRACTICE", 35, "Inherent powers (Sec 151), Res Sub-Judice (Sec 10), Res Judicata (Sec 11)."))
                days.add(StudyPlanDay(15, "CPC: Institution of Suits & Summons (Orders 1-5)", "cpc", "cpc_01", "LESSON_AND_PRACTICE", 35, "Parties to suits, joinder, non-joinder, and modes of serving summons."))
                days.add(StudyPlanDay(16, "CPC: Pleadings, Plaint & Written Statement (Orders 6-8)", "cpc", "cpc_02", "LESSON_AND_PRACTICE", 35, "Order 6 Rule 17 Amendment, Order 7 Rule 11 Rejection of Plaint."))
                days.add(StudyPlanDay(17, "CPC: Appearance, Discovery & Issues (Orders 9, 11, 14)", "cpc", "cpc_03", "LESSON_AND_PRACTICE", 35, "Ex-parte decrees (Order 9 Rule 13), Framing of Issues by Court."))
                days.add(StudyPlanDay(18, "CPC: Temporary Injunctions & Interlocutory Orders (Order 39)", "cpc", "cpc_04", "LESSON_AND_PRACTICE", 35, "Three ingredients for injunction: Prima facie case, irreparable loss, balance of convenience."))
                days.add(StudyPlanDay(19, "CPC: Execution, Appeals, Review & Revision (Sec 96, 114, 115)", "cpc", "cpc_05", "LESSON_AND_PRACTICE", 35, "Distinction between Appeal, Review (Order 47), and High Court Revision (Sec 115)."))
                days.add(StudyPlanDay(20, "QSO: Relevancy of Facts & Admissions (Articles 18-29)", "qanoon_shahadat", "qs_01", "LESSON_AND_PRACTICE", 35, "Confessions before Police (Art 38-39), Dying Declaration (Art 46)."))
                days.add(StudyPlanDay(21, "QSO: Primary & Secondary Evidence (Articles 72-89)", "qanoon_shahadat", "qs_02", "LESSON_AND_PRACTICE", 35, "Proof of documents by primary evidence, conditions for secondary evidence."))
                days.add(StudyPlanDay(22, "QSO: Burden of Proof & Estoppel (Articles 114-129)", "qanoon_shahadat", "qs_03", "LESSON_AND_PRACTICE", 35, "Burden on prosecution in criminal trial, Estoppel rule (Article 114)."))
                days.add(StudyPlanDay(23, "QSO: Examination of Witnesses (Articles 130-161)", "qanoon_shahadat", "qs_04", "LESSON_AND_PRACTICE", 35, "Examination-in-Chief, Cross-Examination, Re-Examination, Leading questions."))
                days.add(StudyPlanDay(24, "PPC: General Exceptions & Abetment (Sec 76-120B)", "ppc", "ppc_01", "LESSON_AND_PRACTICE", 35, "Mistake of fact vs law, Right of private defense, Criminal conspiracy."))
                days.add(StudyPlanDay(25, "PPC: Offenses Against Human Body & Property", "ppc", "ppc_02", "LESSON_AND_PRACTICE", 35, "Qatl-i-Amd (Sec 302), Hurt classifications, Theft (Sec 378), Robbery, Dacoity."))
                days.add(StudyPlanDay(26, "CrPC: Arrest, Search & Investigation (Sec 46-173)", "crpc", "crpc_01", "LESSON_AND_PRACTICE", 35, "Arrest without warrant, Search under Sec 103, Police report (Sec 173 Challan)."))
                days.add(StudyPlanDay(27, "CrPC: Jurisdiction, Charge & Trial (Sec 190-265)", "crpc", "crpc_02", "LESSON_AND_PRACTICE", 35, "Cognizance by Magistrate, Framing of Charge, Summary & Sessions trials."))
                days.add(StudyPlanDay(28, "CrPC: Bail Provisions & High Court Inherent Powers (Sec 496-561A)", "crpc", "crpc_03", "LESSON_AND_PRACTICE", 35, "Sec 497 Bailable/Non-bailable, Sec 498 Pre-arrest bail, Sec 561-A High Court powers."))
                days.add(StudyPlanDay(29, "Professional Ethics: Pakistan Bar Council Rules 1976", "canons_ethics", "ce_01", "LESSON_AND_PRACTICE", 35, "Canons of professional conduct, Advocate duties to Court, clients, and public."))
                days.add(StudyPlanDay(30, "Official Full 100-Mark LAW-GAT Final Mock", "cpc", "cpc_01", "MOCK_EXAM", 120, "100 Questions, 120 Minutes, exact HEC syllabus weighting."))
            }
            StudyPlanType.SELF_PACED -> {
                days.add(StudyPlanDay(1, "Diagnostic & Strengths Discovery", "const_law", "cl_01", "LESSON_AND_PRACTICE", 20, "Complete orientation questions and map out weakest areas."))
                days.add(StudyPlanDay(2, "CPC Order 6 & 7 Essentials", "cpc", "cpc_02", "LESSON_AND_PRACTICE", 25, "Pleadings, plaints, and vital amendments."))
                days.add(StudyPlanDay(3, "Evidence Relevancy & Confessions", "qanoon_shahadat", "qs_01", "LESSON_AND_PRACTICE", 25, "QSO Articles 18 to 39."))
                days.add(StudyPlanDay(4, "PPC Homicide & Defenses", "ppc", "ppc_02", "LESSON_AND_PRACTICE", 25, "Sec 302 and right of private defense."))
                days.add(StudyPlanDay(5, "CrPC Bail & Inherent Powers", "crpc", "crpc_02", "LESSON_AND_PRACTICE", 25, "Sec 497, 498, and 561-A."))
            }
        }
        return days
    }

    // --- ADMIN CRUD ACTIONS ---
    fun saveTopic(
        id: String?,
        subjectId: String,
        title: String,
        overview: String,
        keyConcepts: List<String>,
        examTips: List<String>,
        importantSections: List<SectionArticle>
    ) {
        viewModelScope.launch {
            val topicId = id ?: "top_cust_${System.currentTimeMillis()}"
            repository.saveCustomTopic(
                id = topicId,
                subjectId = subjectId,
                title = title,
                overview = overview,
                keyConcepts = keyConcepts,
                examTips = examTips,
                importantSections = importantSections
            )
        }
    }

    fun deleteTopic(topicId: String) {
        viewModelScope.launch {
            repository.deleteTopic(topicId)
        }
    }

    fun saveMcq(
        id: String?,
        topicId: String,
        subjectId: String,
        question: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String,
        citation: String
    ) {
        viewModelScope.launch {
            val mcqId = id ?: "mcq_cust_${System.currentTimeMillis()}"
            repository.saveCustomMcq(
                id = mcqId,
                topicId = topicId,
                subjectId = subjectId,
                question = question,
                options = options,
                correctIndex = correctIndex,
                explanation = explanation,
                citation = citation
            )
        }
    }

    fun deleteMcq(mcqId: String) {
        viewModelScope.launch {
            repository.deleteMcq(mcqId)
        }
    }

    fun savePastPaper(
        id: String?,
        year: String,
        subjectId: String,
        question: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String,
        citation: String
    ) {
        viewModelScope.launch {
            val ppId = id ?: "pp_cust_${System.currentTimeMillis()}"
            repository.saveCustomPastPaper(
                id = ppId,
                year = year,
                subjectId = subjectId,
                question = question,
                options = options,
                correctIndex = correctIndex,
                explanation = explanation,
                citation = citation
            )
        }
    }

    fun deletePastPaper(pastPaperId: String) {
        viewModelScope.launch {
            repository.deletePastPaper(pastPaperId)
        }
    }

    fun saveFlashcard(
        id: String?,
        subjectId: String,
        sectionRef: String,
        title: String,
        keyRule: String,
        fullExplanation: String,
        mnemonicTip: String,
        landmarkCitation: String
    ) {
        viewModelScope.launch {
            val fcId = id ?: "fc_cust_${System.currentTimeMillis()}"
            repository.saveCustomFlashcard(
                id = fcId,
                subjectId = subjectId,
                sectionRef = sectionRef,
                title = title,
                keyRule = keyRule,
                fullExplanation = fullExplanation,
                mnemonicTip = mnemonicTip,
                landmarkCitation = landmarkCitation
            )
        }
    }

    fun deleteFlashcard(flashcardId: String) {
        viewModelScope.launch {
            repository.deleteFlashcard(flashcardId)
        }
    }

    fun saveVideoLecture(
        id: String?,
        topicId: String,
        subjectId: String,
        title: String,
        youtubeUrlOrId: String,
        instructor: String,
        durationLabel: String,
        description: String,
        orderIndex: Int = 0
    ) {
        viewModelScope.launch {
            val lectureId = id ?: "vid_cust_${System.currentTimeMillis()}"
            repository.saveCustomVideoLecture(
                id = lectureId,
                topicId = topicId,
                subjectId = subjectId,
                title = title,
                youtubeUrlOrId = youtubeUrlOrId,
                instructor = instructor,
                durationLabel = durationLabel,
                description = description,
                orderIndex = orderIndex
            )
        }
    }

    fun deleteVideoLecture(lecture: VideoLecture) {
        viewModelScope.launch {
            repository.deleteVideoLecture(lecture)
        }
    }

    fun toggleLectureWatched(lecture: VideoLecture, watched: Boolean) {
        viewModelScope.launch {
            repository.setLectureWatched(lecture, watched)
        }
    }

    fun resolveReportedIssue(issueId: String) {
        viewModelScope.launch {
            repository.resolveReportedIssue(issueId)
        }
    }

    fun resetAllCustomContent() {
        viewModelScope.launch {
            repository.resetAllContentToDefaults()
        }
    }
}

// Search result tuple representing metadata about matched item
data class TopicSearchResult(
    val subject: Subject,
    val topic: Topic,
    val matchedField: String
)
