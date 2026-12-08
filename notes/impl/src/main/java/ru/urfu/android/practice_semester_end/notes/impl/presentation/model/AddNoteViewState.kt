package ru.urfu.android.practice_semester_end.notes.impl.presentation.model
import android.net.Uri

data class AddNoteViewState(
    val text: String = "",
    val imageUri: Uri? = null,
)
