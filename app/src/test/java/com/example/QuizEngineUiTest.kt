package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.data.local.QuizEntity
import com.example.data.local.QuizQuestion
import com.example.ui.quiz.ActiveQuizEngineView
import com.example.ui.quiz.QuizCompletionFeedbackView
import com.example.ui.quiz.QuizEngineState
import com.example.ui.quiz.QuizEvaluator
import com.example.ui.theme.KnowledgeAcademyTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QuizEngineUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun quizEngine_tracksMultipleChoiceAnswers_andShowsImmediateFeedback() {
        val questions = listOf(
            QuizQuestion(
                id = "q1",
                questionText = "Which annotation marks a Composable?",
                options = listOf("@Composable", "@Entity", "@Inject", "@Dao"),
                correctOptionIndex = 0,
                explanation = "@Composable is used for Compose UI functions.",
                topicTag = "Compose"
            ),
            QuizQuestion(
                id = "q2",
                questionText = "What emits reactive database updates in Room?",
                options = listOf("Intent", "Flow", "Bundle", "Parcel"),
                correctOptionIndex = 1,
                explanation = "Flow emits reactive updates from Room.",
                topicTag = "Room"
            )
        )

        val quiz = QuizEntity(
            id = "qz_ui_test",
            courseId = "crs_ui_test",
            courseTitle = "Android Quiz",
            timeLimitMinutes = 5,
            passMarkPercentage = 50,
            questionsJson = "[]"
        )

        var engineState by mutableStateOf<QuizEngineState>(
            QuizEngineState.Active(quiz = quiz, questions = questions)
        )

        composeTestRule.setContent {
            KnowledgeAcademyTheme {
                when (val s = engineState) {
                    is QuizEngineState.Active -> ActiveQuizEngineView(
                        state = s,
                        onSelectAnswer = { qIdx, optIdx ->
                            val updated = s.selectedAnswers.toMutableMap().apply { put(qIdx, optIdx) }
                            engineState = s.copy(selectedAnswers = updated)
                        },
                        onToggleFlag = {},
                        onGoToQuestion = { idx -> engineState = s.copy(currentQuestionIndex = idx) },
                        onPrevious = { engineState = s.copy(currentQuestionIndex = s.currentQuestionIndex - 1) },
                        onNext = { engineState = s.copy(currentQuestionIndex = s.currentQuestionIndex + 1) },
                        onSubmit = {
                            val summary = QuizEvaluator.evaluate(s.quiz, s.questions, s.selectedAnswers, 30)
                            engineState = QuizEngineState.Completed(summary)
                        },
                        onExit = { engineState = QuizEngineState.Idle }
                    )
                    is QuizEngineState.Completed -> QuizCompletionFeedbackView(
                        summary = s.summary,
                        onRetake = {},
                        onViewCertificates = {},
                        onDone = { engineState = QuizEngineState.Idle }
                    )
                    QuizEngineState.Idle -> Unit
                }
            }
        }

        // Answer Q1 correctly (option 0)
        composeTestRule.onNodeWithTag("quiz_option_0").performClick()
        composeTestRule.waitForIdle()

        // Move to Q2
        composeTestRule.onNodeWithTag("quiz_next_button").performClick()
        composeTestRule.waitForIdle()

        // Answer Q2 incorrectly (option 0 instead of 1)
        composeTestRule.onNodeWithTag("quiz_option_0").performClick()
        composeTestRule.waitForIdle()

        // Submit quiz and verify immediate feedback screen
        composeTestRule.onNodeWithTag("quiz_submit_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("quiz_feedback_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quiz_result_score").assertIsDisplayed()
        composeTestRule.onNodeWithText("50%").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quiz_feedback_list")
            .performScrollToNode(hasTestTag("quiz_feedback_item_0"))
        composeTestRule.onNodeWithText("@Composable is used for Compose UI functions.").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quiz_feedback_list")
            .performScrollToNode(hasTestTag("quiz_feedback_item_1"))
        composeTestRule.onNodeWithText("Flow emits reactive updates from Room.").assertIsDisplayed()
    }
}
