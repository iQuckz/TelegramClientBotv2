package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE botId = :botId AND chatId = :chatId ORDER BY timestamp ASC")
    fun getMessagesForChat(botId: Int, chatId: Long): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE botId = :botId AND chatId = :chatId AND messageId = :messageId LIMIT 1")
    suspend fun getMessageByTelegramId(botId: Int, chatId: Long, messageId: Long): MessageEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMessage(message: MessageEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMessages(messages: List<MessageEntity>)

    @Query("DELETE FROM messages WHERE botId = :botId AND chatId = :chatId")
    suspend fun deleteMessagesForChat(botId: Int, chatId: Long)

    @Query("DELETE FROM messages WHERE botId = :botId")
    suspend fun deleteMessagesForBot(botId: Int)

    @Query("SELECT * FROM messages WHERE botId = :botId AND chatId = :chatId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestMessageForChat(botId: Int, chatId: Long): MessageEntity?
}
