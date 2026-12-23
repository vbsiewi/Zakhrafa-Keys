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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CountryFlagsData
import com.example.data.FlagContinent
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.DecorationEmerald
import com.example.ui.theme.LocalZakhrafaPalette
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun FlagsTab(
    searchQuery: String,
    selectedContinent: FlagContinent?,
    onSearchChange: (String) -> Unit,
    onSelectContinent: (FlagContinent?) -> Unit,
    onInsertFlag: (String) -> Unit,
    onFeedback: (view: android.view.View?, isSpecial: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalZakhrafaPalette.current
    val view = LocalView.current

    val filteredFlags = remember(searchQuery, selectedContinent) {
        CountryFlagsData.filterFlags(searchQuery, if (searchQuery.isNotBlank()) null else selectedContinent)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Verified sovereign flags notice pill
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = DecorationEmerald.copy(alpha = 0.1f),
            border = BorderStroke(0.7.dp, DecorationEmerald.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Verified,
                    contentDescription = null,
                    tint = DecorationEmerald,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.flags_notice),
                    style = MaterialTheme.typography.labelMedium,
                    color = DecorationEmerald,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Instant Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("flags_search_input"),
            placeholder = {
                Text(
                    text = stringResource(R.string.flags_search_hint),
                    color = TextTertiary,
                    fontSize = 13.sp
                )
            },
            leadingIcon = {
                Icon(Icons.Outlined.Search, contentDescription = null, tint = palette.primary)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Outlined.Close, contentDescription = "Clear search", tint = TextSecondary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = palette.primary,
                unfocusedBorderColor = palette.border,
                focusedContainerColor = palette.surface,
                unfocusedContainerColor = palette.surface,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                cursorColor = palette.primary
            )
        )

        // Continent Filter Chips (Arab World FIRST, then All, Asia, Europe, Africa, Americas, Oceania)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            item {
                val active = selectedContinent == FlagContinent.ARAB && searchQuery.isBlank()
                ContinentChip(
                    label = "${FlagContinent.ARAB.labelAr} (${CountryFlagsData.allFlags.count { it.continent == FlagContinent.ARAB }})",
                    selected = active,
                    testTag = "flag_continent_arab",
                    onClick = {
                        onSearchChange("")
                        onSelectContinent(FlagContinent.ARAB)
                    }
                )
            }
            item {
                val active = selectedContinent == null && searchQuery.isBlank()
                ContinentChip(
                    label = "الكل · All (${CountryFlagsData.allFlags.size})",
                    selected = active,
                    testTag = "flag_continent_all",
                    onClick = {
                        onSearchChange("")
                        onSelectContinent(null)
                    }
                )
            }
            items(FlagContinent.entries.filter { it != FlagContinent.ARAB }) { continent ->
                val active = selectedContinent == continent && searchQuery.isBlank()
                ContinentChip(
                    label = "${continent.labelAr} · ${continent.labelEn}",
                    selected = active,
                    testTag = "flag_continent_${continent.id}",
                    onClick = {
                        onSearchChange("")
                        onSelectContinent(continent)
                    }
                )
            }
        }

        // Responsive Flag Grid
        if (filteredFlags.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "لا توجد نتائج مطابقة · No matching country found",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 88.dp),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filteredFlags, key = { it.code }) { flag ->
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 78.dp)
                            .testTag("flag_item_${flag.code}")
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onFeedback(view, false)
                                onInsertFlag(flag.emoji)
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surface,
                        border = BorderStroke(0.8.dp, palette.border)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = flag.emoji,
                                fontSize = 30.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = flag.nameAr,
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = flag.nameEn,
                                fontSize = 9.sp,
                                color = TextTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContinentChip(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val palette = LocalZakhrafaPalette.current
    Surface(
        modifier = Modifier
            .heightIn(min = 38.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) palette.primaryContainer else palette.surfaceElevated,
        border = BorderStroke(
            width = if (selected) 1.2.dp else 0.7.dp,
            color = if (selected) palette.primary else palette.border
        )
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = CairoFontFamily,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) palette.primary else TextPrimary,
                maxLines = 1
            )
        }
    }
}
