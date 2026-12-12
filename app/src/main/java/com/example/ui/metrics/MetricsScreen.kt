package com.example.ui.metrics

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.PushPin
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
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CustomMetric
import com.example.data.model.JsonUtils
import com.example.ui.AcademicViewModel
import com.example.ui.components.CircularProgressRing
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
import com.example.ui.theme.LocalStyleSpec
import com.example.ui.theme.MonoTypography
import kotlin.math.roundToInt

@Composable
fun MetricsScreen(
    viewModel: AcademicViewModel,
    modifier: Modifier = Modifier
) {
    val metrics by viewModel.metrics.collectAsState()

    var showAddMetricDialog by remember { mutableStateOf(false) }
    var metricToEdit by remember { mutableStateOf<CustomMetric?>(null) }
    var metricToDelete by remember { mutableStateOf<CustomMetric?>(null) }

    val pinnedCount = metrics.count { it.showOnDashboard }

    val spec = LocalStyleSpec.current

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("metrics_scroll_list"),
            contentPadding = PaddingValues(
                start = spec.screenHorizontalPadding,
                end = spec.screenHorizontalPadding,
                top = 14.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(spec.listItemSpacing)
        ) {
            // Metric Studio Overview Strip
            item {
                EditorialCard(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    OverlineLabel(text = "Personal Trackers", color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Define study hours, problem sets, revision targets, or any custom indicator.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (metrics.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("TRACKED", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${metrics.size}", style = MonoTypography.large, color = MaterialTheme.colorScheme.onSurface)
                            }
                            VerticalDivider(modifier = Modifier.height(28.dp), color = MaterialTheme.colorScheme.outlineVariant)
                            Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
                                Text("PINNED TO HOME", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("$pinnedCount", style = MonoTypography.large, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }

            if (metrics.isEmpty()) {
                item {
                    EditorialEmptyState(
                        icon = Icons.Outlined.Insights,
                        title = "Build your own metrics",
                        description = "Create study hour logs, question goals, coding counters, or habit trackers tailored to your system.",
                        actionLabel = "Create First Metric",
                        actionIcon = Icons.Default.Add,
                        actionTestTag = "empty_add_metric_button",
                        onAction = { showAddMetricDialog = true },
                        modifier = Modifier.testTag("empty_add_metric_button")
                    )
                }
            } else {
                items(metrics, key = { it.id }) { metric ->
                    MetricCard(
                        metric = metric,
                        onIncrement = { delta -> viewModel.quickIncrementMetric(metric, delta) },
                        onToggleDashboard = {
                            viewModel.updateMetric(metric.copy(showOnDashboard = !metric.showOnDashboard))
                        },
                        onEdit = { metricToEdit = metric },
                        onDelete = { metricToDelete = metric }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddMetricDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_metric_fab"),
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
            Icon(Icons.Default.Add, contentDescription = "Add Custom Metric")
        }
    }

    if (showAddMetricDialog || metricToEdit != null) {
        AddEditMetricDialog(
            initialMetric = metricToEdit,
            onDismiss = {
                showAddMetricDialog = false
                metricToEdit = null
            },
            onSave = { metric ->
                if (metricToEdit != null) {
                    viewModel.updateMetric(metric)
                } else {
                    viewModel.addMetric(metric)
                }
                showAddMetricDialog = false
                metricToEdit = null
            }
        )
    }

    if (metricToDelete != null) {
        AlertDialog(
            onDismissRequest = { metricToDelete = null },
            shape = RoundedCornerShape(spec.dialogCornerRadius),
            title = { Text("Delete Metric", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Are you sure you want to delete '${metricToDelete?.name}'?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        metricToDelete?.let { viewModel.deleteMetric(it) }
                        metricToDelete = null
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { metricToDelete = null },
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
fun MetricCard(
    metric: CustomMetric,
    onIncrement: (Float) -> Unit,
    onToggleDashboard: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val progress = if (metric.targetValue > 0f) (metric.currentValue / metric.targetValue) * 100f else 0f

    EditorialCard(
        modifier = Modifier.testTag("metric_card_${metric.id}"),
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
                IconEnclosure(
                    icon = IconHelper.getIcon(metric.iconName),
                    tint = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    size = 40.dp,
                    iconSize = 20.dp,
                    cornerRadius = 10.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = metric.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${metric.metricType}  •  ${metric.unit.ifBlank { "Units" }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        text = { Text(if (metric.showOnDashboard) "Hide from Dashboard" else "Pin to Dashboard") },
                        leadingIcon = { Icon(Icons.Outlined.PushPin, contentDescription = null) },
                        onClick = {
                            showMenu = false
                            onToggleDashboard()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Edit Metric") },
                        leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                        onClick = {
                            showMenu = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete Metric", color = MaterialTheme.colorScheme.error) },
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

        when (metric.displayStyle) {
            "RING" -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${metric.currentValue.roundToInt()}",
                                style = MonoTypography.hero,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = " / ${metric.targetValue.roundToInt()} ${metric.unit}".trimEnd(),
                                style = MonoTypography.medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 5.dp)
                            )
                        }
                        Text(
                            text = "${progress.roundToInt()}% of target reached",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    CircularProgressRing(
                        progress = progress,
                        size = 68.dp,
                        strokeWidth = 6.dp,
                        centerText = "${progress.roundToInt()}%"
                    )
                }
            }
            "COUNTER" -> {
                val spec = LocalStyleSpec.current
                Surface(
                    shape = RoundedCornerShape(spec.innerCornerRadius),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, if (spec.highContrastBorders) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${metric.currentValue.roundToInt()} ${metric.unit}".trim(),
                                style = MonoTypography.large,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Goal: ${metric.targetValue.roundToInt()} ${metric.unit}".trim(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        MetricPill(
                            text = "${progress.roundToInt()}%",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalProgressBar(
                    progress = progress,
                    height = 5.dp,
                    barColor = MaterialTheme.colorScheme.primary
                )
            }
            else -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "${metric.currentValue.roundToInt()} / ${metric.targetValue.roundToInt()} ${metric.unit}".trim(),
                        style = MonoTypography.large,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${progress.roundToInt()}%",
                        style = MonoTypography.medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalProgressBar(
                    progress = progress,
                    height = 6.dp,
                    barColor = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (metric.showOnDashboard) {
                MetricPill(
                    text = "Pinned to Home",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    monospace = false
                )
            } else {
                Spacer(modifier = Modifier.width(1.dp))
            }

            val spec = LocalStyleSpec.current
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onIncrement(-1f) },
                    modifier = Modifier.size(40.dp),
                    shape = RoundedCornerShape(spec.buttonCornerRadius),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(18.dp))
                }
                Button(
                    onClick = { onIncrement(1f) },
                    modifier = Modifier.size(40.dp),
                    shape = RoundedCornerShape(spec.buttonCornerRadius),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(18.dp))
                }
            }
        }

        val customFields = JsonUtils.parseCustomFields(metric.customFieldsJson)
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
fun AddEditMetricDialog(
    initialMetric: CustomMetric?,
    onDismiss: () -> Unit,
    onSave: (CustomMetric) -> Unit
) {
    var name by remember { mutableStateOf(initialMetric?.name ?: "") }
    var metricType by remember { mutableStateOf(initialMetric?.metricType ?: "NUMBER") }
    var unit by remember { mutableStateOf(initialMetric?.unit ?: "") }
    var currentValueStr by remember { mutableStateOf(if (initialMetric != null) "${initialMetric.currentValue.roundToInt()}" else "0") }
    var targetValueStr by remember { mutableStateOf(if (initialMetric != null) "${initialMetric.targetValue.roundToInt()}" else "100") }
    var displayStyle by remember { mutableStateOf(initialMetric?.displayStyle ?: "PROGRESS_BAR") }
    var iconName by remember { mutableStateOf(initialMetric?.iconName ?: "insights") }
    var showOnDashboard by remember { mutableStateOf(initialMetric?.showOnDashboard ?: true) }
    var customFieldsJson by remember { mutableStateOf(initialMetric?.customFieldsJson ?: "{}") }

    val metricTypes = listOf("NUMBER", "COUNTER", "PROGRESS", "PERCENTAGE", "RATING", "DURATION", "GOAL")
    val displayStyles = listOf("PROGRESS_BAR" to "Bar", "RING" to "Ring", "COUNTER" to "Counter")

    val spec = LocalStyleSpec.current

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(spec.dialogCornerRadius),
        title = {
            Text(
                text = if (initialMetric != null) "Edit Custom Metric" else "Add Custom Metric",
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
                    label = { Text("Metric Name * (e.g. Study Hours)") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("metric_name_input"),
                    singleLine = true
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OverlineLabel(text = "Metric Type")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        metricTypes.forEach { type ->
                            EditorialPillChip(
                                label = type,
                                selected = metricType == type,
                                onClick = { metricType = type }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Unit (e.g. Hours, Questions, Pages)") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = currentValueStr,
                        onValueChange = { currentValueStr = it },
                        label = { Text("Current") },
                        shape = RoundedCornerShape(10.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_current_input"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = targetValueStr,
                        onValueChange = { targetValueStr = it },
                        label = { Text("Target") },
                        shape = RoundedCornerShape(10.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_target_input"),
                        singleLine = true
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OverlineLabel(text = "Display Style")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        displayStyles.forEach { (style, label) ->
                            EditorialPillChip(
                                label = label,
                                selected = displayStyle == style,
                                onClick = { displayStyle = style }
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OverlineLabel(text = "Icon")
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Show on Dashboard",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Switch(
                        checked = showOnDashboard,
                        onCheckedChange = { showOnDashboard = it }
                    )
                }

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
                        val current = currentValueStr.toFloatOrNull() ?: 0f
                        val target = targetValueStr.toFloatOrNull() ?: 100f
                        val metric = initialMetric?.copy(
                            name = name.trim(),
                            metricType = metricType,
                            unit = unit.trim(),
                            currentValue = current,
                            targetValue = target,
                            displayStyle = displayStyle,
                            iconName = iconName,
                            showOnDashboard = showOnDashboard,
                            customFieldsJson = customFieldsJson
                        ) ?: CustomMetric(
                            name = name.trim(),
                            metricType = metricType,
                            unit = unit.trim(),
                            currentValue = current,
                            targetValue = target,
                            displayStyle = displayStyle,
                            iconName = iconName,
                            showOnDashboard = showOnDashboard,
                            customFieldsJson = customFieldsJson
                        )
                        onSave(metric)
                    }
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .testTag("save_metric_button")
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
