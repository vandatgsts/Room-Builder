package com.vandatgsts.roombuilder.feature.profile.viewmodel

import com.vandatgsts.roombuilder.feature.profile.ui.*

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vandatgsts.roombuilder.core.data.repository.SceneRepository
import com.vandatgsts.roombuilder.core.data.local.UserDataManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val coins: Int = 0,
    val totalItemsCount: Int = 0,
    val unlockedItemsCount: Int = 0,
    val totalRoomsCount: Int = 0,
    val level: Int = 1,
    val designTitle: String = "Người mới bắt đầu",
    val isLoading: Boolean = true
)

class ProfileViewModel(
    private val repository: SceneRepository,
    private val userDataManager: UserDataManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfileData()
    }

    fun loadProfileData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            // Lấy danh sách phòng
            repository.observeAllRooms().collectLatest { rooms ->
                val decorItems = repository.getDecorItems()
                val unlockedIds = userDataManager.getUnlockedItemIds()

                val roomsCount = rooms.size
                // Tính level dựa trên số lượng phòng đã tạo và số đồ đã mở khóa
                val calculatedLevel = (roomsCount * 2 + unlockedIds.size / 2).coerceAtLeast(1)
                val title = when {
                    calculatedLevel >= 15 -> "Kiến trúc sư Thiên Tài 👑"
                    calculatedLevel >= 10 -> "Chuyên gia Cozy Living 🌟"
                    calculatedLevel >= 5 -> "Nhà Trang Trí Nội Thất Thực Thụ 🪴"
                    calculatedLevel >= 2 -> "Người Yêu Thích Thiết Kế 🎨"
                    else -> "Người Mới Khám Phá 🌱"
                }

                _uiState.update {
                    it.copy(
                        coins = userDataManager.getCoins(),
                        totalItemsCount = decorItems.size,
                        unlockedItemsCount = unlockedIds.size,
                        totalRoomsCount = roomsCount,
                        level = calculatedLevel,
                        designTitle = title,
                        isLoading = false
                    )
                }
            }
        }
    }
}
