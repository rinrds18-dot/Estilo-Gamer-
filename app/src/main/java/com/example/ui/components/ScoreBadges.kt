package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ScoreGreen
import com.example.ui.theme.ScoreRed
import com.example.ui.theme.ScoreYellow

@Composable
fun getCriticScoreColor(score: Int): Color {
    return when {
        score >= 75 -> ScoreGreen
        score >= 50 -> ScoreYellow
        else -> ScoreRed
    }
}

@Composable
fun getUserScoreColor(score: Double): Color {
    return when {
        score >= 7.5 -> ScoreGreen
        score >= 5.0 -> ScoreYellow
        else -> ScoreRed
    }
}

@Composable
fun CriticScoreBadge(
    score: Int,
    modifier: Modifier = Modifier,
    showLabel: Boolean = false
) {
    val color = getCriticScoreColor(score)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.18f))
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Default.WorkspacePremium,
            contentDescription = "Crítica Especializada",
            tint = color,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = "$score",
            color = color,
            fontWeight = FontWeight.Black,
            fontSize = 12.sp
        )
        if (showLabel) {
            Text(
                text = "CRÍTICA",
                color = color.copy(alpha = 0.8f),
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp
            )
        }
    }
}

@Composable
fun UserScoreBadge(
    score: Double,
    modifier: Modifier = Modifier,
    showLabel: Boolean = false
) {
    val color = getUserScoreColor(score)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.18f))
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = "Nota dos Usuários",
            tint = color,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = String.format("%.1f", score),
            color = color,
            fontWeight = FontWeight.Black,
            fontSize = 12.sp
        )
        if (showLabel) {
            Text(
                text = "USUÁRIOS",
                color = color.copy(alpha = 0.8f),
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp
            )
        }
    }
}
