package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class BacklogStatus(val label: String, val emoji: String) {
    NEXT_UP("Na Fila", "🎯"),
    IN_PROGRESS("Em Andamento", "▶️"),
    COMPLETED("Concluído", "✅")
}

@Entity(tableName = "backlog_items")
data class BacklogItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val gameId: Long = 0, // 0 if custom
    val title: String,
    val developer: String = "",
    val genre: String = "Geral",
    val platform: String = "PC",
    val iconEmoji: String = "🎮",
    val coverGradientStart: String = "#6750A4",
    val coverGradientEnd: String = "#EADDFF",
    val status: BacklogStatus = BacklogStatus.NEXT_UP,
    val priority: String = "Alta", // "Alta", "Média", "Baixa"
    val orderIndex: Int = 0,
    val notes: String = "",
    val estimatedHours: Int = 0,
    val addedAt: Long = System.currentTimeMillis()
)
