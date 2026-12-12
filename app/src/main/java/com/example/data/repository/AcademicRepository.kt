package com.example.data.repository

import com.example.data.db.AcademicDatabase
import com.example.data.model.AcademicTest
import com.example.data.model.Chapter
import com.example.data.model.CustomFieldDef
import com.example.data.model.CustomMetric
import com.example.data.model.DashboardWidgetConfig
import com.example.data.model.JsonUtils
import com.example.data.model.Subject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import org.json.JSONArray
import org.json.JSONObject

data class SubjectWithStats(
    val subject: Subject,
    val totalChapters: Int,
    val completedChapters: Int,
    val completionPercentage: Float,
    val testCount: Int,
    val testAveragePercentage: Float,
    val bestScore: Float,
    val lowestScore: Float
)

data class OverallSummary(
    val overallCompletionPercentage: Float,
    val overallTestAverage: Float,
    val overallTargetPercentage: Float,
    val totalSubjects: Int,
    val totalChapters: Int,
    val completedChapters: Int,
    val totalTests: Int,
    val weakSubjects: List<SubjectWithStats>,
    val weakChapters: List<Pair<Chapter, String>> // Chapter + Subject Name
)

class AcademicRepository(private val database: AcademicDatabase) {
    private val subjectDao = database.subjectDao()
    private val chapterDao = database.chapterDao()
    private val testDao = database.academicTestDao()
    private val metricDao = database.customMetricDao()
    private val widgetDao = database.dashboardWidgetDao()
    private val fieldDefDao = database.customFieldDefDao()

    // --- Flows ---
    val allSubjects: Flow<List<Subject>> = subjectDao.getAllSubjects()
    val allChapters: Flow<List<Chapter>> = chapterDao.getAllChapters()
    val allTests: Flow<List<AcademicTest>> = testDao.getAllTests()
    val allMetrics: Flow<List<CustomMetric>> = metricDao.getAllMetrics()
    val dashboardMetrics: Flow<List<CustomMetric>> = metricDao.getDashboardMetrics()
    val allFieldDefs: Flow<List<CustomFieldDef>> = fieldDefDao.getAllFieldDefs()

    fun getChaptersForSubject(subjectId: Long): Flow<List<Chapter>> = chapterDao.getChaptersForSubject(subjectId)
    fun getTestsForSubject(subjectId: Long): Flow<List<AcademicTest>> = testDao.getTestsForSubject(subjectId)
    fun getWidgetsForTab(tab: String): Flow<List<DashboardWidgetConfig>> = widgetDao.getWidgetsForTab(tab)
    fun getAllWidgets(): Flow<List<DashboardWidgetConfig>> = widgetDao.getAllWidgets()

    // --- Computed Subject Stats ---
    val subjectsWithStats: Flow<List<SubjectWithStats>> = combine(allSubjects, allChapters, allTests) { subjects, chapters, tests ->
        subjects.map { subject ->
            val subChapters = chapters.filter { it.subjectId == subject.id }
            val totalChapters = subChapters.size
            val completedChapters = subChapters.count { it.status.equals("Completed", ignoreCase = true) || it.completionPercentage >= 100f }
            val completionPercentage = if (totalChapters > 0) {
                (completedChapters.toFloat() / totalChapters.toFloat()) * 100f
            } else 0f

            val subTests = tests.filter { it.subjectId == subject.id }
            val testCount = subTests.size
            val testAverage = if (testCount > 0) {
                subTests.map { it.percentage }.average().toFloat()
            } else 0f
            val bestScore = if (testCount > 0) subTests.maxOf { it.percentage } else 0f
            val lowestScore = if (testCount > 0) subTests.minOf { it.percentage } else 0f

            SubjectWithStats(
                subject = subject,
                totalChapters = totalChapters,
                completedChapters = completedChapters,
                completionPercentage = completionPercentage,
                testCount = testCount,
                testAveragePercentage = testAverage,
                bestScore = bestScore,
                lowestScore = lowestScore
            )
        }
    }

    // --- Overall Summary ---
    val overallSummary: Flow<OverallSummary> = combine(subjectsWithStats, allChapters, allTests) { subStats, chapters, tests ->
        val totalChapters = chapters.size
        val completedChapters = chapters.count { it.status.equals("Completed", ignoreCase = true) || it.completionPercentage >= 100f }
        val overallCompletion = if (totalChapters > 0) {
            (completedChapters.toFloat() / totalChapters.toFloat()) * 100f
        } else 0f

        val overallTestAvg = if (tests.isNotEmpty()) {
            tests.map { it.percentage }.average().toFloat()
        } else 0f

        val overallTarget = if (subStats.isNotEmpty()) {
            subStats.map { it.subject.targetPercentage }.average().toFloat()
        } else 90f

        // Weak subjects: test average < 70% or completion < 40% (if tests/chapters exist)
        val weakSubjects = subStats.filter {
            (it.testCount > 0 && it.testAveragePercentage < 70f) ||
            (it.totalChapters > 0 && it.completionPercentage < 40f)
        }.sortedBy { it.testAveragePercentage }

        // Weak chapters: status == "Needs Revision" or confidence <= 2
        val subjectMap = subStats.associate { it.subject.id to it.subject.name }
        val weakChapters = chapters.filter {
            it.status.equals("Needs Revision", ignoreCase = true) || it.confidence <= 2
        }.map { chapter ->
            Pair(chapter, subjectMap[chapter.subjectId] ?: "Subject")
        }

        OverallSummary(
            overallCompletionPercentage = overallCompletion,
            overallTestAverage = overallTestAvg,
            overallTargetPercentage = overallTarget,
            totalSubjects = subStats.size,
            totalChapters = totalChapters,
            completedChapters = completedChapters,
            totalTests = tests.size,
            weakSubjects = weakSubjects,
            weakChapters = weakChapters
        )
    }

    // --- Subject Actions ---
    suspend fun addSubject(subject: Subject): Long {
        val withMeta = subject.copy(
            uuid = if (subject.uuid.isBlank()) java.util.UUID.randomUUID().toString() else subject.uuid,
            createdAt = if (subject.createdAt == 0L) System.currentTimeMillis() else subject.createdAt,
            updatedAt = System.currentTimeMillis()
        )
        return subjectDao.insertSubject(withMeta)
    }

    suspend fun updateSubject(subject: Subject) {
        val withMeta = subject.copy(updatedAt = System.currentTimeMillis())
        subjectDao.updateSubject(withMeta)
    }

    suspend fun deleteSubject(subject: Subject) {
        val now = System.currentTimeMillis()
        subjectDao.softDeleteSubjectById(subject.id, now)
        chapterDao.softDeleteChaptersBySubjectId(subject.id, now)
        testDao.softDeleteTestsBySubjectId(subject.id, now)
    }

    suspend fun deleteSubjectById(id: Long) {
        val now = System.currentTimeMillis()
        subjectDao.softDeleteSubjectById(id, now)
        chapterDao.softDeleteChaptersBySubjectId(id, now)
        testDao.softDeleteTestsBySubjectId(id, now)
    }

    // --- Chapter Actions ---
    suspend fun addChapter(chapter: Chapter): Long {
        val sub = subjectDao.getSubjectByIdOnce(chapter.subjectId)
        val subUuid = sub?.uuid ?: chapter.subjectUuid
        val updated = if (chapter.completionPercentage >= 100f && chapter.status == "Not Started") {
            chapter.copy(status = "Completed")
        } else chapter
        val withMeta = updated.copy(
            uuid = if (updated.uuid.isBlank()) java.util.UUID.randomUUID().toString() else updated.uuid,
            subjectUuid = subUuid,
            createdAt = if (updated.createdAt == 0L) System.currentTimeMillis() else updated.createdAt,
            updatedAt = System.currentTimeMillis()
        )
        return chapterDao.insertChapter(withMeta)
    }

    suspend fun updateChapter(chapter: Chapter) {
        val updated = if (chapter.completionPercentage >= 100f && chapter.status == "Not Started") {
            chapter.copy(status = "Completed")
        } else if (chapter.status == "Completed" && chapter.completionPercentage < 100f) {
            chapter.copy(completionPercentage = 100f)
        } else chapter
        val withMeta = updated.copy(updatedAt = System.currentTimeMillis())
        chapterDao.updateChapter(withMeta)
    }

    suspend fun deleteChapter(chapter: Chapter) {
        chapterDao.softDeleteChapterById(chapter.id, System.currentTimeMillis())
    }

    // --- Test Actions ---
    suspend fun addTest(test: AcademicTest): Long {
        val sub = subjectDao.getSubjectByIdOnce(test.subjectId)
        val subUuid = sub?.uuid ?: test.subjectUuid
        val calcPercentage = if (test.maximumMarks > 0f) {
            (test.marksObtained / test.maximumMarks) * 100f
        } else 0f
        val withMeta = test.copy(
            uuid = if (test.uuid.isBlank()) java.util.UUID.randomUUID().toString() else test.uuid,
            subjectUuid = subUuid,
            percentage = calcPercentage,
            createdAt = if (test.createdAt == 0L) System.currentTimeMillis() else test.createdAt,
            updatedAt = System.currentTimeMillis()
        )
        return testDao.insertTest(withMeta)
    }

    suspend fun updateTest(test: AcademicTest) {
        val calcPercentage = if (test.maximumMarks > 0f) {
            (test.marksObtained / test.maximumMarks) * 100f
        } else 0f
        val withMeta = test.copy(percentage = calcPercentage, updatedAt = System.currentTimeMillis())
        testDao.updateTest(withMeta)
    }

    suspend fun deleteTest(test: AcademicTest) {
        testDao.softDeleteTestById(test.id, System.currentTimeMillis())
    }

    // --- Custom Metrics Actions ---
    suspend fun addMetric(metric: CustomMetric): Long {
        val withMeta = metric.copy(
            uuid = if (metric.uuid.isBlank()) java.util.UUID.randomUUID().toString() else metric.uuid,
            createdAt = if (metric.createdAt == 0L) System.currentTimeMillis() else metric.createdAt,
            updatedAt = System.currentTimeMillis()
        )
        return metricDao.insertMetric(withMeta)
    }

    suspend fun updateMetric(metric: CustomMetric) {
        val withMeta = metric.copy(updatedAt = System.currentTimeMillis())
        metricDao.updateMetric(withMeta)
    }

    suspend fun deleteMetric(metric: CustomMetric) {
        metricDao.softDeleteMetricById(metric.id, System.currentTimeMillis())
    }

    // --- Dashboard Widget Config Actions ---
    suspend fun initializeDefaultWidgetsIfEmpty() {
        if (widgetDao.getWidgetCount() == 0) {
            val defaultWidgets = createDefaultWidgets()
            widgetDao.insertWidgets(defaultWidgets)
        }
    }

    suspend fun saveWidgets(widgets: List<DashboardWidgetConfig>) {
        widgetDao.insertWidgets(widgets)
    }

    suspend fun updateWidget(widget: DashboardWidgetConfig) {
        widgetDao.updateWidget(widget)
    }

    suspend fun resetWidgetsForTab(tab: String) {
        val defaults = createDefaultWidgets().filter { it.dashboardTab == tab }
        widgetDao.insertWidgets(defaults)
    }

    private fun createDefaultWidgets(): List<DashboardWidgetConfig> {
        val tabs = listOf("MAIN", "EXAMS", "STUDY", "PERFORMANCE")
        val result = mutableListOf<DashboardWidgetConfig>()

        // MAIN Tab
        result.add(DashboardWidgetConfig("MAIN_OVERALL_PROGRESS", "MAIN", "Overall Academic Progress", true, 0))
        result.add(DashboardWidgetConfig("MAIN_SYLLABUS_COMPLETION", "MAIN", "Overall Syllabus Completion", true, 1))
        result.add(DashboardWidgetConfig("MAIN_TEST_AVERAGE", "MAIN", "Test Average", true, 2))
        result.add(DashboardWidgetConfig("MAIN_RECENT_TESTS", "MAIN", "Recent Tests", true, 3))
        result.add(DashboardWidgetConfig("MAIN_SUBJECT_COMPLETION", "MAIN", "Subject Completion", true, 4))
        result.add(DashboardWidgetConfig("MAIN_CUSTOM_METRICS", "MAIN", "Custom Metrics", true, 5))
        result.add(DashboardWidgetConfig("MAIN_WEAK_AREAS", "MAIN", "Weak Areas & Revisions", true, 6))

        // EXAMS Tab
        result.add(DashboardWidgetConfig("EXAMS_TEST_AVERAGE", "EXAMS", "Test Average & Stats", true, 0))
        result.add(DashboardWidgetConfig("EXAMS_RECENT_TESTS", "EXAMS", "Test History", true, 1))
        result.add(DashboardWidgetConfig("EXAMS_SUBJECT_PERFORMANCE", "EXAMS", "Subject-Wise Test Scores", true, 2))
        result.add(DashboardWidgetConfig("EXAMS_WEAK_SUBJECTS", "EXAMS", "Subjects Needing Improvement", true, 3))

        // STUDY Tab
        result.add(DashboardWidgetConfig("STUDY_SYLLABUS_COMPLETION", "STUDY", "Syllabus Status", true, 0))
        result.add(DashboardWidgetConfig("STUDY_SUBJECT_COMPLETION", "STUDY", "Subject Chapter Progress", true, 1))
        result.add(DashboardWidgetConfig("STUDY_WEAK_CHAPTERS", "STUDY", "Chapters Needing Revision", true, 2))
        result.add(DashboardWidgetConfig("STUDY_CUSTOM_METRICS", "STUDY", "Study & Habit Metrics", true, 3))

        // PERFORMANCE Tab
        result.add(DashboardWidgetConfig("PERF_TARGET_VS_CURRENT", "PERFORMANCE", "Target vs Current Performance", true, 0))
        result.add(DashboardWidgetConfig("PERF_PROGRESS_OVER_TIME", "PERFORMANCE", "Performance Trends", true, 1))
        result.add(DashboardWidgetConfig("PERF_CUSTOM_METRICS", "PERFORMANCE", "All Tracked Metrics", true, 2))

        return result
    }

    // --- Custom Fields Actions ---
    suspend fun addFieldDef(def: CustomFieldDef): Long = fieldDefDao.insertFieldDef(def)
    suspend fun deleteFieldDef(def: CustomFieldDef) = fieldDefDao.deleteFieldDef(def)

    // --- Data Export & Import (JSON & CSV) ---
    suspend fun exportDataAsJson(
        subjects: List<Subject>,
        chapters: List<Chapter>,
        tests: List<AcademicTest>,
        metrics: List<CustomMetric>
    ): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("appName", "AcademicGraph")
        root.put("exportTime", System.currentTimeMillis())

        val subArray = JSONArray()
        subjects.forEach { s ->
            val obj = JSONObject()
            obj.put("id", s.id)
            obj.put("name", s.name)
            obj.put("colorHex", s.colorHex)
            obj.put("iconName", s.iconName)
            obj.put("targetPercentage", s.targetPercentage.toDouble())
            obj.put("notes", s.notes)
            obj.put("sortOrder", s.sortOrder)
            obj.put("customFieldsJson", s.customFieldsJson)
            subArray.put(obj)
        }
        root.put("subjects", subArray)

        val chArray = JSONArray()
        chapters.forEach { c ->
            val obj = JSONObject()
            obj.put("id", c.id)
            obj.put("subjectId", c.subjectId)
            obj.put("name", c.name)
            obj.put("completionPercentage", c.completionPercentage.toDouble())
            obj.put("status", c.status)
            obj.put("confidence", c.confidence)
            obj.put("revisionCount", c.revisionCount)
            obj.put("lastStudiedEpoch", c.lastStudiedEpoch ?: -1L)
            obj.put("targetDateEpoch", c.targetDateEpoch ?: -1L)
            obj.put("notes", c.notes)
            obj.put("sortOrder", c.sortOrder)
            obj.put("customFieldsJson", c.customFieldsJson)
            chArray.put(obj)
        }
        root.put("chapters", chArray)

        val testArray = JSONArray()
        tests.forEach { t ->
            val obj = JSONObject()
            obj.put("id", t.id)
            obj.put("name", t.name)
            obj.put("subjectId", t.subjectId)
            obj.put("chapterOrTopic", t.chapterOrTopic)
            obj.put("dateEpoch", t.dateEpoch)
            obj.put("marksObtained", t.marksObtained.toDouble())
            obj.put("maximumMarks", t.maximumMarks.toDouble())
            obj.put("percentage", t.percentage.toDouble())
            obj.put("difficulty", t.difficulty)
            obj.put("mistakesAnalysis", t.mistakesAnalysis)
            obj.put("notes", t.notes)
            obj.put("customFieldsJson", t.customFieldsJson)
            testArray.put(obj)
        }
        root.put("tests", testArray)

        val metArray = JSONArray()
        metrics.forEach { m ->
            val obj = JSONObject()
            obj.put("id", m.id)
            obj.put("name", m.name)
            obj.put("metricType", m.metricType)
            obj.put("unit", m.unit)
            obj.put("currentValue", m.currentValue.toDouble())
            obj.put("targetValue", m.targetValue.toDouble())
            obj.put("minValue", m.minValue.toDouble())
            obj.put("maxValue", m.maxValue.toDouble())
            obj.put("displayStyle", m.displayStyle)
            obj.put("showOnDashboard", m.showOnDashboard)
            obj.put("iconName", m.iconName)
            obj.put("customFieldsJson", m.customFieldsJson)
            metArray.put(obj)
        }
        root.put("customMetrics", metArray)

        return root.toString(2)
    }

    suspend fun importDataFromJson(jsonStr: String): Boolean {
        return try {
            val root = JSONObject(jsonStr)
            val subArray = root.optJSONArray("subjects")
            val idMapping = mutableMapOf<Long, Long>()

            if (subArray != null) {
                for (i in 0 until subArray.length()) {
                    val obj = subArray.getJSONObject(i)
                    val oldId = obj.optLong("id", 0L)
                    val subject = Subject(
                        name = obj.getString("name"),
                        colorHex = obj.optString("colorHex", "#3B82F6"),
                        iconName = obj.optString("iconName", "menu_book"),
                        targetPercentage = obj.optDouble("targetPercentage", 85.0).toFloat(),
                        notes = obj.optString("notes", ""),
                        sortOrder = obj.optInt("sortOrder", 0),
                        customFieldsJson = obj.optString("customFieldsJson", "{}")
                    )
                    val newId = subjectDao.insertSubject(subject)
                    if (oldId != 0L) idMapping[oldId] = newId
                }
            }

            val chArray = root.optJSONArray("chapters")
            if (chArray != null) {
                for (i in 0 until chArray.length()) {
                    val obj = chArray.getJSONObject(i)
                    val oldSubId = obj.getLong("subjectId")
                    val newSubId = idMapping[oldSubId] ?: oldSubId
                    val lastStudied = obj.optLong("lastStudiedEpoch", -1L).takeIf { it > 0 }
                    val targetDate = obj.optLong("targetDateEpoch", -1L).takeIf { it > 0 }

                    val chapter = Chapter(
                        subjectId = newSubId,
                        name = obj.getString("name"),
                        completionPercentage = obj.optDouble("completionPercentage", 0.0).toFloat(),
                        status = obj.optString("status", "Not Started"),
                        confidence = obj.optInt("confidence", 3),
                        revisionCount = obj.optInt("revisionCount", 0),
                        lastStudiedEpoch = lastStudied,
                        targetDateEpoch = targetDate,
                        notes = obj.optString("notes", ""),
                        sortOrder = obj.optInt("sortOrder", 0),
                        customFieldsJson = obj.optString("customFieldsJson", "{}")
                    )
                    chapterDao.insertChapter(chapter)
                }
            }

            val testArray = root.optJSONArray("tests")
            if (testArray != null) {
                for (i in 0 until testArray.length()) {
                    val obj = testArray.getJSONObject(i)
                    val oldSubId = obj.getLong("subjectId")
                    val newSubId = idMapping[oldSubId] ?: oldSubId
                    val marks = obj.optDouble("marksObtained", 0.0).toFloat()
                    val maxMarks = obj.optDouble("maximumMarks", 100.0).toFloat()
                    val pct = if (maxMarks > 0) (marks / maxMarks) * 100f else 0f

                    val test = AcademicTest(
                        name = obj.getString("name"),
                        subjectId = newSubId,
                        chapterOrTopic = obj.optString("chapterOrTopic", ""),
                        dateEpoch = obj.optLong("dateEpoch", System.currentTimeMillis()),
                        marksObtained = marks,
                        maximumMarks = maxMarks,
                        percentage = pct,
                        difficulty = obj.optString("difficulty", "Medium"),
                        mistakesAnalysis = obj.optString("mistakesAnalysis", ""),
                        notes = obj.optString("notes", ""),
                        customFieldsJson = obj.optString("customFieldsJson", "{}")
                    )
                    testDao.insertTest(test)
                }
            }

            val metArray = root.optJSONArray("customMetrics")
            if (metArray != null) {
                for (i in 0 until metArray.length()) {
                    val obj = metArray.getJSONObject(i)
                    val metric = CustomMetric(
                        name = obj.getString("name"),
                        metricType = obj.optString("metricType", "NUMBER"),
                        unit = obj.optString("unit", ""),
                        currentValue = obj.optDouble("currentValue", 0.0).toFloat(),
                        targetValue = obj.optDouble("targetValue", 100.0).toFloat(),
                        minValue = obj.optDouble("minValue", 0.0).toFloat(),
                        maxValue = obj.optDouble("maxValue", 100.0).toFloat(),
                        displayStyle = obj.optString("displayStyle", "PROGRESS_BAR"),
                        showOnDashboard = obj.optBoolean("showOnDashboard", true),
                        iconName = obj.optString("iconName", "insights"),
                        customFieldsJson = obj.optString("customFieldsJson", "{}")
                    )
                    metricDao.insertMetric(metric)
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // --- Sample Data Seeding ---
    suspend fun populateSampleWorkspace() {
        val mathId = subjectDao.insertSubject(
            Subject(
                name = "Mathematics",
                colorHex = "#3B82F6",
                iconName = "calculate",
                targetPercentage = 92f,
                notes = "Calculus, Linear Algebra & Statistics"
            )
        )
        val sciId = subjectDao.insertSubject(
            Subject(
                name = "Computer Science",
                colorHex = "#8B5CF6",
                iconName = "computer",
                targetPercentage = 95f,
                notes = "Algorithms, Data Structures & Systems"
            )
        )
        val engId = subjectDao.insertSubject(
            Subject(
                name = "Physics",
                colorHex = "#10B981",
                iconName = "science",
                targetPercentage = 88f,
                notes = "Mechanics, Thermodynamics & Electromagnetism"
            )
        )

        // Math chapters
        chapterDao.insertChapter(Chapter(subjectId = mathId, name = "Real Numbers", completionPercentage = 100f, status = "Completed", confidence = 5, revisionCount = 2))
        chapterDao.insertChapter(Chapter(subjectId = mathId, name = "Polynomials", completionPercentage = 100f, status = "Completed", confidence = 4, revisionCount = 1))
        chapterDao.insertChapter(Chapter(subjectId = mathId, name = "Linear Equations", completionPercentage = 75f, status = "Studying", confidence = 3, revisionCount = 0))
        chapterDao.insertChapter(Chapter(subjectId = mathId, name = "Quadratic Equations", completionPercentage = 30f, status = "Needs Revision", confidence = 2, revisionCount = 0))

        // CS chapters
        chapterDao.insertChapter(Chapter(subjectId = sciId, name = "Binary Trees & Graphs", completionPercentage = 100f, status = "Completed", confidence = 5, revisionCount = 3))
        chapterDao.insertChapter(Chapter(subjectId = sciId, name = "Dynamic Programming", completionPercentage = 60f, status = "Studying", confidence = 3, revisionCount = 1))
        chapterDao.insertChapter(Chapter(subjectId = sciId, name = "Computer Networks", completionPercentage = 20f, status = "Studying", confidence = 3, revisionCount = 0))

        // Physics chapters
        chapterDao.insertChapter(Chapter(subjectId = engId, name = "Kinematics & Newton's Laws", completionPercentage = 100f, status = "Completed", confidence = 5, revisionCount = 2))
        chapterDao.insertChapter(Chapter(subjectId = engId, name = "Rotational Dynamics", completionPercentage = 40f, status = "Needs Revision", confidence = 2, revisionCount = 1))
        chapterDao.insertChapter(Chapter(subjectId = engId, name = "Thermodynamics", completionPercentage = 0f, status = "Not Started", confidence = 3, revisionCount = 0))

        // Tests
        val now = System.currentTimeMillis()
        val day = 86400000L
        testDao.insertTest(AcademicTest(name = "Calculus Diagnostic Test", subjectId = mathId, chapterOrTopic = "Real Numbers & Polynomials", dateEpoch = now - (14 * day), marksObtained = 88f, maximumMarks = 100f, percentage = 88f, difficulty = "Medium", mistakesAnalysis = "Calculation slip on question 4"))
        testDao.insertTest(AcademicTest(name = "Algebra Midterm", subjectId = mathId, chapterOrTopic = "Linear Equations", dateEpoch = now - (3 * day), marksObtained = 92f, maximumMarks = 100f, percentage = 92f, difficulty = "Hard", mistakesAnalysis = "Missed edge case on domain"))
        testDao.insertTest(AcademicTest(name = "Data Structures Quiz", subjectId = sciId, chapterOrTopic = "Trees & Recursion", dateEpoch = now - (7 * day), marksObtained = 48f, maximumMarks = 50f, percentage = 96f, difficulty = "Medium", mistakesAnalysis = "Perfect score except 2 marks explanation"))
        testDao.insertTest(AcademicTest(name = "Physics Unit Test 1", subjectId = engId, chapterOrTopic = "Kinematics", dateEpoch = now - (10 * day), marksObtained = 76f, maximumMarks = 100f, percentage = 76f, difficulty = "Hard", mistakesAnalysis = "Vector decomposition in 3D"))

        // Custom metrics from prompt examples!
        metricDao.insertMetric(
            CustomMetric(
                name = "Study Hours",
                metricType = "NUMBER",
                unit = "Hours",
                currentValue = 67f,
                targetValue = 100f,
                displayStyle = "PROGRESS_BAR",
                iconName = "schedule",
                showOnDashboard = true
            )
        )
        metricDao.insertMetric(
            CustomMetric(
                name = "Questions Solved",
                metricType = "COUNTER",
                unit = "Questions",
                currentValue = 342f,
                targetValue = 500f,
                displayStyle = "COUNTER",
                iconName = "quiz",
                showOnDashboard = true
            )
        )
        metricDao.insertMetric(
            CustomMetric(
                name = "Coding Problems",
                metricType = "PROGRESS",
                unit = "Problems",
                currentValue = 42f,
                targetValue = 100f,
                displayStyle = "RING",
                iconName = "code",
                showOnDashboard = true
            )
        )
        metricDao.insertMetric(
            CustomMetric(
                name = "Revision Count",
                metricType = "COUNTER",
                unit = "Sessions",
                currentValue = 2f,
                targetValue = 3f,
                displayStyle = "BADGE",
                iconName = "repeat",
                showOnDashboard = true
            )
        )

        // Ensure default widgets
        initializeDefaultWidgetsIfEmpty()
    }

    suspend fun clearAllData() {
        chapterDao.deleteAll()
        testDao.deleteAll()
        metricDao.deleteAll()
        subjectDao.deleteAll()
        widgetDao.deleteAll()
    }
}
