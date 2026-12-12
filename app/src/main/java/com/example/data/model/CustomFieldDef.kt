package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_field_definitions")
data class CustomFieldDef(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val targetEntity: String, // "SUBJECT", "CHAPTER", "TEST", "METRIC"
    val fieldName: String,
    val fieldType: String = "TEXT", // "TEXT", "NUMBER", "BOOLEAN", "RATING"
    val defaultValue: String = ""
)
