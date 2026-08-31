package com.example.data.model

data class UserProfile(
    val id: String = "guest",
    val displayName: String = "Gamer Convidado",
    val email: String = "",
    val photoUrl: String? = null,
    val gamerTag: String = "Player#1",
    val isGoogleUser: Boolean = false,
    val joinedDate: String = "2026",
    val gamerLevel: Int = 5,
    val gamerTitle: String = "Explorador de Rankings",
    val favoriteGenre: String = "RPG / Ação",
    val reviewsCount: Int = 0,
    val savedGamesCount: Int = 0
)
