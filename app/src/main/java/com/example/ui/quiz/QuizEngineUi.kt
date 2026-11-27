package com.example.ui.quiz

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.Navy900
import java.util.Locale

private val OptionLabels = listOf("A", "B", "C", "D", "E", "F")

@Composable
fun ActiveQuizEngineView(
    state: QuizEngineState.Active,
    onSelectAnswer: (questionIndex: Int, optionIndex: Int) -> Unit,
    onToggleFlag: (questionIndex: Int) -> Unit,
    onGoToQuestion: (index: Int) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSubmit: () -> Unit,
    onExit: () -> Unit
) {
    var showConfirmExitDialog by remember { mutableStateOf(false) }
    var showConfirmUnansweredDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (state.answeredCount > 0) {
            showConfirmExitDialog = true
        } else {
            onExit()
        }
    }

    val currentQuestion = state.currentQuestion
    val animatedProgress by animateFloatAsState(
        targetValue = state.progressFraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "quiz_progress"
    )

    val timerColor = when {
        state.remainingSeconds <= 30 -> CrimsonError
        state.remainingSeconds <= 60 -> Color(0xFFD97706)
        else -> MaterialTheme.colorScheme.primary
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("active_quiz_engine"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Top Quiz Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (state.answeredCount > 0) {
                            showConfirmExitDialog = true
                        } else {
                            onExit()
                        }
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("quiz_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Exit quiz"
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Question ${state.currentQuestionIndex + 1} of ${state.questions.size}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${state.answeredCount}/${state.questions.size} answered",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = timerColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, timerColor.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Remaining time",
                            tint = timerColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatSeconds(state.remainingSeconds),
                            color = timerColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.testTag("quiz_timer_text")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Completion Progress Bar
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Question Navigator Pills
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(state.questions) { idx, _ ->
                    val isCurrent = idx == state.currentQuestionIndex
                    val isAnswered = state.selectedAnswers.containsKey(idx)
                    val isFlagged = state.flaggedQuestions.contains(idx)

                    val pillBg = when {
                        isCurrent -> MaterialTheme.colorScheme.primary
                        isAnswered -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    val pillText = when {
                        isCurrent -> MaterialTheme.colorScheme.onPrimary
                        isAnswered -> MaterialTheme.colorScheme.onPrimaryContainer
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(pillBg)
                            .border(
                                width = if (isFlagged) 2.dp else 1.dp,
                                color = if (isFlagged) Color(0xFFD97706) else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { onGoToQuestion(idx) }
                            .testTag("quiz_question_pill_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${idx + 1}",
                            color = pillText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        if (isFlagged) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFD97706))
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Question & Multiple-Choice Options Area
            if (currentQuestion != null) {
                AnimatedContent(
                    targetState = state.currentQuestionIndex,
                    modifier = Modifier.weight(1f),
                    label = "question_transition"
                ) { qIdx ->
                    val question = state.questions[qIdx]
                    val selectedOption = state.selectedAnswers[qIdx]
                    val isFlagged = state.flaggedQuestions.contains(qIdx)

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = question.topicTag,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                            Text(
                                                text = "${question.points} pts",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        IconButton(
                                            onClick = { onToggleFlag(qIdx) },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("quiz_flag_button")
                                        ) {
                                            Icon(
                                                imageVector = if (isFlagged) Icons.Filled.Flag else Icons.Outlined.Flag,
                                                contentDescription = if (isFlagged) "Remove review flag" else "Flag question for review",
                                                tint = if (isFlagged) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = question.questionText,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 24.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.testTag("quiz_question_text")
                                    )
                                }
                            }
                        }

                        itemsIndexed(question.options) { optIdx, optText ->
                            val isSelected = selectedOption == optIdx
                            val containerColor by animateColorAsState(
                                targetValue = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                label = "option_bg"
                            )
                            val borderColor by animateColorAsState(
                                targetValue = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                },
                                label = "option_border"
                            )

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectAnswer(qIdx, optIdx) }
                                    .testTag("quiz_option_$optIdx"),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = containerColor),
                                border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = OptionLabels.getOrElse(optIdx) { "${optIdx + 1}" },
                                                color = if (isSelected) {
                                                    MaterialTheme.colorScheme.onPrimary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Text(
                                        text = optText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Icon(
                                        imageVector = if (isSelected) {
                                            Icons.Filled.CheckCircle
                                        } else {
                                            Icons.Filled.RadioButtonUnchecked
                                        },
                                        contentDescription = if (isSelected) "Selected" else "Not selected",
                                        tint = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                        },
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Navigation & Submit Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 2.dp,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onPrevious,
                        enabled = state.currentQuestionIndex > 0,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("quiz_prev_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous question",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Prev")
                    }

                    if (!state.isLastQuestion) {
                        Button(
                            onClick = onNext,
                            colors = ButtonDefaults.buttonColors(containerColor = Navy900),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quiz_next_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Next Question", color = Color.White, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                if (!state.allAnswered) {
                                    showConfirmUnansweredDialog = true
                                } else {
                                    onSubmit()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldSuccess
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quiz_submit_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DoneAll,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Submit & Grade", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showConfirmExitDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmExitDialog = false },
            title = { Text("Leave Examination?") },
            text = {
                Text("You have answered ${state.answeredCount} of ${state.questions.size} questions. Leaving now will discard your current attempt.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmExitDialog = false
                        onExit()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError)
                ) {
                    Text("Leave Quiz", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmExitDialog = false }) {
                    Text("Continue Quiz")
                }
            }
        )
    }

    if (showConfirmUnansweredDialog) {
        val remaining = state.questions.size - state.answeredCount
        AlertDialog(
            onDismissRequest = { showConfirmUnansweredDialog = false },
            title = { Text("Unanswered Questions") },
            text = {
                Text("You still have $remaining unanswered question(s). Do you want to submit now or review them first?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmUnansweredDialog = false
                        onSubmit()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess)
                ) {
                    Text("Submit Anyway", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmUnansweredDialog = false }) {
                    Text("Review Questions")
                }
            }
        )
    }
}

@Composable
fun QuizCompletionFeedbackView(
    summary: QuizResultSummary,
    onRetake: () -> Unit,
    onViewCertificates: () -> Unit,
    onDone: () -> Unit
) {
    BackHandler { onDone() }

    var filterMode by remember { mutableIntStateOf(0) } // 0: All, 1: Incorrect/Skipped, 2: Correct
    val filteredFeedback = remember(summary, filterMode) {
        when (filterMode) {
            1 -> summary.questionFeedbacks.filter { !it.isCorrect }
            2 -> summary.questionFeedbacks.filter { it.isCorrect }
            else -> summary.questionFeedbacks
        }
    }

    val statusColor = if (summary.passed) EmeraldSuccess else CrimsonError
    val animatedSweep by animateFloatAsState(
        targetValue = (summary.scorePercentage.coerceIn(0, 100) / 100f) * 360f,
        animationSpec = tween(durationMillis = 800),
        label = "score_ring"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quiz_feedback_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .testTag("quiz_feedback_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Score Summary Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Navy900)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                color = statusColor.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, statusColor)
                            ) {
                                Text(
                                    text = if (summary.passed) "EXAM PASSED" else "NEEDS IMPROVEMENT",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.8.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Animated Circular Score Gauge
                            Box(
                                modifier = Modifier.size(124.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val strokeWidth = 12.dp.toPx()
                                    val diameter = size.minDimension - strokeWidth
                                    val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                                    drawArc(
                                        color = Color.White.copy(alpha = 0.16f),
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = Size(diameter, diameter),
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        color = statusColor,
                                        startAngle = -90f,
                                        sweepAngle = animatedSweep,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = Size(diameter, diameter),
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${summary.scorePercentage}%",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 28.sp,
                                        modifier = Modifier.testTag("quiz_result_score")
                                    )
                                    Text(
                                        text = "${summary.correctCount}/${summary.totalQuestions}",
                                        color = Color.LightGray,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = summary.quiz.courseTitle,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = if (summary.passed) {
                                    "Excellent work! You exceeded the ${summary.quiz.passMarkPercentage}% pass threshold."
                                } else {
                                    "You scored below the ${summary.quiz.passMarkPercentage}% pass mark. Review the explanations below and try again."
                                },
                                color = Color.LightGray,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Telemetry Metrics Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                ResultStatPill(
                                    label = "Correct",
                                    value = "${summary.correctCount}",
                                    color = EmeraldSuccess
                                )
                                ResultStatPill(
                                    label = "Incorrect",
                                    value = "${summary.incorrectCount}",
                                    color = CrimsonError
                                )
                                ResultStatPill(
                                    label = "Skipped",
                                    value = "${summary.skippedCount}",
                                    color = Color(0xFFF59E0B)
                                )
                                ResultStatPill(
                                    label = "Time",
                                    value = formatSeconds(summary.timeSpentSeconds),
                                    color = Color(0xFF60A5FA)
                                )
                            }

                            if (summary.passed) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Surface(
                                    color = EmeraldSuccess.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.WorkspacePremium,
                                                contentDescription = null,
                                                tint = Color(0xFFFBBF24)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (summary.certificateAwarded) {
                                                    "New Graduation Certificate Issued!"
                                                } else {
                                                    "Certificate Unlocked for This Course"
                                                },
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                        TextButton(onClick = onViewCertificates) {
                                            Text("View", color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Filter Tabs for Feedback Review
                item {
                    Column {
                        Text(
                            text = "Immediate Answer Feedback",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = filterMode == 0,
                                onClick = { filterMode = 0 },
                                label = { Text("All (${summary.totalQuestions})") }
                            )
                            FilterChip(
                                selected = filterMode == 1,
                                onClick = { filterMode = 1 },
                                label = { Text("Missed (${summary.incorrectCount + summary.skippedCount})") }
                            )
                            FilterChip(
                                selected = filterMode == 2,
                                onClick = { filterMode = 2 },
                                label = { Text("Correct (${summary.correctCount})") }
                            )
                        }
                    }
                }

                if (filteredFeedback.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = if (filterMode == 1) "Zero missed questions — perfect score!" else "No questions match this filter.",
                                modifier = Modifier.padding(16.dp),
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(filteredFeedback, key = { it.question.id }) { feedback ->
                        QuestionFeedbackCard(feedback = feedback)
                    }
                }
            }

            // Bottom Action Bar
            Surface(
                tonalElevation = 3.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onRetake,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("quiz_retake_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Retake Quiz", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onDone,
                        colors = ButtonDefaults.buttonColors(containerColor = Navy900),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("quiz_done_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Done", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultStatPill(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = color,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp
        )
        Text(
            text = label,
            color = Color.LightGray,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun QuestionFeedbackCard(feedback: QuizQuestionFeedback) {
    val accentColor = when {
        feedback.isCorrect -> EmeraldSuccess
        feedback.isSkipped -> Color(0xFFD97706)
        else -> CrimsonError
    }
    val statusLabel = when {
        feedback.isCorrect -> "Correct (+${feedback.earnedPoints} pts)"
        feedback.isSkipped -> "Skipped"
        else -> "Incorrect"
    }
    val statusIcon = when {
        feedback.isCorrect -> Icons.Default.CheckCircle
        feedback.isSkipped -> Icons.Default.RemoveCircle
        else -> Icons.Default.Cancel
    }

    val selectedAnswerText = feedback.selectedOptionIndex
        ?.let { idx -> feedback.question.options.getOrNull(idx) }
        ?: "No answer selected"
    val correctAnswerText = feedback.question.options
        .getOrNull(feedback.question.correctOptionIndex)
        ?: ""

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quiz_feedback_item_${feedback.questionIndex}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Question ${feedback.questionIndex + 1} • ${feedback.question.topicTag}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    color = accentColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = statusLabel,
                            tint = accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = statusLabel,
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = feedback.question.questionText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            // User's Answer Box
            Surface(
                color = accentColor.copy(alpha = 0.08f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your Answer: ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = accentColor
                    )
                    Text(
                        text = selectedAnswerText,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (!feedback.isCorrect) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = EmeraldSuccess.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Correct Answer: ",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = EmeraldSuccess
                        )
                        Text(
                            text = correctAnswerText,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Immediate Explanation Box
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = "Explanation",
                        tint = AcademicGold,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = feedback.question.explanation,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

fun formatSeconds(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
