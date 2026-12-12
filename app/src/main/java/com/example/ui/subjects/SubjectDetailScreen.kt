package com.example.ui.subjects

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Chapter
import com.example.data.model.JsonUtils
import com.example.ui.AcademicViewModel
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.ColorHelper
import com.example.ui.components.CustomFieldsEditor
import com.example.ui.components.EditorialCard
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialPillChip
import com.example.ui.components.HorizontalProgressBar
import com.example.ui.components.IconEnclosure
import com.example.ui.components.IconHelper
import com.example.ui.components.MetricPill
import com.example.ui.components.OverlineLabel
import com.example.ui.theme.AppUiStyle
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.LocalStyleSpec
import com.example.ui.theme.MonoTypography
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SubjectDetailScreen(
    subjectId: Long,
    viewModel: AcademicViewModel,
    onBack: () -> Unit
) {
    val subjectsWithStats by viewModel.subjectsWithStats.collectAsState()
    val allChapters by viewModel.chapters.collectAsState()

    val subjectStats = subjectsWithStats.firstOrNull { it.subject.id == subjectId }
    val subject = subjectStats?.subject
    val chapters = remember(allChapters, subjectId) {
        allChapters.filter { it.subjectId == subjectId }.sortedBy { it.sortOrder }
    }

    var selectedStatusFilter by remember { mutableStateOf("ALL") }
    var showAddChapterDialog by remember { mutableStateOf(false) }
    var chapterToEdit by remember { mutableStateOf<Chapter?>(null) }
    var chapterToDelete by remember { mutableStateOf<Chapter?>(null) }

    val filteredChapters = remember(chapters, selectedStatusFilter) {
        if (selectedStatusFilter == "ALL") chapters
        else chapters.filter { it.status.equals(selectedStatusFilter, ignoreCase = true) }
    }

    val subColor = ColorHelper.parseColor(subject?.colorHex ?: "#3B82F6")
    val spec = LocalStyleSpec.current
    val dividerColor = if (spec.highContrastBorders) {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (subject != null) {
                                IconEnclosure(
                                    icon = IconHelper.getIcon(subject.iconName),
                                    tint = subColor,
                                    size = 32.dp,
                                    iconSize = 17.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                            }
                            val rawTitle = subject?.name ?: "Subject Detail"
                            Text(
                                text = if (spec.uppercaseHeaders) rawTitle.uppercase() else rawTitle,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = if (spec.useLiquidGlass) {
                            MaterialTheme.colorScheme.background.copy(alpha = 0.80f)
                        } else {
                            MaterialTheme.colorScheme.background
                        }
                    )
                )
                if (spec.topBarDividerThickness > 0.dp) {
                    HorizontalDivider(
                        thickness = spec.topBarDividerThickness,
                        color = dividerColor
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddChapterDialog = true },
                modifier = Modifier.testTag("add_chapter_fab"),
                shape = RoundedCornerShape(spec.fabCornerRadius),
                containerColor = subColor,
                contentColor = Color.White,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = when (spec.style) {
                        AppUiStyle.NEOBRUTALISM -> 0.dp
                        AppUiStyle.NEUMORPHISM -> 4.dp
                        AppUiStyle.FLAT_M3 -> 2.dp
                        AppUiStyle.LIQUID_M3 -> 3.dp
                    }
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Chapter")
            }
        }
    ) { innerPadding ->
        if (subject == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Subject not found.", style = MaterialTheme.typography.bodyMedium)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("chapters_list"),
            contentPadding = PaddingValues(
                start = spec.screenHorizontalPadding,
                end = spec.screenHorizontalPadding,
                top = 16.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(spec.listItemSpacing)
        ) {
            // Subject Overview Header Card
            item {
                EditorialCard(contentPadding = PaddingValues(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            OverlineLabel(text = "Syllabus Overview", color = subColor)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = subject.name,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (subject.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = subject.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricPill(
                                    text = "Goal ${subject.targetPercentage.roundToInt()}%",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                MetricPill(
                                    text = "Avg ${subjectStats?.testAveragePercentage?.roundToInt() ?: 0}%",
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        CircularProgressRing(
                            progress = subjectStats?.completionPercentage ?: 0f,
                            size = 76.dp,
                            strokeWidth = 7.dp,
                            progressColor = subColor,
                            centerText = "${subjectStats?.completionPercentage?.roundToInt() ?: 0}%"
                        )
                    }

                    val customFields = JsonUtils.parseCustomFields(subject.customFieldsJson)
                    if (customFields.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            customFields.forEach { (k, v) ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    shape = RoundedCornerShape(7.dp)
                                ) {
                                    Text(
                                        text = "$k: $v",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Status Filter Pills
            item {
                val filterTabs = listOf(
                    "ALL" to "All (${chapters.size})",
                    "Studying" to "Studying",
                    "Completed" to "Completed",
                    "Needs Revision" to "Needs Revision"
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(filterTabs) { (key, label) ->
                        EditorialPillChip(
                            label = label,
                            selected = selectedStatusFilter == key,
                            onClick = { selectedStatusFilter = key },
                            selectedColor = subColor,
                            selectedTextColor = Color.White
                        )
                    }
                }
            }

            if (filteredChapters.isEmpty()) {
                item {
                    EditorialEmptyState(
                        icon = Icons.Outlined.MenuBook,
                        title = "No chapters here",
                        description = if (selectedStatusFilter == "ALL") {
                            "Add chapters or syllabus topics to start tracking completion, confidence, and revisions."
                        } else {
                            "No chapters currently match the '$selectedStatusFilter' filter."
                        },
                        actionLabel = "Add Chapter",
                        actionIcon = Icons.Default.Add,
                        onAction = { showAddChapterDialog = true }
                    )
                }
            } else {
                items(filteredChapters, key = { it.id }) { chapter ->
                    ChapterCard(
                        chapter = chapter,
                        subjectColor = subColor,
                        onRevisionIncrement = { viewModel.quickIncrementRevision(chapter) },
                        onQuickStatusChange = { newStatus -> viewModel.quickUpdateChapterStatus(chapter, newStatus) },
                        onEdit = { chapterToEdit = chapter },
                        onDelete = { chapterToDelete = chapter }
                    )
                }
            }
        }
    }

    if (showAddChapterDialog || chapterToEdit != null) {
        AddEditChapterDialog(
            subjectId = subjectId,
            initialChapter = chapterToEdit,
            onDismiss = {
                showAddChapterDialog = false
                chapterToEdit = null
            },
            onSave = { chapter ->
                if (chapterToEdit != null) {
                    viewModel.updateChapter(chapter)
                } else {
                    viewModel.addChapter(chapter)
                }
                showAddChapterDialog = false
                chapterToEdit = null
            }
        )
    }

    if (chapterToDelete != null) {
        AlertDialog(
            onDismissRequest = { chapterToDelete = null },
            shape = RoundedCornerShape(spec.dialogCornerRadius),
            title = { Text("Delete Chapter", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Are you sure you want to delete '${chapterToDelete?.name}'?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        chapterToDelete?.let { viewModel.deleteChapter(it) }
                        chapterToDelete = null
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { chapterToDelete = null },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChapterCard(
    chapter: Chapter,
    subjectColor: Color,
    onRevisionIncrement: () -> Unit,
    onQuickStatusChange: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    var showMenu by remember { mutableStateOf(false) }

    EditorialCard(
        modifier = Modifier.testTag("chapter_card_${chapter.id}"),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = chapter.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusBadge(status = chapter.status, onClick = {
                        val nextStatus = when (chapter.status) {
                            "Not Started" -> "Studying"
                            "Studying" -> "Completed"
                            "Completed" -> "Needs Revision"
                            else -> "Studying"
                        }
                        onQuickStatusChange(nextStatus)
                    })
                    Text(
                        text = "${chapter.completionPercentage.roundToInt()}%",
                        style = MonoTypography.small.copy(fontWeight = FontWeight.Bold),
                        color = subjectColor
                    )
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
                        text = { Text("Edit Chapter") },
                        leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                        onClick = {
                            showMenu = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete Chapter", color = MaterialTheme.colorScheme.error) },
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

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalProgressBar(
            progress = chapter.completionPercentage,
            height = 5.dp,
            barColor = subjectColor
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Confidence",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(6.dp))
                repeat(5) { starIndex ->
                    val isFilled = starIndex < chapter.confidence
                    Icon(
                        imageVector = if (isFilled) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = null,
                        tint = if (isFilled) semantic.warning else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            val spec = LocalStyleSpec.current
            Surface(
                onClick = onRevisionIncrement,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(
                    width = if (spec.highContrastBorders) 1.dp else 1.dp,
                    color = if (spec.highContrastBorders) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant
                ),
                shape = RoundedCornerShape(spec.buttonCornerRadius),
                modifier = Modifier.defaultMinSize(minHeight = 36.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        Icons.Default.Repeat,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Rev ${chapter.revisionCount}  +1",
                        style = MonoTypography.tiny.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        if (chapter.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = chapter.notes,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        val customFields = JsonUtils.parseCustomFields(chapter.customFieldsJson)
        if (customFields.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                customFields.forEach { (k, v) ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "$k: $v",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: String, onClick: () -> Unit) {
    val semantic = LocalSemanticColors.current
    val (bgColor, textColor) = when (status) {
        "Completed" -> semantic.successContainer to semantic.success
        "Studying" -> semantic.infoContainer to semantic.info
        "Needs Revision" -> semantic.dangerContainer to semantic.danger
        else -> MaterialTheme.colorScheme.surfaceContainer to MaterialTheme.colorScheme.onSurfaceVariant
    }

    val spec = LocalStyleSpec.current
    Surface(
        onClick = onClick,
        color = bgColor,
        shape = RoundedCornerShape(spec.pillCornerRadius),
        border = BorderStroke(1.dp, textColor.copy(alpha = if (spec.highContrastBorders) 0.7f else 0.2f))
    ) {
        Text(
            text = if (spec.uppercaseHeaders) status.uppercase() else status,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = textColor,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditChapterDialog(
    subjectId: Long,
    initialChapter: Chapter?,
    onDismiss: () -> Unit,
    onSave: (Chapter) -> Unit
) {
    val semantic = LocalSemanticColors.current
    var name by remember { mutableStateOf(initialChapter?.name ?: "") }
    var completionPercentage by remember { mutableStateOf(initialChapter?.completionPercentage ?: 0f) }
    var status by remember { mutableStateOf(initialChapter?.status ?: "Not Started") }
    var confidence by remember { mutableStateOf(initialChapter?.confidence ?: 3) }
    var revisionCount by remember { mutableStateOf(initialChapter?.revisionCount ?: 0) }
    var notes by remember { mutableStateOf(initialChapter?.notes ?: "") }
    var customFieldsJson by remember { mutableStateOf(initialChapter?.customFieldsJson ?: "{}") }

    val defaultStatuses = listOf("Not Started", "Studying", "Completed", "Needs Revision")

    val spec = LocalStyleSpec.current

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(spec.dialogCornerRadius),
        title = {
            Text(
                text = if (initialChapter != null) "Edit Chapter" else "Add Chapter",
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
                    label = { Text("Chapter / Topic Name *") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chapter_name_input"),
                    singleLine = true
                )

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OverlineLabel(text = "Completion")
                        Text(
                            text = "${completionPercentage.roundToInt()}%",
                            style = MonoTypography.medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = completionPercentage,
                        onValueChange = {
                            completionPercentage = it
                            if (it >= 100f && status == "Not Started") {
                                status = "Completed"
                            }
                        },
                        valueRange = 0f..100f,
                        steps = 19
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OverlineLabel(text = "Status")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        defaultStatuses.forEach { s ->
                            EditorialPillChip(
                                label = s,
                                selected = status == s,
                                onClick = {
                                    status = s
                                    if (s == "Completed" && completionPercentage < 100f) {
                                        completionPercentage = 100f
                                    }
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = if (status in defaultStatuses) "" else status,
                    onValueChange = { if (it.isNotBlank()) status = it },
                    label = { Text("Or Custom Status") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OverlineLabel(text = "Confidence")
                        Text("$confidence / 5", style = MonoTypography.small)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..5).forEach { rating ->
                            IconButton(
                                onClick = { confidence = rating },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    imageVector = if (rating <= confidence) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                    contentDescription = "$rating stars",
                                    tint = if (rating <= confidence) semantic.warning else MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OverlineLabel(text = "Revision Count")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = { if (revisionCount > 0) revisionCount-- },
                            modifier = Modifier.size(40.dp),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("-", style = MonoTypography.medium)
                        }
                        Text(
                            text = "$revisionCount",
                            style = MonoTypography.large,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                        OutlinedButton(
                            onClick = { revisionCount++ },
                            modifier = Modifier.size(40.dp),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("+", style = MonoTypography.medium)
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Chapter Notes (Optional)") },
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
                        val chapter = initialChapter?.copy(
                            name = name.trim(),
                            completionPercentage = completionPercentage,
                            status = status,
                            confidence = confidence,
                            revisionCount = revisionCount,
                            notes = notes.trim(),
                            customFieldsJson = customFieldsJson
                        ) ?: Chapter(
                            subjectId = subjectId,
                            name = name.trim(),
                            completionPercentage = completionPercentage,
                            status = status,
                            confidence = confidence,
                            revisionCount = revisionCount,
                            notes = notes.trim(),
                            customFieldsJson = customFieldsJson
                        )
                        onSave(chapter)
                    }
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .testTag("save_chapter_button")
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
