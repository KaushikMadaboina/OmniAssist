package com.omniassist.shared.domain.repository

import com.omniassist.shared.domain.model.Note
import kotlinx.coroutines.flow.Flow

interface NotesRepository {
    fun observeNotes(): Flow<List<Note>>
    suspend fun searchNotes(query: String): List<Note>
    suspend fun upsertNote(note: Note)
    suspend fun deleteNote(id: String)
}
