package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.LauncherRepository
import com.example.data.model.ChatMessage
import com.example.data.model.ChatRoom
import com.example.data.model.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class CollabChatViewModel(
    private val repository: LauncherRepository?,
    private val currentUserId: String
) : ViewModel() {

    private val _selectedRoomId = MutableStateFlow<String?>(
        if (repository == null) "VN-2026-ART" else null
    )
    val selectedRoomId: StateFlow<String?> = _selectedRoomId.asStateFlow()

    private val _localRooms = MutableStateFlow(
        listOf(
            ChatRoom(
                id = "VN-2026-ART",
                ownerId = currentUserId,
                title = "Студия @vnutryanka",
                inviteCode = "VN-2026-ART",
                sharedThemeName = "Внутрянка · Монохромная печать",
                memberUids = listOf(currentUserId)
            )
        )
    )

    private val _localMessages = MutableStateFlow<Map<String, List<ChatMessage>>>(
        mapOf(
            "VN-2026-ART" to listOf(
                ChatMessage(
                    id = "msg_welcome_1",
                    roomId = "VN-2026-ART",
                    senderId = "atelier_system",
                    senderName = "Мастерская @vnutryanka",
                    text = "Добро пожаловать! Войдите через Google на вкладке выше, чтобы синхронизировать чат в Firebase.",
                    sharedPresetName = "Внутрянка · Монохромная печать",
                    sharedAccentHex = "#2B3440",
                    memberUids = listOf(currentUserId)
                )
            )
        )
    )

    val roomsState: StateFlow<UiState<List<ChatRoom>>> = if (repository != null) {
        repository.observeChatRooms(currentUserId)
            .map<List<ChatRoom>, UiState<List<ChatRoom>>> { rooms ->
                if (_selectedRoomId.value == null && rooms.isNotEmpty()) {
                    _selectedRoomId.value = rooms.first().id
                }
                UiState.Success(rooms)
            }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w(TAG, "ChatRooms observe error", root)
                emit(UiState.Error(root.message ?: "Ошибка загрузки комнат"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
    } else {
        _localRooms
            .map<List<ChatRoom>, UiState<List<ChatRoom>>> { UiState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(_localRooms.value))
    }

    val messagesState: StateFlow<UiState<List<ChatMessage>>> = _selectedRoomId
        .flatMapLatest { roomId ->
            if (roomId.isNullOrBlank()) {
                flowOf<UiState<List<ChatMessage>>>(UiState.Success(emptyList()))
            } else if (repository == null) {
                _localMessages.map { all ->
                    UiState.Success(all[roomId].orEmpty())
                }
            } else {
                repository.observeChatMessages(roomId, currentUserId)
                    .map<List<ChatMessage>, UiState<List<ChatMessage>>> { UiState.Success(it) }
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                        val root = fsErr ?: error
                        Log.w(TAG, "Messages observe error", root)
                        emit(UiState.Error(root.message ?: "Ошибка загрузки сообщений"))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _chatNotice = MutableStateFlow<String?>(null)
    val chatNotice: StateFlow<String?> = _chatNotice.asStateFlow()

    fun selectRoom(roomId: String) {
        _selectedRoomId.value = roomId
    }

    fun clearNotice() {
        _chatNotice.value = null
    }

    fun createRoom(title: String, sharedThemeName: String) {
        viewModelScope.launch {
            if (repository == null) {
                val code = "VN-${UUID.randomUUID().toString().take(4).uppercase()}"
                val room = ChatRoom(
                    id = code,
                    ownerId = currentUserId,
                    title = title.ifBlank { "Комната Внутрянки" },
                    inviteCode = code,
                    sharedThemeName = sharedThemeName,
                    memberUids = listOf(currentUserId)
                )
                _localRooms.update { it + room }
                _selectedRoomId.value = code
                _chatNotice.value = "Локальная комната создана ($code). Для онлайн-чата войдите через Google."
                return@launch
            }

            val res = repository.createChatRoom(title, sharedThemeName)
            if (res.isSuccess) {
                val room = res.getOrNull()!!
                _selectedRoomId.value = room.id
                _chatNotice.value = "Комната создана. Код приглашения: ${room.inviteCode}"
            } else {
                _chatNotice.value = res.exceptionOrNull()?.localizedMessage ?: "Ошибка создания комнаты"
            }
        }
    }

    fun joinRoom(inviteLinkOrCode: String) {
        viewModelScope.launch {
            if (repository == null) {
                val clean = inviteLinkOrCode.substringAfterLast("/").trim().uppercase()
                if (clean.isNotBlank()) {
                    val exists = _localRooms.value.any { it.id == clean }
                    if (!exists) {
                        val room = ChatRoom(
                            id = clean,
                            ownerId = currentUserId,
                            title = "Комната $clean",
                            inviteCode = clean,
                            sharedThemeName = "Внутрянка · Монохромная печать",
                            memberUids = listOf(currentUserId)
                        )
                        _localRooms.update { it + room }
                    }
                    _selectedRoomId.value = clean
                    _chatNotice.value = "Открыта комната $clean (режим превью)"
                }
                return@launch
            }

            val res = repository.joinChatRoomByCode(inviteLinkOrCode)
            if (res.isSuccess) {
                val roomId = res.getOrNull()!!
                _selectedRoomId.value = roomId
                _chatNotice.value = "Вы вошли в комнату $roomId"
            } else {
                _chatNotice.value = "Не удалось войти: проверьте код приглашения"
            }
        }
    }

    fun sendMessage(
        room: ChatRoom,
        senderName: String,
        text: String,
        sharedPresetName: String = "",
        sharedAccentHex: String = ""
    ) {
        viewModelScope.launch {
            if (repository == null) {
                val msg = ChatMessage(
                    id = "msg_${UUID.randomUUID().toString().take(8)}",
                    roomId = room.id,
                    senderId = currentUserId,
                    senderName = senderName.ifBlank { "Мастер" },
                    text = text.trim(),
                    sharedPresetName = sharedPresetName,
                    sharedAccentHex = sharedAccentHex,
                    memberUids = room.memberUids
                )
                _localMessages.update { all ->
                    val current = all[room.id].orEmpty()
                    all + (room.id to (current + msg))
                }
                return@launch
            }

            val res = repository.sendChatMessage(
                room = room,
                senderName = senderName,
                text = text,
                sharedPresetName = sharedPresetName,
                sharedAccentHex = sharedAccentHex
            )
            if (res.isFailure) {
                _chatNotice.value = res.exceptionOrNull()?.localizedMessage ?: "Ошибка отправки"
            }
        }
    }

    private companion object {
        const val TAG = "CollabChatVM"
    }
}
