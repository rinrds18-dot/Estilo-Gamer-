package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.UserLibraryItem
import kotlinx.coroutines.flow.Flow

@Dao
interface UserLibraryDao {
    @Query("SELECT * FROM user_library ORDER BY addedAt DESC")
    fun getAllLibraryItems(): Flow<List<UserLibraryItem>>

    @Query("SELECT * FROM user_library WHERE gameId = :gameId")
    fun getLibraryItem(gameId: Long): Flow<UserLibraryItem?>

    @Query("SELECT * FROM user_library WHERE gameId = :gameId")
    suspend fun getLibraryItemDirect(gameId: Long): UserLibraryItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveLibraryItem(item: UserLibraryItem)

    @Query("DELETE FROM user_library WHERE gameId = :gameId")
    suspend fun removeLibraryItem(gameId: Long)
}
