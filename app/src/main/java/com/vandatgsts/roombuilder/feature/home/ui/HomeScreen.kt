package com.vandatgsts.roombuilder.feature.home.ui

import com.vandatgsts.roombuilder.feature.home.state.*
import com.vandatgsts.roombuilder.feature.home.viewmodel.*

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vandatgsts.roombuilder.core.model.DecorItem
import com.vandatgsts.roombuilder.core.model.ItemCategory
import com.vandatgsts.roombuilder.core.model.LayerType
import com.vandatgsts.roombuilder.core.model.Rarity
import com.vandatgsts.roombuilder.core.model.RoomScene
import coil.compose.AsyncImage
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeRoute(
    onOpenEditor: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.onEvent(HomeEvent.RefreshUserData)
    }

    HomeScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onOpenEditor = onOpenEditor,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
    onOpenEditor: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // User Avatar
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF35343E)),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = "file:///android_asset/home/user_avatar.png",
                                contentDescription = "User avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Text(
                            text = "My Setup",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE4E1EE)
                        )
                    }
                },
                actions = {
                    // Hiển thị Coins ở Header
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .background(Color(0xFF23222B), RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(text = "🪙", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${state.coins} Xu",
                            color = Color(0xFFF4A261),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F1117)
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = Color(0xFF0F1117) // Dark background
        ) {
            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF6C63FF))
                }
            } else {
                val scrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // 1. Section Hero: Current Workspace
                    val activeRoom = state.rooms.firstOrNull()
                    HeroWorkspaceCard(
                        room = activeRoom,
                        onContinueClick = {
                            val roomId = activeRoom?.id ?: "default_room"
                            onOpenEditor(roomId)
                        }
                    )

                    // 2. Daily Login Reward
                    DailyRewardCard(
                        isClaimed = !state.canClaimDailyReward,
                        onClaimClick = {
                            onEvent(HomeEvent.ClaimDailyReward)
                            Toast.makeText(context, "Nhận thành công +200 Xu thiết kế!", Toast.LENGTH_SHORT).show()
                        }
                    )

                    // 3. Recent Unlocks
                    RecentUnlocksSection(
                        items = MOCK_RECENT_ITEMS,
                        onItemClick = { item ->
                            Toast.makeText(context, "Unlocked: ${item.name}", Toast.LENGTH_SHORT).show()
                        }
                    )

                    // 4. Featured Spaces
                    FeaturedSpacesSection(
                        onSpaceClick = { spaceName ->
                            Toast.makeText(context, "Opening template: $spaceName", Toast.LENGTH_SHORT).show()
                            // Có thể tạo nhanh một phòng dựa trên template
                            val newRoomName = "My $spaceName"
                            onEvent(HomeEvent.CreateRoom(newRoomName))
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun HeroWorkspaceCard(
    room: RoomScene?,
    onContinueClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = Color(0x6C63FF66),
                spotColor = Color(0x6C63FF66)
            ),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1A1D29)
        ),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E3348))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 3D Setup Preview Image Placeholder (Cozy Cyberpunk Room Render Mockup)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF3F3D56), Color(0xFF1A1D29))
                        )
                    )
            ) {
                AsyncImage(
                    model = "file:///android_asset/home/current_workspace.png",
                    contentDescription = "Current workspace preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0x0C6C63FF), Color(0x0C3CD7FF))
                            )
                        )
                )

                // Nhãn trạng thái mờ (Blur overlay badges)
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusBadge(text = "Main Room")
                    StatusBadge(text = "Active", textColor = Color(0xFFC4C0FF))
                }
            }

            // Room details and action button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = room?.name ?: "Cyber-Neon Sanctuary",
                        color = Color(0xFFE4E1EE),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Last edited 2 hours ago",
                        color = Color(0xFFC7C4D8),
                        fontSize = 13.sp
                    )
                }

                Button(
                    onClick = onContinueClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6C63FF)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    Text(
                        text = "Continue Decorating",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun StatusBadge(text: String, textColor: Color = Color(0xFFE4E1EE)) {
    Box(
        modifier = Modifier
            .background(Color(0x1AFFFFFF), RoundedCornerShape(4.dp))
            .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(4.dp))
            .padding(horizontal = 9.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun DailyRewardCard(
    isClaimed: Boolean,
    onClaimClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1A1D29)
        ),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (isClaimed) Color(0xFF2E3348) else Color(0x333CD7FF)
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Hiệu ứng phát sáng nhẹ ở góc phải
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(96.dp)
                    .offset(x = 16.dp, y = (-16).dp)
                    .blur(20.dp)
                    .background(Color(0x123CD7FF), CircleShape)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Gift Icon Box
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2A2933))
                            .border(1.dp, Color(0x0DFFFFFF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🎁", fontSize = 20.sp)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Daily Login Reward",
                            color = Color(0xFFE4E1EE),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = if (isClaimed) "Claimed today" else "+50 Setup Coins",
                            color = if (isClaimed) Color.Gray else Color(0xFF3CD7FF),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Claim Button
                Button(
                    onClick = onClaimClick,
                    enabled = !isClaimed,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isClaimed) Color(0xFF252836) else Color(0x1F3CD7FF),
                        disabledContainerColor = Color(0xFF1E202B)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.dp,
                        color = if (isClaimed) Color.Transparent else Color(0x333CD7FF)
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (isClaimed) "Claimed" else "Claim",
                        color = if (isClaimed) Color.Gray else Color(0xFF3CD7FF),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun RecentUnlocksSection(
    items: List<DecorItem>,
    onItemClick: (DecorItem) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "Recent Unlocks",
                color = Color(0xFFE4E1EE),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "View All",
                color = Color(0xFFC4C0FF),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable { }
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(items) { item ->
                RecentUnlockCard(item = item, onClick = { onItemClick(item) })
            }
        }
    }
}

@Composable
fun RecentUnlockCard(
    item: DecorItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1A1D29)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Image Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF2A2933)),
                contentAlignment = Alignment.Center
            ) {
                // Category emoji mock image
                val emoji = when (item.category) {
                    ItemCategory.LAMP -> "💡"
                    ItemCategory.CHAIR -> "🪑"
                    ItemCategory.KEYBOARD -> "⌨️"
                    else -> "🪵"
                }
                AsyncImage(
                    model = when (item.id) {
                        "lamp_recent" -> "file:///android_asset/home/smart_lamp.png"
                        "chair_recent" -> "file:///android_asset/home/ergo_chair.png"
                        else -> "file:///android_asset/home/mechanical_keyboard.png"
                    },
                    contentDescription = item.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(8.dp)
                )

                // Dot indicator for new item
                if (item.id == "chair_recent") {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(8.dp)
                            .background(Color(0xFF3CD7FF), CircleShape)
                            .shadow(4.dp, CircleShape)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.name,
                    color = Color(0xFFE4E1EE),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1
                )
                Text(
                    text = item.category.name,
                    color = Color(0xFFC7C4D8),
                    fontSize = 10.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun FeaturedSpacesSection(
    onSpaceClick: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Featured Spaces",
            color = Color(0xFFE4E1EE),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FeaturedSpaceCard(
                title = "Neon District",
                itemsCount = 24,
                imagePath = "file:///android_asset/home/featured_neon.png",
                gradientColors = listOf(Color(0xFF6A0dad), Color(0xFF1A1D29)),
                onClick = { onSpaceClick("Neon District") }
            )

            FeaturedSpaceCard(
                title = "Zen Minimal",
                itemsCount = 18,
                imagePath = "file:///android_asset/home/featured_zen.png",
                gradientColors = listOf(Color(0xFF2D5A27), Color(0xFF1A1D29)),
                onClick = { onSpaceClick("Zen Minimal") }
            )
        }
    }
}

@Composable
fun FeaturedSpaceCard(
    title: String,
    itemsCount: Int,
    imagePath: String,
    gradientColors: List<Color>,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(192.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1A1D29)
        ),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E3348))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(gradientColors))
        ) {
            AsyncImage(
                model = imagePath,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xE61A1D29))
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = title,
                        color = Color(0xFFE4E1EE),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$itemsCount Items",
                        color = Color(0xFFC4C0FF),
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Arrow Circle Button
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0x33FFFFFF))
                        .border(1.dp, Color(0x33FFFFFF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "→", color = Color.White, fontSize = 14.sp)
                }
            }
        }
    }
}

// Mock items for recent unlocks
val MOCK_RECENT_ITEMS = listOf(
    DecorItem("lamp_recent", "Lumina Pro", ItemCategory.LAMP, LayerType.DESK_ITEM, Rarity.RARE, "items/lamp_pixel.png", 80f, 120f, 0.5f, 0.9f),
    DecorItem("chair_recent", "Aero Chair v2", ItemCategory.CHAIR, LayerType.FURNITURE, Rarity.EPIC, "items/chair_ergo.png", 180f, 250f, 0.5f, 0.9f),
    DecorItem("keyboard_recent", "Mech Keyb 80%", ItemCategory.KEYBOARD, LayerType.DESK_ITEM, Rarity.COMMON, "items/keyboard_mech.png", 140f, 60f, 0.5f, 0.5f)
)
