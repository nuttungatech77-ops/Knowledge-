package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.data.local.CourseEntity
import com.example.data.local.LessonEntity
import com.example.ui.MainUiState
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900

@Composable
fun CourseDetailAndPlayerScreen(
    course: CourseEntity,
    lessons: List<LessonEntity>,
    activeLesson: LessonEntity?,
    uiState: MainUiState,
    onSelectLesson: (LessonEntity) -> Unit,
    onSaveNote: (String, String, Boolean, Long) -> Unit,
    onBackToCatalog: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(true) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var playPositionMs by remember { mutableLongStateOf(activeLesson?.playPositionMs ?: 0L) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Lessons, 1: Notes, 2: Discussion, 3: Overview
    var currentNoteText by remember(activeLesson) { mutableStateOf(activeLesson?.savedNote ?: "") }
    var userQuestionText by remember { mutableStateOf("") }
    val discussions = remember { mutableStateListOf(
        Pair("Amina Bello", "How do we handle state persistence across recompositions in Jetpack Compose?"),
        Pair("Prof. Fatima Zahra", "Great question Amina! Remember to use rememberSaveable or hold state in ViewModel StateFlow.")
    ) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("course_detail_and_player_screen")
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Navy900)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackToCatalog) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = course.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White,
                    maxLines = 1
                )
                Text(
                    text = activeLesson?.title ?: "Select a lesson",
                    fontSize = 12.sp,
                    color = AcademicGold,
                    maxLines = 1
                )
            }
        }

        // Simulated High-Tech Video Player
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Black),
            shape = RoundedCornerShape(0.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                // Background grid effect
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "KNOWLEDGE ACADEMY LECTURE STREAM",
                        color = Color.DarkGray,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = activeLesson?.title ?: course.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = AcademicGold.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "HD 1080p • Speed ${playbackSpeed}x",
                            color = AcademicGold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // Controls Overlay
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        // Playback Speed Button
                        Surface(
                            color = Color.Black.copy(alpha = 0.7f),
                            shape = CircleShape,
                            modifier = Modifier.clickable {
                                playbackSpeed = when (playbackSpeed) {
                                    1.0f -> 1.5f
                                    1.5f -> 2.0f
                                    2.0f -> 0.5f
                                    else -> 1.0f
                                }
                            }
                        ) {
                            Text(
                                text = "${playbackSpeed}x",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Play Pause Center
                    IconButton(
                        onClick = { isPlaying = !isPlaying },
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .size(52.dp)
                            .background(Navy900.copy(alpha = 0.8f), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = AcademicGold,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    // Progress Slider
                    Column {
                        Slider(
                            value = (playPositionMs / 1000f).coerceIn(0f, 100f),
                            onValueChange = { playPositionMs = (it * 1000).toLong() },
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = AcademicGold,
                                activeTrackColor = AcademicGold,
                                inactiveTrackColor = Color.Gray
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "12:45 / ${activeLesson?.durationMinutes ?: 25}:00", color = Color.White, fontSize = 10.sp)
                            Text(text = "Resume Playback", color = AcademicGold, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // Tabs
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Navy800,
            contentColor = AcademicGold
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Text("Lessons (${lessons.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(12.dp), color = if (selectedTab == 0) AcademicGold else Color.Gray)
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Text("Notes", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(12.dp), color = if (selectedTab == 1) AcademicGold else Color.Gray)
            }
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) {
                Text("Q&A Forum", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(12.dp), color = if (selectedTab == 2) AcademicGold else Color.Gray)
            }
            Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }) {
                Text("Overview", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(12.dp), color = if (selectedTab == 3) AcademicGold else Color.Gray)
            }
        }

        // Tab Content
        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> {
                    // Lessons List
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(lessons) { lsn ->
                            val isCurrent = lsn.id == activeLesson?.id
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectLesson(lsn) },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                onSaveNote(lsn.id, lsn.savedNote, !lsn.isCompleted, playPositionMs)
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (lsn.isCompleted) Icons.Default.CheckCircle else Icons.Default.PlayCircleOutline,
                                                contentDescription = null,
                                                tint = if (lsn.isCompleted) Color(0xFF059669) else AcademicGold
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = lsn.title,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                            Text(
                                                text = "${lsn.chapterTitle} • ${lsn.durationMinutes} mins",
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    }

                                    if (lsn.savedNote.isNotEmpty()) {
                                        Icon(
                                            imageVector = Icons.Default.StickyNote2,
                                            contentDescription = "Note attached",
                                            tint = AcademicGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Notes Editor
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "My Notes for: ${activeLesson?.title ?: "Current Lesson"}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = currentNoteText,
                            onValueChange = { currentNoteText = it },
                            placeholder = { Text("Write your study notes, code snippets, or key definitions here...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .testTag("lesson_notes_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                activeLesson?.let {
                                    onSaveNote(it.id, currentNoteText, it.isCompleted, playPositionMs)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AcademicGold),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Save, contentDescription = null, tint = Navy900)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save Study Note", color = Navy900, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                2 -> {
                    // Q&A Discussion Forum
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text(text = "Student & Faculty Discussion", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(8.dp))

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(discussions) { (author, text) ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(text = author, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = AcademicGold)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(text = text, fontSize = 13.sp)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = userQuestionText,
                                onValueChange = { userQuestionText = it },
                                placeholder = { Text("Ask a question...") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = {
                                    if (userQuestionText.isNotBlank()) {
                                        discussions.add(Pair(uiState.user?.fullName ?: "Student", userQuestionText))
                                        userQuestionText = ""
                                    }
                                },
                                modifier = Modifier.background(Navy900, CircleShape)
                            ) {
                                Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = AcademicGold)
                            }
                        }
                    }
                }

                3 -> {
                    // Overview
                    LazyColumn(contentPadding = PaddingValues(16.dp)) {
                        item {
                            Text(text = "Instructor", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = course.instructorName, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AcademicGold)
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(text = "Description", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = course.description, fontSize = 13.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(text = "Course Requirements", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = course.requirements, fontSize = 13.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(text = "Expected Outcomes", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = course.outcomes, fontSize = 13.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}
