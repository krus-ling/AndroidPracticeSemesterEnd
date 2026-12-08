package ru.urfu.android.practice_semester_end

import java.io.IOException
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TestTimeSource
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.urfu.android.practice_semester_end.events.impl.data.api.EventsApi
import ru.urfu.android.practice_semester_end.events.impl.data.api.dto.EventDto
import ru.urfu.android.practice_semester_end.events.impl.data.repository.EventsRepositoryImpl

class EventsRepositoryTest {
    @Test
    fun concurrentCallersShareARequestAndReuseItsResult() = runBlocking {
        val response = List(1_000) { index -> event(index.toLong() + 1) }
        val releaseResponse = CompletableDeferred<Unit>()
        val api = FakeEventsApi {
            releaseResponse.await()
            response
        }
        val repository = EventsRepositoryImpl(api)

        val first = async(start = CoroutineStart.UNDISPATCHED) { repository.getEvents() }
        val second = async(start = CoroutineStart.UNDISPATCHED) { repository.getEvents() }
        assertEquals(1, api.requests)
        releaseResponse.complete(Unit)

        assertEquals(response.map { it.id }, first.await().map { it.id })
        assertEquals(first.await(), second.await())
        assertEquals(first.await(), repository.getEvents())
        assertEquals(1, api.requests)
    }

    @Test
    fun cachedEventsAreReloadedAfterFiveMinutes() = runBlocking {
        val clock = TestTimeSource()
        val api = FakeEventsApi { request -> listOf(event(request.toLong())) }
        val repository = EventsRepositoryImpl(api, clock)

        assertEquals(1L, repository.getEvents().single().id)
        clock += 4.minutes
        assertEquals(1L, repository.getEvents().single().id)
        clock += 1.minutes
        assertEquals(2L, repository.getEvents().single().id)
        assertEquals(2, api.requests)
    }

    @Test
    fun failedRequestCanBeRetried() = runBlocking {
        val api = FakeEventsApi { request ->
            if (request == 1) throw IOException("Events unavailable")
            emptyList()
        }
        val repository = EventsRepositoryImpl(api)

        assertTrue(runCatching { repository.getEvents() }.exceptionOrNull() is IOException)
        assertTrue(repository.getEvents().isEmpty())
        assertTrue(repository.getEvents().isEmpty())
        assertEquals(2, api.requests)
    }

    private fun event(id: Long) = EventDto(id, "Event $id", "Details")

    private class FakeEventsApi(private val respond: suspend (Int) -> List<EventDto>) : EventsApi {
        var requests = 0
            private set

        override suspend fun getEvents(): List<EventDto> {
            requests++
            return respond(requests)
        }
    }
}
