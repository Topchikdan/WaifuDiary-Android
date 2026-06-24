package com.example.dialogpractice

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

// ViewModel для управления списком заметок
class NotesViewModel : ViewModel() {

    // Приватный изменяемый список заметок с начальными данными
    private val _notes = MutableLiveData<MutableList<NoteItem>>(mutableListOf(
        NoteItem("1", "<Name>", "Lorem Ipsum Dolor Sit Amet, Consectetur Adipiscing Elit. Volutpat Eget Massa Donec Adipiscing Imperdiet Nibh Non Nisi Dignissim...", "29/09/22 12:27"),
        NoteItem("2", "<Name>", "Lorem Ipsum Dolor Sit Amet, Consectetur Adipiscing Elit. Volutpat Eget Massa Donec Adipiscing Imperdiet Nibh Non Nisi Dignissim...", "29/09/22 12:27"),
        NoteItem("3", "<Name>", "Lorem Ipsum Dolor Sit Amet, Consectetur Adipiscing Elit. Volutpat Eget Massa Donec Adipiscing Imperdiet Nibh Non Nisi Dignissim...", "29/09/22 12:27")
    ))

    // Публичный неизменяемый доступ к списку заметок
    val notes: LiveData<MutableList<NoteItem>> = _notes

    // Добавление новой заметки в начало списка
    fun addNote(note: NoteItem) {
        val currentList = _notes.value ?: mutableListOf()
        currentList.add(0, note)
        _notes.value = currentList
    }

    // Обновление существующей заметки по позиции
    fun updateNote(position: Int, note: NoteItem) {
        val currentList = _notes.value ?: return
        if (position < currentList.size) {
            currentList[position] = note
            _notes.value = currentList
        }
    }

    // Удаление заметки по позиции
    fun deleteNote(position: Int) {
        val currentList = _notes.value ?: return
        if (position < currentList.size) {
            currentList.removeAt(position)
            _notes.value = currentList
        }
    }

    // Модель данных для заметки
    data class NoteItem(
        val id: String,
        val name: String,
        val text: String,
        val date: String
    )
}