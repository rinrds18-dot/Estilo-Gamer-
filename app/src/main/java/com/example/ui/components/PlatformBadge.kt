package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GameSurfaceElevated
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

fun getPlatformIcon(platform: String): ImageVector {
    val clean = platform.trim().lowercase()
    return when {
        clean.contains("pc") || clean.contains("windows") || clean.contains("mac") -> Icons.Default.Computer
        clean.contains("android") -> Icons.Default.PhoneAndroid
        clean.contains("ios") || clean.contains("iphone") || clean.contains("ipad") -> Icons.Default.PhoneIphone
        clean.contains("mobile") -> Icons.Default.PhoneAndroid
        clean.contains("switch") || clean.contains("nintendo") -> Icons.Default.SportsEsports
        clean.contains("steam") || clean.contains("deck") -> Icons.Default.VideogameAsset
        else -> Icons.Default.Gamepad
    }
}

fun getPlatformShortCode(platform: String): String {
    val clean = platform.trim().lowercase()
    return when {
        clean.contains("playstation 5") || clean == "ps5" -> "PS5"
        clean.contains("playstation 4") || clean == "ps4" -> "PS4"
        clean.contains("playstation 3") || clean == "ps3" -> "PS3"
        clean.contains("playstation 2") || clean == "ps2" -> "PS2"
        clean.contains("playstation") -> "PS"
        clean.contains("xbox series") || clean.contains("xsx") -> "XSX"
        clean.contains("xbox 360") -> "X360"
        clean.contains("xbox") -> "Xbox"
        clean.contains("nintendo switch") || clean == "switch" -> "Switch"
        clean.contains("gamecube") -> "GCN"
        clean.contains("steam deck") -> "Deck"
        clean.contains("android") -> "Android"
        clean.contains("ios") -> "iOS"
        clean.contains("mobile") -> "Mobile"
        clean.contains("pc") -> "PC"
        else -> platform.trim().take(6)
    }
}

@Composable
fun PlatformChip(
    platform: String,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val icon = getPlatformIcon(platform)
    val shortName = getPlatformShortCode(platform)
    val bg = if (isSelected) NeonCyan.copy(alpha = 0.2f) else GameSurfaceElevated
    val border = if (isSelected) NeonCyan else TextMuted.copy(alpha = 0.3f)
    val contentColor = if (isSelected) NeonCyan else TextSecondary

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = platform,
            tint = contentColor,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = shortName,
            color = contentColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun PlatformIconList(
    platforms: String,
    modifier: Modifier = Modifier,
    maxDisplay: Int = 4
) {
    val list = platforms.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        list.take(maxDisplay).forEach { p ->
            PlatformChip(platform = p)
        }
        if (list.size > maxDisplay) {
            Text(
                text = "+${list.size - maxDisplay}",
                color = TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 2.dp)
            )
        }
    }
}
