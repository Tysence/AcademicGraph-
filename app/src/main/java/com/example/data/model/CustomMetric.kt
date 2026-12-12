package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "custom_metrics")
data class CustomMetric(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uuid: String = UUID.randomUUID().toString(),
    val name: String,
    val metricType: String = "NUMBER", // NUMBER, PERCENTAGE, PROGRESS, COUNTER, YES_NO, RATING, DURATION
    val unit: String = "",
    val currentValue: Float = 0f,
    val targetValue: Float = 100f,
    val minValue: Float = 0f,
    val maxValue: Float = 100f,
    val displayStyle: String = "PROGRESS_BAR", // PROGRESS_BAR, RING, COUNTER, BADGE
    val showOnDashboard: Boolean = true,
    val iconName: String = "insights",
    val sortOrder: Int = 0,
    val customFieldsJson: String = "{}",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
)
