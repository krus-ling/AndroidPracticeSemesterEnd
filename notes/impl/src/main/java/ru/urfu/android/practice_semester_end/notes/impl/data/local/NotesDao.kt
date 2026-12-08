package ru.urfu.android.practice_semester_end.notes.impl.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface NotesDao {
    @Query("SELECT * FROM notes ORDER BY id DESC")
    fun getAll(): Flow<List<NoteEntity>>

    @Insert
    suspend fun insert(note: NoteEntity)

    @Query("SELECT DISTINCT imagePath FROM notes WHERE imagePath IS NOT NULL")
    suspend fun getImagePaths(): List<String>

    @Query("DELETE FROM notes")
    suspend fun deleteAll()

    @Transaction
    suspend fun clearNotes(): List<String> {
        val imagePaths = getImagePaths()
        deleteAll()
        return imagePaths
    }
}
