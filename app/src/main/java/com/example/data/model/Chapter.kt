package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "chapters",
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
data class Chapter(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uuid: String = UUID.randomUUID().toString(),
    val subjectId: Long,
    val subjectUuid: String = "",
    val name: String,
    val completionPercentage: Float = 0f,
    val status: String = "Not Started", // "Not Started", "Studying", "Completed", "Needs Revision"
    val confidence: Int = 3, // 1 to 5
    val revisionCount: Int = 0,
    val lastStudiedEpoch: Long? = null,
    val targetDateEpoch: Long? = null,
    val notes: String = "",
    val sortOrder: Int = 0,
    val customFieldsJson: String = "{}",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
)
