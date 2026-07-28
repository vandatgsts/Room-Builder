package com.vandatgsts.roombuilder.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.vandatgsts.roombuilder.core.data.local.entity.DecorItemEntity
import com.vandatgsts.roombuilder.core.data.local.entity.PlacedItemEntity
import com.vandatgsts.roombuilder.core.data.local.entity.RoomEntity
import com.vandatgsts.roombuilder.core.data.local.entity.ThemeEntity
import com.vandatgsts.roombuilder.core.data.local.entity.UserAssetEntity

@Database(
    entities = [
        RoomEntity::class,
        PlacedItemEntity::class,
        DecorItemEntity::class,
        ThemeEntity::class,
        UserAssetEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun roomDao(): RoomDao
}
