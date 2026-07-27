package com.vandatgsts.roombuilder.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_assets")
data class UserAssetEntity(
    @PrimaryKey val id: String,
    val originalPath: String,
    val pngPath: String,
    val maskPath: String,
    val categoryName: String
)
