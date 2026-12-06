package com.example.ui.launcher

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppCategory
import com.example.data.model.InstalledApp
import com.example.data.model.parseHexColor
import com.example.ui.theme.LocalAtelierColors
import com.example.ui.theme.LocalStudioTokens

@Composable
fun AppCategoryFilterStrip(
    selectedCategory: AppCategory?,
    categoryCounts: Map<AppCategory, Int>,
    onSelectCategory: (AppCategory?) -> Unit,
    onAutoGroupFolders: () -> Unit,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    val tokens = LocalStudioTokens.current
    val chipRadius = tokens.chipRadiusDp.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item(key = "auto_group_action") {
                Surface(
                    onClick = onAutoGroupFolders,
                    shape = RoundedCornerShape(chipRadius),
                    color = atelier.accent,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("auto_group_folders_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderCopy,
                            contentDescription = "Авто-папки",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Авто-папки",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            item(key = "cat_all") {
                val active = selectedCategory == null
                val total = categoryCounts.values.sum()
                Surface(
                    onClick = { onSelectCategory(null) },
                    shape = RoundedCornerShape(chipRadius),
                    color = if (active) atelier.primary else atelier.surface,
                    border = BorderStroke(1.dp, if (active) atelier.primary else atelier.hairline),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("cat_filter_all")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Все ($total)",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) MaterialTheme.colorScheme.onPrimary else atelier.ink
                        )
                    }
                }
            }

            items(AppCategory.entries, key = { it.name }) { category ->
                val active = selectedCategory == category
                val count = categoryCounts[category] ?: 0
                val catColor = parseHexColor(category.defaultColorHex, atelier.accent)
                Surface(
                    onClick = { onSelectCategory(if (active) null else category) },
                    shape = RoundedCornerShape(chipRadius),
                    color = if (active) catColor else atelier.surface,
                    border = BorderStroke(1.dp, if (active) catColor else atelier.hairline),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("cat_filter_${category.name}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (active) Color.White else catColor)
                        )
                        Text(
                            text = "${category.folderName} ($count)",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) Color.White else atelier.ink
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppCategoryPillButton(
    app: InstalledApp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val catColor = parseHexColor(app.category.defaultColorHex)
    val tokens = LocalStudioTokens.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(tokens.chipRadiusDp.dp),
        color = catColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, catColor.copy(alpha = 0.45f)),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("app_category_pill_${app.packageName}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = if (app.manualOverride) "${app.category.shortBadge}*" else app.category.shortBadge,
                style = MaterialTheme.typography.labelSmall,
                color = catColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ReassignAppCategoryDialog(
    app: InstalledApp,
    onSelectCategory: (AppCategory) -> Unit,
    onDismiss: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val tokens = LocalStudioTokens.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "Категория для «${app.label}»",
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Текущая: ${app.category.folderName} (${app.category.title}) · источник: ${app.categorySource}",
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.ink.copy(alpha = 0.72f)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppCategory.entries.forEach { category ->
                    val selected = app.category == category
                    val catColor = parseHexColor(category.defaultColorHex, atelier.accent)
                    Surface(
                        onClick = {
                            onSelectCategory(category)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(tokens.chipRadiusDp.dp),
                        color = if (selected) catColor.copy(alpha = 0.16f) else atelier.surface,
                        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) catColor else atelier.hairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("assign_cat_${category.name}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(catColor)
                                )
                                Column {
                                    Text(
                                        text = category.folderName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = atelier.ink
                                    )
                                    Text(
                                        text = category.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = atelier.ink.copy(alpha = 0.68f)
                                    )
                                }
                            }
                            if (selected) {
                                Icon(Icons.Default.Check, contentDescription = "Выбрано", tint = catColor)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Закрыть")
            }
        }
    )
}
