package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CourseEntity
import com.example.ui.MainUiState
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.Navy900

@Composable
fun CoursesScreen(
    uiState: MainUiState,
    onSelectCategory: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectCourse: (CourseEntity) -> Unit,
    onEnrollCourse: (String) -> Unit,
    onToggleBookmark: (CourseEntity) -> Unit = {},
    onToggleOfflineDownload: (CourseEntity) -> Unit = {},
    onOpenPaywall: () -> Unit
) {
    val categories = listOf("All", "Programming", "AI", "Finance", "Law", "Medicine", "Business", "Education")
    var selectedTab by remember { mutableStateOf(0) } // 0: Catalog, 1: My Courses, 2: Bookmarked & Offline Cache

    val filteredCourses = uiState.courses.filter { course ->
        val matchesCategory = uiState.selectedCategory == "All" || course.category.equals(uiState.selectedCategory, ignoreCase = true)
        val matchesSearch = course.title.contains(uiState.searchQuery, ignoreCase = true) ||
                course.description.contains(uiState.searchQuery, ignoreCase = true) ||
                course.instructorName.contains(uiState.searchQuery, ignoreCase = true)
        val matchesTab = when (selectedTab) {
            1 -> course.isEnrolled
            2 -> course.isBookmarked || course.isDownloadedForOffline
            else -> true
        }
        matchesCategory && matchesSearch && matchesTab
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("courses_screen")
    ) {
        // Search Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Navy900)
                .padding(16.dp)
        ) {
            Text(
                text = "Course Catalog & Learning",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search courses, instructors, topics...", fontSize = 13.sp) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("course_search_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = AcademicGold
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Tab Switcher
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Navy900,
                contentColor = AcademicGold
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("All (${uiState.courses.size})", fontWeight = FontWeight.Bold, color = if (selectedTab == 0) AcademicGold else Color.Gray) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Enrolled (${uiState.courses.count { it.isEnrolled }})", fontWeight = FontWeight.Bold, color = if (selectedTab == 1) AcademicGold else Color.Gray) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Offline / Saved (${uiState.courses.count { it.isBookmarked || it.isDownloadedForOffline }})", fontWeight = FontWeight.Bold, color = if (selectedTab == 2) AcademicGold else Color.Gray) }
                )
            }
        }

        // Category Filter Chips
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { cat ->
                val isSelected = uiState.selectedCategory == cat
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(cat, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AcademicGold,
                        selectedLabelColor = Navy900
                    )
                )
            }
        }

        // Courses List
        if (filteredCourses.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (selectedTab == 1) "No enrolled courses yet" else "No courses found",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = if (selectedTab == 1) "Explore the catalog and enroll to start learning" else "Try clearing your search or category filter",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filteredCourses) { course ->
                    CourseListItemCard(
                        course = course,
                        isSubscribed = uiState.user?.isSubscribed == true,
                        onClick = {
                            if (uiState.user?.isSubscribed != true) {
                                onOpenPaywall()
                            } else {
                                onSelectCourse(course)
                            }
                        },
                        onEnroll = {
                            if (uiState.user?.isSubscribed != true) {
                                onOpenPaywall()
                            } else {
                                onEnrollCourse(course.id)
                            }
                        },
                        onToggleBookmark = { onToggleBookmark(course) },
                        onToggleOfflineDownload = { onToggleOfflineDownload(course) }
                    )
                }
            }
        }
    }
}

@Composable
fun CourseListItemCard(
    course: CourseEntity,
    isSubscribed: Boolean,
    onClick: () -> Unit,
    onEnroll: () -> Unit,
    onToggleBookmark: () -> Unit = {},
    onToggleOfflineDownload: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("course_card_${course.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_course_tech),
                    contentDescription = course.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Category & Lock/Offline/Bookmark overlays
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Navy900.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = course.category,
                            color = AcademicGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Bookmark Action Button
                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier
                                .size(32.dp)
                                .background(Navy900.copy(alpha = 0.8f), CircleShape)
                        ) {
                            Icon(
                                imageVector = if (course.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = AcademicGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Offline Download Action Button
                        IconButton(
                            onClick = onToggleOfflineDownload,
                            modifier = Modifier
                                .size(32.dp)
                                .background(if (course.isDownloadedForOffline) Color(0xFF065F46) else Navy900.copy(alpha = 0.8f), CircleShape)
                        ) {
                            Icon(
                                imageVector = if (course.isDownloadedForOffline) Icons.Default.OfflinePin else Icons.Default.DownloadForOffline,
                                contentDescription = "Offline Cache",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        if (!isSubscribed) {
                            Surface(
                                color = Color(0xFF991B1B),
                                shape = CircleShape
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Locked",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .padding(6.dp)
                                        .size(16.dp)
                                )
                            }
                        } else if (course.isEnrolled) {
                            Surface(
                                color = Color(0xFF065F46),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Enrolled",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = course.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Instructor: ${course.instructorName}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = course.description,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (course.isEnrolled) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Course Progress", fontSize = 11.sp, color = Color.Gray)
                            Text(text = "${course.progressPercent}%", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { course.progressPercent / 100f },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = AcademicGold
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = AcademicGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(text = "${course.rating}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Icon(imageVector = Icons.Default.Schedule, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(text = "${course.durationHours} hrs", fontSize = 12.sp, color = Color.Gray)
                        }

                        Button(
                            onClick = onEnroll,
                            colors = ButtonDefaults.buttonColors(containerColor = Navy900),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(text = if (isSubscribed) "Enroll Free" else "Unlock Access", fontSize = 12.sp, color = AcademicGold)
                        }
                    }
                }
            }
        }
    }
}
