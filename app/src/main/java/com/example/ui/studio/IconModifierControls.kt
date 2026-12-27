package com.example.ui.studio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CustomIconShapeOption
import com.example.data.model.IconMaskOption
import com.example.data.model.IconShapeOption
import com.example.ui.launcher.IconModifierPreset
import com.example.ui.launcher.IconPackModifierHelper
import com.example.ui.launcher.iconPackMaskOverlay
import com.example.ui.launcher.lumiaGradientBrush
import com.example.ui.launcher.resolveCustomComposeIconShape
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors

@Composable
internal fun PerAppModifierPresetRow(
    selectedShapeKey: String,
    selectedMaskKey: String,
    onApplyPreset: (IconModifierPreset) -> Unit
) {
    val atelier = LocalAtelierColors.current
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(IconPackModifierHelper.quickPresets, key = { it.id }) { preset ->
            val active = CustomIconShapeOption.fromRaw(selectedShapeKey) == preset.shape &&
                IconMaskOption.fromRaw(selectedMaskKey) == preset.mask
            LiquidGlassSurface(
                tier = if (active) LiquidGlassTier.ELEVATED else LiquidGlassTier.SUBTLE,
                shape = RoundedCornerShape(14.dp),
                highlighted = active,
                accentColor = atelier.accent,
                onClick = { onApplyPreset(preset) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("icon_override_preset_${preset.id}"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val previewShape = resolveCustomComposeIconShape(preset.shape, IconShapeOption.SQUIRCLE)
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(previewShape)
                            .background(lumiaGradientBrush(atelier.accent))
                            .iconPackMaskOverlay(
                                mask = preset.mask,
                                shape = previewShape,
                                accentColor = atelier.accent,
                                inkColor = atelier.ink,
                                intensity = preset.maskIntensity
                            )
                    )
                    Text(
                        text = preset.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = atelier.ink,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
internal fun PerAppShapePickerRow(
    globalShape: IconShapeOption,
    selectedShapeKey: String,
    accentColor: Color,
    onSelectShape: (CustomIconShapeOption) -> Unit
) {
    val atelier = LocalAtelierColors.current
    val selectedOption = CustomIconShapeOption.fromRaw(selectedShapeKey)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(CustomIconShapeOption.entries, key = { it.name }) { option ->
            val selected = option == selectedOption
            val previewShape = resolveCustomComposeIconShape(option, globalShape)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (selected) accentColor.copy(alpha = 0.16f) else atelier.surface.copy(alpha = 0.55f),
                border = BorderStroke(
                    width = if (selected) 1.8.dp else 1.dp,
                    color = if (selected) accentColor else atelier.hairline
                ),
                modifier = Modifier
                    .width(74.dp)
                    .heightIn(min = 76.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelectShape(option) }
                    .testTag("icon_override_shape_${option.name}")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(previewShape)
                            .background(
                                if (selected) lumiaGradientBrush(accentColor)
                                else Brush.linearGradient(
                                    listOf(atelier.ink.copy(alpha = 0.16f), atelier.ink.copy(alpha = 0.08f))
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = if (selected) Color.White.copy(alpha = 0.65f) else atelier.ink.copy(alpha = 0.25f),
                                shape = previewShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Выбрана форма ${option.label}",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = atelier.ink,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
internal fun PerAppMaskPickerRow(
    globalShape: IconShapeOption,
    selectedShapeKey: String,
    selectedMaskKey: String,
    maskIntensity: Float,
    accentColor: Color,
    onSelectMask: (IconMaskOption) -> Unit
) {
    val atelier = LocalAtelierColors.current
    val selectedMask = IconMaskOption.fromRaw(selectedMaskKey)
    val previewShape = resolveCustomComposeIconShape(
        CustomIconShapeOption.fromRaw(selectedShapeKey),
        globalShape
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(IconMaskOption.entries, key = { it.name }) { mask ->
            val selected = mask == selectedMask
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (selected) accentColor.copy(alpha = 0.16f) else atelier.surface.copy(alpha = 0.55f),
                border = BorderStroke(
                    width = if (selected) 1.8.dp else 1.dp,
                    color = if (selected) accentColor else atelier.hairline
                ),
                modifier = Modifier
                    .width(86.dp)
                    .heightIn(min = 82.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelectMask(mask) }
                    .testTag("icon_override_mask_${mask.name}")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(previewShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(accentColor.copy(alpha = 0.85f), atelier.primary.copy(alpha = 0.72f))
                                )
                            )
                            .iconPackMaskOverlay(
                                mask = mask,
                                shape = previewShape,
                                accentColor = accentColor,
                                inkColor = atelier.ink,
                                intensity = if (mask == IconMaskOption.NONE) 0f else maskIntensity.coerceAtLeast(0.55f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color.Black.copy(alpha = 0.45f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Выбрана маска ${mask.label}",
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = mask.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = atelier.ink,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
