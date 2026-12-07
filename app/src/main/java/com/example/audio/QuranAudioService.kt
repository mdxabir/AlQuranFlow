package com.example.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.os.IBinder
import com.example.MainActivity
import com.example.R

class QuranAudioService : Service() {

    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        mediaSession = MediaSession(this, "AlQuranOfflineSession").apply {
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() { OfflineAudioPlayerEngine.togglePlayPause() }
                override fun onPause() { OfflineAudioPlayerEngine.togglePlayPause() }
                override fun onSkipToNext() { OfflineAudioPlayerEngine.skipNext() }
                override fun onSkipToPrevious() { OfflineAudioPlayerEngine.skipPrevious() }
                override fun onStop() {
                    OfflineAudioPlayerEngine.stopAndRelease()
                    stopSelf()
                }
            })
            isActive = true
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY_PAUSE -> OfflineAudioPlayerEngine.togglePlayPause()
            ACTION_NEXT -> OfflineAudioPlayerEngine.skipNext()
            ACTION_PREV -> OfflineAudioPlayerEngine.skipPrevious()
            ACTION_STOP -> {
                OfflineAudioPlayerEngine.stopAndRelease()
                stopSelf()
                return START_NOT_STICKY
            }
        }

        val state = OfflineAudioPlayerEngine.state.value
        if (!state.isLoaded) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        updateMediaSession(state)
        val notification = buildMediaNotification(state)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        mediaSession?.isActive = false
        mediaSession?.release()
        mediaSession = null
        super.onDestroy()
    }

    private fun updateMediaSession(state: AudioPlaybackState) {
        val session = mediaSession ?: return
        session.setPlaybackState(
            PlaybackState.Builder()
                .setActions(
                    PlaybackState.ACTION_PLAY or
                        PlaybackState.ACTION_PAUSE or
                        PlaybackState.ACTION_PLAY_PAUSE or
                        PlaybackState.ACTION_SKIP_TO_NEXT or
                        PlaybackState.ACTION_SKIP_TO_PREVIOUS or
                        PlaybackState.ACTION_STOP
                )
                .setState(
                    if (state.isPlaying) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED,
                    state.positionMs.toLong(),
                    state.speed
                )
                .build()
        )
        session.setMetadata(
            MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, state.displayTitle.ifBlank { "Al-Quran Recitation" })
                .putString(MediaMetadata.METADATA_KEY_ARTIST, state.subtitle.ifBlank { "Offline Recitation" })
                .putLong(MediaMetadata.METADATA_KEY_DURATION, state.durationMs.toLong())
                .build()
        )
    }

    private fun buildMediaNotification(state: AudioPlaybackState): Notification {
        val contentIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        builder
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(state.displayTitle.ifBlank { "Al-Quran Offline Recitation" })
            .setContentText(state.subtitle.ifBlank { "Offline Audio" })
            .setContentIntent(contentIntent)
            .setOngoing(state.isPlaying)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .addAction(Notification.Action.Builder(android.R.drawable.ic_media_previous, "Previous", servicePendingIntent(ACTION_PREV, 1)).build())
            .addAction(
                Notification.Action.Builder(
                    if (state.isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                    if (state.isPlaying) "Pause" else "Play",
                    servicePendingIntent(ACTION_PLAY_PAUSE, 2)
                ).build()
            )
            .addAction(Notification.Action.Builder(android.R.drawable.ic_media_next, "Next", servicePendingIntent(ACTION_NEXT, 3)).build())
            .addAction(Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel, "Stop", servicePendingIntent(ACTION_STOP, 4)).build())

        mediaSession?.sessionToken?.let { token ->
            builder.setStyle(Notification.MediaStyle().setMediaSession(token).setShowActionsInCompactView(0, 1, 2))
        }
        return builder.build()
    }

    private fun servicePendingIntent(action: String, requestCode: Int): PendingIntent =
        PendingIntent.getService(
            this,
            requestCode,
            Intent(this, QuranAudioService::class.java).apply { this.action = action },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, getString(R.string.audio_channel_name), NotificationManager.IMPORTANCE_LOW).apply {
                description = getString(R.string.audio_channel_description)
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "quran_offline_audio_channel"
        const val NOTIFICATION_ID = 11401
        const val ACTION_SYNC = "com.example.audio.ACTION_SYNC"
        const val ACTION_PLAY_PAUSE = "com.example.audio.ACTION_PLAY_PAUSE"
        const val ACTION_NEXT = "com.example.audio.ACTION_NEXT"
        const val ACTION_PREV = "com.example.audio.ACTION_PREV"
        const val ACTION_STOP = "com.example.audio.ACTION_STOP"
    }
}
