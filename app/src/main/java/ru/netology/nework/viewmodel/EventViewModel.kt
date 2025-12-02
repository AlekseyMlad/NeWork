package ru.netology.nework.viewmodel

import dagger.hilt.android.lifecycle.HiltViewModel
import ru.netology.nework.dto.Event
import ru.netology.nework.dto.EventItem
import ru.netology.nework.repository.EventRepository
import javax.inject.Inject

@HiltViewModel
class EventViewModel @Inject constructor(
    private val eventRepository: EventRepository
) : BaseViewModel<Event, EventRepository>(eventRepository, { EventItem(it) }) {

    fun participate(id: Long) = performUpdate(
        action = { eventRepository.participate(id) },
        update = { _, participatedEvent -> updateAndGetList(participatedEvent) }
    )

    fun unparticipate(id: Long) = performUpdate(
        action = { eventRepository.unparticipate(id) },
        update = { _, unparticipatedEvent -> updateAndGetList(unparticipatedEvent) }
    )

    private fun updateAndGetList(event: Event): List<ru.netology.nework.dto.DisplayableItem> {
        return data.value?.items.orEmpty().map {
            if (it is EventItem && it.event.id == event.id) {
                it.copy(event = event)
            } else {
                it
            }
        }
    }
}
