package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalZakhrafaPalette
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun TextEditorHeader(
    value: TextFieldValue,
    charCount: Int,
    wordCount: Int,
    clipboardCount: Int,
    isRtlLanguage: Boolean,
    isListeningVoice: Boolean,
    onValueChange: (TextFieldValue) -> Unit,
    onClear: () -> Unit,
    onCopyAll: () -> Unit,
    onShare: () -> Unit,
    onVoiceClick: () -> Unit,
    onOpenClipboard: () -> Unit,
    onOpenTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalZakhrafaPalette.current
    val voiceTint by animateColorAsState(
        targetValue = if (isListeningVoice) ErrorCoral else TextSecondary,
        label = "voice_tint"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Brand Top Strip with Quick Utilities (Clipboard History & Theme Customizer)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(palette.primary, palette.primary.copy(alpha = 0.45f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = palette.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Column {
                    Text(
                        text = "Zakhrafa Keys",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isRtlLanguage) "زخرفة · أعلام · ذكاء اصطناعي" else "Decorate · Flags · Gemini AI",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.primary.copy(alpha = 0.85f),
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenClipboard,
                    modifier = Modifier.testTag("clipboard_history_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (clipboardCount > 0) {
                                Badge(
                                    containerColor = palette.primary,
                                    contentColor = palette.onPrimary
                                ) {
                                    Text(
                                        text = clipboardCount.toString(),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentPaste,
                            contentDescription = stringResource(R.string.action_clipboard),
                            tint = TextPrimary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onOpenTheme,
                    modifier = Modifier.testTag("theme_customizer_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(palette.primaryContainer)
                        )
                        Icon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = stringResource(R.string.action_theme),
                            tint = palette.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Main Text Preview / Editor Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = palette.surface,
            border = BorderStroke(
                width = 1.dp,
                color = if (value.text.isNotEmpty()) palette.glow else palette.border
            ),
            tonalElevation = 2.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 82.dp, max = 148.dp)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("main_editor_input"),
                        textStyle = TextStyle(
                            color = TextPrimary,
                            fontFamily = CairoFontFamily,
                            fontSize = 18.sp,
                            lineHeight = 26.sp
                        ),
                        cursorBrush = SolidColor(palette.primary),
                        decorationBox = { innerTextField ->
                            if (value.text.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.editor_placeholder),
                                    color = TextTertiary,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                )
                            }
                            innerTextField()
                        }
                    )
                }

                HorizontalDivider(color = palette.border.copy(alpha = 0.55f), thickness = 0.7.dp)

                // Footer action strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Counters badge
                    Surface(
                        color = palette.surfaceElevated,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Text(
                            text = "$charCount ch · $wordCount w",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onVoiceClick,
                            modifier = Modifier.testTag("voice_input_button")
                        ) {
                            Icon(
                                imageVector = if (isListeningVoice) Icons.Rounded.GraphicEq else Icons.Outlined.Mic,
                                contentDescription = stringResource(R.string.action_voice),
                                tint = voiceTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onShare,
                            enabled = value.text.isNotEmpty(),
                            modifier = Modifier.testTag("share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = stringResource(R.string.action_share),
                                tint = if (value.text.isNotEmpty()) TextSecondary else TextTertiary.copy(alpha = 0.45f),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = onClear,
                            enabled = value.text.isNotEmpty(),
                            modifier = Modifier.testTag("clear_editor_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteSweep,
                                contentDescription = stringResource(R.string.action_clear),
                                tint = if (value.text.isNotEmpty()) ErrorCoral else TextTertiary.copy(alpha = 0.45f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        TextButton(
                            onClick = onCopyAll,
                            enabled = value.text.isNotEmpty(),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            colors = ButtonDefaults.textButtonColors(
                                containerColor = if (value.text.isNotEmpty()) palette.primaryContainer else palette.surfaceElevated,
                                contentColor = if (value.text.isNotEmpty()) palette.primary else TextTertiary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .heightIn(min = 48.dp)
                                .testTag("copy_all_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.action_copy_all),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
