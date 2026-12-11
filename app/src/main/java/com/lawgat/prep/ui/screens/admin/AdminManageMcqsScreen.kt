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
import com.lawgat.prep.data.model.Mcq
import com.lawgat.prep.data.model.Subject
import com.lawgat.prep.data.model.Topic
import com.lawgat.prep.ui.viewmodel.LawGatViewModel

@Composable
fun AdminManageMcqsScreen(
    viewModel: LawGatViewModel,
    initialSubjectId: String? = null,
    initialTopicId: String? = null,
    modifier: Modifier = Modifier
) {
    val themeMode by viewModel.themeMode.collectAsState()
    val isDarkTheme = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val subjects by viewModel.dynamicSubjects.collectAsState()
    val customMcqs by viewModel.customMcqs.collectAsState()

    var selectedSubjectId by remember {
        mutableStateOf(initialSubjectId ?: subjects.firstOrNull()?.id ?: "cpc")
    }
    val activeSubject = subjects.find { it.id == selectedSubjectId } ?: subjects.firstOrNull()
    val topics = activeSubject?.topics ?: emptyList()

    var selectedTopicId by remember {
        mutableStateOf(initialTopicId ?: "ALL")
    }

    var searchQuery by remember { mutableStateOf("") }

    // Aggregate MCQs based on filters
    val allMcqsInSubject = activeSubject?.topics?.flatMap { topic ->
        topic.mcqs.map { mcq -> Pair(topic, mcq) }
    } ?: emptyList()

    val filteredMcqs = allMcqsInSubject.filter { (topic, mcq) ->
        val matchesTopic = selectedTopicId == "ALL" || topic.id == selectedTopicId
        val matchesSearch = searchQuery.isBlank() ||
                mcq.question.contains(searchQuery, ignoreCase = true) ||
                mcq.citation.contains(searchQuery, ignoreCase = true)
        matchesTopic && matchesSearch
    }

    var mcqToEdit by remember { mutableStateOf<Pair<Topic, Mcq>?>(null) }
    var isCreatingNewMcq by remember { mutableStateOf(false) }
    var mcqToDelete by remember { mutableStateOf<Mcq?>(null) }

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
                                modifier = Modifier.testTag("btn_back_admin_mcqs")
                            ) {
                                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Manage MCQs & Practice Sets",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Add, modify keys, explanations, and citations",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Button(
                            onClick = { isCreatingNewMcq = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("btn_add_mcq")
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New MCQ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Subject Selector Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(subjects) { subject ->
                            val isSelected = subject.id == selectedSubjectId
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedSubjectId = subject.id
                                    selectedTopicId = "ALL"
                                },
                                label = {
                                    Text(
                                        text = subject.name,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (isDarkTheme) Color(0xFF0EA5E9).copy(alpha = 0.3f) else Color(0xFFE0F2FE),
                                    selectedLabelColor = if (isDarkTheme) Color(0xFF38BDF8) else Color(0xFF0284C7)
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Topic Sub-filter
                    if (topics.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item {
                                FilterChip(
                                    selected = selectedTopicId == "ALL",
                                    onClick = { selectedTopicId = "ALL" },
                                    label = { Text("All Topics (${allMcqsInSubject.size})", style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                            items(topics) { topic ->
                                val isSelected = topic.id == selectedTopicId
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedTopicId = topic.id },
                                    label = { Text("${topic.title} (${topic.mcqs.size})", style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Search text field
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search question text or citation...") },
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
                text = "Showing ${filteredMcqs.size} MCQs",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (filteredMcqs.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No MCQs match your filter", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredMcqs, key = { it.second.id }) { (topic, mcq) ->
                        val isCustom = customMcqs.any { it.id == mcq.id && !it.isDeleted }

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
                                            color = Color(0xFF0EA5E9).copy(alpha = 0.15f),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = topic.title,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF0EA5E9)
                                            )
                                        }

                                        if (isCustom) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                color = Color(0xFF10B981).copy(alpha = 0.15f),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = "CUSTOM",
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF10B981)
                                                )
                                            }
                                        }
                                    }

                                    Row {
                                        IconButton(
                                            onClick = { mcqToEdit = Pair(topic, mcq) },
                                            modifier = Modifier.size(32.dp).testTag("btn_edit_mcq_${mcq.id}")
                                        ) {
                                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFF0EA5E9), modifier = Modifier.size(18.dp))
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        IconButton(
                                            onClick = { mcqToDelete = mcq },
                                            modifier = Modifier.size(32.dp).testTag("btn_delete_mcq_${mcq.id}")
                                        ) {
                                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = mcq.question,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // Display Options
                                mcq.options.forEachIndexed { optIndex, optionText ->
                                    val isCorrect = optIndex == mcq.correctIndex
                                    val optLetter = when (optIndex) {
                                        0 -> "A"
                                        1 -> "B"
                                        2 -> "C"
                                        3 -> "D"
                                        else -> "${optIndex + 1}"
                                    }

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

                                if (mcq.citation.isNotBlank() || mcq.explanation.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            if (mcq.citation.isNotBlank()) {
                                                Text(
                                                    text = "Statutory Citation: ${mcq.citation}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            if (mcq.explanation.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = mcq.explanation,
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

    // --- MCQ EDITOR DIALOG ---
    if (isCreatingNewMcq || mcqToEdit != null) {
        val editingPair = mcqToEdit
        McqEditorDialog(
            initialSubjectId = selectedSubjectId,
            initialTopicId = editingPair?.first?.id ?: (if (selectedTopicId != "ALL") selectedTopicId else topics.firstOrNull()?.id ?: ""),
            initialMcq = editingPair?.second,
            subjects = subjects,
            onDismiss = {
                isCreatingNewMcq = false
                mcqToEdit = null
            },
            onSave = { subjectId, topicId, question, options, correctIndex, explanation, citation ->
                viewModel.saveMcq(
                    id = editingPair?.second?.id,
                    topicId = topicId,
                    subjectId = subjectId,
                    question = question,
                    options = options,
                    correctIndex = correctIndex,
                    explanation = explanation,
                    citation = citation
                )
                isCreatingNewMcq = false
                mcqToEdit = null
            }
        )
    }

    // --- DELETE MCQ DIALOG ---
    if (mcqToDelete != null) {
        AlertDialog(
            onDismissRequest = { mcqToDelete = null },
            title = { Text("Delete MCQ?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Are you sure you want to delete this question? It will no longer appear in practice tests or mocks.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        mcqToDelete?.let { viewModel.deleteMcq(it.id) }
                        mcqToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { mcqToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun McqEditorDialog(
    initialSubjectId: String,
    initialTopicId: String,
    initialMcq: Mcq?,
    subjects: List<Subject>,
    onDismiss: () -> Unit,
    onSave: (subjectId: String, topicId: String, question: String, options: List<String>, correctIndex: Int, explanation: String, citation: String) -> Unit
) {
    var subjectId by remember { mutableStateOf(initialSubjectId) }
    val currentSubjectTopics = subjects.find { it.id == subjectId }?.topics ?: emptyList()
    var topicId by remember {
        mutableStateOf(if (currentSubjectTopics.any { it.id == initialTopicId }) initialTopicId else currentSubjectTopics.firstOrNull()?.id ?: "")
    }

    var questionText by remember { mutableStateOf(initialMcq?.question ?: "") }
    var option0 by remember { mutableStateOf(initialMcq?.options?.getOrNull(0) ?: "") }
    var option1 by remember { mutableStateOf(initialMcq?.options?.getOrNull(1) ?: "") }
    var option2 by remember { mutableStateOf(initialMcq?.options?.getOrNull(2) ?: "") }
    var option3 by remember { mutableStateOf(initialMcq?.options?.getOrNull(3) ?: "") }

    var correctIndex by remember { mutableIntStateOf(initialMcq?.correctIndex ?: 0) }
    var explanationText by remember { mutableStateOf(initialMcq?.explanation ?: "") }
    var citationText by remember { mutableStateOf(initialMcq?.citation ?: "") }

    var subjectMenuExpanded by remember { mutableStateOf(false) }
    var topicMenuExpanded by remember { mutableStateOf(false) }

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
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialMcq == null) "Create New MCQ" else "Edit MCQ Question",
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
                    // Subject and Topic Pickers
                    Text("Subject & Module", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Subject
                        ExposedDropdownMenuBox(
                            expanded = subjectMenuExpanded,
                            onExpandedChange = { subjectMenuExpanded = !subjectMenuExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = subjects.find { it.id == subjectId }?.name ?: subjectId,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Subject") },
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
                                            topicId = sub.topics.firstOrNull()?.id ?: ""
                                            subjectMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Topic
                        ExposedDropdownMenuBox(
                            expanded = topicMenuExpanded,
                            onExpandedChange = { topicMenuExpanded = !topicMenuExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = currentSubjectTopics.find { it.id == topicId }?.title ?: "Select Topic",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Topic") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = topicMenuExpanded) },
                                modifier = Modifier.fillMaxWidth().menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = topicMenuExpanded,
                                onDismissRequest = { topicMenuExpanded = false }
                            ) {
                                currentSubjectTopics.forEach { top ->
                                    DropdownMenuItem(
                                        text = { Text(top.title) },
                                        onClick = {
                                            topicId = top.id
                                            topicMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Question
                    Text("Question Stem *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = questionText,
                        onValueChange = { questionText = it },
                        placeholder = { Text("e.g. Under Order 39 Rule 1 CPC, a temporary injunction may be granted when:") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Options & Correct Key
                    Text("Answer Options (Select correct radio) *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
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
                                label = { Text("Option ($letter)${if (isCorrect) " - CORRECT ANSWER" else ""}") },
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

                    // Statutory Citation
                    Text("Statutory Citation / Reference", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = citationText,
                        onValueChange = { citationText = it },
                        placeholder = { Text("e.g. Section 115 CPC 1908 / PLD 2021 SC 450") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Explanation
                    Text("Comprehensive Legal Explanation", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = explanationText,
                        onValueChange = { explanationText = it },
                        placeholder = { Text("Provide judicial reasoning, why the correct answer is right, and common traps...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Footer Buttons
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
                            if (questionText.isNotBlank() && opts.all { it.isNotBlank() }) {
                                onSave(subjectId, topicId, questionText.trim(), opts, correctIndex, explanationText.trim(), citationText.trim())
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9)),
                        enabled = questionText.isNotBlank() && option0.isNotBlank() && option1.isNotBlank() && option2.isNotBlank() && option3.isNotBlank()
                    ) {
                        Text("Save MCQ")
                    }
                }
            }
        }
    }
}
