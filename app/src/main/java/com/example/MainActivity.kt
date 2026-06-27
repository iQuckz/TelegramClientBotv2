package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.with
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.data.BotEntity
import com.example.data.ChatEntity
import com.example.ui.AddBotDialog
import com.example.ui.BotListScreen
import com.example.ui.ChatListScreen
import com.example.ui.ChatScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.BotViewModel
import com.example.viewmodel.BotViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: BotViewModel by viewModels {
        BotViewModelFactory((application as BotApplication).repository)
    }

    @OptIn(ExperimentalAnimationApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val bots by viewModel.botsState.collectAsState()
                val selectedBot by viewModel.selectedBot.collectAsState()
                val selectedChat by viewModel.selectedChat.collectAsState()
                val chats by viewModel.chatsState.collectAsState()
                val messages by viewModel.messagesState.collectAsState()
                
                val isAddingBot by viewModel.isAddingBot.collectAsState()
                val errorMessage by viewModel.errorMessage.collectAsState()
                val isPolling by viewModel.isPolling.collectAsState()

                var showAddBotDialog by remember { mutableStateOf(false) }

                // Manage physical back presses
                BackHandler(enabled = selectedBot != null) {
                    if (selectedChat != null) {
                        viewModel.selectChat(null)
                    } else {
                        viewModel.selectBot(null)
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Transparent
                ) {
                    // Navigation with premium slide transitions mimicking iOS sliding stack
                    AnimatedContent(
                        targetState = ScreenState(selectedBot, selectedChat),
                        transitionSpec = {
                            if (targetState.isForward(initialState)) {
                                slideInHorizontally(initialOffsetX = { it }) + fadeIn() with
                                        slideOutHorizontally(targetOffsetX = { -it }) + fadeOut()
                            } else {
                                slideInHorizontally(initialOffsetX = { -it }) + fadeIn() with
                                        slideOutHorizontally(targetOffsetX = { it }) + fadeOut()
                            }
                        },
                        label = "screen_navigation"
                    ) { state ->
                        when {
                            state.chat != null -> {
                                ChatScreen(
                                    bot = state.bot!!,
                                    chat = state.chat,
                                    messages = messages,
                                    onBack = { viewModel.selectChat(null) },
                                    onSendMessage = { text, replyId ->
                                        viewModel.sendMessage(text, replyId)
                                    },
                                    onSendSticker = { stickerId, replyId ->
                                        viewModel.sendSticker(stickerId, replyId)
                                    }
                                )
                            }
                            state.bot != null -> {
                                ChatListScreen(
                                    bot = state.bot,
                                    chats = chats,
                                    isPolling = isPolling,
                                    onBack = { viewModel.selectBot(null) },
                                    onChatSelected = { chat -> viewModel.selectChat(chat) }
                                )
                            }
                            else -> {
                                BotListScreen(
                                    bots = bots,
                                    onBotSelected = { bot -> viewModel.selectBot(bot) },
                                    onDeleteBot = { bot -> viewModel.deleteBot(bot) },
                                    onAddBotClick = { showAddBotDialog = true }
                                )
                            }
                        }
                    }

                    // Token Connection Dialog
                    if (showAddBotDialog) {
                        AddBotDialog(
                            onDismiss = {
                                viewModel.clearError()
                                showAddBotDialog = false
                            },
                            onAddBot = { token ->
                                viewModel.addBot(token) { success ->
                                    if (success) {
                                        showAddBotDialog = false
                                    }
                                }
                            },
                            isLoading = isAddingBot,
                            errorMessage = errorMessage
                        )
                    }
                }
            }
        }
    }
}

/**
 * Clean data holder representing our simple navigation stack.
 */
private data class ScreenState(
    val bot: BotEntity?,
    val chat: ChatEntity?
) {
    fun isForward(other: ScreenState): Boolean {
        if (this.bot != null && other.bot == null) return true
        if (this.chat != null && other.chat == null) return true
        return false
    }
}
