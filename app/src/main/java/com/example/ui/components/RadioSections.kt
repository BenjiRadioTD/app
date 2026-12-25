package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsInputAntenna
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MetadataFetchState
import com.example.data.PlaybackStatus
import com.example.data.RadioProgram
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.FacebookCobalt
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.GoldBorderStrong
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldContainerDark
import com.example.ui.theme.InstagramRose
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.MutedSlateTertiary
import com.example.ui.theme.OnAirCrimson
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.WarmSandSecondary
import com.example.ui.theme.WhatsAppEmerald
import com.example.ui.theme.WhatsAppEmeraldDark

@Composable
fun VolumeControlBar(
    volume: Float,
    isMuted: Boolean,
    onVolumeChange: (Float) -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val displayedPercent = if (isMuted) 0 else (volume * 100).toInt()
    val sliderCd = stringResource(R.string.cd_volume_slider)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MidnightSurfaceElevated.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, GoldBorderSubtle.copy(alpha = 0.65f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier.testTag("mute_button"),
            ) {
                Icon(
                    imageVector = if (isMuted || volume <= 0.001f) {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    },
                    contentDescription = if (isMuted) {
                        stringResource(R.string.cd_unmute)
                    } else {
                        stringResource(R.string.cd_mute)
                    },
                    tint = if (isMuted) MutedSlateTertiary else AntiqueGold,
                    modifier = Modifier.size(22.dp),
                )
            }

            Slider(
                value = if (isMuted) 0f else volume,
                onValueChange = onVolumeChange,
                valueRange = 0f..1f,
                modifier = Modifier
                    .weight(1f)
                    .testTag("volume_slider")
                    .semantics { contentDescription = sliderCd },
                colors = SliderDefaults.colors(
                    thumbColor = ChampagneGold,
                    activeTrackColor = AntiqueGold,
                    inactiveTrackColor = GoldBorderSubtle.copy(alpha = 0.35f),
                ),
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = if (isMuted) "MUTE" else "$displayedPercent%",
                style = MaterialTheme.typography.labelMedium,
                color = if (isMuted) MutedSlateTertiary else WarmSandSecondary,
                modifier = Modifier.width(42.dp),
                textAlign = TextAlign.End,
            )
        }
    }
}

@Composable
fun NowPlayingCard(
    currentProgram: RadioProgram,
    metadataState: MetadataFetchState,
    isRefreshing: Boolean,
    secondsSinceUpdate: Int?,
    pollIntervalSeconds: Int,
    hasConfiguredStream: Boolean,
    playbackStatus: PlaybackStatus,
    playbackError: String?,
    onRefreshMetadata: () -> Unit,
    onConfigureStream: () -> Unit,
    onRetryStream: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spinTransition = rememberInfiniteTransition(label = "refresh_spin")
    val spinAngle by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "spin_angle",
    )

    RetroGlassCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = GoldBorderStrong.copy(alpha = 0.45f),
        containerColor = GlassSurfaceStrong,
    ) {
        // Header row: AHORA SUENA badge + Poll interval + Refresh button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = AntiqueGold,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.section_now_playing),
                    style = MaterialTheme.typography.labelMedium,
                    color = AntiqueGold,
                )
                if (hasConfiguredStream) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = GoldContainerDark,
                        border = BorderStroke(0.5.dp, GoldBorderSubtle),
                    ) {
                        Text(
                            text = stringResource(R.string.metadata_poll_interval, pollIntervalSeconds),
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            IconButton(
                onClick = onRefreshMetadata,
                modifier = Modifier.testTag("refresh_metadata_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.cd_refresh_metadata),
                    tint = if (isRefreshing) ChampagneGold else WarmSandSecondary,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer {
                            rotationZ = if (isRefreshing) spinAngle else 0f
                        },
                )
            }
        }

        // Dynamic live track metadata block
        AnimatedContent(
            targetState = metadataState,
            transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
            label = "now_playing_metadata",
        ) { state ->
            Column(modifier = Modifier.fillMaxWidth()) {
                when (state) {
                    is MetadataFetchState.Available -> {
                        val meta = state.metadata
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = GoldContainerDark,
                                border = BorderStroke(1.dp, GoldBorderSubtle),
                                modifier = Modifier.size(52.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = meta.songTitle,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = ChampagneGold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = meta.artist.ifBlank { stringResource(R.string.metadata_unknown_artist) },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = WarmSandSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = OnAirCrimson.copy(alpha = 0.16f),
                                border = BorderStroke(0.5.dp, OnAirCrimson.copy(alpha = 0.4f)),
                            ) {
                                Text(
                                    text = stringResource(R.string.metadata_live_chip),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFF8F96),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                            Text(
                                text = buildString {
                                    append(meta.source.label)
                                    if (meta.bitrateKbps != null && meta.bitrateKbps > 0) {
                                        append(" • ${meta.bitrateKbps} kbps")
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlateTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            val updatedText = when {
                                secondsSinceUpdate == null || secondsSinceUpdate <= 1 ->
                                    stringResource(R.string.metadata_updated_just_now)
                                else ->
                                    stringResource(R.string.metadata_updated_seconds, secondsSinceUpdate)
                            }
                            Text(
                                text = updatedText,
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmSandSecondary,
                            )
                        }
                    }

                    MetadataFetchState.Loading -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Album,
                                contentDescription = null,
                                tint = AntiqueGold,
                                modifier = Modifier.size(30.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.metadata_fetching),
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold,
                            )
                        }
                    }

                    MetadataFetchState.WaitingStream -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                        ) {
                            Text(
                                text = currentProgram.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = ChampagneGold,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.metadata_no_url_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmSandSecondary,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = onConfigureStream,
                                modifier = Modifier.testTag("configure_stream_button"),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.7f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SettingsInputAntenna,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.action_configure_stream),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }

                    MetadataFetchState.Idle -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                        ) {
                            Text(
                                text = currentProgram.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = ChampagneGold,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.metadata_waiting_stream),
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmSandSecondary,
                            )
                        }
                    }

                    is MetadataFetchState.Unavailable -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                        ) {
                            Text(
                                text = currentProgram.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = ChampagneGold,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.metadata_unavailable),
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSlateTertiary,
                            )
                        }
                    }
                }
            }
        }

        if (playbackStatus == PlaybackStatus.OFFLINE && !playbackError.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = OnAirCrimson.copy(alpha = 0.12f),
                border = BorderStroke(0.5.dp, OnAirCrimson.copy(alpha = 0.4f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = playbackError,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFFB2B7),
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        onClick = onRetryStream,
                        modifier = Modifier.testTag("retry_stream_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.action_retry_stream),
                            color = ChampagneGold,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = DividerSubtle)
        Spacer(modifier = Modifier.height(12.dp))

        // Active program & welcome message
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Radio,
                contentDescription = null,
                tint = AntiqueGold,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = currentProgram.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = currentProgram.scheduleLabel,
                style = MaterialTheme.typography.labelMedium,
                color = AntiqueGold,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.welcome_message),
            style = MaterialTheme.typography.bodyMedium,
            color = WarmSandSecondary,
        )
    }
}

@Composable
fun SocialAndGreetingSection(
    onOpenGreeting: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.section_connect),
            style = MaterialTheme.typography.labelMedium,
            color = AntiqueGold,
            modifier = Modifier.padding(horizontal = 4.dp),
        )

        // Primary WhatsApp greeting CTA
        Surface(
            onClick = onOpenGreeting,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("whatsapp_greeting_button"),
            shape = RoundedCornerShape(18.dp),
            color = WhatsAppEmeraldDark,
            border = BorderStroke(1.dp, WhatsAppEmerald.copy(alpha = 0.55f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChatBubbleOutline,
                    contentDescription = null,
                    tint = WhatsAppEmerald,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.action_whatsapp_greeting),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFFE7FBEF),
                )
            }
        }
    }
}

@Composable
fun ExpandableSchedulePreviewCard(
    programs: List<RadioProgram>,
    currentProgram: RadioProgram,
    cdmxClock: String,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RetroGlassCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onToggleExpand)
                .testTag("schedule_toggle_button")
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = AntiqueGold,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.section_schedule_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = ChampagneGold,
                )
                Text(
                    text = stringResource(R.string.schedule_cdmx_clock, cdmxClock),
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlateTertiary,
                )
            }
            Icon(
                imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (isExpanded) {
                    stringResource(R.string.schedule_collapse)
                } else {
                    stringResource(R.string.schedule_expand)
                },
                tint = AntiqueGold,
                modifier = Modifier.size(24.dp),
            )
        }

        AnimatedVisibility(visible = isExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                programs.forEach { program ->
                    ProgramScheduleRow(
                        program = program,
                        isCurrent = program.id == currentProgram.id,
                    )
                }
            }
        }
    }
}

@Composable
fun ProgramScheduleRow(
    program: RadioProgram,
    isCurrent: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (isCurrent) GoldContainerDark.copy(alpha = 0.72f) else MidnightVoid.copy(alpha = 0.45f),
        border = BorderStroke(
            width = if (isCurrent) 1.dp else 0.5.dp,
            color = if (isCurrent) AntiqueGold.copy(alpha = 0.7f) else DividerSubtle,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.width(86.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = program.scheduleLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isCurrent) ChampagneGold else WarmSandSecondary,
                )
                if (isCurrent) {
                    Surface(
                        shape = CircleShape,
                        color = OnAirCrimson.copy(alpha = 0.2f),
                        border = BorderStroke(0.5.dp, OnAirCrimson.copy(alpha = 0.6f)),
                    ) {
                        Text(
                            text = stringResource(R.string.schedule_now_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFF8F96),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isCurrent) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircleOutline,
                            contentDescription = null,
                            tint = AntiqueGold,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = program.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isCurrent) ChampagneGold else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${program.host} • ${program.genreTag}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AntiqueGold.copy(alpha = 0.85f),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = program.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmSandSecondary,
                )
            }
        }
    }
}

@Composable
fun StationFooter(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 18.dp, start = 12.dp, end = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HorizontalDivider(
            modifier = Modifier.width(120.dp),
            color = AntiqueGold.copy(alpha = 0.4f),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "“${stringResource(R.string.station_slogan)}”",
            style = MaterialTheme.typography.titleLarge.copy(fontStyle = FontStyle.Italic),
            color = ChampagneGold,
            textAlign = TextAlign.Center,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = AntiqueGold,
                modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.station_location),
                style = MaterialTheme.typography.bodySmall,
                color = WarmSandSecondary,
                textAlign = TextAlign.Center,
            )
        }
        Text(
            text = stringResource(R.string.footer_copyright),
            style = MaterialTheme.typography.labelSmall,
            color = MutedSlateTertiary,
            textAlign = TextAlign.Center,
        )
    }
}
