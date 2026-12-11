package com.lawgat.prep.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lawgat.prep.data.model.AppThemeMode
import com.lawgat.prep.data.model.UserRole
import com.lawgat.prep.ui.theme.GoldAccent
import com.lawgat.prep.ui.viewmodel.LawGatViewModel
import com.lawgat.prep.ui.viewmodel.Screen

@Composable
fun AdminDashboardScreen(
    viewModel: LawGatViewModel,
    modifier: Modifier = Modifier
) {
    val themeMode by viewModel.themeMode.collectAsState()
    val isDarkTheme = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val subjects by viewModel.dynamicSubjects.collectAsState()
    val customTopics by viewModel.customTopics.collectAsState()
    val customMcqs by viewModel.customMcqs.collectAsState()
    val customPastPapers by viewModel.customPastPapers.collectAsState()
    val customFlashcards by viewModel.customFlashcards.collectAsState()
    val customVideoLectures by viewModel.customVideoLectures.collectAsState()
    val reportedIssues by viewModel.reportedIssuesList.collectAsState()

    val totalTopicsCount = subjects.flatMap { it.topics }.size
    val totalLecturesCount = subjects.flatMap { it.topics }.flatMap { it.videoLectures }.size
    val totalMcqsCount = subjects.flatMap { it.topics }.flatMap { it.mcqs }.size
    val totalPastPapersCount = subjects.flatMap { it.topics }.flatMap { it.pastPapers }.distinctBy { it.id }.size
    val flashcardsList = viewModel.getAllFlashcards()

    var showResetDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("admin_dashboard_root")
    ) {
        // --- ADMIN TOP BAR & ROLE SWITCHER ---
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = if (isDarkTheme) Color(0xFF1E1B4B) else Color(0xFFEEF2FF),
            border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF6366F1).copy(alpha = 0.5f) else Color(0xFF818CF8).copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFF8B5CF6)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin Portal",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Admin Portal",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = Color(0xFF10B981).copy(alpha = 0.2f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "CMS ACTIVE",
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF10B981)
                                )
                            }
                        }
                        Text(
                            text = "Manage & Customize LAW-GAT Syllabus, MCQs, & Materials",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = { viewModel.switchRole(UserRole.STUDENT) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDarkTheme) Color(0xFF4F46E5) else MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("btn_switch_to_student")
                ) {
                    Icon(imageVector = Icons.Default.School, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Student View", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // --- STATS / METRICS OVERVIEW ---
        Text(
            text = "Curriculum Content Status",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AdminMetricCard(
                title = "Total Topics",
                count = "$totalTopicsCount",
                subtext = "${customTopics.count { !it.isDeleted }} modified/custom",
                color = Color(0xFF6366F1),
                icon = Icons.Default.MenuBook,
                isDark = isDarkTheme,
                modifier = Modifier.weight(1f)
            )
            AdminMetricCard(
                title = "Total MCQs",
                count = "$totalMcqsCount",
                subtext = "${customMcqs.count { !it.isDeleted }} modified/custom",
                color = Color(0xFF0EA5E9),
                icon = Icons.Default.Quiz,
                isDark = isDarkTheme,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AdminMetricCard(
                title = "Past Papers",
                count = "$totalPastPapersCount",
                subtext = "${customPastPapers.count { !it.isDeleted }} custom/updated",
                color = Color(0xFF10B981),
                icon = Icons.Default.HistoryEdu,
                isDark = isDarkTheme,
                modifier = Modifier.weight(1f)
            )
            AdminMetricCard(
                title = "Reported Issues",
                count = "${reportedIssues.size}",
                subtext = if (reportedIssues.isNotEmpty()) "Requires Review" else "All clear",
                color = if (reportedIssues.isNotEmpty()) Color(0xFFEF4444) else Color(0xFF8B5CF6),
                icon = Icons.Default.ReportProblem,
                isDark = isDarkTheme,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- MANAGEMENT ACTION MODULES ---
        Text(
            text = "Content Management Tools",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(12.dp))

        AdminActionCard(
            title = "Manage Academy Video Lectures",
            description = "Attach, swap, preview, or remove YouTube unlisted video lectures for every topic across all 8 subjects. ${customVideoLectures.count { !it.isDeleted }} custom/updated.",
            badge = "$totalLecturesCount Videos",
            icon = Icons.Default.OndemandVideo,
            accentColor = Color(0xFFEC4899),
            isDark = isDarkTheme,
            onClick = { viewModel.navigateTo(Screen.AdminManageLectures()) },
            testTag = "admin_btn_manage_lectures"
        )

        Spacer(modifier = Modifier.height(12.dp))

        AdminActionCard(
            title = "Manage Topics & Study Materials",
            description = "Add new topics to any subject, edit syllabus overviews, update key concepts, statutory section references, and high-yield exam tips.",
            badge = "$totalTopicsCount Topics",
            icon = Icons.Default.MenuBook,
            accentColor = Color(0xFF6366F1),
            isDark = isDarkTheme,
            onClick = { viewModel.navigateTo(Screen.AdminManageTopics()) },
            testTag = "admin_btn_manage_topics"
        )

        Spacer(modifier = Modifier.height(12.dp))

        AdminActionCard(
            title = "Manage MCQs & Practice Questions",
            description = "Create, edit, or remove multiple choice questions across all subjects and topics. Customize options, correct answer keys, rationales, and bare act citations.",
            badge = "$totalMcqsCount MCQs",
            icon = Icons.Default.Quiz,
            accentColor = Color(0xFF0EA5E9),
            isDark = isDarkTheme,
            onClick = { viewModel.navigateTo(Screen.AdminManageMcqs()) },
            testTag = "admin_btn_manage_mcqs"
        )

        Spacer(modifier = Modifier.height(12.dp))

        AdminActionCard(
            title = "Manage Past Papers Archive (2018–2025)",
            description = "Add and customize past LAW-GAT questions by exam year and subject module. Update answer explanations and distractor reasoning.",
            badge = "$totalPastPapersCount Past MCQs",
            icon = Icons.Default.HistoryEdu,
            accentColor = Color(0xFF10B981),
            isDark = isDarkTheme,
            onClick = { viewModel.navigateTo(Screen.AdminManagePastPapers()) },
            testTag = "admin_btn_manage_past_papers"
        )

        Spacer(modifier = Modifier.height(12.dp))

        AdminActionCard(
            title = "Manage Bare Act Flashcards & Index",
            description = "Configure 3D flashcard decks, statutory rule definitions, landmark precedent citations, and memory mnemonics.",
            badge = "${flashcardsList.size} Cards",
            icon = Icons.Default.Layers,
            accentColor = Color(0xFFF59E0B),
            isDark = isDarkTheme,
            onClick = { viewModel.navigateTo(Screen.AdminManageFlashcards()) },
            testTag = "admin_btn_manage_flashcards"
        )

        Spacer(modifier = Modifier.height(12.dp))

        AdminActionCard(
            title = "Student Reported Issues & Feedback",
            description = "Review questions flagged by students for typos, answer key discrepancies, or ambiguous citations. Dismiss or quickly edit questions.",
            badge = "${reportedIssues.size} Reports",
            icon = Icons.Default.ReportProblem,
            accentColor = Color(0xFFEF4444),
            isDark = isDarkTheme,
            onClick = { viewModel.navigateTo(Screen.AdminReportedIssues) },
            testTag = "admin_btn_reported_issues"
        )

        Spacer(modifier = Modifier.height(24.dp))

        // --- RESET / MAINTENANCE SECTION ---
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = if (isDarkTheme) Color(0xFF1E293B).copy(alpha = 0.6f) else Color(0xFFF1F5F9),
            border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF334155) else Color(0xFFCBD5E1))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Reset Content to Official HEC Defaults",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Clear all custom added or edited topics and restore default syllabus content.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                OutlinedButton(
                    onClick = { showResetDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFEF4444)
                    ),
                    border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("admin_btn_reset_defaults")
                ) {
                    Icon(imageVector = Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset All", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = Color(0xFFEF4444))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Restore Default Content?", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    "This will delete all custom topics, custom video lectures, modified MCQs, custom past papers, and custom flashcards, restoring the authentic HEC curriculum and demo lecture seed data. Student quiz scores and study plans will remain intact.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetAllCustomContent()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Yes, Restore Defaults")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun AdminMetricCard(
    title: String,
    count: String,
    subtext: String,
    color: Color,
    icon: ImageVector,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (isDark) Color(0xFF1E293B) else Color.White,
        border = BorderStroke(1.dp, if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = count,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtext,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun AdminActionCard(
    title: String,
    description: String,
    badge: String,
    icon: ImageVector,
    accentColor: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = if (isDark) Color(0xFF1E293B) else Color.White,
        border = BorderStroke(1.dp, if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(24.dp))
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        color = accentColor.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = badge,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = MaterialTheme.typography.bodySmall.lineHeight
                )
            }

            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.align(Alignment.CenterVertically)
            )
        }
    }
}
