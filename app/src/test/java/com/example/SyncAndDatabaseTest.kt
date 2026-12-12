package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.db.AcademicDatabase
import com.example.data.model.AcademicTest
import com.example.data.model.Chapter
import com.example.data.model.CustomMetric
import com.example.data.model.Subject
import com.example.data.repository.AcademicRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SyncAndDatabaseTest {

    private lateinit var db: AcademicDatabase
    private lateinit var repository: AcademicRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AcademicDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = AcademicRepository(db)
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun testSubjectAddAndSoftDelete() = runBlocking {
        val sub = Subject(
            name = "Advanced Mathematics",
            colorHex = "#3B82F6",
            iconName = "calculate"
        )
        val id = repository.addSubject(sub)
        val inserted = db.subjectDao().getSubjectByIdOnce(id)
        assertNotNull(inserted)
        assertTrue(inserted!!.uuid.isNotBlank())
        assertTrue(inserted.createdAt > 0)
        assertTrue(inserted.updatedAt > 0)
        assertFalse(inserted.isDeleted)

        // Soft delete
        repository.deleteSubject(inserted)
        val activeSubjects = repository.allSubjects.first()
        assertTrue(activeSubjects.isEmpty())

        // Still exists in all records table with isDeleted = true
        val allSubjects = db.subjectDao().getAllSubjectsIncludingDeletedList()
        assertEquals(1, allSubjects.size)
        assertTrue(allSubjects[0].isDeleted)
    }

    @Test
    fun testChapterCascadeSoftDelete() = runBlocking {
        val subId = repository.addSubject(Subject(name = "Physics"))
        val chapId = repository.addChapter(
            Chapter(subjectId = subId, name = "Optics", completionPercentage = 50f)
        )
        val activeChapters = repository.allChapters.first()
        assertEquals(1, activeChapters.size)

        // Soft delete parent subject
        val sub = db.subjectDao().getSubjectByIdOnce(subId)!!
        repository.deleteSubject(sub)

        // Active chapters should be filtered out
        val remainingActive = repository.allChapters.first()
        assertTrue(remainingActive.isEmpty())

        // Chapters still exist marked isDeleted
        val allChapters = db.chapterDao().getAllChaptersIncludingDeletedList()
        assertEquals(1, allChapters.size)
        assertTrue(allChapters[0].isDeleted)
    }

    @Test
    fun testJsonExportAndImportPreservesData() = runBlocking {
        val subId = repository.addSubject(Subject(name = "Organic Chemistry"))
        repository.addChapter(Chapter(subjectId = subId, name = "Alkanes", completionPercentage = 100f))
        repository.addTest(AcademicTest(name = "Quiz 1", subjectId = subId, marksObtained = 45f, maximumMarks = 50f))
        repository.addMetric(CustomMetric(name = "Study Minutes", currentValue = 120f, targetValue = 300f))

        val subjects = repository.allSubjects.first()
        val chapters = repository.allChapters.first()
        val tests = repository.allTests.first()
        val metrics = repository.allMetrics.first()

        val json = repository.exportDataAsJson(subjects, chapters, tests, metrics)
        assertTrue(json.contains("Organic Chemistry"))
        assertTrue(json.contains("Alkanes"))
        assertTrue(json.contains("Quiz 1"))
        assertTrue(json.contains("Study Minutes"))

        // Clear local database
        repository.clearAllData()
        assertTrue(repository.allSubjects.first().isEmpty())

        // Import
        val success = repository.importDataFromJson(json)
        assertTrue(success)

        val restoredSubjects = repository.allSubjects.first()
        assertEquals(1, restoredSubjects.size)
        assertEquals("Organic Chemistry", restoredSubjects[0].name)
    }
}
