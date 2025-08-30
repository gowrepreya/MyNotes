package com.example.mynotes.repository

import com.example.mynotes.data.Note
import com.example.mynotes.data.NoteDao
import kotlinx.coroutines.flow.Flow

class NoteRepository(private val noteDao: NoteDao) {

    // 🔹 Fetch all notes (Flow so ViewModel can observe changes)
    fun getAllNotes(): Flow<List<Note>> = noteDao.getAll()

    // 🔹 Insert note
    suspend fun insert(note: Note) = noteDao.insert(note)

    // 🔹 Update note
    suspend fun update(note: Note) = noteDao.update(note)

    // 🔹 Delete note
    suspend fun delete(note: Note) = noteDao.delete(note)
}
