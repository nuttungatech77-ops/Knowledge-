package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import java.util.UUID

enum class UserRole {
    STUDENT, INSTRUCTOR, ADMIN, SUPER_ADMIN
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String = "usr_default",
    val fullName: String = "Nuhu Tunga",
    val email: String = "student@knowledgeacademy.edu",
    val role: UserRole = UserRole.STUDENT,
    val isSubscribed: Boolean = false,
    val subscriptionExpiry: Long = 0L,
    val streakDays: Int = 5,
    val points: Int = 1250,
    val avatarRes: String = "img_profile_avatar"
)

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val amountPaidNaira: Int = 1000,
    val paymentGateway: String, // "Paystack", "Flutterwave", "Monnify", "Card", "Bank Transfer"
    val receiptNumber: String,
    val transactionDate: Long = System.currentTimeMillis(),
    val expiryDate: Long = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000,
    val isActive: Boolean = true
)

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val description: String,
    val instructorName: String,
    val durationHours: Int,
    val difficulty: String, // "Beginner", "Intermediate", "Advanced"
    val rating: Float = 4.8f,
    val enrolledCount: Int = 1240,
    val thumbnailResName: String,
    val isEnrolled: Boolean = false,
    val progressPercent: Int = 0,
    val requirements: String = "Basic computer literacy and enthusiasm to learn",
    val outcomes: String = "Professional certificate, job-ready skills, practical portfolio projects",
    val isBookmarked: Boolean = false,
    val isDownloadedForOffline: Boolean = false,
    val lastCachedTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey val id: String,
    val courseId: String,
    val chapterTitle: String,
    val title: String,
    val durationMinutes: Int,
    val videoUrl: String,
    val isCompleted: Boolean = false,
    val savedNote: String = "",
    val playPositionMs: Long = 0L,
    val isDownloadedForOffline: Boolean = false,
    val localVideoPath: String = ""
)

@Entity(tableName = "ebooks")
data class EbookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val category: String, // "Programming", "AI", "Business", "Law", "Medicine", "Finance"
    val coverResName: String,
    val pagesCount: Int = 280,
    val readPercentage: Int = 0,
    val isBookmarked: Boolean = false,
    val sampleText: String,
    val isDownloadedForOffline: Boolean = false,
    val fullTextContent: String = ""
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val itemId: String,
    val itemType: String, // "COURSE", "EBOOK", "LESSON"
    val title: String,
    val categoryOrAuthor: String,
    val thumbnailOrCover: String,
    val bookmarkedAt: Long = System.currentTimeMillis(),
    val isDownloadedForOffline: Boolean = false
)

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val id: String, // e.g. "prog_crs_001" or "prog_lsn_101"
    val entityId: String,
    val entityType: String, // "COURSE", "LESSON", "EBOOK"
    val userId: String = "usr_default",
    val progressPercentage: Int = 0,
    val playPositionMs: Long = 0L,
    val isCompleted: Boolean = false,
    val notes: String = "",
    val lastAccessedTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "offline_cache")
data class OfflineCacheEntity(
    @PrimaryKey val contentId: String,
    val contentType: String, // "COURSE", "EBOOK", "LESSON"
    val title: String,
    val sizeMb: Double,
    val cachedAtTimestamp: Long = System.currentTimeMillis(),
    val isFullyDownloaded: Boolean = true,
    val localStoragePath: String = ""
)

@com.squareup.moshi.JsonClass(generateAdapter = true)
data class QuizQuestion(
    val id: String,
    val questionText: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String,
    val topicTag: String = "Core Concept",
    val points: Int = 10
)

@com.squareup.moshi.JsonClass(generateAdapter = true)
data class QuizAnswerRecord(
    val questionId: String,
    val selectedOptionIndex: Int?,
    val correctOptionIndex: Int,
    val isCorrect: Boolean
)

@Entity(tableName = "quizzes")
data class QuizEntity(
    @PrimaryKey val id: String,
    val courseId: String,
    val courseTitle: String,
    val timeLimitMinutes: Int = 10,
    val passMarkPercentage: Int = 70,
    val questionsJson: String // Serialized List<QuizQuestion>
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quizId: String,
    val courseTitle: String,
    val scorePercentage: Int,
    val correctCount: Int = 0,
    val totalQuestions: Int = 0,
    val passed: Boolean,
    val timeSpentSeconds: Int = 0,
    val answersJson: String = "[]",
    val attemptTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "certificates")
data class CertificateEntity(
    @PrimaryKey val certificateNumber: String,
    val studentName: String,
    val courseTitle: String,
    val issueDate: String,
    val qrCodeData: String,
    val instructorSignature: String = "Prof. Aisha Bello, Academic Dean"
)

class Converters {
    private val moshi = Moshi.Builder()
        .addLast(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
        .build()

    @TypeConverter
    fun fromQuestionList(value: List<QuizQuestion>?): String {
        if (value == null) return "[]"
        val type = Types.newParameterizedType(List::class.java, QuizQuestion::class.java)
        val adapter = moshi.adapter<List<QuizQuestion>>(type)
        return adapter.toJson(value)
    }

    @TypeConverter
    fun toQuestionList(value: String): List<QuizQuestion> {
        val type = Types.newParameterizedType(List::class.java, QuizQuestion::class.java)
        val adapter = moshi.adapter<List<QuizQuestion>>(type)
        return runCatching { adapter.fromJson(value) }.getOrNull() ?: emptyList()
    }

    @TypeConverter
    fun fromAnswerRecordList(value: List<QuizAnswerRecord>?): String {
        if (value == null) return "[]"
        val type = Types.newParameterizedType(List::class.java, QuizAnswerRecord::class.java)
        val adapter = moshi.adapter<List<QuizAnswerRecord>>(type)
        return adapter.toJson(value)
    }

    @TypeConverter
    fun toAnswerRecordList(value: String): List<QuizAnswerRecord> {
        if (value.isBlank()) return emptyList()
        val type = Types.newParameterizedType(List::class.java, QuizAnswerRecord::class.java)
        val adapter = moshi.adapter<List<QuizAnswerRecord>>(type)
        return runCatching { adapter.fromJson(value) }.getOrNull() ?: emptyList()
    }
}
