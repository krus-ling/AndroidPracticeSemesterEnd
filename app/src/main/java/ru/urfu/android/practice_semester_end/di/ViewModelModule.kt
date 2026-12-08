package ru.urfu.android.practice_semester_end.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import ru.urfu.android.practice_semester_end.events.api.EventCatalog
import ru.urfu.android.practice_semester_end.events.api.EventSummary
import ru.urfu.android.practice_semester_end.events.impl.domain.usecase.GetEventsUseCase
import ru.urfu.android.practice_semester_end.events.impl.presentation.EventsViewModel
import ru.urfu.android.practice_semester_end.notes.impl.domain.usecase.AddNoteUseCase
import ru.urfu.android.practice_semester_end.notes.impl.domain.usecase.GetNotesUseCase
import ru.urfu.android.practice_semester_end.notes.impl.presentation.AddNoteViewModel
import ru.urfu.android.practice_semester_end.notes.impl.presentation.NotesViewModel

val viewModelModule = module {
    single { GetEventsUseCase(get()) }
    single<EventCatalog> {
        val getEvents = get<GetEventsUseCase>()
        EventCatalog { getEvents().map { event -> EventSummary(event.id, event.title) } }
    }
    single { GetNotesUseCase(get()) }
    single { AddNoteUseCase(get()) }
    viewModelOf(::EventsViewModel)
    viewModelOf(::NotesViewModel)
    viewModelOf(::AddNoteViewModel)
}
