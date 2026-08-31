package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Game
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM games ORDER BY id ASC")
    fun getAllGames(): Flow<List<Game>>

    @Query("SELECT * FROM games WHERE id = :id")
    fun getGameById(id: Long): Flow<Game?>

    @Query("SELECT * FROM games WHERE id = :id")
    suspend fun getGameByIdDirect(id: Long): Game?

    @Query("SELECT * FROM games WHERE isUpcoming = 0 ORDER BY criticScore DESC")
    fun getTopCriticGames(): Flow<List<Game>>

    @Query("SELECT * FROM games WHERE isUpcoming = 0 ORDER BY userScore DESC")
    fun getTopUserRatedGames(): Flow<List<Game>>

    @Query("SELECT * FROM games WHERE isUpcoming = 0 ORDER BY userScore ASC, criticScore ASC")
    fun getWorstRatedGames(): Flow<List<Game>>

    @Query("SELECT * FROM games WHERE isUpcoming = 1 ORDER BY id ASC")
    fun getUpcomingGames(): Flow<List<Game>>

    @Query("SELECT COUNT(*) FROM games")
    suspend fun getGameCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGame(game: Game): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGames(games: List<Game>)

    @Update
    suspend fun updateGame(game: Game)

    @Query("DELETE FROM games WHERE id = :id")
    suspend fun deleteGame(id: Long)
}
