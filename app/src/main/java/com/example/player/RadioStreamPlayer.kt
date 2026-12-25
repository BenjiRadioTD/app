package com.example.player

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.NowPlayingMetadataFetcher
import com.example.data.PlaybackStatus
import com.example.data.RadioConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Controlador de reproducción de audio en vivo usando Android MediaPlayer.
 * - Play: siempre conecta/reconecta en vivo a la URL configurada (predeterminada: Benji Radio).
 * - Pause: detiene y libera la conexión para evitar audio atrasado al reanudar.
 */
class RadioStreamPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private var currentUrl: String = RadioConfig.DEFAULT_STREAM_URL
    private var currentEffectiveVolume: Float = 0.85f
    private var sessionId: Long = 0L

    private val _status = MutableStateFlow(PlaybackStatus.IDLE)
    val status: StateFlow<PlaybackStatus> = _status.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun setUnconfigured() {
        releasePlayer()
        currentUrl = RadioConfig.DEFAULT_STREAM_URL
        _errorMessage.value = null
        _status.value = PlaybackStatus.IDLE
    }

    fun markReadyIfIdle(hasUrl: Boolean) {
        if (!hasUrl) {
            currentUrl = RadioConfig.DEFAULT_STREAM_URL
        }
        if (_status.value == PlaybackStatus.UNCONFIGURED) {
            _status.value = PlaybackStatus.IDLE
        }
    }

    fun play(streamUrl: String = RadioConfig.DEFAULT_STREAM_URL) {
        val cleanUrl = streamUrl.trim().ifEmpty { RadioConfig.DEFAULT_STREAM_URL }
        if (!NowPlayingMetadataFetcher.isValidHttpUrl(cleanUrl)) {
            _status.value = PlaybackStatus.OFFLINE
            _errorMessage.value = "No se pudo abrir la URL de transmisión."
            return
        }

        // Siempre cerramos cualquier sesión anterior y reconectamos en vivo a la misma URL
        releasePlayer()
        val activeSession = ++sessionId
        currentUrl = cleanUrl
        _errorMessage.value = null
        _status.value = PlaybackStatus.CONNECTING

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                setDataSource(cleanUrl)
                setVolume(currentEffectiveVolume, currentEffectiveVolume)
                setOnPreparedListener { mp ->
                    if (sessionId == activeSession && mediaPlayer === mp) {
                        mp.setVolume(currentEffectiveVolume, currentEffectiveVolume)
                        mp.start()
                        _status.value = PlaybackStatus.PLAYING
                        _errorMessage.value = null
                    }
                }
                setOnInfoListener { mp, what, _ ->
                    if (sessionId == activeSession && mediaPlayer === mp) {
                        when (what) {
                            MediaPlayer.MEDIA_INFO_BUFFERING_START -> {
                                _status.value = PlaybackStatus.CONNECTING
                            }
                            MediaPlayer.MEDIA_INFO_BUFFERING_END -> {
                                if (mp.isPlaying) _status.value = PlaybackStatus.PLAYING
                            }
                        }
                    }
                    false
                }
                setOnErrorListener { mp, _, _ ->
                    if (sessionId == activeSession && mediaPlayer === mp) {
                        releasePlayer()
                        _status.value = PlaybackStatus.OFFLINE
                        _errorMessage.value = "No se pudo conectar con la señal en vivo."
                    }
                    true
                }
                setOnCompletionListener { mp ->
                    if (sessionId == activeSession && mediaPlayer === mp) {
                        releasePlayer()
                        _status.value = PlaybackStatus.OFFLINE
                        _errorMessage.value = "La transmisión se detuvo."
                    }
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (_: Exception) {
            releasePlayer()
            _status.value = PlaybackStatus.OFFLINE
            _errorMessage.value = "No se pudo abrir la URL de transmisión."
        }
    }

    fun pause() {
        val wasActive = _status.value == PlaybackStatus.PLAYING || _status.value == PlaybackStatus.CONNECTING
        sessionId++
        releasePlayer()
        if (wasActive) {
            _errorMessage.value = null
            _status.value = PlaybackStatus.PAUSED
        } else if (_status.value != PlaybackStatus.OFFLINE) {
            _status.value = PlaybackStatus.IDLE
        }
    }

    fun stop() {
        sessionId++
        releasePlayer()
        _errorMessage.value = null
        _status.value = PlaybackStatus.IDLE
    }

    fun applyVolume(volume: Float, isMuted: Boolean) {
        currentEffectiveVolume = if (isMuted) 0f else volume.coerceIn(0f, 1f)
        try {
            mediaPlayer?.setVolume(currentEffectiveVolume, currentEffectiveVolume)
        } catch (_: Exception) {
            // Ignora si el reproductor aún no está preparado
        }
    }

    fun releasePlayer() {
        val player = mediaPlayer
        mediaPlayer = null
        if (player != null) {
            try {
                player.setOnPreparedListener(null)
                player.setOnInfoListener(null)
                player.setOnErrorListener(null)
                player.setOnCompletionListener(null)
            } catch (_: Exception) {
                // Ignora si ya fue liberado
            }
            try {
                if (player.isPlaying) {
                    player.stop()
                }
            } catch (_: Exception) {
                // Ignora estado inválido si estaba en preparing
            }
            try {
                player.reset()
            } catch (_: Exception) {
                // Ignora al reiniciar
            }
            try {
                player.release()
            } catch (_: Exception) {
                // Ignora al liberar
            }
        }
    }
}
