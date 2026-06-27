package com.example.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TelegramResponse<T>(
    @Json(name = "ok") val ok: Boolean,
    @Json(name = "result") val result: T?,
    @Json(name = "description") val description: String? = null
)

@JsonClass(generateAdapter = true)
data class User(
    @Json(name = "id") val id: Long,
    @Json(name = "is_bot") val isBot: Boolean,
    @Json(name = "first_name") val firstName: String,
    @Json(name = "last_name") val lastName: String? = null,
    @Json(name = "username") val username: String? = null
)

@JsonClass(generateAdapter = true)
data class Chat(
    @Json(name = "id") val id: Long,
    @Json(name = "type") val type: String,
    @Json(name = "title") val title: String? = null,
    @Json(name = "username") val username: String? = null,
    @Json(name = "first_name") val firstName: String? = null,
    @Json(name = "last_name") val lastName: String? = null
) {
    val displayName: String
        get() = title ?: listOfNotNull(firstName, lastName).joinToString(" ").ifEmpty { username ?: "Chat $id" }
}

@JsonClass(generateAdapter = true)
data class PhotoSize(
    @Json(name = "file_id") val fileId: String,
    @Json(name = "file_unique_id") val fileUniqueId: String,
    @Json(name = "width") val width: Int,
    @Json(name = "height") val height: Int,
    @Json(name = "file_size") val fileSize: Int? = null
)

@JsonClass(generateAdapter = true)
data class Sticker(
    @Json(name = "file_id") val fileId: String,
    @Json(name = "file_unique_id") val fileUniqueId: String,
    @Json(name = "width") val width: Int,
    @Json(name = "height") val height: Int,
    @Json(name = "emoji") val emoji: String? = null,
    @Json(name = "set_name") val setName: String? = null
)

@JsonClass(generateAdapter = true)
data class Voice(
    @Json(name = "file_id") val fileId: String,
    @Json(name = "file_unique_id") val fileUniqueId: String,
    @Json(name = "duration") val duration: Int,
    @Json(name = "mime_type") val mimeType: String? = null
)

@JsonClass(generateAdapter = true)
data class Document(
    @Json(name = "file_id") val fileId: String,
    @Json(name = "file_name") val fileName: String? = null,
    @Json(name = "mime_type") val mimeType: String? = null,
    @Json(name = "file_size") val fileSize: Int? = null
)

@JsonClass(generateAdapter = true)
data class TelegramMessage(
    @Json(name = "message_id") val messageId: Long,
    @Json(name = "from") val from: User? = null,
    @Json(name = "chat") val chat: Chat,
    @Json(name = "date") val date: Long,
    @Json(name = "text") val text: String? = null,
    @Json(name = "reply_to_message") val replyToMessage: TelegramMessage? = null,
    @Json(name = "photo") val photo: List<PhotoSize>? = null,
    @Json(name = "sticker") val sticker: Sticker? = null,
    @Json(name = "voice") val voice: Voice? = null,
    @Json(name = "document") val document: Document? = null,
    @Json(name = "caption") val caption: String? = null
)

@JsonClass(generateAdapter = true)
data class Update(
    @Json(name = "update_id") val updateId: Long,
    @Json(name = "message") val message: TelegramMessage? = null,
    @Json(name = "edited_message") val editedMessage: TelegramMessage? = null
)

@JsonClass(generateAdapter = true)
data class TelegramFile(
    @Json(name = "file_id") val fileId: String,
    @Json(name = "file_unique_id") val fileUniqueId: String,
    @Json(name = "file_size") val fileSize: Int? = null,
    @Json(name = "file_path") val filePath: String? = null
)
