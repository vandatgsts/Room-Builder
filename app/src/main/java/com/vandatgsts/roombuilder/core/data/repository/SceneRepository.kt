package com.vandatgsts.roombuilder.core.data.repository

import com.vandatgsts.roombuilder.core.model.DecorItem
import com.vandatgsts.roombuilder.core.model.PlacedItem
import com.vandatgsts.roombuilder.core.model.RoomScene
import kotlinx.coroutines.flow.Flow

interface SceneRepository {
    // --- Room Scene ---
    fun observeScene(roomId: String): Flow<RoomScene?>
    suspend fun getScene(roomId: String): RoomScene?
    suspend fun saveScene(scene: RoomScene): Boolean
    suspend fun deleteRoom(roomId: String): Boolean
    fun observeAllRooms(): Flow<List<RoomScene>>
    suspend fun getThemeBackgroundUri(themeId: String): String?

    // --- Decor Items ---
    fun observeDecorItems(): Flow<List<DecorItem>>
    suspend fun getDecorItems(): List<DecorItem>
    suspend fun getDecorItemById(itemId: String): DecorItem?
    suspend fun saveDecorItems(items: List<DecorItem>): Boolean
}
