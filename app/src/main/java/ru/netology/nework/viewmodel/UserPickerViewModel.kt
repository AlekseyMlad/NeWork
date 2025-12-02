package ru.netology.nework.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import ru.netology.nework.dto.UserResponse
import ru.netology.nework.error.AppError
import ru.netology.nework.model.FeedModelState
import ru.netology.nework.repository.UserRepository
import javax.inject.Inject

@HiltViewModel
class UserPickerViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _data = MutableLiveData<List<UserResponse>>()
    val data: LiveData<List<UserResponse>> = _data

    private val _dataState = MutableLiveData<FeedModelState>()
    val dataState: LiveData<FeedModelState> = _dataState

    private val _selectedUserIds = MutableLiveData<Set<Long>>(emptySet())
    val selectedUserIds: LiveData<Set<Long>> = _selectedUserIds

    init {
        loadUsers()
    }

    private fun loadUsers() = viewModelScope.launch {
        try {
            _dataState.value = FeedModelState(loading = true)
            val users = userRepository.getAllUsers()
            _data.value = users
            _dataState.value = FeedModelState()
        } catch (e: Exception) {
            _dataState.value = FeedModelState(error = AppError.from(e))
        }
    }

    fun toggleUserSelection(user: UserResponse) {
        val currentSelected = _selectedUserIds.value.orEmpty().toMutableSet()
        if (currentSelected.contains(user.id)) {
            currentSelected.remove(user.id)
        } else {
            currentSelected.add(user.id)
        }
        _selectedUserIds.value = currentSelected
    }

    fun getSelectedIds(): LongArray {
        return selectedUserIds.value.orEmpty().toLongArray()
    }
}