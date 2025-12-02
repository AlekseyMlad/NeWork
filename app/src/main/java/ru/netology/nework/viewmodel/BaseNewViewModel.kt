package ru.netology.nework.viewmodel

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ru.netology.nework.dto.AttachmentType
import ru.netology.nework.model.MediaModel
import java.io.File

abstract class BaseNewViewModel : ViewModel() {

    abstract fun save()


    protected val _media = MutableLiveData(MediaModel())
    val media: LiveData<MediaModel>
        get() = _media

    protected val _mediaError = MutableLiveData<String?>(null)
    val mediaError: LiveData<String?>
        get() = _mediaError

    fun changeMedia(uri: Uri?, file: File?, type: AttachmentType?) {
        _media.value = MediaModel(uri, file, type)
    }

    fun clearMedia() {
        _media.value = MediaModel()
    }

    fun clearMediaError() {
        _mediaError.value = null
    }
}
