package com.vandatgsts.roombuilder.core.renderer

import com.vandatgsts.roombuilder.core.model.DecorItem
import com.vandatgsts.roombuilder.core.model.PlacedItem
import com.vandatgsts.roombuilder.core.model.RoomScene
import com.vandatgsts.roombuilder.core.model.RoomWorld
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation

object RoomScene3DMapper {
    const val ROOM_WIDTH_METERS = RoomWorld.DEFAULT_WIDTH_METERS

    data class RoomPosition(val x: Float, val y: Float)

    data class NormalizedRoomPosition(val u: Float, val v: Float)

    fun roomDepthMeters(scene: RoomScene): Float =
        ROOM_WIDTH_METERS * (scene.height / scene.width)

    fun normalizedPosition(scene: RoomScene, item: PlacedItem): NormalizedRoomPosition =
        NormalizedRoomPosition(
            u = (item.x / scene.width + 0.5f).coerceIn(0f, 1f),
            v = (item.y / scene.height + 0.5f).coerceIn(0f, 1f)
        )

    fun position(scene: RoomScene, item: PlacedItem, decorItem: DecorItem): Position {
        val normalized = normalizedPosition(scene, item)
        val roomDepth = roomDepthMeters(scene)
        val halfFootprint = (decorItem.modelSizeMeters ?: 0f) * item.scale / 2f
        val x = item.x
            .coerceIn(-ROOM_WIDTH_METERS / 2f + halfFootprint, ROOM_WIDTH_METERS / 2f - halfFootprint)
        val z = item.y
            .coerceIn(-roomDepth / 2f + halfFootprint, roomDepth / 2f - halfFootprint)
        return Position(x = x, y = decorItem.modelElevationMeters, z = z)
    }

    fun rotation(item: PlacedItem, decorItem: DecorItem): Rotation =
        Rotation(y = item.rotation + decorItem.modelRotationOffsetDegrees)

    fun roomPosition(scene: RoomScene, position: Position): RoomPosition = RoomPosition(
        x = position.x.coerceIn(-ROOM_WIDTH_METERS / 2f, ROOM_WIDTH_METERS / 2f),
        y = position.z.coerceIn(-roomDepthMeters(scene) / 2f, roomDepthMeters(scene) / 2f)
    )
}
