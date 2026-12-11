package com.lawgat.prep.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lawgat.prep.ui.theme.GoldAccent
import com.lawgat.prep.ui.viewmodel.LawGatViewModel
import com.lawgat.prep.ui.viewmodel.Screen

@Composable
fun BookmarksScreen(
    viewModel: LawGatViewModel,
    modifier: Modifier = Modifier
) {
    val bookmarks by viewModel.bookmarks.collectAsState()

    // Separate based on type
    val topicBookmarks = bookmarks.filter { it.type == "topic" }
    val questionBookmarks = bookmarks.filter { it.type == "mcq" || it.type == "past_paper" }

    var selectedSection by remember { mutableStateOf(0) } // 0 = Topics, 1 = Questions
    val sections = listOf("Bookmarked Topics (${topicBookmarks.size})", "Saved MCQs (${questionBookmarks.size})")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("bookmarks_screen")
    ) {
        ScreenHeader(
            title = "Bookmarks Vault",
            subtitle = "Your personalized collection of topics and assessments",
            onBackClick = { viewModel.navigateBack() }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Tabrow
        TabRow(
            selectedTabIndex = selectedSection,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth().testTag("bookmark_tabs")
        ) {
            sections.forEachIndexed { index, name ->
                Tab(
                    selected = selectedSection == index,
                    onClick = { selectedSection = index },
                    modifier = Modifier.testTag("bookmark_tab_$index"),
                    text = {
                        Text(
                            text = name,
                            fontWeight = if (selectedSection == index) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.sp
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Empty State Check
        val activeList = if (selectedSection == 0) topicBookmarks else questionBookmarks

        if (activeList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkBorder,
                        contentDescription = "No Bookmarks",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Your Bookmark Vault is Empty",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Bookmark fundamental articles, key definitions, or tricky exam quizzes as you research. They'll show up here offline.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            }
        } else {
            // LazyColumn mapping
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(activeList) { bookmark ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bookmark_card_${bookmark.id}")
                            .clickable {
                                if (bookmark.type == "topic") {
                                    // Navigate to details directly! But we need to know what subject matches this topic.
                                    // We can scan subjects to extract subject matching topic.
                                    val matchSubject = viewModel.repository
                                        .getSubjects()
                                        .find { s -> s.topics.any { t -> t.id == bookmark.itemId } }
                                    if (matchSubject != null) {
                                        viewModel.navigateTo(
                                            Screen.TopicDetails(
                                                subjectId = matchSubject.id,
                                                topicId = bookmark.itemId
                                            )
                                        )
                                    }
                                } else {
                                    // If question bookmark, we can open the parent topic which is in the subtitle metadata!
                                    val matchedTopic = viewModel.repository
                                        .getSubjects()
                                        .flatMap { it.topics }
                                        .find { t -> t.mcqs.any { m -> m.id == bookmark.itemId } || t.pastPapers.any { p -> p.id == bookmark.itemId } }
                                    if (matchedTopic != null) {
                                        viewModel.navigateTo(
                                            Screen.TopicDetails(
                                                subjectId = matchedTopic.subjectId,
                                                topicId = matchedTopic.id
                                            )
                                        )
                                    }
                                }
                            }
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(12.dp)
                            ),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(0.85f)
                            ) {
                                Box {
                                    Icon(
                                        imageVector = Icons.Default.Bookmark,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = bookmark.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = bookmark.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Go",
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                                modifier = Modifier.weight(0.15f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}
