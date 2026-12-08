package ru.urfu.android.practice_semester_end.events.impl.domain.model

data class Event(
    val id: Long,
    val title: String,
    val details: String,
    val time: String? = null,
)
