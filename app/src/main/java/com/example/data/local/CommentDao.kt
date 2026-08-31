package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.Comment
import kotlinx.coroutines.flow.Flow

@Dao
interface CommentDao {
    @Query("SELECT * FROM comments WHERE gameId = :gameId ORDER BY isOfficialReview DESC, timestamp DESC")
    fun getCommentsForGame(gameId: Long): Flow<List<Comment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: Comment): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComments(comments: List<Comment>)

    @Query("UPDATE comments SET likes = likes + 1 WHERE id = :commentId")
    suspend fun likeComment(commentId: Long)

    @Query("DELETE FROM comments WHERE id = :commentId")
    suspend fun deleteComment(commentId: Long)

    @Query("SELECT COUNT(*) FROM comments WHERE gameId = :gameId")
    fun getCommentCountForGame(gameId: Long): Flow<Int>
}
