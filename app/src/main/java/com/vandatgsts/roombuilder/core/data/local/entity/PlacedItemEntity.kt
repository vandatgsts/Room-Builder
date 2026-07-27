package com.vandatgsts.roombuilder.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "placed_items")
data class PlacedItemEntity(
    @PrimaryKey val id: String,
    val roomId: String,
    val itemId: String,
    val x: Float,
    val y: Float,
    val scale: Float,
    val rotation: Float,
    val layerName: String,
    val zIndex: Int,
    val locked: Boolean
)
