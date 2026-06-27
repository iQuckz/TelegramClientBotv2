package com.example.data

import android.util.Log
import com.example.api.RetrofitClient
import com.example.api.TelegramMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class BotRepository(
    private val botDao: BotDao,
    private val chatDao: ChatDao,
    private val messageDao: MessageDao
) {
    private val api = RetrofitClient.api

    val allBots: Flow<List<BotEntity>> = botDao.getAllBots()

    fun getChatsForBot(botId: Int): Flow<List<ChatEntity>> = chatDao.getChatsForBot(botId)

    fun getMessagesForChat(botId: Int, chatId: Long): Flow<List<MessageEntity>> =
        messageDao.getMessagesForChat(botId, chatId)

    suspend fun getBotById(id: Int): BotEntity? = botDao.getBotById(id)

    /**
     * Verifies the Telegram Bot Token using getMe, and saves it to the database if valid.
     */
    suspend fun addBot(token: String): Result<BotEntity> = withContext(Dispatchers.IO) {
        try {
            val response = api.getMe(token)
            if (response.ok && response.result != null) {
                val user = response.result
                val existing = botDao.getBotByToken(token)
                if (existing != null) {
                    return@withContext Result.failure(Exception("This bot is already added!"))
                }
                val bot = BotEntity(
                    token = token,
                    firstName = user.firstName,
                    username = user.username ?: "bot"
                )
                val id = botDao.insertBot(bot)
                Result.success(bot.copy(id = id.toInt()))
            } else {
                Result.failure(Exception(response.description ?: "Invalid bot token"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteBot(bot: BotEntity) = withContext(Dispatchers.IO) {
        botDao.deleteBot(bot)
        chatDao.deleteChatsForBot(bot.id)
        messageDao.deleteMessagesForBot(bot.id)
    }

    suspend fun clearUnread(botId: Int, chatId: Long) = withContext(Dispatchers.IO) {
        chatDao.clearUnread(botId, chatId)
    }

    /**
     * Polls the Telegram Bot API for new updates and processes them.
     */
    suspend fun pollUpdates(botId: Int): Result<Int> = withContext(Dispatchers.IO) {
        val bot = botDao.getBotById(botId) ?: return@withContext Result.failure(Exception("Bot not found"))
        try {
            val response = api.getUpdates(
                token = bot.token,
                offset = if (bot.lastUpdateId > 0) bot.lastUpdateId + 1 else null,
                timeout = 10
            )

            if (!response.ok || response.result == null) {
                return@withContext Result.failure(Exception(response.description ?: "Polling failed"))
            }

            val updates = response.result
            if (updates.isEmpty()) {
                return@withContext Result.success(0)
            }

            var maxUpdateId = bot.lastUpdateId

            for (update in updates) {
                if (update.updateId > maxUpdateId) {
                    maxUpdateId = update.updateId
                }

                val msg = update.message ?: update.editedMessage ?: continue

                // 1. Classify media type
                var mediaType = "text"
                var mediaFileId: String? = null
                var mediaFilePath: String? = null
                var textContent = msg.text

                if (msg.photo != null && msg.photo.isNotEmpty()) {
                    mediaType = "photo"
                    mediaFileId = msg.photo.last().fileId // Get highest resolution
                } else if (msg.sticker != null) {
                    mediaType = "sticker"
                    mediaFileId = msg.sticker.fileId
                    textContent = msg.sticker.emoji ?: "🎨 Sticker"
                } else if (msg.voice != null) {
                    mediaType = "voice"
                    mediaFileId = msg.voice.fileId
                } else if (msg.document != null) {
                    mediaType = "document"
                    mediaFileId = msg.document.fileId
                    textContent = msg.document.fileName ?: "📁 Document"
                }

                // 2. Query file path from Telegram if it contains a file ID
                if (mediaFileId != null) {
                    try {
                        val fileResponse = api.getFile(bot.token, mediaFileId)
                        if (fileResponse.ok && fileResponse.result?.filePath != null) {
                            mediaFilePath = fileResponse.result.filePath
                        }
                    } catch (e: Exception) {
                        Log.e("BotRepository", "Error getting file path: ${e.message}")
                    }
                }

                // 3. Determine sender details
                val senderId = msg.from?.id ?: 0L
                val senderFirstName = msg.from?.firstName ?: "User"
                val senderLastName = msg.from?.lastName
                val senderUsername = msg.from?.username

                // Is message from bot itself (sent from somewhere else)?
                val isFromMe = msg.from?.isBot == true && msg.from.username == bot.username

                val messageEntity = MessageEntity(
                    messageId = msg.messageId,
                    botId = bot.id,
                    chatId = msg.chat.id,
                    senderId = senderId,
                    senderFirstName = senderFirstName,
                    senderLastName = senderLastName,
                    senderUsername = senderUsername,
                    isFromMe = isFromMe,
                    text = textContent,
                    timestamp = msg.date * 1000L, // convert to millis
                    replyToMessageId = msg.replyToMessage?.messageId,
                    mediaType = mediaType,
                    mediaFileId = mediaFileId,
                    mediaFilePath = mediaFilePath,
                    caption = msg.caption
                )

                // 4. Save message (ignore if duplicate)
                val insertedRowId = messageDao.insertMessage(messageEntity)

                // 5. Save/Update Chat session
                val currentChat = chatDao.getChat(bot.id, msg.chat.id)
                val newUnread = if (isFromMe) 0 else (currentChat?.unreadCount ?: 0) + (if (insertedRowId != -1L) 1 else 0)

                val chatSummaryText = when (mediaType) {
                    "photo" -> "🖼 Photo"
                    "sticker" -> "${msg.sticker?.emoji ?: ""} Sticker"
                    "voice" -> "🎵 Voice note"
                    "document" -> "📁 Document"
                    else -> textContent ?: "Message"
                }

                val chatEntity = ChatEntity(
                    botId = bot.id,
                    chatId = msg.chat.id,
                    title = msg.chat.displayName,
                    username = msg.chat.username,
                    lastMessageText = chatSummaryText,
                    lastMessageTime = msg.date * 1000L,
                    unreadCount = newUnread
                )
                chatDao.insertChat(chatEntity)
            }

            // Save last active and update ID
            botDao.updateBot(bot.copy(
                lastActiveTime = System.currentTimeMillis(),
                lastUpdateId = maxUpdateId
            ))

            Result.success(updates.size)
        } catch (e: Exception) {
            Log.e("BotRepository", "Error in pollUpdates: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Sends a text message from the Bot to the specified Chat.
     */
    suspend fun sendTextMessage(
        botId: Int,
        chatId: Long,
        text: String,
        replyToMessageId: Long? = null
    ): Result<MessageEntity> = withContext(Dispatchers.IO) {
        val bot = botDao.getBotById(botId) ?: return@withContext Result.failure(Exception("Bot not found"))
        try {
            val response = api.sendMessage(
                token = bot.token,
                chatId = chatId,
                text = text,
                replyToMessageId = replyToMessageId
            )

            if (response.ok && response.result != null) {
                val msg = response.result
                val messageEntity = MessageEntity(
                    messageId = msg.messageId,
                    botId = bot.id,
                    chatId = chatId,
                    senderId = 0L, // system
                    senderFirstName = bot.firstName,
                    senderLastName = null,
                    senderUsername = bot.username,
                    isFromMe = true,
                    text = text,
                    timestamp = msg.date * 1000L,
                    replyToMessageId = replyToMessageId,
                    mediaType = "text",
                    mediaFileId = null,
                    mediaFilePath = null,
                    caption = null
                )

                messageDao.insertMessage(messageEntity)

                // Update Chat summary
                val currentChat = chatDao.getChat(bot.id, chatId)
                val chatEntity = ChatEntity(
                    botId = bot.id,
                    chatId = chatId,
                    title = currentChat?.title ?: "Chat $chatId",
                    username = currentChat?.username,
                    lastMessageText = text,
                    lastMessageTime = msg.date * 1000L,
                    unreadCount = 0
                )
                chatDao.insertChat(chatEntity)

                Result.success(messageEntity)
            } else {
                Result.failure(Exception(response.description ?: "Failed to send message"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sends a sticker from the Bot to the specified Chat.
     */
    suspend fun sendStickerMessage(
        botId: Int,
        chatId: Long,
        stickerFileId: String,
        replyToMessageId: Long? = null
    ): Result<MessageEntity> = withContext(Dispatchers.IO) {
        val bot = botDao.getBotById(botId) ?: return@withContext Result.failure(Exception("Bot not found"))
        try {
            val response = api.sendSticker(
                token = bot.token,
                chatId = chatId,
                stickerFileId = stickerFileId,
                replyToMessageId = replyToMessageId
            )

            if (response.ok && response.result != null) {
                val msg = response.result
                val messageEntity = MessageEntity(
                    messageId = msg.messageId,
                    botId = bot.id,
                    chatId = chatId,
                    senderId = 0L,
                    senderFirstName = bot.firstName,
                    senderLastName = null,
                    senderUsername = bot.username,
                    isFromMe = true,
                    text = "🎨 Sticker",
                    timestamp = msg.date * 1000L,
                    replyToMessageId = replyToMessageId,
                    mediaType = "sticker",
                    mediaFileId = stickerFileId,
                    mediaFilePath = msg.sticker?.fileId, // standard sticker mapping
                    caption = null
                )

                messageDao.insertMessage(messageEntity)

                // Update Chat summary
                val currentChat = chatDao.getChat(bot.id, chatId)
                val chatEntity = ChatEntity(
                    botId = bot.id,
                    chatId = chatId,
                    title = currentChat?.title ?: "Chat $chatId",
                    username = currentChat?.username,
                    lastMessageText = "🎨 Sticker",
                    lastMessageTime = msg.date * 1000L,
                    unreadCount = 0
                )
                chatDao.insertChat(chatEntity)

                Result.success(messageEntity)
            } else {
                Result.failure(Exception(response.description ?: "Failed to send sticker"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
