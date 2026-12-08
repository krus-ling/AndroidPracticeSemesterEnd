package ru.urfu.android.practice_semester_end.notes.impl.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val imagePath: String? = null,
    @ColumnInfo(name = "event_id") val eventId: Long? = null,
    @ColumnInfo(name = "event_title") val eventTitle: String? = null,
)
