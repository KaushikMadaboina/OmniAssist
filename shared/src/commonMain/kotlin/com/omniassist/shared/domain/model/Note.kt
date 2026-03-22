package com.omniassist.shared.domain.model

data class Note(
    val id: String,
    val title: String,
    val content: String,
    val updatedAt: Long,
    val tags: List<String>,
    val folder: String?,
    val isPinned: Boolean
)
