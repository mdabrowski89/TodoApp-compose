package com.example.todo.tasks

import androidx.lifecycle.SavedStateHandle
import com.example.todo.lib.mvi.MviViewModel
import com.example.todo.lib.mvi.Reducer
import com.example.todo.tasks.TasksSideEffect.GenericError
import com.example.todo.tasks.TasksSideEffect.TaskAdded
import com.example.todo.tasks.data.Task
import com.example.todo.tasks.data.TaskRepository
import kotlinx.coroutines.delay
import org.koin.core.component.inject

class TaskViewModel(
    savedStateHandle: SavedStateHandle,
) : MviViewModel<TasksViewState, TasksSideEffect>(
    savedStateHandle = savedStateHandle,
    initialViewState = TasksViewState(),
) {
    private val taskRepository: TaskRepository by inject()

    override suspend fun defaultErrorHandler(t: Throwable, reduce: suspend (Reducer<TasksViewState>) -> Unit) {
        reduce { addTaskNoProgress().deleteCompletedTasksNoProgress() }
        sendSideEffect(GenericError(t))
    }

    override fun isViewStateSavable(viewState: TasksViewState): Boolean = true

    fun observeTasks() = processAction("observeTasks") {
        taskRepository.observeAllTasks().collect { tasks ->
            reduce { tasksResult(tasks) }
        }
    }

    fun addNewTask(value: String) = processAction("addNewTask") {
        reduce { addTaskInProgress() }
        delay(1000) // fake long running operation
        taskRepository.addNewTask(value)
        reduce { addTaskNoProgress() }
        sendSideEffect(TaskAdded(value))
    }

    fun updateTask(task: Task, isCompleted: Boolean) = processAction("updateTask${task.id}") {
        taskRepository.updateTask(
            taskId = task.id,
            isCompleted = isCompleted
        )
    }

    fun deleteCompletedTasks() = processAction("deleteCompletedTasks") {
        val completedTasks = currentViewState.tasks.filter { it.isCompleted }
        if (completedTasks.isNotEmpty()) {
            reduce { deleteCompletedTasksInProgress() }
            delay(1000) // fake long running operation
            taskRepository.deleteTasks(completedTasks)
            reduce { deleteCompletedTasksNoProgress() }
        }
    }

    fun simulateException() = processAction("simulateException") {
        throw RuntimeException()
    }
}

private fun TasksViewState.tasksResult(tasks: List<Task>) = copy(tasks = tasks)

private fun TasksViewState.addTaskInProgress() = copy(addTaskInProgress = true)

private fun TasksViewState.addTaskNoProgress() = copy(addTaskInProgress = false)

private fun TasksViewState.deleteCompletedTasksInProgress() = copy(deleteCompletedTasksInProgress = true)

private fun TasksViewState.deleteCompletedTasksNoProgress() = copy(deleteCompletedTasksInProgress = false)
