package ru.netology.nework.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import ru.netology.nework.dto.Post
import ru.netology.nework.repository.PostRepository
import javax.inject.Inject
import ru.netology.nework.error.AppError
import kotlinx.coroutines.Dispatchers
import androidx.lifecycle.asLiveData

@HiltViewModel
class PostDetailsViewModel @Inject constructor(
    private val postRepository: PostRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val postId = savedStateHandle.get<Long>("postId") ?: 0L

    val data: LiveData<Post> = postRepository.dataById(postId)
        .asLiveData(Dispatchers.Default)

    private val _error = MutableLiveData<AppError>()
    val error: LiveData<AppError> = _error

    init {
        loadPost()
    }

    fun loadPost() = viewModelScope.launch {
        try {
            postRepository.getById(postId)
        } catch (e: Exception) {
            _error.value = AppError.from(e)
        }
    }
}
