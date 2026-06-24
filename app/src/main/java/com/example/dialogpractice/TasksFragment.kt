package com.example.dialogpractice

import android.app.DatePickerDialog
import android.graphics.drawable.GradientDrawable
import android.widget.FrameLayout
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.*

// Фрагмент для отображения и управления задачами
class TasksFragment : Fragment(R.layout.fragment_tasks) {

    // Общая ViewModel для задач
    private val viewModel: TasksViewModel by activityViewModels()
    private lateinit var adapter: TasksAdapter
    private var isEditMode = false // Флаг режима редактирования

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.tasksRecyclerView)
        val addButton = view.findViewById<FloatingActionButton>(R.id.addTaskFab)
        val editButton = view.findViewById<ImageButton>(R.id.editModeButton)

        // Инициализация адаптера с обработчиками действий
        adapter = TasksAdapter(
            mutableListOf(),
            isEditMode,
            onTaskClick = { task ->
                viewModel.toggleTaskCompletion(task.id)
            },
            onTaskEdit = { position ->
                showTaskDialog(position)
            },
            onTaskDelete = { position ->
                viewModel.deleteTask(position)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // Наблюдение за изменениями списка задач
        viewModel.tasks.observe(viewLifecycleOwner) { tasks ->
            adapter.updateTasks(tasks)
        }

        // Переключение режима редактирования
        editButton.setOnClickListener {
            isEditMode = !isEditMode
            adapter.updateEditMode(isEditMode)
            editButton.setImageResource(
                if (isEditMode) R.drawable.ic_check else R.drawable.ic_done
            )
        }

        // Открытие диалога добавления новой задачи
        addButton.setOnClickListener {
            showTaskDialog(null)
        }
    }

    // Диалог для добавления или редактирования задачи
    private fun showTaskDialog(editIndex: Int?) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_task, null)
        val dialog = android.app.AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        // Прозрачный фон диалога
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val taskInput = dialogView.findViewById<EditText>(R.id.taskInput)
        val dateText = dialogView.findViewById<EditText>(R.id.dateInput)
        val saveButton = dialogView.findViewById<View>(R.id.saveButton)
        val closeButton = dialogView.findViewById<FrameLayout>(R.id.closeButton)

        // Настройка круглого фона для кнопки закрытия
        closeButton.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(android.graphics.Color.parseColor("#EF92E0"))
        }

        val calendar = Calendar.getInstance()
        val tasks = viewModel.tasks.value ?: mutableListOf()

        // Если редактируем существующую задачу, заполняем поля
        if (editIndex != null && editIndex < tasks.size) {
            val existingTask = tasks[editIndex]
            taskInput.setText(existingTask.title)

            // Парсинг и установка даты
            val parts = existingTask.date.split("/")
            if (parts.size >= 3) {
                val yearStr = parts[2]
                val fullYear = if (yearStr.length == 2) "20$yearStr" else yearStr
                dateText.setText("${parts[0]}/${parts[1]}/$fullYear")
                try {
                    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    val date = sdf.parse("${parts[0]}/${parts[1]}/$fullYear")
                    if (date != null) calendar.time = date
                } catch (_: Exception) {}
            }
        } else {
            // Для новой задачи устанавливаем текущую дату
            dateText.setText(SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(calendar.time))
        }

        // Открытие DatePicker при клике на поле даты
        dateText.setOnClickListener {
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    dateText.setText(String.format("%02d/%02d/%04d", day, month + 1, year))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // Сохранение задачи
        saveButton.setOnClickListener {
            val taskText = taskInput.text.toString().trim()
            val fullDate = dateText.text.toString()
            if (taskText.isNotEmpty()) {
                if (editIndex != null && editIndex < tasks.size) {
                    // Обновление существующей задачи
                    val updatedTask = tasks[editIndex].copy(title = taskText, date = fullDate)
                    viewModel.updateTask(editIndex, updatedTask)
                } else {
                    // Добавление новой задачи
                    val newTask = TasksViewModel.TaskItem(
                        UUID.randomUUID().toString(),
                        taskText,
                        fullDate,
                        false
                    )
                    viewModel.addTask(newTask)
                }
                dialog.dismiss()
            }
        }

        // Закрытие диалога
        closeButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}