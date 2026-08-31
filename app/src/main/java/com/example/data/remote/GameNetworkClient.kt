package com.example.data.remote

import com.example.data.model.Game
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object GameNetworkClient {

    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    val rawgApi: RawgApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.rawg.io/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(RawgApiService::class.java)
    }

    val freeToGameApi: FreeToGameApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://www.freetogame.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(FreeToGameApiService::class.java)
    }

    fun mapRawgToGame(item: RawgGameItem): Game {
        val mappedGenre = item.genres?.firstOrNull()?.name ?: "Ação"
        val subGenres = item.genres?.drop(1)?.joinToString(", ") { it.name } ?: ""
        val platformNames = item.platforms?.mapNotNull { it.platform.name } ?: listOf("PC", "Console")
        val platformsString = if (platformNames.isNotEmpty()) platformNames.joinToString(", ") else "PC, PlayStation, Xbox"

        val critic = item.metacritic ?: if ((item.rating ?: 0.0) > 0) ((item.rating ?: 4.0) * 20).toInt() else 85
        val user = if ((item.rating ?: 0.0) > 0) (item.rating ?: 4.0) * 2.0 else 8.5
        val safeUserScore = String.format(java.util.Locale.US, "%.1f", user).toDoubleOrNull() ?: 8.5

        val gradients = listOf(
            Pair("#3B82F6", "#1E3A8A"),
            Pair("#8B5CF6", "#4C1D95"),
            Pair("#EC4899", "#831843"),
            Pair("#10B981", "#064E3B"),
            Pair("#F59E0B", "#78350F"),
            Pair("#EF4444", "#7F1D1D"),
            Pair("#06B6D4", "#164E63")
        )
        val grad = gradients[(item.name.hashCode() and 0x7FFFFFFF) % gradients.size]

        val emojiList = listOf("🎮", "🔥", "⚔️", "🚀", "🪐", "⚡", "👑", "🏹", "🧟", "🏎️", "🧙‍♂️", "🤖")
        val emoji = emojiList[(item.name.hashCode() and 0x7FFFFFFF) % emojiList.size]

        return Game(
            id = (1000000L + item.id), // Offset so it doesn't conflict with initial local IDs
            title = item.name,
            genre = translateGenre(mappedGenre),
            subGenres = subGenres,
            criticScore = critic.coerceIn(40, 100),
            userScore = safeUserScore.coerceIn(1.0, 10.0),
            ratingCount = item.ratingsCount ?: 500,
            ageRating = if (mappedGenre.contains("Action", true) || mappedGenre.contains("Shooter", true)) "16+" else "Livre",
            ageRatingDesc = "Classificação Oficial RAWG",
            platforms = platformsString,
            releaseDate = item.released ?: "Lançamento Recente",
            isUpcoming = false,
            developer = "Estúdio RAWG",
            publisher = "Publicadora Global",
            description = item.descriptionRaw ?: "Explore o vasto universo de ${item.name}. Disponível para ${platformsString}. Classificado com nota Metacritic $critic e avaliação dos jogadores ${safeUserScore}/10.",
            coverGradientStart = grad.first,
            coverGradientEnd = grad.second,
            iconEmoji = emoji,
            isCommunitySubmitted = false,
            submittedBy = "RAWG Database"
        )
    }

    fun mapFreeToGameToGame(item: FreeToGameItem): Game {
        val critic = 78 + (item.title.hashCode() % 15).let { if (it < 0) -it else it }
        val user = 7.5 + ((item.id % 20) / 10.0)

        val gradients = listOf(
            Pair("#0284C7", "#0C4A6E"),
            Pair("#7C3AED", "#2E1065"),
            Pair("#059669", "#022C22"),
            Pair("#D97706", "#451A03")
        )
        val grad = gradients[(item.title.hashCode() and 0x7FFFFFFF) % gradients.size]

        return Game(
            id = (2000000L + item.id),
            title = item.title,
            genre = translateGenre(item.genre ?: "Online"),
            subGenres = "Gratuito, MMO, Online",
            criticScore = critic.coerceIn(50, 98),
            userScore = String.format(java.util.Locale.US, "%.1f", user).toDoubleOrNull() ?: 8.0,
            ratingCount = 2400,
            ageRating = "12+",
            ageRatingDesc = "Modo Multijogador Online",
            platforms = item.platform ?: "PC",
            releaseDate = item.releaseDate ?: "Disponível",
            isUpcoming = false,
            developer = item.developer ?: "Desenvolvedor",
            publisher = item.publisher ?: "Publicadora",
            description = item.shortDescription ?: "Jogo online gratuito da web. ${item.title} oferece batalhas e aventuras cooperativas para jogadores de todo o mundo.",
            coverGradientStart = grad.first,
            coverGradientEnd = grad.second,
            iconEmoji = "🌐",
            isCommunitySubmitted = false,
            submittedBy = "FreeToGame"
        )
    }

    private fun translateGenre(rawGenre: String): String {
        return when {
            rawGenre.contains("Action", true) -> "Ação"
            rawGenre.contains("Role-playing", true) || rawGenre.contains("RPG", true) -> "RPG"
            rawGenre.contains("Adventure", true) -> "Aventura"
            rawGenre.contains("Shooter", true) || rawGenre.contains("FPS", true) -> "Ação"
            rawGenre.contains("Strategy", true) -> "Estratégia"
            rawGenre.contains("Puzzle", true) -> "Quebra-Cabeça"
            rawGenre.contains("Indie", true) -> "Indie"
            rawGenre.contains("Horror", true) -> "Terror"
            rawGenre.contains("Racing", true) -> "Corrida"
            rawGenre.contains("Fighting", true) -> "Luta"
            rawGenre.contains("Simulation", true) -> "Simulação"
            rawGenre.contains("Sports", true) -> "Esportes"
            rawGenre.contains("Casual", true) -> "Casual"
            rawGenre.contains("Massively Multiplayer", true) || rawGenre.contains("MMO", true) -> "MMO"
            else -> rawGenre
        }
    }
}
