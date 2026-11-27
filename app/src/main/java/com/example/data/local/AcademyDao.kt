package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AcademyDao {
    // User & Subscription
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun getUser(userId: String = "usr_default"): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("UPDATE users SET isSubscribed = :isSubscribed, subscriptionExpiry = :expiry WHERE id = :userId")
    suspend fun updateSubscriptionStatus(userId: String, isSubscribed: Boolean, expiry: Long)

    @Query("UPDATE users SET role = :role WHERE id = :userId")
    suspend fun updateUserRole(userId: String, role: UserRole)

    @Query("SELECT * FROM subscriptions ORDER BY transactionDate DESC")
    fun getAllSubscriptions(): Flow<List<SubscriptionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscription(subscription: SubscriptionEntity)

    // Courses & Offline Caching
    @Query("SELECT * FROM courses")
    fun getAllCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE id = :courseId LIMIT 1")
    fun getCourseById(courseId: String): Flow<CourseEntity?>

    @Query("SELECT * FROM courses WHERE isBookmarked = 1")
    fun getBookmarkedCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE isDownloadedForOffline = 1")
    fun getOfflineCourses(): Flow<List<CourseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourses(courses: List<CourseEntity>)

    @Query("UPDATE courses SET isEnrolled = :isEnrolled WHERE id = :courseId")
    suspend fun updateCourseEnrollment(courseId: String, isEnrolled: Boolean)

    @Query("UPDATE courses SET progressPercent = :progress WHERE id = :courseId")
    suspend fun updateCourseProgress(courseId: String, progress: Int)

    @Query("UPDATE courses SET isBookmarked = :isBookmarked WHERE id = :courseId")
    suspend fun updateCourseBookmark(courseId: String, isBookmarked: Boolean)

    @Query("UPDATE courses SET isDownloadedForOffline = :isDownloaded, lastCachedTimestamp = :timestamp WHERE id = :courseId")
    suspend fun updateCourseOfflineDownload(courseId: String, isDownloaded: Boolean, timestamp: Long = System.currentTimeMillis())

    // Lessons & Offline Media Caching
    @Query("SELECT * FROM lessons WHERE courseId = :courseId")
    fun getLessonsForCourse(courseId: String): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE isDownloadedForOffline = 1")
    fun getOfflineLessons(): Flow<List<LessonEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<LessonEntity>)

    @Query("UPDATE lessons SET isCompleted = :completed, savedNote = :note, playPositionMs = :position WHERE id = :lessonId")
    suspend fun updateLessonProgress(lessonId: String, completed: Boolean, note: String, position: Long)

    @Query("UPDATE lessons SET isDownloadedForOffline = :isDownloaded, localVideoPath = :path WHERE id = :lessonId")
    suspend fun updateLessonOfflineDownload(lessonId: String, isDownloaded: Boolean, path: String)

    // Ebooks & Offline Library
    @Query("SELECT * FROM ebooks")
    fun getAllEbooks(): Flow<List<EbookEntity>>

    @Query("SELECT * FROM ebooks WHERE isBookmarked = 1")
    fun getBookmarkedEbooks(): Flow<List<EbookEntity>>

    @Query("SELECT * FROM ebooks WHERE isDownloadedForOffline = 1")
    fun getOfflineEbooks(): Flow<List<EbookEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEbooks(ebooks: List<EbookEntity>)

    @Query("UPDATE ebooks SET isBookmarked = :bookmarked, readPercentage = :progress WHERE id = :ebookId")
    suspend fun updateEbookProgress(ebookId: String, bookmarked: Boolean, progress: Int)

    @Query("UPDATE ebooks SET isDownloadedForOffline = :isDownloaded, fullTextContent = :textContent WHERE id = :ebookId")
    suspend fun updateEbookOfflineDownload(ebookId: String, isDownloaded: Boolean, textContent: String)

    // Unified Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY bookmarkedAt DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE itemType = :type ORDER BY bookmarkedAt DESC")
    fun getBookmarksByType(type: String): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE itemId = :itemId")
    suspend fun deleteBookmarkByItemId(itemId: String)

    @Query("SELECT * FROM bookmarks WHERE itemId = :itemId LIMIT 1")
    fun getBookmarkByItemId(itemId: String): Flow<BookmarkEntity?>

    // User Progress Caching
    @Query("SELECT * FROM user_progress WHERE userId = :userId ORDER BY lastAccessedTimestamp DESC")
    fun getUserProgress(userId: String = "usr_default"): Flow<List<UserProgressEntity>>

    @Query("SELECT * FROM user_progress WHERE entityId = :entityId LIMIT 1")
    fun getProgressForEntity(entityId: String): Flow<UserProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProgress(progress: UserProgressEntity)

    // Offline Cache Storage
    @Query("SELECT * FROM offline_cache ORDER BY cachedAtTimestamp DESC")
    fun getAllOfflineCache(): Flow<List<OfflineCacheEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOfflineCache(cache: OfflineCacheEntity)

    @Query("DELETE FROM offline_cache WHERE contentId = :contentId")
    suspend fun deleteOfflineCache(contentId: String)

    // Quizzes
    @Query("SELECT * FROM quizzes")
    fun getAllQuizzes(): Flow<List<QuizEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizzes(quizzes: List<QuizEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity)

    @Query("SELECT * FROM quiz_attempts ORDER BY attemptTimestamp DESC")
    fun getAllQuizAttempts(): Flow<List<QuizAttemptEntity>>

    // Certificates
    @Query("SELECT * FROM certificates")
    fun getAllCertificates(): Flow<List<CertificateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCertificate(certificate: CertificateEntity)
}
