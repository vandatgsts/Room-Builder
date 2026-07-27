package com.vandatgsts.roombuilder.feature.collection.viewmodel

import com.vandatgsts.roombuilder.feature.collection.ui.*

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vandatgsts.roombuilder.core.data.repository.SceneRepository
import com.vandatgsts.roombuilder.core.data.local.UserDataManager
import com.vandatgsts.roombuilder.core.model.DecorItem
import com.vandatgsts.roombuilder.core.model.ItemCategory
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CollectionUiState(
    val items: List<DecorItem> = emptyList(),
    val unlockedItemIds: Set<String> = emptySet(),
    val coins: Int = 0,
    val searchQuery: String = "",
    val selectedCategory: ItemCategory? = null, // null nghĩa là ALL
    val isLoading: Boolean = true
)

sealed interface CollectionEffect {
    data class ShowToast(val message: String) : CollectionEffect
}

class CollectionViewModel(
    private val repository: SceneRepository,
    private val userDataManager: UserDataManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CollectionUiState())
    val uiState: StateFlow<CollectionUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<CollectionEffect>()
    val effects: SharedFlow<CollectionEffect> = _effects.asSharedFlow()

    init {
        loadCollectionData()
    }

    fun loadCollectionData() {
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

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: ItemCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    // Tính toán tiến trình mở khóa theo từng Category
    fun getCategoryProgress(category: ItemCategory): Pair<Int, Int> {
        val allItems = uiState.value.items.filter { it.category == category }
        val unlockedItems = allItems.filter { uiState.value.unlockedItemIds.contains(it.id) }
        return Pair(unlockedItems.size, allItems.size)
    }

    // Tính toán % hoàn thành chung
    fun getGlobalProgress(): Int {
        val total = uiState.value.items.size
        if (total == 0) return 0
        val unlocked = uiState.value.unlockedItemIds.intersect(uiState.value.items.map { it.id }.toSet()).size
        return (unlocked * 100) / total
    }
}
