package com.vandatgsts.roombuilder.feature.editor.state

import com.vandatgsts.roombuilder.feature.editor.domain.*
import com.vandatgsts.roombuilder.feature.editor.ui.*
import com.vandatgsts.roombuilder.feature.editor.viewmodel.*

import com.vandatgsts.roombuilder.core.model.DecorItem
import com.vandatgsts.roombuilder.core.model.RoomScene

enum class EditorTool {
    SELECT, MOVE, ROTATE, SCALE
}

data class EditorUiState(
    val scene: RoomScene? = null,
    val backgroundUri: String? = null,
    val catalogItems: List<DecorItem> = emptyList(),
    val selectedItemId: String? = null,
    val activeTool: EditorTool = EditorTool.SELECT,
    val interactionMode: InteractionMode = InteractionMode.IDLE,
    val placingDecorItemId: String? = null, // ID của vật phẩm đang trong quá trình đặt (placing)
    val placingX: Float = 0f,
    val placingY: Float = 0f,
    val isLoading: Boolean = false,
    val error: String? = null,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val isPreviewMode: Boolean = false
)

sealed interface EditorEvent {
    data class SelectItem(val itemId: String?) : EditorEvent
    data class PlaceItem(val decorItemId: String, val x: Float, val y: Float) : EditorEvent
    data class StartPlacingItem(val decorItemId: String) : EditorEvent
    data object ConfirmPlacingItem : EditorEvent
    data object CancelPlacingItem : EditorEvent
    data class MoveItem(val itemId: String, val x: Float, val y: Float) : EditorEvent
    data class PreviewMoveItem(val itemId: String, val x: Float, val y: Float) : EditorEvent
    data class CommitMoveItem(
        val itemId: String,
        val oldX: Float,
        val oldY: Float,
        val newX: Float,
        val newY: Float
    ) : EditorEvent
    data class MoveItemDelta(val itemId: String, val dx: Float, val dy: Float) : EditorEvent
    data class UpdateItemTransform(val itemId: String, val scale: Float, val rotation: Float) : EditorEvent
    data class DeleteItem(val itemId: String) : EditorEvent
    data class DuplicateItem(val itemId: String) : EditorEvent
    data class ChangeTool(val tool: EditorTool) : EditorEvent
    data class TogglePreviewMode(val preview: Boolean) : EditorEvent
    data object SaveClicked : EditorEvent
    data object ExportClicked : EditorEvent
    data object UndoClicked : EditorEvent
    data object RedoClicked : EditorEvent
}

sealed interface EditorEffect {
    data class ShowToast(val message: String) : EditorEffect
    data class ShowExportSuccess(val filePath: String) : EditorEffect
    data object NavigateBack : EditorEffect
}
