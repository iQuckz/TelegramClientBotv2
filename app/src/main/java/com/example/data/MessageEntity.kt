package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "messages",
    indices = [
        Index(value = ["botId", "chatId"]),
        Index(value = ["botId", "chatId", "messageId"], unique = true) // prevent duplicate messages
    ]
)
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val messageId: Long,
    val botId: Int,
    val chatId: Long,
    val senderId: Long,
    val senderFirstName: String,
    val senderLastName: String?,
    val senderUsername: String?,
    val isFromMe: Boolean,
    val text: String?,
    val timestamp: Long, // in milliseconds
    val replyToMessageId: Long?,
    val mediaType: String, // "text", "photo", "sticker", "voice", "document"
    val mediaFileId: String?,
    val mediaFilePath: String?,
    val caption: String?
)
