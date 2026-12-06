package com.example.ui.studio

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LauncherProfile
import com.example.data.model.LockNotificationItem
import com.example.data.model.LockScreenCatalog
import com.example.ui.common.VnutryankaAuthorSignature
import com.example.ui.launcher.lumiaGradientBrush
import com.example.ui.theme.LocalAtelierColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LockScreenStudioScreen(
    profile: LauncherProfile,
    onBack: () -> Unit,
    onSelectLockScreenStyle: (Int) -> Unit
) {
    BackHandler { onBack() }

    val atelier = LocalAtelierColors.current
    val notifications = remember {
        mutableStateListOf(
            LockNotificationItem("n1", "Чат Внутрянки", "Тамара", "Скинула новый пресет с красным шаром!", "сейчас"),
            LockNotificationItem("n2", "Облако", "Копия настроек", "Профиль V.nutryanka.oS сохранён в облако", "2 мин"),
            LockNotificationItem("n3", "Фотостудия", "Экспорт 4K", "Слои сведены, маска штампа применена", "14 мин")
        )
    }
    var quickReplyTargetId by remember { mutableStateOf<String?>(null) }
    var replyDraft by remember { mutableStateOf("") }
    var inspectedStyleIdx by remember { mutableStateOf<Int?>(null) }
    var isPlayingTrack by remember { mutableStateOf(false) }
    var trackIdx by remember { mutableIntStateOf(0) }
    val tracks = listOf("Ночная смена — Мастерская", "Бумага и тушь — Внутрянка", "Стекло 8.1 — Сигнал")

    val timeStr = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }
    val dateStr = remember { SimpleDateFormat("EEEE, d MMMM", Locale("ru")).format(Date()) }
    val activeSpec = LockScreenCatalog.styles.getOrElse(profile.lockScreenIndex) { LockScreenCatalog.styles.first() }

    Scaffold(
        containerColor = atelier.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = onBack,
                        shape = RoundedCornerShape(2.dp),
                        color = atelier.surface,
                        border = BorderStroke(1.dp, atelier.ink),
                        modifier = Modifier.size(42.dp).testTag("lock_back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = atelier.ink)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("экраны блокировки", style = MaterialTheme.typography.headlineMedium, color = atelier.ink)
                        Text(
                            "Нажмите на стиль, чтобы сразу увидеть макет внизу; зажмите — для справки",
                            style = MaterialTheme.typography.labelSmall,
                            color = atelier.ink.copy(alpha = 0.68f)
                        )
                    }
                }
            }

            // Lumia Gradient Style Tiles with subtitle descriptions
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LockScreenCatalog.styles) { spec ->
                        val selected = profile.lockScreenIndex == spec.index
                        val tileBrush = if (selected) {
                            lumiaGradientBrush(atelier.accent)
                        } else {
                            Brush.linearGradient(listOf(atelier.surface, atelier.surface.copy(alpha = 0.84f)))
                        }
                        val fg = if (selected) Color.White else atelier.ink
                        Surface(
                            shape = RoundedCornerShape(2.dp),
                            color = Color.Transparent,
                            border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) atelier.accent else atelier.hairline),
                            modifier = Modifier
                                .width(164.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(tileBrush)
                                .combinedClickable(
                                    onClick = {
                                        onSelectLockScreenStyle(spec.index)
                                        inspectedStyleIdx = spec.index
                                    },
                                    onLongClick = {
                                        inspectedStyleIdx = spec.index
                                    }
                                )
                                .testTag("lock_style_chip_${spec.index}")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${spec.index + 1}. ${spec.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = fg,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = spec.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fg.copy(alpha = 0.82f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Clear explanation banner of the active / inspected lock style
            item {
                val shownSpec = LockScreenCatalog.styles.getOrElse(inspectedStyleIdx ?: profile.lockScreenIndex) { activeSpec }
                val detailHint = when (shownSpec.index) {
                    0 -> "Круглая печать @vnutryanka по центру сверху и классическая лента уведомлений."
                    1 -> "Тёмный театральный фон с красным прожектором, контрастными часами и событиями."
                    2 -> "Боковая полоса акцента, выравнивание часов по левому краю и чёткая строка текста."
                    3 -> "Добавляет живую панель музыкального плеера и счётчик энергорежима прямо на экран."
                    else -> "Раскладывает уведомления в две асимметричные цветные плитки в стиле Lumia."
                }
                Surface(
                    shape = RoundedCornerShape(2.dp),
                    color = atelier.surface,
                    border = BorderStroke(1.dp, atelier.accent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = atelier.accent, modifier = Modifier.size(18.dp))
                        Column {
                            Text("Выбран экран: ${shownSpec.title}", style = MaterialTheme.typography.labelMedium, color = atelier.ink, fontWeight = FontWeight.Bold)
                            Text(detailHint, style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.78f))
                        }
                    }
                }
            }

            // Live Interactive Lock Screen Frame
            item {
                val isNoirStyle = profile.lockScreenIndex == 1
                val containerBg = if (isNoirStyle) Color(0xFF0B0B0E) else atelier.surface
                val containerInk = if (isNoirStyle) Color(0xFFF7F4F0) else atelier.ink

                Surface(
                    shape = RoundedCornerShape(2.dp),
                    color = containerBg,
                    border = BorderStroke(1.5.dp, atelier.ink),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (isNoirStyle) {
                            Image(
                                painter = painterResource(id = R.drawable.img_vnutryanka_spotlight),
                                contentDescription = null,
                                modifier = Modifier.matchParentSize(),
                                contentScale = ContentScale.Crop,
                                alpha = 0.42f
                            )
                        }

                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = if (profile.lockScreenIndex == 2) Alignment.Start else Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (profile.lockScreenIndex == 0) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_vnutryanka_stamp),
                                    contentDescription = "Печать Внутрянки",
                                    modifier = Modifier.size(84.dp).clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            }

                            if (profile.lockScreenIndex == 2) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.width(4.dp).height(66.dp).background(atelier.accent))
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(text = timeStr, style = MaterialTheme.typography.displayLarge, color = containerInk)
                                        Text(
                                            text = dateStr.replaceFirstChar { it.uppercase() },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = containerInk.copy(alpha = 0.75f)
                                        )
                                    }
                                }
                            } else {
                                Text(text = timeStr, style = MaterialTheme.typography.displayLarge, color = containerInk)
                                Text(
                                    text = dateStr.replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = containerInk.copy(alpha = 0.75f)
                                )
                            }

                            if (profile.lockScreenIndex == 3) {
                                Surface(
                                    shape = RoundedCornerShape(2.dp),
                                    color = Color.Transparent,
                                    border = BorderStroke(1.dp, atelier.accent),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(lumiaGradientBrush(atelier.accent))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Ателье Внутрянка FM", style = MaterialTheme.typography.titleMedium, color = Color.White)
                                            Text(
                                                text = "${tracks[trackIdx]} · Живая панель плеера",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.85f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (isPlayingTrack) "Сейчас играет · управление без разблокировки" else "Пауза · нажмите ▶ для проигрывания",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.72f)
                                            )
                                        }
                                        Row {
                                            IconButton(onClick = { isPlayingTrack = !isPlayingTrack }) {
                                                Icon(
                                                    if (isPlayingTrack) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                    contentDescription = "Играть или пауза",
                                                    tint = Color.White
                                                )
                                            }
                                            IconButton(onClick = { trackIdx = (trackIdx + 1) % tracks.size; isPlayingTrack = true }) {
                                                Icon(Icons.Default.SkipNext, contentDescription = "Следующий трек", tint = Color.White)
                                            }
                                        }
                                    }
                                }
                            }

                            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Уведомления на экране (${notifications.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = containerInk,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Нажмите на любую карточку ниже, чтобы раскрыть быстрый ответ или убрать её",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = containerInk.copy(alpha = 0.7f)
                                )
                            }

                            if (profile.lockScreenIndex == 4 && notifications.size >= 2) {
                                // Asymmetric 2-column Lumia notification tiles
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    notifications.take(2).forEachIndexed { idx, item ->
                                        val tileBg = if (idx == 0) lumiaGradientBrush(atelier.accent) else Brush.linearGradient(listOf(atelier.background, atelier.surface))
                                        val tileFg = if (idx == 0) Color.White else atelier.ink
                                        Surface(
                                            shape = RoundedCornerShape(2.dp),
                                            color = Color.Transparent,
                                            border = BorderStroke(1.dp, atelier.hairline),
                                            modifier = Modifier
                                                .weight(if (idx == 0) 1.25f else 1f)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(tileBg)
                                                .clickable {
                                                    val pos = notifications.indexOfFirst { it.id == item.id }
                                                    if (pos >= 0) notifications[pos] = item.copy(expanded = !item.expanded)
                                                }
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(item.appName, style = MaterialTheme.typography.labelSmall, color = tileFg.copy(alpha = 0.8f))
                                                Text(item.title, style = MaterialTheme.typography.titleSmall, color = tileFg, fontWeight = FontWeight.Bold)
                                                Text(item.body, style = MaterialTheme.typography.labelSmall, color = tileFg.copy(alpha = 0.85f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }
                            } else {
                                notifications.forEach { item ->
                                    Surface(
                                        shape = RoundedCornerShape(2.dp),
                                        color = atelier.background.copy(alpha = 0.94f),
                                        border = BorderStroke(1.dp, atelier.hairline),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                val idx = notifications.indexOfFirst { it.id == item.id }
                                                if (idx >= 0) notifications[idx] = item.copy(expanded = !item.expanded)
                                            }
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Default.Notifications, contentDescription = null, tint = atelier.accent, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text("${item.appName} · ${item.timeLabel}", style = MaterialTheme.typography.labelSmall, color = atelier.accent)
                                                }
                                                IconButton(
                                                    onClick = { notifications.removeAll { it.id == item.id } },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(Icons.Default.Close, contentDescription = "Скрыть", tint = atelier.ink, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                            Text(item.title, style = MaterialTheme.typography.titleMedium, color = atelier.ink, fontWeight = FontWeight.SemiBold)
                                            Text(item.body, style = MaterialTheme.typography.bodyMedium, color = atelier.ink.copy(alpha = 0.78f))
                                            if (item.repliedText.isNotBlank()) {
                                                Spacer(Modifier.height(4.dp))
                                                Text("Ваш ответ: ${item.repliedText}", style = MaterialTheme.typography.labelSmall, color = atelier.secondaryAccent)
                                            }
                                            if (item.expanded) {
                                                Spacer(Modifier.height(8.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    OutlinedButton(
                                                        onClick = { quickReplyTargetId = item.id },
                                                        shape = RoundedCornerShape(2.dp)
                                                    ) {
                                                        Icon(Icons.AutoMirrored.Filled.Reply, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(Modifier.width(4.dp))
                                                        Text("Ответить")
                                                    }
                                                    OutlinedButton(
                                                        onClick = { notifications.removeAll { it.id == item.id } },
                                                        shape = RoundedCornerShape(2.dp)
                                                    ) {
                                                        Text("Убрать")
                                                    }
                                                }
                                            }
                                            if (quickReplyTargetId == item.id) {
                                                Spacer(Modifier.height(8.dp))
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    OutlinedTextField(
                                                        value = replyDraft,
                                                        onValueChange = { replyDraft = it },
                                                        placeholder = { Text("Быстрый ответ...") },
                                                        singleLine = true,
                                                        shape = RoundedCornerShape(2.dp),
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Surface(
                                                        onClick = {
                                                            val idx = notifications.indexOfFirst { it.id == item.id }
                                                            if (idx >= 0 && replyDraft.isNotBlank()) {
                                                                notifications[idx] = item.copy(repliedText = replyDraft, expanded = false)
                                                            }
                                                            replyDraft = ""
                                                            quickReplyTargetId = null
                                                        },
                                                        shape = RoundedCornerShape(2.dp),
                                                        color = Color.Transparent,
                                                        modifier = Modifier
                                                            .height(48.dp)
                                                            .clip(RoundedCornerShape(2.dp))
                                                            .background(lumiaGradientBrush(atelier.accent))
                                                    ) {
                                                        Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                                                            Text("ОК", color = Color.White, style = MaterialTheme.typography.labelLarge)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(4.dp))
                            Surface(
                                onClick = onBack,
                                shape = RoundedCornerShape(2.dp),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(lumiaGradientBrush(atelier.accent))
                                    .testTag("unlock_button")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.LockOpen, contentDescription = null, tint = Color.White)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Разблокировать рабочий стол", color = Color.White, style = MaterialTheme.typography.titleSmall)
                                }
                            }

                            VnutryankaAuthorSignature(
                                color = containerInk.copy(alpha = 0.68f),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
