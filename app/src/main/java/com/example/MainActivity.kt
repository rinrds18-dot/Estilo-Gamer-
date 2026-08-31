package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.navigation.BOTTOM_NAV_ITEMS
import com.example.ui.navigation.Screen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.GameDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.RandomGameScreen
import com.example.ui.screens.ReleasesScreen
import com.example.ui.screens.SearchFilterScreen
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberPrimaryLight
import com.example.ui.theme.GameBackground
import com.example.ui.theme.GameSurface
import com.example.ui.theme.GameSurfaceBorder
import com.example.ui.theme.GameVerseTheme
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GameVerseTheme {
                MainApp(viewModel = gameViewModel)
            }
        }
    }
}

@Composable
fun MainApp(viewModel: GameViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isDetailScreen = currentRoute?.startsWith("detail/") == true

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(GameBackground),
        bottomBar = {
            if (!isDetailScreen) {
                NavigationBar(
                    containerColor = GameSurface,
                    tonalElevation = 8.dp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        .border(1.dp, GameSurfaceBorder, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        .testTag("main_bottom_nav")
                ) {
                    BOTTOM_NAV_ITEMS.forEach { screen ->
                        val isSelected = currentRoute == screen.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(Screen.Home.route) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = screen.title,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                unselectedIconColor = TextMuted,
                                selectedTextColor = CyberPrimaryLight,
                                unselectedTextColor = TextMuted,
                                indicatorColor = CyberPrimary
                            ),
                            modifier = Modifier.testTag("nav_item_${screen.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(GameBackground)
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(Screen.Home.route) {
                    HomeScreen(
                        viewModel = viewModel,
                        onNavigateToDetail = { gameId ->
                            navController.navigate("detail/$gameId")
                        },
                        onNavigateToSearch = {
                            navController.navigate(Screen.Search.route)
                        },
                        onNavigateToRandom = {
                            navController.navigate(Screen.Random.route)
                        },
                        onNavigateToChat = {
                            navController.navigate(Screen.Chat.route)
                        }
                    )
                }

                composable(Screen.Search.route) {
                    SearchFilterScreen(
                        viewModel = viewModel,
                        onNavigateToDetail = { gameId ->
                            navController.navigate("detail/$gameId")
                        }
                    )
                }

                composable(Screen.Chat.route) {
                    ChatScreen(
                        viewModel = viewModel,
                        onNavigateToDetail = { gameId ->
                            navController.navigate("detail/$gameId")
                        }
                    )
                }

                composable(Screen.Random.route) {
                    RandomGameScreen(
                        viewModel = viewModel,
                        onNavigateToDetail = { gameId ->
                            navController.navigate("detail/$gameId")
                        }
                    )
                }

                composable(Screen.Library.route) {
                    LibraryScreen(
                        viewModel = viewModel,
                        onNavigateToDetail = { gameId ->
                            navController.navigate("detail/$gameId")
                        },
                        onNavigateToExplore = {
                            navController.navigate(Screen.Home.route)
                        }
                    )
                }

                composable(Screen.Releases.route) {
                    ReleasesScreen(
                        viewModel = viewModel,
                        onNavigateToDetail = { gameId ->
                            navController.navigate("detail/$gameId")
                        }
                    )
                }

                composable(
                    route = "detail/{gameId}",
                    arguments = listOf(navArgument("gameId") { type = NavType.LongType })
                ) { backStackEntry ->
                    val gameId = backStackEntry.arguments?.getLong("gameId") ?: 1L
                    GameDetailScreen(
                        gameId = gameId,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
