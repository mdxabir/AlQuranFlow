package com.example.audio

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import com.example.data.preferences.AudioRepeatMode
import com.example.data.user.OfflineAudioMappingEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isLoaded: Boolean = false,
    val surahNumber: Int = 0,
    val ayahNumber: Int = 0,
    val displayTitle: String = "",
    val subtitle: String = "",
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val speed: Float = 1.0f,
    val repeatMode: AudioRepeatMode = AudioRepeatMode.NONE,
    val errorMessage: String? = null
)

object OfflineAudioPlayerEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var onNextRequested: (() -> Unit)? = null
    private var onPrevRequested: (() -> Unit)? = null
    private var appContext: Context? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun setNavigationCallbacks(onPrev: () -> Unit, onNext: () -> Unit) {
        onPrevRequested = onPrev
        onNextRequested = onNext
    }

    fun playOfflineFile(
        context: Context,
        uriString: String,
        surahNumber: Int,
        ayahNumber: Int,
        title: String,
        subtitle: String,
        speed: Float,
        repeatMode: AudioRepeatMode
    ) {
        appContext = context.applicationContext
        releasePlayerOnly()

        try {
            val uri = Uri.parse(uriString)
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(context.applicationContext, uri)
                setOnPreparedListener { mp ->
                    applySpeed(mp, speed)
                    mp.start()
                    _state.update {
                        it.copy(
                            isPlaying = true,
                            isLoaded = true,
                            surahNumber = surahNumber,
                            ayahNumber = ayahNumber,
                            displayTitle = title,
                            subtitle = subtitle,
                            positionMs = 0,
                            durationMs = mp.duration.coerceAtLeast(0),
                            speed = speed,
                            repeatMode = repeatMode,
                            errorMessage = null
                        )
                    }
                    startProgressLoop()
                    startOrUpdateForegroundService(context.applicationContext)
                }
                setOnCompletionListener { mp ->
                    when (_state.value.repeatMode) {
                        AudioRepeatMode.REPEAT_AYAH -> {
                            mp.seekTo(0)
                            mp.start()
                        }
                        AudioRepeatMode.REPEAT_SURAH -> {
                            onNextRequested?.invoke() ?: run {
                                mp.seekTo(0)
                                mp.start()
                            }
                        }
                        AudioRepeatMode.NONE -> {
                            _state.update { it.copy(isPlaying = false, positionMs = it.durationMs) }
                            onNextRequested?.invoke()
                            startOrUpdateForegroundService(context.applicationContext)
                        }
                    }
                }
                setOnErrorListener { _, _, _ ->
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            errorMessage = "Unable to play this offline audio file. Re-import it in Settings."
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    isLoaded = false,
                    errorMessage = "Offline audio file could not be opened: ${e.localizedMessage ?: "Permission expired"}"
                )
            }
        }
    }

    fun togglePlayPause() {
        val player = mediaPlayer ?: return
        if (player.isPlaying) {
            player.pause()
            _state.update { it.copy(isPlaying = false) }
        } else {
            player.start()
            _state.update { it.copy(isPlaying = true, errorMessage = null) }
            startProgressLoop()
        }
        appContext?.let { startOrUpdateForegroundService(it) }
    }

    fun setSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 2.0f)
        mediaPlayer?.let { applySpeed(it, clamped) }
        _state.update { it.copy(speed = clamped) }
    }

    fun setRepeatMode(mode: AudioRepeatMode) {
        _state.update { it.copy(repeatMode = mode) }
    }

    fun skipNext() { onNextRequested?.invoke() }
    fun skipPrevious() { onPrevRequested?.invoke() }

    fun stopAndRelease() {
        releasePlayerOnly()
        _state.value = AudioPlaybackState(speed = _state.value.speed, repeatMode = _state.value.repeatMode)
        appContext?.let { ctx -> runCatching { ctx.stopService(Intent(ctx, QuranAudioService::class.java)) } }
    }

    fun clearError() { _state.update { it.copy(errorMessage = null) } }

    private fun releasePlayerOnly() {
        progressJob?.cancel()
        progressJob = null
        mediaPlayer?.let { mp ->
            runCatching {
                if (mp.isPlaying) mp.stop()
                mp.reset()
                mp.release()
            }
        }
        mediaPlayer = null
    }

    private fun applySpeed(mp: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                val params = mp.playbackParams ?: PlaybackParams()
                params.speed = speed
                mp.playbackParams = params
            }
        }
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null && _state.value.isPlaying) {
                    val pos = runCatching { mp.currentPosition }.getOrDefault(0)
                    val dur = runCatching { mp.duration }.getOrDefault(_state.value.durationMs)
                    _state.update { it.copy(positionMs = pos, durationMs = dur.coerceAtLeast(0)) }
                }
                delay(300L)
            }
        }
    }

    private fun startOrUpdateForegroundService(context: Context) {
        val intent = Intent(context, QuranAudioService::class.java).apply { action = QuranAudioService.ACTION_SYNC }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent)
            else context.startService(intent)
        }
    }
}

object OfflineAudioScanner {
    private val AYAH_6_DIGIT = Regex("^(\\d{3})(\\d{3})\\.(mp3|m4a|ogg|wav|opus)$", RegexOption.IGNORE_CASE)
    private val AYAH_SEPARATED = Regex("^(\\d{1,3})[_\\-](\\d{1,3})\\.(mp3|m4a|ogg|wav|opus)$", RegexOption.IGNORE_CASE)
    private val SURAH_ONLY = Regex("^(\\d{1,3})\\.(mp3|m4a|ogg|wav|opus)$", RegexOption.IGNORE_CASE)

    suspend fun scanFolderUri(context: Context, treeUri: Uri): List<OfflineAudioMappingEntity> =
        withContext(Dispatchers.IO) {
            val mappings = mutableListOf<OfflineAudioMappingEntity>()
            val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, treeDocId)
            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE
            )
            context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                val idCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                while (cursor.moveToNext()) {
                    val docId = cursor.getString(idCol) ?: continue
                    val name = cursor.getString(nameCol) ?: continue
                    val mime = cursor.getString(mimeCol) ?: ""
                    if (mime == DocumentsContract.Document.MIME_TYPE_DIR) continue
                    val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                    parseFilename(name, docUri.toString())?.let { mappings.add(it) }
                }
            }
            mappings
        }

    fun parseFilename(fileName: String, uriString: String): OfflineAudioMappingEntity? {
        val trimmed = fileName.trim()
        AYAH_6_DIGIT.matchEntire(trimmed)?.let { m ->
            val s = m.groupValues[1].toIntOrNull() ?: return null
            val a = m.groupValues[2].toIntOrNull() ?: return null
            if (s in 1..114 && a >= 1) return OfflineAudioMappingEntity("ayah:$s:$a", s, a, uriString, trimmed)
        }
        AYAH_SEPARATED.matchEntire(trimmed)?.let { m ->
            val s = m.groupValues[1].toIntOrNull() ?: return null
            val a = m.groupValues[2].toIntOrNull() ?: return null
            if (s in 1..114 && a >= 1) return OfflineAudioMappingEntity("ayah:$s:$a", s, a, uriString, trimmed)
        }
        SURAH_ONLY.matchEntire(trimmed)?.let { m ->
            val s = m.groupValues[1].toIntOrNull() ?: return null
            if (s in 1..114) return OfflineAudioMappingEntity("surah:$s", s, 0, uriString, trimmed)
        }
        return null
    }
}
