package com.lawgat.prep.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lawgat.prep.data.model.AppThemeMode
import com.lawgat.prep.data.model.Subject
import com.lawgat.prep.data.model.Topic
import com.lawgat.prep.data.model.VideoLecture
import com.lawgat.prep.data.model.YouTubeUtils
import com.lawgat.prep.ui.screens.YouTubeVideoPlayer
import com.lawgat.prep.ui.viewmodel.LawGatViewModel

@Composable
fun AdminManageLecturesScreen(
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
    val customLectures by viewModel.customVideoLectures.collectAsState()

    var selectedSubjectId by remember {
        mutableStateOf(initialSubjectId ?: subjects.firstOrNull()?.id ?: "const_law")
    }
    val activeSubject = subjects.find { it.id == selectedSubjectId } ?: subjects.firstOrNull()
    val topics = activeSubject?.topics ?: emptyList()

    var selectedTopicId by remember {
        mutableStateOf(initialTopicId ?: "ALL")
    }

    var searchQuery by remember { mutableStateOf("") }

    val allLecturesInSubject = activeSubject?.topics?.flatMap { topic ->
        topic.videoLectures.map { lecture -> Pair(topic, lecture) }
    } ?: emptyList()

    val filteredLectures = allLecturesInSubject.filter { (topic, lecture) ->
        val matchesTopic = selectedTopicId == "ALL" || topic.id == selectedTopicId
        val matchesSearch = searchQuery.isBlank() ||
            lecture.title.contains(searchQuery, ignoreCase = true) ||
            lecture.instructor.contains(searchQuery, ignoreCase = true) ||
            lecture.youtubeUrlOrId.contains(searchQuery, ignoreCase = true)
        matchesTopic && matchesSearch
    }

    var lectureToEdit by remember { mutableStateOf<Pair<Topic, VideoLecture>?>(null) }
    var isCreatingNewLecture by remember { mutableStateOf(false) }
    var lectureToDelete by remember { mutableStateOf<VideoLecture?>(null) }
    var lectureToPreview by remember { mutableStateOf<VideoLecture?>(null) }

    val accentRose = Color(0xFFEC4899)

    Scaffold(
        topBar = {
            Surface(
                color = if (isDarkTheme) Color(0xFF1E293B) else Color.White,
                border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = { viewModel.navigateBack() },
                                modifier = Modifier.testTag("btn_back_admin_lectures")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back"
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = "Academy Video Lectures",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Add, change, or remove YouTube unlisted videos per topic",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = { isCreatingNewLecture = true },
                            colors = ButtonDefaults.buttonColors(containerColor = accentRose),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("btn_add_lecture")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Video", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Subject Filter Row
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(subjects) { subject ->
                            val isSelected = subject.id == selectedSubjectId
                            val subjectVideosCount = subject.topics.sumOf { it.videoLectures.size }
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedSubjectId = subject.id
                                    selectedTopicId = "ALL"
                                },
                                label = {
                                    Text(
                                        text = "${subject.name} ($subjectVideosCount)",
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accentRose.copy(alpha = if (isDarkTheme) 0.3f else 0.14f),
                                    selectedLabelColor = if (isDarkTheme) Color(0xFFF472B6) else Color(0xFFBE185D)
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Topic Filter Row
                    if (topics.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item {
                                FilterChip(
                                    selected = selectedTopicId == "ALL",
                                    onClick = { selectedTopicId = "ALL" },
                                    label = {
                                        Text(
                                            text = "All Topics (${allLecturesInSubject.size})",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                )
                            }
                            items(topics) { topic ->
                                val isSelected = topic.id == selectedTopicId
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedTopicId = topic.id },
                                    label = {
                                        Text(
                                            text = "${topic.title} (${topic.videoLectures.size})",
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search lecture title, instructor, or YouTube URL...") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Clear search")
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
                .testTag("admin_manage_lectures_root")
        ) {
            Text(
                text = "Showing ${filteredLectures.size} Video Lecture(s)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (filteredLectures.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.OndemandVideo,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No video lectures in this filter",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { isCreatingNewLecture = true },
                            colors = ButtonDefaults.buttonColors(containerColor = accentRose)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Unlisted YouTube Video")
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredLectures, key = { it.second.id }) { (topic, lecture) ->
                        val isCustomOrEdited = customLectures.any { it.id == lecture.id && !it.isDeleted }
                        val parsedYtId = YouTubeUtils.extractVideoId(lecture.youtubeUrlOrId)

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_lecture_card_${lecture.id}"),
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
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            color = accentRose.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = topic.title,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = accentRose,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        if (isCustomOrEdited) {
                                            Surface(
                                                color = Color(0xFF10B981).copy(alpha = 0.15f),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = "CUSTOM/UPDATED",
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
                                            onClick = { lectureToPreview = lecture },
                                            modifier = Modifier.testTag("btn_preview_lecture_${lecture.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PlayCircle,
                                                contentDescription = "Preview Video",
                                                tint = Color(0xFF10B981)
                                            )
                                        }
                                        IconButton(
                                            onClick = { lectureToEdit = Pair(topic, lecture) },
                                            modifier = Modifier.testTag("btn_edit_lecture_${lecture.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit Video Lecture",
                                                tint = accentRose
                                            )
                                        }
                                        IconButton(
                                            onClick = { lectureToDelete = lecture },
                                            modifier = Modifier.testTag("btn_delete_lecture_${lecture.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Remove Video Lecture",
                                                tint = Color(0xFFEF4444)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = lecture.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = "${lecture.instructor} • ${lecture.durationLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )

                                if (lecture.description.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = lecture.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = if (parsedYtId != null) {
                                                "YouTube ID: $parsedYtId (${lecture.youtubeUrlOrId})"
                                            } else {
                                                "Link: ${lecture.youtubeUrlOrId}"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (parsedYtId != null) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFFEF4444),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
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

    // --- ADD / EDIT LECTURE DIALOG ---
    if (isCreatingNewLecture || lectureToEdit != null) {
        val editingPair = lectureToEdit
        LectureEditorDialog(
            initialSubjectId = editingPair?.second?.subjectId ?: selectedSubjectId,
            initialTopicId = editingPair?.first?.id ?: (if (selectedTopicId != "ALL") selectedTopicId else topics.firstOrNull()?.id ?: ""),
            initialLecture = editingPair?.second,
            subjects = subjects,
            onDismiss = {
                isCreatingNewLecture = false
                lectureToEdit = null
            },
            onSave = { subjectId, topicId, title, youtubeUrlOrId, instructor, durationLabel, description ->
                viewModel.saveVideoLecture(
                    id = editingPair?.second?.id,
                    topicId = topicId,
                    subjectId = subjectId,
                    title = title,
                    youtubeUrlOrId = youtubeUrlOrId,
                    instructor = instructor,
                    durationLabel = durationLabel,
                    description = description,
                    orderIndex = editingPair?.second?.orderIndex ?: (allLecturesInSubject.size + 1)
                )
                isCreatingNewLecture = false
                lectureToEdit = null
            }
        )
    }

    // --- INLINE PREVIEW PLAYER DIALOG ---
    val previewLecture = lectureToPreview
    if (previewLecture != null) {
        Dialog(
            onDismissRequest = { lectureToPreview = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .wrapContentHeight(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Video Preview",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { lectureToPreview = null }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close preview")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    YouTubeVideoPlayer(
                        youtubeUrlOrId = previewLecture.youtubeUrlOrId,
                        title = previewLecture.title
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = previewLecture.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${previewLecture.instructor} • ${previewLecture.durationLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    // --- DELETE CONFIRMATION DIALOG ---
    if (lectureToDelete != null) {
        AlertDialog(
            onDismissRequest = { lectureToDelete = null },
            title = { Text("Remove Video Lecture?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Remove '${lectureToDelete?.title}' from this topic? Students will no longer see it unless re-added or restored from defaults.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        lectureToDelete?.let { viewModel.deleteVideoLecture(it) }
                        lectureToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Remove Video")
                }
            },
            dismissButton = {
                TextButton(onClick = { lectureToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LectureEditorDialog(
    initialSubjectId: String,
    initialTopicId: String,
    initialLecture: VideoLecture?,
    subjects: List<Subject>,
    onDismiss: () -> Unit,
    onSave: (
        subjectId: String,
        topicId: String,
        title: String,
        youtubeUrlOrId: String,
        instructor: String,
        durationLabel: String,
        description: String
    ) -> Unit
) {
    var subjectId by remember { mutableStateOf(initialSubjectId) }
    val currentSubjectTopics = subjects.find { it.id == subjectId }?.topics ?: emptyList()
    var topicId by remember {
        mutableStateOf(
            if (currentSubjectTopics.any { it.id == initialTopicId }) initialTopicId
            else currentSubjectTopics.firstOrNull()?.id ?: ""
        )
    }

    var title by remember { mutableStateOf(initialLecture?.title ?: "") }
    var youtubeUrlOrId by remember { mutableStateOf(initialLecture?.youtubeUrlOrId ?: "") }
    var instructor by remember { mutableStateOf(initialLecture?.instructor ?: "Academy Faculty") }
    var durationLabel by remember { mutableStateOf(initialLecture?.durationLabel ?: "20 min") }
    var description by remember { mutableStateOf(initialLecture?.description ?: "") }
    var showPreviewPlayer by remember { mutableStateOf(false) }

    var subjectMenuExpanded by remember { mutableStateOf(false) }
    var topicMenuExpanded by remember { mutableStateOf(false) }

    val extractedId = remember(youtubeUrlOrId) { YouTubeUtils.extractVideoId(youtubeUrlOrId) }
    val isLinkValid = extractedId != null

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialLecture == null) "Add YouTube Video Lecture" else "Edit Video Lecture",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Subject & Topic Assignment *",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    // Subject dropdown
                    ExposedDropdownMenuBox(
                        expanded = subjectMenuExpanded,
                        onExpandedChange = { subjectMenuExpanded = !subjectMenuExpanded }
                    ) {
                        OutlinedTextField(
                            value = subjects.find { it.id == subjectId }?.name ?: subjectId,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Subject") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectMenuExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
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

                    Spacer(modifier = Modifier.height(10.dp))

                    // Topic dropdown
                    ExposedDropdownMenuBox(
                        expanded = topicMenuExpanded,
                        onExpandedChange = { topicMenuExpanded = !topicMenuExpanded }
                    ) {
                        OutlinedTextField(
                            value = currentSubjectTopics.find { it.id == topicId }?.title ?: "Select Topic",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Topic") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = topicMenuExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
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

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Lecture Title *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = { Text("e.g. CPC Section 9-11 Res Judicata Masterclass") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_lecture_title"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "YouTube Unlisted Video Link or Video ID *",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = youtubeUrlOrId,
                        onValueChange = { youtubeUrlOrId = it },
                        placeholder = { Text("https://youtu.be/... or https://youtube.com/watch?v=... or ID") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_lecture_youtube_url"),
                        singleLine = true,
                        isError = youtubeUrlOrId.isNotBlank() && !isLinkValid
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when {
                                youtubeUrlOrId.isBlank() -> "No API key needed. Paste any unlisted or public YouTube URL."
                                isLinkValid -> "✓ Valid YouTube Video ID: $extractedId"
                                else -> "Enter a valid YouTube URL (youtu.be / watch?v= / shorts) or 11-char ID"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                youtubeUrlOrId.isBlank() -> MaterialTheme.colorScheme.onSurfaceVariant
                                isLinkValid -> Color(0xFF10B981)
                                else -> Color(0xFFEF4444)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        if (isLinkValid) {
                            TextButton(onClick = { showPreviewPlayer = !showPreviewPlayer }) {
                                Icon(
                                    imageVector = Icons.Default.PlayCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (showPreviewPlayer) "Hide Preview" else "Test Video")
                            }
                        }
                    }

                    if (showPreviewPlayer && isLinkValid) {
                        Spacer(modifier = Modifier.height(8.dp))
                        YouTubeVideoPlayer(
                            youtubeUrlOrId = youtubeUrlOrId,
                            title = title.ifBlank { "Preview Lecture" },
                            showExternalButton = false
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = instructor,
                            onValueChange = { instructor = it },
                            label = { Text("Instructor") },
                            placeholder = { Text("Adv. Salman Qureshi") },
                            modifier = Modifier.weight(1.3f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = durationLabel,
                            onValueChange = { durationLabel = it },
                            label = { Text("Duration") },
                            placeholder = { Text("22 min") },
                            modifier = Modifier.weight(0.9f),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Lecture Notes / Summary", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        placeholder = { Text("Topics covered in this recorded session, key sections, and exam focus...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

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
                            if (title.isNotBlank() && isLinkValid && topicId.isNotBlank()) {
                                onSave(
                                    subjectId,
                                    topicId,
                                    title.trim(),
                                    youtubeUrlOrId.trim(),
                                    instructor.trim(),
                                    durationLabel.trim(),
                                    description.trim()
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899)),
                        enabled = title.isNotBlank() && isLinkValid && topicId.isNotBlank(),
                        modifier = Modifier.testTag("btn_save_lecture")
                    ) {
                        Text("Save Lecture")
                    }
                }
            }
        }
    }
}
