package com.example.todo.tasks.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        TaskEntity::class
    ],
    version = 1,
    exportSchema = false,
)
abstract class TodoAppDb : RoomDatabase() {

    abstract fun taskDao(): TaskDao
}
