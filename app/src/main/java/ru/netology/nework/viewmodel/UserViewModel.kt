package ru.netology.nework.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import ru.netology.nework.dto.DisplayableItem
import ru.netology.nework.repository.UserRepository
import ru.netology.nework.error.AppError
import ru.netology.nework.util.SingleLiveEvent
import javax.inject.Inject
import ru.netology.nework.model.FeedModelState

@HiltViewModel
class UserViewModel @Inject constructor(
    private val repository: UserRepository
) : ViewModel() {

    protected val _data = MutableLiveData(FeedModelState())
    val data: LiveData<FeedModelState> = _data

    protected val _errorEvent = SingleLiveEvent<AppError>()
    val errorEvent: LiveData<AppError> = _errorEvent

    init {
        load(0L) // Load with a dummy ID, or handle appropriately
    }

    fun load(id: Long) = loadData(
        loader = repository::getAllUsers,
        mapper = { ru.netology.nework.dto.UserItem(it) }
    )

    fun likeById(id: Long) {}

    fun unlikeById(id: Long) {}

    fun removeById(id: Long) {}

    private fun <T> loadData(
        loader: suspend () -> List<T>,
        mapper: (T) -> DisplayableItem
    ) {
        viewModelScope.launch {
            _data.value = FeedModelState(loading = true)
            try {
                val result = loader()
                _data.value = FeedModelState(items = result.map(mapper), empty = result.isEmpty())
            } catch (e: Exception) {
                _errorEvent.value = AppError.from(e)
            }
        }
    }
}