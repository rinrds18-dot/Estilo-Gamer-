package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class LibraryStatus(val label: String, val emoji: String) {
    FAVORITE("Favoritos", "❤️"),
    PLAYING("Jogando", "▶️"),
    WANT_TO_PLAY("Quero Jogar", "🎯"),
    COMPLETED("Zerado", "🏆"),
    DROPPED("Abandonado", "⏸️")
}

@Entity(tableName = "user_library")
data class UserLibraryItem(
    @PrimaryKey
    val gameId: Long,
    val status: LibraryStatus = LibraryStatus.FAVORITE,
    val isFavorite: Boolean = true,
    val personalRating: Double? = null, // e.g. 9.5
    val personalNotes: String = "",
    val hoursPlayed: Int = 0,
    val addedAt: Long = System.currentTimeMillis()
)
