package com.vandatgsts.roombuilder.feature.editor.viewmodel

import com.vandatgsts.roombuilder.feature.editor.domain.*
import com.vandatgsts.roombuilder.feature.editor.state.*
import com.vandatgsts.roombuilder.feature.editor.ui.*

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vandatgsts.roombuilder.core.data.repository.SceneRepository
import com.vandatgsts.roombuilder.core.export.SceneExporter
import com.vandatgsts.roombuilder.core.model.DecorItem
import com.vandatgsts.roombuilder.core.model.ItemCategory
import com.vandatgsts.roombuilder.core.model.LayerType
import com.vandatgsts.roombuilder.core.model.PlacedItem
import com.vandatgsts.roombuilder.core.model.Rarity
import com.vandatgsts.roombuilder.core.model.RoomScene
import com.vandatgsts.roombuilder.core.model.RoomWorld
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Stack
import java.util.UUID

@OptIn(FlowPreview::class)
class EditorViewModel(
    private val repository: SceneRepository,
    private val exporter: SceneExporter,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val roomId: String = savedStateHandle["roomId"] ?: "default_room"

    private val _uiState = MutableStateFlow(EditorUiState(isLoading = true))
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<EditorEffect>()
    val effects: SharedFlow<EditorEffect> = _effects.asSharedFlow()

    // Undo / Redo Stacks
    private val undoStack = Stack<EditorCommand>()
    private val redoStack = Stack<EditorCommand>()

    // Autosave Debouncer Flow
    private val saveStateTrigger = MutableSharedFlow<RoomScene>(replay = 0)

    init {
        // Load Catalog Items từ Database
        viewModelScope.launch {
            repository.observeDecorItems().collectLatest { items ->
                _uiState.update {
                    it.copy(catalogItems = items)
                }
            }
        }

        // Load Scene
        viewModelScope.launch {
            repository.observeScene(roomId).collectLatest { scene ->
                if (scene == null) {
                    // Nếu chưa có room, tạo mới một room scene rỗng
                    val newScene = RoomScene(
                        id = roomId,
                        templateId = "default_template",
                        name = "My Cozy Room",
                        placedItems = emptyList()
                    )
                    repository.saveScene(newScene)
                } else {
                    val backgroundUri = repository.getThemeBackgroundUri(scene.templateId)
                    _uiState.update {
                        it.copy(
                            scene = scene,
                            backgroundUri = backgroundUri,
                            isLoading = false,
                            canUndo = undoStack.isNotEmpty(),
                            canRedo = redoStack.isNotEmpty()
                        )
                    }
                }
            }
        }

        // Autosave handler (debounce 1000ms)
        viewModelScope.launch {
            saveStateTrigger
                .debounce(1000)
                .collect { scene ->
                    repository.saveScene(scene)
                }
        }
    }

    fun onEvent(event: EditorEvent) {
        when (event) {
            is EditorEvent.SelectItem -> {
                _uiState.update {
                    it.copy(
                        selectedItemId = event.itemId,
                        interactionMode = if (event.itemId != null) InteractionMode.SELECTING_ITEM else InteractionMode.IDLE,
                        activeTool = if (event.itemId != null) it.activeTool else EditorTool.SELECT
                    )
                }
            }
            is EditorEvent.PlaceItem -> {
                val catalogItem = uiState.value.catalogItems.find { it.id == event.decorItemId } ?: return
                val placedItem = PlacedItem(
                    id = UUID.randomUUID().toString(),
                    itemId = event.decorItemId,
                    x = event.x,
                    y = event.y,
                    scale = 1.0f,
                    rotation = 0.0f,
                    layer = catalogItem.layer,
                    zIndex = (uiState.value.scene?.placedItems?.maxOfOrNull { it.zIndex } ?: 0) + 1,
                    locked = false
                )
                val command = PlaceItemCommand(placedItem)
                executeCommand(command)
                _uiState.update {
                    it.copy(
                        selectedItemId = placedItem.id,
                        placingDecorItemId = null,
                        interactionMode = InteractionMode.SELECTING_ITEM
                    )
                }
            }
            is EditorEvent.StartPlacingItem -> {
                onEvent(
                    EditorEvent.PlaceItem(
                        decorItemId = event.decorItemId,
                        x = 0f,
                        y = 0f
                    )
                )
            }
            is EditorEvent.ConfirmPlacingItem -> {
                val placingId = uiState.value.placingDecorItemId
                if (placingId != null) {
                    val catalogItem = uiState.value.catalogItems.find { it.id == placingId }
                    if (catalogItem != null) {
                        val placedItem = PlacedItem(
                            id = UUID.randomUUID().toString(),
                            itemId = placingId,
                            x = uiState.value.placingX,
                            y = uiState.value.placingY,
                            scale = 1.0f,
                            rotation = 0.0f,
                            layer = catalogItem.layer,
                            zIndex = (uiState.value.scene?.placedItems?.maxOfOrNull { it.zIndex } ?: 0) + 1,
                            locked = false
                        )
                        val command = PlaceItemCommand(placedItem)
                        executeCommand(command)
                    }
                }
                _uiState.update {
                    it.copy(
                        placingDecorItemId = null,
                        interactionMode = InteractionMode.IDLE
                    )
                }
            }
            is EditorEvent.CancelPlacingItem -> {
                _uiState.update {
                    it.copy(
                        placingDecorItemId = null,
                        interactionMode = InteractionMode.IDLE
                    )
                }
            }
            is EditorEvent.MoveItem -> {
                val currentScene = uiState.value.scene ?: return
                val placedItem = currentScene.placedItems.find { it.id == event.itemId } ?: return
                
                if (placedItem.x == event.x && placedItem.y == event.y) return

                val command = MoveItemCommand(
                    itemId = event.itemId,
                    oldX = placedItem.x,
                    oldY = placedItem.y,
                    newX = event.x,
                    newY = event.y
                )
                executeCommand(command)
            }
            is EditorEvent.PreviewMoveItem -> {
                val currentScene = uiState.value.scene ?: return
                val placedItem = currentScene.placedItems.find { it.id == event.itemId } ?: return
                val previewScene = currentScene.copy(
                    placedItems = currentScene.placedItems.map {
                        if (it.id == event.itemId) {
                            it.copy(
                                x = event.x.coerceIn(RoomWorld.MIN_X_METERS, RoomWorld.MAX_X_METERS),
                                y = event.y.coerceIn(RoomWorld.MIN_Z_METERS, RoomWorld.MAX_Z_METERS)
                            )
                        } else {
                            it
                        }
                    }
                )
                if (placedItem.x != event.x || placedItem.y != event.y) {
                    _uiState.update { it.copy(scene = previewScene, selectedItemId = event.itemId) }
                }
            }
            is EditorEvent.CommitMoveItem -> {
                if (event.oldX == event.newX && event.oldY == event.newY) return
                executeCommand(
                    MoveItemCommand(
                        itemId = event.itemId,
                        oldX = event.oldX,
                        oldY = event.oldY,
                        newX = event.newX,
                        newY = event.newY
                    )
                )
            }
            is EditorEvent.MoveItemDelta -> {
                val placingId = uiState.value.placingDecorItemId
                if (uiState.value.interactionMode == InteractionMode.PLACING_ITEM && placingId != null) {
                    // Di chuyển item đang đặt tạm thời
                    _uiState.update {
                        it.copy(
                            placingX = (it.placingX + event.dx).coerceIn(RoomWorld.MIN_X_METERS, RoomWorld.MAX_X_METERS),
                            placingY = (it.placingY + event.dy).coerceIn(RoomWorld.MIN_Z_METERS, RoomWorld.MAX_Z_METERS)
                        )
                    }
                } else {
                    // Di chuyển item đã đặt
                    val currentScene = uiState.value.scene ?: return
                    val placedItem = currentScene.placedItems.find { it.id == event.itemId } ?: return
                    val newX = (placedItem.x + event.dx).coerceIn(RoomWorld.MIN_X_METERS, RoomWorld.MAX_X_METERS)
                    val newY = (placedItem.y + event.dy).coerceIn(RoomWorld.MIN_Z_METERS, RoomWorld.MAX_Z_METERS)
                    
                    val command = MoveItemCommand(
                        itemId = event.itemId,
                        oldX = placedItem.x,
                        oldY = placedItem.y,
                        newX = newX,
                        newY = newY
                    )
                    executeCommand(command)
                }
            }
            is EditorEvent.UpdateItemTransform -> {
                val currentScene = uiState.value.scene ?: return
                val placedItem = currentScene.placedItems.find { it.id == event.itemId } ?: return

                if (placedItem.scale == event.scale && placedItem.rotation == event.rotation) return

                val command = TransformItemCommand(
                    itemId = event.itemId,
                    oldScale = placedItem.scale,
                    oldRotation = placedItem.rotation,
                    newScale = event.scale,
                    newRotation = event.rotation
                )
                executeCommand(command)
            }
            is EditorEvent.DeleteItem -> {
                val currentScene = uiState.value.scene ?: return
                val placedItem = currentScene.placedItems.find { it.id == event.itemId } ?: return
                
                val command = DeleteItemCommand(placedItem)
                executeCommand(command)

                if (uiState.value.selectedItemId == event.itemId) {
                    _uiState.update {
                        it.copy(selectedItemId = null, interactionMode = InteractionMode.IDLE)
                    }
                }
            }
            is EditorEvent.DuplicateItem -> {
                val currentScene = uiState.value.scene ?: return
                val placedItem = currentScene.placedItems.find { it.id == event.itemId } ?: return
                val catalogItem = uiState.value.catalogItems.find { it.id == placedItem.itemId } ?: return
                
                // Tạo bản sao lệch tọa độ 50f
                val duplicated = PlacedItem(
                    id = UUID.randomUUID().toString(),
                    itemId = placedItem.itemId,
                    x = (placedItem.x + 0.3f).coerceIn(RoomWorld.MIN_X_METERS, RoomWorld.MAX_X_METERS),
                    y = (placedItem.y + 0.3f).coerceIn(RoomWorld.MIN_Z_METERS, RoomWorld.MAX_Z_METERS),
                    scale = placedItem.scale,
                    rotation = placedItem.rotation,
                    layer = placedItem.layer,
                    zIndex = (currentScene.placedItems.maxOfOrNull { it.zIndex } ?: 0) + 1,
                    locked = false
                )
                val command = PlaceItemCommand(duplicated)
                executeCommand(command)
                
                // Tự động chọn bản sao vừa nhân bản
                _uiState.update {
                    it.copy(selectedItemId = duplicated.id, interactionMode = InteractionMode.SELECTING_ITEM)
                }
            }
            is EditorEvent.ChangeTool -> {
                _uiState.update {
                    it.copy(activeTool = event.tool)
                }
            }
            is EditorEvent.TogglePreviewMode -> {
                _uiState.update {
                    it.copy(isPreviewMode = event.preview)
                }
            }
            is EditorEvent.UndoClicked -> {
                if (undoStack.isNotEmpty()) {
                    val command = undoStack.pop()
                    val currentScene = uiState.value.scene ?: return
                    val newScene = command.undo(currentScene)
                    redoStack.push(command)
                    updateSceneState(newScene)
                }
            }
            is EditorEvent.RedoClicked -> {
                if (redoStack.isNotEmpty()) {
                    val command = redoStack.pop()
                    val currentScene = uiState.value.scene ?: return
                    val newScene = command.apply(currentScene)
                    undoStack.push(command)
                    updateSceneState(newScene)
                }
            }
            is EditorEvent.SaveClicked -> {
                viewModelScope.launch {
                    val scene = uiState.value.scene
                    if (scene != null) {
                        val saved = repository.saveScene(scene)
                        if (saved) {
                            _effects.emit(EditorEffect.ShowToast("Đã lưu phòng thành công!"))
                        } else {
                            _effects.emit(EditorEffect.ShowToast("Lưu phòng thất bại!"))
                        }
                    }
                }
            }
            is EditorEvent.ExportClicked -> {
                viewModelScope.launch {
                    val scene = uiState.value.scene
                    val items = uiState.value.catalogItems
                    if (scene != null) {
                        val file = exporter.exportToPng(scene, items)
                        if (file != null) {
                            _effects.emit(EditorEffect.ShowExportSuccess(file.absolutePath))
                        } else {
                            _effects.emit(EditorEffect.ShowToast("Xuất ảnh thất bại!"))
                        }
                    }
                }
            }
        }
    }

    private fun executeCommand(command: EditorCommand) {
        val currentScene = uiState.value.scene ?: return
        val newScene = command.apply(currentScene)
        
        undoStack.push(command)
        if (undoStack.size > MAX_UNDO_STEPS) {
            undoStack.removeAt(0)
        }
        redoStack.clear() // Xóa redo stack khi có command mới

        updateSceneState(newScene)
    }

    private fun updateSceneState(newScene: RoomScene) {
        _uiState.update {
            it.copy(
                scene = newScene,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
        
        // Trigger autosave
        viewModelScope.launch {
            saveStateTrigger.emit(newScene)
        }
    }
}
