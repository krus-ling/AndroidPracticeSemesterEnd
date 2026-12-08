package ru.urfu.android.practice_semester_end.notes.impl.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.urfu.android.practice_semester_end.notes.impl.data.local.NoteEntity
import ru.urfu.android.practice_semester_end.notes.impl.data.local.NotesDao
import ru.urfu.android.practice_semester_end.notes.impl.data.mapper.toNote
import ru.urfu.android.practice_semester_end.notes.impl.domain.model.Note
import ru.urfu.android.practice_semester_end.notes.impl.domain.repository.NotesRepository

class NotesRepositoryImpl(
    private val dao: NotesDao,
) : NotesRepository {

    override fun getNotes(): Flow<List<Note>> =
        dao.getAll().map { notes -> notes.map { it.toNote() } }

    fun NoteEntity.toNote(): Note = Note(id = id, text = text, imagePath = imagePath)

    override suspend fun addNote(text: String, imagePath: String?) {
        dao.insert(NoteEntity(text = text, imagePath = imagePath))
    }
}
