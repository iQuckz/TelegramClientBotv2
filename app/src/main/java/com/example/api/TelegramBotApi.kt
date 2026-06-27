package com.example.api

import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface TelegramBotApi {

    @GET("bot{token}/getMe")
    suspend fun getMe(
        @Path("token") token: String
    ): TelegramResponse<User>

    @GET("bot{token}/getUpdates")
    suspend fun getUpdates(
        @Path("token") token: String,
        @Query("offset") offset: Long? = null,
        @Query("limit") limit: Int? = null,
        @Query("timeout") timeout: Int? = null
    ): TelegramResponse<List<Update>>

    @POST("bot{token}/sendMessage")
    suspend fun sendMessage(
        @Path("token") token: String,
        @Query("chat_id") chatId: Long,
        @Query("text") text: String,
        @Query("reply_to_message_id") replyToMessageId: Long? = null,
        @Query("parse_mode") parseMode: String? = "HTML"
    ): TelegramResponse<TelegramMessage>

    @POST("bot{token}/sendSticker")
    suspend fun sendSticker(
        @Path("token") token: String,
        @Query("chat_id") chatId: Long,
        @Query("sticker") stickerFileId: String,
        @Query("reply_to_message_id") replyToMessageId: Long? = null
    ): TelegramResponse<TelegramMessage>

    @GET("bot{token}/getFile")
    suspend fun getFile(
        @Path("token") token: String,
        @Query("file_id") fileId: String
    ): TelegramResponse<TelegramFile>
}
