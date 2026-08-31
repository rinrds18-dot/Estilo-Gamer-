package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.GameDatabase
import com.example.data.model.BacklogItem
import com.example.data.model.BacklogStatus
import com.example.data.model.ChatMessage
import com.example.data.model.Comment
import com.example.data.model.DEFAULT_CHAT_CHANNELS
import com.example.data.model.Game
import com.example.data.model.LibraryStatus
import com.example.data.model.NotificationItem
import com.example.data.model.UserLibraryItem
import com.example.data.model.UserProfile
import com.example.data.remote.GoogleAuthManager
import com.example.data.repository.GameRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class GameSortOrder(val label: String) {
    CRITIC_DESC("Melhor Crítica (100 → 0)"),
    CRITIC_ASC("Pior Crítica (0 → 100)"),
    USER_DESC("Melhor Comunidade (10 → 0)"),
    USER_ASC("Pior Comunidade (0 → 10)"),
    TITLE_AZ("Ordem Alfabética (A-Z)"),
    RELEASE_NEW("Mais Recentes")
}

enum class RouletteMode(val label: String, val iconEmoji: String) {
    ALL_CATALOG("Todos os Jogos", "🌐"),
    MY_LIBRARY("Minha Biblioteca", "📚"),
    CUSTOM_ROULETTE("Roleta Personalizada", "🎯")
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: GameRepository

    val allGames: StateFlow<List<Game>>
    val topCriticGames: StateFlow<List<Game>>
    val topUserRatedGames: StateFlow<List<Game>>
    val worstRatedGames: StateFlow<List<Game>>
    val upcomingGames: StateFlow<List<Game>>
    val userLibrary: StateFlow<List<UserLibraryItem>>
    val notifications: StateFlow<List<NotificationItem>>
    val backlogItems: StateFlow<List<BacklogItem>>

    // Search and Filter State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isWebSearchMode = MutableStateFlow(false)
    val isWebSearchMode: StateFlow<Boolean> = _isWebSearchMode.asStateFlow()

    private val _webSearchResults = MutableStateFlow<List<Game>>(emptyList())
    val webSearchResults: StateFlow<List<Game>> = _webSearchResults.asStateFlow()

    private val _isWebSearching = MutableStateFlow(false)
    val isWebSearching: StateFlow<Boolean> = _isWebSearching.asStateFlow()

    private val _webSearchError = MutableStateFlow<String?>(null)
    val webSearchError: StateFlow<String?> = _webSearchError.asStateFlow()

    private val _selectedGenre = MutableStateFlow("Todos")
    val selectedGenre: StateFlow<String> = _selectedGenre.asStateFlow()

    private val _selectedAgeRating = MutableStateFlow("Todos")
    val selectedAgeRating: StateFlow<String> = _selectedAgeRating.asStateFlow()

    private val _selectedPlatform = MutableStateFlow("Todos")
    val selectedPlatform: StateFlow<String> = _selectedPlatform.asStateFlow()

    private val _selectedLanguage = MutableStateFlow("Todos")
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    private val _selectedSortOrder = MutableStateFlow(GameSortOrder.CRITIC_DESC)
    val selectedSortOrder: StateFlow<GameSortOrder> = _selectedSortOrder.asStateFlow()

    // Random Game Picker State
    private val _randomGame = MutableStateFlow<Game?>(null)
    val randomGame: StateFlow<Game?> = _randomGame.asStateFlow()

    private val _isSpinning = MutableStateFlow(false)
    val isSpinning: StateFlow<Boolean> = _isSpinning.asStateFlow()

    private val _rouletteMode = MutableStateFlow(RouletteMode.ALL_CATALOG)
    val rouletteMode: StateFlow<RouletteMode> = _rouletteMode.asStateFlow()

    private val _customRouletteGameIds = MutableStateFlow<Set<Long>>(emptySet())
    val customRouletteGameIds: StateFlow<Set<Long>> = _customRouletteGameIds.asStateFlow()

    // Selected game for detail screen
    private val _selectedGameId = MutableStateFlow<Long?>(null)
    val selectedGameId: StateFlow<Long?> = _selectedGameId.asStateFlow()

    // Authentication / Google User Profile State
    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    private val _isAuthLoading = MutableStateFlow(false)
    val isAuthLoading: StateFlow<Boolean> = _isAuthLoading.asStateFlow()

    private val _authMessage = MutableStateFlow<String?>(null)
    val authMessage: StateFlow<String?> = _authMessage.asStateFlow()

    // Chat State
    private val _selectedChatChannel = MutableStateFlow("geral")
    val selectedChatChannel: StateFlow<String> = _selectedChatChannel.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val chatMessages: StateFlow<List<ChatMessage>> = _selectedChatChannel
        .flatMapLatest { channelId ->
            repository.getChatMessagesByChannel(channelId)
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    private val _replyingToMessage = MutableStateFlow<ChatMessage?>(null)
    val replyingToMessage: StateFlow<ChatMessage?> = _replyingToMessage.asStateFlow()

    private val _selectedChatGameMention = MutableStateFlow<Game?>(null)
    val selectedChatGameMention: StateFlow<Game?> = _selectedChatGameMention.asStateFlow()

    init {
        val db = GameDatabase.getDatabase(application)
        repository = GameRepository(
            db.gameDao(),
            db.commentDao(),
            db.userLibraryDao(),
            db.notificationDao(),
            db.backlogDao(),
            db.chatMessageDao()
        )

        allGames = repository.allGames.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        topCriticGames = repository.topCriticGames.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        topUserRatedGames = repository.topUserRatedGames.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        worstRatedGames = repository.worstRatedGames.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        upcomingGames = repository.upcomingGames.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        userLibrary = repository.allLibraryItems.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        notifications = repository.allNotifications.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        backlogItems = repository.allBacklogItems.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        viewModelScope.launch {
            repository.checkAndSeedDatabase()
        }
    }

    private data class FilterParams(
        val query: String,
        val genre: String,
        val age: String,
        val platform: String,
        val language: String,
        val sort: GameSortOrder
    )

    private val _filterParams = combine(
        combine(_searchQuery, _selectedGenre, _selectedAgeRating) { q, g, a -> Triple(q, g, a) },
        combine(_selectedPlatform, _selectedLanguage, _selectedSortOrder) { p, l, s -> Triple(p, l, s) }
    ) { (query, genre, age), (platform, language, sort) ->
        FilterParams(query, genre, age, platform, language, sort)
    }

    // Filtered Games Flow
    val filteredGames: StateFlow<List<Game>> = combine(
        allGames,
        _filterParams
    ) { games, filters ->
        var list = games.filter { game ->
            val matchQuery = filters.query.isBlank() ||
                game.title.contains(filters.query, ignoreCase = true) ||
                game.developer.contains(filters.query, ignoreCase = true) ||
                game.description.contains(filters.query, ignoreCase = true)

            val matchGenre = when (filters.genre) {
                "Todos" -> true
                "📱 Mobile", "Mobile" -> game.platforms.contains("Android", ignoreCase = true) ||
                    game.platforms.contains("iOS", ignoreCase = true) ||
                    game.platforms.contains("Mobile", ignoreCase = true)
                else -> game.genre.equals(filters.genre, ignoreCase = true) || game.subGenres.contains(filters.genre, ignoreCase = true)
            }

            val matchAge = filters.age == "Todos" || game.ageRating.equals(filters.age, ignoreCase = true)

            val matchPlatform = when (filters.platform) {
                "Todos" -> true
                "Mobile", "📱 Mobile", "Mobile (Android/iOS)" -> game.platforms.contains("Android", ignoreCase = true) ||
                    game.platforms.contains("iOS", ignoreCase = true) ||
                    game.platforms.contains("Mobile", ignoreCase = true)
                else -> game.platforms.contains(filters.platform, ignoreCase = true)
            }

            val matchLanguage = when (filters.language) {
                "Todos" -> true
                "Dublado PT-BR" -> game.hasPtBrVoice
                "Legendas PT-BR" -> game.hasPtBrSubtitles
                "100% PT-BR" -> game.isFullyInPtBr
                "Inglês" -> game.languages.contains("Inglês", ignoreCase = true) || game.audioLanguages.contains("Inglês", ignoreCase = true) || game.subtitleLanguages.contains("Inglês", ignoreCase = true)
                "Japonês" -> game.languages.contains("Japonês", ignoreCase = true) || game.audioLanguages.contains("Japonês", ignoreCase = true) || game.subtitleLanguages.contains("Japonês", ignoreCase = true)
                "Espanhol" -> game.languages.contains("Espanhol", ignoreCase = true) || game.subtitleLanguages.contains("Espanhol", ignoreCase = true)
                else -> game.languages.contains(filters.language, ignoreCase = true) || game.audioLanguages.contains(filters.language, ignoreCase = true) || game.subtitleLanguages.contains(filters.language, ignoreCase = true)
            }

            matchQuery && matchGenre && matchAge && matchPlatform && matchLanguage
        }

        list = when (filters.sort) {
            GameSortOrder.CRITIC_DESC -> list.sortedByDescending { it.criticScore }
            GameSortOrder.CRITIC_ASC -> list.sortedBy { it.criticScore }
            GameSortOrder.USER_DESC -> list.sortedByDescending { it.userScore }
            GameSortOrder.USER_ASC -> list.sortedBy { it.userScore }
            GameSortOrder.TITLE_AZ -> list.sortedBy { it.title.lowercase() }
            GameSortOrder.RELEASE_NEW -> list.sortedByDescending { it.id }
        }

        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        if (_isWebSearchMode.value && query.length >= 2) {
            searchWebGames(query)
        }
    }

    fun setWebSearchMode(enabled: Boolean) {
        _isWebSearchMode.value = enabled
        if (enabled) {
            if (_searchQuery.value.length >= 2) {
                searchWebGames(_searchQuery.value)
            } else if (_webSearchResults.value.isEmpty()) {
                fetchPopularWebGames()
            }
        }
    }

    fun searchWebGames(query: String) {
        viewModelScope.launch {
            _isWebSearching.value = true
            _webSearchError.value = null
            try {
                val results = repository.searchOnlineWebGames(query)
                _webSearchResults.value = results
            } catch (e: Exception) {
                _webSearchError.value = "Não foi possível buscar na web: ${e.message}"
            } finally {
                _isWebSearching.value = false
            }
        }
    }

    fun fetchPopularWebGames() {
        viewModelScope.launch {
            _isWebSearching.value = true
            _webSearchError.value = null
            try {
                val results = repository.fetchPopularOnlineGames()
                _webSearchResults.value = results
            } catch (e: Exception) {
                _webSearchError.value = "Erro ao carregar jogos da web."
            } finally {
                _isWebSearching.value = false
            }
        }
    }

    fun setSelectedGenre(genre: String) {
        _selectedGenre.value = genre
    }

    fun setSelectedAgeRating(age: String) {
        _selectedAgeRating.value = age
    }

    fun setSelectedPlatform(platform: String) {
        _selectedPlatform.value = platform
    }

    fun setSelectedLanguage(language: String) {
        _selectedLanguage.value = language
    }

    fun setSelectedSortOrder(order: GameSortOrder) {
        _selectedSortOrder.value = order
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedGenre.value = "Todos"
        _selectedAgeRating.value = "Todos"
        _selectedPlatform.value = "Todos"
        _selectedLanguage.value = "Todos"
        _selectedSortOrder.value = GameSortOrder.CRITIC_DESC
    }

    fun selectGame(id: Long?) {
        _selectedGameId.value = id
    }

    fun getCommentsForGame(gameId: Long) = repository.getCommentsForGame(gameId)

    fun getLibraryItem(gameId: Long) = repository.getLibraryItem(gameId)

    fun toggleFavorite(game: Game) {
        viewModelScope.launch {
            val existing = userLibrary.value.find { it.gameId == game.id }
            if (existing != null) {
                repository.removeLibraryItem(game.id)
            } else {
                repository.saveLibraryItem(
                    UserLibraryItem(
                        gameId = game.id,
                        status = LibraryStatus.FAVORITE,
                        isFavorite = true,
                        personalRating = null,
                        personalNotes = "",
                        hoursPlayed = 0
                    )
                )
            }
        }
    }

    fun setLibraryStatus(
        gameId: Long,
        status: LibraryStatus,
        rating: Double?,
        notes: String,
        hours: Int
    ) {
        viewModelScope.launch {
            repository.saveLibraryItem(
                UserLibraryItem(
                    gameId = gameId,
                    status = status,
                    isFavorite = true,
                    personalRating = rating,
                    personalNotes = notes,
                    hoursPlayed = hours
                )
            )
        }
    }

    fun removeFromLibrary(gameId: Long) {
        viewModelScope.launch {
            repository.removeLibraryItem(gameId)
        }
    }

    fun setRouletteMode(mode: RouletteMode) {
        _rouletteMode.value = mode
    }

    fun addGameToRoulette(gameId: Long) {
        _customRouletteGameIds.value = _customRouletteGameIds.value + gameId
    }

    fun removeGameFromRoulette(gameId: Long) {
        _customRouletteGameIds.value = _customRouletteGameIds.value - gameId
    }

    fun toggleGameInRoulette(gameId: Long) {
        val current = _customRouletteGameIds.value
        if (current.contains(gameId)) {
            _customRouletteGameIds.value = current - gameId
        } else {
            _customRouletteGameIds.value = current + gameId
        }
    }

    fun clearRouletteGames() {
        _customRouletteGameIds.value = emptySet()
    }

    fun addAllFavoritesToRoulette() {
        val favoriteIds = userLibrary.value.map { it.gameId }.toSet()
        _customRouletteGameIds.value = _customRouletteGameIds.value + favoriteIds
    }

    fun addGame(game: Game, andAddToRoulette: Boolean = false) {
        viewModelScope.launch {
            val newId = repository.addGame(game)
            _selectedGameId.value = newId
            if (andAddToRoulette) {
                _customRouletteGameIds.value = _customRouletteGameIds.value + newId
                _randomGame.value = game.copy(id = newId)
                _rouletteMode.value = RouletteMode.CUSTOM_ROULETTE
            }
        }
    }

    fun addComment(comment: Comment) {
        viewModelScope.launch {
            repository.addComment(comment)
        }
    }

    fun likeComment(commentId: Long) {
        viewModelScope.launch {
            repository.likeComment(commentId)
        }
    }

    fun toggleNotification(gameId: Long, isEnabled: Boolean) {
        viewModelScope.launch {
            repository.toggleNotification(gameId, isEnabled)
        }
    }

    fun pickRandomGame(
        genre: String? = null,
        platform: String? = null,
        platforms: List<String>? = null,
        customPool: List<Game>? = null
    ) {
        viewModelScope.launch {
            _isSpinning.value = true
            kotlinx.coroutines.delay(600) // Brief fun spinning delay
            val currentGames = allGames.value
            val sourceList = when {
                customPool != null && customPool.isNotEmpty() -> customPool
                _rouletteMode.value == RouletteMode.CUSTOM_ROULETTE -> {
                    val selected = currentGames.filter { _customRouletteGameIds.value.contains(it.id) }
                    if (selected.isNotEmpty()) selected else currentGames
                }
                _rouletteMode.value == RouletteMode.MY_LIBRARY -> {
                    val libGameIds = userLibrary.value.map { it.gameId }.toSet()
                    val libGames = currentGames.filter { libGameIds.contains(it.id) }
                    if (libGames.isNotEmpty()) libGames else currentGames
                }
                else -> currentGames
            }

            if (sourceList.isNotEmpty()) {
                val candidateList = sourceList.filter { g ->
                    val matchGenre = genre == null || genre == "Todos" || g.genre.equals(genre, true)
                    val matchPlatform = when {
                        platforms != null && platforms.isNotEmpty() && !platforms.contains("Todas") && !platforms.contains("Todos") -> {
                            platforms.any { selectedPlat ->
                                g.platforms.contains(selectedPlat, ignoreCase = true) ||
                                (selectedPlat.contains("PlayStation", true) && g.platforms.contains("PS", true)) ||
                                (selectedPlat.contains("Xbox", true) && g.platforms.contains("Xbox", true)) ||
                                (selectedPlat.contains("Switch", true) && g.platforms.contains("Switch", true))
                            }
                        }
                        platform != null && platform != "Todos" && platform != "Todas" -> {
                            g.platforms.contains(platform, ignoreCase = true) ||
                            (platform.contains("PlayStation", true) && g.platforms.contains("PS", true)) ||
                            (platform.contains("Xbox", true) && g.platforms.contains("Xbox", true)) ||
                            (platform.contains("Switch", true) && g.platforms.contains("Switch", true))
                        }
                        else -> true
                    }
                    matchGenre && matchPlatform
                }
                val pool = if (candidateList.isNotEmpty()) candidateList else sourceList
                val randomIndex = Random.nextInt(pool.size)
                _randomGame.value = pool[randomIndex]
            }
            _isSpinning.value = false
        }
    }

    // Backlog operations
    fun addGameToBacklog(
        game: Game,
        priority: String = "Alta",
        notes: String = "",
        initialStatus: BacklogStatus = BacklogStatus.NEXT_UP
    ) {
        viewModelScope.launch {
            val maxOrder = backlogItems.value.maxOfOrNull { it.orderIndex } ?: -1
            val item = BacklogItem(
                gameId = game.id,
                title = game.title,
                developer = game.developer,
                genre = game.genre,
                platform = game.platforms,
                iconEmoji = game.iconEmoji,
                coverGradientStart = game.coverGradientStart,
                coverGradientEnd = game.coverGradientEnd,
                status = initialStatus,
                priority = priority,
                orderIndex = maxOrder + 1,
                notes = notes
            )
            repository.addBacklogItem(item)
        }
    }

    fun addCustomBacklogItem(
        title: String,
        developer: String = "",
        genre: String = "Geral",
        platform: String = "PC",
        priority: String = "Média",
        notes: String = "",
        iconEmoji: String = "🎮",
        status: BacklogStatus = BacklogStatus.NEXT_UP
    ) {
        viewModelScope.launch {
            val maxOrder = backlogItems.value.maxOfOrNull { it.orderIndex } ?: -1
            val item = BacklogItem(
                gameId = 0L,
                title = title,
                developer = developer,
                genre = genre,
                platform = platform,
                iconEmoji = iconEmoji,
                coverGradientStart = "#6750A4",
                coverGradientEnd = "#EADDFF",
                status = status,
                priority = priority,
                orderIndex = maxOrder + 1,
                notes = notes
            )
            repository.addBacklogItem(item)
        }
    }

    fun setBacklogStatus(itemId: Long, newStatus: BacklogStatus) {
        viewModelScope.launch {
            repository.updateBacklogStatus(itemId, newStatus)
        }
    }

    fun moveBacklogItemUp(item: BacklogItem) {
        viewModelScope.launch {
            repository.moveBacklogItem(backlogItems.value, item, moveUp = true)
        }
    }

    fun moveBacklogItemDown(item: BacklogItem) {
        viewModelScope.launch {
            repository.moveBacklogItem(backlogItems.value, item, moveUp = false)
        }
    }

    fun deleteBacklogItem(itemId: Long) {
        viewModelScope.launch {
            repository.deleteBacklogItem(itemId)
        }
    }

    fun updateBacklogItem(item: BacklogItem) {
        viewModelScope.launch {
            repository.updateBacklogItem(item)
        }
    }

    // Google Authentication Functions
    fun signInWithGoogle(context: android.content.Context, webClientId: String? = null) {
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authMessage.value = null
            val authManager = GoogleAuthManager(context)
            val result = authManager.signInWithGoogle(webClientId)
            result.onSuccess { profile ->
                _currentUser.value = profile
                _authMessage.value = "Login realizado com sucesso! Bem-vindo, ${profile.displayName}."
            }.onFailure { err ->
                _authMessage.value = "Não foi possível conectar com o Google: ${err.localizedMessage ?: "Tente novamente"}"
            }
            _isAuthLoading.value = false
        }
    }

    fun signInWithGoogleDirect(
        name: String = "Gamer Google",
        email: String = "gamer@gmail.com",
        gamerTag: String = "@gamer_pro"
    ) {
        val user = UserProfile(
            id = "google_" + System.currentTimeMillis(),
            displayName = name.ifBlank { "Gamer Google" },
            email = email.ifBlank { "gamer@gmail.com" },
            gamerTag = gamerTag.ifBlank { "@gamer_pro" },
            isGoogleUser = true,
            joinedDate = "2026",
            gamerLevel = 15,
            gamerTitle = "Explorador Lendário",
            favoriteGenre = "Multiplataforma"
        )
        _currentUser.value = user
        _authMessage.value = "Login com Google realizado como ${user.displayName}!"
    }

    fun signOut() {
        val prevName = _currentUser.value?.displayName ?: "Usuário"
        _currentUser.value = null
        _authMessage.value = "Você saiu da sua conta Google ($prevName)."
    }

    fun clearAuthMessage() {
        _authMessage.value = null
    }

    // Chat Functions
    fun selectChatChannel(channelId: String) {
        _selectedChatChannel.value = channelId
    }

    fun setReplyingTo(message: ChatMessage?) {
        _replyingToMessage.value = message
    }

    fun setSelectedChatGameMention(game: Game?) {
        _selectedChatGameMention.value = game
    }

    fun sendChatMessage(
        text: String,
        customAuthor: String? = null,
        customTag: String? = null,
        gameMention: Game? = null
    ) {
        if (text.isBlank()) return
        val currentProfile = _currentUser.value
        val author = customAuthor ?: currentProfile?.displayName ?: "Gamer Anônimo"
        val tag = customTag ?: currentProfile?.gamerTag ?: "@gamer"
        val email = currentProfile?.email ?: ""
        val isGoogle = currentProfile?.isGoogleUser ?: false
        val game = gameMention ?: _selectedChatGameMention.value
        val reply = _replyingToMessage.value

        val avatarColors = listOf(
            0xFF00E5FF,
            0xFF7C3AED,
            0xFFEC4899,
            0xFF10B981,
            0xFFF59E0B,
            0xFF8B5CF6,
            0xFF06B6D4
        )
        val color = avatarColors[kotlin.math.abs((author + tag).hashCode()) % avatarColors.size]

        val message = ChatMessage(
            channelId = _selectedChatChannel.value,
            senderName = author,
            senderTag = tag,
            senderEmail = email,
            isGoogleUser = isGoogle,
            avatarColor = color,
            messageText = text.trim(),
            timestamp = System.currentTimeMillis(),
            gameMentionTitle = game?.title,
            gameMentionId = game?.id,
            replyToSenderName = reply?.senderName,
            replyToText = reply?.messageText?.take(60)
        )

        viewModelScope.launch {
            repository.sendChatMessage(message)
            _replyingToMessage.value = null
            _selectedChatGameMention.value = null
        }
    }

    fun toggleLikeChatMessage(message: ChatMessage) {
        viewModelScope.launch {
            repository.toggleLikeChatMessage(message.id, message.isLikedByMe)
        }
    }

    fun deleteChatMessage(messageId: Long) {
        viewModelScope.launch {
            repository.deleteChatMessage(messageId)
        }
    }
}
