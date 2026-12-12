package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AcademicDatabase
import com.example.data.model.AcademicTest
import com.example.data.model.Chapter
import com.example.data.model.CustomFieldDef
import com.example.data.model.CustomMetric
import com.example.data.model.DashboardWidgetConfig
import com.example.data.model.Subject
import com.example.data.repository.AcademicRepository
import com.example.data.repository.OverallSummary
import com.example.data.repository.SubjectWithStats
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.AppUiStyle
import com.example.ui.theme.ThemeConfig
import com.example.ui.theme.ThemePreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AcademicViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: AcademicRepository
    private val themePrefs = ThemePreferencesManager(application)

    private val _themeConfig = MutableStateFlow(themePrefs.load())
    val themeConfig: StateFlow<ThemeConfig> = _themeConfig.asStateFlow()

    fun setUiStyle(style: AppUiStyle) {
        themePrefs.saveUiStyle(style)
        _themeConfig.value = _themeConfig.value.copy(uiStyle = style)
    }

    fun setThemeMode(mode: AppThemeMode) {
        themePrefs.saveThemeMode(mode)
        _themeConfig.value = _themeConfig.value.copy(themeMode = mode)
    }

    fun setAccentPreset(preset: AccentPreset) {
        themePrefs.saveAccentPreset(preset)
        _themeConfig.value = _themeConfig.value.copy(accentPreset = preset)
    }

    fun setCustomAccentHex(hex: String) {
        themePrefs.saveCustomAccentHex(hex)
        _themeConfig.value = _themeConfig.value.copy(
            accentPreset = AccentPreset.CUSTOM,
            customAccentHex = hex
        )
    }

    init {
        val db = AcademicDatabase.getInstance(application)
        repository = AcademicRepository(db)
        viewModelScope.launch {
            repository.initializeDefaultWidgetsIfEmpty()
        }
    }

    // --- State Flows ---
    val subjects: StateFlow<List<Subject>> = repository.allSubjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val subjectsWithStats: StateFlow<List<SubjectWithStats>> = repository.subjectsWithStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chapters: StateFlow<List<Chapter>> = repository.allChapters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tests: StateFlow<List<AcademicTest>> = repository.allTests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val metrics: StateFlow<List<CustomMetric>> = repository.allMetrics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardMetrics: StateFlow<List<CustomMetric>> = repository.dashboardMetrics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val overallSummary: StateFlow<OverallSummary> = repository.overallSummary
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            OverallSummary(0f, 0f, 90f, 0, 0, 0, 0, emptyList(), emptyList())
        )

    val fieldDefs: StateFlow<List<CustomFieldDef>> = repository.allFieldDefs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Dashboard Tab
    private val _currentDashboardTab = MutableStateFlow("MAIN")
    val currentDashboardTab: StateFlow<String> = _currentDashboardTab.asStateFlow()

    fun setDashboardTab(tab: String) {
        _currentDashboardTab.value = tab
    }

    val allWidgets: StateFlow<List<DashboardWidgetConfig>> = repository.getAllWidgets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search Query State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // --- Subject Operations ---
    fun addSubject(subject: Subject) {
        viewModelScope.launch {
            repository.addSubject(subject)
        }
    }

    fun updateSubject(subject: Subject) {
        viewModelScope.launch {
            repository.updateSubject(subject)
        }
    }

    fun deleteSubject(subject: Subject) {
        viewModelScope.launch {
            repository.deleteSubject(subject)
        }
    }

    // --- Chapter Operations ---
    fun addChapter(chapter: Chapter) {
        viewModelScope.launch {
            repository.addChapter(chapter)
        }
    }

    fun updateChapter(chapter: Chapter) {
        viewModelScope.launch {
            repository.updateChapter(chapter)
        }
    }

    fun deleteChapter(chapter: Chapter) {
        viewModelScope.launch {
            repository.deleteChapter(chapter)
        }
    }

    fun quickIncrementRevision(chapter: Chapter) {
        viewModelScope.launch {
            repository.updateChapter(
                chapter.copy(
                    revisionCount = chapter.revisionCount + 1,
                    lastStudiedEpoch = System.currentTimeMillis()
                )
            )
        }
    }

    fun quickUpdateChapterStatus(chapter: Chapter, newStatus: String) {
        viewModelScope.launch {
            val completion = if (newStatus == "Completed") 100f else if (chapter.completionPercentage >= 100f) 50f else chapter.completionPercentage
            repository.updateChapter(
                chapter.copy(
                    status = newStatus,
                    completionPercentage = completion,
                    lastStudiedEpoch = System.currentTimeMillis()
                )
            )
        }
    }

    // --- Test Operations ---
    fun addTest(test: AcademicTest) {
        viewModelScope.launch {
            repository.addTest(test)
        }
    }

    fun updateTest(test: AcademicTest) {
        viewModelScope.launch {
            repository.updateTest(test)
        }
    }

    fun deleteTest(test: AcademicTest) {
        viewModelScope.launch {
            repository.deleteTest(test)
        }
    }

    // --- Custom Metric Operations ---
    fun addMetric(metric: CustomMetric) {
        viewModelScope.launch {
            repository.addMetric(metric)
        }
    }

    fun updateMetric(metric: CustomMetric) {
        viewModelScope.launch {
            repository.updateMetric(metric)
        }
    }

    fun deleteMetric(metric: CustomMetric) {
        viewModelScope.launch {
            repository.deleteMetric(metric)
        }
    }

    fun quickIncrementMetric(metric: CustomMetric, delta: Float) {
        viewModelScope.launch {
            val newVal = (metric.currentValue + delta).coerceAtLeast(metric.minValue)
            repository.updateMetric(metric.copy(currentValue = newVal))
        }
    }

    // --- Dashboard Widget Config Operations ---
    fun toggleWidgetVisibility(widget: DashboardWidgetConfig) {
        viewModelScope.launch {
            repository.updateWidget(widget.copy(isVisible = !widget.isVisible, updatedAt = System.currentTimeMillis()))
        }
    }

    fun moveWidget(widget: DashboardWidgetConfig, moveUp: Boolean, currentList: List<DashboardWidgetConfig>) {
        viewModelScope.launch {
            val index = currentList.indexOfFirst { it.widgetId == widget.widgetId }
            if (index == -1) return@launch
            val targetIndex = if (moveUp) index - 1 else index + 1
            if (targetIndex in currentList.indices) {
                val targetWidget = currentList[targetIndex]
                val now = System.currentTimeMillis()
                repository.updateWidget(widget.copy(sortOrder = targetWidget.sortOrder, updatedAt = now))
                repository.updateWidget(targetWidget.copy(sortOrder = widget.sortOrder, updatedAt = now))
            }
        }
    }

    fun resetWidgetsForTab(tab: String) {
        viewModelScope.launch {
            repository.resetWidgetsForTab(tab)
        }
    }

    // --- Custom Fields Operations ---
    fun addFieldDef(def: CustomFieldDef) {
        viewModelScope.launch { repository.addFieldDef(def) }
    }

    fun deleteFieldDef(def: CustomFieldDef) {
        viewModelScope.launch { repository.deleteFieldDef(def) }
    }

    // --- Backup & Sample Data ---
    fun seedSampleData() {
        viewModelScope.launch {
            repository.populateSampleWorkspace()
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            repository.initializeDefaultWidgetsIfEmpty()
        }
    }

    suspend fun exportJson(): String {
        return repository.exportDataAsJson(
            subjects = subjects.value,
            chapters = chapters.value,
            tests = tests.value,
            metrics = metrics.value
        )
    }

    suspend fun importJson(jsonStr: String): Boolean {
        return repository.importDataFromJson(jsonStr)
    }
}
