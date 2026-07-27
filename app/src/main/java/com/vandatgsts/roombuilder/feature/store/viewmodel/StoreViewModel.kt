package com.vandatgsts.roombuilder.feature.store.viewmodel

import com.vandatgsts.roombuilder.feature.store.ui.*

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vandatgsts.roombuilder.core.data.repository.SceneRepository
import com.vandatgsts.roombuilder.core.data.local.UserDataManager
import com.vandatgsts.roombuilder.core.model.DecorItem
import com.vandatgsts.roombuilder.core.model.Rarity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StoreUiState(
    val items: List<DecorItem> = emptyList(),
    val unlockedItemIds: Set<String> = emptySet(),
    val coins: Int = 0,
    val isLoading: Boolean = true
)

sealed interface StoreEffect {
    data class ShowToast(val message: String) : StoreEffect
}

class StoreViewModel(
    private val repository: SceneRepository,
    private val userDataManager: UserDataManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(StoreUiState())
    val uiState: StateFlow<StoreUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<StoreEffect>()
    val effects: SharedFlow<StoreEffect> = _effects.asSharedFlow()

    init {
        loadStoreData()
    }

    fun loadStoreData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.observeDecorItems().collectLatest { decorItems ->
                _uiState.update {
                    it.copy(
                        items = decorItems,
                        unlockedItemIds = userDataManager.getUnlockedItemIds(),
                        coins = userDataManager.getCoins(),
                        isLoading = false
                    )
                }
            }
        }
    }

    fun buyItem(itemId: String) {
        val item = uiState.value.items.find { it.id == itemId } ?: return
        if (uiState.value.unlockedItemIds.contains(itemId)) {
            viewModelScope.launch {
                _effects.emit(StoreEffect.ShowToast("Vật phẩm đã được mở khóa trước đó!"))
            }
            return
        }

        val price = getItemPrice(item.rarity)
        val currentCoins = userDataManager.getCoins()

        if (currentCoins >= price) {
            userDataManager.spendCoins(price)
            userDataManager.unlockItem(itemId)
            _uiState.update {
                it.copy(
                    unlockedItemIds = userDataManager.getUnlockedItemIds(),
                    coins = userDataManager.getCoins()
                )
            }
            viewModelScope.launch {
                _effects.emit(StoreEffect.ShowToast("Đã mua thành công: ${item.name}!"))
            }
        } else {
            viewModelScope.launch {
                _effects.emit(StoreEffect.ShowToast("Không đủ Xu! Cần thêm ${price - currentCoins} Xu."))
            }
        }
    }

    fun getItemPrice(rarity: Rarity): Int {
        return when (rarity) {
            Rarity.COMMON -> 100
            Rarity.RARE -> 200
            Rarity.EPIC -> 350
            Rarity.LEGENDARY -> 500
        }
    }
}
