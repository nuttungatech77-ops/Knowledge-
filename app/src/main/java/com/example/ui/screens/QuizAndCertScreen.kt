package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CertificateEntity
import com.example.data.local.Converters
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.QuizEntity
import com.example.ui.MainUiState
import com.example.ui.quiz.ActiveQuizEngineView
import com.example.ui.quiz.QuizCompletionFeedbackView
import com.example.ui.quiz.QuizEngineState
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.Navy900

@Composable
fun QuizAndCertScreen(
    uiState: MainUiState,
    onStartQuiz: (QuizEntity) -> Unit,
    onSelectAnswer: (Int, Int) -> Unit,
    onToggleFlag: (Int) -> Unit,
    onGoToQuestion: (Int) -> Unit,
    onPreviousQuestion: () -> Unit,
    onNextQuestion: () -> Unit,
    onSubmitQuiz: () -> Unit,
    onRetakeQuiz: () -> Unit,
    onExitQuiz: () -> Unit,
    onReviewAttempt: (QuizEntity, QuizAttemptEntity) -> Unit,
    onOpenPaywall: () -> Unit
) {
    var selectedSection by remember { mutableIntStateOf(0) } // 0: Active Quizzes, 1: My Certificates
    var selectedCertificate by remember { mutableStateOf<CertificateEntity?>(null) }

    when (val engineState = uiState.quizEngineState) {
        is QuizEngineState.Active -> {
            ActiveQuizEngineView(
                state = engineState,
                onSelectAnswer = onSelectAnswer,
                onToggleFlag = onToggleFlag,
                onGoToQuestion = onGoToQuestion,
                onPrevious = onPreviousQuestion,
                onNext = onNextQuestion,
                onSubmit = onSubmitQuiz,
                onExit = onExitQuiz
            )
            return
        }
        is QuizEngineState.Completed -> {
            QuizCompletionFeedbackView(
                summary = engineState.summary,
                onRetake = onRetakeQuiz,
                onViewCertificates = {
                    onExitQuiz()
                    selectedSection = 1
                },
                onDone = onExitQuiz
            )
            return
        }
        QuizEngineState.Idle -> Unit
    }

    if (selectedCertificate != null) {
        BackHandler { selectedCertificate = null }
        CertificateCardFull(
            certificate = selectedCertificate!!,
            onDismiss = { selectedCertificate = null }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quiz_and_cert_screen")
    ) {
        // Top Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Navy900)
                .padding(16.dp)
        ) {
            Text(
                text = "Quizzes & Digital Certificates",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Pass end-of-course exams with instant grading and answer feedback",
                fontSize = 12.sp,
                color = Color.LightGray
            )
            Spacer(modifier = Modifier.height(12.dp))

            TabRow(
                selectedTabIndex = selectedSection,
                containerColor = Navy900,
                contentColor = AcademicGold
            ) {
                Tab(
                    selected = selectedSection == 0,
                    onClick = { selectedSection = 0 },
                    text = {
                        Text(
                            text = "Examinations (${uiState.quizzes.size})",
                            fontWeight = FontWeight.Bold,
                            color = if (selectedSection == 0) Color.White else Color.Gray
                        )
                    }
                )
                Tab(
                    selected = selectedSection == 1,
                    onClick = { selectedSection = 1 },
                    text = {
                        Text(
                            text = "Certificates (${uiState.certificates.size})",
                            fontWeight = FontWeight.Bold,
                            color = if (selectedSection == 1) Color.White else Color.Gray
                        )
                    }
                )
            }
        }

        if (selectedSection == 0) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (uiState.quizAttempts.isNotEmpty()) {
                    item {
                        val passedCount = uiState.quizAttempts.count { it.passed }
                        val avgScore = uiState.quizAttempts.map { it.scorePercentage }.average().toInt()
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceAround,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${uiState.quizAttempts.size}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Navy900)
                                    Text("Attempts", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$avgScore%", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Navy900)
                                    Text("Avg Score", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$passedCount", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = EmeraldSuccess)
                                    Text("Passed", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                items(uiState.quizzes, key = { it.id }) { quiz ->
                    val quizAttemptsForItem = uiState.quizAttempts.filter { it.quizId == quiz.id }
                    val latestAttempt = quizAttemptsForItem.firstOrNull()
                    val bestAttempt = quizAttemptsForItem.maxByOrNull { it.scorePercentage }

                    QuizCard(
                        quiz = quiz,
                        isSubscribed = uiState.user?.isSubscribed == true,
                        latestAttempt = latestAttempt,
                        bestScore = bestAttempt?.scorePercentage,
                        onStartQuiz = {
                            if (uiState.user?.isSubscribed != true) {
                                onOpenPaywall()
                            } else {
                                onStartQuiz(quiz)
                            }
                        },
                        onReviewLatest = {
                            if (latestAttempt != null) {
                                onReviewAttempt(quiz, latestAttempt)
                            }
                        }
                    )
                }
            }
        } else {
            if (uiState.certificates.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "No Certificates Earned Yet", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            text = "Complete courses and pass final quizzes with 70%+ to earn verified certificates",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(uiState.certificates) { cert ->
                        CertificateListItem(
                            certificate = cert,
                            onClick = { selectedCertificate = cert }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuizCard(
    quiz: QuizEntity,
    isSubscribed: Boolean,
    latestAttempt: QuizAttemptEntity?,
    bestScore: Int?,
    onStartQuiz: () -> Unit,
    onReviewLatest: () -> Unit
) {
    val questionCount = remember(quiz.questionsJson) {
        Converters().toQuestionList(quiz.questionsJson).size
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "PASS MARK: ${quiz.passMarkPercentage}%",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "$questionCount Questions",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${quiz.timeLimitMinutes} mins",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(text = quiz.courseTitle, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Multiple-Choice Assessment • Instant Feedback & Explanations",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (bestScore != null && latestAttempt != null) {
                Spacer(modifier = Modifier.height(10.dp))
                val passedBest = bestScore >= quiz.passMarkPercentage
                val badgeColor = if (passedBest) EmeraldSuccess else CrimsonError
                Surface(
                    color = badgeColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (passedBest) Icons.Default.CheckCircle else Icons.Default.History,
                                contentDescription = null,
                                tint = badgeColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Best: $bestScore% • Last: ${latestAttempt.scorePercentage}%",
                                color = badgeColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        Text(
                            text = if (passedBest) "PASSED" else "RETRY",
                            color = badgeColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (latestAttempt != null) {
                    OutlinedButton(
                        onClick = onReviewLatest,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("review_quiz_button_${quiz.id}"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.FactCheck,
                            contentDescription = "Review last attempt",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Review", fontWeight = FontWeight.SemiBold)
                    }
                }

                Button(
                    onClick = onStartQuiz,
                    colors = ButtonDefaults.buttonColors(containerColor = Navy900),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("start_quiz_button_${quiz.id}"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            !isSubscribed -> "Unlock Exam (₦1,000)"
                            latestAttempt != null -> "Retake Quiz"
                            else -> "Take Examination"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun CertificateListItem(certificate: CertificateEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Navy900)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_certificate_badge),
                contentDescription = "Seal",
                modifier = Modifier.size(54.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "OFFICIAL GRADUATION DIPLOMA", color = AcademicGold, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = certificate.courseTitle, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = "Issued to: ${certificate.studentName} • ${certificate.issueDate}", color = Color.LightGray, fontSize = 11.sp)
            }
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = AcademicGold)
        }
    }
}

@Composable
fun CertificateCardFull(certificate: CertificateEntity, onDismiss: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        IconButton(onClick = onDismiss) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Professional PDF Certificate View
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF5)),
            border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(AcademicGold, AcademicGold)))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_certificate_badge),
                    contentDescription = null,
                    modifier = Modifier.size(72.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "KNOWLEDGE ACADEMY ONLINE UNIVERSITY",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Navy900,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "OFFICIAL DIPLOMA OF COMPLETION",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AcademicGold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(text = "This is to certify that", fontSize = 12.sp, color = Color.Gray)
                Text(
                    text = certificate.studentName,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = Navy900
                )

                Text(text = "has successfully fulfilled all academic requirements for", fontSize = 12.sp, color = Color.Gray)

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = certificate.courseTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = Navy900
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Date: ${certificate.issueDate}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Cert No: ${certificate.certificateNumber}", fontSize = 10.sp, color = Color.Gray)
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = certificate.instructorSignature, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                        Text(text = "Verified Dean Signature", fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(containerColor = Navy900),
                modifier = Modifier.weight(1f)
            ) {
                Icon(imageVector = Icons.Default.Download, contentDescription = null, tint = AcademicGold)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Download PDF", color = AcademicGold)
            }

            OutlinedButton(
                onClick = {},
                modifier = Modifier.weight(1f)
            ) {
                Icon(imageVector = Icons.Default.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Badge")
            }
        }
    }
}
