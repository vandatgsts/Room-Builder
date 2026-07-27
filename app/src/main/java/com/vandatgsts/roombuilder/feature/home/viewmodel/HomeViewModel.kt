package com.vandatgsts.roombuilder.feature.home.viewmodel

import com.vandatgsts.roombuilder.feature.home.state.*
import com.vandatgsts.roombuilder.feature.home.ui.*

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vandatgsts.roombuilder.core.data.repository.SceneRepository
import com.vandatgsts.roombuilder.core.data.local.UserDataManager
import com.vandatgsts.roombuilder.core.model.RoomScene
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class HomeViewModel(
    private val repository: SceneRepository,
    private val userDataManager: UserDataManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        // Load danh sách phòng
        viewModelScope.launch {
            repository.observeAllRooms().collectLatest { roomList ->
                _uiState.update {
                    it.copy(
                        rooms = roomList,
                        coins = userDataManager.getCoins(),
                        canClaimDailyReward = userDataManager.canClaimDailyReward(),
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.CreateRoom -> {
                viewModelScope.launch {
                    val newRoom = RoomScene(
                        id = UUID.randomUUID().toString(),
                        templateId = "default_template",
                        name = event.name,
                        placedItems = emptyList()
                    )
                    repository.saveScene(newRoom)
                }
            }
            is HomeEvent.DeleteRoom -> {
                viewModelScope.launch {
                    repository.deleteRoom(event.roomId)
                }
            }
            is HomeEvent.ClaimDailyReward -> {
                if (userDataManager.claimDailyReward()) {
                    _uiState.update {
                        it.copy(
                            coins = userDataManager.getCoins(),
                            canClaimDailyReward = userDataManager.canClaimDailyReward()
                        )
                    }
                }
            }
            is HomeEvent.RefreshUserData -> {
                _uiState.update {
                    it.copy(
                        coins = userDataManager.getCoins(),
                        canClaimDailyReward = userDataManager.canClaimDailyReward()
                    )
                }
            }
        }
    }
}
