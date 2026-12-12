package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Chapter
import kotlinx.coroutines.flow.Flow

@Dao
interface ChapterDao {
    @Query("SELECT * FROM chapters WHERE isDeleted = 0 ORDER BY sortOrder ASC, id ASC")
    fun getAllChapters(): Flow<List<Chapter>>

    @Query("SELECT * FROM chapters WHERE isDeleted = 0 ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllChaptersList(): List<Chapter>

    @Query("SELECT * FROM chapters")
    suspend fun getAllChaptersIncludingDeletedList(): List<Chapter>

    @Query("SELECT * FROM chapters WHERE subjectId = :subjectId AND isDeleted = 0 ORDER BY sortOrder ASC, id ASC")
    fun getChaptersForSubject(subjectId: Long): Flow<List<Chapter>>

    @Query("SELECT * FROM chapters WHERE id = :id AND isDeleted = 0")
    fun getChapterById(id: Long): Flow<Chapter?>

    @Query("SELECT * FROM chapters WHERE uuid = :uuid LIMIT 1")
    suspend fun getChapterByUuid(uuid: String): Chapter?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapter(chapter: Chapter): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllChapters(chapters: List<Chapter>)

    @Update
    suspend fun updateChapter(chapter: Chapter)

    @Delete
    suspend fun deleteChapter(chapter: Chapter)

    @Query("UPDATE chapters SET isDeleted = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun softDeleteChapterById(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE chapters SET isDeleted = 1, updatedAt = :updatedAt WHERE subjectId = :subjectId")
    suspend fun softDeleteChaptersBySubjectId(subjectId: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM chapters WHERE id = :id")
    suspend fun deleteChapterById(id: Long)

    @Query("DELETE FROM chapters")
    suspend fun deleteAll()
}
