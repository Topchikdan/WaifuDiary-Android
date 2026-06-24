package com.example.dialogpractice

import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import java.text.SimpleDateFormat
import java.util.*

// Главный фрагмент с отображением времени, даты и списка задач
class HomeFragment : Fragment(R.layout.fragment_home) {

    // Общая ViewModel для управления задачами
    private val viewModel: TasksViewModel by activityViewModels()
    // Контейнер для списка задач
    private lateinit var tasksContainer: LinearLayout

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Форматы для времени и даты
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val dateFormat = SimpleDateFormat("dd", Locale.getDefault())
        val monthFormat = SimpleDateFormat("MMMM, yyyy", Locale.ENGLISH)

        val currentTime = Date()

        // Установка текущего времени и даты
        view.findViewById<TextView>(R.id.timeText).text = timeFormat.format(currentTime)
        view.findViewById<TextView>(R.id.dateNumber).text = dateFormat.format(currentTime)
        view.findViewById<TextView>(R.id.dateMonth).text = monthFormat.format(currentTime)

        tasksContainer = view.findViewById(R.id.tasksContainer)
        val todayTasksCount = view.findViewById<TextView>(R.id.todayTasksCount)

        // Наблюдение за изменениями списка задач
        viewModel.tasks.observe(viewLifecycleOwner) { tasks ->
            todayTasksCount.text = "Today's Tasks: ${tasks.size}"
            updateTasksUI(tasks)
        }
    }

    // Обновление UI списка задач
    private fun updateTasksUI(tasks: List<TasksViewModel.TaskItem>) {
        // Очистка контейнера
        tasksContainer.removeAllViews()

        tasks.forEachIndexed { index, task ->
            // Создание горизонтального контейнера для задачи
            val taskRow = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                val taskHeight = (50 * resources.displayMetrics.density).toInt()
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    taskHeight
                ).apply {
                    setMargins(0, 8, 0, 8)
                }
            }

            // TextView с названием задачи
            val textView = TextView(requireContext()).apply {
                text = task.title
                textSize = 22f
                typeface = ResourcesCompat.getFont(requireContext(), R.font.comfortaa_regular)
                setTextColor(0xFFCD79BF.toInt())
                maxLines = 2
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    1f
                )

                // Зачеркивание текста для выполненных задач
                if (task.completed) {
                    paintFlags = paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                }

                // Переключение состояния задачи по клику
                setOnClickListener {
                    viewModel.toggleTaskCompletion(task.id)
                }
            }

            // Кастомный чекбокс
            val checkbox = View(requireContext()).apply {
                val size = 32
                val sizeInPx = (size * resources.displayMetrics.density).toInt()
                layoutParams = LinearLayout.LayoutParams(sizeInPx, sizeInPx).apply {
                    setMargins((16 * resources.displayMetrics.density).toInt(), 0, 0, 0)
                }

                // Настройка внешнего вида чекбокса
                val drawable = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 8 * resources.displayMetrics.density
                    setStroke((3 * resources.displayMetrics.density).toInt(), 0xFFC8B5E0.toInt())
                    setColor(if (task.completed) 0xFFD896E8.toInt() else 0xFFF5EDFF.toInt())
                }
                background = drawable

                // Клик на чекбокс = клик на текст
                setOnClickListener {
                    textView.performClick()
                }
            }

            // Добавление элементов в строку задачи
            taskRow.addView(textView)
            taskRow.addView(checkbox)
            tasksContainer.addView(taskRow)

            // Разделитель между задачами
            if (index < tasks.size - 1) {
                val divider = View(requireContext()).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        (2 * resources.displayMetrics.density).toInt()
                    ).apply {
                        setMargins(0, 6, 0, 6)
                    }
                    setBackgroundColor(0xFFCBCEFF.toInt())
                }
                tasksContainer.addView(divider)
            }
        }
    }
}