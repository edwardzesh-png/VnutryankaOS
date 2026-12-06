package com.example.ui.studio

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.Surface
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
import com.example.ui.launcher.MetroOptionTileChip
import com.example.ui.launcher.lumiaGradientBrush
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
        containerColor = atelier.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBack,
                    shape = RoundedCornerShape(2.dp),
                    color = atelier.surface,
                    border = BorderStroke(1.dp, atelier.ink),
                    modifier = Modifier.size(42.dp).testTag("cloud_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = atelier.ink)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("облако и чат", style = MaterialTheme.typography.headlineMedium, color = atelier.ink)
                    Text(
                        "Резервные копии настроек лаунчера и комнаты для обмена темами",
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.ink.copy(alpha = 0.68f)
                    )
                }
            }

            // Metro Pivot Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                listOf(
                    Triple(0, "копии и облако", "tab_cloud_backups"),
                    Triple(1, "чат по ссылке", "tab_collab_chat")
                ).forEach { (idx, title, tag) ->
                    val active = selectedTab == idx
                    Column(
                        modifier = Modifier
                            .clickable { selectedTab = idx }
                            .testTag(tag)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = if (active) atelier.ink else atelier.ink.copy(alpha = 0.35f)
                        )
                        if (active) {
                            Spacer(Modifier.height(2.dp))
                            Box(Modifier.width(48.dp).height(3.dp).background(atelier.accent))
                        }
                    }
                }
            }

            if (isLocalPreview) {
                Surface(
                    shape = RoundedCornerShape(2.dp),
                    color = atelier.surface,
                    border = BorderStroke(1.2.dp, atelier.accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Локальный режим (ПИН 1111)",
                            style = MaterialTheme.typography.titleSmall,
                            color = atelier.ink,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Копии и чаты работают локально на устройстве. Войдите через Google, чтобы переносить их на другие устройства в облаке.",
                            style = MaterialTheme.typography.labelSmall,
                            color = atelier.ink.copy(alpha = 0.76f)
                        )
                        Surface(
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
                            shape = RoundedCornerShape(2.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(2.dp))
                                .background(lumiaGradientBrush(atelier.accent))
                                .testTag("cloud_upgrade_google_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 11.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isGoogleSigningIn) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                                } else {
                                    Icon(Icons.Default.Login, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Войти через Google", color = Color.White, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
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
    var backupLabel by remember { mutableStateOf("Снимок мастерской") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(2.dp),
                color = atelier.surface,
                border = BorderStroke(1.dp, atelier.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Сохранение копии интерфейса", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
                    Text(
                        "Запоминает выбранную тему, сетку, жесты, обои и расположение плиток — можно вернуть в один клик",
                        style = MaterialTheme.typography.bodySmall,
                        color = atelier.ink.copy(alpha = 0.72f)
                    )
                    OutlinedTextField(
                        value = backupLabel,
                        onValueChange = { backupLabel = it },
                        label = { Text("Название резервной копии") },
                        singleLine = true,
                        shape = RoundedCornerShape(2.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Surface(
                        onClick = { onCreateBackup(backupLabel) },
                        shape = RoundedCornerShape(2.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(2.dp))
                            .background(lumiaGradientBrush(atelier.accent))
                            .testTag("create_backup_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text("Создать точку восстановления", color = Color.White, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
        }

        when (backupsState) {
            is UiState.Loading -> item { CircularProgressIndicator(color = atelier.accent) }
            is UiState.Error -> item { Text(backupsState.message, color = atelier.secondaryAccent) }
            is UiState.Success -> {
                if (backupsState.data.isEmpty()) {
                    item {
                        Text(
                            "Резервных копий пока нет. Нажмите «Создать точку восстановления» выше.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = atelier.ink.copy(alpha = 0.7f)
                        )
                    }
                } else {
                    items(backupsState.data, key = { it.id }) { bkp ->
                        Surface(
                            shape = RoundedCornerShape(2.dp),
                            color = atelier.surface,
                            border = BorderStroke(1.dp, atelier.hairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(bkp.label, style = MaterialTheme.typography.titleMedium, color = atelier.ink)
                                    Text(bkp.deviceName, style = MaterialTheme.typography.labelSmall, color = atelier.accent)
                                }
                                Text(bkp.summary, style = MaterialTheme.typography.bodyMedium, color = atelier.ink.copy(alpha = 0.72f))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { onRestoreBackup(bkp) },
                                        shape = RoundedCornerShape(2.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Восстановить")
                                    }
                                    IconButton(onClick = { onDeleteBackup(bkp.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = atelier.secondaryAccent)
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
                Surface(
                    onClick = onClearNotice,
                    shape = RoundedCornerShape(2.dp),
                    color = atelier.ink
                ) {
                    Text(chatNotice, color = atelier.background, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(10.dp))
                }
            }
        }

        // Clear explanation + compact Create/Join box
        item {
            Surface(
                shape = RoundedCornerShape(2.dp),
                color = atelier.surface,
                border = BorderStroke(1.dp, atelier.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Комнаты общения и обмена темами", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
                    Text(
                        "Создайте свою комнату или введите код приглашения — переписка и ссылка для друзей сразу откроются ниже.",
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.ink.copy(alpha = 0.7f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newRoomTitle,
                            onValueChange = { newRoomTitle = it },
                            label = { Text("Название новой комнаты") },
                            singleLine = true,
                            shape = RoundedCornerShape(2.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            onClick = { onCreateRoom(newRoomTitle) },
                            shape = RoundedCornerShape(2.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .height(52.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(lumiaGradientBrush(atelier.accent))
                                .testTag("create_chat_room_button")
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                                Text("Создать", color = Color.White, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = inviteInput,
                            onValueChange = { inviteInput = it },
                            label = { Text("Код приглашения или ссылка") },
                            singleLine = true,
                            shape = RoundedCornerShape(2.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = { if (inviteInput.isNotBlank()) onJoinRoom(inviteInput) },
                            shape = RoundedCornerShape(2.dp),
                            modifier = Modifier.height(52.dp).testTag("join_chat_room_button")
                        ) {
                            Icon(Icons.Default.Link, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Войти")
                        }
                    }
                }
            }
        }

        // Room switcher immediately below create/join
        if (rooms.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Ваши комнаты (${rooms.size}):", style = MaterialTheme.typography.labelMedium, color = atelier.ink)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(rooms, key = { it.id }) { room ->
                            MetroOptionTileChip(
                                selected = room.id == activeRoom?.id,
                                label = "${room.title} · ${room.inviteCode}",
                                cornerDp = 2,
                                onClick = { onSelectRoom(room.id) }
                            )
                        }
                    }
                }
            }
        }

        if (activeRoom != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(2.dp),
                    color = atelier.surface,
                    border = BorderStroke(1.2.dp, atelier.accent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(activeRoom.title, style = MaterialTheme.typography.titleMedium, color = atelier.ink)
                            Text(
                                "Ссылка: vnutryanka://chat/${activeRoom.inviteCode} · Участников: ${activeRoom.memberUids.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = atelier.accent
                            )
                        }
                        IconButton(onClick = { onCopyInviteLink(activeRoom.inviteCode) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Копировать ссылку")
                        }
                        IconButton(onClick = { onShareInviteLink(activeRoom.inviteCode) }) {
                            Icon(Icons.Default.Share, contentDescription = "Поделиться ссылкой")
                        }
                    }
                }
            }

            when (messagesState) {
                is UiState.Loading -> item { CircularProgressIndicator(color = atelier.accent) }
                is UiState.Error -> item { Text(messagesState.message, color = atelier.secondaryAccent) }
                is UiState.Success -> {
                    items(messagesState.data, key = { it.id }) { msg ->
                        val isMine = msg.senderId == currentUserId
                        Surface(
                            shape = RoundedCornerShape(2.dp),
                            color = if (isMine) atelier.accent.copy(alpha = 0.14f) else atelier.surface,
                            border = BorderStroke(1.dp, atelier.hairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(msg.senderName, style = MaterialTheme.typography.labelSmall, color = atelier.accent, fontWeight = FontWeight.Bold)
                                Text(msg.text, style = MaterialTheme.typography.bodyLarge, color = atelier.ink)
                                if (msg.sharedPresetName.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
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
                MetroOptionTileChip(
                    selected = sharePreset,
                    label = if (sharePreset) "✓ Тема «${ThemeCatalog.byId(profile.activeThemeId).name}» прикреплена" else "+ Прикрепить текущую тему к сообщению",
                    cornerDp = 2,
                    onClick = { sharePreset = !sharePreset }
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        placeholder = { Text("Написать сообщение в комнату...") },
                        singleLine = true,
                        shape = RoundedCornerShape(2.dp),
                        modifier = Modifier.weight(1f).testTag("chat_message_input")
                    )
                    Surface(
                        onClick = {
                            if (messageText.isNotBlank()) {
                                onSendMessage(activeRoom, messageText, sharePreset)
                                messageText = ""
                            }
                        },
                        shape = RoundedCornerShape(2.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .height(54.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(lumiaGradientBrush(atelier.accent))
                            .testTag("send_chat_message_button")
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Отправить", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}
