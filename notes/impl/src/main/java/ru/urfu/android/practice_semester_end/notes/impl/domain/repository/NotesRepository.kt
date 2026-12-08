package ru.urfu.android.practice_semester_end.notes.impl.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.urfu.android.practice_semester_end.events.api.EventSummary
import ru.urfu.android.practice_semester_end.notes.impl.domain.model.Note

interface NotesRepository {
    fun getNotes(): Flow<List<Note>>
    suspend fun addNote(text: String, imagePath: String?, event: EventSummary? = null)
}

interface NotesRepository {
    fun getNotes(): Flow<List<Note>>
    suspend fun addNote(text: String, imagePath: String?, event: EventSummary? = null)
    suspend fun clearNotes()
}