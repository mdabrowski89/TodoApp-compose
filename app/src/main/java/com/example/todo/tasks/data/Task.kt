package com.example.todo.tasks.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Task(
    val id: Long,
    val value: String,
    val isCompleted: Boolean,
): Parcelable
