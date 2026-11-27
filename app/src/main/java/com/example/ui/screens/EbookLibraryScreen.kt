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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.EbookEntity
import com.example.ui.MainUiState
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.Navy900

@Composable
fun EbookLibraryScreen(
    uiState: MainUiState,
    onSelectEbook: (EbookEntity) -> Unit,
    onToggleBookmark: (String, Boolean, Int) -> Unit,
    onOpenPaywall: () -> Unit
) {
    val categories = listOf("All", "Programming", "AI", "Finance", "Law", "Medicine", "Business")
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedBook by remember { mutableStateOf<EbookEntity?>(null) }

    val filteredBooks = uiState.ebooks.filter {
        selectedCategory == "All" || it.category.equals(selectedCategory, ignoreCase = true)
    }

    if (selectedBook != null) {
        // Ebook Reader Mode
        EbookReaderView(
            ebook = selectedBook!!,
            onClose = { selectedBook = null },
            onToggleBookmark = {
                onToggleBookmark(selectedBook!!.id, selectedBook!!.isBookmarked, selectedBook!!.readPercentage)
            }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("ebook_library_screen")
        ) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Navy900)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Digital E-Book Library",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Academic textbooks, handbooks, research papers & EPUBs",
                    fontSize = 12.sp,
                    color = Color.LightGray
                )
            }

            // Categories
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    val isSel = selectedCategory == cat
                    FilterChip(
                        selected = isSel,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AcademicGold,
                            selectedLabelColor = Navy900
                        )
                    )
                }
            }

            // Book List
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filteredBooks) { ebook ->
                    EbookListItemCard(
                        ebook = ebook,
                        isSubscribed = uiState.user?.isSubscribed == true,
                        onClick = {
                            if (uiState.user?.isSubscribed != true) {
                                onOpenPaywall()
                            } else {
                                onSelectEbook(ebook)
                                selectedBook = ebook
                            }
                        },
                        onBookmark = {
                            onToggleBookmark(ebook.id, ebook.isBookmarked, ebook.readPercentage)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun EbookListItemCard(
    ebook: EbookEntity,
    isSubscribed: Boolean,
    onClick: () -> Unit,
    onBookmark: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_ebook_cover),
                contentDescription = ebook.title,
                modifier = Modifier
                    .width(80.dp)
                    .height(110.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = ebook.category,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    IconButton(onClick = onBookmark) {
                        Icon(
                            imageVector = if (ebook.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = AcademicGold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(text = ebook.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 2)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = "Author: ${ebook.author}", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "${ebook.pagesCount} pages • PDF/EPUB", fontSize = 11.sp, color = Color.Gray)

                Spacer(modifier = Modifier.height(6.dp))

                if (!isSubscribed) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = Color.Red, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Locked (Requires Subscription)", fontSize = 11.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.AutoStories, contentDescription = null, tint = AcademicGold, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Tap to Read Online", fontSize = 11.sp, color = AcademicGold, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun EbookReaderView(ebook: EbookEntity, onClose: () -> Unit, onToggleBookmark: () -> Unit) {
    var fontSizeSp by remember { mutableFloatStateOf(16f) }
    var readerTheme by remember { mutableIntStateOf(0) } // 0: White, 1: Sepia, 2: Dark

    val bgColor = when (readerTheme) {
        1 -> Color(0xFFFBF0D9)
        2 -> Color(0xFF121212)
        else -> Color.White
    }

    val textColor = when (readerTheme) {
        2 -> Color.LightGray
        else -> Color.Black
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        // Reader Top Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Navy900)
                .padding( horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Close", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = ebook.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White,
                    maxLines = 1
                )
            }

            Row {
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (ebook.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = AcademicGold
                    )
                }
            }
        }

        // Settings Bar (Font size, Theme)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Navy900.copy(alpha = 0.9f))
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Text Size:", color = Color.White, fontSize = 11.sp)
                IconButton(onClick = { if (fontSizeSp > 12f) fontSizeSp -= 2f }) {
                    Text("A-", color = AcademicGold, fontWeight = FontWeight.Bold)
                }
                Text(text = "${fontSizeSp.toInt()}sp", color = Color.White, fontSize = 12.sp)
                IconButton(onClick = { if (fontSizeSp < 28f) fontSizeSp += 2f }) {
                    Text("A+", color = AcademicGold, fontWeight = FontWeight.Bold)
                }
            }

            Row {
                IconButton(onClick = { readerTheme = 0 }) {
                    Surface(modifier = Modifier.size(20.dp), shape = CircleShape, color = Color.White) {}
                }
                IconButton(onClick = { readerTheme = 1 }) {
                    Surface(modifier = Modifier.size(20.dp), shape = CircleShape, color = Color(0xFFFBF0D9)) {}
                }
                IconButton(onClick = { readerTheme = 2 }) {
                    Surface(modifier = Modifier.size(20.dp), shape = CircleShape, color = Color.DarkGray) {}
                }
            }
        }

        // Ebook Content Scroll
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            item {
                Text(
                    text = ebook.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = (fontSizeSp + 4).sp,
                    color = textColor,
                    fontFamily = FontFamily.Serif
                )
                Text(
                    text = "By ${ebook.author} • Knowledge Academy Academic Press",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = ebook.sampleText,
                    fontSize = fontSizeSp.sp,
                    color = textColor,
                    fontFamily = FontFamily.Serif,
                    lineHeight = (fontSizeSp * 1.5f).sp
                )
            }
        }
    }
}
