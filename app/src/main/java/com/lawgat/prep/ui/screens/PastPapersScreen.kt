package com.lawgat.prep.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lawgat.prep.data.model.PastPaperQuestion
import com.lawgat.prep.data.model.Subject
import com.lawgat.prep.ui.theme.GoldAccent
import com.lawgat.prep.ui.theme.NeonCyan
import com.lawgat.prep.ui.viewmodel.LawGatViewModel
import com.lawgat.prep.ui.viewmodel.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PastPapersScreen(
    initialYear: String? = null,
    initialSubjectId: String? = null,
    viewModel: LawGatViewModel,
    modifier: Modifier = Modifier
) {
    val subjects by viewModel.dynamicSubjects.collectAsState()
    val allPastPapers = remember(subjects) {
        subjects.flatMap { s -> s.topics.flatMap { t -> t.pastPapers } }.distinctBy { it.id }
    }

    var selectedYear by remember { mutableStateOf(initialYear) }
    var selectedSubjectId by remember { mutableStateOf(initialSubjectId) }
    var searchQuery by remember { mutableStateOf("") }
    var expandedQuestionId by remember { mutableStateOf<String?>(null) }

    val years = remember {
        listOf("All Years", "2025", "2024", "2023", "2022", "2021", "2020", "2019", "2018")
    }

    // Map each past paper question to its subject
    val pastPapersWithSubject = remember(allPastPapers, subjects) {
        allPastPapers.map { pp ->
            val matchingSubject = subjects.find { sub ->
                sub.topics.any { topic -> topic.pastPapers.any { it.id == pp.id } }
            }
            Pair(pp, matchingSubject)
        }
    }

    val filteredList = remember(pastPapersWithSubject, selectedYear, selectedSubjectId, searchQuery) {
        pastPapersWithSubject.filter { (pp, sub) ->
            val matchesYear = selectedYear == null || selectedYear == "All Years" || pp.year.contains(selectedYear!!, ignoreCase = true)
            val matchesSubject = selectedSubjectId == null || sub?.id == selectedSubjectId
            val matchesQuery = searchQuery.isBlank() ||
                    pp.question.contains(searchQuery, ignoreCase = true) ||
                    pp.explanation.contains(searchQuery, ignoreCase = true) ||
                    pp.citation.contains(searchQuery, ignoreCase = true)
            matchesYear && matchesSubject && matchesQuery
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("past_papers_screen")
    ) {
        // --- SCREEN HEADER ---
        ScreenHeader(
            title = "Past Papers Archive",
            subtitle = "Authentic LAW-GAT questions from past HEC exams",
            onBackClick = { viewModel.navigateBack() },
            actions = {
                Button(
                    onClick = {
                        val yearFilter = if (selectedYear != "All Years") selectedYear else null
                        viewModel.startPastPaperExam(yearFilter, selectedSubjectId)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("start_past_paper_exam_btn")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Take Mock", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                }
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // --- SEARCH BAR ---
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth().testTag("past_paper_search_input"),
            placeholder = { Text("Search past questions, citations, or topics...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // --- YEAR FILTER CAROUSEL ---
        Text(
            text = "Exam Session Filter",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().testTag("year_filters_row")
        ) {
            items(years) { yr ->
                val isSelected = (selectedYear == null && yr == "All Years") || selectedYear == yr
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        selectedYear = if (yr == "All Years") null else yr
                    },
                    label = { Text(yr) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- SUBJECT FILTER CHIPS ---
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().testTag("subject_filters_row")
        ) {
            item {
                FilterChip(
                    selected = selectedSubjectId == null,
                    onClick = { selectedSubjectId = null },
                    label = { Text("All Subjects") }
                )
            }
            items(subjects) { subject ->
                FilterChip(
                    selected = selectedSubjectId == subject.id,
                    onClick = { selectedSubjectId = subject.id },
                    label = { Text(subject.name) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- COUNT BANNER ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${filteredList.size} Questions Available",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Tap question to reveal answer",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- QUESTIONS LIST ---
        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.SearchOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No past paper questions found for current filter.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f).fillMaxWidth().testTag("past_papers_list")
            ) {
                items(filteredList) { (pp, sub) ->
                    val isExpanded = expandedQuestionId == pp.id
                    val isBookmarked by viewModel.isItemIdBookmarked("pp_${pp.id}").collectAsState(initial = false)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                expandedQuestionId = if (isExpanded) null else pp.id
                            }
                            .testTag("past_paper_item_${pp.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // Question header tags
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        color = GoldAccent.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f))
                                    ) {
                                        Text(
                                            text = pp.year,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = GoldAccent,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }

                                    if (sub != null) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = sub.name,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        viewModel.toggleBookmark(
                                            id = "pp_${pp.id}",
                                            type = "past_paper",
                                            itemId = pp.id,
                                            title = pp.question,
                                            subtitle = "${pp.year} - ${sub?.name ?: "LAW-GAT"}"
                                        )
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = "Bookmark",
                                        tint = if (isBookmarked) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Question Stem
                            Text(
                                text = pp.question,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 20.sp
                            )

                            // Expandable Options & Explanation
                            AnimatedVisibility(visible = isExpanded) {
                                Column(modifier = Modifier.padding(top = 10.dp)) {
                                    pp.options.forEachIndexed { optIndex, optionText ->
                                        val isCorrect = optIndex == pp.correctIndex
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp),
                                            color = if (isCorrect) Color(0xFF10B981).copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                            shape = RoundedCornerShape(8.dp),
                                            border = if (isCorrect) BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f)) else null
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                val optionLetter = ('A' + optIndex).toString()
                                                Text(
                                                    text = "$optionLetter.",
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = if (isCorrect) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = optionText,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = if (isCorrect) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurface,
                                                    fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Normal,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (isCorrect) {
                                                    Icon(
                                                        imageVector = Icons.Default.CheckCircle,
                                                        contentDescription = "Correct Answer",
                                                        tint = Color(0xFF10B981),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Official Explanation & Statutory Citation
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            if (pp.citation.isNotBlank()) {
                                                Text(
                                                    text = "Statutory Citation: ${pp.citation}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                            }
                                            Text(
                                                text = pp.explanation,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            if (!isExpanded) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Tap to show answer & explanation",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
