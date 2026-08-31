package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Game
import com.example.data.model.LibraryStatus
import com.example.data.model.UserLibraryItem
import com.example.data.model.UserProfile
import com.example.ui.components.AgeRatingBadge
import com.example.ui.components.CriticScoreBadge
import com.example.ui.components.GoogleSignInDialog
import com.example.ui.components.GoogleUserProfileTopBadge
import com.example.ui.components.PlatformIconList
import com.example.ui.components.UserScoreBadge
import com.example.ui.components.parseColorSafe
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberPrimaryLight
import com.example.ui.theme.GameBackground
import com.example.ui.theme.GameSurface
import com.example.ui.theme.GameSurfaceBorder
import com.example.ui.theme.GameSurfaceElevated
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GameViewModel

val LIBRARY_TABS = listOf(
    "Todos",
    LibraryStatus.FAVORITE.label,
    LibraryStatus.PLAYING.label,
    LibraryStatus.WANT_TO_PLAY.label,
    LibraryStatus.COMPLETED.label,
    LibraryStatus.DROPPED.label
)

@Composable
fun LibraryScreen(
    viewModel: GameViewModel,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToExplore: () -> Unit
) {
    val libraryItems by viewModel.userLibrary.collectAsStateWithLifecycle()
    val allGames by viewModel.allGames.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val isAuthLoading by viewModel.isAuthLoading.collectAsStateWithLifecycle()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var itemToEdit by remember { mutableStateOf<Pair<Game, UserLibraryItem>?>(null) }
    var showGoogleDialog by remember { mutableStateOf(false) }

    val gamesMap = remember(allGames) { allGames.associateBy { it.id } }

    val displayedItems = libraryItems.filter { item ->
        when (selectedTabIndex) {
            0 -> true
            1 -> item.status == LibraryStatus.FAVORITE || item.isFavorite
            2 -> item.status == LibraryStatus.PLAYING
            3 -> item.status == LibraryStatus.WANT_TO_PLAY
            4 -> item.status == LibraryStatus.COMPLETED
            5 -> item.status == LibraryStatus.DROPPED
            else -> true
        }
    }

    val totalHours = libraryItems.sumOf { it.hoursPlayed }
    val averagePersonalRating = libraryItems.mapNotNull { it.personalRating }.let { ratings ->
        if (ratings.isNotEmpty()) ratings.average() else null
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(GameBackground)
            .testTag("screen_user_library"),
        contentPadding = PaddingValues(bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Minha Biblioteca",
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )

                    GoogleUserProfileTopBadge(
                        user = currentUser,
                        onProfileClick = { showGoogleDialog = true }
                    )
                }

                // Stats Dashboard Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Stat 1: Total Games
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GameSurfaceElevated)
                            .border(1.dp, GameSurfaceBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(text = "Total Salvos", color = TextSecondary, fontSize = 11.sp)
                            Text(
                                text = "${libraryItems.size}",
                                color = CyberPrimaryLight,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    // Stat 2: Hours
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GameSurfaceElevated)
                            .border(1.dp, GameSurfaceBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(text = "Horas Jogadas", color = TextSecondary, fontSize = 11.sp)
                            Text(
                                text = "${totalHours}h",
                                color = NeonCyan,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    // Stat 3: Avg Rating
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GameSurfaceElevated)
                            .border(1.dp, GameSurfaceBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(text = "Média Pessoal", color = TextSecondary, fontSize = 11.sp)
                            Text(
                                text = if (averagePersonalRating != null) String.format("%.1f", averagePersonalRating) else "--",
                                color = NeonAmber,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }

        // Tabs
        item {
            ScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = GameBackground,
                contentColor = CyberPrimary,
                edgePadding = 16.dp,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = CyberPrimary,
                        height = 3.dp
                    )
                },
                divider = {}
            ) {
                LIBRARY_TABS.forEachIndexed { index, tabName ->
                    val isSelected = selectedTabIndex == index
                    Tab(
                        selected = isSelected,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Text(
                                text = tabName,
                                color = if (isSelected) TextPrimary else TextMuted,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }
        }

        // Library Items List
        if (displayedItems.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = "📚", fontSize = 48.sp)
                        Text(
                            text = "Nenhum jogo nesta lista",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Adicione jogos aos seus favoritos ou gerencie seu backlog de jogos!",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                        Button(
                            onClick = onNavigateToExplore,
                            colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("btn_library_explore")
                        ) {
                            Icon(imageVector = Icons.Default.Explore, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Explorar Jogos")
                        }
                    }
                }
            }
        } else {
            items(displayedItems, key = { it.gameId }) { libItem ->
                val game = gamesMap[libItem.gameId]
                if (game != null) {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        LibraryGameCard(
                            game = game,
                            libItem = libItem,
                            onClick = { onNavigateToDetail(game.id) },
                            onEdit = { itemToEdit = Pair(game, libItem) },
                            onRemove = { viewModel.removeFromLibrary(game.id) }
                        )
                    }
                }
            }
        }
    }

    // Edit Item Dialog
    if (itemToEdit != null) {
        val (game, libItem) = itemToEdit!!
        EditLibraryDialog(
            game = game,
            libItem = libItem,
            onDismiss = { itemToEdit = null },
            onSave = { newStatus, rating, notes, hours ->
                viewModel.setLibraryStatus(game.id, newStatus, rating, notes, hours)
                itemToEdit = null
            }
        )
    }

    if (showGoogleDialog) {
        GoogleSignInDialog(
            viewModel = viewModel,
            currentUser = currentUser,
            isLoading = isAuthLoading,
            onDismiss = { showGoogleDialog = false }
        )
    }
}

@Composable
fun LibraryGameCard(
    game: Game,
    libItem: UserLibraryItem,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onRemove: () -> Unit
) {
    val startColor = parseColorSafe(game.coverGradientStart, CyberPrimary)
    val endColor = parseColorSafe(game.coverGradientEnd, Color(0xFF0F172A))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, GameSurfaceBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("library_item_${game.id}"),
        colors = CardDefaults.cardColors(containerColor = GameSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon / Cover Avatar
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(listOf(startColor, endColor))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = game.iconEmoji, fontSize = 28.sp)
            }

            // Info Column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = game.title,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    AgeRatingBadge(ageRating = game.ageRating)
                }

                Text(
                    text = "${game.genre} • ${game.developer}",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Game description overview
                Text(
                    text = game.description,
                    color = TextMuted,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 15.sp
                )

                // Status & Rating Pill Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Status badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(CyberPrimary.copy(alpha = 0.2f))
                            .border(1.dp, CyberPrimary, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${libItem.status.emoji} ${libItem.status.label}",
                            color = CyberPrimaryLight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (libItem.hoursPlayed > 0) {
                        Text(
                            text = "⏱️ ${libItem.hoursPlayed}h",
                            color = NeonCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (libItem.personalRating != null) {
                        Text(
                            text = "⭐ ${String.format("%.1f", libItem.personalRating)}",
                            color = NeonAmber,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                if (libItem.personalNotes.isNotBlank()) {
                    Text(
                        text = "📝 \"${libItem.personalNotes}\"",
                        color = TextMuted,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Actions
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar",
                        tint = NeonCyan,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remover",
                        tint = NeonRose,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EditLibraryDialog(
    game: Game,
    libItem: UserLibraryItem,
    onDismiss: () -> Unit,
    onSave: (LibraryStatus, Double?, String, Int) -> Unit
) {
    var status by remember { mutableStateOf(libItem.status) }
    var rating by remember { mutableDoubleStateOf(libItem.personalRating ?: 9.0) }
    var hasRating by remember { mutableStateOf(libItem.personalRating != null) }
    var notes by remember { mutableStateOf(libItem.personalNotes) }
    var hours by remember { mutableIntStateOf(libItem.hoursPlayed) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, GameSurfaceBorder, RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = GameSurface)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Gerenciar: ${game.title}",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                // Status Choices
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "Status na Biblioteca:", color = TextSecondary, fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            LibraryStatus.FAVORITE,
                            LibraryStatus.PLAYING,
                            LibraryStatus.COMPLETED,
                            LibraryStatus.WANT_TO_PLAY
                        ).forEach { s ->
                            val isSelected = status == s
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) CyberPrimary else GameSurfaceElevated)
                                    .clickable { status = s }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${s.emoji} ${s.label.take(6)}",
                                    color = if (isSelected) Color.White else TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                // Hours
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Horas Jogadas:", color = TextSecondary, fontSize = 12.sp)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { if (hours > 0) hours-- },
                            colors = ButtonDefaults.buttonColors(containerColor = GameSurfaceElevated),
                            shape = RoundedCornerShape(8.dp)
                        ) { Text("-", color = TextPrimary) }
                        Text(text = "${hours}h", color = NeonCyan, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = { hours++ },
                            colors = ButtonDefaults.buttonColors(containerColor = GameSurfaceElevated),
                            shape = RoundedCornerShape(8.dp)
                        ) { Text("+", color = TextPrimary) }
                    }
                }

                // Personal Notes
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Anotações Pessoais") },
                    placeholder = { Text("Ex: Boss mais difícil, build usada...") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberPrimary,
                        unfocusedBorderColor = GameSurfaceBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                // Save
                Button(
                    onClick = {
                        onSave(status, if (hasRating) rating else null, notes, hours)
                    },
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Salvar Alterações", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
