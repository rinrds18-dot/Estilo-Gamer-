package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "release_notifications")
data class NotificationItem(
    @PrimaryKey
    val gameId: Long,
    val gameTitle: String,
    val releaseDate: String,
    val isEnabled: Boolean = true,
    val category: String = "Lançamento", // "Lançamento", "Grande Atualização", "DLC", "Acesso Antecipado"
    val daysRemaining: Int = 30,
    val notificationDesc: String = ""
)
