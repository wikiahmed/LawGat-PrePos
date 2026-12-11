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
import com.lawgat.prep.data.model.Flashcard
import com.lawgat.prep.data.model.Subject
import com.lawgat.prep.ui.viewmodel.LawGatViewModel

@Composable
fun AdminManageFlashcardsScreen(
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
    val customFlashcards by viewModel.customFlashcards.collectAsState()
    val customTopics by viewModel.customTopics.collectAsState()

    var selectedSubjectId by remember { mutableStateOf(initialSubjectId ?: "ALL") }
    var searchQuery by remember { mutableStateOf("") }

    val allCards = remember(subjects, customTopics, customFlashcards) {
        viewModel.getAllFlashcards()
    }

    val filteredCards = allCards.filter { card ->
        val matchesSubject = selectedSubjectId == "ALL" || card.subjectId == selectedSubjectId
        val matchesSearch = searchQuery.isBlank() ||
                card.title.contains(searchQuery, ignoreCase = true) ||
                card.sectionRef.contains(searchQuery, ignoreCase = true) ||
                card.keyRule.contains(searchQuery, ignoreCase = true) ||
                card.landmarkCitation.contains(searchQuery, ignoreCase = true)
        matchesSubject && matchesSearch
    }

    var cardToEdit by remember { mutableStateOf<Flashcard?>(null) }
    var isCreatingNewCard by remember { mutableStateOf(false) }
    var cardToDelete by remember { mutableStateOf<Flashcard?>(null) }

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
                                modifier = Modifier.testTag("btn_back_admin_flashcards")
                            ) {
                                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Manage Flashcards & Bare Acts",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Configure statutory cards, mnemonics & citations",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Button(
                            onClick = { isCreatingNewCard = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("btn_add_flashcard")
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Card", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Subject Selector Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            FilterChip(
                                selected = selectedSubjectId == "ALL",
                                onClick = { selectedSubjectId = "ALL" },
                                label = { Text("All Subjects (${allCards.size})") }
                            )
                        }
                        items(subjects) { subject ->
                            val isSelected = subject.id == selectedSubjectId
                            val count = allCards.count { it.subjectId == subject.id }
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedSubjectId = subject.id },
                                label = { Text("${subject.name} ($count)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (isDarkTheme) Color(0xFFF59E0B).copy(alpha = 0.3f) else Color(0xFFFEF3C7),
                                    selectedLabelColor = if (isDarkTheme) Color(0xFFFBBF24) else Color(0xFFD97706)
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search by section, rule, or case citation...") },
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
                text = "Showing ${filteredCards.size} Flashcards",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (filteredCards.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.Layers, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No flashcards found", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredCards, key = { it.id }) { card ->
                        val isCustom = customFlashcards.any { it.id == card.id && !it.isDeleted }
                        val subjectName = subjects.find { it.id == card.subjectId }?.name ?: card.subjectId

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
                                            color = Color(0xFFF59E0B).copy(alpha = 0.15f),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = card.sectionRef,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Black,
                                                color = Color(0xFFF59E0B)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = subjectName,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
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
                                            onClick = { cardToEdit = card },
                                            modifier = Modifier.size(32.dp).testTag("btn_edit_fc_${card.id}")
                                        ) {
                                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFFF59E0B), modifier = Modifier.size(18.dp))
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        IconButton(
                                            onClick = { cardToDelete = card },
                                            modifier = Modifier.size(32.dp).testTag("btn_delete_fc_${card.id}")
                                        ) {
                                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = card.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = card.keyRule,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (card.mnemonicTip.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFFF59E0B).copy(alpha = 0.1f),
                                        border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.3f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(imageVector = Icons.Default.TipsAndUpdates, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Mnemonic: ${card.mnemonicTip}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Medium,
                                                color = if (isDarkTheme) Color(0xFFFDE68A) else Color(0xFF92400E)
                                            )
                                        }
                                    }
                                }

                                if (card.landmarkCitation.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Landmark Citation: ${card.landmarkCitation}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- FLASHCARD EDITOR DIALOG ---
    if (isCreatingNewCard || cardToEdit != null) {
        val editingCard = cardToEdit
        FlashcardEditorDialog(
            initialSubjectId = editingCard?.subjectId ?: (if (selectedSubjectId != "ALL") selectedSubjectId else "cpc"),
            initialCard = editingCard,
            subjects = subjects,
            onDismiss = {
                isCreatingNewCard = false
                cardToEdit = null
            },
            onSave = { subjectId, sectionRef, title, keyRule, fullExp, mnemonic, citation ->
                viewModel.saveFlashcard(
                    id = editingCard?.id,
                    subjectId = subjectId,
                    sectionRef = sectionRef,
                    title = title,
                    keyRule = keyRule,
                    fullExplanation = fullExp,
                    mnemonicTip = mnemonic,
                    landmarkCitation = citation
                )
                isCreatingNewCard = false
                cardToEdit = null
            }
        )
    }

    // --- DELETE FLASHCARD DIALOG ---
    if (cardToDelete != null) {
        AlertDialog(
            onDismissRequest = { cardToDelete = null },
            title = { Text("Delete Flashcard?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Are you sure you want to remove '${cardToDelete?.title}' from the statutory deck?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        cardToDelete?.let { viewModel.deleteFlashcard(it.id) }
                        cardToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { cardToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FlashcardEditorDialog(
    initialSubjectId: String,
    initialCard: Flashcard?,
    subjects: List<Subject>,
    onDismiss: () -> Unit,
    onSave: (subjectId: String, sectionRef: String, title: String, keyRule: String, fullExplanation: String, mnemonicTip: String, landmarkCitation: String) -> Unit
) {
    var subjectId by remember { mutableStateOf(initialCard?.subjectId ?: initialSubjectId) }
    var sectionRef by remember { mutableStateOf(initialCard?.sectionRef ?: "") }
    var title by remember { mutableStateOf(initialCard?.title ?: "") }
    var keyRule by remember { mutableStateOf(initialCard?.keyRule ?: "") }
    var fullExplanation by remember { mutableStateOf(initialCard?.fullExplanation ?: "") }
    var mnemonicTip by remember { mutableStateOf(initialCard?.mnemonicTip ?: "") }
    var landmarkCitation by remember { mutableStateOf(initialCard?.landmarkCitation ?: "") }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialCard == null) "Create New Flashcard" else "Edit Flashcard",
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
                    // Subject
                    Text("Subject Module *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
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

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Section Reference
                        Column(modifier = Modifier.weight(0.45f)) {
                            Text("Section Ref *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = sectionRef,
                                onValueChange = { sectionRef = it },
                                placeholder = { Text("e.g. Order 39 R 1") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }

                        // Title
                        Column(modifier = Modifier.weight(0.55f)) {
                            Text("Card Title *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                placeholder = { Text("e.g. Injunction Grounds") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Key Rule
                    Text("Core Statutory Rule / Principle *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = keyRule,
                        onValueChange = { keyRule = it },
                        placeholder = { Text("Enter concise rule summary that appears on front of flashcard...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Full Explanation
                    Text("Comprehensive Legal Breakdown (Back of Card)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = fullExplanation,
                        onValueChange = { fullExplanation = it },
                        placeholder = { Text("Provide complete statutory commentary, requirements, and exceptions...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Mnemonic Tip
                    Text("High-Yield Memory Mnemonic", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = mnemonicTip,
                        onValueChange = { mnemonicTip = it },
                        placeholder = { Text("e.g. P-I-B (Prima facie, Irreparable loss, Balance of convenience)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Landmark Citation
                    Text("Landmark Judicial Precedent", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = landmarkCitation,
                        onValueChange = { landmarkCitation = it },
                        placeholder = { Text("e.g. PLD 2020 SC 145 / 2021 SCMR 890") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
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
                            if (sectionRef.isNotBlank() && title.isNotBlank() && keyRule.isNotBlank()) {
                                onSave(subjectId, sectionRef.trim(), title.trim(), keyRule.trim(), fullExplanation.trim(), mnemonicTip.trim(), landmarkCitation.trim())
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                        enabled = sectionRef.isNotBlank() && title.isNotBlank() && keyRule.isNotBlank()
                    ) {
                        Text("Save Flashcard")
                    }
                }
            }
        }
    }
}
