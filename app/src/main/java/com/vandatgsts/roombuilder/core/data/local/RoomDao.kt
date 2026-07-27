package com.vandatgsts.roombuilder.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.vandatgsts.roombuilder.core.data.local.entity.DecorItemEntity
import com.vandatgsts.roombuilder.core.data.local.entity.PlacedItemEntity
import com.vandatgsts.roombuilder.core.data.local.entity.RoomEntity
import com.vandatgsts.roombuilder.core.data.local.entity.ThemeEntity
import com.vandatgsts.roombuilder.core.data.local.entity.UserAssetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RoomDao {

    // --- Rooms ---
    @Query("SELECT * FROM rooms ORDER BY updatedAt DESC")
    fun observeRooms(): Flow<List<RoomEntity>>

    @Query("SELECT * FROM rooms WHERE id = :roomId")
    fun getRoomById(roomId: String): RoomEntity?

    @Query("SELECT * FROM rooms WHERE id = :roomId")
    fun observeRoomById(roomId: String): Flow<RoomEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertRoom(room: RoomEntity): Long

    @Update
    fun updateRoom(room: RoomEntity): Int

    @Query("DELETE FROM rooms WHERE id = :roomId")
    fun deleteRoom(roomId: String): Int

    // --- Placed Items ---
    @Query("SELECT * FROM placed_items WHERE roomId = :roomId ORDER BY zIndex ASC")
    fun observePlacedItems(roomId: String): Flow<List<PlacedItemEntity>>

    @Query("SELECT * FROM placed_items WHERE roomId = :roomId ORDER BY zIndex ASC")
    fun getPlacedItems(roomId: String): List<PlacedItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertPlacedItems(items: List<PlacedItemEntity>): List<Long>

    @Query("DELETE FROM placed_items WHERE roomId = :roomId")
    fun deletePlacedItemsByRoomId(roomId: String): Int

    @Query("DELETE FROM placed_items WHERE id = :itemId")
    fun deletePlacedItemById(itemId: String): Int

    @Transaction
    fun updateRoomScene(roomId: String, room: RoomEntity, items: List<PlacedItemEntity>): Int {
        insertRoom(room)
        deletePlacedItemsByRoomId(roomId)
        insertPlacedItems(items)
        return 1
    }

    // --- Decor Item Catalog ---
    @Query("SELECT * FROM decor_items")
    fun observeDecorItems(): Flow<List<DecorItemEntity>>

    @Query("SELECT * FROM decor_items")
    fun getDecorItems(): List<DecorItemEntity>

    @Query("SELECT * FROM decor_items WHERE id = :itemId")
    fun getDecorItemById(itemId: String): DecorItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertDecorItems(items: List<DecorItemEntity>): List<Long>

    // --- Themes ---
    @Query("SELECT * FROM themes")
    fun observeThemes(): Flow<List<ThemeEntity>>

    @Query("SELECT * FROM themes WHERE id = :themeId")
    fun getThemeById(themeId: String): ThemeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertThemes(themes: List<ThemeEntity>): List<Long>

    // --- User Assets ---
    @Query("SELECT * FROM user_assets")
    fun observeUserAssets(): Flow<List<UserAssetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertUserAsset(asset: UserAssetEntity): Long

    @Query("DELETE FROM user_assets WHERE id = :assetId")
    fun deleteUserAsset(assetId: String): Int
}
