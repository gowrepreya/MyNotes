package com.example.mynotes.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow


@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY timestamp DESC")
    fun getAll(): Flow<List<Note>>


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: Note): Long


    @Update
    suspend fun update(note: Note)


    @Delete
    suspend fun delete(note: Note)
}