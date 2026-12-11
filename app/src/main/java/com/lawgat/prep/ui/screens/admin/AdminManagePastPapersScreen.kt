package com.lawgat.prep.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lawgat.prep.data.model.AppThemeMode
import com.lawgat.prep.data.model.PastPaperQuestion
import com.lawgat.prep.data.model.Subject
import com.lawgat.prep.ui.viewmodel.LawGatViewModel

@Composable
fun AdminManagePastPapersScreen(
    viewModel: LawGatViewModel,
    initialYear: String? = null,
    initialSubjectId: String? = null,
    modifier: Modifier = Modifier
) {
    val themeMode by viewModel.themeMode.collectAsState()
    val isDarkTheme = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val subjects by viewModel.dynamicSubjects.collectAsState()
    val customPastPapers by viewModel.customPastPapers.collectAsState()

    var selectedYear by remember { mutableStateOf(initialYear ?: "ALL") }
    var selectedSubjectId by remember { mutableStateOf(initialSubjectId ?: "ALL") }
    var searchQuery by remember { mutableStateOf("") }

    // Collect all past papers across subjects
    val allPastPapers = remember(subjects) {
        subjects.flatMap { subject ->
            subject.topics.flatMap { topic ->
                topic.pastPapers.map { pp -> Pair(subject, pp) }
            }
        }.distinctBy { it.second.id }
    }

    val yearsList = remember(allPastPapers) {
        listOf("ALL") + allPastPapers.map { it.second.year }.distinct().sortedDescending()
    }

    val filteredPapers = allPastPapers.filter { (subject, pp) ->
        val matchesYear = selectedYear == "ALL" || pp.year.contains(selectedYear, ignoreCase = true)
        val matchesSub = selectedSubjectId == "ALL" || subject.id == selectedSubjectId
        val matchesSearch = searchQuery.isBlank() ||
                pp.question.contains(searchQuery, ignoreCase = true) ||
                pp.citation.contains(searchQuery, ignoreCase = true) ||
                pp.year.contains(searchQuery, ignoreCase = true)
        matchesYear && matchesSub && matchesSearch
    }

    var paperToEdit by remember { mutableStateOf<Pair<Subject, PastPaperQuestion>?>(null) }
    var isCreatingNewPaper by remember { mutableStateOf(false) }
    var paperToDelete by remember { mutableStateOf<PastPaperQuestion?>(null) }

    Scaffold(
        topBar = {
            Surface(
                color = if (isDarkTheme) Color(0xFF1E293B) else Color.White,
                border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { viewModel.navigateBack() },
                                modifier = Modifier.testTag("btn_back_admin_past_papers")
                            ) {
                                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Manage Past Papers",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Curate official exam questions (2018–2025)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Button(
                            onClick = { isCreatingNewPaper = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("btn_add_past_paper")
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Past Q", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Year Selector
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(yearsList) { yr ->
                            val isSelected = yr == selectedYear
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedYear = yr },
                                label = { Text(yr, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (isDarkTheme) Color(0xFF10B981).copy(alpha = 0.3f) else Color(0xFFD1FAE5),
                                    selectedLabelColor = if (isDarkTheme) Color(0xFF34D399) else Color(0xFF059669)
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Subject Selector
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            FilterChip(
                                selected = selectedSubjectId == "ALL",
                                onClick = { selectedSubjectId = "ALL" },
                                label = { Text("All Subjects", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                        items(subjects) { sub ->
                            val isSelected = sub.id == selectedSubjectId
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedSubjectId = sub.id },
                                label = { Text(sub.name, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search question text, year, or citation...") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "Showing ${filteredPapers.size} Past Paper Questions",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (filteredPapers.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.HistoryEdu, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No past paper questions match filters", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredPapers, key = { it.second.id }) { (subject, pp) ->
                        val isCustom = customPastPapers.any { it.id == pp.id && !it.isDeleted }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDarkTheme) Color(0xFF1E293B) else Color.White,
                            border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            color = Color(0xFF10B981).copy(alpha = 0.15f),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = pp.year,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Black,
                                                color = Color(0xFF10B981)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = subject.name,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        if (isCustom) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                color = Color(0xFF6366F1).copy(alpha = 0.15f),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = "CUSTOM",
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF6366F1)
                                                )
                                            }
                                        }
                                    }

                                    Row {
                                        IconButton(
                                            onClick = { paperToEdit = Pair(subject, pp) },
                                            modifier = Modifier.size(32.dp).testTag("btn_edit_pp_${pp.id}")
                                        ) {
                                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFF10B981), modifier = Modifier.size(18.dp))
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        IconButton(
                                            onClick = { paperToDelete = pp },
                                            modifier = Modifier.size(32.dp).testTag("btn_delete_pp_${pp.id}")
                                        ) {
                                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = pp.question,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                pp.options.forEachIndexed { optIndex, optionText ->
                                    val isCorrect = optIndex == pp.correctIndex
                                    val optLetter = when (optIndex) { 0 -> "A"; 1 -> "B"; 2 -> "C"; else -> "D" }

                                    Surface(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isCorrect) Color(0xFF10B981).copy(alpha = 0.15f) else Color.Transparent,
                                        border = if (isCorrect) BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f)) else null
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "($optLetter)",
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (isCorrect) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = optionText,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (isCorrect) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = if (isCorrect) FontWeight.SemiBold else FontWeight.Normal
                                            )
                                            if (isCorrect) {
                                                Spacer(modifier = Modifier.weight(1f))
                                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }

                                if (pp.citation.isNotBlank() || pp.explanation.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            if (pp.citation.isNotBlank()) {
                                                Text(
                                                    text = "Citation: ${pp.citation}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF10B981)
                                                )
                                            }
                                            if (pp.explanation.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = pp.explanation,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- PAST PAPER EDITOR DIALOG ---
    if (isCreatingNewPaper || paperToEdit != null) {
        val editingPair = paperToEdit
        PastPaperEditorDialog(
            initialSubjectId = editingPair?.first?.id ?: (if (selectedSubjectId != "ALL") selectedSubjectId else subjects.firstOrNull()?.id ?: "cpc"),
            initialYear = editingPair?.second?.year ?: (if (selectedYear != "ALL") selectedYear else "LAW-GAT 2025"),
            initialPaper = editingPair?.second,
            subjects = subjects,
            onDismiss = {
                isCreatingNewPaper = false
                paperToEdit = null
            },
            onSave = { subjectId, year, question, options, correctIndex, explanation, citation ->
                viewModel.savePastPaper(
                    id = editingPair?.second?.id,
                    year = year,
                    subjectId = subjectId,
                    question = question,
                    options = options,
                    correctIndex = correctIndex,
                    explanation = explanation,
                    citation = citation
                )
                isCreatingNewPaper = false
                paperToEdit = null
            }
        )
    }

    // --- DELETE CONFIRMATION ---
    if (paperToDelete != null) {
        AlertDialog(
            onDismissRequest = { paperToDelete = null },
            title = { Text("Delete Past Paper Question?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Are you sure you want to remove this past paper question from the archive?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        paperToDelete?.let { viewModel.deletePastPaper(it.id) }
                        paperToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { paperToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PastPaperEditorDialog(
    initialSubjectId: String,
    initialYear: String,
    initialPaper: PastPaperQuestion?,
    subjects: List<Subject>,
    onDismiss: () -> Unit,
    onSave: (subjectId: String, year: String, question: String, options: List<String>, correctIndex: Int, explanation: String, citation: String) -> Unit
) {
    var subjectId by remember { mutableStateOf(initialSubjectId) }
    var yearText by remember { mutableStateOf(initialPaper?.year ?: initialYear) }

    var questionText by remember { mutableStateOf(initialPaper?.question ?: "") }
    var option0 by remember { mutableStateOf(initialPaper?.options?.getOrNull(0) ?: "") }
    var option1 by remember { mutableStateOf(initialPaper?.options?.getOrNull(1) ?: "") }
    var option2 by remember { mutableStateOf(initialPaper?.options?.getOrNull(2) ?: "") }
    var option3 by remember { mutableStateOf(initialPaper?.options?.getOrNull(3) ?: "") }

    var correctIndex by remember { mutableIntStateOf(initialPaper?.correctIndex ?: 0) }
    var explanationText by remember { mutableStateOf(initialPaper?.explanation ?: "") }
    var citationText by remember { mutableStateOf(initialPaper?.citation ?: "") }

    var subjectMenuExpanded by remember { mutableStateOf(false) }

    val presetYears = listOf("LAW-GAT 2025", "LAW-GAT 2024", "LAW-GAT 2023", "LAW-GAT 2022", "LAW-GAT 2021", "LAW-GAT 2020", "LAW-GAT 2019", "LAW-GAT 2018")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.94f),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialPaper == null) "Add Past Paper Question" else "Edit Past Question",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Exam Year
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Exam Year / Session *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = yearText,
                                onValueChange = { yearText = it },
                                placeholder = { Text("e.g. LAW-GAT 2025") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }

                        // Subject
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Subject *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            ExposedDropdownMenuBox(
                                expanded = subjectMenuExpanded,
                                onExpandedChange = { subjectMenuExpanded = !subjectMenuExpanded }
                            ) {
                                OutlinedTextField(
                                    value = subjects.find { it.id == subjectId }?.name ?: subjectId,
                                    onValueChange = {},
                                    readOnly = true,
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectMenuExpanded) },
                                    modifier = Modifier.fillMaxWidth().menuAnchor()
                                )
                                ExposedDropdownMenu(
                                    expanded = subjectMenuExpanded,
                                    onDismissRequest = { subjectMenuExpanded = false }
                                ) {
                                    subjects.forEach { sub ->
                                        DropdownMenuItem(
                                            text = { Text(sub.name) },
                                            onClick = {
                                                subjectId = sub.id
                                                subjectMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Year shortcuts
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(presetYears) { yr ->
                            SuggestionChip(
                                onClick = { yearText = yr },
                                label = { Text(yr, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Question
                    Text("Question Stem *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = questionText,
                        onValueChange = { questionText = it },
                        placeholder = { Text("Enter authentic past paper question stem...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Options
                    Text("Options & Correct Answer (Select Radio) *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))

                    val options = listOf(
                        Pair(0, option0),
                        Pair(1, option1),
                        Pair(2, option2),
                        Pair(3, option3)
                    )

                    options.forEach { (index, textVal) ->
                        val letter = when (index) { 0 -> "A"; 1 -> "B"; 2 -> "C"; else -> "D" }
                        val isCorrect = correctIndex == index

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isCorrect,
                                onClick = { correctIndex = index }
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            OutlinedTextField(
                                value = textVal,
                                onValueChange = {
                                    when (index) {
                                        0 -> option0 = it
                                        1 -> option1 = it
                                        2 -> option2 = it
                                        3 -> option3 = it
                                    }
                                },
                                label = { Text("Option ($letter)${if (isCorrect) " - OFFICIAL KEY" else ""}") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                colors = if (isCorrect) OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF10B981),
                                    unfocusedBorderColor = Color(0xFF10B981).copy(alpha = 0.7f)
                                ) else OutlinedTextFieldDefaults.colors()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Citation
                    Text("Statutory Reference / Case Law Citation", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = citationText,
                        onValueChange = { citationText = it },
                        placeholder = { Text("e.g. Article 199, Constitution of Pakistan 1973") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Explanation
                    Text("Answer Explanation & Legal Analysis", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = explanationText,
                        onValueChange = { explanationText = it },
                        placeholder = { Text("Explain why this option is correct based on statutory interpretation...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = {
                            val opts = listOf(option0.trim(), option1.trim(), option2.trim(), option3.trim())
                            if (questionText.isNotBlank() && yearText.isNotBlank() && opts.all { it.isNotBlank() }) {
                                onSave(subjectId, yearText.trim(), questionText.trim(), opts, correctIndex, explanationText.trim(), citationText.trim())
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        enabled = questionText.isNotBlank() && yearText.isNotBlank() && option0.isNotBlank() && option1.isNotBlank() && option2.isNotBlank() && option3.isNotBlank()
                    ) {
                        Text("Save Past Question")
                    }
                }
            }
        }
    }
}
