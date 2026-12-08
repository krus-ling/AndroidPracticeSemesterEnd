package ru.urfu.android.practice_semester_end.events.impl.data.repository

import kotlin.time.Duration.Companion.minutes
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.urfu.android.practice_semester_end.events.impl.data.api.EventsApi
import ru.urfu.android.practice_semester_end.events.impl.data.mapper.toEvent
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event
import ru.urfu.android.practice_semester_end.events.impl.domain.repository.EventsRepository

class EventsRepositoryImpl(
    private val api: EventsApi,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) : EventsRepository {
    private val mutex = Mutex()
    private var cache: CachedEvents? = null

    override suspend fun getEvents(): List<Event> = mutex.withLock {
        val cached = cache
        if (cached != null && cached.loadedAt.elapsedNow() < CACHE_TTL) {
            return@withLock cached.events
        }

        val events = api.getEvents().map { it.toEvent() }
        cache = CachedEvents(events, timeSource.markNow())
        events
    }

    private data class CachedEvents(
        val events: List<Event>,
        val loadedAt: TimeMark,
    )

    private companion object {
        val CACHE_TTL = 5.minutes
    }
}
