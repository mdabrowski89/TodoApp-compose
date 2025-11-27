package com.example.todo.tasks

import com.example.todo.lib.mvi.MviViewState
import com.example.todo.lib.mvi.SideEffect
import com.example.todo.tasks.data.Task
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize

@Parcelize
data class TasksViewState(
    val tasks: List<Task> = emptyList(),
    val addTaskInProgress: Boolean = false,
    val deleteCompletedTasksInProgress: Boolean = false,
) : MviViewState {

    @IgnoredOnParcel
    val hasCompletedTasks: Boolean by lazy { tasks.firstOrNull { it.isCompleted } != null }
}

sealed class TasksSideEffect : SideEffect {

    data class GenericError(val throwable: Throwable?) : TasksSideEffect()

    data class TaskAdded(val value: String) : TasksSideEffect()
}
