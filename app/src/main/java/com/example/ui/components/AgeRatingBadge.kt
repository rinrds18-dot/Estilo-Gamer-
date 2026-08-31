package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Age10
import com.example.ui.theme.Age12
import com.example.ui.theme.Age14
import com.example.ui.theme.Age16
import com.example.ui.theme.Age18
import com.example.ui.theme.AgeLivre

fun getAgeRatingColor(ageRating: String): Color {
    return when (ageRating.trim().uppercase()) {
        "L", "LIVRE" -> AgeLivre
        "10", "10+" -> Age10
        "12", "12+" -> Age12
        "14", "14+" -> Age14
        "16", "16+" -> Age16
        "18", "18+" -> Color(0xFF1E1B4B) // Dark with red border
        else -> Color(0xFF64748B)
    }
}

fun getAgeRatingBorderColor(ageRating: String): Color {
    return when (ageRating.trim().uppercase()) {
        "18", "18+" -> Color(0xFFEF4444)
        else -> getAgeRatingColor(ageRating).copy(alpha = 0.8f)
    }
}

@Composable
fun AgeRatingBadge(
    ageRating: String,
    modifier: Modifier = Modifier,
    sizeDp: Int = 22
) {
    val bgColor = getAgeRatingColor(ageRating)
    val borderColor = getAgeRatingBorderColor(ageRating)
    val textDisplay = when (ageRating.trim().uppercase()) {
        "L", "LIVRE" -> "L"
        "10", "10+" -> "10"
        "12", "12+" -> "12"
        "14", "14+" -> "14"
        "16", "16+" -> "16"
        "18", "18+" -> "18"
        else -> ageRating
    }

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = textDisplay,
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = if (sizeDp > 26) 13.sp else 10.sp
        )
    }
}
