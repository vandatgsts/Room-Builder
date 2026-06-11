package com.vandatgsts.roombuilder.core.model

data class PlacedItem(
    val id: String,
    val itemId: String,
    val x: Float,
    val y: Float,
    val scale: Float,
    val rotation: Float,
    val layer: LayerType,
    val zIndex: Int,
    val locked: Boolean
)
