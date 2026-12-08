package ru.urfu.android.practice_semester_end.notes.impl.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import ru.urfu.android.practice_semester_end.events.api.EventSummary
import ru.urfu.android.practice_semester_end.notes.impl.data.local.NoteEntity
import ru.urfu.android.practice_semester_end.notes.impl.data.local.NotesDao
import ru.urfu.android.practice_semester_end.notes.impl.data.mapper.toNote
import ru.urfu.android.practice_semester_end.notes.impl.domain.model.Note
import ru.urfu.android.practice_semester_end.notes.impl.domain.repository.NotesRepository
import java.io.File
import java.io.IOException
import java.nio.file.Files

class NotesRepositoryImpl(
    private val dao: NotesDao,
    private val filesDir: File,
) : NotesRepository {

    private val clearMutex = Mutex()
    private val pendingImagePaths = mutableSetOf<String>()

    override fun getNotes(): Flow<List<Note>> =
        dao.getAll().map { notes -> notes.map { it.toNote() } }

    override suspend fun addNote(text: String, imagePath: String?, event: EventSummary?) {
        dao.insert(NoteEntity(text = text, imagePath = imagePath, eventId = event?.id, eventTitle = event?.title))
    }

    override suspend fun clearNotes() {
        withContext(Dispatchers.IO + NonCancellable) {
            clearMutex.withLock {
                pendingImagePaths.addAll(dao.clearNotes())

                val imagePaths = pendingImagePaths.iterator()
                var deletionError: IOException? = null
                while (imagePaths.hasNext()) {
                    try {
                        deleteNoteImage(imagePaths.next())
                        imagePaths.remove()
                    } catch (exception: IOException) {
                        deletionError = exception
                    }
                }
                deletionError?.let { throw it }
            }
        }
    }

    private fun deleteNoteImage(path: String) {
        val image = File(path)
        if (image.parentFile?.canonicalFile == filesDir.canonicalFile && NOTE_IMAGE_NAME.matches(image.name)) {
            Files.deleteIfExists(image.toPath())
        }
    }

    private companion object {
        val NOTE_IMAGE_NAME = Regex("note_image_[0-9]+\\.jpg")
    }
}
