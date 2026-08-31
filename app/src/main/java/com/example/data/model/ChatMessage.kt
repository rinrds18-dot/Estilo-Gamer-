package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val channelId: String = "geral", // "geral", "dicas", "lfg", "lancamentos"
    val senderName: String,
    val senderTag: String,
    val senderEmail: String = "",
    val isGoogleUser: Boolean = false,
    val avatarColor: Long = 0xFF00E5FF,
    val messageText: String,
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val isLikedByMe: Boolean = false,
    val gameMentionTitle: String? = null,
    val gameMentionId: Long? = null,
    val replyToSenderName: String? = null,
    val replyToText: String? = null
)

data class ChatChannel(
    val id: String,
    val name: String,
    val iconEmoji: String,
    val description: String,
    val unreadCount: Int = 0
)

val DEFAULT_CHAT_CHANNELS = listOf(
    ChatChannel(
        id = "geral",
        name = "Geral & Resenha",
        iconEmoji = "💬",
        description = "Papo livre sobre o mundo dos games, notícias e discussões."
    ),
    ChatChannel(
        id = "dicas",
        name = "Dicas & Builds",
        iconEmoji = "⚔️",
        description = "Dicas para zerar chefões, builds secretas e estratégias."
    ),
    ChatChannel(
        id = "lfg",
        name = "Procurando Squad (LFG)",
        iconEmoji = "👥",
        description = "Encontre parceiros para jogar Coop, Ranked e Multiplayer."
    ),
    ChatChannel(
        id = "lancamentos",
        name = "Hype & Lançamentos",
        iconEmoji = "🚀",
        description = "Expectativas de GTA VI, The Witcher 4, Silksong e trailers."
    )
)
