package com.example.dialogpractice

import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Адаптер для отображения списка задач в RecyclerView
class TasksAdapter(
    private var tasks: MutableList<TasksViewModel.TaskItem>,
    private var isEditMode: Boolean, // Режим редактирования
    private val onTaskClick: (TasksViewModel.TaskItem) -> Unit, // Клик на чекбокс
    private val onTaskEdit: (Int) -> Unit, // Редактирование задачи
    private val onTaskDelete: (Int) -> Unit // Удаление задачи
) : RecyclerView.Adapter<TasksAdapter.TaskViewHolder>() {

    // ViewHolder для элемента задачи
    inner class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val taskTitle: TextView = view.findViewById(R.id.taskTitle)
        val taskDateDay: TextView = view.findViewById(R.id.taskDateDay)
        val taskDateMonth: TextView = view.findViewById(R.id.taskDateMonth)
        val taskCheckbox: TextView = view.findViewById(R.id.taskCheckbox)
        val deleteButton: ImageButton = view.findViewById(R.id.deleteButton)
        val editButton: ImageButton = view.findViewById(R.id.editTaskButton)
        val divider: View = view.findViewById(R.id.taskDivider)
    }

    // Создание ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    // Привязка данных к ViewHolder
    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]

        holder.taskTitle.text = task.title

        // Разделение даты на день и месяц/год
        val dateParts = task.date.split("/")
        if (dateParts.size >= 3) {
            holder.taskDateDay.text = dateParts[0]
            holder.taskDateMonth.text = "${dateParts[1]}/${dateParts[2]}"
        }

        // Настройка внешнего вида чекбокса
        val drawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 8 * holder.itemView.context.resources.displayMetrics.density
            setStroke((3 * holder.itemView.context.resources.displayMetrics.density).toInt(),
                android.graphics.Color.parseColor("#C8B5E0"))
            setColor(if (task.completed)
                android.graphics.Color.parseColor("#D896E8")
            else
                android.graphics.Color.parseColor("#F5EDFF"))
        }
        holder.taskCheckbox.background = drawable

        // Зачеркивание текста для выполненных задач
        if (task.completed) {
            holder.taskTitle.paintFlags = holder.taskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.taskTitle.paintFlags = holder.taskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        // Переключение состояния задачи
        holder.taskCheckbox.setOnClickListener {
            onTaskClick(task)
        }

        // Видимость кнопок в зависимости от режима редактирования
        holder.deleteButton.visibility = if (isEditMode) View.VISIBLE else View.GONE
        holder.editButton.visibility = if (isEditMode) View.VISIBLE else View.GONE
        holder.taskCheckbox.visibility = if (isEditMode) View.GONE else View.VISIBLE

        // Скрытие разделителя для последнего элемента
        holder.divider.visibility = if (position == tasks.size - 1) View.GONE else View.VISIBLE

        // Обработчики кликов на кнопки
        holder.deleteButton.setOnClickListener {
            onTaskDelete(position)
        }

        holder.editButton.setOnClickListener {
            onTaskEdit(position)
        }
    }

    // Возврат количества элементов
    override fun getItemCount() = tasks.size

    // Обновление режима редактирования
    fun updateEditMode(editMode: Boolean) {
        isEditMode = editMode
        notifyDataSetChanged()
    }

    // Обновление списка задач
    fun updateTasks(newTasks: List<TasksViewModel.TaskItem>) {
        tasks.clear()
        tasks.addAll(newTasks)
        notifyDataSetChanged()
    }
}