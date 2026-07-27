package com.vandatgsts.roombuilder.core.renderer

import com.vandatgsts.roombuilder.core.model.DecorItem
import com.vandatgsts.roombuilder.core.model.PlacedItem
import com.vandatgsts.roombuilder.core.model.RoomScene
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation

object RoomScene3DMapper {
    const val ROOM_WIDTH_METERS = 6f

    data class RoomPosition(val x: Float, val y: Float)

    fun roomDepthMeters(scene: RoomScene): Float =
        ROOM_WIDTH_METERS * (scene.height / scene.width)

    fun position(scene: RoomScene, item: PlacedItem, decorItem: DecorItem): Position {
        val x = (item.x / scene.width - 0.5f) * ROOM_WIDTH_METERS
        val z = (item.y / scene.height - 0.5f) * roomDepthMeters(scene)
        return Position(x = x, y = decorItem.modelElevationMeters, z = z)
    }

    fun rotation(item: PlacedItem): Rotation = Rotation(y = item.rotation)

    fun roomPosition(scene: RoomScene, position: Position): RoomPosition = RoomPosition(
        x = ((position.x / ROOM_WIDTH_METERS) + 0.5f) * scene.width,
        y = ((position.z / roomDepthMeters(scene)) + 0.5f) * scene.height
    )
}
