package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

object IconHelper {
    fun getIcon(name: String): ImageVector {
        return when (name.lowercase()) {
            "calculate" -> Icons.Default.Calculate
            "science" -> Icons.Default.Science
            "computer" -> Icons.Default.Computer
            "book", "menubook", "menu_book" -> Icons.Default.MenuBook
            "school" -> Icons.Default.School
            "code" -> Icons.Default.Code
            "quiz" -> Icons.Default.Quiz
            "schedule", "timer" -> Icons.Default.Schedule
            "repeat" -> Icons.Default.Repeat
            "insights" -> Icons.Default.Insights
            "star" -> Icons.Default.Star
            "check", "checkcircle" -> Icons.Default.CheckCircle
            "history" -> Icons.Default.History
            "language" -> Icons.Default.Language
            "palette" -> Icons.Default.Palette
            else -> Icons.Default.Book
        }
    }

    val availableIcons = listOf(
        "menu_book", "calculate", "science", "computer", "school",
        "code", "quiz", "schedule", "repeat", "insights", "history", "palette"
    )
}

object ColorHelper {
    val availableHexColors = listOf(
        "#3B82F6", // Blue
        "#8B5CF6", // Purple
        "#10B981", // Emerald
        "#F59E0B", // Amber
        "#EC4899", // Pink
        "#06B6D4", // Cyan
        "#EF4444", // Red
        "#14B8A6"  // Teal
    )

    fun parseColor(hex: String, fallback: Color = Color(0xFF3B82F6)): Color {
        return try {
            val clean = hex.removePrefix("#")
            if (clean.length == 6) {
                Color(android.graphics.Color.parseColor("#$clean"))
            } else if (clean.length == 8) {
                Color(android.graphics.Color.parseColor("#$clean"))
            } else {
                fallback
            }
        } catch (e: Exception) {
            fallback
        }
    }
}
