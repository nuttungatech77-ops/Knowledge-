package com.example.ui.quiz

import com.example.data.local.QuizAnswerRecord
import com.example.data.local.QuizEntity
import com.example.data.local.QuizQuestion

/**
 * Per-question evaluation breakdown produced immediately upon quiz completion
 * or when reviewing a past attempt.
 */
data class QuizQuestionFeedback(
    val questionIndex: Int,
    val question: QuizQuestion,
    val selectedOptionIndex: Int?,
    val isCorrect: Boolean,
    val isSkipped: Boolean,
    val earnedPoints: Int
)

/**
 * Complete result summary computed by [QuizEvaluator] when a quiz finishes.
 */
data class QuizResultSummary(
    val quiz: QuizEntity,
    val totalQuestions: Int,
    val answeredCount: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val skippedCount: Int,
    val scorePercentage: Int,
    val earnedPoints: Int,
    val totalPoints: Int,
    val passed: Boolean,
    val timeSpentSeconds: Int,
    val questionFeedbacks: List<QuizQuestionFeedback>,
    val certificateAwarded: Boolean = false
)

/**
 * State machine driving the Quiz Engine UI.
 */
sealed interface QuizEngineState {
    data object Idle : QuizEngineState

    data class Active(
        val quiz: QuizEntity,
        val questions: List<QuizQuestion>,
        val currentQuestionIndex: Int = 0,
        val selectedAnswers: Map<Int, Int> = emptyMap(),
        val flaggedQuestions: Set<Int> = emptySet(),
        val remainingSeconds: Int = quiz.timeLimitMinutes * 60,
        val elapsedSeconds: Int = 0
    ) : QuizEngineState {
        val currentQuestion: QuizQuestion?
            get() = questions.getOrNull(currentQuestionIndex)

        val answeredCount: Int
            get() = selectedAnswers.size

        val progressFraction: Float
            get() = if (questions.isEmpty()) 0f else answeredCount.toFloat() / questions.size.toFloat()

        val isLastQuestion: Boolean
            get() = questions.isNotEmpty() && currentQuestionIndex == questions.lastIndex

        val allAnswered: Boolean
            get() = questions.isNotEmpty() && selectedAnswers.size == questions.size
    }

    data class Completed(
        val summary: QuizResultSummary
    ) : QuizEngineState
}

/**
 * Pure Kotlin grading & feedback engine for multiple-choice quizzes.
 */
object QuizEvaluator {

    fun evaluate(
        quiz: QuizEntity,
        questions: List<QuizQuestion>,
        selectedAnswers: Map<Int, Int>,
        timeSpentSeconds: Int,
        certificateAwarded: Boolean = false
    ): QuizResultSummary {
        var correctCount = 0
        var incorrectCount = 0
        var skippedCount = 0
        var earnedPoints = 0
        var totalPoints = 0

        val feedbacks = questions.mapIndexed { index, question ->
            val selected = selectedAnswers[index]
            val isSkipped = selected == null
            val isCorrect = selected != null && selected == question.correctOptionIndex
            totalPoints += question.points

            when {
                isSkipped -> skippedCount++
                isCorrect -> {
                    correctCount++
                    earnedPoints += question.points
                }
                else -> incorrectCount++
            }

            QuizQuestionFeedback(
                questionIndex = index,
                question = question,
                selectedOptionIndex = selected,
                isCorrect = isCorrect,
                isSkipped = isSkipped,
                earnedPoints = if (isCorrect) question.points else 0
            )
        }

        val scorePercentage = if (questions.isEmpty()) {
            0
        } else {
            ((correctCount.toFloat() / questions.size.toFloat()) * 100f).toInt()
        }

        val passed = scorePercentage >= quiz.passMarkPercentage

        return QuizResultSummary(
            quiz = quiz,
            totalQuestions = questions.size,
            answeredCount = selectedAnswers.size,
            correctCount = correctCount,
            incorrectCount = incorrectCount,
            skippedCount = skippedCount,
            scorePercentage = scorePercentage,
            earnedPoints = earnedPoints,
            totalPoints = totalPoints,
            passed = passed,
            timeSpentSeconds = timeSpentSeconds,
            questionFeedbacks = feedbacks,
            certificateAwarded = certificateAwarded
        )
    }

    fun toAnswerRecords(
        questions: List<QuizQuestion>,
        selectedAnswers: Map<Int, Int>
    ): List<QuizAnswerRecord> {
        return questions.mapIndexed { index, question ->
            val selected = selectedAnswers[index]
            QuizAnswerRecord(
                questionId = question.id,
                selectedOptionIndex = selected,
                correctOptionIndex = question.correctOptionIndex,
                isCorrect = selected != null && selected == question.correctOptionIndex
            )
        }
    }

    fun fromAnswerRecords(
        questions: List<QuizQuestion>,
        records: List<QuizAnswerRecord>
    ): Map<Int, Int> {
        val recordById = records.associateBy { it.questionId }
        val result = mutableMapOf<Int, Int>()
        questions.forEachIndexed { index, question ->
            val selected = recordById[question.id]?.selectedOptionIndex
            if (selected != null) {
                result[index] = selected
            }
        }
        return result
    }
}
