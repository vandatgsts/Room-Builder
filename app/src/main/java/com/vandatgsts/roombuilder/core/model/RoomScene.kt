package com.vandatgsts.roombuilder.core.model

data class RoomScene(
    val id: String,
    val templateId: String,
    val name: String,
    val width: Float = RoomWorld.DEFAULT_WIDTH,
    val height: Float = RoomWorld.DEFAULT_HEIGHT,
    val placedItems: List<PlacedItem>
)
