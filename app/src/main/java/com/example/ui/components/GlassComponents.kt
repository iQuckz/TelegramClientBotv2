package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkBackgroundEnd
import com.example.ui.theme.DarkBackgroundStart
import com.example.ui.theme.LightBackgroundEnd
import com.example.ui.theme.LightBackgroundStart
import kotlin.math.abs

@Composable
fun GlassyBackground(
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    
    // Dynamic abstract floating gradient effect
    val infiniteTransition = rememberInfiniteTransition(label = "background")
    val animationOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(40000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_offset"
    )

    val backgroundBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                DarkBackgroundStart,
                Color(0xFF1E1B4B), // Custom Indigo
                Color(0xFF0F172A),
                DarkBackgroundEnd
            ),
            start = Offset(animationOffset, 0f),
            end = Offset(0f, animationOffset * 1.5f),
            tileMode = TileMode.Mirror
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                LightBackgroundStart,
                Color(0xFFEFF6FF), // Soft Blue
                Color(0xFFEFF6FF),
                LightBackgroundEnd
            ),
            start = Offset(animationOffset, animationOffset),
            end = Offset(0f, 0f),
            tileMode = TileMode.Mirror
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        // Decorative ambient gradient lights to create structural depth
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = if (isDark) listOf(Color(0x333B82F6), Color.Transparent) else listOf(Color(0x223B82F6), Color.Transparent),
                            center = Offset(size.width * 0.2f, size.height * 0.3f),
                            radius = size.width * 0.8f
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = if (isDark) listOf(Color(0x22EC4899), Color.Transparent) else listOf(Color(0x11EC4899), Color.Transparent),
                            center = Offset(size.width * 0.8f, size.height * 0.8f),
                            radius = size.width * 0.8f
                        )
                    )
                    drawContent()
                }
        ) {
            content()
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    content: @Composable () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    
    val glassColor = if (isDark) {
        Color(0x1AFFFFFF) // 10% white
    } else {
        Color(0x66FFFFFF) // 40% white
    }

    val borderColor = if (isDark) {
        Color(0x1EFFFFFF) // 12% white border
    } else {
        Color(0x33FFFFFF) // 20% white border
    }

    Surface(
        modifier = modifier
            .border(
                border = BorderStroke(1.dp, borderColor),
                shape = RoundedCornerShape(cornerRadius)
            ),
        color = glassColor,
        shape = RoundedCornerShape(cornerRadius),
        tonalElevation = 2.dp,
        shadowElevation = 4.dp
    ) {
        content()
    }
}

@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = "",
    content: @Composable () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val glassColor = if (isDark) {
        if (enabled) Color(0x33FFFFFF) else Color(0x0DFFFFFF)
    } else {
        if (enabled) Color(0x99FFFFFF) else Color(0x33FFFFFF)
    }

    val borderColor = if (isDark) Color(0x40FFFFFF) else Color(0x66FFFFFF)

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .testTag(testTag)
            .border(
                border = BorderStroke(1.dp, borderColor),
                shape = RoundedCornerShape(12.dp)
            ),
        colors = ButtonDefaults.buttonColors(
            containerColor = glassColor,
            contentColor = if (isDark) Color.White else Color(0xFF1E293B),
            disabledContainerColor = glassColor.copy(alpha = 0.05f),
            disabledContentColor = if (isDark) Color(0x66FFFFFF) else Color(0x661E293B)
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 2.dp,
            pressedElevation = 0.dp
        )
    ) {
        content()
    }
}

@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    testTag: String = ""
) {
    val isDark = isSystemInDarkTheme()
    val containerColor = if (isDark) Color(0x14FFFFFF) else Color(0x26FFFFFF)
    val focusedBorderColor = if (isDark) Color(0x66FFFFFF) else Color(0x99FFFFFF)
    val unfocusedBorderColor = if (isDark) Color(0x1FFFFFFF) else Color(0x33000000)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .testTag(testTag)
            .background(containerColor, RoundedCornerShape(12.dp)),
        label = { Text(label, color = if (isDark) Color(0xB3FFFFFF) else Color(0xB31E293B)) },
        placeholder = { Text(placeholder, color = if (isDark) Color(0x66FFFFFF) else Color(0x661E293B)) },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        singleLine = singleLine,
        textStyle = LocalTextStyle.current.copy(color = if (isDark) Color.White else Color(0xFF1E293B)),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = focusedBorderColor,
            unfocusedBorderColor = unfocusedBorderColor,
            focusedLabelColor = if (isDark) Color.White else Color(0xFF1E293B),
            unfocusedLabelColor = if (isDark) Color(0xB3FFFFFF) else Color(0xB31E293B)
        )
    )
}

@Composable
fun BotAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    showOnlineBadge: Boolean = false
) {
    // Generate distinct beautiful gradients based on name hash
    val hash = abs(name.hashCode())
    val gradientColors = when (hash % 6) {
        0 -> listOf(Color(0xFF2563EB), Color(0xFF3B82F6)) // Royal Blue
        1 -> listOf(Color(0xFF16A34A), Color(0xFF22C55E)) // Green
        2 -> listOf(Color(0xFFEA580C), Color(0xFFF97316)) // Orange
        3 -> listOf(Color(0xFF9333EA), Color(0xFFA855F7)) // Purple
        4 -> listOf(Color(0xFFDB2777), Color(0xFFEC4899)) // Pink
        else -> listOf(Color(0xFF0D9488), Color(0xFF14B8A6)) // Teal
    }

    val initials = name.split(" ")
        .mapNotNull { it.firstOrNull() }
        .take(2)
        .joinToString("")
        .uppercase()

    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Brush.linearGradient(gradientColors)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                color = Color.White,
                fontSize = (size.value * 0.4f).sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (showOnlineBadge) {
            Box(
                modifier = Modifier
                    .size(size * 0.28f)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(1.5.dp)
                    .align(Alignment.BottomEnd)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(Color(0xFF34C759)) // iOS active green
                )
            }
        }
    }
}
