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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lawgat.prep.data.model.AppThemeMode
import com.lawgat.prep.data.model.SectionArticle
import com.lawgat.prep.data.model.Subject
import com.lawgat.prep.data.model.Topic
import com.lawgat.prep.ui.viewmodel.LawGatViewModel
import com.lawgat.prep.ui.viewmodel.Screen

@Composable
fun AdminManageTopicsScreen(
    viewModel: LawGatViewModel,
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
    val customTopics by viewModel.customTopics.collectAsState()

    var selectedSubjectId by remember {
        mutableStateOf(initialSubjectId ?: subjects.firstOrNull()?.id ?: "cpc")
    }

    val activeSubject = subjects.find { it.id == selectedSubjectId } ?: subjects.firstOrNull()
    val topics = activeSubject?.topics ?: emptyList()

    var topicToEdit by remember { mutableStateOf<Topic?>(null) }
    var isCreatingNewTopic by remember { mutableStateOf(false) }
    var topicToDelete by remember { mutableStateOf<Topic?>(null) }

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
                                modifier = Modifier.testTag("btn_back_admin_topics")
                            ) {
                                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Manage Topics & Materials",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Add, edit, or customize syllabus content",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Button(
                            onClick = { isCreatingNewTopic = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("btn_add_topic")
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Topic", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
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
                                onClick = { selectedSubjectId = subject.id },
                                label = {
                                    Text(
                                        text = "${subject.name} (${subject.officialMarks}M)",
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (isDarkTheme) Color(0xFF6366F1).copy(alpha = 0.3f) else Color(0xFFEEF2FF),
                                    selectedLabelColor = if (isDarkTheme) Color(0xFF818CF8) else Color(0xFF4F46E5)
                                )
                            )
                        }
                    }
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
                text = "${activeSubject?.name ?: "Subject"} Topics (${topics.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (topics.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No topics found in this subject",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(topics, key = { it.id }) { topic ->
                        val isCustomOrModified = customTopics.any { it.id == topic.id && !it.isDeleted }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDarkTheme) Color(0xFF1E293B) else Color.White,
                            border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = topic.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            if (isCustomOrModified) {
                                                Surface(
                                                    color = Color(0xFF10B981).copy(alpha = 0.15f),
                                                    shape = RoundedCornerShape(4.dp)
                                                ) {
                                                    Text(
                                                        text = "CUSTOM/EDITED",
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFF10B981),
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "${topic.videoLectures.size} Videos • ${topic.mcqs.size} MCQs • ${topic.pastPapers.size} Past Qs • ${topic.importantSections.size} Sections",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Row {
                                        IconButton(
                                            onClick = {
                                                viewModel.navigateTo(
                                                    Screen.AdminManageLectures(
                                                        selectedSubjectId = activeSubject?.id,
                                                        selectedTopicId = topic.id
                                                    )
                                                )
                                            },
                                            modifier = Modifier.testTag("btn_topic_videos_${topic.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.OndemandVideo,
                                                contentDescription = "Manage Topic Video Lectures",
                                                tint = Color(0xFFEC4899)
                                            )
                                        }
                                        IconButton(
                                            onClick = { topicToEdit = topic },
                                            modifier = Modifier.testTag("btn_edit_topic_${topic.id}")
                                        ) {
                                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Topic", tint = Color(0xFF6366F1))
                                        }
                                        IconButton(
                                            onClick = { topicToDelete = topic },
                                            modifier = Modifier.testTag("btn_delete_topic_${topic.id}")
                                        ) {
                                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Topic", tint = Color(0xFFEF4444))
                                        }
                                    }
                                }

                                if (topic.overview.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = topic.overview,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- CREATE / EDIT TOPIC DIALOG ---
    if (isCreatingNewTopic || topicToEdit != null) {
        TopicEditorDialog(
            initialTopic = topicToEdit,
            defaultSubjectId = selectedSubjectId,
            subjects = subjects,
            onDismiss = {
                isCreatingNewTopic = false
                topicToEdit = null
            },
            onSave = { subjectId, title, overview, keyConcepts, examTips, sections ->
                viewModel.saveTopic(
                    id = topicToEdit?.id,
                    subjectId = subjectId,
                    title = title,
                    overview = overview,
                    keyConcepts = keyConcepts,
                    examTips = examTips,
                    importantSections = sections
                )
                isCreatingNewTopic = false
                topicToEdit = null
            }
        )
    }

    // --- DELETE CONFIRMATION DIALOG ---
    if (topicToDelete != null) {
        AlertDialog(
            onDismissRequest = { topicToDelete = null },
            title = { Text("Delete Topic?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Are you sure you want to remove '${topicToDelete?.title}' from the curriculum? If this was a default topic, you can restore it from the Admin Dashboard.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        topicToDelete?.let { viewModel.deleteTopic(it.id) }
                        topicToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Delete Topic")
                }
            },
            dismissButton = {
                TextButton(onClick = { topicToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopicEditorDialog(
    initialTopic: Topic?,
    defaultSubjectId: String,
    subjects: List<Subject>,
    onDismiss: () -> Unit,
    onSave: (subjectId: String, title: String, overview: String, keyConcepts: List<String>, examTips: List<String>, sections: List<SectionArticle>) -> Unit
) {
    var subjectId by remember { mutableStateOf(initialTopic?.id?.let { topId -> subjects.find { s -> s.topics.any { it.id == topId } }?.id } ?: defaultSubjectId) }
    var title by remember { mutableStateOf(initialTopic?.title ?: "") }
    var overview by remember { mutableStateOf(initialTopic?.overview ?: "") }
    var keyConceptsText by remember { mutableStateOf(initialTopic?.keyConcepts?.joinToString("\n") ?: "") }
    var examTipsText by remember { mutableStateOf(initialTopic?.examTips?.joinToString("\n") ?: "") }

    // Section articles editor
    var sectionsList by remember {
        mutableStateOf<List<SectionArticle>>(initialTopic?.importantSections ?: emptyList())
    }
    var showAddSectionRow by remember { mutableStateOf(false) }
    var newSectionRef by remember { mutableStateOf("") }
    var newSectionTitle by remember { mutableStateOf("") }
    var newSectionDesc by remember { mutableStateOf("") }

    var subjectMenuExpanded by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f),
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
                        text = if (initialTopic == null) "Create New Topic" else "Edit Topic",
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
                    // Subject Selector
                    Text("Assigned Subject Module", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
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
                                    text = { Text("${sub.name} (${sub.officialMarks} Marks)") },
                                    onClick = {
                                        subjectId = sub.id
                                        subjectMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Title
                    Text("Topic Title *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = { Text("e.g. Order 39: Temporary Injunctions") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Overview
                    Text("Detailed Syllabus Overview & Notes", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = overview,
                        onValueChange = { overview = it },
                        placeholder = { Text("Provide comprehensive notes, statutory analysis, principles, and procedures...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        maxLines = 8
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Key Concepts
                    Text("Key Concepts (one per line)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = keyConceptsText,
                        onValueChange = { keyConceptsText = it },
                        placeholder = { Text("Prima facie case\nIrreparable injury\nBalance of convenience") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Exam Tips
                    Text("High-Yield Exam Tips (one per line)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = examTipsText,
                        onValueChange = { examTipsText = it },
                        placeholder = { Text("Always remember Order 39 Rule 1 applies to status quo...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Statutory Sections / Articles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Bare Act Sections (${sectionsList.size})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = { showAddSectionRow = !showAddSectionRow }) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Section")
                        }
                    }

                    if (showAddSectionRow) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                OutlinedTextField(
                                    value = newSectionRef,
                                    onValueChange = { newSectionRef = it },
                                    label = { Text("Section/Article Ref (e.g. Order 39 Rule 1)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = newSectionTitle,
                                    onValueChange = { newSectionTitle = it },
                                    label = { Text("Section Title (e.g. Cases in which temporary injunction may be granted)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = newSectionDesc,
                                    onValueChange = { newSectionDesc = it },
                                    label = { Text("Statutory Summary / Rule") },
                                    modifier = Modifier.fillMaxWidth(),
                                    minLines = 2
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        if (newSectionRef.isNotBlank() && newSectionTitle.isNotBlank()) {
                                            sectionsList = sectionsList + SectionArticle(newSectionRef.trim(), newSectionTitle.trim(), newSectionDesc.trim())
                                            newSectionRef = ""
                                            newSectionTitle = ""
                                            newSectionDesc = ""
                                            showAddSectionRow = false
                                        }
                                    },
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text("Add to List")
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    sectionsList.forEachIndexed { index, sec ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${sec.reference}: ${sec.title}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                    if (sec.description.isNotBlank()) {
                                        Text(sec.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                IconButton(onClick = {
                                    sectionsList = sectionsList.filterIndexed { i, _ -> i != index }
                                }) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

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
                            if (title.isNotBlank()) {
                                val concepts = keyConceptsText.split("\n").map { it.trim() }.filter { it.isNotBlank() }
                                val tips = examTipsText.split("\n").map { it.trim() }.filter { it.isNotBlank() }
                                onSave(subjectId, title.trim(), overview.trim(), concepts, tips, sectionsList)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        enabled = title.isNotBlank()
                    ) {
                        Text("Save Topic")
                    }
                }
            }
        }
    }
}
