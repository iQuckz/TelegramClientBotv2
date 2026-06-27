package com.example.data

import androidx.room.Entity

@Entity(
    tableName = "chats",
    primaryKeys = ["botId", "chatId"]
)
data class ChatEntity(
    val botId: Int,
    val chatId: Long,
    val title: String,
    val username: String?,
    val lastMessageText: String?,
    val lastMessageTime: Long,
    val unreadCount: Int = 0
)
