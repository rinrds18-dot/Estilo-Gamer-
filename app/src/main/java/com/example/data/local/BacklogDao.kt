package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.BacklogItem
import com.example.data.model.BacklogStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface BacklogDao {
    @Query("SELECT * FROM backlog_items ORDER BY orderIndex ASC, addedAt DESC")
    fun getAllBacklogItems(): Flow<List<BacklogItem>>

    @Query("SELECT * FROM backlog_items WHERE id = :id")
    suspend fun getBacklogItemById(id: Long): BacklogItem?

    @Query("SELECT * FROM backlog_items WHERE gameId = :gameId LIMIT 1")
    suspend fun getBacklogItemByGameId(gameId: Long): BacklogItem?

    @Query("SELECT COUNT(*) FROM backlog_items")
    suspend fun getBacklogCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBacklogItem(item: BacklogItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBacklogItems(items: List<BacklogItem>)

    @Update
    suspend fun updateBacklogItem(item: BacklogItem)

    @Delete
    suspend fun deleteBacklogItem(item: BacklogItem)

    @Query("DELETE FROM backlog_items WHERE id = :id")
    suspend fun deleteBacklogItemById(id: Long)

    @Query("UPDATE backlog_items SET status = :newStatus WHERE id = :id")
    suspend fun updateStatus(id: Long, newStatus: BacklogStatus)

    @Query("UPDATE backlog_items SET orderIndex = :newOrder WHERE id = :id")
    suspend fun updateOrderIndex(id: Long, newOrder: Int)
}
