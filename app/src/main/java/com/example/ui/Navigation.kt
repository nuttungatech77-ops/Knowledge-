package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserRole
import com.example.ui.components.SubscriptionDialog
import com.example.ui.screens.*
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.Navy900

enum class AcademyTab(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    HOME("Home", Icons.Default.School),
    COURSES("Courses", Icons.Default.MenuBook),
    EBOOKS("E-Books", Icons.Default.AutoStories),
    QUIZ_CERTS("Exams", Icons.Default.WorkspacePremium),
    DASHBOARD_AI("AI Tutor", Icons.Default.SmartToy),
    ADMIN("Admin", Icons.Default.AdminPanelSettings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KnowledgeAcademyApp(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    var currentTab by remember { mutableStateOf(AcademyTab.HOME) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = AcademicGold,
                            shape = CircleShape,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.School,
                                    contentDescription = null,
                                    tint = Navy900,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Knowledge Academy",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Online University",
                                fontSize = 10.sp,
                                color = AcademicGold
                            )
                        }
                    }
                },
                actions = {
                    // Subscription status pill
                    Surface(
                        onClick = { viewModel.showPaywall(true) },
                        color = if (uiState.user?.isSubscribed == true) Color(0xFF065F46) else AcademicGold,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (uiState.user?.isSubscribed == true) Icons.Default.Verified else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (uiState.user?.isSubscribed == true) Color.White else Navy900,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (uiState.user?.isSubscribed == true) "PRO" else "₦1,000/mo",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (uiState.user?.isSubscribed == true) Color.White else Navy900
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Navy900)
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Navy900,
                contentColor = AcademicGold
            ) {
                AcademyTab.entries.forEach { tab ->
                    // Show admin tab if user is INSTRUCTOR, ADMIN, or SUPER_ADMIN
                    if (tab == AcademyTab.ADMIN && uiState.user?.role == UserRole.STUDENT) {
                        return@forEach
                    }

                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                                tint = if (currentTab == tab) AcademicGold else Color.Gray
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 10.sp,
                                fontWeight = if (currentTab == tab) FontWeight.Bold else FontWeight.Normal,
                                color = if (currentTab == tab) AcademicGold else Color.Gray
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.activeCourse != null -> {
                    CourseDetailAndPlayerScreen(
                        course = uiState.activeCourse!!,
                        lessons = uiState.activeCourseLessons,
                        activeLesson = uiState.activeLesson,
                        uiState = uiState,
                        onSelectLesson = { viewModel.selectLesson(it) },
                        onSaveNote = { lsnId, note, comp, pos ->
                            viewModel.saveLessonProgress(lsnId, note, comp, pos)
                        },
                        onBackToCatalog = { viewModel.selectCourse(uiState.courses.first()) /* Reset view */ }
                    )
                }
                else -> {
                    when (currentTab) {
                        AcademyTab.HOME -> LandingHomeScreen(
                            uiState = uiState,
                            onNavigateToCourses = { currentTab = AcademyTab.COURSES },
                            onNavigateToEbooks = { currentTab = AcademyTab.EBOOKS },
                            onOpenPaywall = { viewModel.showPaywall(true) },
                            onSelectCourse = { viewModel.selectCourse(it) }
                        )

                        AcademyTab.COURSES -> CoursesScreen(
                            uiState = uiState,
                            onSelectCategory = { viewModel.selectCategory(it) },
                            onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                            onSelectCourse = { viewModel.selectCourse(it) },
                            onEnrollCourse = { viewModel.enrollInCourse(it) },
                            onToggleBookmark = { viewModel.toggleCourseBookmark(it) },
                            onToggleOfflineDownload = { viewModel.toggleCourseOfflineDownload(it) },
                            onOpenPaywall = { viewModel.showPaywall(true) }
                        )

                        AcademyTab.EBOOKS -> EbookLibraryScreen(
                            uiState = uiState,
                            onSelectEbook = { viewModel.selectEbook(it) },
                            onToggleBookmark = { id, bm, prg ->
                                viewModel.toggleEbookBookmark(id, bm, prg)
                            },
                            onOpenPaywall = { viewModel.showPaywall(true) }
                        )

                        AcademyTab.QUIZ_CERTS -> QuizAndCertScreen(
                            uiState = uiState,
                            onStartQuiz = { viewModel.startQuiz(it) },
                            onSelectAnswer = { qIdx, optIdx -> viewModel.selectQuizAnswer(qIdx, optIdx) },
                            onToggleFlag = { viewModel.toggleFlagQuestion(it) },
                            onGoToQuestion = { viewModel.goToQuizQuestion(it) },
                            onPreviousQuestion = { viewModel.previousQuizQuestion() },
                            onNextQuestion = { viewModel.nextQuizQuestion() },
                            onSubmitQuiz = { viewModel.submitActiveQuiz() },
                            onRetakeQuiz = { viewModel.retakeActiveQuiz() },
                            onExitQuiz = { viewModel.exitQuizEngine() },
                            onReviewAttempt = { quiz, attempt -> viewModel.reviewPastQuizAttempt(quiz, attempt) },
                            onOpenPaywall = { viewModel.showPaywall(true) }
                        )

                        AcademyTab.DASHBOARD_AI -> DashboardAndAiScreen(
                            uiState = uiState,
                            onSendAiMessage = { viewModel.sendAiMessage(it) },
                            onOpenPaywall = { viewModel.showPaywall(true) }
                        )

                        AcademyTab.ADMIN -> AdminPanelScreen(
                            uiState = uiState,
                            onSwitchRole = { viewModel.switchRole(it) },
                            onCreateCourse = { t, c, d, i -> viewModel.addNewCourse(t, c, d, i) }
                        )
                    }
                }
            }

            // Notification Snackbar
            AnimatedVisibility(visible = uiState.paymentSuccessMessage != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.TopCenter),
                    color = Color(0xFF065F46),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = uiState.paymentSuccessMessage ?: "",
                            color = Color.White,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { viewModel.clearPaymentMessage() }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                }
            }

            // Paywall Dialog
            if (uiState.showPaywall) {
                SubscriptionDialog(
                    selectedGateway = uiState.activePaymentGateway,
                    onGatewaySelected = { viewModel.setPaymentGateway(it) },
                    onConfirmPayment = { viewModel.processPayment() },
                    onDismiss = { viewModel.showPaywall(false) }
                )
            }
        }
    }
}
