package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Rankings", Icons.Default.SportsEsports)
    object Search : Screen("search", "Filtros", Icons.Default.Search)
    object Chat : Screen("chat", "Chat", Icons.Default.Forum)
    object Random : Screen("random", "Roleta", Icons.Default.Casino)
    object Library : Screen("library", "Biblioteca", Icons.Default.Bookmarks)
    object Releases : Screen("releases", "Lançamentos", Icons.Default.Notifications)
}

val BOTTOM_NAV_ITEMS = listOf(
    Screen.Home,
    Screen.Search,
    Screen.Chat,
    Screen.Random,
    Screen.Library,
    Screen.Releases
)
