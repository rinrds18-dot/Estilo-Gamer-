package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

fun getLanguageFlag(lang: String): String {
    val clean = lang.lowercase().trim()
    return when {
        clean.contains("português") || clean.contains("brasil") || clean.contains("pt-br") -> "🇧🇷"
        clean.contains("inglês") || clean.contains("english") -> "🇺🇸"
        clean.contains("espanhol") || clean.contains("spanish") -> "🇪🇸"
        clean.contains("japonês") || clean.contains("japanese") -> "🇯🇵"
        clean.contains("francês") || clean.contains("french") -> "🇫🇷"
        clean.contains("alemão") || clean.contains("german") -> "🇩🇪"
        clean.contains("italiano") || clean.contains("italian") -> "🇮🇹"
        clean.contains("coreano") || clean.contains("korean") -> "🇰🇷"
        clean.contains("chinês") || clean.contains("chinese") -> "🇨🇳"
        clean.contains("russo") || clean.contains("russian") -> "🇷🇺"
        clean.contains("polonês") || clean.contains("polish") -> "🇵🇱"
        else -> "🌐"
    }
}

@Composable
fun GameCardLanguageBadge(
    game: Game,
    modifier: Modifier = Modifier
) {
    when {
        game.isFullyInPtBr -> {
            Box(
                modifier = modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(NeonEmerald.copy(alpha = 0.2f))
                    .border(1.dp, NeonEmerald.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(text = "🇧🇷", fontSize = 10.sp)
                    Text(
                        text = "Dublado PT-BR",
                        color = NeonEmerald,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        game.hasPtBrSubtitles -> {
            Box(
                modifier = modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(NeonCyan.copy(alpha = 0.2f))
                    .border(1.dp, NeonCyan.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(text = "🇧🇷", fontSize = 10.sp)
                    Text(
                        text = "Legendas PT-BR",
                        color = NeonCyan,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        else -> {
            Box(
                modifier = modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(GameSurfaceElevated)
                    .border(1.dp, GameSurfaceBorder, RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(text = "🌐", fontSize = 9.sp)
                    Text(
                        text = "Áudio Original",
                        color = TextMuted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LanguageDetailSection(
    game: Game,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, GameSurfaceBorder, RoundedCornerShape(18.dp)),
        colors = CardDefaults.cardColors(containerColor = GameSurface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CyberPrimary.copy(alpha = 0.15f))
                        .border(1.dp, CyberPrimary.copy(alpha = 0.3f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Translate,
                        contentDescription = null,
                        tint = CyberPrimaryLight,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "🌐 Idiomas e Localização",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Dublagem oficial, legendas e menus disponíveis",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            // High-Impact Portuguese Localization Summary Banner
            val ptBrBannerColor = when {
                game.isFullyInPtBr -> NeonEmerald
                game.hasPtBrSubtitles -> NeonCyan
                else -> NeonAmber
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ptBrBannerColor.copy(alpha = 0.12f))
                    .border(1.dp, ptBrBannerColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = when {
                            game.isFullyInPtBr -> "🇧🇷"
                            game.hasPtBrSubtitles -> "🇧🇷"
                            else -> "🌍"
                        },
                        fontSize = 26.sp
                    )
                    Column {
                        Text(
                            text = when {
                                game.isFullyInPtBr -> "100% em Português do Brasil"
                                game.hasPtBrSubtitles -> "Legendado em Português (PT-BR)"
                                else -> "Disponível em Outros Idiomas"
                            },
                            color = ptBrBannerColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when {
                                game.isFullyInPtBr -> "Jogo com vozes dubladas em português, legendas e menus totalmente localizados."
                                game.hasPtBrSubtitles -> "Áudio no idioma original com legendas completas e menus em português."
                                else -> "Vozes e textos em idiomas internacionais (como inglês/japonês)."
                            },
                            color = TextSecondary,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            Divider(color = GameSurfaceBorder, thickness = 1.dp)

            // 1. Dublagem / Vozes (Áudio falado)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = null,
                        tint = NeonRose,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "🎙️ Dublagem & Áudio (Vozes Faladas):",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    game.audioLanguagesList.forEach { lang ->
                        val isPt = lang.contains("Português", ignoreCase = true) || lang.contains("PT-BR", ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isPt) NeonEmerald.copy(alpha = 0.2f) else GameSurfaceElevated)
                                .border(
                                    1.dp,
                                    if (isPt) NeonEmerald.copy(alpha = 0.6f) else GameSurfaceBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(text = getLanguageFlag(lang), fontSize = 12.sp)
                                Text(
                                    text = lang,
                                    color = if (isPt) NeonEmerald else TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isPt) FontWeight.Bold else FontWeight.Medium
                                )
                                if (isPt) {
                                    Text(
                                        text = "★ Dublado",
                                        color = NeonEmerald,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Divider(color = GameSurfaceBorder, thickness = 1.dp)

            // 2. Legendas & Menus
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Subtitles,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "💬 Legendas & Textos de Interface:",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    game.subtitleLanguagesList.forEach { lang ->
                        val isPt = lang.contains("Português", ignoreCase = true) || lang.contains("PT-BR", ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isPt) NeonCyan.copy(alpha = 0.2f) else GameSurfaceElevated)
                                .border(
                                    1.dp,
                                    if (isPt) NeonCyan.copy(alpha = 0.6f) else GameSurfaceBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(text = getLanguageFlag(lang), fontSize = 12.sp)
                                Text(
                                    text = lang,
                                    color = if (isPt) NeonCyan else TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isPt) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
