package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SettingsInputAntenna
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.MetadataFetchState
import com.example.data.PlaybackStatus
import com.example.data.RadioConfig
import com.example.ui.components.AudioEqualizerVisualizer
import com.example.ui.components.CdmxGoldSilverSkylineLayer
import com.example.ui.components.CentralPlayButton
import com.example.ui.components.DockedSocialIconsRow
import com.example.ui.components.GreetingComposerSheet
import com.example.ui.components.LiveStatusPill
import com.example.ui.components.NowPlayingCard
import com.example.ui.components.ProgramScheduleRow
import com.example.ui.components.RetroGlassCard
import com.example.ui.components.SocialAndGreetingSection
import com.example.ui.components.StationEmblemHero
import com.example.ui.components.StationFooter
import com.example.ui.components.StreamSettingsSheet
import com.example.ui.components.StudioAtmosphericBackground
import com.example.ui.components.VolumeControlBar
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BenjiRadioTheme
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldContainerDark
import com.example.ui.theme.MidnightCanvas
import com.example.ui.theme.MutedSlateTertiary
import com.example.ui.theme.WarmSandSecondary
import kotlinx.coroutines.launch

@Composable
fun BenjiRadioApp(
    viewModel: RadioViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val openLinkError = stringResource(R.string.error_open_link)
    val savedFeedback = stringResource(R.string.settings_saved_feedback)

    fun showToast(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    fun launchUrl(url: String) {
        if (!openExternalUrl(context, url)) {
            showToast(openLinkError)
        }
    }

    fun sendWhatsAppGreeting(message: String) {
        val number = state.settings.whatsappNumber.filter { it.isDigit() }
        val encoded = Uri.encode(message)
        val waUrl = if (number.isNotEmpty()) {
            "https://wa.me/$number?text=$encoded"
        } else {
            "https://wa.me/?text=$encoded"
        }
        viewModel.setGreetingSheetVisible(false)
        if (!openExternalUrl(context, waUrl)) {
            sharePlainText(context, message)
        }
    }

    fun shareGreeting(message: String) {
        viewModel.setGreetingSheetVisible(false)
        if (!sharePlainText(context, message)) {
            showToast(openLinkError)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        StudioAtmosphericBackground()

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        ) { innerPadding ->
            SinglePageRadioContent(
                state = state,
                onOpenSettings = { viewModel.setSettingsSheetVisible(true) },
                onTogglePlayPause = viewModel::togglePlayPause,
                onVolumeChange = viewModel::updateVolume,
                onToggleMute = viewModel::toggleMute,
                onRefreshMetadata = viewModel::refreshMetadataManually,
                onConfigureStream = { viewModel.setSettingsSheetVisible(true) },
                onRetryStream = viewModel::retryStream,
                onOpenGreeting = { viewModel.setGreetingSheetVisible(true) },
                onOpenFacebook = { launchUrl(RadioConfig.FACEBOOK_URL) },
                onOpenInstagram = { launchUrl(RadioConfig.INSTAGRAM_URL) },
                onOpenX = { launchUrl(RadioConfig.X_URL) },
                onOpenYouTube = { launchUrl(RadioConfig.YOUTUBE_URL) },
                onOpenThreads = { launchUrl(RadioConfig.THREADS_URL) },
                onOpenWebsite = { launchUrl(RadioConfig.WEBSITE_URL) },
                onOpenZeno = { launchUrl(RadioConfig.ZENO_URL) },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            )
        }
    }

    if (state.showSettingsSheet) {
        StreamSettingsSheet(
            currentSettings = state.settings,
            onDismiss = { viewModel.setSettingsSheetVisible(false) },
            onSave = { streamUrl, metadataUrl, pollSeconds, whatsapp ->
                viewModel.saveSignalSettings(streamUrl, metadataUrl, pollSeconds, whatsapp)
                showToast(savedFeedback)
            },
        )
    }

    if (state.showGreetingSheet) {
        GreetingComposerSheet(
            onDismiss = { viewModel.setGreetingSheetVisible(false) },
            onSendWhatsApp = ::sendWhatsAppGreeting,
            onShareOther = ::shareGreeting,
        )
    }
}

@Composable
private fun SinglePageRadioContent(
    state: RadioUiState,
    onOpenSettings: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleMute: () -> Unit,
    onRefreshMetadata: () -> Unit,
    onConfigureStream: () -> Unit,
    onRetryStream: () -> Unit,
    onOpenGreeting: () -> Unit,
    onOpenFacebook: () -> Unit,
    onOpenInstagram: () -> Unit,
    onOpenX: () -> Unit,
    onOpenYouTube: () -> Unit,
    onOpenThreads: () -> Unit,
    onOpenWebsite: () -> Unit,
    onOpenZeno: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .verticalScroll(scrollState)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // 1. Encabezado superior
        StationTopHeader(
            hasConfiguredStream = state.hasConfiguredStream,
            cdmxClock = state.cdmxClock,
            onOpenSettings = onOpenSettings,
            modifier = Modifier.widthIn(max = 680.dp),
        )

        // 2. Logo oficial, eslogan y reproductor En Vivo
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HeroPlayerCluster(
                state = state,
                onTogglePlayPause = onTogglePlayPause,
                onVolumeChange = onVolumeChange,
                onToggleMute = onToggleMute,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3. Fila de 7 redes sociales oficiales
        DockedSocialIconsRow(
            onOpenFacebook = onOpenFacebook,
            onOpenInstagram = onOpenInstagram,
            onOpenX = onOpenX,
            onOpenYouTube = onOpenYouTube,
            onOpenThreads = onOpenThreads,
            onOpenWebsite = onOpenWebsite,
            onOpenZeno = onOpenZeno,
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 4. Skyline dorado y plateado de la CDMX (completo y sin oscurecer)
        CdmxGoldSilverSkylineLayer()

        Spacer(modifier = Modifier.height(12.dp))

        // Indicador sutil para deslizar hacia Programación
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 4.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = AntiqueGold.copy(alpha = 0.8f),
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.section_schedule_title).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = WarmSandSecondary,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = AntiqueGold.copy(alpha = 0.8f),
                modifier = Modifier.size(16.dp),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 5. Al deslizar hacia abajo: Ahora Suena, WhatsApp, Programación completa y Pie de página
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            NowPlayingCard(
                currentProgram = state.currentProgram,
                metadataState = state.metadataState,
                isRefreshing = state.isRefreshingMetadata,
                secondsSinceUpdate = state.secondsSinceMetadataUpdate,
                pollIntervalSeconds = state.settings.pollIntervalSeconds,
                hasConfiguredStream = state.hasConfiguredStream,
                playbackStatus = state.playbackStatus,
                playbackError = state.playbackError,
                onRefreshMetadata = onRefreshMetadata,
                onConfigureStream = onConfigureStream,
                onRetryStream = onRetryStream,
            )

            SocialAndGreetingSection(
                onOpenGreeting = onOpenGreeting,
            )

            ScheduleSectionFull(state = state)

            StationFooter()
        }
    }
}

@Composable
private fun StationTopHeader(
    hasConfiguredStream: Boolean,
    cdmxClock: String,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.station_brand_short),
                style = MaterialTheme.typography.headlineMedium,
                color = ChampagneGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${stringResource(R.string.station_brand_subtitle)} • $cdmxClock CDMX",
                style = MaterialTheme.typography.labelSmall,
                color = AntiqueGold.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Surface(
            shape = CircleShape,
            color = if (hasConfiguredStream) GoldContainerDark.copy(alpha = 0.7f) else MidnightCanvas.copy(alpha = 0.7f),
            border = BorderStroke(1.dp, GoldBorderSubtle),
        ) {
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("signal_settings_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SettingsInputAntenna,
                    contentDescription = stringResource(R.string.cd_signal_settings),
                    tint = if (hasConfiguredStream) ChampagneGold else WarmSandSecondary,
                    modifier = Modifier.size(21.dp),
                )
            }
        }
    }
}

@Composable
private fun HeroPlayerCluster(
    state: RadioUiState,
    onTogglePlayPause: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleMute: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LiveStatusPill(status = state.playbackStatus)

        Spacer(modifier = Modifier.height(10.dp))

        StationEmblemHero(
            isPlaying = state.playbackStatus == PlaybackStatus.PLAYING,
            size = 158.dp,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.station_full_name),
            style = MaterialTheme.typography.headlineLarge,
            color = ChampagneGold,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = stringResource(R.string.station_slogan),
            style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Normal),
            color = WarmSandSecondary,
            textAlign = TextAlign.Center,
        )

        val liveTrackText = when (val meta = state.metadataState) {
            is MetadataFetchState.Available -> {
                if (meta.metadata.artist.isNotBlank()) {
                    "${meta.metadata.songTitle} — ${meta.metadata.artist}"
                } else {
                    meta.metadata.songTitle
                }
            }
            else -> state.currentProgram.title
        }
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            shape = CircleShape,
            color = MidnightCanvas.copy(alpha = 0.72f),
            border = BorderStroke(0.5.dp, GoldBorderSubtle),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = AntiqueGold,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = liveTrackText,
                    style = MaterialTheme.typography.bodySmall,
                    color = ChampagneGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        AudioEqualizerVisualizer(
            isActive = state.playbackStatus == PlaybackStatus.PLAYING,
            isConnecting = state.playbackStatus == PlaybackStatus.CONNECTING,
            modifier = Modifier
                .height(30.dp)
                .padding(horizontal = 12.dp),
        )

        CentralPlayButton(
            status = state.playbackStatus,
            onClick = onTogglePlayPause,
        )

        VolumeControlBar(
            volume = state.settings.volume,
            isMuted = state.settings.isMuted,
            onVolumeChange = onVolumeChange,
            onToggleMute = onToggleMute,
        )
    }
}

@Composable
private fun ScheduleSectionFull(
    state: RadioUiState,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RetroGlassCard(borderColor = GoldBorderSubtle) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = AntiqueGold,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.section_schedule_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = ChampagneGold,
                        )
                        Text(
                            text = stringResource(R.string.section_schedule_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSandSecondary,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GoldContainerDark,
                    border = BorderStroke(1.dp, GoldBorderSubtle),
                ) {
                    Text(
                        text = stringResource(R.string.schedule_cdmx_clock, state.cdmxClock),
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${stringResource(R.string.schedule_next_label)}: ${state.nextProgram.title} • ${state.nextProgram.scheduleLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = WarmSandSecondary,
            )
        }

        state.dailySchedule.forEach { program ->
            ProgramScheduleRow(
                program = program,
                isCurrent = program.id == state.currentProgram.id,
            )
        }
    }
}

private fun openExternalUrl(context: Context, url: String): Boolean {
    return try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        false
    }
}

private fun sharePlainText(context: Context, text: String): Boolean {
    return try {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, "Benji Radio Tendencia Digital").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        true
    } catch (_: Exception) {
        false
    }
}

@Preview(name = "BenjiRadioSinglePage", widthDp = 412, heightDp = 915, showBackground = true, backgroundColor = 0xFF010005)
@Composable
fun BenjiRadioHomePreview() {
    BenjiRadioTheme {
        val previewState = RadioUiState(playbackStatus = PlaybackStatus.PLAYING)
        Box(modifier = Modifier.fillMaxSize()) {
            StudioAtmosphericBackground()
            SinglePageRadioContent(
                state = previewState,
                onOpenSettings = {},
                onTogglePlayPause = {},
                onVolumeChange = {},
                onToggleMute = {},
                onRefreshMetadata = {},
                onConfigureStream = {},
                onRetryStream = {},
                onOpenGreeting = {},
                onOpenFacebook = {},
                onOpenInstagram = {},
                onOpenX = {},
                onOpenYouTube = {},
                onOpenThreads = {},
                onOpenWebsite = {},
                onOpenZeno = {},
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
