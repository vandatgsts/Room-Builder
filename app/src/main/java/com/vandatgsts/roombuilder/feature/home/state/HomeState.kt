package com.vandatgsts.roombuilder.feature.home.state

import com.vandatgsts.roombuilder.feature.home.ui.*
import com.vandatgsts.roombuilder.feature.home.viewmodel.*

import com.vandatgsts.roombuilder.core.model.RoomScene

data class HomeUiState(
    val rooms: List<RoomScene> = emptyList(),
    val coins: Int = 0,
    val canClaimDailyReward: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed interface HomeEvent {
    data class CreateRoom(val name: String) : HomeEvent
    data class DeleteRoom(val roomId: String) : HomeEvent
    object ClaimDailyReward : HomeEvent
    object RefreshUserData : HomeEvent
}
