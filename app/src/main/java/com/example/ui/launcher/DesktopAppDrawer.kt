package com.example.ui.launcher

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppCategory
import com.example.data.model.AppIconOverride
import com.example.data.model.IconBackingStyle
import com.example.data.model.IconShapeOption
import com.example.data.model.IconTintMode
import com.example.data.model.InstalledApp
import com.example.data.model.parseHexColor
import com.example.ui.theme.LocalAtelierColors

@Composable
internal fun AppDrawerContent(
    installedApps: List<InstalledApp>,
    iconShape: IconShapeOption,
    iconOverrides: Map<String, AppIconOverride> = emptyMap(),
    iconTintMode: IconTintMode = IconTintMode.ORIGINAL,
    iconScale: Float = 1.0f,
    backingStyle: IconBackingStyle = IconBackingStyle.SOLID_SURFACE,
    borderDp: Float = 1.2f,
    borderHex: String = "",
    paddingDp: Int = 7,
    shadowEnabled: Boolean = false,
    onLaunchApp: (String) -> Unit,
    onCreateFolder: () -> Unit,
    onAutoGroupCategoryFolders: () -> Unit = {},
    onReassignAppCategory: (InstalledApp, AppCategory) -> Unit = { _, _ -> }
) {
    val atelier = LocalAtelierColors.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<AppCategory?>(null) }
    var reassignTargetApp by remember { mutableStateOf<InstalledApp?>(null) }

    val categoryCounts = remember(installedApps) {
        installedApps.groupingBy { it.category }.eachCount()
    }
    val filtered = remember(installedApps, query, selectedCategory) {
        installedApps.filter { app ->
            val matchesQuery = query.isBlank() || app.label.contains(query, ignoreCase = true)
            val matchesCategory = selectedCategory == null || app.category == selectedCategory
            matchesQuery && matchesCategory
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(560.dp)
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Все приложения (${filtered.size})", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
            TextButton(onClick = onCreateFolder) {
                Icon(Icons.Default.CreateNewFolder, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Новая папка")
            }
        }
        Spacer(Modifier.height(6.dp))
        AppCategoryFilterStrip(
            selectedCategory = selectedCategory,
            categoryCounts = categoryCounts,
            onSelectCategory = { selectedCategory = it },
            onAutoGroupFolders = onAutoGroupCategoryFolders
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Поиск приложения...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("drawer_search_input")
        )
        Spacer(Modifier.height(10.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.packageName }) { app ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    LauncherAppTile(
                        app = app,
                        iconShape = iconShape,
                        minimalMode = false,
                        iconTintMode = iconTintMode,
                        iconScale = iconScale,
                        backingStyle = backingStyle,
                        borderDp = borderDp,
                        borderHex = borderHex,
                        paddingDp = paddingDp,
                        shadowEnabled = shadowEnabled,
                        override = iconOverrides[app.packageName],
                        onClick = { onLaunchApp(app.packageName) },
                        onLongClick = { reassignTargetApp = app }
                    )
                    Text(
                        text = app.category.shortBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = parseHexColor(app.category.defaultColorHex, atelier.accent),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { reassignTargetApp = app }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }

    reassignTargetApp?.let { target ->
        ReassignAppCategoryDialog(
            app = target,
            onSelectCategory = { newCategory -> onReassignAppCategory(target, newCategory) },
            onDismiss = { reassignTargetApp = null }
        )
    }
}
