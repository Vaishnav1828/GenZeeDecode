package com.example.ui.keyboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.ContextClassification
import com.example.core.model.DetectedTerm

@Composable
fun SuggestionBar(
    liveTerms: List<DetectedTerm>,
    clipboardPreview: String?,
    onTermClick: (DetectedTerm) -> Unit,
    onExplainClick: () -> Unit,
    onExplainClipboardClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("suggestion_bar"),
        color = Color(0xFF1E1B2E),
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left scrollable area: live, context-aware detections or a clipboard hint
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (liveTerms.isNotEmpty()) {
                    liveTerms.forEach { term ->
                        val isUnclear = term.classification == ContextClassification.AMBIGUOUS
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isUnclear) Color(0xFF3F3A56) else Color(0xFF8B5CF6))
                                .clickable { onTermClick(term) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("slang_suggestion_chip"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isUnclear) "${term.originalMatchedText} → unclear, tap to explain"
                                else "${term.originalMatchedText.uppercase()} → ${term.fullForm ?: term.meaning}",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 260.dp)
                            )
                        }
                    }
                } else if (!clipboardPreview.isNullOrBlank()) {
                    // Clipboard quick hint chip
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF2D2447))
                            .clickable { onExplainClipboardClick(clipboardPreview) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("clipboard_hint_chip"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "📋 \"$clipboardPreview\"",
                                color = Color(0xFFC4B5FD),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
                    // Default friendly hint
                    Text(
                        text = "Type slang (ngl, fr, cooked, 💀)",
                        color = Color(0xFF7C719C),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right side: Dedicated "✨ Explain" button (Requirement 4 & 21)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF4C1D95))
                    .clickable { onExplainClick() }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
                    .testTag("explain_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Explain",
                        tint = Color(0xFFFDE047),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Explain",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
