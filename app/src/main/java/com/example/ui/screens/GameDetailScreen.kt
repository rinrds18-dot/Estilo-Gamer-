package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Comment
import com.example.data.model.Game
import com.example.data.model.LibraryStatus
import com.example.data.model.UserLibraryItem
import com.example.ui.components.AddCommentDialog
import com.example.ui.components.AgeRatingBadge
import com.example.ui.components.CriticScoreBadge
import com.example.ui.components.LanguageDetailSection
import com.example.ui.components.PlatformChip
import com.example.ui.components.ShareDialog
import com.example.ui.components.UserScoreBadge
import com.example.ui.components.getAgeRatingColor
import com.example.ui.components.getCriticScoreColor
import com.example.ui.components.getUserScoreColor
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameDetailScreen(
    gameId: Long,
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    val allGames by viewModel.allGames.collectAsStateWithLifecycle()
    val commentsFlow = remember(gameId) { viewModel.getCommentsForGame(gameId) }
    val comments by commentsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val userLibrary by viewModel.userLibrary.collectAsStateWithLifecycle()
    val customRouletteGameIds by viewModel.customRouletteGameIds.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    val game = allGames.find { it.id == gameId }
    val currentLibItem = userLibrary.find { it.gameId == gameId }
    val isInRoulette = customRouletteGameIds.contains(gameId)

    var showAddCommentDialog by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }
    var commentFilter by remember { mutableStateOf("Todas") }

    if (game == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(GameBackground),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Jogo não encontrado", color = TextPrimary)
        }
        return
    }

    val isFavorite = currentLibItem != null
    val startColor = parseColorSafe(game.coverGradientStart, CyberPrimary)
    val endColor = parseColorSafe(game.coverGradientEnd, Color(0xFF0F172A))

    val filteredComments = when (commentFilter) {
        "Críticos" -> comments.filter { it.isOfficialReview || it.userRole.contains("Crítico") }
        "Comunidade" -> comments.filter { !it.isOfficialReview }
        else -> comments
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(GameBackground)
            .testTag("screen_game_detail"),
        contentPadding = PaddingValues(bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Cover Banner & Navigation Controls
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(startColor, endColor, GameBackground)
                        )
                    )
            ) {
                // Large Background Emoji Icon
                Text(
                    text = game.iconEmoji,
                    fontSize = 110.sp,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 16.dp, top = 20.dp)
                )

                // Top Actions Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.6f))
                            .testTag("btn_detail_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = Color.White
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { viewModel.toggleGameInRoulette(game.id) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.6f))
                                .testTag("btn_detail_toggle_roulette")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Casino,
                                contentDescription = if (isInRoulette) "Remover da Roleta" else "Adicionar à Roleta",
                                tint = if (isInRoulette) NeonAmber else Color.White
                            )
                        }

                        IconButton(
                            onClick = { showShareDialog = true },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.6f))
                                .testTag("btn_detail_share")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Compartilhar",
                                tint = NeonCyan
                            )
                        }

                        IconButton(
                            onClick = { viewModel.toggleFavorite(game) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.6f))
                                .testTag("btn_detail_favorite")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favoritar",
                                tint = if (isFavorite) NeonRose else Color.White
                            )
                        }
                    }
                }

                // Title Overlay inside banner
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CyberPrimary)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = game.genre,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (game.isCommunitySubmitted) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NeonAmber)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "CADASTRADO PELA COMUNIDADE",
                                    color = Color.Black,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }

                    Text(
                        text = game.title,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Text(
                        text = "Por ${game.developer} • Lançamento: ${game.releaseDate}",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Dual Scores Dashboard: Crítica Especializada vs Comunidade
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, GameSurfaceBorder, RoundedCornerShape(18.dp)),
                    colors = CardDefaults.cardColors(containerColor = GameSurface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "📊 Comparativo de Pontuação",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Critic Score Box
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GameSurfaceElevated)
                                    .border(1.dp, getCriticScoreColor(game.criticScore).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                    Icon(
                                        imageVector = Icons.Default.WorkspacePremium,
                                        contentDescription = null,
                                        tint = getCriticScoreColor(game.criticScore),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Text(
                                        text = "${game.criticScore}",
                                        color = getCriticScoreColor(game.criticScore),
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        text = "Crítica Especializada",
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Baseado em análises da mídia",
                                        color = TextMuted,
                                        fontSize = 9.sp
                                    )
                                }
                            }

                            // User Score Box
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GameSurfaceElevated)
                                    .border(1.dp, getUserScoreColor(game.userScore).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = getUserScoreColor(game.userScore),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Text(
                                        text = String.format("%.1f", game.userScore),
                                        color = getUserScoreColor(game.userScore),
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        text = "Comunidade Gamer",
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${game.ratingCount} avaliações",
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

        // Age Rating & Compatible Devices Card
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, GameSurfaceBorder, RoundedCornerShape(18.dp)),
                    colors = CardDefaults.cardColors(containerColor = GameSurface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // 1. Faixa Etária
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "🔞 Classificação Indicativa (Faixa Etária)",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AgeRatingBadge(ageRating = game.ageRating, sizeDp = 34)
                                Column {
                                    Text(
                                        text = "Recomendado para: ${game.ageRating}",
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (game.ageRatingDesc.isNotBlank()) game.ageRatingDesc else "Classificação indicativa oficial",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        Divider(color = GameSurfaceBorder, thickness = 1.dp)

                        // 2. Compatible Devices
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "💻 Aparelhos & Plataformas Compatíveis",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                game.platforms.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach { plat ->
                                    PlatformChip(platform = plat, isSelected = true)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Language & Localization Card
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                LanguageDetailSection(game = game)
            }
        }

        // Game Description / Sinopse & O Que É Este Jogo
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, GameSurfaceBorder, RoundedCornerShape(18.dp)),
                    colors = CardDefaults.cardColors(containerColor = GameSurface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CyberPrimary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "📖", fontSize = 16.sp)
                            }
                            Column {
                                Text(
                                    text = "O Que É Este Jogo?",
                                    color = TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Sinopse, premissa e resumo da experiência",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Detailed Synopsis Text Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(GameSurfaceElevated)
                                .border(1.dp, GameSurfaceBorder, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = game.description,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                lineHeight = 20.sp
                            )
                        }

                        // Summary tags & metadata
                        if (game.subGenres.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "🏷️ Subgêneros & Estilo:",
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = game.subGenres,
                                    color = CyberPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Quick info row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = "Estúdio Criador", color = TextMuted, fontSize = 10.sp)
                                Text(text = game.developer, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            if (game.publisher.isNotBlank()) {
                                Column {
                                    Text(text = "Publicadora", color = TextMuted, fontSize = 10.sp)
                                    Text(text = game.publisher, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Column {
                                Text(text = "Lançamento", color = TextMuted, fontSize = 10.sp)
                                Text(text = game.releaseDate, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Personal Library Quick Status Card
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, GameSurfaceBorder, RoundedCornerShape(18.dp)),
                    colors = CardDefaults.cardColors(containerColor = GameSurface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "📌 Minha Coleção Pessoal",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                LibraryStatus.FAVORITE,
                                LibraryStatus.PLAYING,
                                LibraryStatus.COMPLETED,
                                LibraryStatus.WANT_TO_PLAY
                            ).forEach { status ->
                                val isSelected = currentLibItem?.status == status
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) CyberPrimary else GameSurfaceElevated)
                                        .border(
                                            1.dp,
                                            if (isSelected) CyberPrimaryLight else GameSurfaceBorder,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            viewModel.setLibraryStatus(
                                                gameId = game.id,
                                                status = status,
                                                rating = currentLibItem?.personalRating,
                                                notes = currentLibItem?.personalNotes ?: "",
                                                hours = currentLibItem?.hoursPlayed ?: 0
                                            )
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${status.emoji} ${status.label.take(6)}",
                                        color = if (isSelected) Color.White else TextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Comments & Community Reviews Section Header
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "💬 Análises & Discussões (${comments.size})",
                            color = TextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Opiniões da crítica especializada e dos jogadores",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }

                    Button(
                        onClick = { showAddCommentDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("btn_open_add_comment")
                    ) {
                        Icon(
                            imageVector = Icons.Default.RateReview,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Avaliar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Comment Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Todas", "Críticos", "Comunidade").forEach { filter ->
                    val isSelected = commentFilter == filter
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) CyberPrimary else GameSurfaceElevated)
                            .clickable { commentFilter = filter }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = filter,
                            color = if (isSelected) Color.White else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        // Comments List
        if (filteredComments.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "✍️", fontSize = 36.sp)
                        Text(
                            text = "Seja o primeiro a avaliar este jogo!",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Deixe sua nota e ajude a comunidade com seus prós e contras.",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        } else {
            items(filteredComments, key = { it.id }) { comment ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    CommentCard(
                        comment = comment,
                        onLike = { viewModel.likeComment(comment.id) }
                    )
                }
            }
        }
    }

    // Dialogs
    if (showAddCommentDialog) {
        AddCommentDialog(
            game = game,
            currentUser = currentUser,
            onDismiss = { showAddCommentDialog = false },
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

@Composable
fun CommentCard(
    comment: Comment,
    onLike: () -> Unit
) {
    val avatarColor = parseColorSafe(comment.authorAvatarColor, CyberPrimary)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, GameSurfaceBorder, RoundedCornerShape(14.dp)),
        colors = CardDefaults.cardColors(containerColor = GameSurface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Author row & rating
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(avatarColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = comment.authorName.take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = comment.authorName,
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (comment.isOfficialReview) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Crítico Verificado",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Text(
                            text = comment.userRole,
                            color = if (comment.isOfficialReview) NeonCyan else TextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Rating Badge
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(NeonAmber.copy(alpha = 0.2f))
                        .border(1.dp, NeonAmber, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = NeonAmber,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = String.format("%.1f", comment.rating),
                        color = NeonAmber,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                }
            }

            // Comment Content
            Text(
                text = comment.content,
                color = TextPrimary.copy(alpha = 0.95f),
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            // Pros & Cons
            if (comment.pros.isNotBlank() || comment.cons.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(GameSurfaceElevated)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (comment.pros.isNotBlank()) {
                        Text(
                            text = "👍 Prós: ${comment.pros}",
                            color = NeonEmerald,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (comment.cons.isNotBlank()) {
                        Text(
                            text = "👎 Contras: ${comment.cons}",
                            color = NeonRose,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Footer / Likes Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onLike() }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ThumbUp,
                        contentDescription = "Curtir",
                        tint = if (comment.likes > 0) NeonCyan else TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Útil (${comment.likes})",
                        color = if (comment.likes > 0) NeonCyan else TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
