package com.example.todo.tasks.data

import com.example.todo.tasks.data.db.TaskDao
import com.example.todo.tasks.data.db.TaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface TaskRepository {

    suspend fun observeAllTasks(): Flow<List<Task>>

    suspend fun addNewTask(value: String)

    suspend fun updateTask(taskId: Long, isCompleted: Boolean)

    suspend fun deleteTasks(tasks: List<Task>)
}

class TaskRepositoryImpl(
    private val taskDao: TaskDao
) : TaskRepository {

    override suspend fun observeAllTasks(): Flow<List<Task>> {
        return taskDao
            .observeAll()
            .map { tasks ->
                tasks.map { taskEntity ->
                    taskEntity.toTask()
                }
            }
    }

    override suspend fun addNewTask(value: String) {
        val newTask = TaskEntity(
            id = 0,
            value = value,
            isCompleted = false
        )
        taskDao.insert(newTask)
    }

    override suspend fun updateTask(taskId: Long, isCompleted: Boolean) {
        val taskEntity = taskDao.getForId(taskId).firstOrNull() ?: return
        taskDao.update(taskEntity.copy(isCompleted = isCompleted))
    }

    override suspend fun deleteTasks(tasks: List<Task>) {
        if (tasks.isEmpty()) return
        taskDao.deleteByIds(tasks.map { it.id })
    }

}

fun TaskEntity.toTask() = Task(
    id = id,
    value = value,
    isCompleted = isCompleted,
)

