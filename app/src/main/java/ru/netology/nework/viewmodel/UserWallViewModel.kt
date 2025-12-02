package ru.netology.nework.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import ru.netology.nework.dto.Post
import ru.netology.nework.dto.PostItem
import ru.netology.nework.error.AppError
import ru.netology.nework.repository.PostRepository
import ru.netology.nework.util.SingleLiveEvent
import javax.inject.Inject
import ru.netology.nework.model.FeedModelState

@HiltViewModel
class UserWallViewModel @Inject constructor(
    private val postRepository: PostRepository
) : ViewModel() {

    private val _data = MutableLiveData<FeedModelState>()
    val data: LiveData<FeedModelState> = _data

    private val _errorEvent = SingleLiveEvent<AppError>()
    val errorEvent: LiveData<AppError> = _errorEvent

    fun load(id: Long) {
        viewModelScope.launch {
            _data.value = FeedModelState(loading = true)
            try {
                val posts = postRepository.getWall(id)
                _data.value = FeedModelState(items = posts.map { PostItem(it) }, empty = posts.isEmpty())
            } catch (e: Exception) {
                _data.value = FeedModelState(error = AppError.from(e))
                _errorEvent.value = AppError.from(e)
            }
        }
    }

    fun likeById(id: Long) {
        viewModelScope.launch {
            try {
                val likedPost = postRepository.likeById(id)
                updatePostInList(likedPost)
            } catch (e: Exception) {
                _errorEvent.value = AppError.from(e)
            }
        }
    }

    fun unlikeById(id: Long) {
        viewModelScope.launch {
            try {
                val unlikedPost = postRepository.unlikeById(id)
                updatePostInList(unlikedPost)
            } catch (e: Exception) {
                _errorEvent.value = AppError.from(e)
            }
        }
    }

    fun removeById(id: Long) {
        viewModelScope.launch {
            try {
                postRepository.removeById(id)
                val updatedList = _data.value?.items.orEmpty().filter { it.id != id }
                _data.value = _data.value?.copy(items = updatedList, empty = updatedList.isEmpty())
            } catch (e: Exception) {
                _errorEvent.value = AppError.from(e)
            }
        }
    }

    private fun updatePostInList(post: Post) {
        val updatedList = _data.value?.items.orEmpty().map {
            if (it is PostItem && it.id == post.id) {
                PostItem(post)
            } else {
                it
            }
        }
        _data.value = _data.value?.copy(items = updatedList)
    }
}