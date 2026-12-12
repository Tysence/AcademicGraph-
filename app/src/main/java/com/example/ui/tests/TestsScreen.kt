package com.example.ui.tests

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Quiz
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AcademicTest
import com.example.data.model.JsonUtils
import com.example.data.model.Subject
import com.example.ui.AcademicViewModel
import com.example.ui.components.AccentSpine
import com.example.ui.components.ColorHelper
import com.example.ui.components.CustomFieldsEditor
import com.example.ui.components.EditorialCard
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialPillChip
import com.example.ui.components.MetricPill
import com.example.ui.components.OverlineLabel
import com.example.ui.theme.AppUiStyle
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.LocalStyleSpec
import com.example.ui.theme.MonoTypography
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun TestsScreen(
    viewModel: AcademicViewModel,
    modifier: Modifier = Modifier
) {
    val semantic = LocalSemanticColors.current
    val tests by viewModel.tests.collectAsState()
    val subjects by viewModel.subjects.collectAsState()

    var selectedSubjectFilter by remember { mutableStateOf<Long?>(null) }
    var selectedDifficultyFilter by remember { mutableStateOf("ALL") }

    var showAddTestDialog by remember { mutableStateOf(false) }
    var testToEdit by remember { mutableStateOf<AcademicTest?>(null) }
    var testToDelete by remember { mutableStateOf<AcademicTest?>(null) }

    val filteredTests = remember(tests, selectedSubjectFilter, selectedDifficultyFilter) {
        tests.filter { test ->
            (selectedSubjectFilter == null || test.subjectId == selectedSubjectFilter) &&
                (selectedDifficultyFilter == "ALL" || test.difficulty.equals(selectedDifficultyFilter, ignoreCase = true))
        }.sortedByDescending { it.dateEpoch }
    }

    val subjectMap = remember(subjects) { subjects.associateBy { it.id } }

    val avgScore = if (tests.isNotEmpty()) tests.map { it.percentage }.average().toFloat() else 0f
    val bestScore = if (tests.isNotEmpty()) tests.maxOf { it.percentage } else 0f
    val lowestScore = if (tests.isNotEmpty()) tests.minOf { it.percentage } else 0f

    val spec = LocalStyleSpec.current

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("tests_scroll_list"),
            contentPadding = PaddingValues(
                start = spec.screenHorizontalPadding,
                end = spec.screenHorizontalPadding,
                top = 14.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(spec.listItemSpacing)
        ) {
            // Architectural 4-Column Exam Summary Strip
            item {
                EditorialCard(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    OverlineLabel(text = "Assessment Ledger", color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TestStatItem("AVG", "${avgScore.roundToInt()}%", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                        VerticalDivider(modifier = Modifier.height(30.dp), color = MaterialTheme.colorScheme.outlineVariant)
                        TestStatItem("BEST", "${bestScore.roundToInt()}%", semantic.success, Modifier.weight(1f).padding(start = 10.dp))
                        VerticalDivider(modifier = Modifier.height(30.dp), color = MaterialTheme.colorScheme.outlineVariant)
                        TestStatItem("LOW", "${lowestScore.roundToInt()}%", semantic.danger, Modifier.weight(1f).padding(start = 10.dp))
                        VerticalDivider(modifier = Modifier.height(30.dp), color = MaterialTheme.colorScheme.outlineVariant)
                        TestStatItem("LOGGED", "${tests.size}", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f).padding(start = 10.dp))
                    }
                }
            }

            // Subject Filter Row
            if (subjects.isNotEmpty()) {
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            EditorialPillChip(
                                label = "All Subjects",
                                selected = selectedSubjectFilter == null,
                                onClick = { selectedSubjectFilter = null }
                            )
                        }
                        items(subjects) { sub ->
                            EditorialPillChip(
                                label = sub.name,
                                selected = selectedSubjectFilter == sub.id,
                                onClick = { selectedSubjectFilter = sub.id }
                            )
                        }
                    }
                }
            }

            // Difficulty Filter Row
            item {
                val diffs = listOf("ALL" to "All Levels", "Easy" to "Easy", "Medium" to "Medium", "Hard" to "Hard")
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(diffs) { (key, label) ->
                        EditorialPillChip(
                            label = label,
                            selected = selectedDifficultyFilter == key,
                            onClick = { selectedDifficultyFilter = key }
                        )
                    }
                }
            }

            if (filteredTests.isEmpty()) {
                item {
                    EditorialEmptyState(
                        icon = Icons.Outlined.Quiz,
                        title = "No tests found",
                        description = "Record unit tests, quizzes, and exams to track percentage trends and analyze mistakes.",
                        actionLabel = "Record a Test",
                        actionIcon = Icons.Default.Add,
                        actionTestTag = "empty_add_test_button",
                        onAction = { showAddTestDialog = true },
                        modifier = Modifier.testTag("empty_add_test_button")
                    )
                }
            } else {
                items(filteredTests, key = { it.id }) { test ->
                    val subject = subjectMap[test.subjectId]
                    TestCard(
                        test = test,
                        subject = subject,
                        onEdit = { testToEdit = test },
                        onDelete = { testToDelete = test }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddTestDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_test_fab"),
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
            Icon(Icons.Default.Add, contentDescription = "Add Test")
        }
    }

    if (showAddTestDialog || testToEdit != null) {
        AddEditTestDialog(
            subjects = subjects,
            initialTest = testToEdit,
            onDismiss = {
                showAddTestDialog = false
                testToEdit = null
            },
            onSave = { test ->
                if (testToEdit != null) {
                    viewModel.updateTest(test)
                } else {
                    viewModel.addTest(test)
                }
                showAddTestDialog = false
                testToEdit = null
            }
        )
    }

    if (testToDelete != null) {
        AlertDialog(
            onDismissRequest = { testToDelete = null },
            shape = RoundedCornerShape(spec.dialogCornerRadius),
            title = { Text("Delete Test", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Are you sure you want to delete '${testToDelete?.name}'?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        testToDelete?.let { viewModel.deleteTest(it) }
                        testToDelete = null
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { testToDelete = null },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun TestStatItem(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MonoTypography.large,
            color = color
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TestCard(
    test: AcademicTest,
    subject: Subject?,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    val subColor = ColorHelper.parseColor(subject?.colorHex ?: "#3B82F6")
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }
    var showMenu by remember { mutableStateOf(false) }

    val (diffBg, diffFg) = when (test.difficulty.lowercase()) {
        "easy" -> semantic.successContainer to semantic.success
        "hard" -> semantic.dangerContainer to semantic.danger
        else -> semantic.warningContainer to semantic.warning
    }

    val (scoreBg, scoreFg) = when {
        test.percentage >= 85f -> semantic.successContainer to semantic.success
        test.percentage >= 70f -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        else -> semantic.dangerContainer to semantic.danger
    }

    EditorialCard(
        modifier = Modifier.testTag("test_card_${test.id}"),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.Top
            ) {
                AccentSpine(
                    color = subColor,
                    height = 46.dp,
                    width = 3.5.dp,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MetricPill(
                            text = subject?.name ?: "Subject",
                            containerColor = subColor.copy(alpha = 0.12f),
                            contentColor = subColor,
                            monospace = false
                        )
                        MetricPill(
                            text = test.difficulty,
                            containerColor = diffBg,
                            contentColor = diffFg,
                            monospace = false
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = test.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (test.chapterOrTopic.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = test.chapterOrTopic,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = dateFormat.format(Date(test.dateEpoch)),
                        style = MonoTypography.tiny,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            val spec = LocalStyleSpec.current
            Row(verticalAlignment = Alignment.Top) {
                Column(horizontalAlignment = Alignment.End) {
                    Surface(
                        color = scoreBg,
                        shape = RoundedCornerShape(spec.pillCornerRadius),
                        border = if (spec.highContrastBorders) BorderStroke(1.dp, scoreFg.copy(alpha = 0.7f)) else null
                    ) {
                        Text(
                            text = "${test.percentage.roundToInt()}%",
                            style = MonoTypography.large,
                            color = scoreFg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${test.marksObtained.roundToInt()}/${test.maximumMarks.roundToInt()}",
                        style = MonoTypography.small,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.size(36.dp)
                    ) {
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
                            text = { Text("Edit Test") },
                            leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                onEdit()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete Test", color = MaterialTheme.colorScheme.error) },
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
        }

        if (test.mistakesAnalysis.isNotBlank()) {
            val spec = LocalStyleSpec.current
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                color = semantic.dangerContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, semantic.danger.copy(alpha = if (spec.highContrastBorders) 0.7f else 0.2f)),
                shape = RoundedCornerShape(spec.innerCornerRadius),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = semantic.danger,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(top = 1.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "MISTAKES TO REVISE",
                            style = MaterialTheme.typography.labelSmall,
                            color = semantic.danger
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = test.mistakesAnalysis,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        if (test.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = test.notes,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        val customFields = JsonUtils.parseCustomFields(test.customFieldsJson)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditTestDialog(
    subjects: List<Subject>,
    initialTest: AcademicTest?,
    onDismiss: () -> Unit,
    onSave: (AcademicTest) -> Unit
) {
    var name by remember { mutableStateOf(initialTest?.name ?: "") }
    var selectedSubjectId by remember { mutableStateOf(initialTest?.subjectId ?: subjects.firstOrNull()?.id ?: 0L) }
    var chapterOrTopic by remember { mutableStateOf(initialTest?.chapterOrTopic ?: "") }
    var marksObtainedStr by remember { mutableStateOf(if (initialTest != null) "${initialTest.marksObtained.roundToInt()}" else "") }
    var maximumMarksStr by remember { mutableStateOf(if (initialTest != null) "${initialTest.maximumMarks.roundToInt()}" else "100") }
    var difficulty by remember { mutableStateOf(initialTest?.difficulty ?: "Medium") }
    var mistakesAnalysis by remember { mutableStateOf(initialTest?.mistakesAnalysis ?: "") }
    var notes by remember { mutableStateOf(initialTest?.notes ?: "") }
    var customFieldsJson by remember { mutableStateOf(initialTest?.customFieldsJson ?: "{}") }

    val marksObtained = marksObtainedStr.toFloatOrNull() ?: 0f
    val maximumMarks = maximumMarksStr.toFloatOrNull() ?: 100f
    val calculatedPercentage = if (maximumMarks > 0f) (marksObtained / maximumMarks) * 100f else 0f

    val spec = LocalStyleSpec.current

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(spec.dialogCornerRadius),
        title = {
            Text(
                text = if (initialTest != null) "Edit Test" else "Record Test",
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
                    label = { Text("Test Name * (e.g. Midterm, Quiz 2)") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_name_input"),
                    singleLine = true
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OverlineLabel(text = "Select Subject *")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        subjects.forEach { sub ->
                            EditorialPillChip(
                                label = sub.name,
                                selected = selectedSubjectId == sub.id,
                                onClick = { selectedSubjectId = sub.id }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = chapterOrTopic,
                    onValueChange = { chapterOrTopic = it },
                    label = { Text("Chapter / Topic Tested") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = marksObtainedStr,
                        onValueChange = { marksObtainedStr = it },
                        label = { Text("Marks *") },
                        shape = RoundedCornerShape(10.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("marks_obtained_input"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = maximumMarksStr,
                        onValueChange = { maximumMarksStr = it },
                        label = { Text("Max Marks *") },
                        shape = RoundedCornerShape(10.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("max_marks_input"),
                        singleLine = true
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Computed Score",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${calculatedPercentage.roundToInt()}%",
                            style = MonoTypography.large,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OverlineLabel(text = "Difficulty")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Easy", "Medium", "Hard").forEach { diff ->
                            EditorialPillChip(
                                label = diff,
                                selected = difficulty == diff,
                                onClick = { difficulty = diff }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = mistakesAnalysis,
                    onValueChange = { mistakesAnalysis = it },
                    label = { Text("Mistakes / Questions Missed") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("General Test Notes") },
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
                    if (name.isNotBlank() && selectedSubjectId != 0L && maximumMarks > 0f) {
                        val test = initialTest?.copy(
                            name = name.trim(),
                            subjectId = selectedSubjectId,
                            chapterOrTopic = chapterOrTopic.trim(),
                            marksObtained = marksObtained,
                            maximumMarks = maximumMarks,
                            percentage = calculatedPercentage,
                            difficulty = difficulty,
                            mistakesAnalysis = mistakesAnalysis.trim(),
                            notes = notes.trim(),
                            customFieldsJson = customFieldsJson
                        ) ?: AcademicTest(
                            name = name.trim(),
                            subjectId = selectedSubjectId,
                            chapterOrTopic = chapterOrTopic.trim(),
                            marksObtained = marksObtained,
                            maximumMarks = maximumMarks,
                            percentage = calculatedPercentage,
                            difficulty = difficulty,
                            mistakesAnalysis = mistakesAnalysis.trim(),
                            notes = notes.trim(),
                            customFieldsJson = customFieldsJson
                        )
                        onSave(test)
                    }
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .testTag("save_test_button")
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
