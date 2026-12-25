package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MetadataFetchState
import com.example.data.NowPlayingMetadataFetcher
import com.example.data.PlaybackStatus
import com.example.data.RadioConfig
import com.example.data.RadioPreferencesRepository
import com.example.data.RadioProgram
import com.example.data.RadioScheduleRepository
import com.example.data.RadioSettings
import com.example.player.RadioStreamPlayer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class RadioTab {
    LIVE,
    SCHEDULE,
}

data class RadioUiState(
    val activeTab: RadioTab = RadioTab.LIVE,
    val settings: RadioSettings = RadioSettings(),
    val playbackStatus: PlaybackStatus = PlaybackStatus.IDLE,
    val playbackError: String? = null,
    val metadataState: MetadataFetchState = MetadataFetchState.Idle,
    val isRefreshingMetadata: Boolean = false,
    val secondsSinceMetadataUpdate: Int? = null,
    val currentProgram: RadioProgram = RadioScheduleRepository.currentProgram(),
    val nextProgram: RadioProgram = RadioScheduleRepository.nextProgram(),
    val cdmxClock: String = RadioScheduleRepository.formatCdmxClock(),
    val dailySchedule: List<RadioProgram> = RadioScheduleRepository.dailyPrograms,
    val isSchedulePreviewExpanded: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showGreetingSheet: Boolean = false,
    val settingsLoaded: Boolean = false,
) {
    val activeStreamUrl: String
        get() = settings.streamUrl.trim().ifEmpty { RadioConfig.DEFAULT_STREAM_URL }

    val hasConfiguredStream: Boolean
        get() = NowPlayingMetadataFetcher.isValidHttpUrl(activeStreamUrl)

    val effectiveVolume: Float
        get() = if (settings.isMuted) 0f else settings.volume
}

class RadioViewModel(application: Application) : AndroidViewModel(application) {
    private val preferencesRepository = RadioPreferencesRepository(application.applicationContext)
    private val metadataFetcher = NowPlayingMetadataFetcher()
    private val streamPlayer = RadioStreamPlayer()

    private val _uiState = MutableStateFlow(RadioUiState())
    val uiState: StateFlow<RadioUiState> = _uiState.asStateFlow()

    private var metadataPollingJob: Job? = null

    init {
        observeSettings()
        observePlayerState()
        startClockAndElapsedTicker()
    }

    private fun observeSettings() {
        viewModelScope.launch {
            preferencesRepository.settingsFlow.collect { incoming ->
                val newSettings = incoming.copy(
                    streamUrl = incoming.streamUrl.trim().ifEmpty { RadioConfig.DEFAULT_STREAM_URL },
                )
                val previousUrl = _uiState.value.activeStreamUrl
                val previousMetaUrl = _uiState.value.settings.metadataUrl
                val previousInterval = _uiState.value.settings.pollIntervalSeconds
                val wasLoaded = _uiState.value.settingsLoaded

                _uiState.update { state ->
                    state.copy(
                        settings = newSettings,
                        settingsLoaded = true,
                    )
                }

                streamPlayer.applyVolume(newSettings.volume, newSettings.isMuted)
                streamPlayer.markReadyIfIdle(hasUrl = true)

                if (!wasLoaded || previousUrl != newSettings.streamUrl ||
                    previousMetaUrl != newSettings.metadataUrl ||
                    previousInterval != newSettings.pollIntervalSeconds
                ) {
                    if (_uiState.value.playbackStatus == PlaybackStatus.PLAYING ||
                        _uiState.value.playbackStatus == PlaybackStatus.CONNECTING
                    ) {
                        restartMetadataPolling()
                    } else if (wasLoaded && (previousUrl != newSettings.streamUrl || previousMetaUrl != newSettings.metadataUrl)) {
                        fetchMetadataOnce(showSpinner = true)
                    }
                }
            }
        }
    }

    private fun observePlayerState() {
        viewModelScope.launch {
            streamPlayer.status.collect { status ->
                _uiState.update { it.copy(playbackStatus = status) }
                when (status) {
                    PlaybackStatus.PLAYING, PlaybackStatus.CONNECTING -> {
                        startMetadataPollingIfNeeded()
                    }
                    PlaybackStatus.UNCONFIGURED, PlaybackStatus.PAUSED, PlaybackStatus.IDLE, PlaybackStatus.OFFLINE -> {
                        stopMetadataPolling()
                    }
                }
            }
        }

        viewModelScope.launch {
            streamPlayer.errorMessage.collect { error ->
                _uiState.update { it.copy(playbackError = error) }
            }
        }
    }

    private fun startClockAndElapsedTicker() {
        viewModelScope.launch {
            var tickCount = 0
            while (isActive) {
                val now = System.currentTimeMillis()
                _uiState.update { state ->
                    val updatedElapsed = when (val meta = state.metadataState) {
                        is MetadataFetchState.Available ->
                            ((now - meta.metadata.updatedAtMillis) / 1000L).toInt().coerceAtLeast(0)
                        else -> null
                    }
                    if (tickCount % 15 == 0) {
                        state.copy(
                            currentProgram = RadioScheduleRepository.currentProgram(now),
                            nextProgram = RadioScheduleRepository.nextProgram(now),
                            cdmxClock = RadioScheduleRepository.formatCdmxClock(now),
                            secondsSinceMetadataUpdate = updatedElapsed,
                        )
                    } else {
                        state.copy(secondsSinceMetadataUpdate = updatedElapsed)
                    }
                }
                tickCount++
                delay(1_000L)
            }
        }
    }

    fun selectTab(tab: RadioTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun toggleSchedulePreview() {
        _uiState.update { it.copy(isSchedulePreviewExpanded = !it.isSchedulePreviewExpanded) }
    }

    fun setSettingsSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showSettingsSheet = visible) }
    }

    fun setGreetingSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showGreetingSheet = visible) }
    }

    fun togglePlayPause() {
        val state = _uiState.value
        val targetUrl = state.activeStreamUrl

        when (state.playbackStatus) {
            PlaybackStatus.PLAYING, PlaybackStatus.CONNECTING -> streamPlayer.pause()
            PlaybackStatus.UNCONFIGURED, PlaybackStatus.IDLE, PlaybackStatus.PAUSED, PlaybackStatus.OFFLINE -> {
                streamPlayer.applyVolume(state.settings.volume, state.settings.isMuted)
                streamPlayer.play(targetUrl)
                restartMetadataPolling()
            }
        }
    }

    fun retryStream() {
        val state = _uiState.value
        streamPlayer.applyVolume(state.settings.volume, state.settings.isMuted)
        streamPlayer.play(state.activeStreamUrl)
        restartMetadataPolling()
    }

    fun updateVolume(newVolume: Float) {
        val clamped = newVolume.coerceIn(0f, 1f)
        val newMuted = clamped <= 0.001f
        _uiState.update {
            it.copy(settings = it.settings.copy(volume = clamped, isMuted = newMuted))
        }
        streamPlayer.applyVolume(clamped, newMuted)
        viewModelScope.launch {
            preferencesRepository.saveVolumeState(clamped, newMuted)
        }
    }

    fun toggleMute() {
        val current = _uiState.value.settings
        val targetMuted = !current.isMuted
        val targetVolume = if (!targetMuted && current.volume <= 0.02f) 0.5f else current.volume
        _uiState.update {
            it.copy(settings = it.settings.copy(volume = targetVolume, isMuted = targetMuted))
        }
        streamPlayer.applyVolume(targetVolume, targetMuted)
        viewModelScope.launch {
            preferencesRepository.saveVolumeState(targetVolume, targetMuted)
        }
    }

    fun refreshMetadataManually() {
        fetchMetadataOnce(showSpinner = true)
    }

    fun saveSignalSettings(
        streamUrl: String,
        metadataUrl: String,
        pollIntervalSeconds: Int,
        whatsappNumber: String,
    ) {
        val cleanStream = streamUrl.trim().ifEmpty { RadioConfig.DEFAULT_STREAM_URL }
        val wasUrlChanged = cleanStream != _uiState.value.activeStreamUrl
        val wasPlayingOrConnecting = _uiState.value.playbackStatus == PlaybackStatus.PLAYING ||
            _uiState.value.playbackStatus == PlaybackStatus.CONNECTING

        viewModelScope.launch {
            preferencesRepository.saveSignalSettings(
                streamUrl = cleanStream,
                metadataUrl = metadataUrl.trim(),
                pollIntervalSeconds = pollIntervalSeconds,
                whatsappNumber = whatsappNumber,
            )
            _uiState.update { it.copy(showSettingsSheet = false) }
            if (wasUrlChanged && wasPlayingOrConnecting) {
                streamPlayer.play(cleanStream)
                restartMetadataPolling()
            }
        }
    }

    private fun startMetadataPollingIfNeeded() {
        if (metadataPollingJob?.isActive == true) return
        restartMetadataPolling()
    }

    private fun restartMetadataPolling() {
        stopMetadataPolling()

        metadataPollingJob = viewModelScope.launch {
            while (isActive) {
                fetchMetadataOnce(showSpinner = false)
                val waitSeconds = _uiState.value.settings.pollIntervalSeconds.coerceIn(5, 60)
                delay(waitSeconds * 1_000L)
            }
        }
    }

    private fun stopMetadataPolling() {
        metadataPollingJob?.cancel()
        metadataPollingJob = null
    }

    private fun fetchMetadataOnce(showSpinner: Boolean) {
        val state = _uiState.value
        val targetStreamUrl = state.activeStreamUrl
        val customMetaUrl = state.settings.metadataUrl

        viewModelScope.launch {
            val hadPreviousSuccess = _uiState.value.metadataState is MetadataFetchState.Available
            _uiState.update {
                it.copy(
                    isRefreshingMetadata = true,
                    metadataState = if (showSpinner && !hadPreviousSuccess) {
                        MetadataFetchState.Loading
                    } else if (!hadPreviousSuccess && it.metadataState !is MetadataFetchState.Unavailable) {
                        MetadataFetchState.Loading
                    } else {
                        it.metadataState
                    },
                )
            }

            val result = metadataFetcher.fetchMetadata(
                streamUrl = targetStreamUrl,
                customMetadataUrl = customMetaUrl,
            )

            result.fold(
                onSuccess = { metadata ->
                    _uiState.update {
                        it.copy(
                            metadataState = MetadataFetchState.Available(metadata),
                            isRefreshingMetadata = false,
                            secondsSinceMetadataUpdate = 0,
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update { current ->
                        // Si ya teníamos una pista válida, la conservamos si solo falló un tick transitorio;
                        // si aún no había pista, mostramos el estado real de no disponible.
                        val nextState = if (current.metadataState is MetadataFetchState.Available) {
                            current.metadataState
                        } else {
                            MetadataFetchState.Unavailable(
                                reason = error.message ?: "No se pudieron leer metadatos del stream",
                            )
                        }
                        current.copy(
                            metadataState = nextState,
                            isRefreshingMetadata = false,
                        )
                    }
                },
            )
        }
    }

    override fun onCleared() {
        stopMetadataPolling()
        streamPlayer.releasePlayer()
        super.onCleared()
    }
}
