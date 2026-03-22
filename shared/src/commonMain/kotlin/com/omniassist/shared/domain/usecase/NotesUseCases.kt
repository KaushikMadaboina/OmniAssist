package com.omniassist.shared.domain.usecase

import com.omniassist.shared.domain.model.Note
import com.omniassist.shared.domain.repository.NotesRepository
import kotlinx.coroutines.flow.Flow

class ObserveNotesUseCase(private val repository: NotesRepository) {
    operator fun invoke(): Flow<List<Note>> = repository.observeNotes()
}

class SearchNotesUseCase(private val repository: NotesRepository) {
    suspend operator fun invoke(query: String): List<Note> = repository.searchNotes(query)
}

class UpsertNoteUseCase(private val repository: NotesRepository) {
    suspend operator fun invoke(note: Note) = repository.upsertNote(note)
}

class DeleteNoteUseCase(private val repository: NotesRepository) {
    suspend operator fun invoke(id: String) = repository.deleteNote(id)
}
