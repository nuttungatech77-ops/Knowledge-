package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainUiState
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900

@Composable
fun DashboardAndAiScreen(
    uiState: MainUiState,
    onSendAiMessage: (String) -> Unit,
    onOpenPaywall: () -> Unit
) {
    var selectedSubTab by remember { mutableIntStateOf(0) } // 0: Student Dashboard, 1: AI Assistant
    var chatInputText by remember { mutableStateOf("") }

    val user = uiState.user

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_and_ai_screen")
    ) {
        // Student Profile Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Navy900),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = AcademicGold,
                            shape = CircleShape,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = user?.fullName?.take(2) ?: "NT",
                                    fontWeight = FontWeight.Bold,
                                    color = Navy900,
                                    fontSize = 18.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = user?.fullName ?: "Nuhu Tunga", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(text = user?.email ?: "student@knowledgeacademy.edu", color = Color.LightGray, fontSize = 12.sp)
                        }
                    }

                    Surface(
                        color = if (user?.isSubscribed == true) Color(0xFF065F46) else Color(0xFF991B1B),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (user?.isSubscribed == true) "Active Sub" else "Locked",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Gamification Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.LocalFireDepartment, contentDescription = null, tint = Color(0xFFF97316))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "${user?.streakDays ?: 7} Day Streak", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = null, tint = AcademicGold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "${user?.points ?: 2450} Points", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.WorkspacePremium, contentDescription = null, tint = Color(0xFF60A5FA))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "${uiState.certificates.size} Certs", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        // Sub Tabs
        TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = AcademicGold
        ) {
            Tab(selected = selectedSubTab == 0, onClick = { selectedSubTab = 0 }) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Dashboard, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Dashboard", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
            Tab(selected = selectedSubTab == 1, onClick = { selectedSubTab = 1 }) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.SmartToy, contentDescription = null, modifier = Modifier.size(16.dp), tint = AcademicGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Gemini AI Tutor", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AcademicGold)
                }
            }
        }

        // Content
        if (selectedSubTab == 0) {
            // Dashboard View
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(text = "Subscription Management", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "Plan: Monthly University All-Access", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = "Fee: ₦1,000 / month", fontSize = 13.sp, color = AcademicGold, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = onOpenPaywall,
                                colors = ButtonDefaults.buttonColors(containerColor = Navy900)
                            ) {
                                Text("Renew / Manage Subscription", color = AcademicGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                item {
                    Text(text = "Enrolled Learning Progress", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                items(uiState.courses.filter { it.isEnrolled }) { course ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = course.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { course.progressPercent / 100f },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = AcademicGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "${course.progressPercent}% Completed", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }
        } else {
            // Gemini AI Tutor Assistant View
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Quick prompt suggestions
                Text(text = "Suggested Prompts:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))

                val quickPrompts = listOf(
                    "Summarize my Kotlin Compose lesson",
                    "Explain Transformer Self-Attention simply",
                    "Create a 30-day AI study plan",
                    "Generate 3 practice quiz questions"
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickPrompts) { prompt ->
                        SuggestionChip(
                            onClick = { onSendAiMessage(prompt) },
                            label = { Text(prompt, fontSize = 11.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Chat Messages List
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.aiMessages) { (role, text) ->
                        val isUser = role == "user"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Card(
                                modifier = Modifier.widthIn(max = 280.dp),
                                shape = RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isUser) 16.dp else 0.dp,
                                    bottomEnd = if (isUser) 0.dp else 16.dp
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isUser) AcademicGold else Navy900
                                )
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = if (isUser) "You" else "Gemini AI Tutor",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (isUser) Navy900 else AcademicGold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = text,
                                        fontSize = 13.sp,
                                        color = if (isUser) Navy900 else Color.White
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.isAiLoading) {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = AcademicGold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Gemini AI is analyzing academic materials...", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Input Bar
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = chatInputText,
                        onValueChange = { chatInputText = it },
                        placeholder = { Text("Ask Gemini AI Tutor...", fontSize = 13.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_chat_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (chatInputText.isNotBlank()) {
                                onSendAiMessage(chatInputText)
                                chatInputText = ""
                            }
                        },
                        modifier = Modifier
                            .background(Navy900, CircleShape)
                            .testTag("ai_send_button")
                    ) {
                        Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = AcademicGold)
                    }
                }
            }
        }
    }
}
