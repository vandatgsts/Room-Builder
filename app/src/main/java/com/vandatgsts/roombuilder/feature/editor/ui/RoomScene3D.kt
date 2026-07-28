package com.vandatgsts.roombuilder.feature.editor.ui

import com.vandatgsts.roombuilder.feature.editor.domain.*
import com.vandatgsts.roombuilder.feature.editor.state.*
import com.vandatgsts.roombuilder.feature.editor.viewmodel.*

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import android.view.MotionEvent
import com.vandatgsts.roombuilder.core.model.DecorItem
import com.vandatgsts.roombuilder.core.model.RoomScene
import com.vandatgsts.roombuilder.core.renderer.RoomScene3DMapper
import io.github.sceneview.Scene
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.math.Position
import io.github.sceneview.math.Size
import io.github.sceneview.node.CubeNode
import io.github.sceneview.node.ModelNode
import io.github.sceneview.node.Node

/**
 * Renders the RoomScene with the same world coordinates used by the 2D canvas.
 */
@Composable
fun RoomScene3D(
    scene: RoomScene,
    catalogItems: List<DecorItem>,
    placingDecorItemId: String?,
    onEvent: (EditorEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
    val materialLoader = rememberMaterialLoader(engine)
    val nodes = remember { mutableStateListOf<Node>() }
    val modelNodes = remember { mutableMapOf<String, ModelNode>() }
    val baseModelScales = remember { mutableMapOf<String, io.github.sceneview.math.Scale>() }
    val dragStartPositions = remember { mutableMapOf<String, RoomScene3DMapper.RoomPosition>() }
    val roomDepth = RoomScene3DMapper.roomDepthMeters(scene)
    val roomShell = remember(engine, materialLoader, roomDepth) {
        val floorMaterial = materialLoader.createColorInstance(Color(0xFF262B35))
        val wallMaterial = materialLoader.createColorInstance(Color(0xFF3A4050))
        listOf(
            CubeNode(
                engine = engine,
                size = Size(RoomScene3DMapper.ROOM_WIDTH_METERS, 0.08f, roomDepth),
                center = Position(y = -0.04f),
                materialInstance = floorMaterial
            ),
            CubeNode(
                engine = engine,
                size = Size(RoomScene3DMapper.ROOM_WIDTH_METERS, 2.8f, 0.08f),
                center = Position(y = 1.4f, z = -roomDepth / 2f),
                materialInstance = wallMaterial
            )
        )
    }

    LaunchedEffect(roomShell) {
        nodes.addAll(roomShell)
    }

    LaunchedEffect(scene.placedItems, catalogItems) {
        val floorNode = roomShell.first()
        val catalogById = catalogItems.associateBy { it.id }
        val activeItemIds = scene.placedItems.mapTo(mutableSetOf()) { it.id }
        modelNodes.entries.removeAll { (itemId, node) ->
            if (itemId !in activeItemIds) {
                nodes.remove(node)
                node.parent = null
                node.destroy()
                baseModelScales.remove(itemId)
                true
            } else {
                false
            }
        }

        scene.placedItems.forEach { placedItem ->
            val decorItem = catalogById[placedItem.itemId] ?: return@forEach
            val modelPath = decorItem.modelPath ?: return@forEach
            val node = modelNodes[placedItem.id] ?: modelLoader.loadModelInstance(modelPath)?.let {
                ModelNode(
                    modelInstance = it,
                    autoAnimate = false,
                    scaleToUnits = decorItem.modelSizeMeters,
                    centerOrigin = Position(y = -1f)
                ).also { modelNode ->
                    modelNodes[placedItem.id] = modelNode
                    baseModelScales[placedItem.id] = modelNode.scale
                    modelNode.parent = floorNode
                    modelNode.isEditable = true
                    modelNode.isPositionEditable = true
                    modelNode.onSingleTapUp = {
                        onEvent(EditorEvent.SelectItem(placedItem.id))
                        true
                    }
                    modelNode.onMoveBegin = { _, _ ->
                        dragStartPositions[placedItem.id] =
                            RoomScene3DMapper.roomPosition(scene, modelNode.worldPosition)
                        onEvent(EditorEvent.SelectItem(placedItem.id))
                        true
                    }
                    modelNode.onMove = { _, _, worldPosition ->
                        val roomPosition = RoomScene3DMapper.roomPosition(scene, worldPosition)
                        onEvent(
                            EditorEvent.PreviewMoveItem(
                                itemId = placedItem.id,
                                x = roomPosition.x,
                                y = roomPosition.y
                            )
                        )
                        true
                    }
                    modelNode.onMoveEnd = { _, _ ->
                        dragStartPositions.remove(placedItem.id)?.let { start ->
                            val end = RoomScene3DMapper.roomPosition(scene, modelNode.worldPosition)
                            onEvent(
                                EditorEvent.CommitMoveItem(
                                    itemId = placedItem.id,
                                    oldX = start.x,
                                    oldY = start.y,
                                    newX = end.x,
                                    newY = end.y
                                )
                            )
                        }
                    }
                }
            } ?: return@forEach

            node.position = RoomScene3DMapper.position(scene, placedItem, decorItem)
            node.rotation = RoomScene3DMapper.rotation(placedItem, decorItem)
            node.scale = (baseModelScales[placedItem.id] ?: node.scale) * placedItem.scale
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            nodes.forEach { it.destroy() }
            nodes.clear()
            modelNodes.clear()
            baseModelScales.clear()
            dragStartPositions.clear()
        }
    }

    Box(modifier = modifier.background(Color(0xFF111319))) {
        Scene(
            modifier = Modifier.fillMaxSize(),
            engine = engine,
            modelLoader = modelLoader,
            materialLoader = materialLoader,
            childNodes = nodes,
            onTouchEvent = { event, hitResult ->
                if (event.action == MotionEvent.ACTION_UP && placingDecorItemId != null) {
                    hitResult?.worldPosition?.let { worldPosition ->
                        val roomPosition = RoomScene3DMapper.roomPosition(scene, worldPosition)
                        onEvent(
                            EditorEvent.PlaceItem(
                                decorItemId = placingDecorItemId,
                                x = roomPosition.x,
                                y = roomPosition.y
                            )
                        )
                        true
                    } ?: false
                } else {
                    false
                }
            }
        )
        if (scene.placedItems.any { catalogItems.find { catalog -> catalog.id == it.itemId }?.modelPath == null }) {
            Text(
                text = "Một số vật phẩm chưa có model 3D",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp
            )
        }
    }
}
