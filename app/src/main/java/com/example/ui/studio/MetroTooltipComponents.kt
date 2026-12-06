package com.example.ui.studio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.MetroTileStyle
import com.example.ui.launcher.resolveMetroTileVisual
import com.example.ui.theme.LocalAtelierColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetroButtonTooltipBox(
    tooltipTitle: String,
    tooltipText: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val state = rememberTooltipState()
    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = {
            PlainTooltip(
                shape = RoundedCornerShape(2.dp),
                containerColor = atelier.ink,
                contentColor = atelier.background
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(tooltipTitle, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Text(tooltipText, style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        state = state,
        modifier = modifier
    ) {
        content()
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HubVisualLiveTile(
    title: String,
    tooltipText: String,
    tileStyle: MetroTileStyle,
    accent: Color,
    corner: Dp,
    isPrimaryAccent: Boolean,
    showTooltipPins: Boolean,
    tag: String,
    onClick: () -> Unit,
    onShowTooltipBanner: (title: String, text: String) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.(fg: Color) -> Unit
) {
    val visual = resolveMetroTileVisual(tileStyle, accent, isPrimaryAccent = isPrimaryAccent)
    val tooltipState = rememberTooltipState(isPersistent = false)
    val scope = rememberCoroutineScope()

    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = {
            PlainTooltip(
                shape = RoundedCornerShape(2.dp),
                containerColor = LocalAtelierColors.current.ink,
                contentColor = LocalAtelierColors.current.background
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Text(tooltipText, style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        state = tooltipState,
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(corner),
            color = Color.Transparent,
            border = visual.border,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(corner))
                .background(visual.brush)
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = {
                        onShowTooltipBanner(title, tooltipText)
                        scope.launch { tooltipState.show() }
                    }
                )
                .testTag(tag)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(11.dp)
            ) {
                content(visual.foreground)

                if (showTooltipPins) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(28.dp)
                            .clip(RoundedCornerShape(corner.coerceAtLeast(2.dp)))
                            .background(visual.foreground.copy(alpha = 0.18f))
                            .clickable {
                                onShowTooltipBanner(title, tooltipText)
                                scope.launch { tooltipState.show() }
                            }
                            .testTag("${tag}_tooltip_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.HelpOutline,
                            contentDescription = "Подсказка: $title",
                            tint = visual.foreground,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HubActiveTooltipBanner(
    title: String,
    text: String,
    corner: Dp,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    Surface(
        shape = RoundedCornerShape(corner),
        color = atelier.ink,
        border = BorderStroke(1.5.dp, atelier.accent),
        modifier = modifier
            .fillMaxWidth()
            .testTag("hub_active_tooltip_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = atelier.accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = atelier.background,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.background.copy(alpha = 0.88f)
                )
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Закрыть подсказку",
                    tint = atelier.background,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
