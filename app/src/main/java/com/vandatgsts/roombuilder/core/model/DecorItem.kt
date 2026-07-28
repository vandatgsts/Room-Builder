package com.vandatgsts.roombuilder.core.model

data class DecorItem(
    val id: String,
    val name: String,
    val category: ItemCategory,
    val layer: LayerType,
    val rarity: Rarity,
    val imagePath: String,
    val defaultWidth: Float,
    val defaultHeight: Float,
    val anchorX: Float,
    val anchorY: Float,
    val modelPath: String? = null,
    val modelSizeMeters: Float? = null,
    val modelElevationMeters: Float = 0f,
    val modelRotationOffsetDegrees: Float = 0f
)
