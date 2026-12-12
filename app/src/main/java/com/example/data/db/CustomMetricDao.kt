package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CustomMetric
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomMetricDao {
    @Query("SELECT * FROM custom_metrics WHERE isDeleted = 0 ORDER BY sortOrder ASC, id ASC")
    fun getAllMetrics(): Flow<List<CustomMetric>>

    @Query("SELECT * FROM custom_metrics WHERE isDeleted = 0 ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllMetricsList(): List<CustomMetric>

    @Query("SELECT * FROM custom_metrics")
    suspend fun getAllMetricsIncludingDeletedList(): List<CustomMetric>

    @Query("SELECT * FROM custom_metrics WHERE showOnDashboard = 1 AND isDeleted = 0 ORDER BY sortOrder ASC, id ASC")
    fun getDashboardMetrics(): Flow<List<CustomMetric>>

    @Query("SELECT * FROM custom_metrics WHERE id = :id AND isDeleted = 0")
    fun getMetricById(id: Long): Flow<CustomMetric?>

    @Query("SELECT * FROM custom_metrics WHERE uuid = :uuid LIMIT 1")
    suspend fun getMetricByUuid(uuid: String): CustomMetric?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMetric(metric: CustomMetric): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMetrics(metrics: List<CustomMetric>)

    @Update
    suspend fun updateMetric(metric: CustomMetric)

    @Delete
    suspend fun deleteMetric(metric: CustomMetric)

    @Query("UPDATE custom_metrics SET isDeleted = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun softDeleteMetricById(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM custom_metrics WHERE id = :id")
    suspend fun deleteMetricById(id: Long)

    @Query("DELETE FROM custom_metrics")
    suspend fun deleteAll()
}
