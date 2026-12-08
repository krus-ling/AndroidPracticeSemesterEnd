package ru.urfu.android.practice_semester_end.events.impl.data.mapper

import ru.urfu.android.practice_semester_end.events.impl.data.api.dto.EventDto
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event

fun EventDto.toEvent(): Event = Event(
    id = id,
    title = title,
    details = details,
    time = time,
)
