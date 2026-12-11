package com.lawgat.prep.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lawgat.prep.data.model.AppThemeMode
import com.lawgat.prep.data.model.QuestionConfidence
import com.lawgat.prep.ui.viewmodel.LawGatViewModel
import com.lawgat.prep.ui.viewmodel.QuizQuestion
import com.lawgat.prep.ui.viewmodel.QuizState
import com.lawgat.prep.ui.viewmodel.QuizType

@Composable
fun QuizScreen(
    viewModel: LawGatViewModel,
    modifier: Modifier = Modifier
) {
    val quizState by viewModel.activeQuiz.collectAsState()
    val current = quizState ?: return

    if (current.questions.isEmpty()) {
        EmptyQuizStateView(viewModel, modifier)
    } else if (current.isFinished) {
        QuizResultsView(current, viewModel, modifier)
    } else {
        ActiveQuizView(current, viewModel, modifier)
    }
}

@Composable
fun EmptyQuizStateView(
    viewModel: LawGatViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .testTag("empty_quiz_panel"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(48.dp))
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(40.dp)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "No Questions Available",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "No questions found for the selected module. Please choose a different topic or launch a full mock test.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { viewModel.clearBackStackAndNavigateHome() },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("empty_quiz_return_home")
        ) {
            Text("Return to Dashboard")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveQuizView(
    state: QuizState,
    viewModel: LawGatViewModel,
    modifier: Modifier = Modifier
) {
    val themeMode by viewModel.themeMode.collectAsState()
    val isDarkTheme = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    var showPaletteSheet by remember { mutableStateOf(false) }
    var showQuitDialog by remember { mutableStateOf(false) }

    val question = state.questions.getOrNull(state.currentIndex) ?: return
    val selectedIndex = state.selectedAnswers[question.id]
    val confidence = state.questionConfidences[question.id]
    val isFlagged = state.flaggedQuestionIds.contains(question.id)

    val mins = state.secondsRemaining / 60
    val secs = state.secondsRemaining % 60
    val formattedTime = String.format("%02d:%02d", mins, secs)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = when (state.quizType) {
                                QuizType.HEC_FULL_MOCK -> "HEC 100-Mark Mock"
                                QuizType.DIAGNOSTIC -> "Diagnostic Calibration"
                                QuizType.RESCUE_15MIN -> "15-Min Error Rescue"
                                QuizType.DAILY_QUIZ -> "Daily Law Drill"
                                else -> "Bar Practice Quiz"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Question ${state.currentIndex + 1} of ${state.questions.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    // Timer Display
                    Surface(
                        color = if (state.secondsRemaining < 120) Color(0xFFEF4444).copy(alpha = 0.2f) else Color(0xFF3B82F6).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (state.secondsRemaining < 120) Color(0xFFEF4444) else Color(0xFF3B82F6)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = formattedTime,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (state.secondsRemaining < 120) Color(0xFFEF4444) else Color(0xFF3B82F6)
                            )
                        }
                    }

                    // Question Palette Toggle
                    IconButton(
                        onClick = { showPaletteSheet = true },
                        modifier = Modifier.testTag("question_palette_button")
                    ) {
                        Icon(imageVector = Icons.Default.GridView, contentDescription = "Palette")
                    }

                    // Quit Button
                    IconButton(onClick = { showQuitDialog = true }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Quit")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { viewModel.previousQuizQuestion() },
                        enabled = state.currentIndex > 0,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Prev")
                    }

                    if (state.currentIndex < state.questions.lastIndex) {
                        Button(
                            onClick = { viewModel.nextQuizQuestion() },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5))
                        ) {
                            Text("Next")
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    } else {
                        Button(
                            onClick = { viewModel.finishQuiz() },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                        ) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Submit Exam")
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Linear Progress
            val progress = (state.currentIndex + 1).toFloat() / state.questions.size.toFloat()
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = Color(0xFF4F46E5),
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Metadata Row: Subject Badge + Flag Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = question.subjectName,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(
                    onClick = { viewModel.toggleQuestionFlag(question.id) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (isFlagged) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Flag Question",
                        tint = if (isFlagged) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Question Stem
            Text(
                text = question.question,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Options List
            question.options.forEachIndexed { optIndex, optionText ->
                val isChosen = selectedIndex == optIndex
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { viewModel.answerQuizQuestion(question.id, optIndex) }
                        .testTag("option_${optIndex}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isChosen) {
                            if (isDarkTheme) Color(0xFF312E81) else Color(0xFFE0E7FF)
                        } else {
                            if (isDarkTheme) Color(0xFF1E293B) else Color(0xFFF8FAFC)
                        }
                    ),
                    border = BorderStroke(
                        if (isChosen) 2.dp else 1.dp,
                        if (isChosen) Color(0xFF6366F1) else if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isChosen) Color(0xFF4F46E5) else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = ('A' + optIndex).toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isChosen) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isChosen) FontWeight.SemiBold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- CONFIDENCE CAPTURE CONTROL ---
            if (selectedIndex != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "HOW CONFIDENT ARE YOU IN THIS ANSWER?",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            QuestionConfidence.values().forEach { conf ->
                                val isSelected = confidence == conf
                                val (label, emoji, activeColor) = when (conf) {
                                    QuestionConfidence.CONFIDENT -> Triple("Confident", "🌟", Color(0xFF10B981))
                                    QuestionConfidence.UNSURE -> Triple("Unsure", "🤔", Color(0xFFF59E0B))
                                    QuestionConfidence.GUESSED -> Triple("Guessed", "🎲", Color(0xFF6B7280))
                                }

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { viewModel.setQuestionConfidence(question.id, conf) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) activeColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) activeColor else MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = emoji, fontSize = 12.sp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // --- QUESTION PALETTE BOTTOM SHEET ---
    if (showPaletteSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPaletteSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Question Palette",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PaletteLegendItem(Color(0xFF4F46E5), "Answered")
                    PaletteLegendItem(MaterialTheme.colorScheme.surfaceVariant, "Unanswered")
                    PaletteLegendItem(Color(0xFFF59E0B), "Flagged")
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 44.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                ) {
                    itemsIndexed(state.questions) { idx, q ->
                        val isAnswered = state.selectedAnswers.containsKey(q.id)
                        val isQFlagged = state.flaggedQuestionIds.contains(q.id)
                        val isCurrent = state.currentIndex == idx

                        Surface(
                            modifier = Modifier
                                .size(44.dp)
                                .clickable {
                                    viewModel.jumpToQuestion(idx)
                                    showPaletteSheet = false
                                },
                            shape = RoundedCornerShape(8.dp),
                            color = when {
                                isCurrent -> Color(0xFF3B82F6)
                                isAnswered -> Color(0xFF4F46E5)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = if (isQFlagged) BorderStroke(2.dp, Color(0xFFF59E0B)) else null
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCurrent || isAnswered) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // --- QUIT CONFIRMATION DIALOG ---
    if (showQuitDialog) {
        AlertDialog(
            onDismissRequest = { showQuitDialog = false },
            title = { Text("Quit Assessment?") },
            text = { Text("Are you sure you want to end this session? Your current progress will be lost.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showQuitDialog = false
                        viewModel.clearBackStackAndNavigateHome()
                    }
                ) {
                    Text("Quit", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuitDialog = false }) {
                    Text("Resume")
                }
            }
        )
    }
}

@Composable
fun PaletteLegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizResultsView(
    state: QuizState,
    viewModel: LawGatViewModel,
    modifier: Modifier = Modifier
) {
    val rating = state.ratingResult ?: return
    val themeMode by viewModel.themeMode.collectAsState()
    val isDarkTheme = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    var selectedFilter by remember { mutableStateOf("ALL") }
    var reportingQuestion by remember { mutableStateOf<QuizQuestion?>(null) }
    var reportCategory by remember { mutableStateOf("TYPO") }
    var reportComment by remember { mutableStateOf("") }
    var reportSubmitted by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("quiz_results_root")
    ) {
        // --- SCORE BANNER CARD ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDarkTheme) Color(0xFF1E1B4B) else Color(0xFFEEF2FF)
            ),
            border = BorderStroke(1.5.dp, if (rating.percentage >= 50f) Color(0xFF10B981) else Color(0xFFEF4444))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = rating.emoji, fontSize = 42.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${rating.score} / ${rating.total}",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${rating.percentage.toInt()}% SCORE • ${if (rating.percentage >= 50f) "PASSED (HEC ≥ 50%)" else "BELOW THRESHOLD (<50%)"}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (rating.percentage >= 50f) Color(0xFF10B981) else Color(0xFFEF4444)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = rating.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action Buttons Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { viewModel.clearBackStackAndNavigateHome() },
                modifier = Modifier
                    .weight(1f)
                    .testTag("return_home_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Dashboard")
            }

            OutlinedButton(
                onClick = { viewModel.start15MinuteRescueSession() },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("15-Min Rescue")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- QUESTION BREAKDOWN & REVIEW ---
        Text(
            text = "DETAILED QUESTION REVIEW",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedFilter == "ALL",
                onClick = { selectedFilter = "ALL" },
                label = { Text("All (${state.questions.size})") }
            )
            FilterChip(
                selected = selectedFilter == "INCORRECT",
                onClick = { selectedFilter = "INCORRECT" },
                label = { Text("Incorrect (${state.questions.count { state.selectedAnswers[it.id] != it.correctIndex }})") }
            )
            FilterChip(
                selected = selectedFilter == "FLAGGED",
                onClick = { selectedFilter = "FLAGGED" },
                label = { Text("Flagged (${state.flaggedQuestionIds.size})") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        val filteredQuestions = state.questions.filter { q ->
            val isCorrect = state.selectedAnswers[q.id] == q.correctIndex
            when (selectedFilter) {
                "INCORRECT" -> !isCorrect
                "FLAGGED" -> state.flaggedQuestionIds.contains(q.id)
                else -> true
            }
        }

        filteredQuestions.forEachIndexed { index, question ->
            val userChosen = state.selectedAnswers[question.id]
            val isCorrect = userChosen == question.correctIndex

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkTheme) Color(0xFF1E293B) else Color(0xFFFFFFFF)
                ),
                border = BorderStroke(
                    1.dp,
                    if (isCorrect) Color(0xFF10B981).copy(alpha = 0.5f) else Color(0xFFEF4444).copy(alpha = 0.5f)
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (isCorrect) Color(0xFF10B981).copy(alpha = 0.15f) else Color(0xFFEF4444).copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (isCorrect) "✓ Correct" else "✗ Incorrect",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isCorrect) Color(0xFF10B981) else Color(0xFFEF4444)
                            )
                        }

                        IconButton(
                            onClick = {
                                reportingQuestion = question
                                reportSubmitted = false
                                reportComment = ""
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Flag,
                                contentDescription = "Report Issue",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = question.question,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Options list with answers highlighted
                    question.options.forEachIndexed { optIdx, optText ->
                        val isUserPick = userChosen == optIdx
                        val isRightAnswer = optIdx == question.correctIndex

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            shape = RoundedCornerShape(6.dp),
                            color = when {
                                isRightAnswer -> Color(0xFF10B981).copy(alpha = 0.15f)
                                isUserPick -> Color(0xFFEF4444).copy(alpha = 0.15f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = ('A' + optIdx).toString() + ". ",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = when {
                                        isRightAnswer -> Color(0xFF10B981)
                                        isUserPick -> Color(0xFFEF4444)
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                Text(
                                    text = optText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Explanation Box
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Legal Explanation & Authority:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // --- REPORT QUESTION ISSUE BOTTOM SHEET ---
    if (reportingQuestion != null) {
        ModalBottomSheet(
            onDismissRequest = { reportingQuestion = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Report Question Issue",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Help us maintain 100% accuracy in the question bank.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (reportSubmitted) {
                    Surface(
                        color = Color(0xFF10B981).copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "✓ Thank you! Your feedback has been recorded for editorial review.",
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF10B981),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { reportingQuestion = null },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Close")
                    }
                } else {
                    val categories = listOf(
                        "INCORRECT_ANSWER_KEY" to "Incorrect Answer Key",
                        "TYPO" to "Typo or Grammar Error",
                        "UNCLEAR_EXPLANATION" to "Ambiguous / Unclear Explanation",
                        "WRONG_CITATION" to "Inaccurate Section/Statutory Citation"
                    )

                    categories.forEach { (catKey, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { reportCategory = catKey }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = reportCategory == catKey,
                                onClick = { reportCategory = catKey }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = reportComment,
                        onValueChange = { reportComment = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Additional details (optional)") },
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val q = reportingQuestion ?: return@Button
                            viewModel.reportQuestionIssue(q.id, q.question, reportCategory, reportComment)
                            reportSubmitted = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Submit Report")
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
