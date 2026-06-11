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
    val anchorY: Float
)
