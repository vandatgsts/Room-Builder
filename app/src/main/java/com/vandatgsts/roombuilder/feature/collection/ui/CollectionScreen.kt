package com.vandatgsts.roombuilder.feature.collection.ui

import com.vandatgsts.roombuilder.feature.collection.viewmodel.*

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.vandatgsts.roombuilder.core.model.Rarity
import org.koin.androidx.compose.koinViewModel

@Composable
fun CollectionRoute(
    onOpenEditor: (String) -> Unit, // Giữ callback điều hướng nếu cần mở từ màn khác
    modifier: Modifier = Modifier,
    viewModel: CollectionViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadCollectionData()
    }

    CollectionScreen(
        state = state,
        onSearchQueryChange = viewModel::updateSearchQuery,
        onCategorySelect = viewModel::selectCategory,
        getCategoryProgress = viewModel::getCategoryProgress,
        getGlobalProgress = viewModel::getGlobalProgress,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionScreen(
    state: CollectionUiState,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelect: (ItemCategory?) -> Unit,
    getCategoryProgress: (ItemCategory) -> Pair<Int, Int>,
    getGlobalProgress: () -> Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF23222B)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🦊", fontSize = 16.sp)
                        }
                        Text(
                            text = "MY SETUP",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE4E1EE)
                        )
                    }
                },
                actions = {
                    // Coin indicator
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
                            text = "${state.coins} Credits",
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
            color = Color(0xFF0F1117)
        ) {
            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF6C63FF))
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    // Header Section: Search & Overall Progress
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Search Bar
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = { Text(text = "Search collection...", color = Color(0xFF464555)) },
                            leadingIcon = {
                                Text(text = "🔍", modifier = Modifier.padding(start = 8.dp))
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFF191B22),
                                unfocusedContainerColor = Color(0xFF191B22),
                                focusedBorderColor = Color(0xFF464555),
                                unfocusedBorderColor = Color(0xFF23222B),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Overall Completion Bento Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF1A1D29).copy(alpha = 0.6f))
                                .border(1.dp, Color(0xFFC7C4D8).copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .padding(20.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "GLOBAL COMPLETION",
                                    color = Color(0xFF918FA1),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                )

                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val progressPct = getGlobalProgress()
                                    Text(
                                        text = "$progressPct",
                                        color = Color(0xFFE2E2EB),
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "%",
                                        color = Color(0xFFC4C0FF),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                }

                                // Custom Progress Bar (Figma style)
                                val globalPct = getGlobalProgress().toFloat() / 100f
                                LinearProgressIndicator(
                                    progress = { globalPct },
                                    color = Color(0xFF3CD7FF),
                                    trackColor = Color(0xFF33343B),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(9999.dp))
                                )

                                Text(
                                    text = "${state.unlockedItemIds.intersect(state.items.map { it.id }.toSet()).size} / ${state.items.size} Items Collected",
                                    color = Color(0xFF464555),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    // Section - Filters & Set Progress
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "DREAM SPACES",
                            color = Color(0xFFC7C4D8),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        // Horizontal Set Progress Cards
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(ItemCategory.entries) { category ->
                                val (unlocked, total) = getCategoryProgress(category)
                                SetProgressCard(
                                    title = category.name.lowercase().replaceFirstChar { it.uppercase() },
                                    unlocked = unlocked,
                                    total = total,
                                    iconEmoji = getCategoryEmoji(category)
                                )
                            }
                        }

                        // Category Filter Chips
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item {
                                FilterChip(
                                    label = "ALL",
                                    isSelected = state.selectedCategory == null,
                                    onClick = { onCategorySelect(null) }
                                )
                            }
                            items(ItemCategory.entries) { category ->
                                FilterChip(
                                    label = category.name,
                                    isSelected = state.selectedCategory == category,
                                    onClick = { onCategorySelect(category) }
                                )
                            }
                        }
                    }

                    // Section - Collector Grid
                    val filteredItems = state.items.filter { item ->
                        val matchesSearch = item.name.contains(state.searchQuery, ignoreCase = true)
                        val matchesCategory = state.selectedCategory == null || item.category == state.selectedCategory
                        matchesSearch && matchesCategory
                    }

                    if (filteredItems.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "No items found", color = Color(0xFF464555), fontSize = 14.sp)
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(filteredItems) { item ->
                                val isUnlocked = state.unlockedItemIds.contains(item.id)
                                CollectorItemCard(
                                    item = item,
                                    isUnlocked = isUnlocked,
                                    onLockedClick = {
                                        Toast.makeText(context, "Hãy mở khóa vật phẩm này trong Cozy Store!", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SetProgressCard(
    title: String,
    unlocked: Int,
    total: Int,
    iconEmoji: String
) {
    Box(
        modifier = Modifier
            .size(170.dp, 96.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF191B22))
            .border(1.dp, Color(0xFF464555).copy(alpha = 0.2f), RoundedCornerShape(8.dp))
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = Color(0xFFE2E2EB),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(text = iconEmoji, fontSize = 12.sp)
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "$unlocked",
                        color = Color(0xFFE2E2EB),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "/$total",
                        color = Color(0xFF464555),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 1.dp)
                    )
                }

                val progress = if (total > 0) unlocked.toFloat() / total.toFloat() else 0f
                LinearProgressIndicator(
                    progress = { progress },
                    color = Color(0xFFC4C0FF),
                    trackColor = Color(0xFF33343B),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(9999.dp))
                )
            }
        }
    }
}

@Composable
fun FilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9999.dp))
            .background(if (isSelected) Color(0xFFC4C0FF) else Color(0xFF282A30))
            .then(
                if (!isSelected) {
                    Modifier.border(1.dp, Color(0xFF464555).copy(alpha = 0.3f), RoundedCornerShape(9999.dp))
                } else Modifier
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isSelected) Color(0xFF2000A4) else Color(0xFFC7C4D8),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )
    }
}

@Composable
fun CollectorItemCard(
    item: DecorItem,
    isUnlocked: Boolean,
    onLockedClick: () -> Unit
) {
    val context = LocalContext.current
    val imageUrl = AssetUrlResolver.resolveAssetUrl(context, item.imagePath, item.category)

    val borderModifier = when {
        !isUnlocked -> Modifier.border(1.dp, Color(0xFF464555).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
        item.rarity == Rarity.LEGENDARY -> Modifier
            .border(2.dp, Color(0xFF3CD7FF).copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .shadow(12.dp, RoundedCornerShape(12.dp), spotColor = Color(0xFF3CD7FF), ambientColor = Color(0xFF3CD7FF))
        item.rarity == Rarity.EPIC -> Modifier
            .border(2.dp, Color(0xFFC4C0FF).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .shadow(8.dp, RoundedCornerShape(12.dp), spotColor = Color(0xFFC4C0FF), ambientColor = Color(0xFFC4C0FF))
        else -> Modifier.border(1.dp, Color(0xFF464555).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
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

    val rarityColor = when (item.rarity) {
        Rarity.COMMON -> Color(0xFF8D99AE)
        Rarity.RARE -> Color(0xFF457B9D)
        Rarity.EPIC -> Color(0xFF9B5DE5)
        Rarity.LEGENDARY -> Color(0xFFF15BB5)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF191B22))
            .then(borderModifier)
            .clickable { if (!isUnlocked) onLockedClick() }
    ) {
        Column {
            // Image area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                    .background(Brush.verticalGradient(colors = gradientColors))
            ) {
                if (isUnlocked) {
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
                                Text(text = getCategoryEmoji(item.category), fontSize = 32.sp)
                            }
                        }
                    )

                    // Rarity badge
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .background(rarityColor, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .align(Alignment.TopEnd)
                    ) {
                        Text(
                            text = item.rarity.name,
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    // Lock icon overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🔒", fontSize = 40.sp)
                    }
                }
            }

            // Text info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isUnlocked) item.name else "???",
                    color = if (isUnlocked) Color(0xFFE2E2EB) else Color(0xFF464555),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )

                Text(
                    text = "${item.category.name} • ${item.rarity.name.lowercase().replaceFirstChar { it.uppercase() }}",
                    color = Color(0xFF464555),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}

fun getCategoryEmoji(category: ItemCategory): String {
    return when (category) {
        ItemCategory.DESK -> "🪵"
        ItemCategory.CHAIR -> "🪑"
        ItemCategory.MONITOR -> "🖥️"
        ItemCategory.KEYBOARD -> "⌨️"
        ItemCategory.PC -> "🖥️"
        ItemCategory.LAMP -> "💡"
        ItemCategory.PLANT -> "🌿"
        ItemCategory.PET -> "🐈"
        ItemCategory.WALL_DECOR -> "🖼️"
    }
}
