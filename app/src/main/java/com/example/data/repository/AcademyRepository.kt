package com.example.data.repository

import com.example.data.local.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.*

class AcademyRepository(private val dao: AcademyDao) {

    val user: Flow<UserEntity?> = dao.getUser()
    val subscriptions: Flow<List<SubscriptionEntity>> = dao.getAllSubscriptions()
    val courses: Flow<List<CourseEntity>> = dao.getAllCourses()
    val ebooks: Flow<List<EbookEntity>> = dao.getAllEbooks()
    val quizzes: Flow<List<QuizEntity>> = dao.getAllQuizzes()
    val quizAttempts: Flow<List<QuizAttemptEntity>> = dao.getAllQuizAttempts()
    val certificates: Flow<List<CertificateEntity>> = dao.getAllCertificates()

    val bookmarks: Flow<List<BookmarkEntity>> = dao.getAllBookmarks()
    val userProgress: Flow<List<UserProgressEntity>> = dao.getUserProgress()
    val offlineCache: Flow<List<OfflineCacheEntity>> = dao.getAllOfflineCache()
    val offlineCourses: Flow<List<CourseEntity>> = dao.getOfflineCourses()
    val offlineEbooks: Flow<List<EbookEntity>> = dao.getOfflineEbooks()
    val bookmarkedCourses: Flow<List<CourseEntity>> = dao.getBookmarkedCourses()
    val bookmarkedEbooks: Flow<List<EbookEntity>> = dao.getBookmarkedEbooks()

    fun getLessonsForCourse(courseId: String): Flow<List<LessonEntity>> {
        return dao.getLessonsForCourse(courseId)
    }

    suspend fun initializeSeedData() {
        // Seed default user if not exists
        val existingUser = dao.getUser().firstOrNull()
        if (existingUser == null) {
            dao.insertUser(
                UserEntity(
                    id = "usr_default",
                    fullName = "Nuhu Tunga",
                    email = "nuhu.tunga@knowledgeacademy.edu",
                    role = UserRole.STUDENT,
                    isSubscribed = true, // Initial active state for demonstration
                    subscriptionExpiry = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000,
                    streakDays = 7,
                    points = 2450
                )
            )
            // Add initial active subscription
            val dateFormat = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US)
            val receipt = "KA-SUB-${dateFormat.format(Date())}"
            dao.insertSubscription(
                SubscriptionEntity(
                    id = "sub_001",
                    userId = "usr_default",
                    amountPaidNaira = 1000,
                    paymentGateway = "Paystack",
                    receiptNumber = receipt,
                    transactionDate = System.currentTimeMillis(),
                    expiryDate = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000,
                    isActive = true
                )
            )
        }

        // Seed courses
        val existingCourses = dao.getAllCourses().firstOrNull()
        if (existingCourses.isNullOrEmpty()) {
            val sampleCourses = listOf(
                CourseEntity(
                    id = "crs_001",
                    title = "Full-Stack Software Engineering & Kotlin Compose",
                    category = "Programming",
                    description = "Master modern Android development, Jetpack Compose, Clean Architecture, REST APIs, and Room Database.",
                    instructorName = "Dr. Aminu Kano",
                    durationHours = 24,
                    difficulty = "Intermediate",
                    rating = 4.9f,
                    enrolledCount = 3820,
                    thumbnailResName = "img_course_tech",
                    isEnrolled = true,
                    progressPercent = 45,
                    outcomes = "Build production Android apps, master state management, obtain professional certification."
                ),
                CourseEntity(
                    id = "crs_002",
                    title = "Artificial Intelligence & Generative Models",
                    category = "AI",
                    description = "Comprehensive guide to Neural Networks, LLMs, Gemini API integration, Prompt Engineering, and RAG architectures.",
                    instructorName = "Prof. Fatima Zahra",
                    durationHours = 18,
                    difficulty = "Advanced",
                    rating = 4.95f,
                    enrolledCount = 4210,
                    thumbnailResName = "img_course_tech",
                    isEnrolled = true,
                    progressPercent = 80,
                    outcomes = "Deploy Gemini API powered apps, build vector search tools, design AI agents."
                ),
                CourseEntity(
                    id = "crs_003",
                    title = "Corporate Finance & FinTech Innovations in Africa",
                    category = "Finance",
                    description = "Explore financial markets, payment gateways (Paystack, Flutterwave, Monnify), valuation, and banking regulations.",
                    instructorName = "Kassim Sanusi, CFA",
                    durationHours = 15,
                    difficulty = "Beginner",
                    rating = 4.8f,
                    enrolledCount = 2190,
                    thumbnailResName = "img_course_tech",
                    isEnrolled = false,
                    progressPercent = 0,
                    outcomes = "Understand payment integrations, financial modeling, and risk assessment."
                ),
                CourseEntity(
                    id = "crs_004",
                    title = "International Commercial Law & Intellectual Property",
                    category = "Law",
                    description = "Key legal frameworks for digital assets, copyright, cross-border trade, and startup compliance in West Africa.",
                    instructorName = "Barrister Zainab Omar",
                    durationHours = 20,
                    difficulty = "Intermediate",
                    rating = 4.7f,
                    enrolledCount = 1540,
                    thumbnailResName = "img_course_tech",
                    isEnrolled = false,
                    progressPercent = 0,
                    outcomes = "Draft legal contracts, protect IP, navigate international compliance."
                ),
                CourseEntity(
                    id = "crs_005",
                    title = "Modern Telemedicine & Public Health Systems",
                    category = "Medicine",
                    description = "Digital health technologies, clinical data standards, epidemiology, and mobile health diagnostics.",
                    instructorName = "Dr. Ibrahim Yakubu, MD",
                    durationHours = 16,
                    difficulty = "Intermediate",
                    rating = 4.85f,
                    enrolledCount = 1890,
                    thumbnailResName = "img_course_tech",
                    isEnrolled = false,
                    progressPercent = 0,
                    outcomes = "Implement health informatics, manage electronic medical records."
                )
            )
            dao.insertCourses(sampleCourses)

            // Seed Lessons for Full-Stack Software Engineering
            val sampleLessons = listOf(
                LessonEntity(
                    id = "lsn_101",
                    courseId = "crs_001",
                    chapterTitle = "Chapter 1: Android Architecture",
                    title = "1.1 Introduction to Jetpack Compose & Declarative UI",
                    durationMinutes = 25,
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                    isCompleted = true,
                    savedNote = "Declarative UI simplifies state changes using MutableStateFlow and recomposition."
                ),
                LessonEntity(
                    id = "lsn_102",
                    courseId = "crs_001",
                    chapterTitle = "Chapter 1: Android Architecture",
                    title = "1.2 State Management & ViewModel Architecture",
                    durationMinutes = 30,
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                    isCompleted = true,
                    savedNote = "StateFlow ensures predictable unidirectional data flow."
                ),
                LessonEntity(
                    id = "lsn_103",
                    courseId = "crs_001",
                    chapterTitle = "Chapter 2: Persistence & Networking",
                    title = "2.1 Room Database Integration with KSP",
                    durationMinutes = 35,
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                    isCompleted = false,
                    savedNote = ""
                ),
                LessonEntity(
                    id = "lsn_104",
                    courseId = "crs_001",
                    chapterTitle = "Chapter 2: Persistence & Networking",
                    title = "2.2 Retrofit REST API & JSON Serialization",
                    durationMinutes = 28,
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                    isCompleted = false,
                    savedNote = ""
                ),
                // Lessons for AI Course
                LessonEntity(
                    id = "lsn_201",
                    courseId = "crs_002",
                    chapterTitle = "Chapter 1: Foundations of Generative AI",
                    title = "1.1 Understanding Transformer Architectures & Attention",
                    durationMinutes = 40,
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
                    isCompleted = true,
                    savedNote = "Self-attention mechanism enables capturing long-range contextual dependencies."
                ),
                LessonEntity(
                    id = "lsn_202",
                    courseId = "crs_002",
                    chapterTitle = "Chapter 1: Foundations of Generative AI",
                    title = "1.2 Gemini 3.5 Flash Integration in Android Apps",
                    durationMinutes = 32,
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
                    isCompleted = true,
                    savedNote = "Use system instructions for domain-tailored persona response formatting."
                )
            )
            dao.insertLessons(sampleLessons)
        }

        // Seed Ebooks
        val existingEbooks = dao.getAllEbooks().firstOrNull()
        if (existingEbooks.isNullOrEmpty()) {
            val sampleEbooks = listOf(
                EbookEntity(
                    id = "ebk_001",
                    title = "Artificial Intelligence & Machine Learning Handbook",
                    author = "Prof. Fatima Zahra",
                    category = "AI",
                    coverResName = "img_ebook_cover",
                    pagesCount = 340,
                    readPercentage = 65,
                    isBookmarked = true,
                    sampleText = "CHAPTER 1: INTRODUCTION TO ARTIFICIAL INTELLIGENCE\n\nArtificial Intelligence (AI) represents the simulation of human intelligence processes by machines, especially computer systems. These processes include learning, reasoning, problem solving, perception, and language understanding.\n\nKey pillars of modern AI:\n1. Machine Learning (ML)\n2. Deep Neural Networks (DNN)\n3. Large Language Models (LLM)\n4. Computer Vision (CV)\n\nIn this textbook, students learn how to implement intelligent agents that interact dynamically with human users in real-world scenarios."
                ),
                EbookEntity(
                    id = "ebk_002",
                    title = "Kotlin & Jetpack Compose Development Blueprint",
                    author = "Dr. Aminu Kano",
                    category = "Programming",
                    coverResName = "img_ebook_cover",
                    pagesCount = 290,
                    readPercentage = 30,
                    isBookmarked = false,
                    sampleText = "CHAPTER 1: MODERN ANDROID APPS WITH JETPACK COMPOSE\n\nJetpack Compose is Android's recommended modern toolkit for building native UI. It simplifies and accelerates UI development on Android with less code, powerful tools, and intuitive Kotlin APIs.\n\nCore Principles:\n- Declarative Paradigm: Describe what the UI should look like for a given state.\n- Recomposition: Automatic refresh of UI components when underlying state changes.\n- Modular Composables: Reusable, lightweight functions annotated with @Composable."
                ),
                EbookEntity(
                    id = "ebk_003",
                    title = "Principles of African Corporate Law & Intellectual Property",
                    author = "Barrister Zainab Omar",
                    category = "Law",
                    coverResName = "img_ebook_cover",
                    pagesCount = 410,
                    readPercentage = 10,
                    isBookmarked = false,
                    sampleText = "CHAPTER 1: LEGAL CONTEXT OF DIGITAL ENTERPRISES\n\nAs digital commerce accelerates across West Africa, legal practitioners and software creators must navigate emerging frameworks concerning data sovereignty, cyber law, patent protection, and cross-border payment compliance."
                ),
                EbookEntity(
                    id = "ebk_004",
                    title = "FinTech & Payment Gateway Architectures in Emerging Markets",
                    author = "Kassim Sanusi, CFA",
                    category = "Finance",
                    coverResName = "img_ebook_cover",
                    pagesCount = 260,
                    readPercentage = 0,
                    isBookmarked = true,
                    sampleText = "CHAPTER 1: THE EVOLUTION OF DIGITAL PAYMENTS IN NIGERIA\n\nFrom USSD banking to direct debit APIs like Paystack, Flutterwave, and Monnify, emerging markets are witnessing unprecedented growth in digital transaction processing speed and financial inclusion."
                )
            )
            dao.insertEbooks(sampleEbooks)
        }

        // Seed Quizzes
        val existingQuizzes = dao.getAllQuizzes().firstOrNull()
        if (existingQuizzes.isNullOrEmpty()) {
            val converters = Converters()

            val kotlinQuizQuestions = listOf(
                QuizQuestion(
                    id = "q1_01",
                    questionText = "Which annotation is required for Jetpack Compose UI functions?",
                    options = listOf("@Composable", "@Activity", "@Inject", "@Entity"),
                    correctOptionIndex = 0,
                    explanation = "@Composable tells the Kotlin compiler that this function transforms state into declarative UI elements.",
                    topicTag = "Compose Basics",
                    points = 20
                ),
                QuizQuestion(
                    id = "q1_02",
                    questionText = "Which Room DAO return type emits reactive updates whenever database rows change?",
                    options = listOf("Flow<T>", "ArrayList<T>", "StringBuilder", "PendingIntent"),
                    correctOptionIndex = 0,
                    explanation = "Returning Flow<T> from Room DAO queries provides an asynchronous reactive stream that updates UI collectors automatically.",
                    topicTag = "Room Persistence",
                    points = 20
                ),
                QuizQuestion(
                    id = "q1_03",
                    questionText = "In MVVM architecture, which API should Compose screens use to observe a ViewModel StateFlow safely with lifecycle awareness?",
                    options = listOf("collectAsStateWithLifecycle()", "runBlocking()", "Thread.sleep()", "GlobalScope.launch()"),
                    correctOptionIndex = 0,
                    explanation = "collectAsStateWithLifecycle() automatically pauses collection when the UI is stopped, preventing wasted background work.",
                    topicTag = "Architecture",
                    points = 20
                ),
                QuizQuestion(
                    id = "q1_04",
                    questionText = "Which Compose API preserves state across both recomposition and configuration changes like screen rotation?",
                    options = listOf("rememberSaveable", "rememberCoroutineScope", "mutableListOf", "LaunchedEffect"),
                    correctOptionIndex = 0,
                    explanation = "rememberSaveable stores state in the saved instance state bundle, surviving configuration changes as well as recompositions.",
                    topicTag = "State Management",
                    points = 20
                ),
                QuizQuestion(
                    id = "q1_05",
                    questionText = "What is the primary purpose of Kotlin Symbol Processing (KSP) when using Room and Moshi?",
                    options = listOf(
                        "Compile-time code generation without reflection overhead",
                        "Runtime XML layout inflation",
                        "Automatic cloud database hosting",
                        "Compressing PNG drawable resources"
                    ),
                    correctOptionIndex = 0,
                    explanation = "KSP generates Room DAOs and Moshi adapters at compile time, improving app startup performance and type safety.",
                    topicTag = "Build Tooling",
                    points = 20
                )
            )

            val aiQuizQuestions = listOf(
                QuizQuestion(
                    id = "q2_01",
                    questionText = "Which mechanism enables Transformer models to weigh relationships between distant tokens in a sequence?",
                    options = listOf("Self-Attention", "Max Pooling", "K-Means Clustering", "Bubble Sort"),
                    correctOptionIndex = 0,
                    explanation = "Self-attention computes query-key-value similarity scores across all token positions in parallel.",
                    topicTag = "Transformers",
                    points = 20
                ),
                QuizQuestion(
                    id = "q2_02",
                    questionText = "What does RAG (Retrieval-Augmented Generation) add to an LLM workflow?",
                    options = listOf(
                        "Grounding responses with relevant documents retrieved from a knowledge base",
                        "Replacing neural networks with fixed regex rules",
                        "Removing tokenization from text prompts",
                        "Disabling temperature sampling completely"
                    ),
                    correctOptionIndex = 0,
                    explanation = "RAG retrieves external context at query time and injects it into the prompt to reduce hallucinations and keep answers up to date.",
                    topicTag = "RAG Systems",
                    points = 20
                ),
                QuizQuestion(
                    id = "q2_03",
                    questionText = "Lowering the sampling 'temperature' parameter in an LLM typically produces outputs that are:",
                    options = listOf(
                        "More deterministic and focused on high-probability tokens",
                        "More random and surreal",
                        "Shorter than 5 characters",
                        "Encrypted with AES-256"
                    ),
                    correctOptionIndex = 0,
                    explanation = "A lower temperature sharpens the probability distribution, favoring the most likely next tokens for factual or structured tasks.",
                    topicTag = "LLM Inference",
                    points = 20
                ),
                QuizQuestion(
                    id = "q2_04",
                    questionText = "Which data representation allows semantic similarity search across text chunks in a vector database?",
                    options = listOf("Dense Embeddings", "Bitmap Pixels", "CSV Headers", "IPv4 Addresses"),
                    correctOptionIndex = 0,
                    explanation = "Dense vector embeddings map semantically similar phrases to nearby points in high-dimensional space.",
                    topicTag = "Embeddings",
                    points = 20
                ),
                QuizQuestion(
                    id = "q2_05",
                    questionText = "Why are System Instructions useful when configuring a domain-specific AI tutor?",
                    options = listOf(
                        "They establish persistent persona, tone, and formatting constraints",
                        "They double the device battery capacity",
                        "They bypass network connectivity requirements",
                        "They compile Kotlin code locally on GPU"
                    ),
                    correctOptionIndex = 0,
                    explanation = "System instructions guide the model's behavior and guardrails consistently across multi-turn conversations.",
                    topicTag = "Prompt Engineering",
                    points = 20
                )
            )

            val fintechQuizQuestions = listOf(
                QuizQuestion(
                    id = "q3_01",
                    questionText = "Why should a payment webhook endpoint verify cryptographic signatures before fulfilling an order?",
                    options = listOf(
                        "To confirm the event genuinely originated from the payment gateway",
                        "To increase image resolution on receipts",
                        "To skip database transactions",
                        "To convert Naira into Bitcoin automatically"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Verifying HMAC/signature headers prevents attackers from spoofing fake payment confirmation requests.",
                    topicTag = "Payment Security",
                    points = 20
                ),
                QuizQuestion(
                    id = "q3_02",
                    questionText = "What does idempotency ensure in payment processing APIs?",
                    options = listOf(
                        "Retrying the same request will not charge the customer twice",
                        "Every API call runs without authentication",
                        "Transactions settle only once per year",
                        "Receipts are deleted after 5 minutes"
                    ),
                    correctOptionIndex = 0,
                    explanation = "An idempotency key ensures network retries safely return the original transaction outcome rather than creating duplicate charges.",
                    topicTag = "API Reliability",
                    points = 20
                ),
                QuizQuestion(
                    id = "q3_03",
                    questionText = "What is the monthly subscription price for full access to Knowledge Academy?",
                    options = listOf("₦1,000", "₦5,000", "₦10,000", "₦25,000"),
                    correctOptionIndex = 0,
                    explanation = "Knowledge Academy provides unlimited access to courses, e-books, and certification exams for ₦1,000 per month.",
                    topicTag = "Platform Economics",
                    points = 20
                ),
                QuizQuestion(
                    id = "q3_04",
                    questionText = "Which metric measures the percentage of recurring revenue retained from existing subscribers over a period?",
                    options = listOf("Net Revenue Retention (NRR)", "Frame Rate (FPS)", "Latency P99", "Heap Allocation"),
                    correctOptionIndex = 0,
                    explanation = "Net Revenue Retention tracks subscription renewals, upgrades, and churn across an existing cohort.",
                    topicTag = "FinTech Metrics",
                    points = 20
                )
            )

            dao.insertQuizzes(
                listOf(
                    QuizEntity(
                        id = "qz_001",
                        courseId = "crs_001",
                        courseTitle = "Full-Stack Software Engineering & Kotlin Compose",
                        timeLimitMinutes = 5,
                        passMarkPercentage = 70,
                        questionsJson = converters.fromQuestionList(kotlinQuizQuestions)
                    ),
                    QuizEntity(
                        id = "qz_002",
                        courseId = "crs_002",
                        courseTitle = "Artificial Intelligence & Generative Models",
                        timeLimitMinutes = 6,
                        passMarkPercentage = 70,
                        questionsJson = converters.fromQuestionList(aiQuizQuestions)
                    ),
                    QuizEntity(
                        id = "qz_003",
                        courseId = "crs_003",
                        courseTitle = "Corporate Finance & FinTech Innovations in Africa",
                        timeLimitMinutes = 5,
                        passMarkPercentage = 70,
                        questionsJson = converters.fromQuestionList(fintechQuizQuestions)
                    )
                )
            )
        }

        // Seed initial certificate for demo
        val existingCerts = dao.getAllCertificates().firstOrNull()
        if (existingCerts.isNullOrEmpty()) {
            val cert = CertificateEntity(
                certificateNumber = "KA-2026-AI-88392",
                studentName = "Nuhu Tunga",
                courseTitle = "Artificial Intelligence & Generative Models",
                issueDate = "28 July 2026",
                qrCodeData = "https://knowledgeacademy.edu/verify/KA-2026-AI-88392"
            )
            dao.insertCertificate(cert)
        }

        // Seed Bookmarks & Offline Cache
        val existingBookmarks = dao.getAllBookmarks().firstOrNull()
        if (existingBookmarks.isNullOrEmpty()) {
            dao.insertBookmark(
                BookmarkEntity(
                    id = "bmk_crs_001",
                    itemId = "crs_001",
                    itemType = "COURSE",
                    title = "Full-Stack Software Engineering & Kotlin Compose",
                    categoryOrAuthor = "Programming",
                    thumbnailOrCover = "img_course_tech",
                    isDownloadedForOffline = true
                )
            )
            dao.insertBookmark(
                BookmarkEntity(
                    id = "bmk_ebk_001",
                    itemId = "ebk_001",
                    itemType = "EBOOK",
                    title = "Artificial Intelligence & Machine Learning Handbook",
                    categoryOrAuthor = "Prof. Fatima Zahra",
                    thumbnailOrCover = "img_ebook_cover",
                    isDownloadedForOffline = true
                )
            )
        }

        val existingProgress = dao.getUserProgress().firstOrNull()
        if (existingProgress.isNullOrEmpty()) {
            dao.insertUserProgress(
                UserProgressEntity(
                    id = "prog_crs_001",
                    entityId = "crs_001",
                    entityType = "COURSE",
                    progressPercentage = 45,
                    isCompleted = false,
                    lastAccessedTimestamp = System.currentTimeMillis()
                )
            )
            dao.insertUserProgress(
                UserProgressEntity(
                    id = "prog_crs_002",
                    entityId = "crs_002",
                    entityType = "COURSE",
                    progressPercentage = 80,
                    isCompleted = false,
                    lastAccessedTimestamp = System.currentTimeMillis() - 3600000
                )
            )
        }

        val existingCache = dao.getAllOfflineCache().firstOrNull()
        if (existingCache.isNullOrEmpty()) {
            dao.insertOfflineCache(
                OfflineCacheEntity(
                    contentId = "crs_001",
                    contentType = "COURSE",
                    title = "Full-Stack Software Engineering & Kotlin Compose",
                    sizeMb = 145.5,
                    isFullyDownloaded = true,
                    localStoragePath = "/storage/emulated/0/KnowledgeAcademy/courses/crs_001.mp4"
                )
            )
            dao.insertOfflineCache(
                OfflineCacheEntity(
                    contentId = "ebk_001",
                    contentType = "EBOOK",
                    title = "Artificial Intelligence & Machine Learning Handbook",
                    sizeMb = 18.2,
                    isFullyDownloaded = true,
                    localStoragePath = "/storage/emulated/0/KnowledgeAcademy/ebooks/ebk_001.pdf"
                )
            )
        }
    }

    suspend fun toggleCourseBookmark(courseId: String, currentBookmarked: Boolean, title: String, category: String, thumbnail: String) {
        val newBookmarked = !currentBookmarked
        dao.updateCourseBookmark(courseId, newBookmarked)
        if (newBookmarked) {
            dao.insertBookmark(
                BookmarkEntity(
                    id = "bmk_crs_$courseId",
                    itemId = courseId,
                    itemType = "COURSE",
                    title = title,
                    categoryOrAuthor = category,
                    thumbnailOrCover = thumbnail
                )
            )
        } else {
            dao.deleteBookmarkByItemId(courseId)
        }
    }

    suspend fun toggleCourseOfflineCache(courseId: String, currentDownloaded: Boolean, title: String, sizeMb: Double = 120.0) {
        val newDownloaded = !currentDownloaded
        dao.updateCourseOfflineDownload(courseId, newDownloaded)
        if (newDownloaded) {
            dao.insertOfflineCache(
                OfflineCacheEntity(
                    contentId = courseId,
                    contentType = "COURSE",
                    title = title,
                    sizeMb = sizeMb,
                    isFullyDownloaded = true,
                    localStoragePath = "/storage/emulated/0/KnowledgeAcademy/courses/$courseId"
                )
            )
        } else {
            dao.deleteOfflineCache(courseId)
        }
    }

    suspend fun toggleEbookOfflineCache(ebookId: String, currentDownloaded: Boolean, title: String, fullText: String = "", sizeMb: Double = 15.0) {
        val newDownloaded = !currentDownloaded
        dao.updateEbookOfflineDownload(ebookId, newDownloaded, fullText)
        if (newDownloaded) {
            dao.insertOfflineCache(
                OfflineCacheEntity(
                    contentId = ebookId,
                    contentType = "EBOOK",
                    title = title,
                    sizeMb = sizeMb,
                    isFullyDownloaded = true,
                    localStoragePath = "/storage/emulated/0/KnowledgeAcademy/ebooks/$ebookId"
                )
            )
        } else {
            dao.deleteOfflineCache(ebookId)
        }
    }

    suspend fun updateUserProgressRecord(entityId: String, entityType: String, progressPercent: Int, playPosMs: Long = 0L, isCompleted: Boolean = false, notes: String = "") {
        val progress = UserProgressEntity(
            id = "prog_${entityType.lowercase()}_$entityId",
            entityId = entityId,
            entityType = entityType,
            progressPercentage = progressPercent,
            playPositionMs = playPosMs,
            isCompleted = isCompleted,
            notes = notes,
            lastAccessedTimestamp = System.currentTimeMillis()
        )
        dao.insertUserProgress(progress)
    }

    suspend fun processSubscriptionPayment(gateway: String) {
        val userVal = dao.getUser().firstOrNull() ?: return
        val dateFormat = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US)
        val receipt = "KA-REC-${dateFormat.format(Date())}"
        val expiryTime = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000

        val sub = SubscriptionEntity(
            id = "sub_${System.currentTimeMillis()}",
            userId = userVal.id,
            amountPaidNaira = 1000,
            paymentGateway = gateway,
            receiptNumber = receipt,
            transactionDate = System.currentTimeMillis(),
            expiryDate = expiryTime,
            isActive = true
        )

        dao.insertSubscription(sub)
        dao.updateSubscriptionStatus(userVal.id, true, expiryTime)
    }

    suspend fun switchUserRole(role: UserRole) {
        val userVal = dao.getUser().firstOrNull() ?: return
        dao.updateUserRole(userVal.id, role)
    }

    suspend fun enrollInCourse(courseId: String) {
        dao.updateCourseEnrollment(courseId, true)
    }

    suspend fun saveLessonNote(lessonId: String, note: String, completed: Boolean, playPositionMs: Long) {
        dao.updateLessonProgress(lessonId, completed, note, playPositionMs)
    }

    suspend fun saveQuizResult(
        quizId: String,
        courseTitle: String,
        scorePercent: Int,
        correctCount: Int,
        totalQuestions: Int,
        passed: Boolean,
        timeSpentSeconds: Int,
        answers: List<QuizAnswerRecord>,
        studentName: String
    ): Boolean {
        val answersJson = Converters().fromAnswerRecordList(answers)
        dao.insertQuizAttempt(
            QuizAttemptEntity(
                quizId = quizId,
                courseTitle = courseTitle,
                scorePercentage = scorePercent,
                correctCount = correctCount,
                totalQuestions = totalQuestions,
                passed = passed,
                timeSpentSeconds = timeSpentSeconds,
                answersJson = answersJson
            )
        )

        var newCertificateIssued = false
        if (passed) {
            val alreadyHasCert = dao.getAllCertificates().firstOrNull()
                ?.any { it.courseTitle == courseTitle } == true

            if (!alreadyHasCert) {
                val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale.US)
                val issueDateStr = dateFormat.format(Date())
                val randomCode = (10000..99999).random()
                val certNum = "KA-${Calendar.getInstance().get(Calendar.YEAR)}-$randomCode"

                dao.insertCertificate(
                    CertificateEntity(
                        certificateNumber = certNum,
                        studentName = studentName,
                        courseTitle = courseTitle,
                        issueDate = issueDateStr,
                        qrCodeData = "https://knowledgeacademy.edu/verify/$certNum"
                    )
                )
                newCertificateIssued = true
            }
        }
        return newCertificateIssued
    }

    suspend fun toggleEbookBookmark(ebookId: String, currentBookmarked: Boolean, progress: Int) {
        dao.updateEbookProgress(ebookId, !currentBookmarked, progress)
    }

    suspend fun addNewCourse(course: CourseEntity) {
        dao.insertCourses(listOf(course))
    }
}
