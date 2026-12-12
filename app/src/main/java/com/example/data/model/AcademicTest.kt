package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "academic_tests",
    foreignKeys = [
        ForeignKey(
            entity = Subject::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["subjectId"])]
)
data class AcademicTest(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uuid: String = UUID.randomUUID().toString(),
    val name: String,
    val subjectId: Long,
    val subjectUuid: String = "",
    val chapterOrTopic: String = "",
    val dateEpoch: Long = System.currentTimeMillis(),
    val marksObtained: Float = 0f,
    val maximumMarks: Float = 100f,
    val percentage: Float = 0f,
    val difficulty: String = "Medium", // Easy, Medium, Hard
    val mistakesAnalysis: String = "",
    val notes: String = "",
    val customFieldsJson: String = "{}",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
)
