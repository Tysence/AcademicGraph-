package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Subject
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects WHERE isDeleted = 0 ORDER BY sortOrder ASC, id ASC")
    fun getAllSubjects(): Flow<List<Subject>>

    @Query("SELECT * FROM subjects ORDER BY sortOrder ASC, id ASC")
    fun getAllSubjectsIncludingDeleted(): Flow<List<Subject>>

    @Query("SELECT * FROM subjects WHERE isDeleted = 0 ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllSubjectsList(): List<Subject>

    @Query("SELECT * FROM subjects")
    suspend fun getAllSubjectsIncludingDeletedList(): List<Subject>

    @Query("SELECT * FROM subjects WHERE id = :id AND isDeleted = 0")
    fun getSubjectById(id: Long): Flow<Subject?>

    @Query("SELECT * FROM subjects WHERE id = :id")
    suspend fun getSubjectByIdOnce(id: Long): Subject?

    @Query("SELECT * FROM subjects WHERE uuid = :uuid LIMIT 1")
    suspend fun getSubjectByUuid(uuid: String): Subject?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: Subject): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(subjects: List<Subject>)

    @Update
    suspend fun updateSubject(subject: Subject)

    @Delete
    suspend fun deleteSubject(subject: Subject)

    @Query("UPDATE subjects SET isDeleted = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun softDeleteSubjectById(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM subjects WHERE id = :id")
    suspend fun deleteSubjectById(id: Long)

    @Query("DELETE FROM subjects")
    suspend fun deleteAll()
}
