package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CustomFieldDef
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomFieldDefDao {
    @Query("SELECT * FROM custom_field_definitions ORDER BY targetEntity ASC, fieldName ASC")
    fun getAllFieldDefs(): Flow<List<CustomFieldDef>>

    @Query("SELECT * FROM custom_field_definitions WHERE targetEntity = :targetEntity ORDER BY fieldName ASC")
    fun getFieldDefsFor(targetEntity: String): Flow<List<CustomFieldDef>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFieldDef(def: CustomFieldDef): Long

    @Update
    suspend fun updateFieldDef(def: CustomFieldDef)

    @Delete
    suspend fun deleteFieldDef(def: CustomFieldDef)

    @Query("DELETE FROM custom_field_definitions WHERE id = :id")
    suspend fun deleteById(id: Long)
}
