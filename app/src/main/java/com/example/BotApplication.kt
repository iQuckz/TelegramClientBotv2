package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.BotRepository

class BotApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { BotRepository(database.botDao(), database.chatDao(), database.messageDao()) }
}
