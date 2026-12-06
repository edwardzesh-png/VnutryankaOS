package com.example.system

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Build
import com.example.service.VnutryankaNotificationListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ActiveMediaState(
    val hasSession: Boolean = false,
    val isPlaying: Boolean = false,
    val title: String = "Медиа не воспроизводится",
    val artist: String = "Запустите музыку или подкаст на устройстве",
    val packageName: String = "",
    val canControl: Boolean = false
)

/**
 * Connects to Android MediaSessionManager via VnutryankaNotificationListener so the launcher's
 * Lumia tile, Win taskbar mini-bar, and lock overlay show & control real device media playback.
 */
object MediaSessionBridge {
    private val _mediaState = MutableStateFlow(ActiveMediaState())
    val mediaState: StateFlow<ActiveMediaState> = _mediaState.asStateFlow()

    private var activeController: MediaController? = null
    private var attachedListener: MediaSessionManager.OnActiveSessionsChangedListener? = null

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            syncFromController(activeController)
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            syncFromController(activeController)
        }

        override fun onSessionDestroyed() {
            detachController()
        }
    }

    fun attach(context: Context) {
        val manager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager ?: return
        val component = ComponentName(context, VnutryankaNotificationListener::class.java)
        runCatching {
            val controllers = manager.getActiveSessions(component)
            updateControllers(controllers)
            if (attachedListener == null) {
                val listener = MediaSessionManager.OnActiveSessionsChangedListener { updated ->
                    updateControllers(updated.orEmpty())
                }
                attachedListener = listener
                manager.addOnActiveSessionsChangedListener(listener, component)
            }
        }
    }

    fun detach(context: Context) {
        val manager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
        attachedListener?.let { listener ->
            runCatching { manager?.removeOnActiveSessionsChangedListener(listener) }
        }
        attachedListener = null
        detachController()
    }

    fun refreshFallbackFromNotification(title: String, artist: String, packageName: String, isOngoing: Boolean) {
        if (activeController != null) return
        if (title.isBlank()) return
        _mediaState.value = ActiveMediaState(
            hasSession = true,
            isPlaying = isOngoing,
            title = title,
            artist = artist.ifBlank { packageName.substringAfterLast('.') },
            packageName = packageName,
            canControl = false
        )
    }

    fun togglePlayPause(): Boolean {
        val ctrl = activeController ?: return false
        val state = ctrl.playbackState?.state
        val playing = state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING
        if (playing) ctrl.transportControls.pause() else ctrl.transportControls.play()
        return true
    }

    fun skipNext(): Boolean {
        val ctrl = activeController ?: return false
        ctrl.transportControls.skipToNext()
        return true
    }

    fun skipPrevious(): Boolean {
        val ctrl = activeController ?: return false
        ctrl.transportControls.skipToPrevious()
        return true
    }

    private fun updateControllers(controllers: List<MediaController>) {
        val preferred = controllers.firstOrNull { ctrl ->
            val st = ctrl.playbackState?.state
            st == PlaybackState.STATE_PLAYING || st == PlaybackState.STATE_BUFFERING
        } ?: controllers.firstOrNull()

        if (preferred?.sessionToken == activeController?.sessionToken) {
            syncFromController(activeController)
            return
        }
        detachController()
        if (preferred != null) {
            activeController = preferred
            preferred.registerCallback(controllerCallback)
            syncFromController(preferred)
        }
    }

    private fun detachController() {
        runCatching { activeController?.unregisterCallback(controllerCallback) }
        activeController = null
        _mediaState.value = ActiveMediaState()
    }

    private fun syncFromController(controller: MediaController?) {
        if (controller == null) {
            _mediaState.value = ActiveMediaState()
            return
        }
        val meta = controller.metadata
        val state = controller.playbackState
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: controller.packageName.substringAfterLast('.')
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM)
            ?: "Активная медиа-сессия"
        val playing = state?.state == PlaybackState.STATE_PLAYING ||
            state?.state == PlaybackState.STATE_BUFFERING

        _mediaState.value = ActiveMediaState(
            hasSession = true,
            isPlaying = playing,
            title = title,
            artist = artist,
            packageName = controller.packageName,
            canControl = true
        )
    }
}
