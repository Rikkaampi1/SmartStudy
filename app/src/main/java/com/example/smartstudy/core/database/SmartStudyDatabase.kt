package com.example.smartstudy.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.smartstudy.core.database.dao.TaskDao
import com.example.smartstudy.core.database.entity.TaskEntity

@Database(
    entities = [TaskEntity::class],
    version = 2,
    exportSchema = true
)
abstract class SmartStudyDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    companion object {

        @Volatile
        private var INSTANCE: SmartStudyDatabase? = null

        fun getInstance(
            context: Context
        ): SmartStudyDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = INSTANCE
                    ?: Room.databaseBuilder(
                        context.applicationContext,
                        SmartStudyDatabase::class.java,
                        "smartstudy.db"
                    )
                        .addMigrations(
                            DatabaseMigrations.MIGRATION_1_2
                        )
                        .build()

                INSTANCE = instance

                instance
            }
        }
    }
}