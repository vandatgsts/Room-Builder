package com.vandatgsts.roombuilder.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.vandatgsts.roombuilder.core.database.entity.DecorItemEntity
import com.vandatgsts.roombuilder.core.database.entity.PlacedItemEntity
import com.vandatgsts.roombuilder.core.database.entity.RoomEntity
import com.vandatgsts.roombuilder.core.database.entity.ThemeEntity
import com.vandatgsts.roombuilder.core.database.entity.UserAssetEntity

@Database(
    entities = [
        RoomEntity::class,
        PlacedItemEntity::class,
        DecorItemEntity::class,
        ThemeEntity::class,
        UserAssetEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun roomDao(): RoomDao
}
