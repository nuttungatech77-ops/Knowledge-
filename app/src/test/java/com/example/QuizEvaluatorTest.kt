package com.example

import com.example.data.local.Converters
import com.example.data.local.QuizEntity
import com.example.data.local.QuizQuestion
import com.example.ui.quiz.QuizEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizEvaluatorTest {

    private val sampleQuestions = listOf(
        QuizQuestion(
            id = "q1",
            questionText = "Question 1",
            options = listOf("A", "B", "C", "D"),
            correctOptionIndex = 0,
            explanation = "A is correct",
            points = 25
        ),
        QuizQuestion(
            id = "q2",
            questionText = "Question 2",
            options = listOf("A", "B", "C", "D"),
            correctOptionIndex = 2,
            explanation = "C is correct",
            points = 25
        ),
        QuizQuestion(
            id = "q3",
            questionText = "Question 3",
            options = listOf("A", "B", "C", "D"),
            correctOptionIndex = 1,
            explanation = "B is correct",
            points = 25
        ),
        QuizQuestion(
            id = "q4",
            questionText = "Question 4",
            options = listOf("A", "B", "C", "D"),
            correctOptionIndex = 3,
            explanation = "D is correct",
            points = 25
        )
    )

    private val sampleQuiz = QuizEntity(
        id = "qz_test",
        courseId = "crs_test",
        courseTitle = "Test Course",
        timeLimitMinutes = 5,
        passMarkPercentage = 70,
        questionsJson = "[]"
    )

    @Test
    fun evaluate_tracksCorrectIncorrectAndSkippedAnswers() {
        val selectedAnswers = mapOf(
            0 to 0, // correct
            1 to 2, // correct
            2 to 0  // incorrect (correct is 1), q4 (index 3) skipped
        )

        val summary = QuizEvaluator.evaluate(
            quiz = sampleQuiz,
            questions = sampleQuestions,
            selectedAnswers = selectedAnswers,
            timeSpentSeconds = 75,
            certificateAwarded = false
        )

        assertEquals(4, summary.totalQuestions)
        assertEquals(3, summary.answeredCount)
        assertEquals(2, summary.correctCount)
        assertEquals(1, summary.incorrectCount)
        assertEquals(1, summary.skippedCount)
        assertEquals(50, summary.scorePercentage)
        assertEquals(50, summary.earnedPoints)
        assertEquals(100, summary.totalPoints)
        assertFalse(summary.passed)
        assertTrue(summary.questionFeedbacks[0].isCorrect)
        assertFalse(summary.questionFeedbacks[2].isCorrect)
        assertTrue(summary.questionFeedbacks[3].isSkipped)
    }

    @Test
    fun evaluate_passesWhenMeetingThreshold() {
        val selectedAnswers = mapOf(0 to 0, 1 to 2, 2 to 1, 3 to 0)
        val summary = QuizEvaluator.evaluate(
            quiz = sampleQuiz,
            questions = sampleQuestions,
            selectedAnswers = selectedAnswers,
            timeSpentSeconds = 40
        )

        assertEquals(75, summary.scorePercentage)
        assertTrue(summary.passed)
    }

    @Test
    fun converters_roundTripQuestionsAndAnswerRecords() {
        val converters = Converters()
        val questionsJson = converters.fromQuestionList(sampleQuestions)
        val decodedQuestions = converters.toQuestionList(questionsJson)
        assertEquals(sampleQuestions, decodedQuestions)

        val records = QuizEvaluator.toAnswerRecords(sampleQuestions, mapOf(0 to 0, 2 to 3))
        val recordsJson = converters.fromAnswerRecordList(records)
        val decodedRecords = converters.toAnswerRecordList(recordsJson)
        assertEquals(records, decodedRecords)

        val restoredMap = QuizEvaluator.fromAnswerRecords(sampleQuestions, decodedRecords)
        assertEquals(mapOf(0 to 0, 2 to 3), restoredMap)
    }
}
