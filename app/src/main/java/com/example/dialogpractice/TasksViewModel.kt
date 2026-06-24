package com.example.dialogpractice

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

// ViewModel для управления списком задач
class TasksViewModel : ViewModel() {

    // Приватный изменяемый список задач с начальными данными
    private val _tasks = MutableLiveData<MutableList<TaskItem>>(mutableListOf(
        TaskItem("1", "To Do Something...", "29/09/2022", false),
        TaskItem("2", "To Do Something...", "29/09/2022", false),
        TaskItem("3", "To Do Something...", "29/09/2022", false),
        TaskItem("4", "To Do Something...", "29/09/2022", false),
        TaskItem("5", "To Do Something...", "29/09/2022", false),
        TaskItem("6", "To Do Something...", "29/09/2022", false),
        TaskItem("7", "To Do Something...", "29/09/2022", true),
        TaskItem("8", "To Do Something...", "30/09/2022", false)
    ))

    // Публичный неизменяемый доступ к списку задач
    val tasks: LiveData<MutableList<TaskItem>> = _tasks

    // Добавление новой задачи в конец списка
    fun addTask(task: TaskItem) {
        val currentList = _tasks.value ?: mutableListOf()
        currentList.add(task)
        _tasks.value = currentList
    }

    // Обновление существующей задачи по позиции
    fun updateTask(position: Int, task: TaskItem) {
        val currentList = _tasks.value ?: return
        if (position < currentList.size) {
            currentList[position] = task
            _tasks.value = currentList
        }
    }

    // Удаление задачи по позиции
    fun deleteTask(position: Int) {
        val currentList = _tasks.value ?: return
        if (position < currentList.size) {
            currentList.removeAt(position)
            _tasks.value = currentList
        }
    }

    // Переключение статуса выполнения задачи по ID
    fun toggleTaskCompletion(taskId: String) {
        val currentList = _tasks.value ?: return
        val task = currentList.find { it.id == taskId }
        task?.completed = !task?.completed!!
        _tasks.value = currentList
    }

    // Модель данных для задачи
    data class TaskItem(
        val id: String,
        var title: String,
        var date: String,
        var completed: Boolean
    )
}