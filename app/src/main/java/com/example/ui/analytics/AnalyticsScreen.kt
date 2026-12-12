package com.example.ui.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.ui.AcademicViewModel
import com.example.ui.components.ChartPoint
import com.example.ui.components.ColorHelper
import com.example.ui.components.EditorialCard
import com.example.ui.components.EditorialPillChip
import com.example.ui.components.HorizontalProgressBar
import com.example.ui.components.LineTrendChart
import com.example.ui.components.MetricPill
import com.example.ui.components.OverlineLabel
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.LocalStyleSpec
import com.example.ui.theme.MonoTypography
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun AnalyticsScreen(
    viewModel: AcademicViewModel,
    modifier: Modifier = Modifier
) {
    val semantic = LocalSemanticColors.current
    val subjectsWithStats by viewModel.subjectsWithStats.collectAsState()
    val tests by viewModel.tests.collectAsState()
    val chapters by viewModel.chapters.collectAsState()

    var selectedSubjectFilter by remember { mutableStateOf<Long?>(null) }

    val filteredTests = remember(tests, selectedSubjectFilter) {
        if (selectedSubjectFilter == null) tests.sortedBy { it.dateEpoch }
        else tests.filter { it.subjectId == selectedSubjectFilter }.sortedBy { it.dateEpoch }
    }

    val trendPoints = remember(filteredTests) {
        val format = SimpleDateFormat("MMM d", Locale.getDefault())
        filteredTests.takeLast(10).map {
            ChartPoint(label = format.format(Date(it.dateEpoch)), value = it.percentage)
        }
    }

    val spec = LocalStyleSpec.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("analytics_scroll_list"),
        contentPadding = PaddingValues(
            start = spec.screenHorizontalPadding,
            end = spec.screenHorizontalPadding,
            top = 14.dp,
            bottom = 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(spec.listItemSpacing)
    ) {
        // Editorial Intro & Subject Filter
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column {
                    OverlineLabel(text = "Diagnostic Insights", color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Performance trajectories, syllabus balance, and mastery distribution.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        EditorialPillChip(
                            label = "All Subjects",
                            selected = selectedSubjectFilter == null,
                            onClick = { selectedSubjectFilter = null }
                        )
                    }
                    items(subjectsWithStats) { s ->
                        EditorialPillChip(
                            label = s.subject.name,
                            selected = selectedSubjectFilter == s.subject.id,
                            onClick = { selectedSubjectFilter = s.subject.id }
                        )
                    }
                }
            }
        }

        // 1. Score Trend Over Time Chart
        item {
            EditorialCard(contentPadding = PaddingValues(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        OverlineLabel(text = "Trajectory")
                        Text(
                            text = "Score Trend Over Time",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    MetricPill(
                        text = "90% Goal",
                        containerColor = semantic.successContainer,
                        contentColor = semantic.success
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                LineTrendChart(
                    points = trendPoints,
                    targetValue = 90f,
                    height = 176.dp
                )
            }
        }

        // 2. Subject Completion vs Exam Average Comparison
        item {
            EditorialCard(contentPadding = PaddingValues(18.dp)) {
                SectionHeader(
                    title = "Syllabus vs Exam Performance",
                    overline = "Subject Matrix"
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (subjectsWithStats.isEmpty()) {
                    Text(
                        text = "Add subjects to compare syllabus completion against exam scores.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    subjectsWithStats.forEachIndexed { idx, subItem ->
                        val subColor = ColorHelper.parseColor(subItem.subject.colorHex)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = subItem.subject.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Syl ${subItem.completionPercentage.roundToInt()}%  •  Exam ${if (subItem.testCount > 0) "${subItem.testAveragePercentage.roundToInt()}%" else "—"}",
                                    style = MonoTypography.small,
                                    color = subColor
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            HorizontalProgressBar(
                                progress = subItem.completionPercentage,
                                height = 5.dp,
                                barColor = subColor
                            )
                            if (subItem.testCount > 0) {
                                Spacer(modifier = Modifier.height(4.dp))
                                HorizontalProgressBar(
                                    progress = subItem.testAveragePercentage,
                                    height = 4.dp,
                                    barColor = subColor.copy(alpha = 0.45f)
                                )
                            }
                        }
                        if (idx < subjectsWithStats.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }

        // 3. Chapter Confidence Distribution (with stacked visual bar)
        item {
            val lowConfidence = chapters.count { it.confidence in 1..2 }
            val midConfidence = chapters.count { it.confidence == 3 }
            val highConfidence = chapters.count { it.confidence in 4..5 }
            val total = chapters.size.coerceAtLeast(1)

            EditorialCard(contentPadding = PaddingValues(18.dp)) {
                SectionHeader(
                    title = "Chapter Confidence Distribution",
                    overline = "Self-Assessment"
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Segmented stacked bar
                if (chapters.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (spec.sharpProgressEnds) 10.dp else 8.dp)
                            .clip(RoundedCornerShape(if (spec.sharpProgressEnds) 0.dp else 5.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (highConfidence > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(highConfidence.toFloat())
                                    .fillMaxSize()
                                    .background(semantic.success)
                            )
                        }
                        if (midConfidence > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(midConfidence.toFloat())
                                    .fillMaxSize()
                                    .background(semantic.warning)
                            )
                        }
                        if (lowConfidence > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(lowConfidence.toFloat())
                                    .fillMaxSize()
                                    .background(semantic.danger)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                ConfidenceDistributionRow("High Confidence (4–5 ★)", highConfidence, total, semantic.success)
                Spacer(modifier = Modifier.height(10.dp))
                ConfidenceDistributionRow("Moderate (3 ★)", midConfidence, total, semantic.warning)
                Spacer(modifier = Modifier.height(10.dp))
                ConfidenceDistributionRow("Needs Attention (1–2 ★)", lowConfidence, total, semantic.danger)
            }
        }

        // 4. Revision Leaderboard
        item {
            val mostRevised = chapters.sortedByDescending { it.revisionCount }.take(5)
            EditorialCard(contentPadding = PaddingValues(18.dp)) {
                SectionHeader(
                    title = "Revision Tracker",
                    overline = "Most Reviewed"
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (mostRevised.isEmpty()) {
                    Text(
                        text = "No chapters recorded yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    mostRevised.forEachIndexed { idx, ch ->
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
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    shape = RoundedCornerShape(spec.pillCornerRadius),
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = String.format("%02d", idx + 1),
                                            style = MonoTypography.tiny,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = ch.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            MetricPill(
                                text = "${ch.revisionCount} rev",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        if (idx < mostRevised.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConfidenceDistributionRow(label: String, count: Int, total: Int, color: Color) {
    val pct = (count.toFloat() / total.toFloat()) * 100f
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$count ch  (${pct.roundToInt()}%)",
                style = MonoTypography.small,
                color = color
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        HorizontalProgressBar(
            progress = pct,
            height = 5.dp,
            barColor = color
        )
    }
}
