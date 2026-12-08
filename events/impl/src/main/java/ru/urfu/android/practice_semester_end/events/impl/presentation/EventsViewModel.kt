package ru.urfu.android.practice_semester_end.events.impl.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event
import ru.urfu.android.practice_semester_end.events.impl.domain.usecase.GetEventsUseCase

class EventsViewModel(
    private val getEvents: GetEventsUseCase,
    private val appContext: Context,
) : ViewModel() {

    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events.asStateFlow()

    private val notifier = SimpleEventNotifier(appContext)
    private val demoEvents = listOf(
        Event(
            id = 1L,
            title = "Демо-событие",
            details = "Проверка локального уведомления",
            time = "2026-12-09T19:00:00",
        )
    )

    suspend fun refresh(canAccessEvents: Boolean) {
        if (!canAccessEvents) {
            _events.value = demoEvents
            return
        }

        _events.value = try {
            getEvents()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            demoEvents
        }
    }

    fun onScheduleDemoNotification(event: Event) {
        viewModelScope.launch {
            delay(5_000L)
            notifier.showNotification(event)
        }
    }
}
