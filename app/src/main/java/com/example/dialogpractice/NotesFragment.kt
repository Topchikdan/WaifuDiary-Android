package com.example.dialogpractice

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.*

// Фрагмент для отображения и управления заметками
class NotesFragment : Fragment(R.layout.fragment_notes) {

    // Общая ViewModel для заметок
    private val viewModel: NotesViewModel by activityViewModels()
    private lateinit var adapter: NotesAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.notesRecyclerView)
        val addButton = view.findViewById<FloatingActionButton>(R.id.addNoteFab)

        // Инициализация адаптера с обработчиками кликов
        adapter = NotesAdapter(
            mutableListOf(),
            onNoteClick = { position ->
                showEditNoteDialog(position)
            },
            onNoteLongClick = { position ->
                showDeleteConfirmationDialog(position)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // Наблюдение за изменениями списка заметок
        viewModel.notes.observe(viewLifecycleOwner) { notes ->
            adapter.updateNotes(notes)
        }

        // Открытие диалога добавления новой заметки
        addButton.setOnClickListener {
            showAddNoteDialog()
        }
    }

    // Диалог для добавления новой заметки
    private fun showAddNoteDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_note, null)
        val dialog = android.app.AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        // Прозрачный фон диалога
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val nameInput = dialogView.findViewById<EditText>(R.id.noteNameInput)
        val textInput = dialogView.findViewById<EditText>(R.id.noteTextInput)
        val saveButton = dialogView.findViewById<ImageButton>(R.id.saveNoteButton)
        val deleteButton = dialogView.findViewById<ImageButton>(R.id.deleteNoteButton)
        val closeButton = dialogView.findViewById<FrameLayout>(R.id.closeNoteButton)

        // Текущая дата и время
        val currentDate = SimpleDateFormat("dd/MM/yy HH:mm", Locale.getDefault()).format(Date())

        // Сохранение новой заметки
        saveButton.setOnClickListener {
            val name = nameInput.text.toString().trim()
            val text = textInput.text.toString().trim()
            if (name.isNotEmpty() && text.isNotEmpty()) {
                val newNote = NotesViewModel.NoteItem(
                    UUID.randomUUID().toString(),
                    name,
                    text,
                    currentDate
                )
                viewModel.addNote(newNote)
                dialog.dismiss()
            }
        }

        // Очистка полей ввода
        deleteButton.setOnClickListener {
            nameInput.text?.clear()
            textInput.text?.clear()
        }

        // Закрытие диалога
        closeButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    // Диалог для редактирования существующей заметки
    private fun showEditNoteDialog(position: Int) {
        val notes = viewModel.notes.value ?: return
        if (position >= notes.size) return

        val existingNote = notes[position]

        val dialogView = layoutInflater.inflate(R.layout.dialog_add_note, null)
        val dialog = android.app.AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val nameInput = dialogView.findViewById<EditText>(R.id.noteNameInput)
        val textInput = dialogView.findViewById<EditText>(R.id.noteTextInput)
        val saveButton = dialogView.findViewById<ImageButton>(R.id.saveNoteButton)
        val deleteButton = dialogView.findViewById<ImageButton>(R.id.deleteNoteButton)
        val closeButton = dialogView.findViewById<FrameLayout>(R.id.closeNoteButton)

        // Заполнение полей существующими данными
        nameInput.setText(existingNote.name)
        textInput.setText(existingNote.text)

        // Сохранение изменений
        saveButton.setOnClickListener {
            val name = nameInput.text.toString().trim()
            val text = textInput.text.toString().trim()
            if (name.isNotEmpty() && text.isNotEmpty()) {
                val updatedNote = existingNote.copy(name = name, text = text)
                viewModel.updateNote(position, updatedNote)
                dialog.dismiss()
            }
        }

        // Очистка полей
        deleteButton.setOnClickListener {
            nameInput.text?.clear()
            textInput.text?.clear()
        }

        // Закрытие диалога
        closeButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    // Диалог подтверждения удаления заметки
    private fun showDeleteConfirmationDialog(position: Int) {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Delete Note")
            .setMessage("Are you sure you want to delete this note?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteNote(position)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}