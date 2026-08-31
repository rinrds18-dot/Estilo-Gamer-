package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ALL_AGE_RATINGS
import com.example.ui.components.ALL_GENRES
import com.example.ui.components.ALL_PLATFORMS
import com.example.ui.components.GameCard
import com.example.ui.components.getAgeRatingColor
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberPrimaryLight
import com.example.ui.theme.GameBackground
import com.example.ui.theme.GameSurface
import com.example.ui.theme.GameSurfaceBorder
import com.example.ui.theme.GameSurfaceElevated
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GameSortOrder
import com.example.ui.viewmodel.GameViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchFilterScreen(
    viewModel: GameViewModel,
    onNavigateToDetail: (Long) -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedGenre by viewModel.selectedGenre.collectAsStateWithLifecycle()
    val selectedAgeRating by viewModel.selectedAgeRating.collectAsStateWithLifecycle()
    val selectedPlatform by viewModel.selectedPlatform.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val selectedSortOrder by viewModel.selectedSortOrder.collectAsStateWithLifecycle()
    val filteredGames by viewModel.filteredGames.collectAsStateWithLifecycle()
    val userLibrary by viewModel.userLibrary.collectAsStateWithLifecycle()

    val isWebSearchMode by viewModel.isWebSearchMode.collectAsStateWithLifecycle()
    val webSearchResults by viewModel.webSearchResults.collectAsStateWithLifecycle()
    val isWebSearching by viewModel.isWebSearching.collectAsStateWithLifecycle()

    var isFiltersExpanded by remember { mutableStateOf(false) }

    val hasActiveFilters = selectedGenre != "Todos" ||
        selectedAgeRating != "Todos" ||
        selectedPlatform != "Todos" ||
        selectedLanguage != "Todos" ||
        selectedSortOrder != GameSortOrder.CRITIC_DESC ||
        searchQuery.isNotBlank()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(GameBackground)
            .testTag("screen_search_filter"),
        contentPadding = PaddingValues(bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Mode Selector: Catálogo Local vs Base Global Web (+850k)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Explorar Universo & Repertório Gamer",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )

                // Segmented Tab Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(GameSurfaceElevated)
                        .border(1.dp, GameSurfaceBorder, RoundedCornerShape(12.dp))
                        .padding(4.dp)
                ) {
                    // Local Curated Tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (!isWebSearchMode) CyberPrimary else Color.Transparent)
                            .clickable { viewModel.setWebSearchMode(false) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "📚 Catálogo (${filteredGames.size})",
                            color = if (!isWebSearchMode) Color.White else TextSecondary,
                            fontWeight = if (!isWebSearchMode) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }

                    // Global Web Database Tab
                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isWebSearchMode) NeonEmerald.copy(alpha = 0.85f) else Color.Transparent)
                            .clickable { viewModel.setWebSearchMode(true) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = null,
                                tint = if (isWebSearchMode) Color.Black else TextSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "🌐 Web Global (+850k)",
                                color = if (isWebSearchMode) Color.Black else TextSecondary,
                                fontWeight = if (isWebSearchMode) FontWeight.Black else FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // Info banner for Web Mode
                if (isWebSearchMode) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = NeonEmerald.copy(alpha = 0.12f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = "🌍", fontSize = 22.sp)
                            Column {
                                Text(
                                    text = "Base Global de Mais de 850.000 Jogos",
                                    color = NeonEmerald,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "Pesquise por qualquer jogo, clássico retrô, AAA ou indie obscuro na história dos videogames!",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = {
                        Text(
                            if (isWebSearchMode) "Digite qualquer jogo do mundo (ex: Half-Life, Chrono, Persona)..."
                            else "Buscar por título, estúdio ou sinopse..."
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (isWebSearchMode) Icons.Default.Language else Icons.Default.Search,
                            contentDescription = "Buscar",
                            tint = if (isWebSearchMode) NeonEmerald else CyberPrimaryLight
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Limpar",
                                    tint = TextMuted
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_search_query"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isWebSearchMode) NeonEmerald else CyberPrimary,
                        unfocusedBorderColor = GameSurfaceBorder,
                        focusedContainerColor = GameSurfaceElevated,
                        unfocusedContainerColor = GameSurfaceElevated,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                // Search Action Row in Web Mode
                if (isWebSearchMode) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                if (searchQuery.isNotBlank()) {
                                    viewModel.searchWebGames(searchQuery)
                                } else {
                                    viewModel.fetchPopularWebGames()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Buscar na Web", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Button(
                            onClick = { viewModel.fetchPopularWebGames() },
                            colors = ButtonDefaults.buttonColors(containerColor = GameSurfaceElevated),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GameSurfaceBorder)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = NeonAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Top Melhores da Web", color = TextPrimary, fontSize = 12.sp)
                        }
                    }
                } else {
                    // Filter toggles bar for Local mode
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isFiltersExpanded) CyberPrimary.copy(alpha = 0.2f) else GameSurfaceElevated)
                                .border(
                                    1.dp,
                                    if (isFiltersExpanded) CyberPrimary else GameSurfaceBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { isFiltersExpanded = !isFiltersExpanded }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = if (isFiltersExpanded) CyberPrimaryLight else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isFiltersExpanded) "Ocultar Filtros" else "Filtros Personalizados",
                                color = if (isFiltersExpanded) CyberPrimaryLight else TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (hasActiveFilters) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { viewModel.clearFilters() }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RestartAlt,
                                    contentDescription = null,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Limpar Filtros",
                                    color = NeonCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Expandable Filters Panel (only in local catalog mode)
        if (!isWebSearchMode) {
            item {
                AnimatedVisibility(visible = isFiltersExpanded) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = GameSurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GameSurfaceBorder),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Genre filter
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "🏷️ Gênero:",
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    (listOf("Todos") + ALL_GENRES).forEach { genre ->
                                        val isSelected = selectedGenre == genre
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) CyberPrimary else GameSurfaceElevated)
                                                .clickable { viewModel.setSelectedGenre(genre) }
                                                .padding(horizontal = 10.dp, vertical = 5.dp)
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

                            // Platform filter
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "💻 Plataforma:",
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    (listOf("Todos") + ALL_PLATFORMS).forEach { platform ->
                                        val isSelected = selectedPlatform == platform
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) CyberPrimary else GameSurfaceElevated)
                                                .clickable { viewModel.setSelectedPlatform(platform) }
                                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                        ) {
                                            Text(
                                                text = platform,
                                                color = if (isSelected) Color.White else TextSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            }

                            // Age Rating filter
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "🔞 Faixa Etária:",
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    (listOf("Todos") + ALL_AGE_RATINGS).forEach { age ->
                                        val isSelected = selectedAgeRating == age
                                        val color = if (age == "Todos") CyberPrimary else getAgeRatingColor(age)
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) color else GameSurfaceElevated)
                                                .border(1.dp, if (isSelected) color else GameSurfaceBorder, RoundedCornerShape(8.dp))
                                                .clickable { viewModel.setSelectedAgeRating(age) }
                                                .padding(horizontal = 8.dp, vertical = 5.dp)
                                        ) {
                                            Text(
                                                text = age,
                                                color = if (isSelected) Color.White else TextSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            }

                            // Language / Idioma filter
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "🌐 Idioma & Localização:",
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "Todos" to "Todos",
                                        "Dublado PT-BR" to "🇧🇷 Dublado PT-BR",
                                        "Legendas PT-BR" to "🇧🇷 Legendas PT-BR",
                                        "100% PT-BR" to "✨ 100% PT-BR",
                                        "Inglês" to "🇺🇸 Inglês",
                                        "Japonês" to "🇯🇵 Japonês",
                                        "Espanhol" to "🇪🇸 Espanhol"
                                    ).forEach { (langKey, langLabel) ->
                                        val isSelected = selectedLanguage == langKey
                                        val chipColor = when (langKey) {
                                            "Dublado PT-BR" -> NeonEmerald
                                            "Legendas PT-BR" -> NeonCyan
                                            "100% PT-BR" -> CyberPrimaryLight
                                            else -> CyberPrimary
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) chipColor else GameSurfaceElevated)
                                                .border(1.dp, if (isSelected) chipColor else GameSurfaceBorder, RoundedCornerShape(8.dp))
                                                .clickable { viewModel.setSelectedLanguage(langKey) }
                                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                        ) {
                                            Text(
                                                text = langLabel,
                                                color = if (isSelected) Color.White else TextSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            }

                            // Sort Order
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "📊 Ordenar Por:",
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    GameSortOrder.values().forEach { order ->
                                        val isSelected = selectedSortOrder == order
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) CyberPrimary else GameSurfaceElevated)
                                                .clickable { viewModel.setSelectedSortOrder(order) }
                                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                        ) {
                                            Text(
                                                text = order.label,
                                                color = if (isSelected) Color.White else TextSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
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

        // Web Search Loading / Results Header
        if (isWebSearchMode) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Resultados da Web Global (${webSearchResults.size})",
                        color = NeonEmerald,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (isWebSearching) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = NeonEmerald,
                            strokeWidth = 2.dp
                        )
                    }
                }
            }

            if (isWebSearching && webSearchResults.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(color = NeonEmerald)
                            Text("Consultando catálogo global de 850.000+ jogos...", color = TextSecondary, fontSize = 13.sp)
                        }
                    }
                }
            } else if (webSearchResults.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = "🌐", fontSize = 44.sp)
                            Text(
                                text = "Nenhum jogo encontrado na web",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Digite o nome de uma franquia ou clássico e toque em 'Buscar na Web'.",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                            Button(
                                onClick = { viewModel.fetchPopularWebGames() },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Carregar Jogos em Destaque", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(webSearchResults, key = { it.id }) { game ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        GameCard(
                            game = game,
                            onClick = { onNavigateToDetail(game.id) },
                            isFavorite = userLibrary.any { it.gameId == game.id },
                            onToggleFavorite = { viewModel.toggleFavorite(game) }
                        )
                    }
                }
            }
        } else {
            // Local Results count header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Jogos no Catálogo (${filteredGames.size})",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = selectedSortOrder.label.take(20),
                        color = CyberPrimaryLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Local Search Results List
            if (filteredGames.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = "🔍", fontSize = 44.sp)
                            Text(
                                text = "Nenhum jogo encontrado com esses filtros",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Você também pode explorar os mais de 850.000 jogos na aba Web Global!",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                            Button(
                                onClick = { viewModel.setWebSearchMode(true) },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Buscar na Web Global (+850k)", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(filteredGames, key = { it.id }) { game ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        GameCard(
                            game = game,
                            onClick = { onNavigateToDetail(game.id) },
                            isFavorite = userLibrary.any { it.gameId == game.id },
                            onToggleFavorite = { viewModel.toggleFavorite(game) }
                        )
                    }
                }
            }
        }
    }
}
