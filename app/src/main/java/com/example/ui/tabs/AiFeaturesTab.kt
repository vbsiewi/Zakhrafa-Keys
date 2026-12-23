package com.example.ui.tabs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FindReplace
import androidx.compose.material.icons.outlined.Quickreply
import androidx.compose.material.icons.outlined.Spellcheck
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AiAction
import com.example.data.RephraseTone
import com.example.data.TargetLanguage
import com.example.ui.state.AiUiState
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.DecorationEmerald
import com.example.ui.theme.ErrorContainerDark
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.LocalZakhrafaPalette
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AiFeaturesTab(
    editorTextEmpty: Boolean,
    aiUiState: AiUiState,
    selectedTone: RephraseTone,
    selectedTargetLanguage: TargetLanguage,
    onSelectTone: (RephraseTone) -> Unit,
    onSelectTargetLanguage: (TargetLanguage) -> Unit,
    onRunAction: (AiAction) -> Unit,
    onClearResult: () -> Unit,
    onInsertResult: (String) -> Unit,
    onReplaceWithResult: (String) -> Unit,
    onCopyResult: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalZakhrafaPalette.current
    val isBusy = aiUiState is AiUiState.Loading || aiUiState is AiUiState.Streaming

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        // Powered by Firebase AI Logic badge (no API key needed)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = palette.primaryContainer,
                border = BorderStroke(1.dp, palette.glow)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.ai_powered_badge),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Live Streaming / Result / Error Card
        item {
            AnimatedVisibility(visible = aiUiState !is AiUiState.Idle) {
                when (aiUiState) {
                    is AiUiState.Loading -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = palette.surface,
                            border = BorderStroke(1.dp, palette.glow)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = palette.primary,
                                    strokeWidth = 2.5.dp
                                )
                                Text(
                                    text = "جاري المعالجة عبر Gemini AI... · Generating...",
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    is AiUiState.Streaming, is AiUiState.Success -> {
                        val resultText = when (aiUiState) {
                            is AiUiState.Streaming -> aiUiState.text
                            is AiUiState.Success -> aiUiState.text
                            else -> ""
                        }
                        val streaming = aiUiState is AiUiState.Streaming

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_result_card"),
                            shape = RoundedCornerShape(16.dp),
                            color = palette.surface,
                            border = BorderStroke(1.2.dp, palette.primary)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.AutoAwesome,
                                            contentDescription = null,
                                            tint = palette.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (streaming) "جاري الكتابة..." else "نتيجة Gemini AI",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = palette.primary
                                        )
                                    }
                                    IconButton(onClick = onClearResult) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "Dismiss",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = resultText,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 16.sp,
                                    lineHeight = 24.sp,
                                    color = TextPrimary
                                )

                                if (!streaming) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End)
                                    ) {
                                        TextButton(
                                            onClick = { onCopyResult(resultText) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Icon(
                                                Icons.Outlined.ContentCopy,
                                                contentDescription = null,
                                                tint = TextSecondary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(stringResource(R.string.action_copy), color = TextSecondary, fontSize = 12.sp)
                                        }
                                        TextButton(
                                            onClick = { onInsertResult(resultText) },
                                            colors = ButtonDefaults.textButtonColors(
                                                containerColor = DecorationEmerald.copy(alpha = 0.16f),
                                                contentColor = DecorationEmerald
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("ai_insert_result")
                                        ) {
                                            Icon(Icons.Rounded.AddCircleOutline, null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(stringResource(R.string.action_insert), fontSize = 12.sp)
                                        }
                                        TextButton(
                                            onClick = { onReplaceWithResult(resultText) },
                                            colors = ButtonDefaults.textButtonColors(
                                                containerColor = palette.primaryContainer,
                                                contentColor = palette.primary
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("ai_replace_result")
                                        ) {
                                            Icon(Icons.Outlined.FindReplace, null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(stringResource(R.string.action_replace), fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is AiUiState.Error -> {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_error_card"),
                            shape = RoundedCornerShape(14.dp),
                            color = ErrorContainerDark,
                            border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.65f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = ErrorCoral)
                                Text(
                                    text = aiUiState.message,
                                    color = ErrorCoral,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = onClearResult) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ErrorCoral)
                                }
                            }
                        }
                    }

                    AiUiState.Idle -> Unit
                }
            }
        }

        // 1. AI Rephrase with Tone Selector
        item {
            AiFeatureCard(
                title = stringResource(R.string.ai_rephrase_title),
                subtitle = "أعد صياغة النص بأسلوب يناسبك",
                icon = Icons.Outlined.AutoFixHigh,
                buttonLabel = "تحسين النص · Rephrase",
                enabled = !isBusy,
                testTag = "ai_btn_rephrase",
                onAction = { onRunAction(AiAction.REPHRASE) }
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(RephraseTone.entries) { tone ->
                        val active = tone == selectedTone
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectTone(tone) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) palette.primaryContainer else palette.surfaceElevated,
                            border = BorderStroke(0.8.dp, if (active) palette.primary else palette.border)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${tone.labelAr} · ${tone.labelEn}",
                                    fontSize = 11.sp,
                                    color = if (active) palette.primary else TextSecondary,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. AI Translate with Target Language Selector
        item {
            AiFeatureCard(
                title = stringResource(R.string.ai_translate_title),
                subtitle = "ترجمة احترافية وسريعة بين اللغات",
                icon = Icons.Outlined.Translate,
                buttonLabel = "ترجم إلى ${selectedTargetLanguage.labelAr} · Translate",
                enabled = !isBusy,
                testTag = "ai_btn_translate",
                onAction = { onRunAction(AiAction.TRANSLATE) }
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(TargetLanguage.entries) { lang ->
                        val active = lang == selectedTargetLanguage
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectTargetLanguage(lang) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) palette.primaryContainer else palette.surfaceElevated,
                            border = BorderStroke(0.8.dp, if (active) palette.primary else palette.border)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${lang.labelAr} · ${lang.labelEn}",
                                    fontSize = 11.sp,
                                    color = if (active) palette.primary else TextSecondary,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Quick One-Tap AI Actions Row: Proofread, Complete, Reply
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AiFeatureCard(
                    title = stringResource(R.string.ai_proofread_title),
                    subtitle = "تصحيح الأخطاء الإملائية والنحوية وعلامات الترقيم فوراً",
                    icon = Icons.Outlined.Spellcheck,
                    buttonLabel = "تصحيح فوري · Proofread",
                    enabled = !isBusy,
                    testTag = "ai_btn_proofread",
                    onAction = { onRunAction(AiAction.PROOFREAD) }
                )
                AiFeatureCard(
                    title = stringResource(R.string.ai_complete_title),
                    subtitle = "إكمال الجملة أو الفكرة بذكاء وسلاسة",
                    icon = Icons.Outlined.AutoAwesome,
                    buttonLabel = "إكمال النص · Complete",
                    enabled = !isBusy,
                    testTag = "ai_btn_complete",
                    onAction = { onRunAction(AiAction.COMPLETE) }
                )
                AiFeatureCard(
                    title = stringResource(R.string.ai_reply_title),
                    subtitle = "اقتراح 3 ردود سريعة مناسبة للرسالة المكتوبة",
                    icon = Icons.Outlined.Quickreply,
                    buttonLabel = "توليد ردود · Smart Reply",
                    enabled = !isBusy,
                    testTag = "ai_btn_reply",
                    onAction = { onRunAction(AiAction.REPLY) }
                )
            }
        }

        if (editorTextEmpty) {
            item {
                Text(
                    text = "نصيحة: اكتب جملة في مربع النص بالأعلى ثم اضغط أي ميزة ذكاء اصطناعي.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun AiFeatureCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    buttonLabel: String,
    enabled: Boolean,
    testTag: String,
    onAction: () -> Unit,
    extraContent: (@Composable () -> Unit)? = null
) {
    val palette = LocalZakhrafaPalette.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(0.9.dp, palette.border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.primaryContainer
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            extraContent?.invoke()

            Button(
                onClick = onAction,
                enabled = enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(testTag),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                    disabledContainerColor = palette.surfaceElevated,
                    disabledContentColor = TextSecondary
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = buttonLabel,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}
