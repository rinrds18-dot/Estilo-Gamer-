package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Game
import com.example.ui.components.ALL_GENRES
import com.example.ui.components.ALL_PLATFORMS
import com.example.ui.components.AddCommentDialog
import com.example.ui.components.AddGameDialog
import com.example.ui.components.AgeRatingBadge
import com.example.ui.components.CriticScoreBadge
import com.example.ui.components.PlatformIconList
import com.example.ui.components.ShareDialog
import com.example.ui.components.UserScoreBadge
import com.example.ui.components.getPlatformIcon
import com.example.ui.components.getPlatformShortCode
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
import com.example.ui.viewmodel.RouletteMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RandomGameScreen(
    viewModel: GameViewModel,
    onNavigateToDetail: (Long) -> Unit
) {
    val randomGame by viewModel.randomGame.collectAsStateWithLifecycle()
    val isSpinning by viewModel.isSpinning.collectAsStateWithLifecycle()
    val allGames by viewModel.allGames.collectAsStateWithLifecycle()
    val userLibrary by viewModel.userLibrary.collectAsStateWithLifecycle()
    val rouletteMode by viewModel.rouletteMode.collectAsStateWithLifecycle()
    val customRouletteGameIds by viewModel.customRouletteGameIds.collectAsStateWithLifecycle()

    var selectedFilterGenre by remember { mutableStateOf("Todos") }
    val selectedPlatforms = remember { mutableStateListOf<String>() }
    var showReviewDialog by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }
    var showAddGameDialog by remember { mutableStateOf(false) }
    var showSelectGamesDialog by remember { mutableStateOf(false) }

    val rotation = remember { Animatable(0f) }

    val currentPool = remember(rouletteMode, allGames, customRouletteGameIds, userLibrary) {
        when (rouletteMode) {
            RouletteMode.ALL_CATALOG -> allGames
            RouletteMode.MY_LIBRARY -> {
                val libIds = userLibrary.map { it.gameId }.toSet()
                allGames.filter { libIds.contains(it.id) }
            }
            RouletteMode.CUSTOM_ROULETTE -> {
                allGames.filter { customRouletteGameIds.contains(it.id) }
            }
        }
    }

    val eligibleGamesCount = remember(currentPool, selectedFilterGenre, selectedPlatforms.toList()) {
        currentPool.count { g ->
            val matchGenre = selectedFilterGenre == "Todos" || g.genre.equals(selectedFilterGenre, true)
            val matchPlatform = if (selectedPlatforms.isEmpty()) {
                true
            } else {
                selectedPlatforms.any { sp ->
                    g.platforms.contains(sp, ignoreCase = true) ||
                    (sp.contains("PlayStation", true) && g.platforms.contains("PS", true)) ||
                    (sp.contains("Xbox", true) && g.platforms.contains("Xbox", true)) ||
                    (sp.contains("Switch", true) && g.platforms.contains("Switch", true))
                }
            }
            matchGenre && matchPlatform
        }
    }

    LaunchedEffect(isSpinning) {
        if (isSpinning) {
            rotation.animateTo(
                targetValue = rotation.value + 360f * 3,
                animationSpec = tween(durationMillis = 600, easing = LinearEasing)
            )
        }
    }

    LaunchedEffect(allGames) {
        if (randomGame == null && allGames.isNotEmpty()) {
            viewModel.pickRandomGame()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GameBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 90.dp)
            .testTag("screen_random_game"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(NeonCyan, CyberPrimary)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Casino,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(32.dp).rotate(rotation.value)
                )
            }

            Text(
                text = "Roleta Gamer Estilo-Gamer",
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "Sorteie seu próximo jogo, personalize a roleta e adicione seus títulos favoritos!",
                color = TextSecondary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }

        // Action Buttons Bar: Add Game to Roulette & Select Games
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { showAddGameDialog = true },
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("btn_add_new_game_roulette"),
                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Criar Novo Jogo",
                    color = Color.Black,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp
                )
            }

            Button(
                onClick = { showSelectGamesDialog = true },
                modifier = Modifier
                    .weight(1.1f)
                    .height(44.dp)
                    .testTag("btn_select_roulette_pool"),
                colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlaylistAdd,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Montar Roleta (${customRouletteGameIds.size})",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        // Mode Segmented Switcher (Catálogo Geral vs Minha Biblioteca vs Roleta Personalizada)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = GameSurfaceElevated),
            border = androidx.compose.foundation.BorderStroke(1.dp, GameSurfaceBorder),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(6.dp)) {
                Text(
                    text = "Origem dos Jogos da Roleta:",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    RouletteMode.values().forEach { mode ->
                        val isSelected = rouletteMode == mode
                        val label = when (mode) {
                            RouletteMode.ALL_CATALOG -> "🌐 Catálogo (${allGames.size})"
                            RouletteMode.MY_LIBRARY -> "📚 Favoritos (${userLibrary.size})"
                            RouletteMode.CUSTOM_ROULETTE -> "🎯 Custom (${customRouletteGameIds.size})"
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) CyberPrimary else Color.Transparent)
                                .clickable { viewModel.setRouletteMode(mode) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) Color.White else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // If Custom Roulette Mode is selected, show active pool card with quick management
        if (rouletteMode == RouletteMode.CUSTOM_ROULETTE) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, NeonAmber.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = GameSurface)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = "🎯", fontSize = 16.sp)
                            Text(
                                text = "Jogos na Roleta Personalizada (${customRouletteGameIds.size})",
                                color = NeonAmber,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (customRouletteGameIds.isNotEmpty()) {
                            Text(
                                text = "Limpar Roleta",
                                color = NeonRose,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { viewModel.clearRouletteGames() }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (customRouletteGameIds.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Nenhum jogo adicionado à roleta personalizada.",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { showSelectGamesDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Escolher do Catálogo", fontSize = 11.sp)
                                }
                                Button(
                                    onClick = { viewModel.addAllFavoritesToRoulette() },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Puxar Favoritos", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        // Display chips of the games in the custom roulette
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            allGames.filter { customRouletteGameIds.contains(it.id) }.forEach { game ->
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(GameSurfaceElevated)
                                        .border(1.dp, GameSurfaceBorder, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(text = game.iconEmoji, fontSize = 14.sp)
                                    Text(
                                        text = game.title,
                                        color = TextPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.widthIn(max = 140.dp)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remover da roleta",
                                        tint = TextMuted,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clickable { viewModel.removeGameFromRoulette(game.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Platform & Genre Filters Bento Box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, GameSurfaceBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = GameSurface)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Platform Selection Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "🎮 Escolha as Plataformas:",
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (selectedPlatforms.isNotEmpty()) {
                        Text(
                            text = "Limpar (${selectedPlatforms.size})",
                            color = CyberPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { selectedPlatforms.clear() }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // Platform Chips List
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val isAllPlatforms = selectedPlatforms.isEmpty()
                    // "Todas" chip
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isAllPlatforms) CyberPrimary else GameSurfaceElevated)
                            .border(
                                1.dp,
                                if (isAllPlatforms) CyberPrimary else GameSurfaceBorder,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedPlatforms.clear() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "🌐 Todas",
                            color = if (isAllPlatforms) Color.White else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (isAllPlatforms) FontWeight.Bold else FontWeight.Medium
                        )
                    }

                    ALL_PLATFORMS.forEach { plat ->
                        val isSelected = selectedPlatforms.contains(plat)
                        val icon = getPlatformIcon(plat)
                        val shortName = getPlatformShortCode(plat)

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) CyberPrimary else GameSurfaceElevated)
                                .border(
                                    1.dp,
                                    if (isSelected) CyberPrimary else GameSurfaceBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    if (isSelected) {
                                        selectedPlatforms.remove(plat)
                                    } else {
                                        selectedPlatforms.add(plat)
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = plat,
                                tint = if (isSelected) Color.White else TextSecondary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = shortName,
                                color = if (isSelected) Color.White else TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                // Divider line
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(GameSurfaceBorder.copy(alpha = 0.6f))
                )

                // Genre Filter Header
                Text(
                    text = "🎯 Filtrar por Gênero (Opcional):",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (listOf("Todos") + ALL_GENRES).forEach { genre ->
                        val isSelected = selectedFilterGenre == genre
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) NeonCyan.copy(alpha = 0.2f) else GameSurfaceElevated)
                                .border(
                                    1.dp,
                                    if (isSelected) NeonCyan else GameSurfaceBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    selectedFilterGenre = genre
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = genre,
                                color = if (isSelected) NeonCyan else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                // Live Game Candidate Counter
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(GameSurfaceElevated)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "🎲 Jogos elegíveis na roleta:",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "$eligibleGamesCount títulos",
                        color = if (eligibleGamesCount > 0) CyberPrimary else NeonRose,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Spin Button
        Button(
            onClick = {
                viewModel.pickRandomGame(
                    genre = if (selectedFilterGenre == "Todos") null else selectedFilterGenre,
                    platforms = if (selectedPlatforms.isEmpty()) null else selectedPlatforms.toList()
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("btn_spin_random_game"),
            colors = ButtonDefaults.buttonColors(
                containerColor = CyberPrimary
            ),
            shape = RoundedCornerShape(14.dp),
            enabled = !isSpinning && eligibleGamesCount > 0
        ) {
            if (isSpinning) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Sorteando Jogo...", fontWeight = FontWeight.Bold)
            } else {
                Icon(
                    imageVector = Icons.Default.Casino,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "GIRAR ROLETA ALEATÓRIA 🎲",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
            }
        }

        // Selected Random Game Result Card
        if (randomGame != null) {
            val game = randomGame!!
            val isFavorite = userLibrary.any { it.gameId == game.id }
            val startColor = parseColorSafe(game.coverGradientStart, CyberPrimary)
            val endColor = parseColorSafe(game.coverGradientEnd, Color(0xFF0F172A))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(2.dp, NeonCyan.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                    .testTag("card_random_result"),
                colors = CardDefaults.cardColors(containerColor = GameSurface)
            ) {
                Column {
                    // Header Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(startColor, endColor, GameSurface)
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Text(
                            text = game.iconEmoji,
                            fontSize = 60.sp,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 6.dp)
                        )

                        Column(modifier = Modifier.align(Alignment.TopStart)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NeonCyan)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "JOGO ESCOLHIDO PELA ROLETA 🎉",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.align(Alignment.TopEnd),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AgeRatingBadge(ageRating = game.ageRating, sizeDp = 26)
                        }
                    }

                    // Body Info
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Title & Dev
                        Column {
                            Text(
                                text = game.title,
                                color = TextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "${game.developer} • ${game.genre} • ${game.releaseDate}",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }

                        // Description
                        Text(
                            text = game.description,
                            color = TextPrimary.copy(alpha = 0.9f),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )

                        // Scores Comparison
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(GameSurfaceElevated)
                                    .padding(10.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "Crítica Especializada",
                                        color = TextMuted,
                                        fontSize = 10.sp
                                    )
                                    CriticScoreBadge(score = game.criticScore, showLabel = true)
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(GameSurfaceElevated)
                                    .padding(10.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "Comunidade",
                                        color = TextMuted,
                                        fontSize = 10.sp
                                    )
                                    UserScoreBadge(score = game.userScore, showLabel = true)
                                }
                            }
                        }

                        // Compatible Devices
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Aparelhos Compatíveis:",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            PlatformIconList(platforms = game.platforms, maxDisplay = 6)
                        }

                        // Age Rating breakdown
                        if (game.ageRatingDesc.isNotBlank()) {
                            Text(
                                text = "🔞 Faixa Etária: ${game.ageRating} (${game.ageRatingDesc})",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Action Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onNavigateToDetail(game.id) },
                                modifier = Modifier.weight(1f).testTag("btn_random_view_detail"),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Visibility,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ver Detalhes", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { showReviewDialog = true },
                                modifier = Modifier.weight(1f).testTag("btn_random_review"),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonAmber),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RateReview,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Avaliar", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.toggleFavorite(game) },
                                modifier = Modifier.weight(1f).testTag("btn_random_favorite"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (isFavorite) NeonRose else TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isFavorite) "Salvo" else "Favoritar",
                                    color = if (isFavorite) NeonRose else TextSecondary,
                                    fontSize = 12.sp
                                )
                            }

                            OutlinedButton(
                                onClick = { showShareDialog = true },
                                modifier = Modifier.weight(1f).testTag("btn_random_share"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Compartilhar", color = NeonCyan, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            if (showReviewDialog) {
                AddCommentDialog(
                    game = game,
                    onDismiss = { showReviewDialog = false },
                    onSaveComment = { comment ->
                        viewModel.addComment(comment)
                    }
                )
            }

            if (showShareDialog) {
                ShareDialog(
                    game = game,
                    onDismiss = { showShareDialog = false }
                )
            }
        }
    }

    // Modal Dialog to Add New Game directly to Roulette & Catalog
    if (showAddGameDialog) {
        AddGameDialog(
            onDismiss = { showAddGameDialog = false },
            onSaveGame = { newGame ->
                viewModel.addGame(newGame, andAddToRoulette = true)
                showAddGameDialog = false
            }
        )
    }

    // Modal Dialog to Select / Manage Games for Custom Roulette
    if (showSelectGamesDialog) {
        SelectGamesForRouletteDialog(
            allGames = allGames,
            customRouletteGameIds = customRouletteGameIds,
            onToggleGame = { gameId -> viewModel.toggleGameInRoulette(gameId) },
            onAddAllFavorites = { viewModel.addAllFavoritesToRoulette() },
            onClearAll = { viewModel.clearRouletteGames() },
            onAddNewCustomGame = {
                showSelectGamesDialog = false
                showAddGameDialog = true
            },
            onDismiss = {
                showSelectGamesDialog = false
                if (customRouletteGameIds.isNotEmpty()) {
                    viewModel.setRouletteMode(RouletteMode.CUSTOM_ROULETTE)
                }
            }
        )
    }
}

@Composable
fun SelectGamesForRouletteDialog(
    allGames: List<Game>,
    customRouletteGameIds: Set<Long>,
    onToggleGame: (Long) -> Unit,
    onAddAllFavorites: () -> Unit,
    onClearAll: () -> Unit,
    onAddNewCustomGame: () -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(allGames, searchQuery) {
        if (searchQuery.isBlank()) allGames
        else allGames.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
            it.genre.contains(searchQuery, ignoreCase = true)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .height(600.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, CyberPrimary, RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = GameSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "🎯 Adicionar Jogos na Roleta",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "${customRouletteGameIds.size} selecionados para o sorteio",
                            color = CyberPrimaryLight,
                            fontSize = 12.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fechar",
                            tint = TextMuted
                        )
                    }
                }

                // Quick Action Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onAddNewCustomGame,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Criar Novo", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onAddAllFavorites,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = GameSurfaceElevated),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GameSurfaceBorder),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Puxar Salvos", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    if (customRouletteGameIds.isNotEmpty()) {
                        Button(
                            onClick = onClearAll,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonRose.copy(alpha = 0.2f)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, NeonRose.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Limpar", color = NeonRose, fontSize = 11.sp)
                        }
                    }
                }

                // Search Box
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Pesquisar título ou gênero...", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberPrimary,
                        unfocusedBorderColor = GameSurfaceBorder,
                        focusedContainerColor = GameSurfaceElevated,
                        unfocusedContainerColor = GameSurfaceElevated,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // Games List with Checkboxes
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.id }) { game ->
                        val isSelected = customRouletteGameIds.contains(game.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) CyberPrimary.copy(alpha = 0.15f) else GameSurfaceElevated)
                                .border(
                                    1.dp,
                                    if (isSelected) CyberPrimary else GameSurfaceBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { onToggleGame(game.id) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(text = game.iconEmoji, fontSize = 24.sp)
                                Column {
                                    Text(
                                        text = game.title,
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${game.genre} • ${game.platforms.take(28)}",
                                        color = TextSecondary,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { onToggleGame(game.id) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = CyberPrimary,
                                    uncheckedColor = TextMuted,
                                    checkmarkColor = Color.White
                                )
                            )
                        }
                    }
                }

                // Done Button
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Concluir e Salvar Roleta (${customRouletteGameIds.size} Jogos)",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
