package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("SELECT * FROM chats WHERE botId = :botId ORDER BY lastMessageTime DESC")
    fun getChatsForBot(botId: Int): Flow<List<ChatEntity>>

    @Query("SELECT * FROM chats WHERE botId = :botId AND chatId = :chatId LIMIT 1")
    suspend fun getChat(botId: Int, chatId: Long): ChatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChat(chat: ChatEntity)

    @Update
    suspend fun updateChat(chat: ChatEntity)

    @Query("DELETE FROM chats WHERE botId = :botId")
    suspend fun deleteChatsForBot(botId: Int)

    @Query("DELETE FROM chats WHERE botId = :botId AND chatId = :chatId")
    suspend fun deleteChat(botId: Int, chatId: Long)

    @Query("UPDATE chats SET unreadCount = 0 WHERE botId = :botId AND chatId = :chatId")
    suspend fun clearUnread(botId: Int, chatId: Long)
}
