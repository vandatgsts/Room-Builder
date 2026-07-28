package com.vandatgsts.roombuilder.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "decor_items")
data class DecorItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val categoryName: String,
    val imagePath: String,
    val defaultWidth: Float,
    val defaultHeight: Float,
    val anchorX: Float,
    val anchorY: Float,
    val layerName: String,
    val rarityName: String,
    val modelPath: String? = null,
    val modelSizeMeters: Float? = null,
    val modelElevationMeters: Float = 0f,
    val modelRotationOffsetDegrees: Float = 0f
)
