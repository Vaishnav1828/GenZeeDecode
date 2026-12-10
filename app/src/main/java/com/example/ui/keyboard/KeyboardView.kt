package com.example.ui.keyboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import com.example.core.model.DecodeResult
import com.example.core.model.DetectedTerm

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.unit.dp

@Composable
fun KeyboardView(
    activeDetectedTerm: DetectedTerm?,
    clipboardPreview: String?,
    decodeResult: DecodeResult?,
    isExplaining: Boolean,
    showExplainSheet: Boolean,
    onKeyPress: (String) -> Unit,
    onBackspace: () -> Unit,
    onEnter: () -> Unit,
    onSwitchIme: () -> Unit,
    onSuggestionClick: (DetectedTerm) -> Unit,
    onExplainClick: () -> Unit,
    onExplainClipboardClick: (String) -> Unit,
    onCloseExplain: () -> Unit,
    onCopyPlainEnglish: (String) -> Unit,
    onInsertText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 260.dp)
            .wrapContentHeight()
            .background(Color(0xFF14121E))
            .navigationBarsPadding()
            .testTag("genzdecode_keyboard_root")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (showExplainSheet) {
                ExplainView(
                    decodeResult = decodeResult,
                    isLoading = isExplaining,
                    onClose = onCloseExplain,
                    onCopyPlainEnglish = onCopyPlainEnglish,
                    onInsertText = onInsertText
                )
            } else {
                // Top Suggestion & Explain trigger bar
                SuggestionBar(
                    activeDetectedTerm = activeDetectedTerm,
                    clipboardPreview = clipboardPreview,
                    onTermClick = onSuggestionClick,
                    onExplainClick = onExplainClick,
                    onExplainClipboardClick = onExplainClipboardClick
                )

                // Keypad
                KeyboardKeypad(
                    onKeyPress = onKeyPress,
                    onBackspace = onBackspace,
                    onEnter = onEnter,
                    onSwitchIme = onSwitchIme
                )
            }
        }
    }
}
