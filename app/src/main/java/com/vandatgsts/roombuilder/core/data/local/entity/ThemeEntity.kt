package com.vandatgsts.roombuilder.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "themes")
data class ThemeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val backgroundUri: String,
    val floorUri: String,
    val wallUri: String,
    val palette: String
)
