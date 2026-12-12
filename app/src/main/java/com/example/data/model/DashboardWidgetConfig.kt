package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dashboard_widgets")
data class DashboardWidgetConfig(
    @PrimaryKey val widgetId: String,
    val dashboardTab: String = "MAIN", // MAIN, EXAMS, STUDY, PERFORMANCE
    val title: String,
    val isVisible: Boolean = true,
    val sortOrder: Int = 0,
    val extraConfigJson: String = "{}",
    val updatedAt: Long = System.currentTimeMillis()
)
