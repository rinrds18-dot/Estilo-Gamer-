package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class RawgResponse(
    @Json(name = "count") val count: Int? = null,
    @Json(name = "next") val next: String? = null,
    @Json(name = "previous") val previous: String? = null,
    @Json(name = "results") val results: List<RawgGameItem>? = null
)

@JsonClass(generateAdapter = true)
data class RawgGameItem(
    @Json(name = "id") val id: Long,
    @Json(name = "slug") val slug: String? = null,
    @Json(name = "name") val name: String,
    @Json(name = "released") val released: String? = null,
    @Json(name = "background_image") val backgroundImage: String? = null,
    @Json(name = "rating") val rating: Double? = null,
    @Json(name = "rating_top") val ratingTop: Int? = null,
    @Json(name = "ratings_count") val ratingsCount: Int? = null,
    @Json(name = "metacritic") val metacritic: Int? = null,
    @Json(name = "genres") val genres: List<RawgGenreItem>? = null,
    @Json(name = "platforms") val platforms: List<RawgPlatformWrapper>? = null,
    @Json(name = "short_screenshots") val shortScreenshots: List<RawgScreenshotItem>? = null,
    @Json(name = "description_raw") val descriptionRaw: String? = null
)

@JsonClass(generateAdapter = true)
data class RawgGenreItem(
    @Json(name = "id") val id: Int? = null,
    @Json(name = "name") val name: String,
    @Json(name = "slug") val slug: String? = null
)

@JsonClass(generateAdapter = true)
data class RawgPlatformWrapper(
    @Json(name = "platform") val platform: RawgPlatformItem
)

@JsonClass(generateAdapter = true)
data class RawgPlatformItem(
    @Json(name = "id") val id: Int? = null,
    @Json(name = "name") val name: String,
    @Json(name = "slug") val slug: String? = null
)

@JsonClass(generateAdapter = true)
data class RawgScreenshotItem(
    @Json(name = "id") val id: Long? = null,
    @Json(name = "image") val image: String
)

@JsonClass(generateAdapter = true)
data class FreeToGameItem(
    @Json(name = "id") val id: Long,
    @Json(name = "title") val title: String,
    @Json(name = "thumbnail") val thumbnail: String? = null,
    @Json(name = "short_description") val shortDescription: String? = null,
    @Json(name = "game_url") val gameUrl: String? = null,
    @Json(name = "genre") val genre: String? = null,
    @Json(name = "platform") val platform: String? = null,
    @Json(name = "publisher") val publisher: String? = null,
    @Json(name = "developer") val developer: String? = null,
    @Json(name = "release_date") val releaseDate: String? = null
)
