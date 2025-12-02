package ru.netology.nework.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import ru.netology.nework.dto.Attachment
import ru.netology.nework.dto.AttachmentType
import ru.netology.nework.dto.Post
import ru.netology.nework.model.MediaModel
import ru.netology.nework.repository.PostRepository
import javax.inject.Inject
import ru.netology.nework.error.AppError

private val empty = Post(
    id = 0,
    authorId = 0,
    author = "",
    content = "",
    published = "",
)

private val noMedia = MediaModel()

@HiltViewModel
class NewPostViewModel @Inject constructor(
    private val repository: PostRepository,
) : BaseNewViewModel() {

    private val _post = MutableLiveData(empty)
    val edited: LiveData<Post> = _post

    private val _postCreated = MutableLiveData<Unit>()
    val postCreated: LiveData<Unit> = _postCreated

    private val _postCreationFailed = MutableLiveData<AppError>()
    val postCreationFailed: LiveData<AppError> = _postCreationFailed

    fun loadPost(postId: Long) {
        viewModelScope.launch {
            try {
                val post = repository.getById(postId)
                _post.value = post
            } catch (e: Exception) {
                _postCreationFailed.value = AppError.from(e)
            }
        }
    }

    override fun save() {
        edited.value?.let { post ->
            viewModelScope.launch {
                try {
                    media.value?.file?.let {
                        val mediaBody = repository.saveMedia(
                            MultipartBody.Part.createFormData("file", it.name, it.asRequestBody())
                        )
                        repository.save(post.copy( attachment = Attachment(mediaBody.url, media.value?.type ?: AttachmentType.IMAGE)))
                    } ?: repository.save(post)

                    _postCreated.value = Unit
                } catch (e: Exception) {
                    _postCreationFailed.value = AppError.from(e)
                }
            }
        }
    }

    fun clearCoordinates() {
        _post.value = edited.value?.copy()
    }

    fun changeContent(content: String) {
        val text = content.trim()
        if (edited.value?.content == text) {
            return
        }
        _post.value = (edited.value ?: empty).copy(content = text)
    }

    fun setCoordinates(lat: Double, long: Double) {
        _post.value = edited.value?.copy( coords = ru.netology.nework.dto.Coordinates(lat, long),)
    }

    fun setMentioned(userIds: List<Long>?) {
        _post.value = edited.value?.copy(mentionIds = userIds?.toSet() ?: emptySet())
    }
}
