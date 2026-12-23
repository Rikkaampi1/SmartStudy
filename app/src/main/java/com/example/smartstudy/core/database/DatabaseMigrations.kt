package com.example.smartstudy.core.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrations {

    val MIGRATION_1_2 = object : Migration(1, 2) {

        override fun migrate(db: SupportSQLiteDatabase) {

            db.execSQL(
                """
                CREATE TABLE tasks_new (
                    id TEXT NOT NULL PRIMARY KEY,
                    title TEXT NOT NULL,
                    description TEXT NOT NULL,
                    completed INTEGER NOT NULL,
                    priority INTEGER NOT NULL,
                    estimatedMinutes INTEGER,
                    deadlineAt INTEGER,
                    createdAt INTEGER NOT NULL,
                    updatedAt INTEGER NOT NULL,
                    estimateSource TEXT NOT NULL,
                    sourceUrl TEXT
                )
                """.trimIndent()
            )

            db.execSQL(
                """
                INSERT INTO tasks_new (
                    id,
                    title,
                    description,
                    completed,
                    priority,
                    estimatedMinutes,
                    deadlineAt,
                    createdAt,
                    updatedAt,
                    estimateSource,
                    sourceUrl
                )
                SELECT
                    id,
                    title,
                    description,
                    completed,
                    priority,
                    NULL,
                    deadlineAt,
                    createdAt,
                    updatedAt,
                    'UNKNOWN',
                    NULL
                FROM tasks
                """.trimIndent()
            )

            db.execSQL("DROP TABLE tasks")

            db.execSQL(
                "ALTER TABLE tasks_new RENAME TO tasks"
            )
        }
    }
}