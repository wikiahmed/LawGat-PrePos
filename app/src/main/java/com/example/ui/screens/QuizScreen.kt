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
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.LawGatViewModel
import com.example.ui.viewmodel.QuizType
import com.example.ui.viewmodel.Screen
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.TextStyle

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
        Spacer(modifier = Modifier.height(64.dp))
        
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f), RoundedCornerShape(48.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(48.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "No Questions Available",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text(
            text = "We couldn't find any practice questions for the selected subject or mode. Please choose a different topic or load additional data to begin.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )
        
        Spacer(modifier = Modifier.height(36.dp))
        
        Button(
            onClick = {
                viewModel.clearBackStackAndNavigateHome()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("empty_state_home_btn")
        ) {
            Icon(imageVector = Icons.Default.Home, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Back to Course Curriculum", fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        OutlinedButton(
            onClick = {
                viewModel.resetQuizState()
                viewModel.navigateBack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("empty_state_back_btn")
        ) {
            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Go back", fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(64.dp))
    }
}

// ------ TIMED RUNNING EXAM SCREEN ------
@Composable
fun ActiveQuizView(
    state: com.example.ui.viewmodel.QuizState,
    viewModel: LawGatViewModel,
    modifier: Modifier = Modifier
) {
    val currentQuestionIdx = state.currentIndex
    val question = state.questions[currentQuestionIdx]
    val selectedAnswer = state.selectedAnswers[question.id]

    var showQuitDialog by remember { mutableStateOf(false) }
    var showSubmitDialog by remember { mutableStateOf(false) }

    val totalQuestions = state.questions.size
    val answeredCount = state.questions.count { state.selectedAnswers[it.id] != null }
    val unansweredCount = totalQuestions - answeredCount

    // Format timer: MM:SS
    val minutes = state.secondsRemaining / 60
    val seconds = state.secondsRemaining % 60
    val timerStr = String.format("%02d:%02d", minutes, seconds)
    val isTimerLow = state.secondsRemaining < 60 // under 1 minute warning flashing

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("active_quiz_panel")
    ) {
        // TOP TIMER BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = if (isTimerLow) Color(0xFF7F1D1D).copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp)
                )
                .border(
                    width = 1.dp,
                    color = if (isTimerLow) Color(0xFFEF4444) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = Icons.Outlined.Timer,
                    contentDescription = null,
                    tint = if (isTimerLow) Color(0xFFEF4444) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = if (state.quizType == QuizType.MOCK_TEST) "LAW-GAT Full Mock Test" else "Daily Learning Challenge",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = timerStr,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = if (isTimerLow) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("quiz_timer_lbl")
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Progress Details
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Question ${currentQuestionIdx + 1} of $totalQuestions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = question.subjectName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Answered & Unanswered count progress
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Progress: $answeredCount Answered • $unansweredCount Remaining",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { (currentQuestionIdx + 1).toFloat() / totalQuestions },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.1f), RoundedCornerShape(3.dp)),
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        // THE QUESTION BOX
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                if (question.isPastPaper) {
                    Badge(
                        containerColor = NeonCyan.copy(alpha = 0.15f),
                        contentColor = NeonCyan,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = qYearLabel(question.pastPaperYear),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = question.question,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 24.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // OPTIONS LIST
        question.options.forEachIndexed { optIndex, optionText ->
            val isSelected = selectedAnswer == optIndex
            val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            val containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .testTag("quiz_option_$optIndex")
                    .clickable { viewModel.answerQuizQuestion(question.id, optIndex) }
                    .background(containerColor, RoundedCornerShape(12.dp))
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(
                            color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .border(
                            width = 1.5.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Text(
                            text = ('A'.code + optIndex).toChar().toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = optionText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- QUESTION PALETTE / GRID ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Question Palette",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                val chunkSize = 5
                val chunkedIndices = (0 until totalQuestions).chunked(chunkSize)

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    chunkedIndices.forEach { rowIndices ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowIndices.forEach { index ->
                                val targetQ = state.questions[index]
                                val isCurrent = index == currentQuestionIdx
                                val isAnswered = state.selectedAnswers[targetQ.id] != null

                                val boxBgColor = when {
                                    isCurrent -> MaterialTheme.colorScheme.primary
                                    isAnswered -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                }
                                val boxContentColor = when {
                                    isCurrent -> MaterialTheme.colorScheme.onPrimary
                                    isAnswered -> MaterialTheme.colorScheme.onPrimaryContainer
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                val boxBorder = if (isCurrent) {
                                    BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1.2f)
                                        .background(boxBgColor, RoundedCornerShape(8.dp))
                                        .border(boxBorder, RoundedCornerShape(8.dp))
                                        .clickable { viewModel.jumpToQuestion(index) }
                                        .testTag("palette_qn_$index"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isCurrent || isAnswered) FontWeight.Bold else FontWeight.Normal,
                                        color = boxContentColor
                                    )
                                }
                            }
                            if (rowIndices.size < chunkSize) {
                                repeat(chunkSize - rowIndices.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ACTION BUTTONS (PREV, NEXT OR SUBMIT)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Previous
            TextButton(
                onClick = { viewModel.previousQuizQuestion() },
                enabled = currentQuestionIdx > 0,
                modifier = Modifier.testTag("quiz_prev_btn")
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Previous")
            }

            // Finish/Submit Exam Button (Visible always if they are on last Q, or let them submit early)
            if (currentQuestionIdx == state.questions.lastIndex) {
                Button(
                    onClick = { showSubmitDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier
                        .testTag("quiz_finish_btn")
                        .widthIn(min = 120.dp)
                ) {
                    Text("Finish Exam", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            } else {
                Button(
                    onClick = { viewModel.nextQuizQuestion() },
                    modifier = Modifier
                        .testTag("quiz_next_btn")
                        .widthIn(min = 100.dp)
                ) {
                    Text("Next")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Early Exit control
        OutlinedButton(
            onClick = { showQuitDialog = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
            border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quiz_quit_btn")
        ) {
            Icon(imageVector = Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Quit Assessment early")
        }

        Spacer(modifier = Modifier.height(48.dp))
    }

    // --- CONFIRMATION DIALOGS ---
    if (showQuitDialog) {
        AlertDialog(
            onDismissRequest = { showQuitDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Quit Assessment?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to stop this quiz session? Your ongoing progress will be lost and your score will not be saved.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showQuitDialog = false
                        viewModel.resetQuizState()
                        viewModel.navigateBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_quit_btn")
                ) {
                    Text("Quit Quiz")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showQuitDialog = false },
                    modifier = Modifier.testTag("cancel_quit_btn")
                ) {
                    Text("Resume")
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }

    if (showSubmitDialog) {
        val dialogMsg = if (unansweredCount > 0) {
            "You have $unansweredCount unanswered questions remaining. Are you sure you want to submit the exam now? All unanswered questions will be marked incorrect."
        } else {
            "You have answered all questions. Are you sure you want to finalize and submit your exam answers for scoring?"
        }

        AlertDialog(
            onDismissRequest = { showSubmitDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = if (unansweredCount > 0) "Submit Unfinished Exam?" else "Submit Exam?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = dialogMsg,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitDialog = false
                        viewModel.finishQuiz()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.testTag("confirm_submit_btn")
                ) {
                    Text("Submit Answers")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showSubmitDialog = false },
                    modifier = Modifier.testTag("cancel_submit_btn")
                ) {
                    Text("Continue Quiz")
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }
}

enum class ResultFilter {
    ALL, INCORRECT, CORRECT, UNANSWERED
}

// ------ DETAILED GRADED RESULTS REPORT ------
@Composable
fun QuizResultsView(
    state: com.example.ui.viewmodel.QuizState,
    viewModel: LawGatViewModel,
    modifier: Modifier = Modifier
) {
    val rating = state.ratingResult ?: return
    val questions = state.questions
    val selectedAnswers = state.selectedAnswers

    val correctCount = questions.count { selectedAnswers[it.id] == it.correctIndex }
    val incorrectCount = questions.count { selectedAnswers[it.id] != null && selectedAnswers[it.id] != it.correctIndex }
    val unansweredCount = questions.count { selectedAnswers[it.id] == null }

    var filterState by remember { mutableStateOf(ResultFilter.ALL) }
    val chipScrollState = rememberScrollState()

    val filteredQuestionsWithIndex = questions.mapIndexed { index, q -> q to index }.filter { (q, _) ->
        val chosen = selectedAnswers[q.id]
        val isCorrect = chosen == q.correctIndex
        when (filterState) {
            ResultFilter.ALL -> true
            ResultFilter.CORRECT -> isCorrect
            ResultFilter.INCORRECT -> chosen != null && !isCorrect
            ResultFilter.UNANSWERED -> chosen == null
        }
    }

    val incorrectQuestionsList = questions.filter { selectedAnswers[it.id] != null && selectedAnswers[it.id] != it.correctIndex }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("quiz_results_panel")
    ) {
        ScreenHeader(
            title = "Sandbox Review",
            subtitle = "Syllabus metrics grading",
            onBackClick = {
                viewModel.resetQuizState()
                viewModel.navigateBack()
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // --- VISUAL RATING REPORT CARD ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 2.dp,
                    color = if (rating.percentage >= state.passingThreshold) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else Color(0xFFEF4444).copy(alpha = 0.4f),
                    shape = RoundedCornerShape(16.dp)
                ),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = rating.emoji,
                    style = TextStyle(fontSize = 56.sp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = rating.text,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (rating.percentage >= state.passingThreshold) MaterialTheme.colorScheme.onSurface else Color(0xFFEF4444),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "You scored ${rating.score} correct out of ${rating.total} total questions",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Custom linear score bar
                LinearProgressIndicator(
                    progress = { rating.percentage / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.1f), RoundedCornerShape(5.dp)),
                    color = if (rating.percentage >= state.passingThreshold) MaterialTheme.colorScheme.primary else Color(0xFFEF4444)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "${rating.percentage.toInt()}% Performance",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- SEGMENTED STATUS SUMMARY CARDS ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$correctCount",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Correct",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$incorrectCount",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = "Incorrect",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                    )
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$unansweredCount",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Unanswered",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- RETRY INCORRECT QUESTIONS BUTTON ---
        if (incorrectCount > 0) {
            Button(
                onClick = {
                    viewModel.startPracticeQuizWithQuestions(incorrectQuestionsList)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("retry_incorrect_btn")
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Retry Incorrect Questions ($incorrectCount)", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // --- SOLUTION AND REVISION REVIEWS ---
        Text(
            text = "Solution & Revision Keys",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(chipScrollState)
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val filters = listOf(
                ResultFilter.ALL to "All (${questions.size})",
                ResultFilter.CORRECT to "Correct ($correctCount)",
                ResultFilter.INCORRECT to "Incorrect ($incorrectCount)",
                ResultFilter.UNANSWERED to "Unanswered ($unansweredCount)"
            )

            filters.forEach { (filterType, label) ->
                val isSelected = filterState == filterType
                val bg = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                val fg = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                val border = if (isSelected) BorderStroke(0.dp, Color.Transparent) else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                Surface(
                    modifier = Modifier
                        .clickable { filterState = filterType }
                        .testTag("filter_chip_${filterType.name.lowercase()}"),
                    color = bg,
                    contentColor = fg,
                    shape = RoundedCornerShape(20.dp),
                    border = border
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (filteredQuestionsWithIndex.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No questions match this filter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            filteredQuestionsWithIndex.forEach { (q, originalIndex) ->
                val chosen = selectedAnswers[q.id]
                val isCorrect = chosen == q.correctIndex

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .border(
                            1.dp,
                            color = if (isCorrect) Color(0xFF4CAF50).copy(alpha = 0.3f) else Color(0xFFF44336).copy(alpha = 0.3f),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Question ${originalIndex + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                    
                                    if (q.isPastPaper) {
                                        Badge(
                                            containerColor = NeonCyan.copy(alpha = 0.15f),
                                            contentColor = NeonCyan
                                        ) {
                                            Text(
                                                text = qYearLabel(q.pastPaperYear),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = q.subjectName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Badge(
                                containerColor = if (isCorrect) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                contentColor = if (isCorrect) Color(0xFF1B5E20) else Color(0xFFB71C1C)
                            ) {
                                Text(
                                    text = if (chosen == null) "Unanswered" else if (isCorrect) "Correct" else "Incorrect",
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
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Chosen Answer: " + (if (chosen != null) q.options[chosen] else "Not Answered"),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = if (isCorrect) Color(0xFF1B5E20) else Color(0xFFB71C1C)
                        )

                        if (!isCorrect) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Correct Answer: " + q.options[q.correctIndex],
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B5E20)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Brief Explanation box inside results review
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(10.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Legal explanation:",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = q.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Return Home
        Button(
            onClick = {
                viewModel.clearBackStackAndNavigateHome()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("result_home_btn")
        ) {
            Icon(imageVector = Icons.Default.Home, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Return to Course Curriculum", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}

// Year string safety
private fun qYearLabel(str: String?): String {
    return str ?: "LAW-GAT Past Year"
}
