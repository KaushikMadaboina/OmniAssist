package com.omniassist.shared.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.omniassist.shared.db.OmniAssistDb
import com.omniassist.shared.domain.model.Note
import com.omniassist.shared.domain.repository.NotesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NotesRepositoryImpl(private val database: OmniAssistDb) : NotesRepository {
    override fun observeNotes(): Flow<List<Note>> {
        return database.notesQueries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { rows -> rows.map { it.toDomain() } }
    }

    override suspend fun searchNotes(query: String): List<Note> {
        val like = "%$query%"
        return database.notesQueries.search(like, like).executeAsList().map { it.toDomain() }
    }

    override suspend fun upsertNote(note: Note) {
        database.notesQueries.upsert(
            id = note.id,
            title = note.title,
            content = note.content,
            updatedAt = note.updatedAt,
            tags = note.tags.joinToString(","),
            folder = note.folder,
            pinned = if (note.isPinned) 1L else 0L
        )
    }

    override suspend fun deleteNote(id: String) {
        database.notesQueries.deleteById(id)
    }
}

private fun com.omniassist.shared.db.Notes.toDomain(): Note {
    val tags = tags?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
    return Note(
        id = id,
        title = title,
        content = content,
        updatedAt = updatedAt,
        tags = tags,
        folder = folder,
        isPinned = pinned == 1L
    )
}
