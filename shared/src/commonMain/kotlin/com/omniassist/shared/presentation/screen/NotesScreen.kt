@file:OptIn(ExperimentalLayoutApi::class)

package com.omniassist.shared.presentation.screen

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.omniassist.shared.domain.model.Note
import com.omniassist.shared.presentation.viewmodel.NoteEditorState
import com.omniassist.shared.presentation.viewmodel.NotesViewModel
import com.omniassist.shared.util.formatDate

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun NotesScreen(viewModel: NotesViewModel) {
    val state by viewModel.state.collectAsState()
    val list = state.filteredNotes

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = { viewModel.updateQuery(it) },
            label = { Text("Search notes") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )

        if (list.isEmpty()) {
            EmptyStateCard(
                title = "No notes yet",
                body = "Capture ideas, pin favorites, and organize with tags."
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(160.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(list, key = { it.id }) { note ->
                    NoteCard(
                        note = note,
                        onPin = { viewModel.togglePin(note) },
                        onEdit = { viewModel.openEditNote(note) }
                    )
                }
            }
        }
    }

    if (state.editor.isOpen) {
        NoteEditorDialog(
            editor = state.editor,
            onDismiss = viewModel::dismissEditor,
            onSave = viewModel::saveNote,
            onTitleChange = viewModel::updateTitle,
            onContentChange = viewModel::updateContent,
            onFolderChange = viewModel::updateFolder,
            onTagsChange = viewModel::updateTags,
            onToggleBold = viewModel::toggleBold,
            onToggleItalic = viewModel::toggleItalic,
            onToggleMono = viewModel::toggleMono,
            onTogglePinned = viewModel::togglePinned
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NoteCard(note: Note, onPin: () -> Unit, onEdit: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() }
            .animateContentSize(),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(note.title, style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = onPin) {
                    Icon(
                        Icons.Filled.PushPin,
                        contentDescription = null,
                        tint = if (note.isPinned) MaterialTheme.colorScheme.primary else Color.Gray
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                note.content,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 6,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                note.tags.forEach { tag ->
                    FilterChip(selected = false, onClick = {}, label = { Text(tag) })
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text("Updated ${formatDate(note.updatedAt)}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoteEditorDialog(
    editor: NoteEditorState,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onTitleChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onFolderChange: (String) -> Unit,
    onTagsChange: (String) -> Unit,
    onToggleBold: () -> Unit,
    onToggleItalic: () -> Unit,
    onToggleMono: () -> Unit,
    onTogglePinned: () -> Unit
) {
    val textStyle = TextStyle(
        fontWeight = if (editor.isBold) FontWeight.Bold else FontWeight.Normal,
        fontStyle = if (editor.isItalic) FontStyle.Italic else FontStyle.Normal,
        fontFamily = if (editor.isMono) FontFamily.Monospace else FontFamily.Default
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editor.id == null) "New Note" else "Edit Note") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = editor.title,
                    onValueChange = onTitleChange,
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = editor.isBold, onClick = onToggleBold, label = { Text("Bold") })
                    FilterChip(selected = editor.isItalic, onClick = onToggleItalic, label = { Text("Italic") })
                    FilterChip(selected = editor.isMono, onClick = onToggleMono, label = { Text("Mono") })
                }
                OutlinedTextField(
                    value = editor.content,
                    onValueChange = onContentChange,
                    label = { Text("Content") },
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    textStyle = textStyle
                )
                OutlinedTextField(
                    value = editor.folder,
                    onValueChange = onFolderChange,
                    label = { Text("Folder") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = editor.tags,
                    onValueChange = onTagsChange,
                    label = { Text("Tags (comma separated)") },
                    modifier = Modifier.fillMaxWidth()
                )
                FilterChip(
                    selected = editor.isPinned,
                    onClick = onTogglePinned,
                    label = { Text("Pin note") }
                )
                editor.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = { Button(onClick = onSave) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun EmptyStateCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
