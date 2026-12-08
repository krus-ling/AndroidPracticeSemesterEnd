package ru.urfu.android.practice_semester_end.notes.impl.domain.model

import ru.urfu.android.practice_semester_end.events.api.EventSummary

data class Note(
    val id: Long,
    val text: String,
    val imagePath: String? = null,
    val event: EventSummary? = null,
)
