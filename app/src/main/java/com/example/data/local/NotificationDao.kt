package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.NotificationItem
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {
    @Query("SELECT * FROM release_notifications ORDER BY daysRemaining ASC")
    fun getAllNotifications(): Flow<List<NotificationItem>>

    @Query("SELECT * FROM release_notifications WHERE isEnabled = 1 ORDER BY daysRemaining ASC")
    fun getActiveNotifications(): Flow<List<NotificationItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(item: NotificationItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(items: List<NotificationItem>)

    @Query("UPDATE release_notifications SET isEnabled = :isEnabled WHERE gameId = :gameId")
    suspend fun toggleNotification(gameId: Long, isEnabled: Boolean)

    @Query("SELECT COUNT(*) FROM release_notifications")
    suspend fun getNotificationCount(): Int
}
