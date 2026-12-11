package com.lawgat.prep.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lawgat.prep.data.model.AppThemeMode
import com.lawgat.prep.ui.viewmodel.LawGatViewModel
import com.lawgat.prep.ui.viewmodel.QuizType

enum class MockPreset(val title: String, val subtitle: String, val questions: Int, val durationMins: Int, val isHecOfficial: Boolean) {
    OFFICIAL_100_FULL(
        title = "Official HEC 100-Mark Mock",
        subtitle = "120 Mins • Exact 10-module distribution (CPC 20, QSO 20, PPC 10, CrPC 10, Const 10...)",
        questions = 100,
        durationMins = 120,
        isHecOfficial = true
    ),
    HIGH_YIELD_30(
        title = "30-Mark High-Yield Speed Drill",
        subtitle = "30 Mins • Fast paced drill focused on Civil, Evidence & Criminal Law",
        questions = 30,
        durationMins = 30,
        isHecOfficial = false
    ),
    QUICK_15(
        title = "15-Question Rapid Check",
        subtitle = "15 Mins • Quick diagnostic sample across all areas",
        questions = 15,
        durationMins = 15,
        isHecOfficial = false
    ),
    CUSTOM_MODULE(
        title = "Custom Subject-Specific Drill",
        subtitle = "Configure exact question counts and duration for a specific subject",
        questions = 20,
        durationMins = 20,
        isHecOfficial = false
    )
}

@Composable
fun MockTestSetupScreen(
    subjectId: String?,
    viewModel: LawGatViewModel,
    modifier: Modifier = Modifier
) {
    val subjects = viewModel.repository.getSubjects()
    val themeMode by viewModel.themeMode.collectAsState()
    val isDarkTheme = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    var selectedPreset by remember {
        mutableStateOf(if (subjectId != null) MockPreset.CUSTOM_MODULE else MockPreset.OFFICIAL_100_FULL)
    }
    var selectedSubjectId by remember { mutableStateOf(subjectId) }

    var customQuestionCount by remember { mutableStateOf(20) }
    var customDurationMins by remember { mutableStateOf(20) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("mock_setup_screen")
    ) {
        // --- SCREEN HEADER ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateBack() },
                modifier = Modifier.testTag("back_button")
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Exam Simulation Setup",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "HEC Law-GAT Standard Assessment Blueprint",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- PRESET SELECTION ---
        Text(
            text = "SELECT EXAM MODE",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        MockPreset.values().forEach { preset ->
            val isSelected = selectedPreset == preset
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { selectedPreset = preset }
                    .testTag("preset_${preset.name.lowercase()}"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) {
                        if (isDarkTheme) Color(0xFF1E1B4B) else Color(0xFFEEF2FF)
                    } else {
                        if (isDarkTheme) Color(0xFF1E293B) else Color(0xFFFFFFFF)
                    }
                ),
                border = BorderStroke(
                    if (isSelected) 2.dp else 1.dp,
                    if (isSelected) Color(0xFF6366F1) else if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { selectedPreset = preset }
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = preset.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (preset.isHecOfficial) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = Color(0xFF10B981).copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "OFFICIAL",
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF10B981),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = preset.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- DYNAMIC PRESET DETAILS OR SUBJECT PICKER ---
        if (selectedPreset == MockPreset.OFFICIAL_100_FULL) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "HEC Syllabus Distribution Table (100 Marks):",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    val distribution = listOf(
                        "Civil Procedure Code (CPC 1908)" to "20 MCQs",
                        "Law of Evidence (Qanoon-e-Shahadat 1984)" to "20 MCQs",
                        "Constitution of Pakistan 1973" to "10 MCQs",
                        "Pakistan Penal Code (PPC 1860)" to "10 MCQs",
                        "Criminal Procedure Code (CrPC 1898)" to "10 MCQs",
                        "Professional Ethics (Bar Council Rules)" to "10 MCQs",
                        "Constitutional History of Pakistan" to "5 MCQs",
                        "Public International Law" to "5 MCQs",
                        "English Jurisprudence" to "5 MCQs",
                        "Islamic Jurisprudence" to "5 MCQs"
                    )

                    distribution.forEach { (subject, count) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = subject, style = MaterialTheme.typography.bodySmall)
                            Text(text = count, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        } else if (selectedPreset == MockPreset.CUSTOM_MODULE) {
            Text(
                text = "SELECT SUBJECT MODULE",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            subjects.forEach { sub ->
                val isSubSelected = selectedSubjectId == sub.id
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clickable { selectedSubjectId = sub.id },
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSubSelected) Color(0xFF4F46E5).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, if (isSubSelected) Color(0xFF6366F1) else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = sub.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSubSelected) FontWeight.Bold else FontWeight.Normal
                        )
                        Text(
                            text = sub.weight,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Duration & count sliders/selectors
            Text(
                text = "QUESTIONS COUNT: $customQuestionCount",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
            Slider(
                value = customQuestionCount.toFloat(),
                onValueChange = { customQuestionCount = it.toInt() },
                valueRange = 5f..50f,
                steps = 8
            )

            Text(
                text = "DURATION: $customDurationMins MINUTES",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
            Slider(
                value = customDurationMins.toFloat(),
                onValueChange = { customDurationMins = it.toInt() },
                valueRange = 5f..60f,
                steps = 10
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- START ASSESSMENT BUTTON ---
        Button(
            onClick = {
                when (selectedPreset) {
                    MockPreset.OFFICIAL_100_FULL -> {
                        viewModel.startHecWeightedMock(questionCount = 100, durationMinutes = 120)
                    }
                    MockPreset.HIGH_YIELD_30 -> {
                        viewModel.startHecWeightedMock(questionCount = 30, durationMinutes = 30)
                    }
                    MockPreset.QUICK_15 -> {
                        viewModel.startDiagnosticQuiz()
                    }
                    MockPreset.CUSTOM_MODULE -> {
                        viewModel.startQuiz(
                            type = QuizType.MOCK_TEST,
                            subjectId = selectedSubjectId,
                            questionCount = customQuestionCount,
                            timeLimitMinutes = customDurationMins,
                            passingPct = 50
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("start_mock_exam_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4F46E5)
            )
        ) {
            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Begin Exam Simulation",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
