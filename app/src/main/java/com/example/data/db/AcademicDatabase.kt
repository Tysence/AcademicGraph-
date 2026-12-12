package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.AcademicTest
import com.example.data.model.Chapter
import com.example.data.model.CustomFieldDef
import com.example.data.model.CustomMetric
import com.example.data.model.DashboardWidgetConfig
import com.example.data.model.Subject

@Database(
    entities = [
        Subject::class,
        Chapter::class,
        AcademicTest::class,
        CustomMetric::class,
        DashboardWidgetConfig::class,
        CustomFieldDef::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AcademicDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun chapterDao(): ChapterDao
    abstract fun academicTestDao(): AcademicTestDao
    abstract fun customMetricDao(): CustomMetricDao
    abstract fun dashboardWidgetDao(): DashboardWidgetDao
    abstract fun customFieldDefDao(): CustomFieldDefDao

    companion object {
        @Volatile
        private var INSTANCE: AcademicDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Subject sync columns
                db.execSQL("ALTER TABLE subjects ADD COLUMN uuid TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE subjects ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE subjects ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE subjects ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")

                // Chapter sync columns
                db.execSQL("ALTER TABLE chapters ADD COLUMN uuid TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE chapters ADD COLUMN subjectUuid TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE chapters ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE chapters ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE chapters ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")

                // AcademicTest sync columns
                db.execSQL("ALTER TABLE academic_tests ADD COLUMN uuid TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE academic_tests ADD COLUMN subjectUuid TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE academic_tests ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE academic_tests ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE academic_tests ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")

                // CustomMetric sync columns
                db.execSQL("ALTER TABLE custom_metrics ADD COLUMN uuid TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE custom_metrics ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE custom_metrics ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE custom_metrics ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")

                // DashboardWidgetConfig sync column
                db.execSQL("ALTER TABLE dashboard_widgets ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): AcademicDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AcademicDatabase::class.java,
                    "academic_graph.db"
                )
                .addMigrations(MIGRATION_1_2)
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
