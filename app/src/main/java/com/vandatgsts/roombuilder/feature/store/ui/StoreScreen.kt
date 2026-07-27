package com.vandatgsts.roombuilder.feature.store.ui

import com.vandatgsts.roombuilder.feature.store.viewmodel.*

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.vandatgsts.roombuilder.core.asset.AssetUrlResolver
import com.vandatgsts.roombuilder.core.model.DecorItem
import com.vandatgsts.roombuilder.core.model.ItemCategory
import com.vandatgsts.roombuilder.core.model.Rarity
import org.koin.androidx.compose.koinViewModel

@Composable
fun StoreRoute(
    modifier: Modifier = Modifier,
    viewModel: StoreViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(viewModel.effects) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is StoreEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Mỗi khi màn hình Store được hiển thị lại, load lại dữ liệu (để đồng bộ coins mới kiếm từ Home)
    LaunchedEffect(Unit) {
        viewModel.loadStoreData()
    }

    StoreScreen(
        state = state,
        onBuyClicked = viewModel::buyItem,
        getPrice = viewModel::getItemPrice,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreScreen(
    state: StoreUiState,
    onBuyClicked: (String) -> Unit,
    getPrice: (Rarity) -> Int,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Cozy Store",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE4E1EE)
                    )
                },
                actions = {
                    // Hiển thị số Coins của user ở Header
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .background(Color(0xFF23222B), RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(text = "🪙", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${state.coins} Xu",
                            color = Color(0xFFF4A261),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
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
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF6C63FF))
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Tiêu đề nhỏ giới thiệu
                    Text(
                        text = "Mở khóa thêm đồ nội thất để trang trí căn phòng trong mơ của bạn!",
                        color = Color(0xFF9E9CAF),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(state.items) { item ->
                            val isUnlocked = state.unlockedItemIds.contains(item.id)
                            StoreItemCard(
                                item = item,
                                isUnlocked = isUnlocked,
                                price = getPrice(item.rarity),
                                onBuyClick = { onBuyClicked(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StoreItemCard(
    item: DecorItem,
    isUnlocked: Boolean,
    price: Int,
    onBuyClick: () -> Unit
) {
    val context = LocalContext.current
    val imageUrl = AssetUrlResolver.resolveAssetUrl(context, item.imagePath, item.category)

    val rarityColor = when (item.rarity) {
        Rarity.COMMON -> Color(0xFF8D99AE)
        Rarity.RARE -> Color(0xFF457B9D)
        Rarity.EPIC -> Color(0xFF9B5DE5)
        Rarity.LEGENDARY -> Color(0xFFF15BB5)
    }

    val gradientColors = when (item.category) {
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
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1A22)),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Ảnh và Rarity Tag
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.verticalGradient(colors = gradientColors))
            ) {
                // Tự tải ảnh nếu thiếu asset local
                SubcomposeAsyncImage(
                    model = imageUrl,
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                        }
                    },
                    error = {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(text = "🪵", fontSize = 32.sp)
                        }
                    }
                )

                // Rarity Tag
                Box(
                    modifier = Modifier
                        .padding(8.dp)
                        .background(rarityColor.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .align(Alignment.TopStart)
                ) {
                    Text(
                        text = item.rarity.name,
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tên và loại
            Text(
                text = item.name,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = item.category.name,
                color = Color(0xFF7E7C8C),
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Nút Buy / Owned
            if (isUnlocked) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .background(Color(0xFF2D6A4F).copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                        .border(1.dp, Color(0xFF52B788).copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✓ Đã Sở Hữu",
                        color = Color(0xFF52B788),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .background(Color(0xFF6C63FF), RoundedCornerShape(10.dp))
                        .clickable { onBuyClick() }
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🪙", fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$price Xu",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
