package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.remote.GeminiRepository
import com.example.data.repository.AcademyRepository
import com.example.ui.quiz.QuizEngineState
import com.example.ui.quiz.QuizEvaluator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MainUiState(
    val user: UserEntity? = null,
    val subscriptions: List<SubscriptionEntity> = emptyList(),
    val courses: List<CourseEntity> = emptyList(),
    val ebooks: List<EbookEntity> = emptyList(),
    val quizzes: List<QuizEntity> = emptyList(),
    val quizAttempts: List<QuizAttemptEntity> = emptyList(),
    val certificates: List<CertificateEntity> = emptyList(),
    val bookmarks: List<BookmarkEntity> = emptyList(),
    val userProgress: List<UserProgressEntity> = emptyList(),
    val offlineCache: List<OfflineCacheEntity> = emptyList(),
    val offlineCourses: List<CourseEntity> = emptyList(),
    val offlineEbooks: List<EbookEntity> = emptyList(),
    val activeCourse: CourseEntity? = null,
    val activeCourseLessons: List<LessonEntity> = emptyList(),
    val activeLesson: LessonEntity? = null,
    val activeEbook: EbookEntity? = null,
    val aiMessages: List<Pair<String, String>> = listOf(
        Pair("model", "Hello! I am Knowledge Academy AI Assistant. Ask me anything about your courses, lessons, quizzes, or study planning!")
    ),
    val isAiLoading: Boolean = false,
    val showPaywall: Boolean = false,
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val activePaymentGateway: String = "Paystack",
    val paymentSuccessMessage: String? = null,
    val quizEngineState: QuizEngineState = QuizEngineState.Idle
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AcademyDatabase.getDatabase(application)
    private val repository = AcademyRepository(db.academyDao())
    private val geminiRepo = GeminiRepository()
    private val converters = Converters()
    private var quizTimerJob: Job? = null

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initializeSeedData()
        }

        // Collect repository flows
        viewModelScope.launch {
            repository.user.collect { u -> _uiState.update { it.copy(user = u) } }
        }
        viewModelScope.launch {
            repository.courses.collect { c -> _uiState.update { it.copy(courses = c) } }
        }
        viewModelScope.launch {
            repository.ebooks.collect { e -> _uiState.update { it.copy(ebooks = e) } }
        }
        viewModelScope.launch {
            repository.quizzes.collect { q -> _uiState.update { it.copy(quizzes = q) } }
        }
        viewModelScope.launch {
            repository.certificates.collect { certs -> _uiState.update { it.copy(certificates = certs) } }
        }
        viewModelScope.launch {
            repository.subscriptions.collect { subs -> _uiState.update { it.copy(subscriptions = subs) } }
        }
        viewModelScope.launch {
            repository.quizAttempts.collect { att -> _uiState.update { it.copy(quizAttempts = att) } }
        }
        viewModelScope.launch {
            repository.bookmarks.collect { b -> _uiState.update { it.copy(bookmarks = b) } }
        }
        viewModelScope.launch {
            repository.userProgress.collect { p -> _uiState.update { it.copy(userProgress = p) } }
        }
        viewModelScope.launch {
            repository.offlineCache.collect { c -> _uiState.update { it.copy(offlineCache = c) } }
        }
        viewModelScope.launch {
            repository.offlineCourses.collect { oc -> _uiState.update { it.copy(offlineCourses = oc) } }
        }
        viewModelScope.launch {
            repository.offlineEbooks.collect { oe -> _uiState.update { it.copy(offlineEbooks = oe) } }
        }
    }

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCourse(course: CourseEntity) {
        _uiState.update { it.copy(activeCourse = course) }
        viewModelScope.launch {
            repository.getLessonsForCourse(course.id).collect { lessons ->
                _uiState.update { state ->
                    state.copy(
                        activeCourseLessons = lessons,
                        activeLesson = state.activeLesson ?: lessons.firstOrNull()
                    )
                }
            }
        }
    }

    fun selectLesson(lesson: LessonEntity) {
        _uiState.update { it.copy(activeLesson = lesson) }
    }

    fun saveLessonProgress(lessonId: String, note: String, completed: Boolean, playPos: Long) {
        viewModelScope.launch {
            repository.saveLessonNote(lessonId, note, completed, playPos)
        }
    }

    fun enrollInCourse(courseId: String) {
        viewModelScope.launch {
            if (_uiState.value.user?.isSubscribed != true) {
                _uiState.update { it.copy(showPaywall = true) }
            } else {
                repository.enrollInCourse(courseId)
            }
        }
    }

    fun selectEbook(ebook: EbookEntity) {
        if (_uiState.value.user?.isSubscribed != true) {
            _uiState.update { it.copy(showPaywall = true) }
        } else {
            _uiState.update { it.copy(activeEbook = ebook) }
        }
    }

    fun toggleCourseBookmark(course: CourseEntity) {
        viewModelScope.launch {
            repository.toggleCourseBookmark(
                courseId = course.id,
                currentBookmarked = course.isBookmarked,
                title = course.title,
                category = course.category,
                thumbnail = course.thumbnailResName
            )
        }
    }

    fun toggleCourseOfflineDownload(course: CourseEntity) {
        viewModelScope.launch {
            repository.toggleCourseOfflineCache(
                courseId = course.id,
                currentDownloaded = course.isDownloadedForOffline,
                title = course.title
            )
        }
    }

    fun toggleEbookOfflineDownload(ebook: EbookEntity) {
        viewModelScope.launch {
            repository.toggleEbookOfflineCache(
                ebookId = ebook.id,
                currentDownloaded = ebook.isDownloadedForOffline,
                title = ebook.title,
                fullText = ebook.sampleText
            )
        }
    }

    fun saveUserProgress(entityId: String, entityType: String, progressPercent: Int, playPosMs: Long = 0L, isCompleted: Boolean = false, notes: String = "") {
        viewModelScope.launch {
            repository.updateUserProgressRecord(entityId, entityType, progressPercent, playPosMs, isCompleted, notes)
        }
    }

    fun toggleEbookBookmark(ebookId: String, currentBookmarked: Boolean, progress: Int) {
        viewModelScope.launch {
            repository.toggleEbookBookmark(ebookId, currentBookmarked, progress)
        }
    }

    fun showPaywall(show: Boolean) {
        _uiState.update { it.copy(showPaywall = show) }
    }

    fun setPaymentGateway(gateway: String) {
        _uiState.update { it.copy(activePaymentGateway = gateway) }
    }

    fun processPayment() {
        viewModelScope.launch {
            val gateway = _uiState.value.activePaymentGateway
            repository.processSubscriptionPayment(gateway)
            _uiState.update {
                it.copy(
                    showPaywall = false,
                    paymentSuccessMessage = "Subscription activated via $gateway! ₦1,000 processed. All courses and e-books unlocked."
                )
            }
        }
    }

    fun clearPaymentMessage() {
        _uiState.update { it.copy(paymentSuccessMessage = null) }
    }

    fun switchRole(role: UserRole) {
        viewModelScope.launch {
            repository.switchUserRole(role)
        }
    }

    fun sendAiMessage(messageText: String) {
        if (messageText.isBlank()) return

        val updatedMessages = _uiState.value.aiMessages + Pair("user", messageText)
        _uiState.update { it.copy(aiMessages = updatedMessages, isAiLoading = true) }

        viewModelScope.launch {
            val history = updatedMessages.dropLast(1)
            val result = geminiRepo.askAiAssistant(messageText, history)
            val replyText = result.getOrDefault("I am Knowledge Academy AI Tutor! Ask me any study question.")

            _uiState.update { state ->
                state.copy(
                    aiMessages = state.aiMessages + Pair("model", replyText),
                    isAiLoading = false
                )
            }
        }
    }

    fun startQuiz(quiz: QuizEntity) {
        val questions = converters.toQuestionList(quiz.questionsJson)
        if (questions.isEmpty()) return

        quizTimerJob?.cancel()
        val totalSeconds = (quiz.timeLimitMinutes * 60).coerceAtLeast(60)
        _uiState.update {
            it.copy(
                quizEngineState = QuizEngineState.Active(
                    quiz = quiz,
                    questions = questions,
                    currentQuestionIndex = 0,
                    selectedAnswers = emptyMap(),
                    flaggedQuestions = emptySet(),
                    remainingSeconds = totalSeconds,
                    elapsedSeconds = 0
                )
            )
        }
        startQuizTimer()
    }

    private fun startQuizTimer() {
        quizTimerJob?.cancel()
        quizTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _uiState.value.quizEngineState as? QuizEngineState.Active ?: break
                val nextRemaining = (current.remainingSeconds - 1).coerceAtLeast(0)
                val nextElapsed = current.elapsedSeconds + 1
                if (nextRemaining == 0) {
                    _uiState.update {
                        it.copy(
                            quizEngineState = current.copy(
                                remainingSeconds = 0,
                                elapsedSeconds = nextElapsed
                            )
                        )
                    }
                    submitActiveQuiz()
                    break
                } else {
                    _uiState.update {
                        it.copy(
                            quizEngineState = current.copy(
                                remainingSeconds = nextRemaining,
                                elapsedSeconds = nextElapsed
                            )
                        )
                    }
                }
            }
        }
    }

    fun selectQuizAnswer(questionIndex: Int, optionIndex: Int) {
        val current = _uiState.value.quizEngineState as? QuizEngineState.Active ?: return
        if (questionIndex !in current.questions.indices) return
        val updatedAnswers = current.selectedAnswers.toMutableMap().apply {
            this[questionIndex] = optionIndex
        }
        _uiState.update {
            it.copy(quizEngineState = current.copy(selectedAnswers = updatedAnswers))
        }
    }

    fun toggleFlagQuestion(questionIndex: Int) {
        val current = _uiState.value.quizEngineState as? QuizEngineState.Active ?: return
        val updatedFlags = current.flaggedQuestions.toMutableSet().apply {
            if (contains(questionIndex)) remove(questionIndex) else add(questionIndex)
        }
        _uiState.update {
            it.copy(quizEngineState = current.copy(flaggedQuestions = updatedFlags))
        }
    }

    fun goToQuizQuestion(index: Int) {
        val current = _uiState.value.quizEngineState as? QuizEngineState.Active ?: return
        if (index in current.questions.indices) {
            _uiState.update {
                it.copy(quizEngineState = current.copy(currentQuestionIndex = index))
            }
        }
    }

    fun nextQuizQuestion() {
        val current = _uiState.value.quizEngineState as? QuizEngineState.Active ?: return
        if (current.currentQuestionIndex < current.questions.lastIndex) {
            _uiState.update {
                it.copy(quizEngineState = current.copy(currentQuestionIndex = current.currentQuestionIndex + 1))
            }
        }
    }

    fun previousQuizQuestion() {
        val current = _uiState.value.quizEngineState as? QuizEngineState.Active ?: return
        if (current.currentQuestionIndex > 0) {
            _uiState.update {
                it.copy(quizEngineState = current.copy(currentQuestionIndex = current.currentQuestionIndex - 1))
            }
        }
    }

    fun submitActiveQuiz() {
        val current = _uiState.value.quizEngineState as? QuizEngineState.Active ?: return
        quizTimerJob?.cancel()

        val initialSummary = QuizEvaluator.evaluate(
            quiz = current.quiz,
            questions = current.questions,
            selectedAnswers = current.selectedAnswers,
            timeSpentSeconds = current.elapsedSeconds,
            certificateAwarded = false
        )

        // Immediately display feedback upon completion
        _uiState.update {
            it.copy(quizEngineState = QuizEngineState.Completed(initialSummary))
        }

        val answerRecords = QuizEvaluator.toAnswerRecords(current.questions, current.selectedAnswers)
        viewModelScope.launch {
            val studentName = _uiState.value.user?.fullName ?: "Knowledge Student"
            val certAwarded = repository.saveQuizResult(
                quizId = current.quiz.id,
                courseTitle = current.quiz.courseTitle,
                scorePercent = initialSummary.scorePercentage,
                correctCount = initialSummary.correctCount,
                totalQuestions = initialSummary.totalQuestions,
                passed = initialSummary.passed,
                timeSpentSeconds = initialSummary.timeSpentSeconds,
                answers = answerRecords,
                studentName = studentName
            )
            if (certAwarded) {
                val latestState = _uiState.value.quizEngineState
                if (latestState is QuizEngineState.Completed && latestState.summary.quiz.id == current.quiz.id) {
                    _uiState.update {
                        it.copy(
                            quizEngineState = QuizEngineState.Completed(
                                latestState.summary.copy(certificateAwarded = true)
                            )
                        )
                    }
                }
            }
        }
    }

    fun reviewPastQuizAttempt(quiz: QuizEntity, attempt: QuizAttemptEntity) {
        quizTimerJob?.cancel()
        val questions = converters.toQuestionList(quiz.questionsJson)
        val records = converters.toAnswerRecordList(attempt.answersJson)
        val selectedAnswers = QuizEvaluator.fromAnswerRecords(questions, records)
        val summary = QuizEvaluator.evaluate(
            quiz = quiz,
            questions = questions,
            selectedAnswers = selectedAnswers,
            timeSpentSeconds = attempt.timeSpentSeconds,
            certificateAwarded = attempt.passed
        )
        _uiState.update {
            it.copy(quizEngineState = QuizEngineState.Completed(summary))
        }
    }

    fun retakeActiveQuiz() {
        val completed = _uiState.value.quizEngineState as? QuizEngineState.Completed ?: return
        startQuiz(completed.summary.quiz)
    }

    fun exitQuizEngine() {
        quizTimerJob?.cancel()
        _uiState.update {
            it.copy(quizEngineState = QuizEngineState.Idle)
        }
    }

    override fun onCleared() {
        super.onCleared()
        quizTimerJob?.cancel()
    }

    fun addNewCourse(title: String, category: String, desc: String, instructor: String) {
        viewModelScope.launch {
            val newCourse = CourseEntity(
                id = "crs_${System.currentTimeMillis()}",
                title = title,
                category = category,
                description = desc,
                instructorName = instructor,
                durationHours = 12,
                difficulty = "Beginner",
                rating = 5.0f,
                enrolledCount = 10,
                thumbnailResName = "img_course_tech",
                isEnrolled = false
            )
            repository.addNewCourse(newCourse)
        }
    }
}
