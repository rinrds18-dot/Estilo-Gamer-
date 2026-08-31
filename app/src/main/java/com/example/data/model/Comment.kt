package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val gameId: Long,
    val authorName: String,
    val authorAvatarColor: String = "#8C52FF",
    val rating: Double, // 1.0 to 10.0
    val userRole: String = "Jogador", // "Jogador", "Crítico Verificado", "Gamer Pro", "Criador"
    val content: String,
    val pros: String = "",
    val cons: String = "",
    val likes: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val isOfficialReview: Boolean = false
)
