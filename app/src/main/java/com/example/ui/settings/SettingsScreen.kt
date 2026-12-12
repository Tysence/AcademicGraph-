package com.example.ui.settings

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.AcademicViewModel
import com.example.ui.components.EditorialCard
import com.example.ui.components.IconEnclosure
import com.example.ui.components.MetricPill
import com.example.ui.components.OverlineLabel
import com.example.ui.components.StylePersonaGrid
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.LocalStyleSpec
import com.example.ui.theme.MonoTypography
import com.example.ui.theme.parseHexColorOrNull
import com.example.ui.theme.resolveEffectiveDark
import com.example.ui.theme.toHexString
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: AcademicViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val semantic = LocalSemanticColors.current

    val themeConfig by viewModel.themeConfig.collectAsState()
    val isDark = resolveEffectiveDark(themeConfig.themeMode, isSystemInDarkTheme())

    var showCustomAccentDialog by remember { mutableStateOf(false) }

    var showExportDialog by remember { mutableStateOf(false) }
    var exportJsonText by remember { mutableStateOf("") }

    var showImportDialog by remember { mutableStateOf(false) }
    var importJsonText by remember { mutableStateOf("") }

    var showResetConfirm by remember { mutableStateOf(false) }

    val spec = LocalStyleSpec.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_scroll_list"),
        contentPadding = PaddingValues(
            start = spec.screenHorizontalPadding,
            end = spec.screenHorizontalPadding,
            top = 14.dp,
            bottom = 48.dp
        ),
        verticalArrangement = Arrangement.spacedBy(spec.listItemSpacing)
    ) {
        // 1. Appearance Studio: 4 Interface Styles, Color Theme & Custom Accent Options
        item {
            EditorialCard(
                modifier = Modifier.testTag("appearance_studio_card"),
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconEnclosure(
                            icon = Icons.Outlined.ColorLens,
                            tint = MaterialTheme.colorScheme.primary,
                            size = 38.dp,
                            iconSize = 20.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            OverlineLabel(text = "Appearance Studio", color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "Style, Theme & Accent",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                    MetricPill(
                        text = themeConfig.uiStyle.label,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        monospace = false
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 4 Distinct Interface Styles Selector
                OverlineLabel(text = "Interface Style (4 User Modes)")
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Switch visual layout, typography, density, and geometry while preserving all features.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))

                StylePersonaGrid(
                    selectedStyle = themeConfig.uiStyle,
                    onSelectStyle = { style -> viewModel.setUiStyle(style) }
                )

                Spacer(modifier = Modifier.height(18.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(16.dp))

                // Color Theme Selector (2x3 visual swatch cards)
                OverlineLabel(text = "Color Theme")
                Spacer(modifier = Modifier.height(10.dp))

                val themeRows = AppThemeMode.entries.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    themeRows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { mode ->
                                val selected = themeConfig.themeMode == mode
                                ThemePreviewCard(
                                    mode = mode,
                                    accentColor = MaterialTheme.colorScheme.primary,
                                    selected = selected,
                                    onClick = { viewModel.setThemeMode(mode) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("theme_mode_${mode.id}")
                                )
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(16.dp))

                // Accent Color Selector (Curated Presets + Custom Accent Option)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OverlineLabel(text = "Accent Color")
                    Text(
                        text = "Customize",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { showCustomAccentDialog = true }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("open_custom_accent_button")
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AccentPreset.entries.forEach { preset ->
                        val isCustom = preset == AccentPreset.CUSTOM
                        val selected = themeConfig.accentPreset == preset
                        val swatchColor = if (isCustom) {
                            parseHexColorOrNull(themeConfig.customAccentHex) ?: AccentPreset.FOREST_EMERALD.lightPrimary
                        } else {
                            if (isDark) preset.darkPrimary else preset.lightPrimary
                        }

                        Surface(
                            onClick = {
                                if (isCustom) {
                                    showCustomAccentDialog = true
                                } else {
                                    viewModel.setAccentPreset(preset)
                                }
                            },
                            shape = RoundedCornerShape(spec.chipCornerRadius),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                width = if (selected || spec.highContrastBorders) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else if (spec.highContrastBorders) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .testTag("accent_${preset.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = null,
                                            tint = if (swatchColor.luminance() > 0.45f) Color.Black else Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    } else if (isCustom) {
                                        Icon(
                                            Icons.Outlined.Tune,
                                            contentDescription = null,
                                            tint = if (swatchColor.luminance() > 0.45f) Color.Black else Color.White,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isCustom) "Custom..." else preset.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Local Data Management Card
        item {
            EditorialCard(contentPadding = PaddingValues(0.dp)) {
                Column(modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 10.dp)) {
                    OverlineLabel(text = "Workspace Data")
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Backup & Local Management",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                SettingsActionRow(
                    icon = Icons.Outlined.Download,
                    title = "Export Workspace (JSON)",
                    subtitle = "Copy all subjects, chapters, tests, and metrics",
                    onClick = {
                        scope.launch {
                            exportJsonText = viewModel.exportJson()
                            showExportDialog = true
                        }
                    },
                    modifier = Modifier.testTag("export_data_button")
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                SettingsActionRow(
                    icon = Icons.Outlined.Upload,
                    title = "Import Workspace (JSON)",
                    subtitle = "Restore or merge from a JSON snapshot",
                    onClick = { showImportDialog = true },
                    modifier = Modifier.testTag("import_data_button")
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                SettingsActionRow(
                    icon = Icons.Outlined.Refresh,
                    title = "Load Sample Academic Workspace",
                    subtitle = "Populate demo subjects, chapters, exams, and metrics",
                    onClick = {
                        viewModel.seedSampleData()
                        Toast.makeText(context, "Loaded Sample Academic Workspace", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("seed_demo_button")
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                SettingsActionRow(
                    icon = Icons.Outlined.DeleteOutline,
                    title = "Clear All Local Data",
                    subtitle = "Permanently wipe the local database on this device",
                    tint = MaterialTheme.colorScheme.error,
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.testTag("clear_data_button")
                )
            }
        }

        // 3. Privacy & Philosophy Card
        item {
            EditorialCard(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconEnclosure(
                        icon = Icons.Default.AutoGraph,
                        tint = MaterialTheme.colorScheme.primary,
                        size = 40.dp,
                        iconSize = 22.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "AcademicGraph",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "100% Local-First & Private",
                            style = MaterialTheme.typography.labelSmall,
                            color = semantic.success
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "«Your academics. Your data. Your system.»",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "AcademicGraph is designed to stay calm and unobtrusive. All records live strictly inside a local SQLite database on your device with no accounts, no tracking, and complete JSON portability.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = semantic.success,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Zero network permissions • Offline by design",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 4. Creator Attribution Footer
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = "Made with ☕ by ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "@Tysence",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = TextDecoration.Underline
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                runCatching {
                                    uriHandler.openUri("https://github.com/Tysence")
                                }.onFailure {
                                    Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .padding(horizontal = 4.dp, vertical = 12.dp)
                            .testTag("tysence_github_link")
                    )
                }
            }
        }
    }

    // Custom Accent Color Picker Dialog
    if (showCustomAccentDialog) {
        CustomAccentPickerDialog(
            initialHex = themeConfig.customAccentHex,
            onDismiss = { showCustomAccentDialog = false },
            onApply = { hex ->
                viewModel.setCustomAccentHex(hex)
                showCustomAccentDialog = false
            }
        )
    }

    // Export Dialog
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            shape = RoundedCornerShape(spec.dialogCornerRadius),
            title = { Text("Export Workspace JSON", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = "Copy your JSON backup below:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = exportJsonText,
                        onValueChange = {},
                        readOnly = true,
                        shape = RoundedCornerShape(10.dp),
                        textStyle = MonoTypography.tiny,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(exportJsonText))
                        Toast.makeText(context, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
                        showExportDialog = false
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Copy to Clipboard")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showExportDialog = false },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Close")
                }
            }
        )
    }

    // Import Dialog
    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            shape = RoundedCornerShape(spec.dialogCornerRadius),
            title = { Text("Import Workspace JSON", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = "Paste a valid AcademicGraph JSON backup:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = importJsonText,
                        onValueChange = { importJsonText = it },
                        shape = RoundedCornerShape(10.dp),
                        textStyle = MonoTypography.tiny,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        placeholder = { Text("{ \"subjects\": [...] }", style = MonoTypography.tiny) }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            val success = viewModel.importJson(importJsonText)
                            if (success) {
                                Toast.makeText(context, "Import successful!", Toast.LENGTH_SHORT).show()
                                showImportDialog = false
                                importJsonText = ""
                            } else {
                                Toast.makeText(context, "Failed to parse JSON", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Import")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showImportDialog = false },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Reset Confirm Dialog
    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            shape = RoundedCornerShape(spec.dialogCornerRadius),
            title = { Text("Reset Academic Database?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "This will permanently remove all subjects, chapters, test scores, and custom metrics stored locally on this device. This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllData()
                        showResetConfirm = false
                        Toast.makeText(context, "All local data wiped", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Reset Everything")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showResetConfirm = false },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ThemePreviewCard(
    mode: AppThemeMode,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalStyleSpec.current
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(spec.innerCornerRadius),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected || spec.highContrastBorders) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else if (spec.highContrastBorders) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Miniature visual canvas + card swatch
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(mode.previewCanvas)
                    .border(
                        1.dp,
                        mode.previewInk.copy(alpha = 0.14f),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(28.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(mode.previewSurface)
                            .padding(horizontal = 6.dp, vertical = 5.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.65f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(mode.previewInk.copy(alpha = 0.75f))
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.45f)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(accentColor)
                            )
                        }
                    }
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(accentColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = if (accentColor.luminance() > 0.45f) Color.Black else Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = mode.label,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = mode.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = tint
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomAccentPickerDialog(
    initialHex: String,
    onDismiss: () -> Unit,
    onApply: (String) -> Unit
) {
    val startColor = remember(initialHex) {
        parseHexColorOrNull(initialHex) ?: AccentPreset.FOREST_EMERALD.lightPrimary
    }
    val initialHsv = remember(startColor) {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(
            android.graphics.Color.rgb(
                (startColor.red * 255).toInt(),
                (startColor.green * 255).toInt(),
                (startColor.blue * 255).toInt()
            ),
            hsv
        )
        hsv
    }

    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember { mutableFloatStateOf(initialHsv[1].coerceIn(0.1f, 1f)) }
    var value by remember { mutableFloatStateOf(initialHsv[2].coerceIn(0.25f, 0.95f)) }

    val currentColor = remember(hue, saturation, value) {
        Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, value)))
    }
    var hexInput by remember { mutableStateOf(currentColor.toHexString()) }

    val quickSwatches = listOf(
        "#1B7A56", "#0D9488", "#2557A7", "#4F46E5",
        "#7C3AED", "#9D174D", "#C2522D", "#D97706",
        "#65A30D", "#0284C7", "#BE123C", "#334155"
    )

    fun syncFromColor(c: Color) {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(
            android.graphics.Color.rgb(
                (c.red * 255).toInt(),
                (c.green * 255).toInt(),
                (c.blue * 255).toInt()
            ),
            hsv
        )
        hue = hsv[0]
        saturation = hsv[1].coerceIn(0.1f, 1f)
        value = hsv[2].coerceIn(0.25f, 0.95f)
        hexInput = c.toHexString()
    }

    val spec = LocalStyleSpec.current

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(spec.dialogCornerRadius),
        title = {
            Text("Custom Accent Color", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live Preview Banner
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = currentColor,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val onAccent = if (currentColor.luminance() > 0.45f) Color(0xFF111214) else Color.White
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "LIVE ACCENT PREVIEW",
                                style = MaterialTheme.typography.labelSmall,
                                color = onAccent.copy(alpha = 0.8f)
                            )
                            Text(
                                text = currentColor.toHexString(),
                                style = MonoTypography.large,
                                color = onAccent
                            )
                        }
                        Surface(
                            color = onAccent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "92%",
                                style = MonoTypography.medium,
                                color = onAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // Quick Editorial Swatches
                OverlineLabel(text = "Quick Swatches")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickSwatches.forEach { hex ->
                        val parsed = parseHexColorOrNull(hex) ?: return@forEach
                        val isMatch = currentColor.toHexString().equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(parsed)
                                .border(
                                    width = if (isMatch) 2.5.dp else 1.dp,
                                    color = if (isMatch) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant,
                                    shape = CircleShape
                                )
                                .clickable { syncFromColor(parsed) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isMatch) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                // HSV Sliders
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OverlineLabel(text = "Hue")
                        Text("${hue.toInt()}°", style = MonoTypography.small)
                    }
                    Slider(
                        value = hue,
                        onValueChange = {
                            hue = it
                            hexInput = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, value))).toHexString()
                        },
                        valueRange = 0f..360f,
                        colors = SliderDefaults.colors(
                            thumbColor = currentColor,
                            activeTrackColor = currentColor
                        )
                    )
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OverlineLabel(text = "Saturation")
                        Text("${(saturation * 100).toInt()}%", style = MonoTypography.small)
                    }
                    Slider(
                        value = saturation,
                        onValueChange = {
                            saturation = it
                            hexInput = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, value))).toHexString()
                        },
                        valueRange = 0.1f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = currentColor,
                            activeTrackColor = currentColor
                        )
                    )
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OverlineLabel(text = "Brightness")
                        Text("${(value * 100).toInt()}%", style = MonoTypography.small)
                    }
                    Slider(
                        value = value,
                        onValueChange = {
                            value = it
                            hexInput = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, value))).toHexString()
                        },
                        valueRange = 0.25f..0.95f,
                        colors = SliderDefaults.colors(
                            thumbColor = currentColor,
                            activeTrackColor = currentColor
                        )
                    )
                }

                // Direct HEX Input
                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        hexInput = raw.uppercase().take(7)
                        parseHexColorOrNull(hexInput)?.let { parsed ->
                            val hsv = FloatArray(3)
                            android.graphics.Color.colorToHSV(
                                android.graphics.Color.rgb(
                                    (parsed.red * 255).toInt(),
                                    (parsed.green * 255).toInt(),
                                    (parsed.blue * 255).toInt()
                                ),
                                hsv
                            )
                            hue = hsv[0]
                            saturation = hsv[1].coerceIn(0.1f, 1f)
                            value = hsv[2].coerceIn(0.25f, 0.95f)
                        }
                    },
                    label = { Text("Hex Code (#RRGGBB)") },
                    textStyle = MonoTypography.medium,
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_accent_hex_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onApply(currentColor.toHexString()) },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = currentColor,
                    contentColor = if (currentColor.luminance() > 0.45f) Color(0xFF111214) else Color.White
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .testTag("apply_custom_accent_button")
            ) {
                Text("Apply Accent")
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
