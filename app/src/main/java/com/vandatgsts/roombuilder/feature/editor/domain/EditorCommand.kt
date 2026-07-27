package com.vandatgsts.roombuilder.feature.editor.domain

import com.vandatgsts.roombuilder.feature.editor.state.*
import com.vandatgsts.roombuilder.feature.editor.ui.*
import com.vandatgsts.roombuilder.feature.editor.viewmodel.*

import com.vandatgsts.roombuilder.core.model.PlacedItem
import com.vandatgsts.roombuilder.core.model.RoomScene

sealed interface EditorCommand {
    fun apply(scene: RoomScene): RoomScene
    fun undo(scene: RoomScene): RoomScene
}

class PlaceItemCommand(
    private val item: PlacedItem
) : EditorCommand {
    override fun apply(scene: RoomScene): RoomScene {
        return scene.copy(placedItems = scene.placedItems + item)
    }

    override fun undo(scene: RoomScene): RoomScene {
        return scene.copy(placedItems = scene.placedItems.filter { it.id != item.id })
    }
}

class MoveItemCommand(
    private val itemId: String,
    private val oldX: Float,
    private val oldY: Float,
    private val newX: Float,
    private val newY: Float
) : EditorCommand {
    override fun apply(scene: RoomScene): RoomScene {
        return scene.copy(placedItems = scene.placedItems.map {
            if (it.id == itemId) it.copy(x = newX, y = newY) else it
        })
    }

    override fun undo(scene: RoomScene): RoomScene {
        return scene.copy(placedItems = scene.placedItems.map {
            if (it.id == itemId) it.copy(x = oldX, y = oldY) else it
        })
    }
}

class TransformItemCommand(
    private val itemId: String,
    private val oldScale: Float,
    private val oldRotation: Float,
    private val newScale: Float,
    private val newRotation: Float
) : EditorCommand {
    override fun apply(scene: RoomScene): RoomScene {
        return scene.copy(placedItems = scene.placedItems.map {
            if (it.id == itemId) it.copy(scale = newScale, rotation = newRotation) else it
        })
    }

    override fun undo(scene: RoomScene): RoomScene {
        return scene.copy(placedItems = scene.placedItems.map {
            if (it.id == itemId) it.copy(scale = oldScale, rotation = oldRotation) else it
        })
    }
}

class DeleteItemCommand(
    private val item: PlacedItem
) : EditorCommand {
    override fun apply(scene: RoomScene): RoomScene {
        return scene.copy(placedItems = scene.placedItems.filter { it.id != item.id })
    }

    override fun undo(scene: RoomScene): RoomScene {
        return scene.copy(placedItems = scene.placedItems + item)
    }
}

const val MAX_UNDO_STEPS = 30
