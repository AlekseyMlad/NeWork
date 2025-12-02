package ru.netology.nework.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import ru.netology.nework.auth.AppAuth
import ru.netology.nework.dto.UserResponse
import ru.netology.nework.repository.UserRepository
import javax.inject.Inject
import ru.netology.nework.error.AppError

@HiltViewModel
class UserDetailsViewModel @Inject constructor(
    private val repository: UserRepository,
    private val appAuth: AppAuth,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _user = MutableLiveData<UserResponse>()
    val user: LiveData<UserResponse> = _user

    private val _error = MutableLiveData<AppError>()
    val error: LiveData<AppError> = _error

    val userId: Long = savedStateHandle.get("userId") ?: 0L

    init {
        viewModelScope.launch {
            try {
                val user = repository.getUserById(userId)
                _user.value = user
            } catch (e: Exception) {
                _error.value = AppError.from(e)
            }
        }
    }

    fun isCurrentUser(userId: Long): Boolean {
        return appAuth.authState.value.id == userId
    }
}
