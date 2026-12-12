package com.example.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AcademicTest
import com.example.data.model.CustomMetric
import com.example.data.model.DashboardWidgetConfig
import com.example.data.repository.OverallSummary
import com.example.data.repository.SubjectWithStats
import com.example.ui.AcademicViewModel
import com.example.ui.components.AccentSpine
import com.example.ui.components.ChartPoint
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.ColorHelper
import com.example.ui.components.EditorialCard
import com.example.ui.components.EditorialPillChip
import com.example.ui.components.HorizontalProgressBar
import com.example.ui.components.IconEnclosure
import com.example.ui.components.IconHelper
import com.example.ui.components.LineTrendChart
import com.example.ui.components.MetricPill
import com.example.ui.components.OverlineLabel
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AppUiStyle
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.LocalStyleSpec
import com.example.ui.theme.MonoTypography
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: AcademicViewModel,
    onNavigateToSubject: (Long) -> Unit,
    onNavigateToTests: () -> Unit,
    onNavigateToMetrics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val overallSummary by viewModel.overallSummary.collectAsState()
    val subjectsWithStats by viewModel.subjectsWithStats.collectAsState()
    val tests by viewModel.tests.collectAsState()
    val dashboardMetrics by viewModel.dashboardMetrics.collectAsState()
    val activeTab by viewModel.currentDashboardTab.collectAsState()
    val allWidgets by viewModel.allWidgets.collectAsState()

    var showCustomizeSheet by remember { mutableStateOf(false) }

    val currentTabWidgets = remember(allWidgets, activeTab) {
        allWidgets.filter { it.dashboardTab == activeTab }.sortedBy { it.sortOrder }
    }

    val spec = LocalStyleSpec.current

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("dashboard_scroll_list"),
            contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(spec.listItemSpacing)
        ) {
            // Editorial Workspace Header & View Switcher
            item {
                DashboardHeader(
                    activeTab = activeTab,
                    onTabSelected = { viewModel.setDashboardTab(it) },
                    onOpenCustomize = { showCustomizeSheet = true }
                )
            }

            if (subjectsWithStats.isEmpty() && tests.isEmpty()) {
                item {
                    EmptyWorkspaceCard(onLoadSample = { viewModel.seedSampleData() })
                }
            } else {
                items(currentTabWidgets.filter { it.isVisible }, key = { it.widgetId }) { widgetConfig ->
                    Box(modifier = Modifier.padding(horizontal = spec.screenHorizontalPadding)) {
                        when (widgetConfig.widgetId) {
                            "MAIN_OVERALL_PROGRESS" -> OverallProgressWidget(overallSummary)
                            "MAIN_SYLLABUS_COMPLETION", "STUDY_SYLLABUS_COMPLETION" -> SyllabusCompletionWidget(overallSummary)
                            "MAIN_TEST_AVERAGE", "EXAMS_TEST_AVERAGE" -> TestAverageWidget(overallSummary, tests)
                            "MAIN_RECENT_TESTS", "EXAMS_RECENT_TESTS" -> RecentTestsWidget(tests, subjectsWithStats, onNavigateToTests)
                            "MAIN_SUBJECT_COMPLETION", "STUDY_SUBJECT_COMPLETION" -> SubjectCompletionWidget(subjectsWithStats, onNavigateToSubject)
                            "EXAMS_SUBJECT_PERFORMANCE" -> SubjectPerformanceWidget(subjectsWithStats, onNavigateToSubject)
                            "MAIN_CUSTOM_METRICS", "STUDY_CUSTOM_METRICS", "PERF_CUSTOM_METRICS" -> CustomMetricsWidget(
                                metrics = dashboardMetrics,
                                onIncrement = { m, delta -> viewModel.quickIncrementMetric(m, delta) },
                                onManage = onNavigateToMetrics
                            )
                            "MAIN_WEAK_AREAS", "EXAMS_WEAK_SUBJECTS", "STUDY_WEAK_CHAPTERS" -> WeakAreasWidget(
                                overallSummary = overallSummary,
                                onSubjectClick = onNavigateToSubject
                            )
                            "PERF_TARGET_VS_CURRENT" -> TargetVsCurrentWidget(overallSummary, subjectsWithStats)
                            "PERF_PROGRESS_OVER_TIME" -> ProgressOverTimeWidget(tests)
                            else -> FallbackWidgetCard(widgetConfig.title)
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showCustomizeSheet = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("customize_dashboard_fab"),
            shape = RoundedCornerShape(spec.fabCornerRadius),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = if (spec.style == AppUiStyle.NEOBRUTALISM || spec.style == AppUiStyle.NEUMORPHISM) 0.dp else 2.dp
            )
        ) {
            Icon(Icons.Default.DashboardCustomize, contentDescription = "Customize Dashboard Widgets")
        }
    }

    if (showCustomizeSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCustomizeSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = spec.dialogCornerRadius, topEnd = spec.dialogCornerRadius)
        ) {
            WidgetCustomizerSheetContent(
                activeTab = activeTab,
                widgets = currentTabWidgets,
                onToggleVisibility = { viewModel.toggleWidgetVisibility(it) },
                onMove = { widget, moveUp -> viewModel.moveWidget(widget, moveUp, currentTabWidgets) },
                onReset = { viewModel.resetWidgetsForTab(activeTab) },
                onClose = { showCustomizeSheet = false }
            )
        }
    }
}

@Composable
fun DashboardHeader(
    activeTab: String,
    onTabSelected: (String) -> Unit,
    onOpenCustomize: () -> Unit
) {
    val spec = LocalStyleSpec.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spec.screenHorizontalPadding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                OverlineLabel(
                    text = when (spec.style) {
                        AppUiStyle.NEUMORPHISM -> "Tactile Workspace"
                        AppUiStyle.NEOBRUTALISM -> "01 / PERSONAL WORKSPACE"
                        AppUiStyle.FLAT_M3 -> "Personal Workspace"
                        AppUiStyle.LIQUID_M3 -> "Fluid Workspace"
                    },
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Your academics. Your data. Your system.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                onClick = onOpenCustomize,
                shape = RoundedCornerShape(spec.buttonCornerRadius),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (spec.highContrastBorders) 1.5.dp else 1.dp,
                    color = if (spec.highContrastBorders) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f) else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                    .testTag("dashboard_tune_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                    Icon(
                        Icons.Outlined.Tune,
                        contentDescription = "Customize Dashboard",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        val tabs = listOf(
            "MAIN" to "Overview",
            "EXAMS" to "Exams",
            "STUDY" to "Study",
            "PERFORMANCE" to "Performance"
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(tabs) { (key, label) ->
                EditorialPillChip(
                    label = label,
                    selected = activeTab == key,
                    onClick = { onTabSelected(key) },
                    modifier = Modifier.testTag("tab_$key")
                )
            }
        }
    }
}

@Composable
fun EmptyWorkspaceCard(onLoadSample: () -> Unit) {
    val spec = LocalStyleSpec.current
    EditorialCard(
        modifier = Modifier.padding(horizontal = spec.screenHorizontalPadding),
        contentPadding = PaddingValues(0.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_academic_empty_1797111181932),
            contentDescription = "AcademicGraph scholarly notebook illustration",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Column(modifier = Modifier.padding(20.dp)) {
            OverlineLabel(text = "Get Started", color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (spec.uppercaseHeaders) "WELCOME TO ACADEMICGRAPH" else "Welcome to AcademicGraph",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "A calm, local-first personal system for tracking subjects, syllabus chapters, exam results, and custom study metrics.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onLoadSample,
                shape = RoundedCornerShape(spec.buttonCornerRadius),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("load_sample_data_button")
            ) {
                Text(
                    text = if (spec.uppercaseHeaders) "LOAD SAMPLE WORKSPACE" else "Load Sample Academic Workspace",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun OverallProgressWidget(summary: OverallSummary) {
    val spec = LocalStyleSpec.current
    val dividerColor = if (spec.highContrastBorders) {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    EditorialCard {
        when (spec.style) {
            AppUiStyle.NEUMORPHISM -> {
                // Soft extruded centered ring hero on matte surface
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OverlineLabel(
                        text = "Overall Academic Progress",
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    CircularProgressRing(
                        progress = summary.overallCompletionPercentage,
                        size = 104.dp,
                        progressColor = MaterialTheme.colorScheme.primary,
                        centerText = "${summary.overallCompletionPercentage.roundToInt()}%",
                        subText = "${summary.completedChapters}/${summary.totalChapters} ch"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "${summary.totalSubjects} subjects • ${summary.totalTests} tests recorded",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AppUiStyle.NEOBRUTALISM -> {
                // Bold high-contrast Neobrutalist hero block
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        OverlineLabel(
                            text = "01 / OVERALL PROGRESS",
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${summary.overallCompletionPercentage.roundToInt()}",
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "%",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 6.dp, start = 2.dp)
                            )
                        }
                        Text(
                            text = "${summary.totalSubjects} SUBJECTS • ${summary.totalTests} EXAMS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    CircularProgressRing(
                        progress = summary.overallCompletionPercentage,
                        size = 76.dp,
                        progressColor = MaterialTheme.colorScheme.primary,
                        centerText = "${summary.completedChapters}/${summary.totalChapters}"
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalProgressBar(
                    progress = summary.overallCompletionPercentage,
                    barColor = MaterialTheme.colorScheme.primary
                )
            }

            AppUiStyle.FLAT_M3, AppUiStyle.LIQUID_M3 -> {
                // Clean Material 3 & Liquid Glass balanced hero summary
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        OverlineLabel(
                            text = "Overall Academic Progress",
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${summary.overallCompletionPercentage.roundToInt()}",
                                style = MonoTypography.hero,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "%",
                                style = MonoTypography.large,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 5.dp, start = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${summary.totalSubjects} subjects • ${summary.totalTests} tests recorded",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    CircularProgressRing(
                        progress = summary.overallCompletionPercentage,
                        size = 80.dp,
                        progressColor = MaterialTheme.colorScheme.primary,
                        centerText = "${summary.completedChapters}/${summary.totalChapters}"
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                HorizontalProgressBar(
                    progress = summary.overallCompletionPercentage,
                    barColor = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(
            thickness = if (spec.highContrastBorders) 2.dp else 1.dp,
            color = dividerColor
        )
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatColumn(
                label = "Target",
                value = "${summary.overallTargetPercentage.roundToInt()}%",
                modifier = Modifier.weight(1f)
            )
            VerticalDivider(
                modifier = Modifier.height(28.dp),
                thickness = if (spec.highContrastBorders) 1.5.dp else 1.dp,
                color = dividerColor
            )
            StatColumn(
                label = "Test Avg",
                value = "${summary.overallTestAverage.roundToInt()}%",
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            )
            VerticalDivider(
                modifier = Modifier.height(28.dp),
                thickness = if (spec.highContrastBorders) 1.5.dp else 1.dp,
                color = dividerColor
            )
            StatColumn(
                label = "Chapters",
                value = "${summary.completedChapters}/${summary.totalChapters}",
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            )
        }
    }
}

@Composable
fun StatColumn(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MonoTypography.medium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun SyllabusCompletionWidget(summary: OverallSummary) {
    val semantic = LocalSemanticColors.current
    EditorialCard(contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Syllabus Completion",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${summary.completedChapters} of ${summary.totalChapters} chapters completed",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            MetricPill(
                text = "${summary.overallCompletionPercentage.roundToInt()}%",
                containerColor = semantic.successContainer,
                contentColor = semantic.success
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalProgressBar(
            progress = summary.overallCompletionPercentage,
            height = 6.dp,
            barColor = semantic.success
        )
    }
}

@Composable
fun TestAverageWidget(summary: OverallSummary, tests: List<AcademicTest>) {
    val semantic = LocalSemanticColors.current
    val isStrong = summary.overallTestAverage >= 80f
    EditorialCard(contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                OverlineLabel(text = "Exam Benchmark")
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Test Average",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Across ${tests.size} recorded assessments",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val spec = LocalStyleSpec.current
            Surface(
                color = if (isStrong) semantic.successContainer else MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(spec.pillCornerRadius),
                border = if (spec.highContrastBorders) BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)) else null
            ) {
                Text(
                    text = "${summary.overallTestAverage.roundToInt()}%",
                    style = MonoTypography.large,
                    color = if (isStrong) semantic.success else MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun RecentTestsWidget(
    tests: List<AcademicTest>,
    subjects: List<SubjectWithStats>,
    onNavigateToTests: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    val subjectMap = remember(subjects) { subjects.associate { it.subject.id to it.subject } }

    EditorialCard(contentPadding = PaddingValues(18.dp)) {
        SectionHeader(
            title = "Recent Performance",
            actionLabel = "View All",
            onActionClick = onNavigateToTests
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (tests.isEmpty()) {
            Text(
                text = "No tests recorded yet. Log your first exam in the Tests tab.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            val recent = tests.take(3)
            recent.forEachIndexed { idx, test ->
                val subject = subjectMap[test.subjectId]
                val subColor = ColorHelper.parseColor(subject?.colorHex ?: "#3B82F6")

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        AccentSpine(color = subColor, height = 28.dp, width = 3.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = test.name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${subject?.name ?: "Subject"}  •  ${test.marksObtained.roundToInt()}/${test.maximumMarks.roundToInt()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    val (pillBg, pillFg) = when {
                        test.percentage >= 85f -> semantic.successContainer to semantic.success
                        test.percentage >= 70f -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                        else -> semantic.dangerContainer to semantic.danger
                    }
                    MetricPill(
                        text = "${test.percentage.roundToInt()}%",
                        containerColor = pillBg,
                        contentColor = pillFg
                    )
                }
                if (idx < recent.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}

@Composable
fun SubjectCompletionWidget(
    subjects: List<SubjectWithStats>,
    onNavigateToSubject: (Long) -> Unit
) {
    EditorialCard(contentPadding = PaddingValues(18.dp)) {
        SectionHeader(title = "Subjects", overline = "Syllabus")
        Spacer(modifier = Modifier.height(10.dp))

        subjects.forEachIndexed { idx, item ->
            val subColor = ColorHelper.parseColor(item.subject.colorHex)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onNavigateToSubject(item.subject.id) }
                    .padding(vertical = 8.dp)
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
                            icon = IconHelper.getIcon(item.subject.iconName),
                            tint = subColor,
                            size = 30.dp,
                            iconSize = 16.dp,
                            cornerRadius = 8.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = item.subject.name,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "${item.completionPercentage.roundToInt()}%",
                        style = MonoTypography.medium,
                        color = subColor
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalProgressBar(
                    progress = item.completionPercentage,
                    height = 5.dp,
                    barColor = subColor
                )
            }
            if (idx < subjects.lastIndex) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
fun SubjectPerformanceWidget(
    subjects: List<SubjectWithStats>,
    onNavigateToSubject: (Long) -> Unit
) {
    EditorialCard(contentPadding = PaddingValues(18.dp)) {
        SectionHeader(title = "Subject-Wise Test Scores")
        Spacer(modifier = Modifier.height(10.dp))

        subjects.forEachIndexed { idx, item ->
            val subColor = ColorHelper.parseColor(item.subject.colorHex)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onNavigateToSubject(item.subject.id) }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    AccentSpine(color = subColor, height = 26.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = item.subject.name,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = "${item.testCount} tests • Target ${item.subject.targetPercentage.roundToInt()}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = if (item.testCount > 0) "${item.testAveragePercentage.roundToInt()}%" else "—",
                    style = MonoTypography.medium.copy(fontWeight = FontWeight.Bold),
                    color = if (item.testCount > 0) subColor else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (idx < subjects.lastIndex) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
fun CustomMetricsWidget(
    metrics: List<CustomMetric>,
    onIncrement: (CustomMetric, Float) -> Unit,
    onManage: () -> Unit
) {
    EditorialCard(contentPadding = PaddingValues(18.dp)) {
        SectionHeader(
            title = "Custom Metrics",
            actionLabel = "Manage",
            onActionClick = onManage
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (metrics.isEmpty()) {
            Text(
                text = "No metrics pinned yet. Create Study Hours, Questions Solved, or any custom counter.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            val spec = LocalStyleSpec.current
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                metrics.forEach { metric ->
                    val progress = if (metric.targetValue > 0) (metric.currentValue / metric.targetValue) * 100f else 0f
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(spec.innerCornerRadius),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            width = if (spec.highContrastBorders) 1.dp else 1.dp,
                            color = if (spec.highContrastBorders) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        IconHelper.getIcon(metric.iconName),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = metric.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${metric.currentValue.roundToInt()} / ${metric.targetValue.roundToInt()} ${metric.unit}".trim(),
                                            style = MonoTypography.small,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        onClick = { onIncrement(metric, -1f) },
                                        shape = RoundedCornerShape(spec.buttonCornerRadius),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.Remove,
                                                contentDescription = "Decrease ${metric.name}",
                                                modifier = Modifier.size(16.dp),
                                                tint = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = { onIncrement(metric, 1f) },
                                        shape = RoundedCornerShape(spec.buttonCornerRadius),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.Add,
                                                contentDescription = "Increase ${metric.name}",
                                                modifier = Modifier.size(16.dp),
                                                tint = MaterialTheme.colorScheme.onPrimary
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalProgressBar(
                                progress = progress,
                                barColor = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeakAreasWidget(
    overallSummary: OverallSummary,
    onSubjectClick: (Long) -> Unit
) {
    if (overallSummary.weakSubjects.isEmpty() && overallSummary.weakChapters.isEmpty()) {
        return
    }
    val semantic = LocalSemanticColors.current

    EditorialCard(
        borderColor = semantic.danger.copy(alpha = 0.35f),
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = semantic.danger,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Focus & Revisions Needed",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        overallSummary.weakSubjects.take(2).forEach { sub ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSubjectClick(sub.subject.id) }
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = sub.subject.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    text = if (sub.testCount > 0) "Avg ${sub.testAveragePercentage.roundToInt()}%" else "${sub.completionPercentage.roundToInt()}% done",
                    containerColor = semantic.dangerContainer,
                    contentColor = semantic.danger
                )
            }
        }

        if (overallSummary.weakSubjects.isNotEmpty() && overallSummary.weakChapters.isNotEmpty()) {
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 6.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }

        overallSummary.weakChapters.take(3).forEach { (chapter, subName) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSubjectClick(chapter.subjectId) }
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chapter.name,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                MetricPill(
                    text = chapter.status,
                    containerColor = semantic.warningContainer,
                    contentColor = semantic.warning,
                    monospace = false
                )
            }
        }
    }
}

@Composable
fun TargetVsCurrentWidget(
    overallSummary: OverallSummary,
    subjects: List<SubjectWithStats>
) {
    val semantic = LocalSemanticColors.current
    EditorialCard(contentPadding = PaddingValues(18.dp)) {
        SectionHeader(title = "Target vs Current", overline = "Benchmark Gap")
        Spacer(modifier = Modifier.height(10.dp))

        subjects.forEachIndexed { idx, s ->
            val current = if (s.testCount > 0) s.testAveragePercentage else s.completionPercentage
            val target = s.subject.targetPercentage
            val diff = current - target

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.subject.name,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = "Current ${current.roundToInt()}%  •  Target ${target.roundToInt()}%",
                        style = MonoTypography.small,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                MetricPill(
                    text = if (diff >= 0) "+${diff.roundToInt()}%" else "${diff.roundToInt()}%",
                    containerColor = if (diff >= 0) semantic.successContainer else semantic.dangerContainer,
                    contentColor = if (diff >= 0) semantic.success else semantic.danger
                )
            }
            if (idx < subjects.lastIndex) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
fun ProgressOverTimeWidget(tests: List<AcademicTest>) {
    EditorialCard(contentPadding = PaddingValues(18.dp)) {
        SectionHeader(title = "Score Trend Over Time", overline = "Trajectory")
        Spacer(modifier = Modifier.height(12.dp))

        val sortedTests = tests.sortedBy { it.dateEpoch }
        val points = sortedTests.takeLast(7).map {
            val dateFormat = SimpleDateFormat("MMM d", Locale.getDefault())
            ChartPoint(
                label = dateFormat.format(Date(it.dateEpoch)),
                value = it.percentage
            )
        }

        LineTrendChart(
            points = points,
            targetValue = 90f,
            height = 156.dp
        )
    }
}

@Composable
fun FallbackWidgetCard(title: String) {
    EditorialCard(contentPadding = PaddingValues(16.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall
        )
    }
}

@Composable
fun WidgetCustomizerSheetContent(
    activeTab: String,
    widgets: List<DashboardWidgetConfig>,
    onToggleVisibility: (DashboardWidgetConfig) -> Unit,
    onMove: (DashboardWidgetConfig, Boolean) -> Unit,
    onReset: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                OverlineLabel(text = "$activeTab View", color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Customize Widgets",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Toggle cards and adjust order",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = onReset,
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reset Defaults", style = MaterialTheme.typography.labelSmall)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
        ) {
            items(widgets) { widget ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Switch(
                            checked = widget.isVisible,
                            onCheckedChange = { onToggleVisibility(widget) },
                            modifier = Modifier.testTag("toggle_${widget.widgetId}")
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = widget.title,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = if (widget.isVisible) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row {
                        IconButton(
                            onClick = { onMove(widget, true) },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Move Up")
                        }
                        IconButton(
                            onClick = { onMove(widget, false) },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Move Down")
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onClose,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
        ) {
            Text("Done", style = MaterialTheme.typography.labelLarge)
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}
