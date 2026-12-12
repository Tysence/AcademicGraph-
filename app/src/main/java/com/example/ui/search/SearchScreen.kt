package com.example.ui.search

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.AcademicViewModel
import com.example.ui.components.EditorialCard
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.IconEnclosure
import com.example.ui.components.MetricPill
import com.example.ui.components.OverlineLabel
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.LocalStyleSpec
import kotlin.math.roundToInt

sealed class SearchResultItem {
    data class SubjectItem(val id: Long, val name: String, val notes: String) : SearchResultItem()
    data class ChapterItem(val id: Long, val subjectId: Long, val name: String, val status: String, val notes: String) : SearchResultItem()
    data class TestItem(val id: Long, val name: String, val percentage: Float, val chapterOrTopic: String) : SearchResultItem()
    data class MetricItem(val id: Long, val name: String, val current: Float, val target: Float, val unit: String) : SearchResultItem()
}

@Composable
fun SearchScreen(
    viewModel: AcademicViewModel,
    onNavigateToSubject: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalSemanticColors.current
    val query by viewModel.searchQuery.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val chapters by viewModel.chapters.collectAsState()
    val tests by viewModel.tests.collectAsState()
    val metrics by viewModel.metrics.collectAsState()

    val searchResults = remember(query, subjects, chapters, tests, metrics) {
        if (query.isBlank()) {
            emptyList()
        } else {
            val q = query.trim().lowercase()
            val list = mutableListOf<SearchResultItem>()

            subjects.filter { it.name.lowercase().contains(q) || it.notes.lowercase().contains(q) }
                .forEach { list.add(SearchResultItem.SubjectItem(it.id, it.name, it.notes)) }

            chapters.filter { it.name.lowercase().contains(q) || it.status.lowercase().contains(q) || it.notes.lowercase().contains(q) }
                .forEach { list.add(SearchResultItem.ChapterItem(it.id, it.subjectId, it.name, it.status, it.notes)) }

            tests.filter { it.name.lowercase().contains(q) || it.chapterOrTopic.lowercase().contains(q) || it.mistakesAnalysis.lowercase().contains(q) }
                .forEach { list.add(SearchResultItem.TestItem(it.id, it.name, it.percentage, it.chapterOrTopic)) }

            metrics.filter { it.name.lowercase().contains(q) || it.unit.lowercase().contains(q) }
                .forEach { list.add(SearchResultItem.MetricItem(it.id, it.name, it.currentValue, it.targetValue, it.unit)) }

            list
        }
    }

    val spec = LocalStyleSpec.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = spec.screenHorizontalPadding, vertical = 12.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { viewModel.setSearchQuery(it) },
            placeholder = {
                Text(
                    "Search subjects, chapters, exams, metrics...",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            leadingIcon = {
                Icon(
                    Icons.Outlined.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = {
                if (query.isNotBlank()) {
                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("global_search_input"),
            shape = RoundedCornerShape(spec.innerCornerRadius),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedBorderColor = if (spec.highContrastBorders) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (query.isBlank()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                EditorialEmptyState(
                    icon = Icons.Outlined.Search,
                    title = "Search your workspace",
                    description = "Instantly filter across ${subjects.size} subjects, ${chapters.size} chapters, ${tests.size} exams, and ${metrics.size} custom metrics."
                )
            }
        } else if (searchResults.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                EditorialEmptyState(
                    icon = Icons.Outlined.SearchOff,
                    title = "No matches found",
                    description = "No subjects, chapters, tests, or metrics matched \"$query\"."
                )
            }
        } else {
            OverlineLabel(
                text = "${searchResults.size} ${if (searchResults.size == 1) "Result" else "Results"}",
                modifier = Modifier.padding(bottom = 8.dp)
            )
            LazyColumn(
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(spec.listItemSpacing)
            ) {
                items(searchResults) { result ->
                    when (result) {
                        is SearchResultItem.SubjectItem -> {
                            EditorialCard(
                                onClick = { onNavigateToSubject(result.id) },
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconEnclosure(
                                        icon = Icons.Outlined.Book,
                                        tint = MaterialTheme.colorScheme.primary,
                                        size = 38.dp,
                                        iconSize = 19.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        OverlineLabel(text = "Subject", color = MaterialTheme.colorScheme.primary)
                                        Text(
                                            text = result.name,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (result.notes.isNotBlank()) {
                                            Text(
                                                text = result.notes,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        is SearchResultItem.ChapterItem -> {
                            EditorialCard(
                                onClick = { onNavigateToSubject(result.subjectId) },
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        IconEnclosure(
                                            icon = Icons.Outlined.MenuBook,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            size = 38.dp,
                                            iconSize = 19.dp
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            OverlineLabel(text = "Chapter", color = MaterialTheme.colorScheme.secondary)
                                            Text(
                                                text = result.name,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    MetricPill(
                                        text = result.status,
                                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        monospace = false
                                    )
                                }
                            }
                        }
                        is SearchResultItem.TestItem -> {
                            EditorialCard(contentPadding = PaddingValues(14.dp)) {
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
                                            icon = Icons.Outlined.Quiz,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            size = 38.dp,
                                            iconSize = 19.dp
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            OverlineLabel(text = "Test", color = MaterialTheme.colorScheme.tertiary)
                                            Text(
                                                text = result.name,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (result.chapterOrTopic.isNotBlank()) {
                                                Text(
                                                    text = result.chapterOrTopic,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    val (bg, fg) = if (result.percentage >= 85f) {
                                        semantic.successContainer to semantic.success
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                                    }
                                    MetricPill(
                                        text = "${result.percentage.roundToInt()}%",
                                        containerColor = bg,
                                        contentColor = fg
                                    )
                                }
                            }
                        }
                        is SearchResultItem.MetricItem -> {
                            EditorialCard(contentPadding = PaddingValues(14.dp)) {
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
                                            icon = Icons.Outlined.Insights,
                                            tint = MaterialTheme.colorScheme.primary,
                                            size = 38.dp,
                                            iconSize = 19.dp
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            OverlineLabel(text = "Metric", color = MaterialTheme.colorScheme.primary)
                                            Text(
                                                text = result.name,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    MetricPill(
                                        text = "${result.current.roundToInt()}/${result.target.roundToInt()} ${result.unit}".trim(),
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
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
