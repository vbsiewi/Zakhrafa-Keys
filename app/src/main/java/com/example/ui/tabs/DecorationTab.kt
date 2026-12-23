package com.example.ui.tabs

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DecoratedStyle
import com.example.data.DecorationCategory
import com.example.data.NameDecorationEngine
import com.example.ui.state.DecorationSubTab
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.DecorationEmerald
import com.example.ui.theme.DecorationGold
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalZakhrafaPalette
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun DecorationTab(
    nameInput: String,
    selectedCategory: DecorationCategory,
    selectedSubTab: DecorationSubTab,
    onNameChange: (String) -> Unit,
    onSelectCategory: (DecorationCategory) -> Unit,
    onSelectSubTab: (DecorationSubTab) -> Unit,
    onCopy: (String) -> Unit,
    onInsert: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalZakhrafaPalette.current
    val allStyles = remember(nameInput) { NameDecorationEngine.generateStyles(nameInput) }
    val filteredStyles = remember(allStyles, selectedCategory) {
        if (selectedCategory == DecorationCategory.ALL) allStyles
        else allStyles.filter { it.category == selectedCategory }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Dedicated Name Input Card with warm gold accent
        OutlinedTextField(
            value = nameInput,
            onValueChange = onNameChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("decoration_name_input"),
            placeholder = {
                Text(
                    text = stringResource(R.string.decoration_input_hint),
                    color = TextTertiary,
                    fontSize = 14.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.AutoFixHigh,
                    contentDescription = null,
                    tint = DecorationGold
                )
            },
            trailingIcon = {
                if (nameInput.isNotEmpty()) {
                    IconButton(onClick = { onNameChange("") }) {
                        Icon(Icons.Outlined.Close, contentDescription = "Clear", tint = TextSecondary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DecorationGold,
                unfocusedBorderColor = palette.border,
                focusedContainerColor = palette.surface,
                unfocusedContainerColor = palette.surface,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                cursorColor = DecorationGold
            )
        )

        // Sub-tab bar: Styles (40), Badges, Gaming Symbols, Borders
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(DecorationSubTab.entries) { subTab ->
                val active = subTab == selectedSubTab
                Surface(
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .testTag("decor_subtab_${subTab.name.lowercase()}")
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectSubTab(subTab) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) DecorationGold.copy(alpha = 0.18f) else palette.surfaceElevated,
                    border = BorderStroke(
                        width = if (active) 1.2.dp else 0.7.dp,
                        color = if (active) DecorationGold else palette.border
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = subTab.labelAr,
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) DecorationGold else TextPrimary
                        )
                    }
                }
            }
        }

        when (selectedSubTab) {
            DecorationSubTab.STYLES -> {
                // Category filter chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(DecorationCategory.entries) { category ->
                        val active = category == selectedCategory
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 34.dp)
                                .testTag("decor_cat_${category.id}")
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectCategory(category) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) DecorationEmerald.copy(alpha = 0.18f) else palette.surface,
                            border = BorderStroke(
                                0.8.dp,
                                if (active) DecorationEmerald else palette.border
                            )
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${category.labelAr} · ${category.labelEn}",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 11.sp,
                                    color = if (active) DecorationEmerald else TextSecondary,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                // 40 live decorated style cards
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(filteredStyles, key = { it.id }) { style ->
                        DecoratedCard(
                            style = style,
                            onCopy = { onCopy(style.result) },
                            onInsert = { onInsert(style.result) }
                        )
                    }
                }
            }

            DecorationSubTab.BADGES -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(NameDecorationEngine.premadeBadges) { badge ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = palette.surface,
                            border = BorderStroke(0.8.dp, palette.border)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = badge.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DecorationGold
                                    )
                                    Text(
                                        text = badge.text,
                                        fontSize = 16.sp,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { onCopy(badge.text) }) {
                                        Icon(
                                            Icons.Outlined.ContentCopy,
                                            contentDescription = stringResource(R.string.action_copy),
                                            tint = TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    TextButton(
                                        onClick = { onInsert(badge.text) },
                                        colors = ButtonDefaults.textButtonColors(
                                            containerColor = DecorationEmerald.copy(alpha = 0.16f),
                                            contentColor = DecorationEmerald
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(stringResource(R.string.action_insert), fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            DecorationSubTab.SYMBOLS -> {
                Text(
                    text = "رموز جاهزة لأسماء PUBG / Free Fire / الألعاب (اضغط للإدراج)",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 56.dp),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(NameDecorationEngine.gamingSymbols) { symbol ->
                        Surface(
                            modifier = Modifier
                                .height(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onInsert(symbol) },
                            shape = RoundedCornerShape(12.dp),
                            color = palette.surfaceElevated,
                            border = BorderStroke(0.8.dp, palette.border)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = symbol,
                                    fontSize = 22.sp,
                                    color = DecorationGold
                                )
                            }
                        }
                    }
                }
            }

            DecorationSubTab.BORDERS -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(NameDecorationEngine.textBorders) { borderText ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = palette.surface,
                            border = BorderStroke(0.8.dp, palette.border)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = borderText,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp,
                                    color = TextPrimary
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = { onCopy(borderText) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.ContentCopy,
                                            contentDescription = null,
                                            tint = TextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(stringResource(R.string.action_copy), color = TextSecondary)
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    TextButton(
                                        onClick = { onInsert(borderText) },
                                        colors = ButtonDefaults.textButtonColors(
                                            containerColor = DecorationGold.copy(alpha = 0.16f),
                                            contentColor = DecorationGold
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.AddCircleOutline,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(stringResource(R.string.action_insert))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DecoratedCard(
    style: DecoratedStyle,
    onCopy: () -> Unit,
    onInsert: () -> Unit
) {
    val palette = LocalZakhrafaPalette.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("decor_card_${style.id}"),
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(0.8.dp, palette.border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = style.styleName,
                    style = MaterialTheme.typography.labelSmall,
                    color = DecorationGold
                )
                Text(
                    text = style.category.labelAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = DecorationEmerald.copy(alpha = 0.85f)
                )
            }
            Text(
                text = style.result,
                fontSize = 18.sp,
                lineHeight = 26.sp,
                color = TextPrimary,
                modifier = Modifier.padding(end = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onCopy,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("decor_copy_${style.id}")
                ) {
                    Icon(
                        Icons.Outlined.ContentCopy,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        stringResource(R.string.action_copy),
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                Spacer(Modifier.width(4.dp))
                TextButton(
                    onClick = onInsert,
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = DecorationEmerald.copy(alpha = 0.16f),
                        contentColor = DecorationEmerald
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("decor_insert_${style.id}")
                ) {
                    Icon(
                        Icons.Rounded.AddCircleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        stringResource(R.string.action_insert),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
