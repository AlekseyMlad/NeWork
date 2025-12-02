package ru.netology.nework.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import ru.netology.nework.dto.Event
import ru.netology.nework.repository.EventRepository
import javax.inject.Inject
import ru.netology.nework.error.AppError
import kotlinx.coroutines.Dispatchers
import androidx.lifecycle.asLiveData

@HiltViewModel
class EventDetailsViewModel @Inject constructor(
    private val eventRepository: EventRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val eventId = savedStateHandle.get<Long>("eventId") ?: 0L

    val data: LiveData<Event> = eventRepository.dataById(eventId)
        .asLiveData(Dispatchers.Default)

    private val _error = MutableLiveData<AppError>()
    val error: LiveData<AppError> = _error

    init {
        loadEvent()
    }

    fun loadEvent() = viewModelScope.launch {
        try {
            eventRepository.getById(eventId)
        } catch (e: Exception) {
            _error.value = AppError.from(e)
        }
    }
}
