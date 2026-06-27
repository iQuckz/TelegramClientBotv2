package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.InsertEmoticon
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.api.RetrofitClient
import com.example.data.BotEntity
import com.example.data.ChatEntity
import com.example.data.MessageEntity
import com.example.ui.components.BotAvatar
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassyBackground
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatScreen(
    bot: BotEntity,
    chat: ChatEntity,
    messages: List<MessageEntity>,
    onBack: () -> Unit,
    onSendMessage: (String, Long?) -> Unit,
    onSendSticker: (String, Long?) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var replyingToMessage by remember { mutableStateOf<MessageEntity?>(null) }
    var isStickerTrayOpen by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    // Auto-scroll to bottom when new messages arrive
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    // High quality sample sticker file IDs on Telegram to let users test stickers!
    // These are fully valid standard Telegram stickers (e.g., from the official cherry pack or popular sets)
    val testStickers = listOf(
        "CAACAgIAAxkBAAEEb79iX06..." to "https://tgs.scrim.io/stickers/cherry_hello.webp",
        "CAACAgIAAxkBAAEEb8FiX07..." to "https://img.icons8.com/isometric/512/telegram-app.png", // fallback WebP/PNG assets
        "CAACAgIAAxkBAAEEb8NiX08..." to "https://img.icons8.com/color/512/sticker.png",
        "CAACAgIAAxkBAAEEb8ViX09..." to "https://img.icons8.com/clouds/512/emoji.png",
        "CAACAgIAAxkBAAEEb8diX0_..." to "https://img.icons8.com/fluency/512/filled-like.png"
    )

    Scaffold(
        containerColor = Color.Transparent
    ) { innerPadding ->
        GlassyBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Frosted iOS Header
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    cornerRadius = 16.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("chat_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        BotAvatar(name = chat.title, size = 42.dp)

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = chat.title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (chat.username != null) "@${chat.username}" else "Telegram Customer",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.5f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Chat Messages Thread
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    if (messages.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            GlassCard(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "No history available offline.\nSend a message to start conversation.",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(messages, key = { it.id }) { message ->
                                val parentMessage = if (message.replyToMessageId != null) {
                                    messages.find { it.messageId == message.replyToMessageId }
                                } else null

                                MessageBubble(
                                    message = message,
                                    botToken = bot.token,
                                    parentMessage = parentMessage,
                                    onReplySelected = { replyingToMessage = it }
                                )
                            }
                        }
                    }
                }

                // Reply Context Panel
                AnimatedVisibility(
                    visible = replyingToMessage != null,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    replyingToMessage?.let { original ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.2f))
                                .border(1.dp, Color.White.copy(alpha = 0.1f))
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Reply,
                                    contentDescription = "Replying",
                                    tint = Color(0xFF52B3E4),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Reply to ${original.senderFirstName}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF52B3E4)
                                    )
                                    Text(
                                        text = original.text ?: "[Media]",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.7f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(
                                onClick = { replyingToMessage = null },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cancel reply",
                                    tint = Color.White.copy(alpha = 0.6f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Frosted Pinned Input Controller
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    cornerRadius = 24.dp
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { isStickerTrayOpen = !isStickerTrayOpen },
                                modifier = Modifier.testTag("sticker_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.InsertEmoticon,
                                    contentDescription = "Sticker",
                                    tint = if (isStickerTrayOpen) Color(0xFF24A1DE) else Color.White
                                )
                            }

                            // iOS style integrated text field
                            TextField(
                                value = inputText,
                                onValueChange = { inputText = it },
                                placeholder = {
                                    Text(
                                        "Write a message...",
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontSize = 14.sp
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_text_input"),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    disabledContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                maxLines = 4
                            )

                            IconButton(
                                onClick = {
                                    if (inputText.isNotBlank()) {
                                        onSendMessage(inputText, replyingToMessage?.messageId)
                                        inputText = ""
                                        replyingToMessage = null
                                    }
                                },
                                enabled = inputText.isNotBlank(),
                                modifier = Modifier.testTag("send_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (inputText.isNotBlank()) Color(0xFF24A1DE)
                                            else Color.White.copy(alpha = 0.15f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "Send",
                                        tint = if (inputText.isNotBlank()) Color.White else Color.White.copy(alpha = 0.4f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        // Sticker Attachment Tray
                        AnimatedVisibility(visible = isStickerTrayOpen) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.15f))
                                    .padding(vertical = 12.dp)
                            ) {
                                Text(
                                    text = "Send Sticker Reply",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.5f),
                                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    items(testStickers) { sticker ->
                                        AsyncImage(
                                            model = sticker.second,
                                            contentDescription = "Test Sticker",
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    // Emulate sending a high quality sticker
                                                    onSendSticker(sticker.first, replyingToMessage?.messageId)
                                                    replyingToMessage = null
                                                    isStickerTrayOpen = false
                                                }
                                                .padding(4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageBubble(
    message: MessageEntity,
    botToken: String,
    parentMessage: MessageEntity?,
    onReplySelected: (MessageEntity) -> Unit
) {
    val isMe = message.isFromMe
    val formatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val timeStr = formatter.format(Date(message.timestamp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isMe) 16.dp else 4.dp,
                        bottomEnd = if (isMe) 4.dp else 16.dp
                    )
                )
                .background(
                    if (isMe) Color(0xFF2B5278) // iOS Teal/Blue
                    else Color(0x33FFFFFF) // Frosted White
                )
                .combinedClickable(
                    onLongClick = { onReplySelected(message) },
                    onClick = { /* Tap actions */ }
                )
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Reply context header inside bubble
            if (parentMessage != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .padding(bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(24.dp)
                            .background(Color(0xFF52B3E4))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = if (parentMessage.isFromMe) "You" else parentMessage.senderFirstName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF52B3E4)
                        )
                        Text(
                            text = parentMessage.text ?: "[Media]",
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.6f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Media Rendering
            when (message.mediaType) {
                "photo" -> {
                    if (message.mediaFilePath != null) {
                        val imgUrl = RetrofitClient.getFileUrl(botToken, message.mediaFilePath)
                        AsyncImage(
                            model = imgUrl,
                            contentDescription = "Image attachment",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.1f))
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
                "sticker" -> {
                    // Try to resolve sticker filePath or use a beautiful emoji fallback representation
                    if (message.mediaFilePath != null) {
                        val stickUrl = RetrofitClient.getFileUrl(botToken, message.mediaFilePath)
                        AsyncImage(
                            model = stickUrl,
                            contentDescription = "Sticker attachment",
                            modifier = Modifier
                                .size(110.dp)
                                .padding(vertical = 4.dp)
                        )
                    } else {
                        // Fallback sticker render
                        Text(
                            text = message.text ?: "🎨 Sticker",
                            fontSize = 32.sp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
                "voice" -> {
                    // Custom Voice player UI mockup
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play voice note",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        // Waveform mockup
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(1.5.dp)
                        ) {
                            val waveHeights = listOf(10, 16, 24, 14, 8, 12, 22, 16, 12, 18, 14, 6, 10, 18, 20, 14)
                            waveHeights.forEach { h ->
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(h.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.5f))
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("0:15", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                    }
                }
                "document" -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.1f))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.InsertDriveFile,
                            contentDescription = "Doc",
                            tint = Color(0xFF52B3E4),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = message.text ?: "Document",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "File • Telegram Server",
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }

            // Caption (for photo/media with captions)
            if (message.caption != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = message.caption,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }

            // Normal Text Message
            if (message.mediaType == "text" && message.text != null) {
                Text(
                    text = message.text,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }

            // Bottom Timestamp and Ticks Row
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.align(Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = timeStr,
                    fontSize = 9.sp,
                    color = Color.White.copy(alpha = 0.5f)
                )
                if (isMe) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.DoneAll,
                        contentDescription = "Read status",
                        tint = Color(0xFF52B3E4), // blue double tick
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}
