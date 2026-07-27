package com.vandatgsts.roombuilder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.vandatgsts.roombuilder.feature.collection.ui.CollectionRoute
import com.vandatgsts.roombuilder.feature.editor.ui.EditorRoute
import com.vandatgsts.roombuilder.feature.editor.viewmodel.EditorViewModel
import com.vandatgsts.roombuilder.feature.home.ui.HomeRoute
import com.vandatgsts.roombuilder.feature.profile.ui.ProfileRoute
import com.vandatgsts.roombuilder.feature.store.ui.StoreRoute
import com.vandatgsts.roombuilder.ui.theme.RoomBuilderTheme
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RoomBuilderTheme {
                RoomBuilderApp()
            }
        }
    }
}

data class NavigationItem(
    val route: String,
    val label: String,
    val icon: Int
)

@Composable
fun RoomBuilderApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val navigationItems = listOf(
        NavigationItem("home", "Home", R.drawable.ic_home),
        NavigationItem("collection", "Collection", R.drawable.ic_collection),
        NavigationItem("editor/default_room", "Editor", R.drawable.ic_editor),
        NavigationItem("store", "Store", R.drawable.ic_store),
        NavigationItem("profile", "Profile", R.drawable.ic_profile)
    )

    Scaffold(
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .shadow(16.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(Color(0xFF1B1A22), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                navigationItems.forEach { item ->
                    val isSelected = when {
                        item.route == "editor/default_room" -> currentRoute?.startsWith("editor/") == true
                        else -> currentRoute == item.route
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(80.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            // Capsule được chọn giống hệt thiết kế Figma
                            Box(
                                modifier = Modifier
                                    .size(72.dp, 60.dp)
                                    .background(Color(0xFF8E94F2), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = item.icon),
                                        contentDescription = item.label,
                                        tint = Color(0xFF1B1A24),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.label,
                                        color = Color(0xFF1B1A24),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        } else {
                            // Trạng thái bình thường
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = item.icon),
                                    contentDescription = item.label,
                                    tint = Color(0xFF9E9CAF),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.label,
                                    color = Color(0xFF9E9CAF),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        AppNavigation(
            navController = navController,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()) // Tránh BottomBar
        )
    }
}

@Composable
fun AppNavigation(
    navController: androidx.navigation.NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier
    ) {
        composable("home") {
            HomeRoute(
                onOpenEditor = { roomId ->
                    navController.navigate("editor/$roomId")
                }
            )
        }
        composable("collection") {
            CollectionRoute(
                onOpenEditor = { roomId ->
                    navController.navigate("editor/$roomId")
                }
            )
        }
        composable(
            route = "editor/{roomId}",
            arguments = listOf(navArgument("roomId") { type = NavType.StringType })
        ) {
            val viewModel: EditorViewModel = koinViewModel()
            EditorRoute(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable("store") {
            StoreRoute()
        }
        composable("profile") {
            ProfileRoute()
        }
    }
}
