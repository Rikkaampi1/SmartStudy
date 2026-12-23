package com.example.smartstudy.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTest {

    companion object {
        private const val TEST_DB =
            "smartstudy-migration-test"
    }

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        SmartStudyDatabase::class.java
    )

    @Test
    fun migrate1To2PreservesExistingTask() {

        helper.createDatabase(TEST_DB, 1).apply {

            execSQL(
                """
                INSERT INTO tasks (
                    id,
                    title,
                    description,
                    completed,
                    priority,
                    estimatedMinutes,
                    deadlineAt,
                    createdAt,
                    updatedAt
                )
                VALUES (
                    'task-001',
                    'Docker',
                    'Изучить Docker',
                    1,
                    3,
                    60,
                    2000000000000,
                    1000,
                    2000
                )
                """.trimIndent()
            )

            close()
        }

        val database = helper.runMigrationsAndValidate(
            TEST_DB,
            2,
            true,
            DatabaseMigrations.MIGRATION_1_2
        )

        try {
            database.query(
                """
                SELECT *
                FROM tasks
                WHERE id = 'task-001'
                """.trimIndent()
            ).use { cursor ->

                assertTrue(cursor.moveToFirst())

                assertEquals(
                    "task-001",
                    cursor.getString(
                        cursor.getColumnIndexOrThrow("id")
                    )
                )

                assertEquals(
                    "Docker",
                    cursor.getString(
                        cursor.getColumnIndexOrThrow("title")
                    )
                )

                assertEquals(
                    "Изучить Docker",
                    cursor.getString(
                        cursor.getColumnIndexOrThrow(
                            "description"
                        )
                    )
                )

                assertEquals(
                    1,
                    cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                            "completed"
                        )
                    )
                )

                assertEquals(
                    3,
                    cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                            "priority"
                        )
                    )
                )

                assertTrue(
                    cursor.isNull(
                        cursor.getColumnIndexOrThrow(
                            "estimatedMinutes"
                        )
                    )
                )

                assertEquals(
                    2000000000000L,
                    cursor.getLong(
                        cursor.getColumnIndexOrThrow(
                            "deadlineAt"
                        )
                    )
                )

                assertEquals(
                    "UNKNOWN",
                    cursor.getString(
                        cursor.getColumnIndexOrThrow(
                            "estimateSource"
                        )
                    )
                )

                assertTrue(
                    cursor.isNull(
                        cursor.getColumnIndexOrThrow(
                            "sourceUrl"
                        )
                    )
                )

                assertEquals(
                    1000L,
                    cursor.getLong(
                        cursor.getColumnIndexOrThrow(
                            "createdAt"
                        )
                    )
                )

                assertEquals(
                    2000L,
                    cursor.getLong(
                        cursor.getColumnIndexOrThrow(
                            "updatedAt"
                        )
                    )
                )

                assertFalse(cursor.moveToNext())
            }
        } finally {
            database.close()
        }
    }

    @Test
    fun migrateEmptyDatabase() {

        val databaseName = "empty-migration-test"

        helper.createDatabase(
            databaseName,
            1
        ).close()

        val database = helper.runMigrationsAndValidate(
            databaseName,
            2,
            true,
            DatabaseMigrations.MIGRATION_1_2
        )

        try {
            database.query(
                "SELECT COUNT(*) FROM tasks"
            ).use { cursor ->

                assertTrue(cursor.moveToFirst())

                assertEquals(
                    0,
                    cursor.getInt(0)
                )
            }
        } finally {
            database.close()
        }
    }
}