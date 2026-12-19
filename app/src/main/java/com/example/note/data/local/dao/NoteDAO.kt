package com.example.note.data.local.dao

import androidx.room.*
import com.example.note.data.local.entities.Notes
import androidx.paging.PagingSource

@Dao
interface NoteDAO {
    @Insert
    suspend fun insertNote(note:Notes)

    @Update
    suspend fun updateNote(note:Notes)

    @Delete
    suspend fun deleteNote(notes:List<Notes>)

    @Query("SELECT * FROM Notes ORDER BY createdAt DESC")
    fun retrieveNotesInChunksOrderByCreatedAt(): PagingSource<Int,Notes>

    @Query("SELECT * FROM Notes ORDER BY lastUpdated DESC")
    fun retrieveNotesInChunksOrderByLastUpdated():PagingSource<Int,Notes>
}
