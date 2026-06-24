package com.example.dialogpractice

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Адаптер для отображения списка заметок в RecyclerView
class NotesAdapter(
    private var notes: MutableList<NotesViewModel.NoteItem>,
    private val onNoteClick: (Int) -> Unit, // Callback для клика на заметку
    private val onNoteLongClick: (Int) -> Unit // Callback для долгого клика
) : RecyclerView.Adapter<NotesAdapter.NoteViewHolder>() {

    // ViewHolder для элемента заметки
    inner class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameText: TextView = view.findViewById(R.id.noteName)
        val contentText: TextView = view.findViewById(R.id.noteContent)
        val dateText: TextView = view.findViewById(R.id.noteDate)
        val divider: View = view.findViewById(R.id.noteDivider)

        init {
            // Обработка обычного клика
            view.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onNoteClick(position)
                }
            }

            // Обработка долгого клика
            view.setOnLongClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onNoteLongClick(position)
                    true
                } else {
                    false
                }
            }
        }
    }

    // Создание ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    // Привязка данных к ViewHolder
    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notes[position]
        holder.nameText.text = note.name
        holder.contentText.text = note.text
        holder.dateText.text = note.date

        // Скрытие разделителя для последнего элемента
        holder.divider.visibility = if (position == notes.size - 1) View.GONE else View.VISIBLE
    }

    // Возврат количества элементов
    override fun getItemCount() = notes.size

    // Обновление списка заметок
    fun updateNotes(newNotes: List<NotesViewModel.NoteItem>) {
        notes.clear()
        notes.addAll(newNotes)
        notifyDataSetChanged()
    }
}