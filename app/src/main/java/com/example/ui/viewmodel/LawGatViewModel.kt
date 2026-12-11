package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.*
import com.example.data.model.*
import com.example.data.repository.LawGatRepository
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
    object SavedBookmarks : Screen
    object Statistics : Screen
    object SearchScreen : Screen
}

enum class QuizType {
    MOCK_TEST, DAILY_QUIZ, PRACTICE
}

data class QuizState(
    val id: String = UUID.randomUUID().toString(),
    val quizType: QuizType,
    val subjectId: String? = null,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswers: Map<String, Int> = emptyMap(), // questionId -> chosenIndex
    val secondsRemaining: Int = 0,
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

    // --- NAVIGATION ---
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Home)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val backStack = mutableListOf<Screen>()

    fun navigateTo(screen: Screen) {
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
    private val _themeMode = MutableStateFlow(AppThemeMode.DARK) // Premium Dark vibe default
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

    // --- REACTOR FLOWS ---
    val completedTopics: StateFlow<List<CompletedTopicEntity>> = repository.completedTopics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizHistory: StateFlow<List<UserQuizHistoryEntity>> = repository.quizHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedMcqAnswers: StateFlow<List<SavedAnswerEntity>> = repository.savedAnswers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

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
    fun submitIndividualMcq(mcqId: String, selectedIndex: Int, correctIndex: Int) {
        viewModelScope.launch {
            repository.saveAnswer(mcqId, selectedIndex, selectedIndex == correctIndex)
        }
    }

    // --- ACTIVE TIMED QUIZ RUNNING ENGINE ---
    private val _activeQuiz = MutableStateFlow<QuizState?>(null)
    val activeQuiz: StateFlow<QuizState?> = _activeQuiz.asStateFlow()

    private var timerJob: Job? = null

    fun startQuiz(type: QuizType, subjectId: String? = null, questionCount: Int = 15, timeLimitMinutes: Int = 15, passingPct: Int = 50) {
        timerJob?.cancel()
        
        // Pick questions based on rules
        val questionsList = mutableListOf<QuizQuestion>()
        val subjectsToQuery = if (subjectId != null) {
            listOfNotNull(repository.getSubjectById(subjectId))
        } else {
            repository.getSubjects()
        }

        // Gather all MCQs and past papers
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
                            subjectName = sub.name,
                            isPastPaper = true,
                            pastPaperYear = pp.year
                        )
                    )
                }
            }
        }

        // Shuffle and limit standard numbers:
        // Mock test: questionCount questions, timeLimitMinutes minutes
        // Daily quiz: 5 random questions, 3 minutes
        // Practice: all available (shuffled)
        questionsList.shuffle()
        val finalQuestions = when (type) {
            QuizType.MOCK_TEST -> questionsList.take(questionCount)
            QuizType.DAILY_QUIZ -> questionsList.take(5)
            QuizType.PRACTICE -> questionsList.take(10)
        }

        val secondsLimit = when (type) {
            QuizType.MOCK_TEST -> timeLimitMinutes * 60
            QuizType.DAILY_QUIZ -> 3 * 60
            QuizType.PRACTICE -> 10 * 60
        }

        _activeQuiz.value = QuizState(
            quizType = type,
            subjectId = subjectId,
            questions = finalQuestions,
            secondsRemaining = secondsLimit,
            isFinished = false,
            passingThreshold = passingPct
        )

        // Switch screen
        navigateTo(Screen.ActiveQuizRun(type, subjectId))

        if (finalQuestions.isEmpty()) {
            return
        }

        // Start timer countdown
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val current = _activeQuiz.value ?: break
                if (current.isFinished) break

                if (current.secondsRemaining <= 1) {
                    // Timeout!
                    _activeQuiz.value = current.copy(secondsRemaining = 0)
                    finishQuiz()
                    break
                } else {
                    _activeQuiz.value = current.copy(secondsRemaining = current.secondsRemaining - 1)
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
            if (chosen == q.correctIndex) {
                correctCount++
                // Update overall MCQ progress in database too!
                viewModelScope.launch {
                    repository.saveAnswer(q.id, chosen, true)
                }
            } else if (chosen != null) {
                viewModelScope.launch {
                    repository.saveAnswer(q.id, chosen, false)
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
            pct >= current.passingThreshold -> QuizRating(correctCount, current.questions.size, pct, "⚔️", "Passed! Keep polishing details")
            else -> QuizRating(correctCount, current.questions.size, pct, "📚", "Unsatisfied! Needs more revisions")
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
            isFinished = false,
            passingThreshold = 50
        )
        
        navigateTo(Screen.ActiveQuizRun(QuizType.PRACTICE, null))
        
        if (finalQuestions.isEmpty()) {
            return
        }
        
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val current = _activeQuiz.value ?: break
                if (current.isFinished) break

                if (current.secondsRemaining <= 1) {
                    _activeQuiz.value = current.copy(secondsRemaining = 0)
                    finishQuiz()
                    break
                } else {
                    _activeQuiz.value = current.copy(secondsRemaining = current.secondsRemaining - 1)
                }
            }
        }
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
            isFinished = false,
            passingThreshold = 50
        )
        
        navigateTo(Screen.ActiveQuizRun(QuizType.PRACTICE, null))
        
        if (finalQuestions.isEmpty()) {
            return
        }
        
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val current = _activeQuiz.value ?: break
                if (current.isFinished) break

                if (current.secondsRemaining <= 1) {
                    _activeQuiz.value = current.copy(secondsRemaining = 0)
                    finishQuiz()
                    break
                } else {
                    _activeQuiz.value = current.copy(secondsRemaining = current.secondsRemaining - 1)
                }
            }
        }
    }

    fun clearStatsData() {
        viewModelScope.launch {
            repository.clearAllHistory()
            repository.clearSavedAnswers()
        }
    }
}

// Search result tuple representing metadata about matched item
data class TopicSearchResult(
    val subject: Subject,
    val topic: Topic,
    val matchedField: String
)
