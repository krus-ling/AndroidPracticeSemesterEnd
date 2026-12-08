package ru.urfu.android.practice_semester_end.events.impl.presentation

import android.content.Context
import androidx.annotation.MainThread
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event
import ru.urfu.android.practice_semester_end.events.impl.domain.usecase.GetEventsUseCase
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.EventsViewState
import java.io.IOException

class EventsViewModel(
    private val getEvents: GetEventsUseCase,
    private val appContext: Context,
) : ViewModel() {

    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events.asStateFlow()

    private val _viewState = MutableStateFlow(EventsViewState.Loading)
    val viewState: StateFlow<EventsViewState> = _viewState.asStateFlow()

    private var loadJob: Job? = null
    private val notifier = SimpleEventNotifier(appContext)
    private val demoEvents = listOf(
        Event(
            id = 1L,
            title = "Демо-событие",
            details = "Проверка локального уведомления",
            time = "2026-12-09T19:00:00",
        ),
    )

    @MainThread
    fun refresh(canAccessEvents: Boolean) {
        if (!canAccessEvents) {
            loadJob?.cancel()
            _events.value = demoEvents
            _viewState.value = EventsViewState.Loaded
            return
        }
        if (loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            _viewState.value = EventsViewState.Loading
            try {
                _events.value = getEvents()
                _viewState.value = EventsViewState.Loaded
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _events.value = demoEvents
                _viewState.value = if (e is IOException) {
                    EventsViewState.ConnectionError
                } else {
                    EventsViewState.LoadError
                }
            }
        }
    }

    fun onScheduleDemoNotification(event: Event) {
        viewModelScope.launch {
            delay(5_000L)
            notifier.showNotification(event)
        }
    }
}
