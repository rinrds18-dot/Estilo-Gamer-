package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.model.BacklogItem
import com.example.data.model.ChatMessage
import com.example.data.model.Comment
import com.example.data.model.Game
import com.example.data.model.NotificationItem
import com.example.data.model.UserLibraryItem

@Database(
    entities = [
        Game::class,
        Comment::class,
        UserLibraryItem::class,
        NotificationItem::class,
        BacklogItem::class,
        ChatMessage::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class GameDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao
    abstract fun commentDao(): CommentDao
    abstract fun userLibraryDao(): UserLibraryDao
    abstract fun notificationDao(): NotificationDao
    abstract fun backlogDao(): BacklogDao
    abstract fun chatMessageDao(): ChatMessageDao

    companion object {
        @Volatile
        private var INSTANCE: GameDatabase? = null

        fun getDatabase(context: Context): GameDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    "gameverse_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
