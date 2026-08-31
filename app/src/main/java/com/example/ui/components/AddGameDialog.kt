package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.Game
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberPrimaryLight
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

val ALL_GENRES = listOf("RPG", "Ação", "Aventura", "Terror", "Indie", "Quebra-Cabeça", "Estratégia", "Luta", "Corrida", "Sandbox", "Simulação", "FPS")
val ALL_AGE_RATINGS = listOf("Livre", "10+", "12+", "14+", "16+", "18+")
val ALL_PLATFORMS = listOf("PC", "Android", "iOS", "Mobile", "PlayStation 5", "PlayStation 4", "PlayStation 3", "PlayStation 2", "Xbox Series X/S", "Nintendo Switch", "Steam Deck")
val ALL_LANGUAGES = listOf("Português (Brasil)", "Inglês", "Espanhol", "Japonês", "Francês", "Alemão", "Italiano", "Coreano", "Chinês", "Russo")
val EMOJI_OPTIONS = listOf("🎮", "🗡️", "🏹", "🧟", "🏎️", "🧙‍♂️", "🤖", "🚀", "🪐", "🔥", "⚡", "👑", "🥊", "🌾")

val COLOR_THEMES = listOf(
    Pair("#9333EA", "#4C1D95"), // Purple
    Pair("#2563EB", "#1E3A8A"), // Blue
    Pair("#059669", "#064E3B"), // Green
    Pair("#DC2626", "#7F1D1D"), // Red
    Pair("#D97706", "#78350F"), // Amber
    Pair("#EC4899", "#831843"), // Pink
    Pair("#0284C7", "#0F172A")  // Cyan Dark
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddGameDialog(
    onDismiss: () -> Unit,
    onSaveGame: (Game) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var developer by remember { mutableStateOf("") }
    var publisher by remember { mutableStateOf("") }
    var selectedGenre by remember { mutableStateOf("RPG") }
    var selectedAgeRating by remember { mutableStateOf("16+") }
    var ageRatingDesc by remember { mutableStateOf("") }
    val selectedPlatforms = remember { mutableStateListOf("PC", "PlayStation 5") }
    val selectedAudioLanguages = remember { mutableStateListOf("Português (Brasil)", "Inglês") }
    val selectedSubtitleLanguages = remember { mutableStateListOf("Português (Brasil)", "Inglês", "Espanhol") }
    var releaseDate by remember { mutableStateOf("2025") }
    var isUpcoming by remember { mutableStateOf(false) }
    var criticScore by remember { mutableIntStateOf(85) }
    var initialUserScore by remember { mutableDoubleStateOf(8.5) }
    var description by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf("🎮") }
    var selectedColorIndex by remember { mutableIntStateOf(0) }
    var submitterName by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, GameSurfaceBorder, RoundedCornerShape(24.dp))
                .testTag("add_game_dialog"),
            colors = CardDefaults.cardColors(containerColor = GameSurface)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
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
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(CyberPrimary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = CyberPrimary
                            )
                        }
                        Column {
                            Text(
                                text = "Cadastrar Novo Jogo",
                                color = TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Adicione para avaliação da comunidade",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fechar",
                            tint = TextMuted
                        )
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = Color(0xFFEF4444),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Title
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nome do Jogo *") },
                    placeholder = { Text("Ex: Hades II, Final Fantasy...") },
                    modifier = Modifier.fillMaxWidth().testTag("input_game_title"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberPrimary,
                        unfocusedBorderColor = GameSurfaceBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // Developer & Release Date Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = developer,
                        onValueChange = { developer = it },
                        label = { Text("Desenvolvedor *") },
                        placeholder = { Text("Ex: FromSoftware") },
                        modifier = Modifier.weight(1f).testTag("input_game_dev"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberPrimary,
                            unfocusedBorderColor = GameSurfaceBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = releaseDate,
                        onValueChange = { releaseDate = it },
                        label = { Text("Lançamento") },
                        placeholder = { Text("Ex: 2025") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberPrimary,
                            unfocusedBorderColor = GameSurfaceBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                // Gênero Selection
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Gênero Principal:",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ALL_GENRES.forEach { genre ->
                            val isSelected = selectedGenre == genre
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) CyberPrimary else GameSurfaceElevated)
                                    .clickable { selectedGenre = genre }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = genre,
                                    color = if (isSelected) Color.White else TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                // Faixa Etária (Classificação Indicativa)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Faixa Etária (ClassInd):",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ALL_AGE_RATINGS.forEach { rating ->
                            val isSelected = selectedAgeRating == rating
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) getAgeRatingColor(rating) else GameSurfaceElevated
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) Color.White else Color.Transparent,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedAgeRating = rating }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = rating,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Dispositivos Compatíveis / Plataformas
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Dispositivos Compatíveis (Selecione todos que suportam):",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ALL_PLATFORMS.forEach { plat ->
                            val isSelected = selectedPlatforms.contains(plat)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) NeonCyan.copy(alpha = 0.25f) else GameSurfaceElevated)
                                    .border(
                                        1.dp,
                                        if (isSelected) NeonCyan else GameSurfaceBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        if (isSelected) {
                                            if (selectedPlatforms.size > 1) selectedPlatforms.remove(plat)
                                        } else {
                                            selectedPlatforms.add(plat)
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = plat,
                                    color = if (isSelected) NeonCyan else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                // Idiomas com Dublagem (Áudio)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "🎙️ Idiomas com Dublagem (Áudio Falado):",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ALL_LANGUAGES.forEach { lang ->
                            val isSelected = selectedAudioLanguages.contains(lang)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) NeonRose.copy(alpha = 0.25f) else GameSurfaceElevated)
                                    .border(
                                        1.dp,
                                        if (isSelected) NeonRose else GameSurfaceBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        if (isSelected) {
                                            if (selectedAudioLanguages.size > 1) selectedAudioLanguages.remove(lang)
                                        } else {
                                            selectedAudioLanguages.add(lang)
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${getLanguageFlag(lang)} $lang",
                                    color = if (isSelected) NeonRose else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                // Idiomas com Legendas & Menus
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "💬 Idiomas com Legendas & Menus:",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ALL_LANGUAGES.forEach { lang ->
                            val isSelected = selectedSubtitleLanguages.contains(lang)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) NeonCyan.copy(alpha = 0.25f) else GameSurfaceElevated)
                                    .border(
                                        1.dp,
                                        if (isSelected) NeonCyan else GameSurfaceBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        if (isSelected) {
                                            if (selectedSubtitleLanguages.size > 1) selectedSubtitleLanguages.remove(lang)
                                        } else {
                                            selectedSubtitleLanguages.add(lang)
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${getLanguageFlag(lang)} $lang",
                                    color = if (isSelected) NeonCyan else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                // Scores Sliders
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Nota da Crítica:", color = TextSecondary, fontSize = 13.sp)
                        Text(text = "$criticScore / 100", color = NeonEmerald, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = criticScore.toFloat(),
                        onValueChange = { criticScore = it.toInt() },
                        valueRange = 10f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = NeonEmerald,
                            activeTrackColor = NeonEmerald
                        )
                    )
                }

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Sinopse / Descrição *") },
                    placeholder = { Text("Conte um pouco sobre o jogo, história, jogabilidade...") },
                    modifier = Modifier.fillMaxWidth().height(100.dp).testTag("input_game_desc"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberPrimary,
                        unfocusedBorderColor = GameSurfaceBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 4
                )

                // Submitter / Seu Nome
                OutlinedTextField(
                    value = submitterName,
                    onValueChange = { submitterName = it },
                    label = { Text("Seu Nome ou Nickname") },
                    placeholder = { Text("Ex: GamerBR_99") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberPrimary,
                        unfocusedBorderColor = GameSurfaceBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // Emoji & Color Theme Selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Emoji
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "Ícone:", color = TextSecondary, fontSize = 12.sp)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            EMOJI_OPTIONS.take(7).forEach { emoji ->
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selectedEmoji == emoji) CyberPrimary else GameSurfaceElevated)
                                        .clickable { selectedEmoji = emoji },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = emoji, fontSize = 16.sp)
                                }
                            }
                        }
                    }

                    // Color theme
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "Cor de Capa:", color = TextSecondary, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            COLOR_THEMES.take(4).forEachIndexed { index, (start, _) ->
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(parseColorSafe(start, CyberPrimary))
                                        .border(
                                            2.dp,
                                            if (selectedColorIndex == index) Color.White else Color.Transparent,
                                            CircleShape
                                        )
                                        .clickable { selectedColorIndex = index }
                                )
                            }
                        }
                    }
                }

                // Submit Button
                Button(
                    onClick = {
                        if (title.isBlank()) {
                            errorMessage = "Por favor, informe o nome do jogo."
                            return@Button
                        }
                        if (developer.isBlank()) {
                            errorMessage = "Por favor, informe a desenvolvedora do jogo."
                            return@Button
                        }
                        val theme = COLOR_THEMES.getOrElse(selectedColorIndex) { COLOR_THEMES[0] }
                        val newGame = Game(
                            title = title.trim(),
                            genre = selectedGenre,
                            subGenres = selectedGenre,
                            criticScore = criticScore,
                            userScore = initialUserScore,
                            ratingCount = 1,
                            ageRating = selectedAgeRating,
                            ageRatingDesc = ageRatingDesc.ifBlank { "Classificação $selectedAgeRating" },
                            platforms = selectedPlatforms.joinToString(", "),
                            releaseDate = releaseDate.ifBlank { "2025" },
                            isUpcoming = isUpcoming,
                            developer = developer.trim(),
                            publisher = publisher.ifBlank { developer.trim() },
                            description = description.ifBlank { "Cadastrado pela comunidade para avaliação." },
                            coverGradientStart = theme.first,
                            coverGradientEnd = theme.second,
                            iconEmoji = selectedEmoji,
                            languages = (selectedAudioLanguages + selectedSubtitleLanguages).distinct().joinToString(", "),
                            audioLanguages = selectedAudioLanguages.joinToString(", "),
                            subtitleLanguages = selectedSubtitleLanguages.joinToString(", "),
                            isCommunitySubmitted = true,
                            submittedBy = submitterName.ifBlank { "Comunidade" }
                        )
                        onSaveGame(newGame)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("btn_submit_game"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Publicar Jogo para Avaliação",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
