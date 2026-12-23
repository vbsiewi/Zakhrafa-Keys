package com.example.ui.tabs

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowUp
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KeyboardLanguage
import com.example.data.KeyboardLayouts
import com.example.ui.components.KeyButton
import com.example.ui.components.RepeatKeyButton
import com.example.ui.state.KeyboardPage
import com.example.ui.state.ShiftMode
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.DecorationGold
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalZakhrafaPalette
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun KeyboardTab(
    activeLanguage: KeyboardLanguage,
    keyboardPage: KeyboardPage,
    shiftMode: ShiftMode,
    soundEnabled: Boolean,
    hapticEnabled: Boolean,
    showLanguagePicker: Boolean,
    clipboardCount: Int,
    isListeningVoice: Boolean,
    onKeyPress: (String) -> Unit,
    onBackspace: () -> Unit,
    onEnter: () -> Unit,
    onCycleShift: () -> Unit,
    onSetPage: (KeyboardPage) -> Unit,
    onToggleArEn: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onDismissLanguagePicker: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onOpenClipboard: () -> Unit,
    onOpenTheme: () -> Unit,
    onVoiceClick: () -> Unit,
    onQuickDecorationClick: () -> Unit,
    onQuickAiClick: () -> Unit,
    onFeedback: (view: android.view.View?, isSpecial: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalZakhrafaPalette.current
    val view = LocalView.current
    val isArabic = activeLanguage.id == "ar"

    val voiceColor by animateColorAsState(
        targetValue = if (isListeningVoice) ErrorCoral else palette.primary,
        label = "kb_voice_color"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        // Modern Android Keyboard Dock Container
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 2.dp),
            shape = RoundedCornerShape(18.dp),
            color = palette.surface.copy(alpha = 0.96f),
            border = BorderStroke(0.9.dp, palette.border.copy(alpha = 0.7f)),
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // 1. TOP TOOLBAR: Menu/Settings, Clipboard, Decoration, AI Translate, Themes, Mic
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ToolbarActionButton(
                        icon = Icons.Outlined.Tune,
                        contentDescription = "إعدادات واللغات",
                        label = "القائمة",
                        tint = TextPrimary,
                        testTag = "kb_toolbar_menu",
                        onClick = {
                            onFeedback(view, true)
                            onOpenLanguagePicker()
                        }
                    )
                    ToolbarActionButton(
                        icon = Icons.Outlined.ContentPaste,
                        contentDescription = "الحافظة",
                        label = "الحافظة",
                        tint = TextPrimary,
                        badgeCount = clipboardCount,
                        testTag = "kb_toolbar_clipboard",
                        onClick = {
                            onFeedback(view, true)
                            onOpenClipboard()
                        }
                    )
                    ToolbarActionButton(
                        icon = Icons.Outlined.AutoFixHigh,
                        contentDescription = "زخرفة الأسماء",
                        label = "زخرفة",
                        tint = DecorationGold,
                        testTag = "kb_toolbar_decorate",
                        onClick = {
                            onFeedback(view, true)
                            onQuickDecorationClick()
                        }
                    )
                    ToolbarActionButton(
                        icon = Icons.Outlined.Translate,
                        contentDescription = "ترجمة AI",
                        label = "ترجمة AI",
                        tint = palette.primary,
                        testTag = "kb_toolbar_ai",
                        onClick = {
                            onFeedback(view, true)
                            onQuickAiClick()
                        }
                    )
                    ToolbarActionButton(
                        icon = Icons.Outlined.Palette,
                        contentDescription = "ثيمات وألوان",
                        label = "المظهر",
                        tint = TextPrimary,
                        testTag = "kb_toolbar_theme",
                        onClick = {
                            onFeedback(view, true)
                            onOpenTheme()
                        }
                    )
                    ToolbarActionButton(
                        icon = if (isListeningVoice) Icons.Rounded.GraphicEq else Icons.Outlined.Mic,
                        contentDescription = "ميكروفون",
                        label = if (isListeningVoice) "يستمع..." else "صوت",
                        tint = voiceColor,
                        isActive = isListeningVoice,
                        testTag = "kb_toolbar_mic",
                        onClick = {
                            onFeedback(view, true)
                            onVoiceClick()
                        }
                    )
                }

                HorizontalDivider(
                    color = palette.border.copy(alpha = 0.5f),
                    thickness = 0.6.dp,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                // 2. HORIZONTALLY SCROLLABLE DECORATION SYMBOLS STRIP directly above letters
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kb_decoration_symbols_strip"),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(KeyboardLayouts.decorationBarSymbols) { symbol ->
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onFeedback(view, false)
                                    onKeyPress(symbol)
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = palette.surfaceElevated,
                            border = BorderStroke(0.7.dp, DecorationGold.copy(alpha = 0.28f))
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 11.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = symbol,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 18.sp,
                                    color = DecorationGold
                                )
                            }
                        }
                    }
                }

                // 3. KEY ROWS
                val activeRows = when (keyboardPage) {
                    KeyboardPage.LETTERS -> activeLanguage.rows
                    KeyboardPage.SYMBOLS_1 -> if (isArabic) KeyboardLayouts.arabicSymbolsPage1 else KeyboardLayouts.symbolsPage1
                    KeyboardPage.SYMBOLS_2 -> KeyboardLayouts.symbolsPage2
                }
                val isUpper = keyboardPage == KeyboardPage.LETTERS && shiftMode != ShiftMode.OFF
                val showShift = keyboardPage == KeyboardPage.LETTERS &&
                    activeLanguage.id != "ar" && activeLanguage.id != "ur"

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Rows 1 & 2
                    activeRows.take(2).forEachIndexed { rowIndex, rowKeys ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = if (rowIndex == 1 && rowKeys.size <= 9) 14.dp else 0.dp
                                ),
                            horizontalArrangement = Arrangement.spacedBy(3.5.dp)
                        ) {
                            rowKeys.forEach { rawKey ->
                                val displayKey = if (isUpper) rawKey.uppercase() else rawKey
                                KeyButton(
                                    label = displayKey,
                                    modifier = Modifier.weight(1f),
                                    fontSize = if (rowKeys.size > 10) 17.sp else 19.sp,
                                    height = 48.dp,
                                    soundEnabled = soundEnabled,
                                    hapticEnabled = hapticEnabled,
                                    onFeedback = onFeedback,
                                    onClick = { onKeyPress(displayKey) }
                                )
                            }
                        }
                    }

                    // Row 3 with Shift / Symbol page toggle & Backspace
                    val row3 = activeRows.getOrNull(2).orEmpty()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (showShift) {
                            Surface(
                                modifier = Modifier
                                    .weight(1.35f)
                                    .height(48.dp)
                                    .testTag("key_shift")
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onFeedback(view, true)
                                        onCycleShift()
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = if (shiftMode != ShiftMode.OFF) palette.primaryContainer else palette.keyCapSpecial,
                                border = BorderStroke(
                                    if (shiftMode != ShiftMode.OFF) 1.dp else 0.7.dp,
                                    if (shiftMode != ShiftMode.OFF) palette.primary else palette.border.copy(alpha = 0.6f)
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = when (shiftMode) {
                                            ShiftMode.LOCKED -> Icons.Rounded.KeyboardCapslock
                                            else -> Icons.Rounded.KeyboardDoubleArrowUp
                                        },
                                        contentDescription = "Shift",
                                        tint = if (shiftMode != ShiftMode.OFF) palette.primary else TextPrimary,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        } else if (keyboardPage != KeyboardPage.LETTERS) {
                            KeyButton(
                                label = when {
                                    keyboardPage == KeyboardPage.SYMBOLS_1 && isArabic -> "123 / #+"
                                    keyboardPage == KeyboardPage.SYMBOLS_1 -> "=\\<"
                                    isArabic -> "؟٣٢١"
                                    else -> "?123"
                                },
                                isSpecial = true,
                                isHighlighted = true,
                                fontSize = 11.sp,
                                modifier = Modifier.weight(1.5f),
                                height = 48.dp,
                                soundEnabled = soundEnabled,
                                hapticEnabled = hapticEnabled,
                                onFeedback = onFeedback,
                                onClick = {
                                    onSetPage(
                                        if (keyboardPage == KeyboardPage.SYMBOLS_1) KeyboardPage.SYMBOLS_2
                                        else KeyboardPage.SYMBOLS_1
                                    )
                                }
                            )
                        }

                        row3.forEach { rawKey ->
                            val displayKey = if (isUpper) rawKey.uppercase() else rawKey
                            KeyButton(
                                label = displayKey,
                                modifier = Modifier.weight(1f),
                                fontSize = if (row3.size > 9) 16.sp else 18.sp,
                                height = 48.dp,
                                soundEnabled = soundEnabled,
                                hapticEnabled = hapticEnabled,
                                onFeedback = onFeedback,
                                onClick = { onKeyPress(displayKey) }
                            )
                        }

                        RepeatKeyButton(
                            modifier = Modifier.weight(1.55f),
                            height = 48.dp,
                            testTag = "key_backspace",
                            onFeedback = onFeedback,
                            onTrigger = onBackspace
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                contentDescription = "مسح",
                                tint = TextPrimary,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }

                    // 4. BOTTOM ROW: ؟٣٢١ / أبج | 🌐 عربي/EN | ، | Space | . | Enter
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Numbers/Symbols toggle ("؟٣٢١" in Arabic)
                        KeyButton(
                            label = when {
                                keyboardPage == KeyboardPage.LETTERS && isArabic -> "؟٣٢١"
                                keyboardPage == KeyboardPage.LETTERS -> "?123"
                                isArabic -> "أبج"
                                else -> "ABC"
                            },
                            isSpecial = true,
                            isHighlighted = keyboardPage != KeyboardPage.LETTERS,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1.55f),
                            height = 48.dp,
                            testTag = "key_symbols_toggle",
                            soundEnabled = soundEnabled,
                            hapticEnabled = hapticEnabled,
                            onFeedback = onFeedback,
                            onClick = {
                                onSetPage(
                                    if (keyboardPage == KeyboardPage.LETTERS) KeyboardPage.SYMBOLS_1
                                    else KeyboardPage.LETTERS
                                )
                            }
                        )

                        // Comma
                        KeyButton(
                            label = if (isArabic) "،" else ",",
                            isSpecial = true,
                            fontSize = 19.sp,
                            modifier = Modifier.weight(0.75f),
                            height = 48.dp,
                            soundEnabled = soundEnabled,
                            hapticEnabled = hapticEnabled,
                            onFeedback = onFeedback,
                            onClick = { onKeyPress(if (isArabic) "،" else ",") }
                        )

                        // Prominent Language Switch button right beside Space (🌐 عربي/EN)
                        Surface(
                            modifier = Modifier
                                .weight(1.65f)
                                .height(48.dp)
                                .testTag("key_language_switch")
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onFeedback(view, true)
                                    onToggleArEn()
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = palette.primaryContainer,
                            border = BorderStroke(0.9.dp, palette.primary.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Language,
                                    contentDescription = "تبديل اللغة",
                                    tint = palette.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = if (isArabic) "EN" else "عربي",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.primary,
                                    maxLines = 1
                                )
                            }
                        }

                        // Space Bar (wide modern rounded pill showing active language)
                        Surface(
                            modifier = Modifier
                                .weight(2.85f)
                                .height(48.dp)
                                .testTag("key_space")
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onFeedback(view, true)
                                    onKeyPress(" ")
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = palette.keyCap,
                            border = BorderStroke(0.7.dp, palette.border.copy(alpha = 0.7f)),
                            shadowElevation = 2.dp
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = activeLanguage.nameNative,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Period
                        KeyButton(
                            label = ".",
                            isSpecial = true,
                            fontSize = 19.sp,
                            modifier = Modifier.weight(0.75f),
                            height = 48.dp,
                            soundEnabled = soundEnabled,
                            hapticEnabled = hapticEnabled,
                            onFeedback = onFeedback,
                            onClick = { onKeyPress(".") }
                        )

                        // Enter Key (prominent glowing action key)
                        Surface(
                            modifier = Modifier
                                .weight(1.45f)
                                .height(48.dp)
                                .testTag("key_enter")
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onFeedback(view, true)
                                    onEnter()
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = palette.primary,
                            shadowElevation = 3.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardReturn,
                                    contentDescription = "إدخال",
                                    tint = palette.onPrimary,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLanguagePicker) {
        LanguagePickerSheet(
            activeLanguageId = activeLanguage.id,
            onSelect = onSelectLanguage,
            onDismiss = onDismissLanguagePicker
        )
    }
}

@Composable
private fun ToolbarActionButton(
    icon: ImageVector,
    contentDescription: String,
    label: String,
    tint: Color,
    badgeCount: Int = 0,
    isActive: Boolean = false,
    testTag: String,
    onClick: () -> Unit
) {
    val palette = LocalZakhrafaPalette.current
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActive) tint.copy(alpha = 0.16f) else Color.Transparent)
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BadgedBox(
            badge = {
                if (badgeCount > 0) {
                    Badge(
                        containerColor = palette.primary,
                        contentColor = palette.onPrimary
                    ) {
                        Text(
                            text = badgeCount.toString(),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (isActive) tint.copy(alpha = 0.22f) else palette.surfaceElevated.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontFamily = CairoFontFamily,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            color = if (isActive) tint else TextSecondary,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LanguagePickerSheet(
    activeLanguageId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalZakhrafaPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "لغات الكيبورد العالمية · Global Languages",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(KeyboardLayouts.languages, key = { it.id }) { lang ->
                    val selected = lang.id == activeLanguageId
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lang_option_${lang.id}")
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelect(lang.id) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) palette.primaryContainer else palette.surfaceElevated,
                        border = BorderStroke(
                            width = if (selected) 1.3.dp else 0.8.dp,
                            color = if (selected) palette.primary else palette.border
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) palette.primary else palette.keyCap
                                ) {
                                    Text(
                                        text = lang.badge,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) palette.onPrimary else TextPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = lang.nameNative,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = lang.nameEn,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = palette.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
