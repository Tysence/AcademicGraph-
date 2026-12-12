package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.DashboardWidgetConfig
import kotlinx.coroutines.flow.Flow

@Dao
interface DashboardWidgetDao {
    @Query("SELECT * FROM dashboard_widgets ORDER BY sortOrder ASC")
    fun getAllWidgets(): Flow<List<DashboardWidgetConfig>>

    @Query("SELECT * FROM dashboard_widgets WHERE dashboardTab = :tab ORDER BY sortOrder ASC")
    fun getWidgetsForTab(tab: String): Flow<List<DashboardWidgetConfig>>

    @Query("SELECT COUNT(*) FROM dashboard_widgets")
    suspend fun getWidgetCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWidgets(widgets: List<DashboardWidgetConfig>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWidget(widget: DashboardWidgetConfig)

    @Update
    suspend fun updateWidget(widget: DashboardWidgetConfig)

    @Delete
    suspend fun deleteWidget(widget: DashboardWidgetConfig)

    @Query("DELETE FROM dashboard_widgets")
    suspend fun deleteAll()
}
