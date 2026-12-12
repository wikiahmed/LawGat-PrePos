package com.lawgat.prep.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lawgat.prep.data.model.*
import com.lawgat.prep.ui.theme.*
import com.lawgat.prep.ui.viewmodel.LawGatViewModel
import com.lawgat.prep.ui.viewmodel.QuizType
import com.lawgat.prep.ui.viewmodel.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: LawGatViewModel,
    modifier: Modifier = Modifier
) {
    val subjects by viewModel.dynamicSubjects.collectAsState()
    val completedTopics by viewModel.completedTopics.collectAsState()
    val savedAnswers by viewModel.savedMcqAnswers.collectAsState()
    val weakAreas by viewModel.weakAreas.collectAsState()
    val revisionQueue by viewModel.revisionQueueQuestions.collectAsState()
    val userStudyPlan by viewModel.userStudyPlan.collectAsState()
    val currentDayBlock by viewModel.currentStudyPlanDay.collectAsState()

    val themeMode by viewModel.themeMode.collectAsState()
    val isDarkTheme = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    var showStudyPlanDialog by remember { mutableStateOf(false) }
    var showHecGuideSheet by remember { mutableStateOf(false) }
    var selectedTierFilter by remember { mutableStateOf("ALL") }

    val totalTopics = subjects.flatMap { it.topics }.size
    val completedCount = completedTopics.size
    val progressPercent = if (totalTopics > 0) (completedCount.toFloat() / totalTopics * 100).toInt() else 0

    val correctAnswersCount = savedAnswers.count { it.isCorrect }
    val totalMCQsAnswered = savedAnswers.size
    val mcqSuccessRate = if (totalMCQsAnswered > 0) (correctAnswersCount.toFloat() / totalMCQsAnswered * 100).toInt() else 0

    val activePlanType = try {
        StudyPlanType.valueOf(userStudyPlan?.planType ?: StudyPlanType.STANDARD_30_DAYS.name)
    } catch (e: Exception) {
        StudyPlanType.STANDARD_30_DAYS
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("home_screen_root")
    ) {
        // --- TOP APP HEADER & BRANDING ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "LAW-GAT",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        color = if (isDarkTheme) Color(0xFF6366F1).copy(alpha = 0.2f) else Color(0xFF4F46E5).copy(alpha = 0.1f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF818CF8) else Color(0xFF4F46E5))
                    ) {
                        Text(
                            text = "PREP 2026",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color(0xFF818CF8) else Color(0xFF4F46E5)
                        )
                    }
                }
                Text(
                    text = "HEC Official Curriculum & Assessment Blueprint",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Student login entry (in-app admin removed in Phase 1)
                Surface(
                    onClick = { viewModel.navigateTo(Screen.Login) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isDarkTheme) Color(0xFF6366F1).copy(alpha = 0.2f) else Color(0xFFEEF2FF),
                    border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF818CF8) else Color(0xFF6366F1)),
                    modifier = Modifier.testTag("btn_student_login")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Student Login",
                            tint = if (isDarkTheme) Color(0xFF818CF8) else Color(0xFF4F46E5),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Login",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color(0xFF818CF8) else Color(0xFF4F46E5)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                IconButton(
                    onClick = { showHecGuideSheet = true },
                    modifier = Modifier.testTag("hec_info_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "HEC Syllabus & Guide",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = { viewModel.toggleTheme() },
                    modifier = Modifier.testTag("theme_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = "Toggle Theme",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- HEC TRANSPARENCY & STATUTORY ALIGNMENT BADGE ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showHecGuideSheet = true },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDarkTheme) Color(0xFF1E293B) else Color(0xFFF1F5F9)
            ),
            border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF334155) else Color(0xFFCBD5E1))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color(0xFF10B981), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "100 Marks HEC Law GAT Standard • Passing Criterion: 50 Marks",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- TODAY'S ACTIONABLE STUDY BLOCK CARD ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("today_study_block_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDarkTheme) Color(0xFF0F172A) else Color(0xFFEEF2FF)
            ),
            border = BorderStroke(
                1.5.dp,
                Brush.horizontalGradient(
                    listOf(Color(0xFF6366F1), Color(0xFF3B82F6))
                )
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = Color(0xFF4F46E5),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "DAY ${userStudyPlan?.currentDay ?: 1} OF ${activePlanType.days}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = activePlanType.title,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    TextButton(
                        onClick = { showStudyPlanDialog = true },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = "Change Plan",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = currentDayBlock?.title ?: "CPC Jurisdiction & Res Judicata (Sections 9-11)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = currentDayBlock?.taskSummary ?: "Study core legal principles, review section breakdown, and solve 10 targeted MCQs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val subjectId = currentDayBlock?.subjectId ?: "cpc"
                            val topicId = currentDayBlock?.topicId ?: "cpc_01"
                            viewModel.navigateTo(Screen.TopicDetails(subjectId, topicId))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("start_today_task_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4F46E5)
                        )
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Start Lesson", fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = { viewModel.advanceStudyPlanDay() },
                        modifier = Modifier.testTag("advance_day_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Next Day →", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- DIAGNOSTIC TEST CTA CARD (If not done, or prominent banner) ---
        if (userStudyPlan?.isDiagnosticCompleted != true) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.startDiagnosticQuiz() }
                    .testTag("diagnostic_quiz_card"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkTheme) Color(0xFF1E1B4B) else Color(0xFFEDE9FE)
                ),
                border = BorderStroke(1.dp, Color(0xFF818CF8).copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color(0xFF6366F1).copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🎯", fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Calibrate Your Baseline",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Take 15-question diagnostic across all 10 modules to pinpoint weak areas.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { viewModel.startDiagnosticQuiz() },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Start", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // --- CORE HIGH-FREQUENCY ACTIONS ---
        Text(
            text = "EXAM SIMULATIONS & RAPID DRILLS",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // HEC 100-Mark Full Mock Simulation
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.startHecWeightedMock(100, 120) }
                    .testTag("hec_100_mock_button"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkTheme) Color(0xFF1E293B) else Color(0xFFF8FAFC)
                ),
                border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFF3B82F6).copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Timer, contentDescription = null, tint = Color(0xFF3B82F6), modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "100-Mark Full Mock",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "120 Mins • Exact HEC distribution",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 15-Minute Weak-Area Rescue Session
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.start15MinuteRescueSession() }
                    .testTag("rescue_15min_button"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkTheme) Color(0xFF1E293B) else Color(0xFFF8FAFC)
                ),
                border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFEF4444).copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Bolt, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "15-Min Error Rescue",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${revisionQueue.size} in revision queue",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Phase 2 Quick Tools: Flashcards & Past Papers Archive
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Flashcards Deck
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.navigateTo(Screen.FlashcardsDeck()) }
                    .testTag("flashcards_quick_card"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkTheme) Color(0xFF1E293B) else Color(0xFFF8FAFC)
                ),
                border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(GoldAccent.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.MenuBook, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Bare Act Flashcards",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Mnemonic recall & Bare Act index",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Past Papers Archive
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.navigateTo(Screen.PastPapersArchive()) }
                    .testTag("past_papers_quick_card"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkTheme) Color(0xFF1E293B) else Color(0xFFF8FAFC)
                ),
                border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFF10B981).copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.History, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Past Papers (2018-25)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Authentic questions by year",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- HEC 10-MODULE SYLLABUS BY WEIGHTAGE TIERS ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "HEC CURRICULUM MODULES",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "10 Modules • 100 Marks Total",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            TextButton(
                onClick = { viewModel.navigateTo(Screen.MockTestSetup()) }
            ) {
                Text("Custom Mock", style = MaterialTheme.typography.labelMedium)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Tier Selector Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val filters = listOf(
                "ALL" to "All 10 Modules (100M)",
                "TIER1" to "Tier 1: High Yield (40M)",
                "TIER2" to "Tier 2: Major Law (40M)",
                "TIER3" to "Tier 3: Foundations (20M)"
            )
            items(filters) { (key, label) ->
                FilterChip(
                    selected = selectedTierFilter == key,
                    onClick = { selectedTierFilter = key },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Filtered Subjects List
        val filteredSubjects = subjects.filter { sub ->
            when (selectedTierFilter) {
                "TIER1" -> sub.weight.contains("20") // CPC & Evidence
                "TIER2" -> sub.weight.contains("10") // Constitution, PPC, CrPC, Ethics
                "TIER3" -> sub.weight.contains("5")  // History, Int Law, English & Islamic Jurisp.
                else -> true
            }
        }

        filteredSubjects.forEach { subject ->
            val subTopics = subject.topics
            val completedInSub = completedTopics.count { completed -> subTopics.any { it.id == completed.id } }
            val subProgress = if (subTopics.isNotEmpty()) completedInSub.toFloat() / subTopics.size else 0f

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clickable { viewModel.navigateTo(Screen.SubjectDetails(subject.id)) }
                    .testTag("subject_card_${subject.id}"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkTheme) Color(0xFF1E293B) else Color(0xFFFFFFFF)
                ),
                border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = Color(subject.gradientStart).copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = when (subject.iconName) {
                                        "gavel" -> "⚖️"
                                        "book" -> "📖"
                                        "shield" -> "🛡️"
                                        "balance" -> "🏛️"
                                        "mosque" -> "🕌"
                                        "language" -> "🌐"
                                        else -> "📜"
                                    },
                                    modifier = Modifier.padding(8.dp),
                                    fontSize = 18.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = subject.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "${subTopics.size} Topics • ${subTopics.sumOf { it.mcqs.size }} MCQs",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            color = if (subject.weight.contains("20")) Color(0xFF10B981).copy(alpha = 0.15f)
                            else if (subject.weight.contains("10")) Color(0xFF3B82F6).copy(alpha = 0.15f)
                            else Color(0xFFF59E0B).copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = subject.weight,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                color = if (subject.weight.contains("20")) Color(0xFF10B981)
                                else if (subject.weight.contains("10")) Color(0xFF3B82F6)
                                else Color(0xFFF59E0B)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { subProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Color(subject.gradientStart),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // --- STUDY PLAN SELECTION DIALOG ---
    if (showStudyPlanDialog) {
        AlertDialog(
            onDismissRequest = { showStudyPlanDialog = false },
            title = {
                Text(
                    text = "Select Study Plan Track",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StudyPlanType.values().forEach { plan ->
                        val isSelected = activePlanType == plan
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.selectStudyPlan(plan)
                                    showStudyPlanDialog = false
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) Color(0xFF4F46E5).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                if (isSelected) 2.dp else 1.dp,
                                if (isSelected) Color(0xFF6366F1) else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = plan.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color(0xFF818CF8) else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${plan.dailyMinutes} mins/day",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = plan.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showStudyPlanDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // --- HEC EXAM GUIDE & TRANSPARENCY SHEET ---
    if (showHecGuideSheet) {
        ModalBottomSheet(
            onDismissRequest = { showHecGuideSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🏛️", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "HEC LAW-GAT Examination Guide",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Higher Education Commission & ETC Guidelines",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Key Facts
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("📌 Total Marks: 100 MCQs", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("🎯 Passing Threshold: 50 Marks (50%)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("⏱️ Total Duration: 120 Minutes (2 Hours)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("🚫 Negative Marking: NONE (Attempt all questions!)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = Color(0xFF10B981))
                        Text("📜 Eligibility: LL.B Degree from HEC recognized university", style = MaterialTheme.typography.bodyMedium)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Official HEC Content Weightages (10 Modules):",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                val officialBreakdown = listOf(
                    "Civil Procedure Code (CPC 1908)" to "20 Marks",
                    "Law of Evidence (Qanoon-e-Shahadat 1984)" to "20 Marks",
                    "Constitution of Pakistan 1973" to "10 Marks",
                    "Pakistan Penal Code (PPC 1860)" to "10 Marks",
                    "Criminal Procedure Code (CrPC 1898)" to "10 Marks",
                    "Professional Ethics (Bar Council Rules 1976)" to "10 Marks",
                    "Constitutional History of Pakistan" to "5 Marks",
                    "Public International Law" to "5 Marks",
                    "English Jurisprudence (Salmond)" to "5 Marks",
                    "Islamic Jurisprudence (Imran Ahsan Nyazee)" to "5 Marks"
                )

                officialBreakdown.forEach { (name, mark) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = name, style = MaterialTheme.typography.bodySmall)
                        Text(text = mark, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Disclaimer: This application is an independent preparation platform designed in strict accordance with the official HEC curriculum standards. For official registration, admit cards, and test dates, visit the HEC ETC Portal (etc.hec.gov.pk).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { showHecGuideSheet = false },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Got It")
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
