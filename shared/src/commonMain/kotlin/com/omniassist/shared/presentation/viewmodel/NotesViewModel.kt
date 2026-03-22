package com.omniassist.shared.presentation.viewmodel

import com.omniassist.shared.domain.model.Note
import com.omniassist.shared.domain.usecase.DeleteNoteUseCase
import com.omniassist.shared.domain.usecase.ObserveNotesUseCase
import com.omniassist.shared.domain.usecase.SearchNotesUseCase
import com.omniassist.shared.domain.usecase.UpsertNoteUseCase
import com.omniassist.shared.presentation.SharedViewModel
import com.omniassist.shared.util.TimeProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class NoteEditorState(
    val id: String? = null,
    val title: String = "",
    val content: String = "",
    val folder: String = "Inbox",
    val tags: String = "",
    val isPinned: Boolean = false,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isMono: Boolean = false,
    val error: String? = null,
    val isOpen: Boolean = false
)

data class NotesUiState(
    val notes: List<Note> = emptyList(),
    val searchQuery: String = "",
    val filteredNotes: List<Note> = emptyList(),
    val editor: NoteEditorState = NoteEditorState()
)

class NotesViewModel(
    private val observeNotes: ObserveNotesUseCase,
    private val searchNotes: SearchNotesUseCase,
    private val upsertNote: UpsertNoteUseCase,
    private val deleteNote: DeleteNoteUseCase
) : SharedViewModel() {
    private val _state = MutableStateFlow(NotesUiState())
    val state: StateFlow<NotesUiState> = _state

    init {
        viewModelScope.launch {
            observeNotes().collect { notes ->
                val sorted = notes.sortedWith(
                    compareByDescending<Note> { it.isPinned }.thenByDescending { it.updatedAt }
                )
                _state.update { it.copy(notes = sorted, filteredNotes = filterNotes(it.searchQuery, sorted)) }
            }
        }
    }

    fun updateQuery(query: String) {
        _state.update {
            it.copy(
                searchQuery = query,
                filteredNotes = filterNotes(query, it.notes)
            )
        }
        if (query.isNotBlank()) {
            viewModelScope.launch {
                val results = searchNotes(query)
                _state.update { state -> state.copy(filteredNotes = filterNotes(query, results)) }
            }
        }
    }

    fun openNewNote() {
        _state.update { it.copy(editor = NoteEditorState(isOpen = true)) }
    }

    fun openEditNote(note: Note) {
        _state.update {
            it.copy(
                editor = NoteEditorState(
                    id = note.id,
                    title = note.title,
                    content = note.content,
                    folder = note.folder ?: "Inbox",
                    tags = note.tags.joinToString(","),
                    isPinned = note.isPinned,
                    isOpen = true
                )
            )
        }
    }

    fun dismissEditor() {
        _state.update { it.copy(editor = NoteEditorState()) }
    }

    fun updateTitle(value: String) {
        _state.update { it.copy(editor = it.editor.copy(title = value, error = null)) }
    }

    fun updateContent(value: String) {
        _state.update { it.copy(editor = it.editor.copy(content = value, error = null)) }
    }

    fun updateFolder(value: String) {
        _state.update { it.copy(editor = it.editor.copy(folder = value, error = null)) }
    }

    fun updateTags(value: String) {
        _state.update { it.copy(editor = it.editor.copy(tags = value, error = null)) }
    }

    fun togglePinned() {
        _state.update { it.copy(editor = it.editor.copy(isPinned = !it.editor.isPinned)) }
    }

    fun toggleBold() {
        _state.update { it.copy(editor = it.editor.copy(isBold = !it.editor.isBold)) }
    }

    fun toggleItalic() {
        _state.update { it.copy(editor = it.editor.copy(isItalic = !it.editor.isItalic)) }
    }

    fun toggleMono() {
        _state.update { it.copy(editor = it.editor.copy(isMono = !it.editor.isMono)) }
    }

    fun saveNote() {
        val editor = _state.value.editor
        val title = editor.title.trim()
        val content = editor.content.trim()
        if (title.isBlank() && content.isBlank()) {
            _state.update { it.copy(editor = editor.copy(error = "Add a title or content.")) }
            return
        }
        val tags = editor.tags.split(",").map { it.trim() }.filter { it.isNotBlank() }
        val note = Note(
            id = editor.id ?: "note-${Random.nextInt(100000)}",
            title = if (title.isBlank()) "Untitled" else title,
            content = content,
            updatedAt = TimeProvider.nowMillis(),
            tags = tags,
            folder = editor.folder,
            isPinned = editor.isPinned
        )
        viewModelScope.launch {
            upsertNote(note)
            dismissEditor()
        }
    }

    fun togglePin(note: Note) {
        viewModelScope.launch {
            upsertNote(note.copy(isPinned = !note.isPinned))
        }
    }

    fun removeNote(note: Note) {
        viewModelScope.launch { deleteNote(note.id) }
    }

    private fun filterNotes(query: String, notes: List<Note>): List<Note> {
        if (query.isBlank()) return notes
        val lower = query.lowercase()
        return notes.filter {
            it.title.lowercase().contains(lower) || it.content.lowercase().contains(lower)
        }
    }
}
