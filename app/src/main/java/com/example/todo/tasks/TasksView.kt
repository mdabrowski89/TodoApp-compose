package com.example.todo.tasks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todo.tasks.TasksSideEffect.GenericError
import com.example.todo.tasks.TasksSideEffect.TaskAdded
import com.example.todo.tasks.data.Task

@Composable
fun TasksView(
    modifier: Modifier = Modifier,
    viewModel: TaskViewModel = viewModel()
) {
    val viewState: TasksViewState by viewModel.viewStateFlow.collectAsStateWithLifecycle()

    var inputText: String by remember { mutableStateOf("") }
    var errorDialogVisible: Boolean by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.sideEffectFlow.collect { sideEffect ->
            when (sideEffect) {
                is GenericError -> errorDialogVisible = true
                is TaskAdded -> inputText = ""
            }
        }
    }

    LaunchedEffect(Unit) { viewModel.observeTasks() }

    Column(
        modifier = modifier.padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        NewTaskInput(
            modifier = modifier.padding(horizontal = 16.dp),
            value = inputText,
            addTaskInProgress = viewState.addTaskInProgress,
            onValueChange = { inputText = it },
            onTaskSaved = { viewModel.addNewTask(inputText) },
        )

        ButtonWithProgress(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            text = "Delete completed tasks",
            enabled = viewState.hasCompletedTasks,
            inProgress = viewState.deleteCompletedTasksInProgress,
            onClick = { viewModel.deleteCompletedTasks() },
        )

        TasksListView(
            modifier = Modifier.weight(1f),
            tasks = viewState.tasks,
            onTaskStateChanged = { task, isCompleted -> viewModel.updateTask(task, isCompleted) }
        )

        ButtonWithProgress(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            text = "Simulate exception",
            onClick = { viewModel.simulateException() },
        )
    }

    if (errorDialogVisible) {
        GenericErrorDialog(
            onDismissRequest = { errorDialogVisible = false }
        )
    }
}

@Composable
private fun NewTaskInput(
    modifier: Modifier = Modifier,
    value: String,
    addTaskInProgress: Boolean,
    onValueChange: (String) -> Unit,
    onTaskSaved: () -> Unit,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextField(
            modifier = Modifier.weight(1f),
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            enabled = !addTaskInProgress,
            placeholder = {
                Text(
                    text = "Add new task"
                )
            }
        )

        ButtonWithProgress(
            text = "Save",
            enabled = value.isNotBlank(),
            inProgress = addTaskInProgress,
            onClick = onTaskSaved
        )
    }
}

@Composable
private fun TasksListView(
    modifier: Modifier = Modifier,
    tasks: List<Task>,
    onTaskStateChanged: (Task, Boolean) -> Unit
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(16.dp),
    ) {
        items(tasks) { task ->
            TaskItemView(
                task = task,
                onTaskStateChanged = { isChecked -> onTaskStateChanged(task, isChecked) }
            )
        }
    }
}

@Composable
private fun TaskItemView(
    task: Task,
    onTaskStateChanged: (Boolean) -> Unit
) {
    var isChecked by remember(task) { mutableStateOf(task.isCompleted) }

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = isChecked,
            onCheckedChange = { value ->
                isChecked = value
                onTaskStateChanged(isChecked)
            }
        )
        Text(
            modifier = Modifier.weight(1f),
            text = task.value,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
    }
}

@Composable
private fun ButtonWithProgress(
    modifier: Modifier = Modifier,
    text: String,
    enabled: Boolean = true,
    inProgress: Boolean = false,
    onClick: () -> Unit,
) {
    val density = LocalDensity.current
    var progressHorizontalPadding by remember { mutableStateOf(0.dp) }

    Button(
        modifier = modifier,
        enabled = enabled && !inProgress,
        onClick = onClick,
    ) {
        if (inProgress) {
            CircularProgressIndicator(
                modifier = Modifier
                    .padding(horizontal = progressHorizontalPadding)
                    .size(16.dp)
            )
        } else {
            Text(
                modifier = Modifier.onGloballyPositioned { coordinates ->
                    val textWidth = with(density) { coordinates.size.width.toDp() }
                    progressHorizontalPadding = max((textWidth - 16.dp) / 2, 0.dp)
                },
                text = text
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GenericErrorDialog(
    onDismissRequest: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        text = {
            Text(
                text = "Something went wrong"
            )
        },
        confirmButton = {
            Text(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onDismissRequest() }
                    .padding(16.dp),
                text = "Ok"
            )
        }
    )
}
