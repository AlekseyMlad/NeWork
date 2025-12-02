package ru.netology.nework.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import ru.netology.nework.repository.JobRepository
import javax.inject.Inject
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import ru.netology.nework.error.AppError
import ru.netology.nework.util.SingleLiveEvent
import ru.netology.nework.model.FeedModelState

@HiltViewModel
class UserJobsViewModel @Inject constructor(
    private val repository: JobRepository
) : ViewModel() {

    protected val _data = MutableLiveData(FeedModelState())
    val data: LiveData<FeedModelState> = _data

    protected val _errorEvent = SingleLiveEvent<AppError>()
    val errorEvent: LiveData<AppError> = _errorEvent

    private var currentUserId: Long = 0L

    fun load(id: Long) {
        currentUserId = id
        viewModelScope.launch {
            _data.value = FeedModelState(loading = true)
            try {
                // This is a bit of a workaround as observeData is not ideal here, but preserves original logic
                viewModelScope.launch {
                    repository.getJobs(id).collectLatest {
                        _data.value = FeedModelState(items = it.map { ru.netology.nework.dto.JobItem(it) }, empty = it.isEmpty())
                    }
                }
                repository.loadJobs(id)
                _data.value = FeedModelState()
            } catch (e: AppError) {
                _errorEvent.value = e
            } catch (e: Exception) {
                _errorEvent.value = AppError.from(e)
            }
        }
    }

    fun removeById(id: Long) {
        viewModelScope.launch {
            try {
                repository.removeJobById(id)
                load(currentUserId) // Reload jobs for the current user
            } catch (e: Exception) {
                _data.value = _data.value?.copy(error = AppError.from(e))
            }
        }
    }

    fun likeById(id: Long) {
        // Not applicable to jobs
    }

    fun unlikeById(id: Long) {
        // Not applicable to jobs
    }
}
