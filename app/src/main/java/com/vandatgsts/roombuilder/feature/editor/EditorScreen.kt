package com.vandatgsts.roombuilder.feature.editor

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.vandatgsts.roombuilder.R
import com.vandatgsts.roombuilder.core.asset.AssetUrlResolver
import com.vandatgsts.roombuilder.core.model.DecorItem
import com.vandatgsts.roombuilder.core.model.ItemCategory
import com.vandatgsts.roombuilder.core.model.PlacedItem
import com.vandatgsts.roombuilder.core.model.Rarity
import org.koin.androidx.compose.koinViewModel

@Composable
fun EditorRoute(
    viewModel: EditorViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(viewModel.effects) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is EditorEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
                is EditorEffect.ShowExportSuccess -> {
                    Toast.makeText(context, "Xuất ảnh thành công!\nĐường dẫn: ${effect.filePath}", Toast.LENGTH_LONG).show()
                }
                is EditorEffect.NavigateBack -> {
                    onNavigateBack()
                }
            }
        }
    }

    EditorScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBackClicked = onNavigateBack,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    state: EditorUiState,
    onEvent: (EditorEvent) -> Unit,
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedCategoryTab by remember { mutableStateOf<ItemCategory?>(ItemCategory.DESK) }
    var currentDimension3D by remember { mutableStateOf(true) } // True = 3D, False = 2D

    Scaffold(
        topBar = {
            if (!state.isPreviewMode) {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = "🚀", fontSize = 20.sp)
                            Column {
                                Text(
                                    text = "MY",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFC4C0FF),
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "SETUP",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        Text(
                            text = "← Back",
                            color = Color.LightGray,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .padding(start = 16.dp, end = 8.dp)
                                .clickable { onBackClicked() }
                        )
                    },
                    actions = {
                        // Nút PREVIEW toggle
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9999.dp))
                                .background(Color(0xFF282A30))
                                .clickable { onEvent(EditorEvent.TogglePreviewMode(true)) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "PREVIEW",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        // Credits indicator
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(Color(0xFF282A30), RoundedCornerShape(9999.dp))
                                .border(1.dp, Color(0xFF464555).copy(alpha = 0.2f), RoundedCornerShape(9999.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(text = "🪙", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "389",
                                color = Color(0xFFE2E2EB),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        // Nút SAVE giống Figma (nền gradient xanh tím nhạt)
                        Box(
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .clip(RoundedCornerShape(9999.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(Color(0xFFC4C0FF), Color(0xFFD0BCFF))
                                    )
                                )
                                .clickable { onEvent(EditorEvent.SaveClicked) }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "SAVE",
                                color = Color(0xFF2000A4),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF111319).copy(alpha = 0.95f)
                    )
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (state.isPreviewMode) PaddingValues(0.dp) else innerPadding),
            color = Color(0xFF111319)
        ) {
            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFFC4C0FF))
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {

                    // 1. Room Canvas (Chứa sơ đồ phòng, items, Bounding Box...)
                    state.scene?.let { scene ->
                        RoomCanvas(
                            scene = scene,
                            catalogItems = state.catalogItems,
                            selectedItemId = state.selectedItemId,
                            interactionMode = state.interactionMode,
                            placingDecorItemId = state.placingDecorItemId,
                            placingX = state.placingX,
                            placingY = state.placingY,
                            activeTool = state.activeTool,
                            isPreviewMode = state.isPreviewMode,
                            onEvent = onEvent,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Nếu ở chế độ PREVIEW mode, hiển thị một nút exit lơ lửng ở góc trên để quay lại chỉnh sửa
                    if (state.isPreviewMode) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(20.dp)
                                .shadow(8.dp, CircleShape)
                                .clip(CircleShape)
                                .background(Color(0xDC1B1A22))
                                .clickable { onEvent(EditorEvent.TogglePreviewMode(false)) }
                                .padding(12.dp)
                        ) {
                            Text(text = "✕ Exit Preview", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        // Vẫn cho phép xuất ảnh ở preview mode
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(20.dp)
                                .shadow(8.dp, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xDC1B1A22))
                                .clickable { onEvent(EditorEvent.ExportClicked) }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(text = "📸 Xuất Ảnh PNG", color = Color(0xFF3CD7FF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (!state.isPreviewMode) {
                        // 2. Toolbar Vertical Floating Left (Figma style)
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 16.dp)
                                .shadow(8.dp, RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xCC1A1D29))
                                .border(1.dp, Color(0xFF918FA1).copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ToolbarToolButton(
                                label = "Select",
                                emojiIcon = "👆",
                                isSelected = state.activeTool == EditorTool.SELECT,
                                onClick = { onEvent(EditorEvent.ChangeTool(EditorTool.SELECT)) }
                            )
                            ToolbarToolButton(
                                label = "Move",
                                emojiIcon = "✋",
                                isSelected = state.activeTool == EditorTool.MOVE,
                                onClick = { onEvent(EditorEvent.ChangeTool(EditorTool.MOVE)) }
                            )
                            ToolbarToolButton(
                                label = "Rotate",
                                emojiIcon = "🔄",
                                isSelected = state.activeTool == EditorTool.ROTATE,
                                onClick = { onEvent(EditorEvent.ChangeTool(EditorTool.ROTATE)) }
                            )
                            ToolbarToolButton(
                                label = "Scale",
                                emojiIcon = "🔍",
                                isSelected = state.activeTool == EditorTool.SCALE,
                                onClick = { onEvent(EditorEvent.ChangeTool(EditorTool.SCALE)) }
                            )
                            
                            // Divider
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .height(1.dp)
                                    .background(Color(0xFF464555).copy(alpha = 0.3f))
                            )

                            ToolbarToolButton(
                                label = "Delete",
                                emojiIcon = "🗑️",
                                isSelected = false,
                                onClick = {
                                    state.selectedItemId?.let { onEvent(EditorEvent.DeleteItem(it)) }
                                }
                            )
                        }

                        // 3. Floating Tools Top-Left (Undo, Redo, Export)
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 16.dp, top = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FloatingActionIconButton(
                                emojiIcon = "↩️",
                                isEnabled = state.canUndo,
                                onClick = { onEvent(EditorEvent.UndoClicked) }
                            )
                            FloatingActionIconButton(
                                emojiIcon = "↪️",
                                isEnabled = state.canRedo,
                                onClick = { onEvent(EditorEvent.RedoClicked) }
                            )
                            FloatingActionIconButton(
                                emojiIcon = "📸",
                                isEnabled = true,
                                onClick = { onEvent(EditorEvent.ExportClicked) }
                            )
                        }

                        // 4. Panel điều khiển Scale / Rotate phụ (dưới dạng Slide-out Inspector)
                        val selectedPlacedItem = state.scene?.placedItems?.find { it.id == state.selectedItemId }
                        if (selectedPlacedItem != null && (state.activeTool == EditorTool.SCALE || state.activeTool == EditorTool.ROTATE)) {
                            InspectorSlidePanel(
                                placedItem = selectedPlacedItem,
                                activeTool = state.activeTool,
                                onTransformChange = { scale, rotation ->
                                    onEvent(EditorEvent.UpdateItemTransform(selectedPlacedItem.id, scale, rotation))
                                },
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 16.dp)
                            )
                        }

                        // 5. 2D/3D Dimension Toggle (Góc phải dưới Canvas)
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 16.dp, bottom = 240.dp) // Tránh drawer bên dưới
                                .shadow(8.dp, RoundedCornerShape(9999.dp))
                                .clip(RoundedCornerShape(9999.dp))
                                .background(Color(0xCC1A1D29))
                                .border(1.dp, Color(0xFF918FA1).copy(alpha = 0.1f), RoundedCornerShape(9999.dp))
                                .padding(4.dp)
                        ) {
                            DimensionToggleButton("2D", !currentDimension3D) { currentDimension3D = false }
                            DimensionToggleButton("3D", currentDimension3D) { currentDimension3D = true }
                        }

                        // 6. Joystick điều khiển tinh chỉnh coordinates (Chỉ xuất hiện khi di chuyển item hoặc đang placing)
                        val joystickVisible = state.interactionMode == InteractionMode.PLACING_ITEM || 
                                (state.selectedItemId != null && state.activeTool == EditorTool.MOVE)
                        
                        if (joystickVisible) {
                            val activeTargetId = state.selectedItemId ?: state.placingDecorItemId ?: ""
                            JoystickController(
                                onMoveDelta = { dx, dy ->
                                    onEvent(EditorEvent.MoveItemDelta(activeTargetId, dx, dy))
                                },
                                isPlacingMode = state.interactionMode == InteractionMode.PLACING_ITEM,
                                onConfirm = { onEvent(EditorEvent.ConfirmPlacingItem) },
                                onCancel = { onEvent(EditorEvent.CancelPlacingItem) },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 236.dp) // Nằm ngay trên drawer
                            )
                        }

                        // 7. Asset Drawer Bottom (Figma style)
                        AssetDrawerBottom(
                            catalogItems = state.catalogItems,
                            selectedTab = selectedCategoryTab,
                            onTabSelected = { selectedCategoryTab = it },
                            onItemClick = { decorItemId ->
                                onEvent(EditorEvent.StartPlacingItem(decorItemId))
                            },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ToolbarToolButton(
    label: String,
    emojiIcon: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) Color(0xFF8E94F2).copy(alpha = 0.2f) else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (isSelected) Color(0xFF8E94F2) else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = emojiIcon, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = if (isSelected) Color(0xFFC4C0FF) else Color(0xFFC7C4D8),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun FloatingActionIconButton(
    emojiIcon: String,
    isEnabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(if (isEnabled) Color(0xCC1A1D29) else Color(0x661A1D29))
            .border(1.dp, Color(0xFF918FA1).copy(alpha = 0.1f), CircleShape)
            .clickable(enabled = isEnabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = emojiIcon,
            fontSize = 16.sp,
            color = if (isEnabled) Color.White else Color.Gray
        )
    }
}

@Composable
fun DimensionToggleButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9999.dp))
            .background(if (isSelected) Color(0xFF33343B) else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isSelected) Color(0xFFC4C0FF) else Color(0xFF9E9CAF),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )
    }
}

@Composable
fun InspectorSlidePanel(
    placedItem: PlacedItem,
    activeTool: EditorTool,
    onTransformChange: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(280.dp)
            .shadow(12.dp, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xEC1A1D29)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF464555).copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (activeTool == EditorTool.SCALE) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Thu Phóng:", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(text = String.format("%.1fx", placedItem.scale), color = Color(0xFF3CD7FF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Slider(
                    value = placedItem.scale,
                    onValueChange = { onTransformChange(it, placedItem.rotation) },
                    valueRange = 0.5f..2.5f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF8E94F2),
                        activeTrackColor = Color(0xFF8E94F2)
                    )
                )
            } else if (activeTool == EditorTool.ROTATE) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Xoay Góc:", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(text = "${placedItem.rotation.toInt()}°", color = Color(0xFFC4C0FF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Slider(
                    value = placedItem.rotation,
                    onValueChange = { onTransformChange(placedItem.scale, it) },
                    valueRange = 0f..360f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF8E94F2),
                        activeTrackColor = Color(0xFF8E94F2)
                    )
                )
            }
        }
    }
}

@Composable
fun JoystickController(
    onMoveDelta: (Float, Float) -> Unit,
    isPlacingMode: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(16.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFA1E1F26))
            .border(1.dp, Color(0xFF464555).copy(alpha = 0.3f), RoundedCornerShape(24.dp))
            .padding(14.dp)
            .width(220.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Nhãn nhỏ
            Text(
                text = if (isPlacingMode) "ĐỊNH VỊ VẬT PHẨM" else "TINH CHỈNH TỌA ĐỘ",
                color = Color(0xFF918FA1),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            // Phím Lên
            JoystickButton("▲") { onMoveDelta(0f, -10f) }

            // Phím Trái, Tâm, Phải
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                JoystickButton("◀") { onMoveDelta(-10f, 0f) }

                // Ở trung tâm: Nếu là Placing mode hiển thị Confirm/Cancel, ngược lại hiển thị nút reset hoặc chấm nhỏ
                if (isPlacingMode) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2D6A4F))
                                .clickable { onConfirm() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "✓", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE76F51))
                                .clickable { onCancel() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "✕", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF8E94F2)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(Color.White, CircleShape)
                        )
                    }
                }

                JoystickButton("▶") { onMoveDelta(10f, 0f) }
            }

            // Phím Xuống
            JoystickButton("▼") { onMoveDelta(0f, 10f) }
        }
    }
}

@Composable
fun JoystickButton(
    arrow: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .shadow(2.dp, CircleShape)
            .clip(CircleShape)
            .background(Color(0xFF2A2B36))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text = arrow, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AssetDrawerBottom(
    catalogItems: List<DecorItem>,
    selectedTab: ItemCategory?,
    onTabSelected: (ItemCategory?) -> Unit,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .shadow(24.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xF2191B22)),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        border = BorderStroke(1.dp, Color(0xFF464555).copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Handle kéo
            Box(
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .size(48.dp, 6.dp)
                    .clip(RoundedCornerShape(9999.dp))
                    .background(Color(0xFF464555).copy(alpha = 0.4f))
            )

            // Category Chips (ROOM, WORKSPACE, BEDROOM, LIGHTING...)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(ItemCategory.entries) { category ->
                    val isTabSelected = selectedTab == category
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9999.dp))
                            .background(if (isTabSelected) Color(0xFFC4C0FF).copy(alpha = 0.15f) else Color(0xFF1E1F26))
                            .border(
                                width = 1.dp,
                                color = if (isTabSelected) Color(0xFFC4C0FF) else Color(0xFF464555).copy(alpha = 0.2f),
                                shape = RoundedCornerShape(9999.dp)
                            )
                            .clickable { onTabSelected(category) }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = category.name,
                            color = if (isTabSelected) Color(0xFFC4C0FF) else Color(0xFFC7C4D8),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Items List (Grid cuộn ngang)
            val filteredItems = catalogItems.filter { it.category == selectedTab }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(filteredItems) { item ->
                    AssetDrawerItemCard(
                        decorItem = item,
                        onClick = { onItemClick(item.id) }
                    )
                }

                // Add More Items Placeholder ở cuối danh sách giống Figma
                item {
                    Box(
                        modifier = Modifier
                            .size(120.dp, 120.dp)
                            .border(1.dp, Color(0xFF464555).copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .background(Color.Transparent)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .border(1.dp, Color(0xFF464555), CircleShape)
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "+", color = Color(0xFF464555), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "More Items", color = Color(0xFF464555), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AssetDrawerItemCard(
    decorItem: DecorItem,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val imageUrl = AssetUrlResolver.resolveAssetUrl(context, decorItem.imagePath, decorItem.category)

    val gradientColors = when (decorItem.category) {
        ItemCategory.DESK -> listOf(Color(0xFF8B5A2B), Color(0xFF5C3A21))
        ItemCategory.CHAIR -> listOf(Color(0xFFE07A5F), Color(0xFFC35136))
        ItemCategory.MONITOR -> listOf(Color(0xFF3D5A80), Color(0xFF293241))
        ItemCategory.KEYBOARD -> listOf(Color(0xFFE9C46A), Color(0xFFF4A261))
        ItemCategory.PC -> listOf(Color(0xFF457B9D), Color(0xFF1D3557))
        ItemCategory.LAMP -> listOf(Color(0xFFF4A261), Color(0xFFE76F51))
        ItemCategory.PLANT -> listOf(Color(0xFF52B788), Color(0xFF2D6A4F))
        ItemCategory.PET -> listOf(Color(0xFFF15BB5), Color(0xFF9B5DE5))
        ItemCategory.WALL_DECOR -> listOf(Color(0xFFD62828), Color(0xFF003049))
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111319)),
        border = BorderStroke(1.dp, Color(0xFF464555).copy(alpha = 0.2f)),
        modifier = Modifier
            .size(120.dp, 120.dp)
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Image Preview (chiếm 65% card)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(76.dp)
                    .background(Brush.verticalGradient(colors = gradientColors))
            ) {
                SubcomposeAsyncImage(
                    model = imageUrl,
                    contentDescription = decorItem.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(14.dp))
                        }
                    },
                    error = {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(text = "🪵", fontSize = 24.sp)
                        }
                    }
                )
            }

            // Text Info (chiếm 35% card)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = decorItem.name,
                    color = Color(0xFFE2E2EB),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = decorItem.rarity.name.lowercase().replaceFirstChar { it.uppercase() },
                    color = Color(0xFF918FA1),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
