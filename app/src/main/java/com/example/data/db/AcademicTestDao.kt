package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AcademicTest
import kotlinx.coroutines.flow.Flow

@Dao
interface AcademicTestDao {
    @Query("SELECT * FROM academic_tests WHERE isDeleted = 0 ORDER BY dateEpoch DESC")
    fun getAllTests(): Flow<List<AcademicTest>>

    @Query("SELECT * FROM academic_tests WHERE isDeleted = 0 ORDER BY dateEpoch DESC")
    suspend fun getAllTestsList(): List<AcademicTest>

    @Query("SELECT * FROM academic_tests")
    suspend fun getAllTestsIncludingDeletedList(): List<AcademicTest>

    @Query("SELECT * FROM academic_tests WHERE subjectId = :subjectId AND isDeleted = 0 ORDER BY dateEpoch DESC")
    fun getTestsForSubject(subjectId: Long): Flow<List<AcademicTest>>

    @Query("SELECT * FROM academic_tests WHERE id = :id AND isDeleted = 0")
    fun getTestById(id: Long): Flow<AcademicTest?>

    @Query("SELECT * FROM academic_tests WHERE uuid = :uuid LIMIT 1")
    suspend fun getTestByUuid(uuid: String): AcademicTest?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTest(test: AcademicTest): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTests(tests: List<AcademicTest>)

    @Update
    suspend fun updateTest(test: AcademicTest)

    @Delete
    suspend fun deleteTest(test: AcademicTest)

    @Query("UPDATE academic_tests SET isDeleted = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun softDeleteTestById(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE academic_tests SET isDeleted = 1, updatedAt = :updatedAt WHERE subjectId = :subjectId")
    suspend fun softDeleteTestsBySubjectId(subjectId: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM academic_tests WHERE id = :id")
    suspend fun deleteTestById(id: Long)

    @Query("DELETE FROM academic_tests")
    suspend fun deleteAll()
}
