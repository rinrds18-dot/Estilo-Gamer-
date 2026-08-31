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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.Upcoming
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Game
import com.example.ui.components.AddGameDialog
import com.example.ui.components.AgeRatingBadge
import com.example.ui.components.CriticScoreBadge
import com.example.ui.components.GameCard
import com.example.ui.components.GoogleSignInButton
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

data class RankingTab(val title: String, val icon: ImageVector, val subtitle: String)

val RANKING_TABS = listOf(
    RankingTab("Top Crítica", Icons.Default.WorkspacePremium, "Melhores notas da imprensa especializada"),
    RankingTab("Top Comunidade", Icons.Default.Star, "Mais votados e amados pelos jogadores"),
    RankingTab("Flops / Piores", Icons.Default.ThumbDown, "Jogos com as piores avaliações"),
    RankingTab("Mais Esperados", Icons.Default.Upcoming, "Lançamentos mais aguardados pela comunidade")
)

val QUICK_GENRES = listOf("Todos", "📱 Mobile", "PS2", "PS3", "RPG", "Ação", "Terror", "Indie", "Aventura", "Sandbox", "Corrida", "Luta")

@Composable
fun HomeScreen(
    viewModel: GameViewModel,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToRandom: () -> Unit,
    onNavigateToChat: () -> Unit = {}
) {
    val topCriticGames by viewModel.topCriticGames.collectAsStateWithLifecycle()
    val topUserRatedGames by viewModel.topUserRatedGames.collectAsStateWithLifecycle()
    val worstRatedGames by viewModel.worstRatedGames.collectAsStateWithLifecycle()
    val upcomingGames by viewModel.upcomingGames.collectAsStateWithLifecycle()
    val allGames by viewModel.allGames.collectAsStateWithLifecycle()
    val userLibrary by viewModel.userLibrary.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val isAuthLoading by viewModel.isAuthLoading.collectAsStateWithLifecycle()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var selectedGenreChip by remember { mutableStateOf("Todos") }
    var showAddGameDialog by remember { mutableStateOf(false) }
    var showGoogleDialog by remember { mutableStateOf(false) }

    val currentGamesList = when (selectedTabIndex) {
        0 -> topCriticGames
        1 -> topUserRatedGames
        2 -> worstRatedGames
        3 -> upcomingGames
        else -> topCriticGames
    }.filter { game ->
        when (selectedGenreChip) {
            "Todos" -> true
            "📱 Mobile", "Mobile" -> game.platforms.contains("Android", ignoreCase = true) ||
                game.platforms.contains("iOS", ignoreCase = true) ||
                game.platforms.contains("Mobile", ignoreCase = true)
            "PS2" -> game.platforms.contains("PlayStation 2", ignoreCase = true)
            "PS3" -> game.platforms.contains("PlayStation 3", ignoreCase = true)
            else -> game.genre.equals(selectedGenreChip, true) || game.subGenres.contains(selectedGenreChip, true)
        }
    }

    val mobileGames = remember(allGames) {
        allGames.filter {
            it.platforms.contains("Android", ignoreCase = true) ||
            it.platforms.contains("iOS", ignoreCase = true) ||
            it.platforms.contains("Mobile", ignoreCase = true)
        }
    }

    val psRetroGames = remember(allGames) {
        allGames.filter {
            it.platforms.contains("PlayStation 2", ignoreCase = true) ||
            it.platforms.contains("PlayStation 3", ignoreCase = true)
        }
    }

    val featuredGame = allGames.find { it.id == 1L } ?: allGames.firstOrNull()

    Box(modifier = Modifier.fillMaxSize().background(GameBackground)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top App Bar / Brand Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(CyberPrimary, NeonCyan)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🎮", fontSize = 20.sp)
                        }
                        Column {
                            Text(
                                text = "Estilo-Gamer",
                                color = TextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Rankings, Reviews & Comunidade",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GoogleUserProfileTopBadge(
                            user = currentUser,
                            onProfileClick = { showGoogleDialog = true }
                        )

                        IconButton(
                            onClick = onNavigateToSearch,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(GameSurfaceElevated)
                                .testTag("btn_home_search")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Buscar",
                                tint = NeonCyan
                            )
                        }
                        IconButton(
                            onClick = { showAddGameDialog = true },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(CyberPrimary.copy(alpha = 0.25f))
                                .border(1.dp, CyberPrimary, CircleShape)
                                .testTag("btn_home_add_game")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Adicionar Jogo",
                                tint = CyberPrimaryLight
                            )
                        }
                    }
                }
            }

            // Google Sign-In Banner if guest
            if (currentUser == null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF4285F4).copy(alpha = 0.18f),
                                        CyberPrimary.copy(alpha = 0.25f)
                                    )
                                )
                            )
                            .border(1.dp, Color(0xFF4285F4).copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                            .clickable { showGoogleDialog = true }
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "G",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 18.sp,
                                        color = Color(0xFF4285F4)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Conecte sua Conta Google",
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Sincronize biblioteca, avaliações e perfil gamer",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Button(
                                onClick = { showGoogleDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF1F1F1F)
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Login",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF1F1F1F)
                                )
                            }
                        }
                    }
                }
            }

            // Featured Hero Card
            if (featuredGame != null) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        FeaturedHeroCard(
                            game = featuredGame,
                            onClick = { onNavigateToDetail(featuredGame.id) },
                            onToggleFavorite = { viewModel.toggleFavorite(featuredGame) },
                            isFavorite = userLibrary.any { it.gameId == featuredGame.id }
                        )
                    }
                }
            }

            // Random Game Quick Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .clickable { onNavigateToRandom() }
                        .testTag("banner_random_game"),
                    colors = CardDefaults.cardColors(containerColor = GameSurfaceElevated)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(NeonCyan.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Casino,
                                    contentDescription = null,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Não sabe o que jogar hoje?",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Gire a roleta e descubra um jogo para avaliar",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Text(
                            text = "Girar 🎲",
                            color = NeonCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Community Gamer Chat Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, CyberPrimary.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .clickable { onNavigateToChat() }
                        .testTag("banner_gamer_chat"),
                    colors = CardDefaults.cardColors(containerColor = GameSurfaceElevated)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(CyberPrimary.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "💬",
                                    fontSize = 22.sp
                                )
                            }
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Chat da Comunidade",
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFF10B981).copy(alpha = 0.2f))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "AO VIVO",
                                            color = Color(0xFF10B981),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                                Text(
                                    text = "Converse com outros gamers, troque dicas e monte squads",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Text(
                            text = "Entrar 💬",
                            color = CyberPrimaryLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Web Database Massive Search Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, NeonEmerald.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .clickable {
                            viewModel.setWebSearchMode(true)
                            onNavigateToSearch()
                        }
                        .testTag("banner_web_database"),
                    colors = CardDefaults.cardColors(containerColor = GameSurfaceElevated)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(NeonEmerald.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = null,
                                    tint = NeonEmerald,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Explorar Toda a Web (+850.000)",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Pesquise por qualquer jogo da história em tempo real",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Text(
                            text = "Buscar 🌐",
                            color = NeonEmerald,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Mobile Games Section: Android & iOS
            if (mobileGames.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(text = "📱", fontSize = 18.sp)
                                Column {
                                    Text(
                                        text = "Jogos Mobile em Alta",
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = "${mobileGames.size} títulos para Android & iOS",
                                        color = TextMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Text(
                                text = "Ver Todos",
                                color = NeonEmerald,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { selectedGenreChip = "📱 Mobile" }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(mobileGames) { game ->
                                Card(
                                    modifier = Modifier
                                        .width(165.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.dp, GameSurfaceBorder, RoundedCornerShape(14.dp))
                                        .clickable { onNavigateToDetail(game.id) },
                                    colors = CardDefaults.cardColors(containerColor = GameSurfaceElevated)
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        // Header visual banner
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(92.dp)
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(
                                                            parseColorSafe(game.coverGradientStart, NeonEmerald),
                                                            parseColorSafe(game.coverGradientEnd, GameSurface)
                                                        )
                                                    )
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = game.iconEmoji,
                                                fontSize = 38.sp
                                            )
                                            // Mobile Platform Badge
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(6.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(NeonEmerald.copy(alpha = 0.25f))
                                                    .border(1.dp, NeonEmerald, RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "📱 Mobile",
                                                    color = NeonEmerald,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 9.sp
                                                )
                                            }
                                            // Critic / User score
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(6.dp)
                                            ) {
                                                CriticScoreBadge(score = game.criticScore)
                                            }
                                        }

                                        // Details
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = game.title,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = game.genre,
                                                color = TextMuted,
                                                fontSize = 10.sp
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "★ ${game.userScore}",
                                                    color = NeonAmber,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                if (game.hasPtBrVoice) {
                                                    Text(
                                                        text = "🇧🇷 Dublado",
                                                        color = NeonCyan,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                } else if (game.hasPtBrSubtitles) {
                                                    Text(
                                                        text = "🇧🇷 PT-BR",
                                                        color = TextSecondary,
                                                        fontSize = 9.sp
                                                    )
                                                } else {
                                                    Text(
                                                        text = game.developer.take(12),
                                                        color = TextMuted,
                                                        fontSize = 9.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Nostalgia Section: Clássicos PS2 & PS3
            if (psRetroGames.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(text = "🕹️", fontSize = 18.sp)
                                Column {
                                    Text(
                                        text = "Era de Ouro: PS2 & PS3",
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = "${psRetroGames.size} jogos lendários catalogados",
                                        color = TextMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Text(
                                text = "Ver Todos",
                                color = CyberPrimaryLight,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { selectedGenreChip = "PS2" }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(psRetroGames) { game ->
                                val isPs2 = game.platforms.contains("PlayStation 2", ignoreCase = true)
                                val tagColor = if (isPs2) NeonCyan else NeonRose
                                val tagText = if (isPs2) "PS2" else "PS3"

                                Card(
                                    modifier = Modifier
                                        .width(160.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.dp, GameSurfaceBorder, RoundedCornerShape(14.dp))
                                        .clickable { onNavigateToDetail(game.id) },
                                    colors = CardDefaults.cardColors(containerColor = GameSurfaceElevated)
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        // Header visual banner
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(90.dp)
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(
                                                            parseColorSafe(game.coverGradientStart, CyberPrimary),
                                                            parseColorSafe(game.coverGradientEnd, GameSurface)
                                                        )
                                                    )
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = game.iconEmoji,
                                                fontSize = 38.sp
                                            )
                                            // Badge PS2 / PS3
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(6.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(tagColor.copy(alpha = 0.25f))
                                                    .border(1.dp, tagColor, RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = tagText,
                                                    color = tagColor,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 9.sp
                                                )
                                            }
                                            // Critic badge
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(6.dp)
                                            ) {
                                                CriticScoreBadge(score = game.criticScore)
                                            }
                                        }

                                        // Details
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = game.title,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = game.genre,
                                                color = TextMuted,
                                                fontSize = 10.sp
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "★ ${game.userScore}",
                                                    color = NeonAmber,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = game.releaseDate.takeLast(4),
                                                    color = TextMuted,
                                                    fontSize = 10.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Ranking Tabs
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        RANKING_TABS.forEachIndexed { index, tab ->
                            val isSelected = selectedTabIndex == index
                            Tab(
                                selected = isSelected,
                                onClick = { selectedTabIndex = index },
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = null,
                                            tint = if (isSelected) CyberPrimaryLight else TextMuted,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = tab.title,
                                            color = if (isSelected) TextPrimary else TextMuted,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            )
                        }
                    }

                    // Tab Subtitle
                    Text(
                        text = RANKING_TABS[selectedTabIndex].subtitle,
                        color = TextMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    // Quick Genre Chips
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(QUICK_GENRES) { genre ->
                            val isSelected = selectedGenreChip == genre
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isSelected) CyberPrimary else GameSurfaceElevated)
                                    .border(
                                        1.dp,
                                        if (isSelected) CyberPrimaryLight else GameSurfaceBorder,
                                        RoundedCornerShape(20.dp)
                                    )
                                    .clickable { selectedGenreChip = genre }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = genre,
                                    color = if (isSelected) Color.White else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            // Games List
            if (currentGamesList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = "🕹️", fontSize = 40.sp)
                            Text(
                                text = "Nenhum jogo encontrado nesta categoria",
                                color = TextSecondary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(currentGamesList, key = { _, game -> game.id }) { index, game ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        GameCard(
                            game = game,
                            rankingNumber = index + 1,
                            onClick = { onNavigateToDetail(game.id) },
                            isFavorite = userLibrary.any { it.gameId == game.id },
                            onToggleFavorite = { viewModel.toggleFavorite(game) }
                        )
                    }
                }
            }
        }
    }

    if (showAddGameDialog) {
        AddGameDialog(
            onDismiss = { showAddGameDialog = false },
            onSaveGame = { newGame ->
                viewModel.addGame(newGame)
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
fun FeaturedHeroCard(
    game: Game,
    onClick: () -> Unit,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit
) {
    val startColor = parseColorSafe(game.coverGradientStart, CyberPrimary)
    val endColor = parseColorSafe(game.coverGradientEnd, Color(0xFF0F172A))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, CyberPrimary.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("featured_hero_card"),
        colors = CardDefaults.cardColors(containerColor = GameSurface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(startColor.copy(alpha = 0.85f), endColor, GameSurface)
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Top Tag Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NeonAmber)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "DESTAQUE DA SEMANA 🔥",
                                color = Color.Black,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                    AgeRatingBadge(ageRating = game.ageRating)
                }

                // Title & Subtitle
                Column {
                    Text(
                        text = game.title,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${game.genre} • ${game.developer}",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }

                // Description
                Text(
                    text = game.description,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )

                // Ratings & CTA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CriticScoreBadge(score = game.criticScore, showLabel = true)
                        UserScoreBadge(score = game.userScore, showLabel = true)
                    }

                    PlatformIconList(platforms = game.platforms, maxDisplay = 2)
                }
            }
        }
    }
}
