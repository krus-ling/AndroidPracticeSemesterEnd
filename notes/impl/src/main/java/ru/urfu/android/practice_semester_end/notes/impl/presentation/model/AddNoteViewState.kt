package ru.urfu.android.practice_semester_end.notes.impl.presentation.model
import android.net.Uri
import ru.urfu.android.practice_semester_end.events.api.EventSummary

data class AddNoteViewState(
    val text: String = "",
    val imageUri: Uri? = null,
    val selectedEvent: EventSummary? = null,
    val eventLoadState: EventLoadState = EventLoadState.Loading,
    val isSaving: Boolean = false,
    val saveFailed: Boolean = false,
)

sealed interface EventLoadState {
    data object Loading : EventLoadState
    data class Loaded(val events: List<EventSummary>) : EventLoadState
    data object Failed : EventLoadState
}
