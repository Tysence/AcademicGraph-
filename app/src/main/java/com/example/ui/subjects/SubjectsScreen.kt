package com.example.ui.subjects

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Subject
import com.example.data.repository.SubjectWithStats
import com.example.ui.AcademicViewModel
import com.example.ui.components.AccentSpine
import com.example.ui.components.ColorHelper
import com.example.ui.components.CustomFieldsEditor
import com.example.ui.components.EditorialCard
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.HorizontalProgressBar
import com.example.ui.components.IconEnclosure
import com.example.ui.components.IconHelper
import com.example.ui.components.OverlineLabel
import com.example.ui.theme.AppUiStyle
import com.example.ui.theme.LocalStyleSpec
import com.example.ui.theme.MonoTypography
import kotlin.math.roundToInt

@Composable
fun SubjectsScreen(
    viewModel: AcademicViewModel,
    onNavigateToSubjectDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val subjectsWithStats by viewModel.subjectsWithStats.collectAsState()
    var showAddSubjectDialog by remember { mutableStateOf(false) }
    var subjectToEdit by remember { mutableStateOf<Subject?>(null) }
    var subjectToDelete by remember { mutableStateOf<Subject?>(null) }

    val totalChapters = subjectsWithStats.sumOf { it.totalChapters }
    val completedChapters = subjectsWithStats.sumOf { it.completedChapters }
    val overallPct = if (totalChapters > 0) (completedChapters * 100f / totalChapters) else 0f

    val spec = LocalStyleSpec.current

    Box(modifier = modifier.fillMaxSize()) {
        if (subjectsWithStats.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EditorialEmptyState(
                    icon = Icons.Outlined.Book,
                    title = "No subjects yet",
                    description = "Create custom subjects to organize your syllabus, chapters, and test targets.",
                    actionLabel = "Add First Subject",
                    actionIcon = Icons.Default.Add,
                    actionTestTag = "empty_add_subject_button",
                    onAction = { showAddSubjectDialog = true },
                    modifier = Modifier.testTag("empty_add_subject_button")
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("subjects_list"),
                contentPadding = PaddingValues(
                    start = spec.screenHorizontalPadding,
                    end = spec.screenHorizontalPadding,
                    top = 14.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(spec.listItemSpacing)
            ) {
                // Architectural Portfolio Strip
                item {
                    EditorialCard(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        OverlineLabel(text = "Curriculum Portfolio", color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("SUBJECTS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${subjectsWithStats.size}", style = MonoTypography.large, color = MaterialTheme.colorScheme.onSurface)
                            }
                            VerticalDivider(modifier = Modifier.height(30.dp), color = MaterialTheme.colorScheme.outlineVariant)
                            Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
                                Text("CHAPTERS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("$completedChapters/$totalChapters", style = MonoTypography.large, color = MaterialTheme.colorScheme.onSurface)
                            }
                            VerticalDivider(modifier = Modifier.height(30.dp), color = MaterialTheme.colorScheme.outlineVariant)
                            Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
                                Text("SYLLABUS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${overallPct.roundToInt()}%", style = MonoTypography.large, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                items(subjectsWithStats, key = { it.subject.id }) { item ->
                    SubjectCard(
                        subjectStats = item,
                        onClick = { onNavigateToSubjectDetail(item.subject.id) },
                        onEdit = { subjectToEdit = item.subject },
                        onDelete = { subjectToDelete = item.subject }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddSubjectDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_subject_fab"),
            shape = RoundedCornerShape(spec.fabCornerRadius),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = when (spec.style) {
                    AppUiStyle.NEOBRUTALISM -> 0.dp
                    AppUiStyle.NEUMORPHISM -> 4.dp
                    AppUiStyle.FLAT_M3 -> 2.dp
                    AppUiStyle.LIQUID_M3 -> 3.dp
                }
            )
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Subject")
        }
    }

    if (showAddSubjectDialog || subjectToEdit != null) {
        AddEditSubjectDialog(
            initialSubject = subjectToEdit,
            onDismiss = {
                showAddSubjectDialog = false
                subjectToEdit = null
            },
            onSave = { subject ->
                if (subjectToEdit != null) {
                    viewModel.updateSubject(subject)
                } else {
                    viewModel.addSubject(subject)
                }
                showAddSubjectDialog = false
                subjectToEdit = null
            }
        )
    }

    if (subjectToDelete != null) {
        AlertDialog(
            onDismissRequest = { subjectToDelete = null },
            shape = RoundedCornerShape(spec.dialogCornerRadius),
            title = { Text("Delete Subject", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Are you sure you want to delete '${subjectToDelete?.name}'? All its chapters and test associations will also be removed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        subjectToDelete?.let { viewModel.deleteSubject(it) }
                        subjectToDelete = null
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { subjectToDelete = null },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SubjectCard(
    subjectStats: SubjectWithStats,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val subject = subjectStats.subject
    val subColor = ColorHelper.parseColor(subject.colorHex)
    var showMenu by remember { mutableStateOf(false) }

    EditorialCard(
        modifier = Modifier.testTag("subject_card_${subject.id}"),
        onClick = onClick,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                AccentSpine(color = subColor, height = 38.dp, width = 3.5.dp)
                Spacer(modifier = Modifier.width(12.dp))
                IconEnclosure(
                    icon = IconHelper.getIcon(subject.iconName),
                    tint = subColor,
                    size = 42.dp,
                    iconSize = 20.dp,
                    cornerRadius = 10.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subject.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subject.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subject.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "Options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Edit Subject") },
                        leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                        onClick = {
                            showMenu = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete Subject", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            showMenu = false
                            onDelete()
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SYLLABUS PROGRESS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${subjectStats.completionPercentage.roundToInt()}%",
                style = MonoTypography.medium,
                color = subColor
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        HorizontalProgressBar(
            progress = subjectStats.completionPercentage,
            height = 6.dp,
            barColor = subColor
        )

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${subjectStats.completedChapters}/${subjectStats.totalChapters} chapters",
                style = MonoTypography.small,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (subjectStats.testCount > 0) "Avg ${subjectStats.testAveragePercentage.roundToInt()}% (${subjectStats.testCount})" else "No tests",
                style = MonoTypography.small,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Goal ${subject.targetPercentage.roundToInt()}%",
                style = MonoTypography.small.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditSubjectDialog(
    initialSubject: Subject?,
    onDismiss: () -> Unit,
    onSave: (Subject) -> Unit
) {
    var name by remember { mutableStateOf(initialSubject?.name ?: "") }
    var colorHex by remember { mutableStateOf(initialSubject?.colorHex ?: "#3B82F6") }
    var iconName by remember { mutableStateOf(initialSubject?.iconName ?: "menu_book") }
    var targetPercentage by remember { mutableStateOf(initialSubject?.targetPercentage ?: 85f) }
    var notes by remember { mutableStateOf(initialSubject?.notes ?: "") }
    var customFieldsJson by remember { mutableStateOf(initialSubject?.customFieldsJson ?: "{}") }

    val spec = LocalStyleSpec.current

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(spec.dialogCornerRadius),
        title = {
            Text(
                text = if (initialSubject != null) "Edit Subject" else "Add New Subject",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Subject Name *") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("subject_name_input"),
                    singleLine = true
                )

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OverlineLabel(text = "Target Score")
                        Text(
                            text = "${targetPercentage.roundToInt()}%",
                            style = MonoTypography.medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = targetPercentage,
                        onValueChange = { targetPercentage = it },
                        valueRange = 50f..100f,
                        steps = 9
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OverlineLabel(text = "Subject Color")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ColorHelper.availableHexColors.forEach { hex ->
                            val parsed = ColorHelper.parseColor(hex)
                            val isSelected = colorHex.equals(hex, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(parsed)
                                    .border(
                                        width = if (isSelected) 2.5.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { colorHex = hex },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OverlineLabel(text = "Subject Icon")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconHelper.availableIcons.forEach { ic ->
                            val isSelected = iconName == ic
                            Surface(
                                onClick = { iconName = ic },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        IconHelper.getIcon(ic),
                                        contentDescription = ic,
                                        modifier = Modifier.size(20.dp),
                                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Description (Optional)") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                CustomFieldsEditor(
                    initialJson = customFieldsJson,
                    onFieldsChanged = { customFieldsJson = it }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val sub = initialSubject?.copy(
                            name = name.trim(),
                            colorHex = colorHex,
                            iconName = iconName,
                            targetPercentage = targetPercentage,
                            notes = notes.trim(),
                            customFieldsJson = customFieldsJson
                        ) ?: Subject(
                            name = name.trim(),
                            colorHex = colorHex,
                            iconName = iconName,
                            targetPercentage = targetPercentage,
                            notes = notes.trim(),
                            customFieldsJson = customFieldsJson
                        )
                        onSave(sub)
                    }
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .testTag("save_subject_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.defaultMinSize(minHeight = 44.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}
