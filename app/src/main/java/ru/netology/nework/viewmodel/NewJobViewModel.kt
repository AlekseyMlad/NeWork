package ru.netology.nework.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import ru.netology.nework.dto.Job
import ru.netology.nework.repository.JobRepository
import javax.inject.Inject
import ru.netology.nework.error.AppError

private val empty = Job(
    id = 0,
    name = "",
    position = "",
    start = "",
)

@HiltViewModel
class NewJobViewModel @Inject constructor(
    private val repository: JobRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _job = MutableLiveData(empty)
    val edited: LiveData<Job> = _job

    private val _jobCreated = MutableLiveData<Unit>()
    val jobCreated: LiveData<Unit> = _jobCreated

    private val _jobCreationFailed = MutableLiveData<AppError>()
    val jobCreationFailed: LiveData<AppError> = _jobCreationFailed

    // New function to create and save a job
    fun createAndSaveJob(
        company: String,
        position: String,
        link: String?,
        startDate: String,
        endDate: String?
    ) {
        viewModelScope.launch {
            try {
                // Construct the Job object with all provided details
                val jobToSave = Job(
                    id = edited.value?.id ?: 0, // Use existing ID if editing, otherwise 0
                    name = company,
                    position = position,
                    start = startDate,
                    finish = endDate,
                    link = link
                )
                repository.saveJob(jobToSave)
                _jobCreated.value = Unit
            } catch (e: Exception) {
                _jobCreationFailed.value = AppError.from(e)
            }
        }
    }




    fun changeJob(name: String, position: String, link: String?) {
        _job.value = edited.value?.copy(name = name, position = position, link = link)
    }

    fun setStartDate(year: Int, month: Int, dayOfMonth: Int) {
        val calendar = java.util.Calendar.getInstance().apply {
            set(year, month, dayOfMonth)
        }
        val formatted = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault()).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }.format(calendar.time)
        _job.value = edited.value?.copy(start = formatted)
    }

    fun setEndDate(year: Int, month: Int, dayOfMonth: Int) {
        val calendar = java.util.Calendar.getInstance().apply {
            set(year, month, dayOfMonth)
        }
        val formatted = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault()).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }.format(calendar.time)
        _job.value = edited.value?.copy(finish = formatted)
    }
}
