package com.example.data.repository

import com.example.data.InitialGameData
import com.example.data.local.BacklogDao
import com.example.data.local.ChatMessageDao
import com.example.data.local.CommentDao
import com.example.data.local.GameDao
import com.example.data.local.NotificationDao
import com.example.data.local.UserLibraryDao
import com.example.data.model.BacklogItem
import com.example.data.model.BacklogStatus
import com.example.data.model.ChatMessage
import com.example.data.model.Comment
import com.example.data.model.Game
import com.example.data.model.LibraryStatus
import com.example.data.model.NotificationItem
import com.example.data.model.UserLibraryItem
import com.example.data.remote.GameNetworkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class GameRepository(
    private val gameDao: GameDao,
    private val commentDao: CommentDao,
    private val userLibraryDao: UserLibraryDao,
    private val notificationDao: NotificationDao,
    private val backlogDao: BacklogDao,
    private val chatMessageDao: ChatMessageDao
) {
    val allGames: Flow<List<Game>> = gameDao.getAllGames()
    val topCriticGames: Flow<List<Game>> = gameDao.getTopCriticGames()
    val topUserRatedGames: Flow<List<Game>> = gameDao.getTopUserRatedGames()
    val worstRatedGames: Flow<List<Game>> = gameDao.getWorstRatedGames()
    val upcomingGames: Flow<List<Game>> = gameDao.getUpcomingGames()
    val allLibraryItems: Flow<List<UserLibraryItem>> = userLibraryDao.getAllLibraryItems()
    val allNotifications: Flow<List<NotificationItem>> = notificationDao.getAllNotifications()
    val allBacklogItems: Flow<List<BacklogItem>> = backlogDao.getAllBacklogItems()

    suspend fun checkAndSeedDatabase() {
        val count = gameDao.getGameCount()
        if (count < InitialGameData.games.size) {
            gameDao.insertGames(InitialGameData.games)
            commentDao.insertComments(InitialGameData.comments)
        }
        if (count == 0) {
            notificationDao.insertNotifications(InitialGameData.notifications)

            // Seed sample user library items
            userLibraryDao.saveLibraryItem(
                UserLibraryItem(
                    gameId = 1L,
                    status = LibraryStatus.PLAYING,
                    isFavorite = true,
                    personalRating = 9.8,
                    personalNotes = "Explorando a Terra das Sombras com build de Força e Fé!",
                    hoursPlayed = 64
                )
            )
            userLibraryDao.saveLibraryItem(
                UserLibraryItem(
                    gameId = 4L,
                    status = LibraryStatus.COMPLETED,
                    isFavorite = true,
                    personalRating = 10.0,
                    personalNotes = "Zerei no Marcha da Morte com as expansões. Perfeito!",
                    hoursPlayed = 140
                )
            )
            userLibraryDao.saveLibraryItem(
                UserLibraryItem(
                    gameId = 8L,
                    status = LibraryStatus.WANT_TO_PLAY,
                    isFavorite = true,
                    personalRating = null,
                    personalNotes = "No topo da minha lista para o lançamento!",
                    hoursPlayed = 0
                )
            )
        }

        // Seed initial backlog if empty
        val backlogCount = backlogDao.getBacklogCount()
        if (backlogCount == 0) {
            val initialBacklog = listOf(
                BacklogItem(
                    id = 0,
                    gameId = 1L,
                    title = "Elden Ring: Shadow of the Erdtree",
                    developer = "FromSoftware",
                    genre = "RPG / Souls-like",
                    platform = "PC, PS5, Xbox Series X/S",
                    iconEmoji = "🗡️",
                    coverGradientStart = "#7C3AED",
                    coverGradientEnd = "#1E1B4B",
                    status = BacklogStatus.IN_PROGRESS,
                    priority = "Alta",
                    orderIndex = 0,
                    notes = "Derrotar o Messmer e encontrar todas as Scadutree Fragments!",
                    estimatedHours = 50
                ),
                BacklogItem(
                    id = 0,
                    gameId = 5L,
                    title = "Black Myth: Wukong",
                    developer = "Game Science",
                    genre = "Ação / RPG",
                    platform = "PC, PS5",
                    iconEmoji = "🐒",
                    coverGradientStart = "#D97706",
                    coverGradientEnd = "#451A03",
                    status = BacklogStatus.NEXT_UP,
                    priority = "Alta",
                    orderIndex = 1,
                    notes = "Começar logo após terminar Elden Ring!",
                    estimatedHours = 35
                ),
                BacklogItem(
                    id = 0,
                    gameId = 8L,
                    title = "Hollow Knight: Silksong",
                    developer = "Team Cherry",
                    genre = "Metroidvania",
                    platform = "PC, Switch, PS5, Xbox Series X/S",
                    iconEmoji = "🪡",
                    coverGradientStart = "#E11D48",
                    coverGradientEnd = "#4C0519",
                    status = BacklogStatus.NEXT_UP,
                    priority = "Média",
                    orderIndex = 2,
                    notes = "Ansioso pela jogabilidade fluida com a Hornet!",
                    estimatedHours = 40
                ),
                BacklogItem(
                    id = 0,
                    gameId = 4L,
                    title = "The Witcher 3: Wild Hunt",
                    developer = "CD Projekt RED",
                    genre = "RPG / Mundo Aberto",
                    platform = "PC, PS5, PS4, Xbox Series X/S, Switch",
                    iconEmoji = "🐺",
                    coverGradientStart = "#DC2626",
                    coverGradientEnd = "#450A0A",
                    status = BacklogStatus.COMPLETED,
                    priority = "Alta",
                    orderIndex = 3,
                    notes = "Zerado em 140h com Blood and Wine e Hearts of Stone!",
                    estimatedHours = 140
                )
            )
            backlogDao.insertBacklogItems(initialBacklog)
        }

        // Seed initial chat messages if empty
        val chatCount = chatMessageDao.getMessageCount()
        if (chatCount == 0) {
            val initialMessages = listOf(
                ChatMessage(
                    channelId = "geral",
                    senderName = "Pedro 'Valkyrie'",
                    senderTag = "@valkyrie_pro",
                    isGoogleUser = true,
                    avatarColor = 0xFF00E5FF,
                    messageText = "E aí galera! Qual o jogo que vocês mais estão jogando essa semana? Eu finalmente passei do Messmer em Elden Ring 🔥",
                    timestamp = System.currentTimeMillis() - 3600000 * 5,
                    likesCount = 8,
                    gameMentionTitle = "Elden Ring: Shadow of the Erdtree",
                    gameMentionId = 1L
                ),
                ChatMessage(
                    channelId = "geral",
                    senderName = "Lucas Cyber",
                    senderTag = "@lucas_2077",
                    isGoogleUser = true,
                    avatarColor = 0xFF7C3AED,
                    messageText = "Cyberpunk 2077 Phantom Liberty tá absurdo demais no PS5. A história do Dogtown é top 3 de expansões de RPG.",
                    timestamp = System.currentTimeMillis() - 3600000 * 3,
                    likesCount = 5,
                    gameMentionTitle = "Cyberpunk 2077: Phantom Liberty",
                    gameMentionId = 7L,
                    replyToSenderName = "Pedro 'Valkyrie'",
                    replyToText = "Qual o jogo que vocês mais estão jogando essa semana?"
                ),
                ChatMessage(
                    channelId = "geral",
                    senderName = "Beatriz 'Nyx'",
                    senderTag = "@nyx_gamer",
                    isGoogleUser = false,
                    avatarColor = 0xFFF43F5E,
                    messageText = "A roleta aqui do site acabou de sortear Baldur's Gate 3 pra mim. Acho que meu fim de semana está oficialmente cancelado haha! 🎲✨",
                    timestamp = System.currentTimeMillis() - 3600000 * 1,
                    likesCount = 12,
                    gameMentionTitle = "Baldur's Gate 3",
                    gameMentionId = 3L
                ),
                ChatMessage(
                    channelId = "dicas",
                    senderName = "Master Soulless",
                    senderTag = "@soulless_builds",
                    isGoogleUser = true,
                    avatarColor = 0xFF10B981,
                    messageText = "Dica de ouro pra quem tá apanhando no Black Myth: Wukong no Capítulo 3: use a transformação do lobo de fogo para quebrar a postura rápida dos bosses de gelo!",
                    timestamp = System.currentTimeMillis() - 3600000 * 8,
                    likesCount = 19,
                    gameMentionTitle = "Black Myth: Wukong",
                    gameMentionId = 5L
                ),
                ChatMessage(
                    channelId = "dicas",
                    senderName = "Gabriel 'GamerBR'",
                    senderTag = "@gabriel_br",
                    isGoogleUser = false,
                    avatarColor = 0xFFF59E0B,
                    messageText = "Alguém tem recomendação de build de Sangramento / Arcano pra DLC de Elden Ring? Qual arma tá mais forte agora?",
                    timestamp = System.currentTimeMillis() - 3600000 * 2,
                    likesCount = 3,
                    gameMentionTitle = "Elden Ring: Shadow of the Erdtree",
                    gameMentionId = 1L
                ),
                ChatMessage(
                    channelId = "lfg",
                    senderName = "Rafael 'Sniper'",
                    senderTag = "@sniper_raf",
                    isGoogleUser = true,
                    avatarColor = 0xFF00E5FF,
                    messageText = "Buscando 2 jogadores para fechar squad no Helldivers 2 hoje às 20h! Dificuldade 8+. Quem anima mandar invite?",
                    timestamp = System.currentTimeMillis() - 3600000 * 4,
                    likesCount = 7
                ),
                ChatMessage(
                    channelId = "lfg",
                    senderName = "Mariana 'Phoenix'",
                    senderTag = "@phoenix_m",
                    isGoogleUser = true,
                    avatarColor = 0xFFEC4899,
                    messageText = "Procurando dupla pro duo ranked em Valorant ou coop em It Takes Two / Baldur's Gate 3. Só chamar na DM!",
                    timestamp = System.currentTimeMillis() - 1800000,
                    likesCount = 4
                ),
                ChatMessage(
                    channelId = "lancamentos",
                    senderName = "Rodrigo 'News'",
                    senderTag = "@rodrigo_games",
                    isGoogleUser = true,
                    avatarColor = 0xFF8B5CF6,
                    messageText = "Grand Theft Auto VI vai redefinir a indústria em 2025/2026. A densidade do mapa de Vice City tá surreal nos leaks.",
                    timestamp = System.currentTimeMillis() - 3600000 * 6,
                    likesCount = 24,
                    gameMentionTitle = "Grand Theft Auto VI",
                    gameMentionId = 2L
                ),
                ChatMessage(
                    channelId = "lancamentos",
                    senderName = "Ana Hornet",
                    senderTag = "@hornet_knight",
                    isGoogleUser = false,
                    avatarColor = 0xFFF43F5E,
                    messageText = "Será que esse ano sai o Silksong? Eu tenho fé no Team Cherry! O hype continua vivíssimo 🤡🪡",
                    timestamp = System.currentTimeMillis() - 3600000 * 1,
                    likesCount = 15,
                    gameMentionTitle = "Hollow Knight: Silksong",
                    gameMentionId = 8L
                )
            )
            chatMessageDao.insertAllMessages(initialMessages)
        }
    }

    suspend fun searchOnlineWebGames(query: String, page: Int = 1): List<Game> = withContext(Dispatchers.IO) {
        try {
            val response = GameNetworkClient.rawgApi.getGames(
                search = query.ifBlank { null },
                page = page,
                pageSize = 40
            )
            val mapped = response.results?.map { GameNetworkClient.mapRawgToGame(it) } ?: emptyList()
            if (mapped.isNotEmpty()) {
                // Pre-cache into database so details and library references work smoothly
                gameDao.insertGames(mapped)
            }
            mapped
        } catch (e: Exception) {
            // Fallback: try FreeToGame API if search matches
            try {
                val freeGames = GameNetworkClient.freeToGameApi.getFreeGames()
                val filtered = freeGames.filter {
                    query.isBlank() || it.title.contains(query, ignoreCase = true) || (it.genre?.contains(query, true) == true)
                }.take(40).map { GameNetworkClient.mapFreeToGameToGame(it) }
                if (filtered.isNotEmpty()) {
                    gameDao.insertGames(filtered)
                }
                filtered
            } catch (fallbackEx: Exception) {
                emptyList()
            }
        }
    }

    suspend fun fetchPopularOnlineGames(page: Int = 1): List<Game> = withContext(Dispatchers.IO) {
        try {
            val response = GameNetworkClient.rawgApi.getTopGames(page = page, pageSize = 40)
            val mapped = response.results?.map { GameNetworkClient.mapRawgToGame(it) } ?: emptyList()
            if (mapped.isNotEmpty()) {
                gameDao.insertGames(mapped)
            }
            mapped
        } catch (e: Exception) {
            try {
                val freeGames = GameNetworkClient.freeToGameApi.getFreeGames()
                val mapped = freeGames.take(40).map { GameNetworkClient.mapFreeToGameToGame(it) }
                if (mapped.isNotEmpty()) {
                    gameDao.insertGames(mapped)
                }
                mapped
            } catch (ex: Exception) {
                emptyList()
            }
        }
    }

    fun getGameById(id: Long): Flow<Game?> = gameDao.getGameById(id)

    suspend fun getGameByIdDirect(id: Long): Game? = gameDao.getGameByIdDirect(id)

    fun getCommentsForGame(gameId: Long): Flow<List<Comment>> = commentDao.getCommentsForGame(gameId)

    fun getLibraryItem(gameId: Long): Flow<UserLibraryItem?> = userLibraryDao.getLibraryItem(gameId)

    suspend fun addGame(game: Game): Long = gameDao.insertGame(game)

    suspend fun addComment(comment: Comment): Long {
        val newId = commentDao.insertComment(comment)
        // Also update game userScore calculation
        val game = gameDao.getGameByIdDirect(comment.gameId)
        if (game != null) {
            val allComments = commentDao.getCommentsForGame(comment.gameId).first()
            if (allComments.isNotEmpty()) {
                val avgScore = allComments.map { it.rating }.average()
                val rounded = Math.round(avgScore * 10.0) / 10.0
                gameDao.updateGame(game.copy(userScore = rounded, ratingCount = game.ratingCount + 1))
            }
        }
        return newId
    }

    suspend fun likeComment(commentId: Long) = commentDao.likeComment(commentId)

    suspend fun saveLibraryItem(item: UserLibraryItem) = userLibraryDao.saveLibraryItem(item)

    suspend fun removeLibraryItem(gameId: Long) = userLibraryDao.removeLibraryItem(gameId)

    suspend fun toggleNotification(gameId: Long, isEnabled: Boolean) =
        notificationDao.toggleNotification(gameId, isEnabled)

    // Backlog Operations
    suspend fun addBacklogItem(item: BacklogItem): Long = backlogDao.insertBacklogItem(item)

    suspend fun updateBacklogItem(item: BacklogItem) = backlogDao.updateBacklogItem(item)

    suspend fun updateBacklogStatus(id: Long, newStatus: BacklogStatus) =
        backlogDao.updateStatus(id, newStatus)

    suspend fun updateBacklogOrder(id: Long, newOrder: Int) =
        backlogDao.updateOrderIndex(id, newOrder)

    suspend fun deleteBacklogItem(id: Long) = backlogDao.deleteBacklogItemById(id)

    suspend fun moveBacklogItem(currentItems: List<BacklogItem>, item: BacklogItem, moveUp: Boolean) {
        val currentIndex = currentItems.indexOfFirst { it.id == item.id }
        if (currentIndex == -1) return
        val targetIndex = if (moveUp) currentIndex - 1 else currentIndex + 1
        if (targetIndex in currentItems.indices) {
            val otherItem = currentItems[targetIndex]
            val currentOrder = item.orderIndex
            val otherOrder = otherItem.orderIndex
            backlogDao.updateOrderIndex(item.id, otherOrder)
            backlogDao.updateOrderIndex(otherItem.id, currentOrder)
        }
    }

    // Chat Operations
    fun getChatMessagesByChannel(channelId: String): Flow<List<ChatMessage>> =
        chatMessageDao.getMessagesByChannel(channelId)

    suspend fun sendChatMessage(message: ChatMessage): Long =
        chatMessageDao.insertMessage(message)

    suspend fun toggleLikeChatMessage(messageId: Long, currentlyLiked: Boolean) {
        if (currentlyLiked) {
            chatMessageDao.unlikeMessage(messageId)
        } else {
            chatMessageDao.likeMessage(messageId)
        }
    }

    suspend fun deleteChatMessage(messageId: Long) =
        chatMessageDao.deleteMessageById(messageId)
}
