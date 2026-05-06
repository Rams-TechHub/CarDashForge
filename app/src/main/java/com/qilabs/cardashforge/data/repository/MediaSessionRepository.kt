package com.qilabs.cardashforge.data.repository

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import com.qilabs.cardashforge.domain.model.MediaSnapshot
import com.qilabs.cardashforge.domain.repository.MediaRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MediaSessionRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : MediaRepository {

    private val mediaSessionManager =
        context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager

    private var activeController: MediaController? = null

    override fun observeMedia(): Flow<MediaSnapshot> = callbackFlow {
        val callback = object : MediaController.Callback() {
            override fun onMetadataChanged(metadata: MediaMetadata?) {
                trySend(createSnapshot(activeController))
            }

            override fun onPlaybackStateChanged(state: PlaybackState?) {
                trySend(createSnapshot(activeController))
            }
        }

        val sessionListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            activeController?.unregisterCallback(callback)
            activeController = controllers?.firstOrNull()
            activeController?.registerCallback(callback)
            trySend(createSnapshot(activeController))
        }

        try {
            val initialControllers = mediaSessionManager.getActiveSessions(null)
            activeController = initialControllers?.firstOrNull()
            activeController?.registerCallback(callback)
            trySend(createSnapshot(activeController))
        } catch (e: SecurityException) {
            trySend(MediaSnapshot(title = "Permission Required", artist = "Grant Notification Access"))
        }

        mediaSessionManager.addOnActiveSessionsChangedListener(sessionListener, null)

        awaitClose {
            mediaSessionManager.removeOnActiveSessionsChangedListener(sessionListener)
            activeController?.unregisterCallback(callback)
        }
    }.onStart {
        emit(MediaSnapshot())
    }

    private fun createSnapshot(controller: MediaController?): MediaSnapshot {
        if (controller == null) return MediaSnapshot()
        val metadata = controller.metadata
        val state = controller.playbackState
        return MediaSnapshot(
            title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE),
            artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST),
            album = metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM),
            albumArtUri = metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ART_URI)
                ?: metadata?.getString(MediaMetadata.METADATA_KEY_ART_URI),
            durationMs = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L,
            positionMs = state?.position ?: 0L,
            isPlaying = state?.state == PlaybackState.STATE_PLAYING,
            packageName = controller.packageName
        )
    }

    override suspend fun play() { activeController?.transportControls?.play() }
    override suspend fun pause() { activeController?.transportControls?.pause() }
    override suspend fun skipToNext() { activeController?.transportControls?.skipToNext() }
    override suspend fun skipToPrevious() { activeController?.transportControls?.skipToPrevious() }
    override suspend fun seekTo(positionMs: Long) { activeController?.transportControls?.seekTo(positionMs) }
}
