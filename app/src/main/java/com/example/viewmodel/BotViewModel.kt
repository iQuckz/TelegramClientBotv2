package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BotEntity
import com.example.data.BotRepository
import com.example.data.ChatEntity
import com.example.data.MessageEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BotViewModel(private val repository: BotRepository) : ViewModel() {

    // 1. All Bots
    val botsState: StateFlow<List<BotEntity>> = repository.allBots
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // 2. Active Bot Selection
    private val _selectedBot = MutableStateFlow<BotEntity?>(null)
    val selectedBot: StateFlow<BotEntity?> = _selectedBot.asStateFlow()

    // 3. Active Chat Selection inside Selected Bot
    private val _selectedChat = MutableStateFlow<ChatEntity?>(null)
    val selectedChat: StateFlow<ChatEntity?> = _selectedChat.asStateFlow()

    // 4. Reactive Chats for the Selected Bot
    @OptIn(ExperimentalCoroutinesApi::class)
    val chatsState: StateFlow<List<ChatEntity>> = selectedBot
        .flatMapLatest { bot ->
            if (bot != null) {
                repository.getChatsForBot(bot.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // 5. Reactive Messages for the Selected Chat
    @OptIn(ExperimentalCoroutinesApi::class)
    val messagesState: StateFlow<List<MessageEntity>> = selectedChat
        .flatMapLatest { chat ->
            val bot = selectedBot.value
            if (bot != null && chat != null) {
                repository.getMessagesForChat(bot.id, chat.chatId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // UI States
    private val _isAddingBot = MutableStateFlow(false)
    val isAddingBot = _isAddingBot.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    // Polling control
    private var pollingJob: Job? = null
    private val _isPolling = MutableStateFlow(false)
    val isPolling = _isPolling.asStateFlow()

    init {
        // Monitor active bot to start polling automatically
        viewModelScope.launch {
            selectedBot.collect { bot ->
                stopPolling()
                if (bot != null) {
                    startPolling(bot.id)
                }
            }
        }
    }

    fun selectBot(bot: BotEntity?) {
        _selectedBot.value = bot
        _selectedChat.value = null // reset active chat when switching bots
    }

    fun selectChat(chat: ChatEntity?) {
        _selectedChat.value = chat
        if (chat != null) {
            viewModelScope.launch {
                val bot = selectedBot.value
                if (bot != null) {
                    repository.clearUnread(bot.id, chat.chatId)
                }
            }
        }
    }

    fun addBot(token: String, onCompleted: (Boolean) -> Unit) {
        if (token.isBlank()) {
            _errorMessage.value = "Token cannot be empty!"
            onCompleted(false)
            return
        }
        viewModelScope.launch {
            _isAddingBot.value = true
            _errorMessage.value = null
            val result = repository.addBot(token.trim())
            _isAddingBot.value = false
            result.onSuccess { bot ->
                selectBot(bot)
                onCompleted(true)
            }.onFailure { error ->
                _errorMessage.value = error.message ?: "Failed to add bot. Please verify your token."
                onCompleted(false)
            }
        }
    }

    fun deleteBot(bot: BotEntity) {
        viewModelScope.launch {
            if (selectedBot.value?.id == bot.id) {
                selectBot(null)
            }
            repository.deleteBot(bot)
        }
    }

    fun sendMessage(text: String, replyToMessageId: Long? = null) {
        val bot = selectedBot.value ?: return
        val chat = selectedChat.value ?: return
        if (text.isBlank()) return

        viewModelScope.launch {
            val result = repository.sendTextMessage(bot.id, chat.chatId, text, replyToMessageId)
            result.onFailure { error ->
                _errorMessage.value = "Failed to send message: ${error.message}"
            }
        }
    }

    fun sendSticker(stickerFileId: String, replyToMessageId: Long? = null) {
        val bot = selectedBot.value ?: return
        val chat = selectedChat.value ?: return

        viewModelScope.launch {
            val result = repository.sendStickerMessage(bot.id, chat.chatId, stickerFileId, replyToMessageId)
            result.onFailure { error ->
                _errorMessage.value = "Failed to send sticker: ${error.message}"
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    private fun startPolling(botId: Int) {
        stopPolling()
        _isPolling.value = true
        pollingJob = viewModelScope.launch {
            while (true) {
                val result = repository.pollUpdates(botId)
                if (result.isSuccess) {
                    // Quick interval on success, or rely on long-poll block inside retrofit
                    delay(1000)
                } else {
                    // Offline or rate-limited: wait longer to recover
                    delay(5000)
                }
            }
        }
    }

    private fun stopPolling() {
        pollingJob?.cancel()
        pollingJob = null
        _isPolling.value = false
    }

    override fun onCleared() {
        super.onCleared()
        stopPolling()
    }
}

class BotViewModelFactory(private val repository: BotRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BotViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BotViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
