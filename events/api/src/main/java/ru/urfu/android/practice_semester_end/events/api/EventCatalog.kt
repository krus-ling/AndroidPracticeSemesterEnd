package ru.urfu.android.practice_semester_end.events.api

fun interface EventCatalog {
    suspend fun getEvents(): List<EventSummary>
}

data class EventSummary(
    val id: Long,
    val title: String,
)
