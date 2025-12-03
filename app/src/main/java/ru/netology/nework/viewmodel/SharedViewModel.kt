package ru.netology.nework.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.netology.nework.dto.ActionEvent
import ru.netology.nework.dto.ProfileTab
import ru.netology.nework.util.SingleLiveEvent
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import ru.netology.nework.dto.Coordinates
import javax.inject.Inject

enum class ScrollDirection {
    UP, DOWN
}

 @HiltViewModel
class SharedViewModel @Inject constructor() : ViewModel() {
    private val _profileTab = MutableStateFlow(ProfileTab.WALL)
    val profileTab = _profileTab.asStateFlow()

    private val _actionEvent = SingleLiveEvent<ActionEvent>()
    val actionEvent: LiveData<ActionEvent> = _actionEvent

    private val _fabVisibility = MutableStateFlow(false)

    private val _displayedUserId = MutableStateFlow<Long?>(null)
    val displayedUserId: StateFlow<Long?> = _displayedUserId.asStateFlow()

    private val _scrollDirection = MutableSharedFlow<ScrollDirection>()
    val scrollDirection: SharedFlow<ScrollDirection> = _scrollDirection.asSharedFlow()

    private val _coordinates = MutableStateFlow<Coordinates?>(null)
    val coordinates = _coordinates.asStateFlow()

    fun setCoordinates(latitude: Double, longitude: Double) {
        _coordinates.value = Coordinates(latitude, longitude)
    }

    fun clearCoordinates() {
        _coordinates.value = null
    }

    suspend fun onScroll(direction: ScrollDirection) {
        _scrollDirection.emit(direction)
    }

    fun setDisplayedUserId(id: Long?) {
        _displayedUserId.value = id
    }

    fun setFabVisibility(isVisible: Boolean) {
        _fabVisibility.value = isVisible
    }

    fun setProfileTab(tab: ProfileTab) {
        _profileTab.value = tab
    }

    fun postActionEvent(event: ActionEvent) {
        _actionEvent.value = event
    }
}