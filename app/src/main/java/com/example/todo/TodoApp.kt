package com.example.todo

import android.app.Application
import androidx.room.Room
import com.example.todo.tasks.data.TaskRepository
import com.example.todo.tasks.data.TaskRepositoryImpl
import com.example.todo.tasks.data.db.TodoAppDb
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.dsl.module

class TodoApp : Application() {

    override fun onCreate() {
        super.onCreate()

        initKoin()
    }

    private fun initKoin() {
        startKoin {
            androidContext(this@TodoApp)
            modules(
                listOf(appModule)
            )
        }
    }
}

val appModule = module {

    single {
        Room.databaseBuilder(get(), TodoAppDb::class.java, "todo-app-db")
            .fallbackToDestructiveMigration(true)
            .build()
    }

    factory { get<TodoAppDb>().taskDao() }

    factory<TaskRepository> { TaskRepositoryImpl(get()) }
}
