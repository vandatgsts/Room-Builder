package com.vandatgsts.roombuilder.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rooms")
data class RoomEntity(
    @PrimaryKey val id: String,
    val name: String,
    val themeId: String,
    val thumbnailPath: String?,
    val createdAt: Long,
    val updatedAt: Long
)
