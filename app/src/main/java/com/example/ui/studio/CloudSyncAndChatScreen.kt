package com.example.ui.studio

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ChatRoom
import com.example.data.model.CloudBackup
import com.example.data.model.LauncherProfile
import com.example.data.model.ThemeCatalog
import com.example.data.model.UiState
import com.example.data.model.parseHexColor
import com.example.ui.auth.onGoogleSignInClicked
import com.example.ui.theme.LiquidGlassChip
import com.example.ui.theme.LiquidGlassDefaults
import com.example.ui.theme.LiquidGlassIconBadge
import com.example.ui.theme.LiquidGlassPillButton
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors
import com.example.viewmodel.CollabChatViewModel

@Composable
fun CloudSyncAndChatScreen(
    profile: LauncherProfile,
    currentUserId: String,
    isLocalPreview: Boolean,
    backupsState: UiState<List<CloudBackup>>,
    chatViewModel: CollabChatViewModel,
    pendingInviteCode: String?,
    onConsumedInvite: () -> Unit,
    onBack: () -> Unit,
    onCreateBackup: (String) -> Unit,
    onRestoreBackup: (CloudBackup) -> Unit,
    onDeleteBackup: (String) -> Unit,
    onNotify: (String) -> Unit,
    onGoogleAuthSuccess: () -> Unit
) {
    BackHandler { onBack() }

    val atelier = LocalAtelierColors.current
    val isDark = atelier.isDark
    val glassAccent = LiquidGlassDefaults.SignatureCobalt
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var selectedTab by remember { mutableIntStateOf(if (pendingInviteCode != null) 1 else 0) }
    var isGoogleSigningIn by remember { mutableStateOf(false) }

    val roomsState by chatViewModel.roomsState.collectAsStateWithLifecycle()
    val selectedRoomId by chatViewModel.selectedRoomId.collectAsStateWithLifecycle()
    val messagesState by chatViewModel.messagesState.collectAsStateWithLifecycle()
    val chatNotice by chatViewModel.chatNotice.collectAsStateWithLifecycle()

    LaunchedEffect(pendingInviteCode) {
        if (!pendingInviteCode.isNullOrBlank()) {
            selectedTab = 1
            chatViewModel.joinRoom(pendingInviteCode)
            onConsumedInvite()
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LiquidGlassSurface(
                tier = LiquidGlassTier.ELEVATED,
                shape = RoundedCornerShape(22.dp),
                isDark = isDark,
                accentColor = glassAccent,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LiquidGlassIconBadge(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад",
                        onClick = onBack,
                        size = 44.dp,
                        isDark = isDark,
                        accentColor = glassAccent,
                        modifier = Modifier.testTag("cloud_back_button")
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Облако и чат",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = atelier.ink
                        )
                        Text(
                            text = "Резервные копии лаунчера и комнаты для обмена темами",
                            style = MaterialTheme.typography.labelSmall,
                            color = atelier.ink.copy(alpha = 0.72f)
                        )
                    }
                }
            }

            // Liquid Glass Pivot Segment Switcher
            LiquidGlassSurface(
                tier = LiquidGlassTier.SUBTLE,
                shape = RoundedCornerShape(18.dp),
                isDark = isDark,
                accentColor = glassAccent,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                contentPadding = PaddingValues(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Triple(0, "Копии и облако", "tab_cloud_backups"),
                        Triple(1, "Чат по ссылке", "tab_collab_chat")
                    ).forEach { (idx, title, tag) ->
                        LiquidGlassChip(
                            label = title,
                            selected = selectedTab == idx,
                            isDark = isDark,
                            accentColor = glassAccent,
                            onClick = { selectedTab = idx },
                            modifier = Modifier
                                .weight(1f)
                                .testTag(tag)
                        )
                    }
                }
            }

            if (isLocalPreview) {
                LiquidGlassSurface(
                    tier = LiquidGlassTier.ELEVATED,
                    shape = RoundedCornerShape(22.dp),
                    isDark = isDark,
                    accentColor = glassAccent,
                    highlighted = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Локальный режим (без облака)",
                            style = MaterialTheme.typography.titleSmall,
                            color = atelier.ink,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Копии и чаты сохраняются локально на устройстве. Войдите через Google, чтобы включить синхронизацию с Firestore.",
                            style = MaterialTheme.typography.labelSmall,
                            color = atelier.ink.copy(alpha = 0.78f)
                        )
                        LiquidGlassPillButton(
                            text = if (isGoogleSigningIn) "Вход..." else "Войти через Google (включить облако)",
                            icon = Icons.Default.Login,
                            accentColor = glassAccent,
                            isDark = isDark,
                            primary = true,
                            enabled = !isGoogleSigningIn,
                            onClick = {
                                if (!isGoogleSigningIn) {
                                    isGoogleSigningIn = true
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = {
                                            isGoogleSigningIn = false
                                            onGoogleAuthSuccess()
                                        },
                                        onAuthError = { msg ->
                                            isGoogleSigningIn = false
                                            onNotify(msg)
                                        },
                                        scope = scope,
                                        onAuthCancelled = {
                                            isGoogleSigningIn = false
                                        }
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cloud_upgrade_google_button")
                        )
                    }
                }
            }

            if (selectedTab == 0) {
                CloudBackupsTab(
                    backupsState = backupsState,
                    onCreateBackup = onCreateBackup,
                    onRestoreBackup = onRestoreBackup,
                    onDeleteBackup = onDeleteBackup
                )
            } else {
                CollabChatTab(
                    profile = profile,
                    currentUserId = currentUserId,
                    roomsState = roomsState,
                    selectedRoomId = selectedRoomId,
                    messagesState = messagesState,
                    chatNotice = chatNotice,
                    onSelectRoom = { chatViewModel.selectRoom(it) },
                    onCreateRoom = { title ->
                        val activeThemeName = ThemeCatalog.byId(profile.activeThemeId).name
                        chatViewModel.createRoom(title, activeThemeName)
                    },
                    onJoinRoom = { code -> chatViewModel.joinRoom(code) },
                    onSendMessage = { room, msg, sharePreset ->
                        val themeName = if (sharePreset) ThemeCatalog.byId(profile.activeThemeId).name else ""
                        val accent = if (sharePreset) profile.accentHex else ""
                        chatViewModel.sendMessage(room, profile.displayName, msg, themeName, accent)
                    },
                    onCopyInviteLink = { code ->
                        val link = "vnutryanka://chat/$code"
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Invite Link", link))
                        onNotify("Ссылка-приглашение скопирована: $link")
                    },
                    onShareInviteLink = { code ->
                        val link = "vnutryanka://chat/$code"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Присоединяйся в студию V.nutryanka.oS: $link (код: $code)")
                        }
                        context.startActivity(Intent.createChooser(intent, "Отправить приглашение"))
                    },
                    onClearNotice = { chatViewModel.clearNotice() }
                )
            }
        }
    }
}

@Composable
private fun CloudBackupsTab(
    backupsState: UiState<List<CloudBackup>>,
    onCreateBackup: (String) -> Unit,
    onRestoreBackup: (CloudBackup) -> Unit,
    onDeleteBackup: (String) -> Unit
) {
    val atelier = LocalAtelierColors.current
    val isDark = atelier.isDark
    val glassAccent = LiquidGlassDefaults.SignatureCobalt
    var backupLabel by remember { mutableStateOf("Снимок мастерской") }
    var restoreTarget by remember { mutableStateOf<CloudBackup?>(null) }
    var deleteTarget by remember { mutableStateOf<CloudBackup?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LiquidGlassSurface(
                tier = LiquidGlassTier.ELEVATED,
                shape = RoundedCornerShape(22.dp),
                isDark = isDark,
                accentColor = glassAccent,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Сохранение копии интерфейса", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = atelier.ink)
                    Text(
                        "Запоминает выбранную тему, сетку, жесты, обои и расположение плиток — можно вернуть в один клик",
                        style = MaterialTheme.typography.bodySmall,
                        color = atelier.ink.copy(alpha = 0.74f)
                    )
                    OutlinedTextField(
                        value = backupLabel,
                        onValueChange = { backupLabel = it },
                        label = { Text("Название резервной копии") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LiquidGlassPillButton(
                        text = "Создать точку восстановления",
                        icon = Icons.Default.CloudUpload,
                        accentColor = glassAccent,
                        isDark = isDark,
                        primary = true,
                        onClick = { onCreateBackup(backupLabel) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_backup_button")
                    )
                }
            }
        }

        when (backupsState) {
            is UiState.Loading -> item { CircularProgressIndicator(color = glassAccent) }
            is UiState.Error -> item { Text(backupsState.message, color = atelier.secondaryAccent) }
            is UiState.Success -> {
                if (backupsState.data.isEmpty()) {
                    item {
                        LiquidGlassSurface(
                            tier = LiquidGlassTier.SUBTLE,
                            shape = RoundedCornerShape(18.dp),
                            isDark = isDark,
                            accentColor = glassAccent,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Text(
                                "Резервных копий пока нет. Нажмите «Создать точку восстановления» выше.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = atelier.ink.copy(alpha = 0.76f)
                            )
                        }
                    }
                } else {
                    items(backupsState.data, key = { it.id }) { bkp ->
                        LiquidGlassSurface(
                            tier = LiquidGlassTier.CARD,
                            shape = RoundedCornerShape(20.dp),
                            isDark = isDark,
                            accentColor = glassAccent,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(bkp.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = atelier.ink)
                                    Text(bkp.deviceName, style = MaterialTheme.typography.labelSmall, color = glassAccent, fontWeight = FontWeight.SemiBold)
                                }
                                Text(bkp.summary, style = MaterialTheme.typography.bodyMedium, color = atelier.ink.copy(alpha = 0.76f))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LiquidGlassPillButton(
                                        text = "Восстановить",
                                        icon = Icons.Default.Restore,
                                        accentColor = glassAccent,
                                        isDark = isDark,
                                        primary = false,
                                        onClick = { restoreTarget = bkp },
                                        modifier = Modifier.weight(1f)
                                    )
                                    LiquidGlassIconBadge(
                                        icon = Icons.Default.Delete,
                                        contentDescription = "Удалить",
                                        onClick = { deleteTarget = bkp },
                                        size = 48.dp,
                                        isDark = isDark,
                                        accentColor = atelier.secondaryAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    restoreTarget?.let { target ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { restoreTarget = null },
            title = { Text("Восстановить снимок?") },
            text = { Text("Применить «${target.label}» к облачному профилю и локальным настройкам (включая папки, виджеты и частицы)?") },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        onRestoreBackup(target)
                        restoreTarget = null
                    }
                ) { Text("Восстановить") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { restoreTarget = null }) { Text("Отмена") }
            }
        )
    }

    deleteTarget?.let { target ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Удалить снимок?") },
            text = { Text("Копия «${target.label}» будет удалена без возможности восстановления.") },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        onDeleteBackup(target.id)
                        deleteTarget = null
                    }
                ) { Text("Удалить") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { deleteTarget = null }) { Text("Отмена") }
            }
        )
    }
}

@Composable
private fun CollabChatTab(
    profile: LauncherProfile,
    currentUserId: String,
    roomsState: UiState<List<ChatRoom>>,
    selectedRoomId: String?,
    messagesState: UiState<List<com.example.data.model.ChatMessage>>,
    chatNotice: String?,
    onSelectRoom: (String) -> Unit,
    onCreateRoom: (String) -> Unit,
    onJoinRoom: (String) -> Unit,
    onSendMessage: (ChatRoom, String, Boolean) -> Unit,
    onCopyInviteLink: (String) -> Unit,
    onShareInviteLink: (String) -> Unit,
    onClearNotice: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val isDark = atelier.isDark
    val glassAccent = LiquidGlassDefaults.SignatureCobalt
    var newRoomTitle by remember { mutableStateOf("Студия @vnutryanka") }
    var inviteInput by remember { mutableStateOf("") }
    var messageText by remember { mutableStateOf("") }
    var sharePreset by remember { mutableStateOf(false) }

    val rooms = (roomsState as? UiState.Success)?.data ?: emptyList()
    val activeRoom = rooms.firstOrNull { it.id == selectedRoomId } ?: rooms.firstOrNull()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (chatNotice != null) {
            item {
                LiquidGlassSurface(
                    tier = LiquidGlassTier.ELEVATED,
                    shape = RoundedCornerShape(16.dp),
                    isDark = isDark,
                    accentColor = glassAccent,
                    highlighted = true,
                    onClick = onClearNotice,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Text(chatNotice, color = atelier.ink, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                }
            }
        }

        // Create / Join glass panel
        item {
            LiquidGlassSurface(
                tier = LiquidGlassTier.ELEVATED,
                shape = RoundedCornerShape(22.dp),
                isDark = isDark,
                accentColor = glassAccent,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Комнаты общения и обмена темами", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = atelier.ink)
                    Text(
                        "Создайте свою комнату или введите код приглашения — переписка и ссылка для друзей сразу откроются ниже.",
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.ink.copy(alpha = 0.72f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newRoomTitle,
                            onValueChange = { newRoomTitle = it },
                            label = { Text("Название новой комнаты") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassPillButton(
                            text = "Создать",
                            accentColor = glassAccent,
                            isDark = isDark,
                            primary = true,
                            onClick = { onCreateRoom(newRoomTitle) },
                            modifier = Modifier
                                .heightIn(min = 50.dp)
                                .testTag("create_chat_room_button")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = inviteInput,
                            onValueChange = { inviteInput = it },
                            label = { Text("Код приглашения или ссылка") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassPillButton(
                            text = "Войти",
                            icon = Icons.Default.Link,
                            accentColor = glassAccent,
                            isDark = isDark,
                            primary = false,
                            onClick = { if (inviteInput.isNotBlank()) onJoinRoom(inviteInput) },
                            modifier = Modifier
                                .heightIn(min = 50.dp)
                                .testTag("join_chat_room_button")
                        )
                    }
                }
            }
        }

        // Room switcher immediately below create/join
        if (rooms.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Ваши комнаты (${rooms.size}):", style = MaterialTheme.typography.labelMedium, color = atelier.ink, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(rooms, key = { it.id }) { room ->
                            LiquidGlassChip(
                                label = "${room.title} · ${room.inviteCode}",
                                selected = room.id == activeRoom?.id,
                                isDark = isDark,
                                accentColor = glassAccent,
                                onClick = { onSelectRoom(room.id) }
                            )
                        }
                    }
                }
            }
        }

        if (activeRoom != null) {
            item {
                LiquidGlassSurface(
                    tier = LiquidGlassTier.ELEVATED,
                    shape = RoundedCornerShape(20.dp),
                    isDark = isDark,
                    accentColor = glassAccent,
                    highlighted = true,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(activeRoom.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = atelier.ink)
                            Text(
                                "Ссылка: vnutryanka://chat/${activeRoom.inviteCode} · Участников: ${activeRoom.memberUids.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = glassAccent
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            LiquidGlassIconBadge(
                                icon = Icons.Default.ContentCopy,
                                contentDescription = "Копировать ссылку",
                                onClick = { onCopyInviteLink(activeRoom.inviteCode) },
                                size = 44.dp,
                                isDark = isDark,
                                accentColor = glassAccent
                            )
                            LiquidGlassIconBadge(
                                icon = Icons.Default.Share,
                                contentDescription = "Поделиться ссылкой",
                                onClick = { onShareInviteLink(activeRoom.inviteCode) },
                                size = 44.dp,
                                isDark = isDark,
                                accentColor = glassAccent
                            )
                        }
                    }
                }
            }

            when (messagesState) {
                is UiState.Loading -> item { CircularProgressIndicator(color = glassAccent) }
                is UiState.Error -> item { Text(messagesState.message, color = atelier.secondaryAccent) }
                is UiState.Success -> {
                    items(messagesState.data, key = { it.id }) { msg ->
                        val isMine = msg.senderId == currentUserId
                        LiquidGlassSurface(
                            tier = if (isMine) LiquidGlassTier.ELEVATED else LiquidGlassTier.CARD,
                            shape = RoundedCornerShape(18.dp),
                            isDark = isDark,
                            accentColor = glassAccent,
                            highlighted = isMine,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(msg.senderName, style = MaterialTheme.typography.labelSmall, color = glassAccent, fontWeight = FontWeight.Bold)
                                Text(msg.text, style = MaterialTheme.typography.bodyLarge, color = atelier.ink)
                                if (msg.sharedPresetName.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(parseHexColor(msg.sharedAccentHex))
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text("Тема: ${msg.sharedPresetName}", style = MaterialTheme.typography.labelSmall, color = atelier.ink)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                LiquidGlassChip(
                    label = if (sharePreset) "✓ Тема «${ThemeCatalog.byId(profile.activeThemeId).name}» прикреплена" else "+ Прикрепить текущую тему к сообщению",
                    selected = sharePreset,
                    isDark = isDark,
                    accentColor = glassAccent,
                    onClick = { sharePreset = !sharePreset }
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        placeholder = { Text("Написать сообщение в комнату...") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f).testTag("chat_message_input")
                    )
                    LiquidGlassIconBadge(
                        icon = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Отправить",
                        onClick = {
                            if (messageText.isNotBlank()) {
                                onSendMessage(activeRoom, messageText, sharePreset)
                                messageText = ""
                            }
                        },
                        size = 52.dp,
                        isDark = isDark,
                        accentColor = glassAccent,
                        highlighted = true,
                        modifier = Modifier.testTag("send_chat_message_button")
                    )
                }
            }
        }
    }
}
