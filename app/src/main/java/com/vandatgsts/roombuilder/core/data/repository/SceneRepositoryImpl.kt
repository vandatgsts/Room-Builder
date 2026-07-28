package com.vandatgsts.roombuilder.core.data.repository

import com.vandatgsts.roombuilder.core.data.local.RoomDao

import com.vandatgsts.roombuilder.core.asset.AssetCatalogLoader
import com.vandatgsts.roombuilder.core.data.local.entity.DecorItemEntity
import com.vandatgsts.roombuilder.core.data.local.entity.PlacedItemEntity
import com.vandatgsts.roombuilder.core.data.local.entity.RoomEntity
import com.vandatgsts.roombuilder.core.model.DecorItem
import com.vandatgsts.roombuilder.core.model.ItemCategory
import com.vandatgsts.roombuilder.core.model.LayerType
import com.vandatgsts.roombuilder.core.model.PlacedItem
import com.vandatgsts.roombuilder.core.model.Rarity
import com.vandatgsts.roombuilder.core.model.RoomScene
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext

class SceneRepositoryImpl(
    private val roomDao: RoomDao,
    private val assetLoader: AssetCatalogLoader
) : SceneRepository {

    override suspend fun getThemeBackgroundUri(themeId: String): String? = withContext(Dispatchers.IO) {
        roomDao.getThemeById(themeId)?.backgroundUri
            ?: DEFAULT_THEME_BACKGROUNDS[themeId]
    }

    override fun observeScene(roomId: String): Flow<RoomScene?> {
        return roomDao.observeRoomById(roomId).combine(roomDao.observePlacedItems(roomId)) { roomEntity, items ->
            if (roomEntity == null) null else {
                RoomScene(
                    id = roomEntity.id,
                    templateId = roomEntity.themeId,
                    name = roomEntity.name,
                    placedItems = items.map { it.toDomain() }
                )
            }
        }.flowOn(Dispatchers.IO)
    }

    override suspend fun getScene(roomId: String): RoomScene? = withContext(Dispatchers.IO) {
        val roomEntity = roomDao.getRoomById(roomId) ?: return@withContext null
        val items = roomDao.getPlacedItems(roomId)
        RoomScene(
            id = roomEntity.id,
            templateId = roomEntity.themeId,
            name = roomEntity.name,
            placedItems = items.map { it.toDomain() }
        )
    }

    override suspend fun saveScene(scene: RoomScene): Boolean = withContext(Dispatchers.IO) {
        try {
            val roomEntity = RoomEntity(
                id = scene.id,
                name = scene.name,
                themeId = scene.templateId,
                thumbnailPath = null, // Sẽ được cập nhật sau khi export
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            val itemEntities = scene.placedItems.map { it.toEntity(scene.id) }
            roomDao.updateRoomScene(scene.id, roomEntity, itemEntities)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun deleteRoom(roomId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            roomDao.deleteRoom(roomId)
            roomDao.deletePlacedItemsByRoomId(roomId)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override fun observeAllRooms(): Flow<List<RoomScene>> {
        return roomDao.observeRooms().map { rooms ->
            rooms.map { room ->
                RoomScene(
                    id = room.id,
                    templateId = room.themeId,
                    name = room.name,
                    placedItems = emptyList()
                )
            }
        }.flowOn(Dispatchers.IO)
    }

    override fun observeDecorItems(): Flow<List<DecorItem>> {
        val defaultItems = assetLoader.loadDefaultDecorItems()
        return roomDao.observeDecorItems()
            .onStart {
                if (roomDao.getDecorItems().isEmpty()) {
                    saveDecorItems(defaultItems)
                }
            }
            .map { entities -> mergeCatalogWithDefaultMetadata(entities.map { it.toDomain() }) }
            .flowOn(Dispatchers.IO)
    }

    override suspend fun getDecorItems(): List<DecorItem> = withContext(Dispatchers.IO) {
        val entities = roomDao.getDecorItems()
        if (entities.isEmpty()) {
            assetLoader.loadDefaultDecorItems().also { saveDecorItems(it) }
        } else {
            mergeCatalogWithDefaultMetadata(entities.map { it.toDomain() })
        }
    }

    override suspend fun getDecorItemById(itemId: String): DecorItem? = withContext(Dispatchers.IO) {
        roomDao.getDecorItemById(itemId)?.toDomain()
    }

    override suspend fun saveDecorItems(items: List<DecorItem>): Boolean = withContext(Dispatchers.IO) {
        try {
            roomDao.insertDecorItems(items.map { it.toEntity() })
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // --- Mappers ---
    private fun PlacedItemEntity.toDomain(): PlacedItem {
        val layer = try {
            LayerType.valueOf(layerName)
        } catch (e: Exception) {
            LayerType.FURNITURE
        }
        return PlacedItem(
            id = id,
            itemId = itemId,
            x = x,
            y = y,
            scale = scale,
            rotation = rotation,
            layer = layer,
            zIndex = zIndex,
            locked = locked
        )
    }

    private fun PlacedItem.toEntity(roomId: String): PlacedItemEntity {
        return PlacedItemEntity(
            id = id,
            roomId = roomId,
            itemId = itemId,
            x = x,
            y = y,
            scale = scale,
            rotation = rotation,
            layerName = layer.name,
            zIndex = zIndex,
            locked = locked
        )
    }

    private fun DecorItemEntity.toDomain(): DecorItem {
        val category = try { ItemCategory.valueOf(categoryName) } catch (e: Exception) { ItemCategory.DESK }
        val layer = try { LayerType.valueOf(layerName) } catch (e: Exception) { LayerType.FURNITURE }
        val rarity = try { Rarity.valueOf(rarityName) } catch (e: Exception) { Rarity.COMMON }
        return DecorItem(
            id = id,
            name = name,
            category = category,
            layer = layer,
            rarity = rarity,
            imagePath = imagePath,
            defaultWidth = defaultWidth,
            defaultHeight = defaultHeight,
            anchorX = anchorX,
            anchorY = anchorY,
            modelPath = modelPath,
            modelSizeMeters = modelSizeMeters,
            modelElevationMeters = modelElevationMeters,
            modelRotationOffsetDegrees = modelRotationOffsetDegrees
        )
    }

    private fun DecorItem.toEntity(): DecorItemEntity {
        return DecorItemEntity(
            id = id,
            name = name,
            categoryName = category.name,
            imagePath = imagePath,
            defaultWidth = defaultWidth,
            defaultHeight = defaultHeight,
            anchorX = anchorX,
            anchorY = anchorY,
            layerName = layer.name,
            rarityName = rarity.name,
            modelPath = modelPath,
            modelSizeMeters = modelSizeMeters,
            modelElevationMeters = modelElevationMeters,
            modelRotationOffsetDegrees = modelRotationOffsetDegrees
        )
    }

    private fun mergeCatalogWithDefaultMetadata(existingItems: List<DecorItem>): List<DecorItem> {
        val defaultItems = assetLoader.loadDefaultDecorItems()
        if (existingItems.isEmpty()) {
            return defaultItems
        }

        val defaultsById = defaultItems.associateBy { it.id }
        return existingItems.map { item ->
            defaultsById[item.id]?.let { defaultItem ->
                item.copy(
                    modelPath = item.modelPath ?: defaultItem.modelPath,
                    modelSizeMeters = item.modelSizeMeters ?: defaultItem.modelSizeMeters,
                    modelElevationMeters = if (item.modelElevationMeters == 0f) {
                        defaultItem.modelElevationMeters
                    } else {
                        item.modelElevationMeters
                    },
                    modelRotationOffsetDegrees = if (item.modelRotationOffsetDegrees == 0f) {
                        defaultItem.modelRotationOffsetDegrees
                    } else {
                        item.modelRotationOffsetDegrees
                    }
                )
            } ?: item
        }
    }
}

private val DEFAULT_THEME_BACKGROUNDS = mapOf(
    "default_template" to "file:///android_asset/home/current_workspace.png"
)
