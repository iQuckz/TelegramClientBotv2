package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bots",
    indices = [Index(value = ["token"], unique = true)]
)
data class BotEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val token: String,
    val firstName: String,
    val username: String,
    val lastActiveTime: Long = System.currentTimeMillis(),
    val isPollingActive: Boolean = true,
    val lastUpdateId: Long = 0
)
