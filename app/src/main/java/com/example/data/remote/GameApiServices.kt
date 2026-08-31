package com.example.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface RawgApiService {
    @GET("api/games")
    suspend fun getGames(
        @Query("key") apiKey: String = "c542e67aec3a4340908f9de9e86038af",
        @Query("search") search: String? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 40,
        @Query("ordering") ordering: String? = "-rating",
        @Query("genres") genres: String? = null,
        @Query("platforms") platforms: String? = null
    ): RawgResponse

    @GET("api/games")
    suspend fun getTopGames(
        @Query("key") apiKey: String = "c542e67aec3a4340908f9de9e86038af",
        @Query("ordering") ordering: String = "-metacritic",
        @Query("page_size") pageSize: Int = 40,
        @Query("page") page: Int = 1
    ): RawgResponse
}

interface FreeToGameApiService {
    @GET("api/games")
    suspend fun getFreeGames(
        @Query("category") category: String? = null,
        @Query("platform") platform: String? = null,
        @Query("sort-by") sortBy: String? = "popularity"
    ): List<FreeToGameItem>
}
