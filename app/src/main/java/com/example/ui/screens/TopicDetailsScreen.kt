package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Mcq
import com.example.data.model.PastPaperQuestion
import com.example.data.model.SectionArticle
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NeonCyan
import com.example.ui.viewmodel.LawGatViewModel
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset

@Composable
fun TopicDetailsScreen(
    subjectId: String,
    topicId: String,
    viewModel: LawGatViewModel,
    modifier: Modifier = Modifier
) {
    val subject = viewModel.repository.getSubjectById(subjectId) ?: return
    val topic = viewModel.repository.getTopic(subjectId, topicId) ?: return
    val completedTopics by viewModel.completedTopics.collectAsState()
    val isCompleted = completedTopics.any { it.id == topicId }

    // Bookmark Check
    val isBookmarked by viewModel.isItemIdBookmarked("topic_$topicId").collectAsState(initial = false)

    // Current Tab Management
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Briefing", "Articles", "MCQ Practice", "Past Papers")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("topic_details_${topicId}")
    ) {
        // --- HEADER WITH BOOKMARK TOGGLING ---
        ScreenHeader(
            title = topic.title,
            subtitle = subject.name,
            onBackClick = { viewModel.navigateBack() },
            actions = {
                // Topic Bookmark Button
                IconButton(
                    onClick = {
                        viewModel.toggleBookmark(
                            id = "topic_$topicId",
                            type = "topic",
                            itemId = topicId,
                            title = topic.title,
                            subtitle = subject.name
                        )
                    },
                    modifier = Modifier.testTag("topic_bookmark_toggle")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (isBookmarked) GoldAccent else MaterialTheme.colorScheme.onBackground
                    )
                }

                // Complete Status Button
                IconButton(
                    onClick = {
                        viewModel.setTopicCompletedState(topicId, subjectId, !isCompleted)
                    },
                    modifier = Modifier.testTag("topic_complete_toggle")
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircleOutline,
                        contentDescription = "Mark status complete",
                        tint = if (isCompleted) Color(subject.gradientEnd) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f)
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // --- CUSTOM TAB SELECTOR BAR ---
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary,
            edgePadding = 0.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = Color(subject.gradientEnd)
                )
            },
            modifier = Modifier.fillMaxWidth().testTag("topic_tabs")
        ) {
            tabs.forEachIndexed { index, tabName ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    modifier = Modifier.testTag("tab_$index"),
                    text = {
                        Text(
                            text = tabName,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.sp,
                            color = if (selectedTab == index) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- DYNAMIC CONTENT BODY PACK — TAB SWITCHED CORRESPONDENCE ---
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (selectedTab) {
                0 -> BriefingTabContent(topic, colorStart = subject.gradientStart, colorEnd = subject.gradientEnd)
                1 -> ArticlesTabContent(topic.importantSections, colorEnd = subject.gradientEnd)
                2 -> McqTabContent(topic.mcqs, viewModel)
                3 -> PastPapersTabContent(topic.pastPapers, viewModel)
            }
        }
    }
}

// --- BRIEFING TAB ---
@Composable
fun BriefingTabContent(
    topic: com.example.data.model.Topic,
    colorStart: Long,
    colorEnd: Long
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Overview Summary
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Feed,
                        contentDescription = "Overview",
                        tint = Color(colorEnd),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Legislative Overview",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = topic.overview,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    lineHeight = 22.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Key Concepts bullets
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = null,
                        tint = Color(colorEnd),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Core Doctrines & Principles",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                topic.keyConcepts.forEach { concept ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "✦",
                            color = Color(colorEnd),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 10.dp, top = 2.dp)
                        )
                        Text(
                            text = concept,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Exam Revision Tips
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = GoldAccent.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(12.dp)
                ),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = GoldAccent.copy(alpha = 0.05f)
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = "Tips",
                        tint = GoldAccent,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "High-Yield Exam Tips",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                topic.examTips.forEach { tip ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier
                                .size(16.dp)
                                .padding(end = 4.dp, top = 3.dp)
                        )
                        Text(
                            text = tip,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}


// --- LEGISLATIVE ARTICLES TAB ---
@Composable
fun ArticlesTabContent(
    sections: List<SectionArticle>,
    colorEnd: Long
) {
    if (sections.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "No legislative articles available for this topic.", style = MaterialTheme.typography.bodyMedium)
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Statutory Statutes & Act Sections",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        sections.forEach { section ->
            var expanded by remember { mutableStateOf(false) }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .testTag("article_${section.reference}")
                    .clickable { expanded = !expanded }
                    .border(
                        width = 1.dp,
                        color = if (expanded) Color(colorEnd).copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (expanded) Color(colorEnd).copy(alpha = 0.03f) else MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Gavel,
                                contentDescription = null,
                                tint = Color(colorEnd),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = section.reference,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(colorEnd)
                            )
                        }
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Expand details",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }

                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 6.dp)
                    )

                    AnimatedVisibility(
                        visible = expanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 10.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                            )
                            Text(
                                text = section.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                lineHeight = 22.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}


// --- PRACTICE MCQS TAB ---
@Composable
fun McqTabContent(
    mcqs: List<Mcq>,
    viewModel: LawGatViewModel
) {
    if (mcqs.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "No MCQs available under this topic.", style = MaterialTheme.typography.bodyMedium)
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Self-Assessment Practice",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        mcqs.forEachIndexed { mcqIndex, mcq ->
            var chosenOption by remember { mutableStateOf<Int?>(null) }
            val completedAnswers by viewModel.savedMcqAnswers.collectAsState()

            // If question was already graded in a previous session, restore state.
            val pastAnswer = completedAnswers.find { it.mcqId == mcq.id }
            LaunchedEffect(pastAnswer) {
                if (pastAnswer != null && chosenOption == null) {
                    chosenOption = pastAnswer.selectedAnswerIndex
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
                    .testTag("practice_mcq_${mcq.id}")
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(16.dp)
                    ),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Question ${mcqIndex + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = mcq.question,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Option elements
                    mcq.options.forEachIndexed { optIndex, optionText ->
                        val isSelected = chosenOption == optIndex
                        val isCorrectOption = optIndex == mcq.correctIndex
                        val containsChoice = chosenOption != null

                        val containerColor = when {
                            isSelected && isCorrectOption -> Color(0xFFE8F5E9)      // Light Green success
                            isSelected && !isCorrectOption -> Color(0xFFFFEBEE)     // Light Red error
                            containsChoice && isCorrectOption -> Color(0xFFE8F5E9)  // Expose correct
                            else -> MaterialTheme.colorScheme.surface
                        }

                        val borderColor = when {
                            isSelected && isCorrectOption -> Color(0xFF4CAF50)
                            isSelected && !isCorrectOption -> Color(0xFFF44336)
                            containsChoice && isCorrectOption -> Color(0xFF4CAF50)
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        }

                        val textColor = when {
                            isSelected && isCorrectOption -> Color(0xFF1B5E20)
                            isSelected && !isCorrectOption -> Color(0xFFB71C1C)
                            containsChoice && isCorrectOption -> Color(0xFF1B5E20)
                            else -> MaterialTheme.colorScheme.onSurface
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .testTag("mcq_${mcq.id}_option_$optIndex")
                                .clickable(enabled = chosenOption == null) {
                                    chosenOption = optIndex
                                    viewModel.submitIndividualMcq(mcq.id, optIndex, mcq.correctIndex)
                                }
                                .background(containerColor, RoundedCornerShape(10.dp))
                                .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(
                                        color = if (isSelected) textColor.copy(alpha = 0.15f) else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .border(
                                        width = 1.5.dp,
                                        color = if (isSelected) textColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = if (isCorrectOption) Icons.Filled.Check else Icons.Filled.Close,
                                        contentDescription = null,
                                        tint = textColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                } else {
                                    Text(
                                        text = ('A'.code + optIndex).toChar().toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = textColor,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }

                    // Explanation callout block
                    if (chosenOption != null) {
                        AnimatedVisibility(
                            visible = true,
                            enter = expandVertically() + fadeIn()
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(top = 16.dp)
                                    .fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.HelpOutline,
                                        contentDescription = "Explanation",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Answer Explanation",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = mcq.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}


// --- PAST PAPERS TAB ---
@Composable
fun PastPapersTabContent(
    questions: List<PastPaperQuestion>,
    viewModel: LawGatViewModel
) {
    if (questions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "No past paper queries cataloged for this topic.", style = MaterialTheme.typography.bodyMedium)
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Past Exam Collections",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        questions.forEachIndexed { ppIndex, q ->
            var chosenOption by remember { mutableStateOf<Int?>(null) }
            val completedAnswers by viewModel.savedMcqAnswers.collectAsState()

            val pastAnswer = completedAnswers.find { it.mcqId == q.id }
            LaunchedEffect(pastAnswer) {
                if (pastAnswer != null && chosenOption == null) {
                    chosenOption = pastAnswer.selectedAnswerIndex
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
                    .testTag("past_paper_${q.id}")
                    .border(
                        width = 1.dp,
                        color = NeonCyan.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(16.dp)
                    ),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "GAT Past Question ${ppIndex + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Badge(
                            containerColor = NeonCyan.copy(alpha = 0.15f),
                            contentColor = NeonCyan
                        ) {
                            Text(
                                text = q.year,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = q.question,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Options selector
                    q.options.forEachIndexed { optIndex, optionText ->
                        val isSelected = chosenOption == optIndex
                        val isCorrectOption = optIndex == q.correctIndex
                        val containsChoice = chosenOption != null

                        val containerColor = when {
                            isSelected && isCorrectOption -> Color(0xFFE8F5E9)
                            isSelected && !isCorrectOption -> Color(0xFFFFEBEE)
                            containsChoice && isCorrectOption -> Color(0xFFE8F5E9)
                            else -> MaterialTheme.colorScheme.surface
                        }

                        val borderColor = when {
                            isSelected && isCorrectOption -> Color(0xFF4CAF50)
                            isSelected && !isCorrectOption -> Color(0xFFF44336)
                            containsChoice && isCorrectOption -> Color(0xFF4CAF50)
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        }

                        val textColor = when {
                            isSelected && isCorrectOption -> Color(0xFF1B5E20)
                            isSelected && !isCorrectOption -> Color(0xFFB71C1C)
                            containsChoice && isCorrectOption -> Color(0xFF1B5E20)
                            else -> MaterialTheme.colorScheme.onSurface
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .testTag("past_paper_${q.id}_option_$optIndex")
                                .clickable(enabled = chosenOption == null) {
                                    chosenOption = optIndex
                                    viewModel.submitIndividualMcq(q.id, optIndex, q.correctIndex)
                                }
                                .background(containerColor, RoundedCornerShape(10.dp))
                                .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(
                                        color = if (isSelected) textColor.copy(alpha = 0.15f) else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .border(
                                        width = 1.5.dp,
                                        color = if (isSelected) textColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = if (isCorrectOption) Icons.Filled.Check else Icons.Filled.Close,
                                        contentDescription = null,
                                        tint = textColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                } else {
                                    Text(
                                        text = ('A'.code + optIndex).toChar().toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = textColor,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }

                    // Explanation
                    if (chosenOption != null) {
                        AnimatedVisibility(
                            visible = true,
                            enter = expandVertically() + fadeIn()
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(top = 16.dp)
                                    .fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.HelpOutline,
                                        contentDescription = "Explanation",
                                        tint = NeonCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Official Solution Verdict",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NeonCyan
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = q.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}
