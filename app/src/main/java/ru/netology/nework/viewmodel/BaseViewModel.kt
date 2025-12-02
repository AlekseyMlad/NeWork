package ru.netology.nework.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import ru.netology.nework.dto.DisplayableItem
import ru.netology.nework.dto.FeedItem
import ru.netology.nework.error.AppError
import ru.netology.nework.model.FeedModelState
import ru.netology.nework.repository.FeedRepository
import ru.netology.nework.util.SingleLiveEvent



abstract class BaseViewModel<T : FeedItem, R : FeedRepository<T>>(
    protected val repository: R,
    private val mapper: (T) -> DisplayableItem
) : ViewModel() {

    protected val _data = MutableLiveData(FeedModelState())
    val data: LiveData<FeedModelState> = _data

    init {
        viewModelScope.launch {
            repository.data.collectLatest {
                _data.value = FeedModelState(items = it.map(mapper), empty = it.isEmpty())
            }
        }
    }

    open fun load(id: Long = 0) {
        viewModelScope.launch {
            _data.value = _data.value?.copy(loading = true)
            try {
                repository.getAll()
                _data.value = _data.value?.copy(loading = false)
            } catch (e: Exception) {
                _data.value = _data.value?.copy(loading = false)
                _errorEvent.value = AppError.from(e)
            }
        }
    }

    fun likeById(id: Long) = performUpdate(
        action = { repository.likeById(id) },
        update = { _, likedItem -> update(likedItem) }
    )

    fun unlikeById(id: Long) = performUpdate(
        action = { repository.unlikeById(id) },
        update = { _, unlikedItem -> update(unlikedItem) }
    )

    fun removeById(id: Long) = performAction { repository.removeById(id) }

    private fun update(item: T): List<DisplayableItem> {
        return data.value?.items.orEmpty().map {
            if (it.id == item.id) {
                mapper(item)
            } else {
                it
            }
        }
    }

    private fun performAction(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (e: Exception) {
                _errorEvent.value = AppError.from(e)
            }
        }
    }

    protected fun <U> performUpdate(
        action: suspend () -> U,
        update: (List<DisplayableItem>, U) -> List<DisplayableItem>
    ) {
        viewModelScope.launch {
            try {
                val result = action()
                _data.value = _data.value?.copy(items = update(_data.value?.items.orEmpty(), result))
            } catch (e: Exception) {
                _errorEvent.value = AppError.from(e)
            }
        }
    }

    protected val _errorEvent = SingleLiveEvent<AppError>()
    val errorEvent: LiveData<AppError> = _errorEvent
}
