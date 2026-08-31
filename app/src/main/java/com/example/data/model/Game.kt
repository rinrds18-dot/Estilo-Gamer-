package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games")
data class Game(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val genre: String, // e.g. "RPG", "Ação", "Terror", "Aventura", "Soulslike", "Estratégia", "Indie", "Corrida", "Luta", "Sandbox"
    val subGenres: String = "", // e.g. "Mundo Aberto, Fantasia Sombria"
    val criticScore: Int, // 0 to 100
    val userScore: Double, // 0.0 to 10.0
    val ratingCount: Int = 100,
    val ageRating: String, // "Livre", "10+", "12+", "14+", "16+", "18+"
    val ageRatingDesc: String = "", // e.g. "Violência Extrema, Linguagem Imprópria"
    val platforms: String, // Comma separated: "PC, PlayStation 5, Xbox Series X/S, Nintendo Switch, Android, iOS, Steam Deck"
    val releaseDate: String, // e.g. "21 Jun 2024" or "2025"
    val isUpcoming: Boolean = false,
    val developer: String,
    val publisher: String,
    val description: String,
    val coverGradientStart: String = "#3B82F6",
    val coverGradientEnd: String = "#1E3A8A",
    val iconEmoji: String = "🎮",
    val languages: String = "Português (Brasil), Inglês, Espanhol, Japonês", // General supported languages
    val audioLanguages: String = "Inglês", // Dubbing / Voice audio languages
    val subtitleLanguages: String = "Português (Brasil), Inglês, Espanhol", // Subtitles & interface languages
    val isCommunitySubmitted: Boolean = false,
    val submittedBy: String = "Admin",
    val createdAt: Long = System.currentTimeMillis()
) {
    val hasPtBrVoice: Boolean
        get() = audioLanguages.contains("Português", ignoreCase = true) || audioLanguages.contains("PT-BR", ignoreCase = true)

    val hasPtBrSubtitles: Boolean
        get() = subtitleLanguages.contains("Português", ignoreCase = true) || subtitleLanguages.contains("PT-BR", ignoreCase = true) || languages.contains("Português", ignoreCase = true)

    val isFullyInPtBr: Boolean
        get() = hasPtBrVoice && hasPtBrSubtitles

    val allLanguagesList: List<String>
        get() = languages.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    val audioLanguagesList: List<String>
        get() = audioLanguages.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    val subtitleLanguagesList: List<String>
        get() = subtitleLanguages.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}
