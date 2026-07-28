package com.vandatgsts.roombuilder.feature.editor.ui

import com.vandatgsts.roombuilder.feature.editor.domain.*
import com.vandatgsts.roombuilder.feature.editor.state.*
import com.vandatgsts.roombuilder.feature.editor.viewmodel.*

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.vandatgsts.roombuilder.core.asset.AssetUrlResolver
import com.vandatgsts.roombuilder.core.model.DecorItem
import com.vandatgsts.roombuilder.core.model.ItemCategory
import com.vandatgsts.roombuilder.core.model.PlacedItem
import com.vandatgsts.roombuilder.core.model.RoomScene
import com.vandatgsts.roombuilder.core.model.RoomWorld

@Composable
fun RoomCanvas(
    scene: RoomScene,
    backgroundUri: String?,
    catalogItems: List<DecorItem>,
    selectedItemId: String?,
    interactionMode: InteractionMode,
    placingDecorItemId: String?,
    placingX: Float,
    placingY: Float,
    activeTool: EditorTool,
    isPreviewMode: Boolean,
    onEvent: (EditorEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF111319)) // Sleek dark canvas background
    ) {
        val screenW = constraints.maxWidth.toFloat()
        val screenH = constraints.maxHeight.toFloat()

        val worldW = scene.width
        val worldH = scene.height

        // Aspect fit scale factor
        val scaleX = screenW / worldW
        val scaleY = screenH / worldH
        val scaleFactor = minOf(scaleX, scaleY)

        val roomWidthPx = worldW * scaleFactor
        val roomHeightPx = worldH * scaleFactor

        val density = LocalDensity.current
        val roomWidthDp = with(density) { roomWidthPx.toDp() }
        val roomHeightDp = with(density) { roomHeightPx.toDp() }

        // Centered Canvas Room Box
        Box(
            modifier = Modifier
                .size(roomWidthDp, roomHeightDp)
                .align(Alignment.Center)
                .shadow(24.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1E1F26), Color(0xFF15171D)) // Cozy room gradient
                    )
                )
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        if (interactionMode == InteractionMode.PLACING_ITEM) {
                            // Tap to confirm placing item at this position
                            onEvent(EditorEvent.ConfirmPlacingItem)
                        } else {
                            onEvent(EditorEvent.SelectItem(null)) // Deselect
                        }
                    }
                }
        ) {
            backgroundUri?.let { uri ->
                SubcomposeAsyncImage(
                    model = uri,
                    contentDescription = "Background for ${scene.name}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    loading = { },
                    error = { }
                )
            }

            // 1. Draw a light overlay above the theme background for editor contrast.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0x14424973), Color(0x0A15171D))
                        )
                    )
            )

            // 2. Sắp xếp items theo Layer và zIndex trước khi vẽ để đảm bảo draw order đúng quy tắc
            val sortedItems = scene.placedItems.sortedWith(
                compareBy<PlacedItem> { it.layer.ordinal }
                    .thenBy { it.zIndex }
            )

            sortedItems.forEach { placedItem ->
                val catalogItem = catalogItems.find { it.id == placedItem.itemId }
                if (catalogItem != null) {
                    val itemWorldWidth = catalogItem.defaultWidth / RoomWorld.LEGACY_WIDTH_UNITS * worldW * placedItem.scale
                    val itemWorldHeight = catalogItem.defaultHeight / RoomWorld.LEGACY_HEIGHT_UNITS * worldH * placedItem.scale
                    val itemWidthPx = itemWorldWidth * scaleFactor
                    val itemHeightPx = itemWorldHeight * scaleFactor

                    // Tính toán tọa độ vẽ dựa trên điểm neo (Anchor) của vật phẩm
                    val renderX = placedItem.x + worldW / 2f - (catalogItem.anchorX * itemWorldWidth)
                    val renderY = placedItem.y + worldH / 2f - (catalogItem.anchorY * itemWorldHeight)

                    val renderXDp = with(density) { (renderX * scaleFactor).toDp() }
                    val renderYDp = with(density) { (renderY * scaleFactor).toDp() }
                    val itemWidthDp = with(density) { itemWidthPx.toDp() }
                    val itemHeightDp = with(density) { itemHeightPx.toDp() }

                val isSelected = placedItem.id == selectedItemId && !isPreviewMode
                val currentPlacedItem by rememberUpdatedState(placedItem)
                var dragStartX by remember(placedItem.id) { mutableStateOf(placedItem.x) }
                var dragStartY by remember(placedItem.id) { mutableStateOf(placedItem.y) }
                var dragX by remember(placedItem.id) { mutableStateOf(placedItem.x) }
                var dragY by remember(placedItem.id) { mutableStateOf(placedItem.y) }

                    Column(
                        modifier = Modifier
                            .offset(x = renderXDp, y = renderYDp)
                            .width(itemWidthDp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(itemWidthDp, itemHeightDp)
                                .shadow(
                                    elevation = if (isSelected) 16.dp else 2.dp,
                                    shape = RoundedCornerShape(8.dp),
                                    spotColor = if (isSelected) Color(0xFFC4C0FF) else Color.Black
                                )
                                .then(
                                    if (isSelected) {
                                        Modifier.border(
                                            width = 2.dp,
                                            color = Color(0xFFC4C0FF), // Bounding box màu tím
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                    } else Modifier
                                )
                                .pointerInput(placedItem.id, activeTool) {
                                    detectDragGestures(
                                        onDragStart = {
                                            dragStartX = currentPlacedItem.x
                                            dragStartY = currentPlacedItem.y
                                            dragX = currentPlacedItem.x
                                            dragY = currentPlacedItem.y
                                            onEvent(EditorEvent.SelectItem(currentPlacedItem.id))
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            if (activeTool == EditorTool.MOVE || activeTool == EditorTool.SELECT) {
                                                val deltaWorldX = dragAmount.x / scaleFactor
                                                val deltaWorldY = dragAmount.y / scaleFactor

                                                dragX = (dragX + deltaWorldX).coerceIn(-worldW / 2f, worldW / 2f)
                                                dragY = (dragY + deltaWorldY).coerceIn(-worldH / 2f, worldH / 2f)
                                                onEvent(EditorEvent.PreviewMoveItem(currentPlacedItem.id, dragX, dragY))
                                            }
                                        },
                                        onDragEnd = {
                                            onEvent(EditorEvent.CommitMoveItem(currentPlacedItem.id, dragStartX, dragStartY, dragX, dragY))
                                        },
                                        onDragCancel = {
                                            onEvent(EditorEvent.PreviewMoveItem(currentPlacedItem.id, dragStartX, dragStartY))
                                        }
                                    )
                                }
                                .clickable {
                                    onEvent(EditorEvent.SelectItem(placedItem.id))
                                }
                        ) {
                            ItemRenderer(catalogItem = catalogItem)

                            // Vẽ 8 handles ở các góc và cạnh nếu item được chọn
                            if (isSelected) {
                                AnchorHandle(Alignment.TopStart)
                                AnchorHandle(Alignment.TopCenter)
                                AnchorHandle(Alignment.TopEnd)
                                AnchorHandle(Alignment.CenterStart)
                                AnchorHandle(Alignment.CenterEnd)
                                AnchorHandle(Alignment.BottomStart)
                                AnchorHandle(Alignment.BottomCenter)
                                AnchorHandle(Alignment.BottomEnd)
                            }
                        }

                        // Floating Transform Menu ngay dưới item được chọn
                        if (isSelected) {
                            Spacer(modifier = Modifier.height(10.dp))
                            FloatingTransformMenu(
                                onDuplicate = { onEvent(EditorEvent.DuplicateItem(placedItem.id)) },
                                onRotate = {
                                    val newRotation = (placedItem.rotation + 45f) % 360f
                                    onEvent(EditorEvent.UpdateItemTransform(placedItem.id, placedItem.scale, newRotation))
                                },
                                onDelete = { onEvent(EditorEvent.DeleteItem(placedItem.id)) }
                            )
                        }
                    }
                }
            }

            // 3. Draw temporary placing item if in PLACING state
            if (interactionMode == InteractionMode.PLACING_ITEM && placingDecorItemId != null) {
                val placingItem = catalogItems.find { it.id == placingDecorItemId }
                if (placingItem != null) {
                    val itemWidthPx = placingItem.defaultWidth * scaleFactor
                    val itemHeightPx = placingItem.defaultHeight * scaleFactor

                    val renderX = placingX - (placingItem.anchorX * placingItem.defaultWidth)
                    val renderY = placingY - (placingItem.anchorY * placingItem.defaultHeight)

                    val renderXDp = with(density) { (renderX * scaleFactor).toDp() }
                    val renderYDp = with(density) { (renderY * scaleFactor).toDp() }
                    val itemWidthDp = with(density) { itemWidthPx.toDp() }
                    val itemHeightDp = with(density) { itemHeightPx.toDp() }

                    val targetXDp = with(density) { (placingX * scaleFactor).toDp() }
                    val targetYDp = with(density) { (placingY * scaleFactor).toDp() }

                    // Placement Target Indicator (Ground level)
                    Box(
                        modifier = Modifier
                            .offset(
                                x = targetXDp - 64.dp,
                                y = targetYDp - 32.dp
                            )
                            .size(128.dp, 64.dp)
                            .border(2.dp, Color(0xFFC4C0FF).copy(alpha = 0.5f), RoundedCornerShape(64.dp))
                    ) {
                        // Horizontal Divider
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .align(Alignment.Center)
                                .background(Color(0xFFC4C0FF).copy(alpha = 0.3f))
                        )
                        // Vertical Divider
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(1.dp)
                                .align(Alignment.Center)
                                .background(Color(0xFFC4C0FF).copy(alpha = 0.3f))
                        )
                        // Center dot
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .align(Alignment.Center)
                                .background(Color(0xFFC4C0FF), CircleShape)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .offset(x = renderXDp, y = renderYDp)
                            .size(itemWidthDp, itemHeightDp)
                            .border(2.dp, Color(0xFF3CD7FF), RoundedCornerShape(8.dp)) // Viền neon xanh ngọc
                            .shadow(12.dp, RoundedCornerShape(8.dp), spotColor = Color(0xFF3CD7FF))
                    ) {
                        ItemRenderer(catalogItem = placingItem)

                        // Nhãn TAP TO PLACE nổi ở trên item
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = (-36).dp)
                                .background(Color(0xEC111319), RoundedCornerShape(8.dp))
                                .border(1.dp, Color(0xFF3CD7FF).copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "👆 TAP TO PLACE",
                                color = Color(0xFF3CD7FF),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 4. Draw Empty Room State Hint if scene is empty and not placing anything
            if (scene.placedItems.isEmpty() && placingDecorItemId == null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x9C1A1D29))
                        .border(1.dp, Color(0xFF918FA1).copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 24.dp, vertical = 18.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "👆", fontSize = 28.sp)
                        Text(
                            text = "Tap an item below to start\ndecorating.",
                            color = Color(0xFFC7C4D8),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BoxScope.AnchorHandle(alignment: Alignment) {
    Box(
        modifier = Modifier
            .size(8.dp)
            .align(alignment)
            .background(Color.White, CircleShape)
            .border(1.dp, Color(0xFFC4C0FF), CircleShape)
    )
}

@Composable
fun ItemRenderer(catalogItem: DecorItem, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val url = remember(catalogItem) {
        AssetUrlResolver.resolveAssetUrl(context, catalogItem.imagePath, catalogItem.category)
    }

    SubcomposeAsyncImage(
        model = url,
        contentDescription = catalogItem.name,
        modifier = modifier.fillMaxSize(),
        contentScale = ContentScale.Fit,
        loading = {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = Color(0xFFC4C0FF),
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        error = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x11FF0000), RoundedCornerShape(8.dp))
                    .border(1.dp, Color.Red, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⚠️",
                    color = Color.Red,
                    fontSize = 14.sp
                )
            }
        }
    )
}

@Composable
fun FloatingTransformMenu(
    onDuplicate: () -> Unit,
    onRotate: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .background(Color(0xEC191B22), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF464555).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .shadow(8.dp, RoundedCornerShape(12.dp)),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "📄 Copy",
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { onDuplicate() }
        )
        Text(
            text = "🔄 Xoay",
            color = Color(0xFFC4C0FF),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { onRotate() }
        )
        Text(
            text = "🗑 Xóa",
            color = Color(0xFFE76F51),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { onDelete() }
        )
    }
}
