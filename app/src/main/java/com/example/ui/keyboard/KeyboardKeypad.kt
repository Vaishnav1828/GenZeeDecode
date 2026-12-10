package com.example.ui.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class KeyboardMode {
    ALPHA,
    SYMBOLS,
    MORE_SYMBOLS
}

@Composable
fun KeyboardKeypad(
    onKeyPress: (String) -> Unit,
    onBackspace: () -> Unit,
    onEnter: () -> Unit,
    onSwitchIme: () -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf(KeyboardMode.ALPHA) }
    var isShifted by remember { mutableStateOf(false) }
    var isCapsLock by remember { mutableStateOf(false) }
    var showEmojiBar by remember { mutableStateOf(false) }

    val quickEmojis = listOf("💀", "😭", "🤡", "🫠", "🗿", "🧢", "🔥", "🐐", "💅", "✨")

    val row1Letters = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
    val row2Letters = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
    val row3Letters = listOf("z", "x", "c", "v", "b", "n", "m")

    val row1Numbers = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
    val row2Symbols = listOf("@", "#", "$", "%", "&", "*", "-", "+", "(", ")")
    val row3Symbols = listOf("!", "\"", "'", ":", ";", "/", "?")

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("keyboard_keypad"),
        color = Color(0xFF161424)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Quick Gen-Z Emoji bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                quickEmojis.forEach { emoji ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF221F35))
                            .clickable { onKeyPress(emoji) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 16.sp)
                    }
                }
            }

            // ROW 1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val keys = if (mode == KeyboardMode.ALPHA) row1Letters else row1Numbers
                keys.forEach { key ->
                    val display = if (mode == KeyboardMode.ALPHA && (isShifted || isCapsLock)) key.uppercase() else key
                    KeyButton(
                        text = display,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onKeyPress(display)
                            if (isShifted && !isCapsLock) isShifted = false
                        }
                    )
                }
            }

            // ROW 2
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Spacer(modifier = Modifier.width(8.dp))
                val keys = if (mode == KeyboardMode.ALPHA) row2Letters else row2Symbols
                keys.forEach { key ->
                    val display = if (mode == KeyboardMode.ALPHA && (isShifted || isCapsLock)) key.uppercase() else key
                    KeyButton(
                        text = display,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onKeyPress(display)
                            if (isShifted && !isCapsLock) isShifted = false
                        }
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            // ROW 3
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Shift or Symbols switch
                if (mode == KeyboardMode.ALPHA) {
                    SpecialKeyButton(
                        modifier = Modifier.weight(1.5f),
                        backgroundColor = if (isShifted || isCapsLock) Color(0xFF7C3AED) else Color(0xFF26223D),
                        onClick = {
                            if (isShifted) {
                                isCapsLock = !isCapsLock
                                isShifted = isCapsLock
                            } else {
                                isShifted = true
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowUpward,
                            contentDescription = "Shift",
                            tint = if (isShifted || isCapsLock) Color.White else Color(0xFFDDD6FE),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    SpecialKeyButton(
                        modifier = Modifier.weight(1.5f),
                        onClick = {
                            mode = if (mode == KeyboardMode.SYMBOLS) KeyboardMode.MORE_SYMBOLS else KeyboardMode.SYMBOLS
                        }
                    ) {
                        Text(
                            text = if (mode == KeyboardMode.SYMBOLS) "1/2" else "2/2",
                            color = Color(0xFFDDD6FE),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                val keys = if (mode == KeyboardMode.ALPHA) row3Letters else row3Symbols
                keys.forEach { key ->
                    val display = if (mode == KeyboardMode.ALPHA && (isShifted || isCapsLock)) key.uppercase() else key
                    KeyButton(
                        text = display,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onKeyPress(display)
                            if (isShifted && !isCapsLock) isShifted = false
                        }
                    )
                }

                // Backspace Key
                SpecialKeyButton(
                    modifier = Modifier.weight(1.5f),
                    onClick = onBackspace,
                    testTag = "backspace_key"
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = "Backspace",
                        tint = Color(0xFFDDD6FE),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // ROW 4 (Bottom Bar: Mode, Globe, Space, Enter)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // ?123 / ABC Switch
                SpecialKeyButton(
                    modifier = Modifier.weight(1.4f),
                    onClick = {
                        mode = if (mode == KeyboardMode.ALPHA) KeyboardMode.SYMBOLS else KeyboardMode.ALPHA
                    },
                    testTag = "mode_toggle_key"
                ) {
                    Text(
                        text = if (mode == KeyboardMode.ALPHA) "?123" else "ABC",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Globe / Switch IME
                SpecialKeyButton(
                    modifier = Modifier.weight(1f),
                    onClick = onSwitchIme,
                    testTag = "switch_ime_key"
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = "Switch Keyboard",
                        tint = Color(0xFFA59EC2),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Comma
                KeyButton(
                    text = ",",
                    modifier = Modifier.weight(1f),
                    onClick = { onKeyPress(",") }
                )

                // Space Bar
                Box(
                    modifier = Modifier
                        .weight(4f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF2C2844))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = Color.White)
                        ) { onKeyPress(" ") }
                        .testTag("space_key"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "GenzDecode",
                        color = Color(0xFF766E96),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Period
                KeyButton(
                    text = ".",
                    modifier = Modifier.weight(1f),
                    onClick = { onKeyPress(".") }
                )

                // Enter Key
                SpecialKeyButton(
                    modifier = Modifier.weight(1.5f),
                    backgroundColor = Color(0xFF7C3AED),
                    onClick = onEnter,
                    testTag = "enter_key"
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardReturn,
                        contentDescription = "Enter",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun KeyButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF221F35))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color.White)
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Normal
        )
    }
}

@Composable
fun SpecialKeyButton(
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color(0xFF26223D),
    testTag: String = "",
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color.White)
            ) { onClick() }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
