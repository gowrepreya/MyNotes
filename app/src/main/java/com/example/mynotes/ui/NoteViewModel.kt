package com.example.mynotes.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.mynotes.data.AppDatabase
import com.example.mynotes.data.Note
import com.example.mynotes.repository.NoteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NoteViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).noteDao()
    private val repo = NoteRepository(dao)

    val notes = repo.getAllNotes().asLiveData()

    fun add(title: String, content: String, onDone: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repo.insert(Note(title = title, content = content))
                onDone(true)
            } catch (e: Exception) {
                onDone(false)
            }
        }
    }

    fun update(note: Note, onDone: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repo.update(note)
                onDone(true)
            } catch (e: Exception) {
                onDone(false)
            }
        }
    }

    fun delete(note: Note, onDone: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repo.delete(note)
                onDone(true)
            } catch (e: Exception) {
                onDone(false)
            }
        }
    }
}
