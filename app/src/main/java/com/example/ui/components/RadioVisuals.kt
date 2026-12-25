package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.PlaybackStatus
import com.example.ui.theme.ConnectingAmber
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.MetallicIceWhite
import com.example.ui.theme.MidnightCanvas
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.OfflineSlate
import com.example.ui.theme.OnAirCrimson
import com.example.ui.theme.OnAirCrimsonGlow
import com.example.ui.theme.SunsetOrange
import kotlin.math.abs
import kotlin.math.sin

private val LogoSpectrumColors = listOf(
    NeonCyan,
    ElectricBlue,
    NeonMagenta,
    SunsetOrange,
)

private fun sampleLogoSpectrum(t: Float): Color {
    val clamped = t.coerceIn(0f, 1f)
    return when {
        clamped < 0.33f -> lerp(NeonCyan, ElectricBlue, clamped / 0.33f)
        clamped < 0.66f -> lerp(ElectricBlue, NeonMagenta, (clamped - 0.33f) / 0.33f)
        else -> lerp(NeonMagenta, SunsetOrange, (clamped - 0.66f) / 0.34f)
    }
}

@Composable
fun StudioAtmosphericBackground(
    modifier: Modifier = Modifier,
) {
    val studioPreviewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_studio_backdrop_1798216841780)
    } else {
        null
    }

    val softGold = Color(0xFFF3CF82)
    val warmGold = Color(0xFFD9A648)
    val royalPurple = Color(0xFF7B2FF7)
    val rosePink = Color(0xFFFF4DA6)

    Box(modifier = modifier.fillMaxSize().background(MidnightVoid)) {
        // Subtle upper studio mood
        AsyncImage(
            model = R.drawable.img_studio_backdrop_1798216841780,
            contentDescription = stringResource(R.string.cd_studio_backdrop),
            placeholder = studioPreviewPainter,
            error = studioPreviewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .alpha(0.14f),
        )

        // Vertical fade into deep velvet obsidian
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to MidnightVoid.copy(alpha = 0.65f),
                        0.32f to MidnightVoid.copy(alpha = 0.90f),
                        0.72f to MidnightVoid.copy(alpha = 0.92f),
                        1.0f to MidnightVoid,
                    ),
                ),
        )

        // Soft ambient glows: blue-purple-pink-orange logo aura + gentle golden highlights
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    // Subtle golden cover-style corner glows (drawRect prevents hard circle clip edges)
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(softGold.copy(alpha = 0.11f), Color.Transparent),
                            center = Offset(size.width * 0.50f, size.height * 0.08f),
                            radius = size.maxDimension * 0.34f,
                        ),
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(warmGold.copy(alpha = 0.08f), Color.Transparent),
                            center = Offset(size.width * 0.14f, size.height * 0.68f),
                            radius = size.maxDimension * 0.28f,
                        ),
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(softGold.copy(alpha = 0.08f), Color.Transparent),
                            center = Offset(size.width * 0.86f, size.height * 0.72f),
                            radius = size.maxDimension * 0.26f,
                        ),
                    )

                    // Logo spectrum halos (blue -> purple -> pink -> orange) behind middle section
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(ElectricBlue.copy(alpha = 0.13f), Color.Transparent),
                            center = Offset(size.width * 0.12f, size.height * 0.24f),
                            radius = size.maxDimension * 0.38f,
                        ),
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(royalPurple.copy(alpha = 0.12f), Color.Transparent),
                            center = Offset(size.width * 0.48f, size.height * 0.28f),
                            radius = size.maxDimension * 0.36f,
                        ),
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(rosePink.copy(alpha = 0.10f), Color.Transparent),
                            center = Offset(size.width * 0.74f, size.height * 0.22f),
                            radius = size.maxDimension * 0.30f,
                        ),
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(SunsetOrange.copy(alpha = 0.11f), Color.Transparent),
                            center = Offset(size.width * 0.90f, size.height * 0.34f),
                            radius = size.maxDimension * 0.32f,
                        ),
                    )

                    // Flowing subtle acoustic soundwave ribbons across the canvas
                    val waveBrush = Brush.horizontalGradient(
                        listOf(
                            NeonCyan.copy(alpha = 0.20f),
                            ElectricBlue.copy(alpha = 0.22f),
                            royalPurple.copy(alpha = 0.24f),
                            rosePink.copy(alpha = 0.22f),
                            SunsetOrange.copy(alpha = 0.20f),
                        ),
                    )
                    val subtleWaveBrush = Brush.horizontalGradient(
                        listOf(
                            NeonCyan.copy(alpha = 0.10f),
                            royalPurple.copy(alpha = 0.12f),
                            rosePink.copy(alpha = 0.11f),
                            SunsetOrange.copy(alpha = 0.10f),
                        ),
                    )
                    val waveConfigs = listOf(
                        Triple(0.39f, 22f, 2.2f),
                        Triple(0.42f, 14f, 3.1f),
                        Triple(0.76f, 18f, 2.6f),
                    )
                    waveConfigs.forEachIndexed { idx, (yRatio, ampDp, freq) ->
                        val path = Path()
                        val baseY = size.height * yRatio
                        val amp = ampDp.dp.toPx()
                        val steps = 72
                        for (s in 0..steps) {
                            val t = s.toFloat() / steps
                            val x = size.width * t
                            val env = sin(t * Math.PI).toFloat()
                            val y = baseY + sin(t * Math.PI * 2.0 * freq + idx * 1.1).toFloat() * amp * env
                            if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(
                            path = path,
                            brush = if (idx == 0) waveBrush else subtleWaveBrush,
                            style = Stroke(width = if (idx == 0) 1.6.dp.toPx() else 1.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }

                    // Delicate distant horizon equalizer bars behind lower skyline
                    val bgBarCount = 44
                    val slotW = size.width / bgBarCount
                    val barW = (slotW * 0.42f).coerceAtLeast(2.dp.toPx())
                    val horizonBaseY = size.height * 0.87f
                    val maxBarH = size.height * 0.10f
                    val heights = floatArrayOf(
                        0.18f, 0.28f, 0.42f, 0.26f, 0.54f, 0.36f, 0.68f, 0.48f, 0.78f, 0.40f, 0.62f,
                        0.32f, 0.50f, 0.72f, 0.45f, 0.84f, 0.58f, 0.38f, 0.66f, 0.90f, 0.52f, 0.74f,
                        0.46f, 0.82f, 0.60f, 0.34f, 0.64f, 0.76f, 0.44f, 0.58f, 0.30f, 0.48f, 0.70f,
                        0.42f, 0.56f, 0.28f, 0.40f, 0.62f, 0.35f, 0.48f, 0.24f, 0.36f, 0.22f, 0.16f,
                    )
                    for (i in 0 until bgBarCount) {
                        val t = i.toFloat() / (bgBarCount - 1)
                        val barColor = when {
                            t < 0.28f -> lerp(NeonCyan, ElectricBlue, t / 0.28f)
                            t < 0.56f -> lerp(ElectricBlue, royalPurple, (t - 0.28f) / 0.28f)
                            t < 0.80f -> lerp(royalPurple, rosePink, (t - 0.56f) / 0.24f)
                            else -> lerp(rosePink, SunsetOrange, (t - 0.80f) / 0.20f)
                        }
                        val h = maxBarH * heights[i % heights.size]
                        val x = i * slotW + (slotW - barW) / 2f
                        drawRoundRect(
                            color = barColor.copy(alpha = 0.12f),
                            topLeft = Offset(x, horizonBaseY - h),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(barW / 2f, barW / 2f),
                        )
                    }

                    // Gentle golden sparkles / dust bokeh like warm cover accents
                    val sparkles = listOf(
                        Triple(0.11f, 0.14f, 2.2f),
                        Triple(0.24f, 0.09f, 1.4f),
                        Triple(0.79f, 0.12f, 2.0f),
                        Triple(0.88f, 0.21f, 1.3f),
                        Triple(0.17f, 0.35f, 1.6f),
                        Triple(0.83f, 0.41f, 1.8f),
                        Triple(0.08f, 0.53f, 1.4f),
                        Triple(0.92f, 0.58f, 2.1f),
                        Triple(0.29f, 0.69f, 1.5f),
                        Triple(0.68f, 0.66f, 1.9f),
                        Triple(0.45f, 0.72f, 1.2f),
                        Triple(0.58f, 0.77f, 1.7f),
                    )
                    sparkles.forEachIndexed { i, (px, py, rDp) ->
                        val c = Offset(size.width * px, size.height * py)
                        val r = rDp.dp.toPx()
                        val alphaGlow = if (i % 3 == 0) 0.26f else 0.17f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(softGold.copy(alpha = alphaGlow), Color.Transparent),
                                center = c,
                                radius = r * 5.2f,
                            ),
                            center = c,
                            radius = r * 5.2f,
                        )
                        drawCircle(
                            color = softGold.copy(alpha = 0.55f),
                            radius = r,
                            center = c,
                        )
                    }
                },
        )
    }
}

/**
 * Silueta oficial dorada y plateada con fondo transparente de la CDMX
 * (Catedral Metropolitana, Torre Latinoamericana y Ángel de la Independencia).
 * Sin oscurecer y con alpha 1.0 para que luzca nítida y brillante.
 */
@Composable
fun CdmxGoldSilverSkylineLayer(
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_cdmx_dorado_plateado)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(134.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        // Subtle fading gold horizon hairline giving the compact skyline a unified full-width anchor
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color.Transparent,
                        0.18f to Color(0x66D9A648),
                        0.50f to Color(0xAAF6D587),
                        0.82f to Color(0x66D9A648),
                        1.0f to Color.Transparent,
                    ),
                ),
        )
        AsyncImage(
            model = R.drawable.img_cdmx_dorado_plateado,
            contentDescription = stringResource(R.string.cd_cdmx_skyline),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Fit,
            alignment = Alignment.BottomCenter,
            modifier = Modifier
                .height(134.dp),
        )
        // Dos gatitos pequeños en silueta dorada/plateada caminando despacio por la base
        WalkingSkylineKittens(
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
fun RetroGlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = GoldBorderSubtle,
    containerColor: Color = GlassSurface,
    cornerRadius: Dp = 22.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.04f),
                            Color.Transparent,
                        ),
                    ),
                )
                .padding(18.dp),
            content = content,
        )
    }
}

@Composable
fun LiveStatusPill(
    status: PlaybackStatus,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "status_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dot_alpha",
    )

    val (dotColor, bgColor, borderColor, text, shouldPulse) = when (status) {
        PlaybackStatus.PLAYING -> StatusStyle(
            dotColor = OnAirCrimson,
            bgColor = OnAirCrimsonGlow.copy(alpha = 0.24f),
            borderColor = OnAirCrimson.copy(alpha = 0.60f),
            text = stringResource(R.string.status_live_cdmx),
            shouldPulse = true,
        )
        PlaybackStatus.CONNECTING -> StatusStyle(
            dotColor = ConnectingAmber,
            bgColor = ConnectingAmber.copy(alpha = 0.16f),
            borderColor = ConnectingAmber.copy(alpha = 0.48f),
            text = stringResource(R.string.status_connecting),
            shouldPulse = true,
        )
        PlaybackStatus.PAUSED -> StatusStyle(
            dotColor = NeonCyan,
            bgColor = NeonCyan.copy(alpha = 0.10f),
            borderColor = GoldBorderSubtle,
            text = stringResource(R.string.status_paused),
            shouldPulse = false,
        )
        PlaybackStatus.IDLE -> StatusStyle(
            dotColor = NeonCyan,
            bgColor = MidnightCanvas.copy(alpha = 0.80f),
            borderColor = GoldBorderSubtle,
            text = stringResource(R.string.status_paused),
            shouldPulse = false,
        )
        PlaybackStatus.OFFLINE -> StatusStyle(
            dotColor = OnAirCrimson.copy(alpha = 0.85f),
            bgColor = MidnightCanvas.copy(alpha = 0.82f),
            borderColor = OnAirCrimson.copy(alpha = 0.35f),
            text = stringResource(R.string.status_offline),
            shouldPulse = false,
        )
        PlaybackStatus.UNCONFIGURED -> StatusStyle(
            dotColor = OfflineSlate,
            bgColor = MidnightCanvas.copy(alpha = 0.82f),
            borderColor = GoldBorderSubtle,
            text = stringResource(R.string.status_offline),
            shouldPulse = false,
        )
    }

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier.size(10.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (shouldPulse) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .alpha(pulseAlpha * 0.65f)
                            .clip(CircleShape)
                            .background(dotColor),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .alpha(if (shouldPulse) 0.55f + (pulseAlpha * 0.45f) else 0.9f)
                        .clip(CircleShape)
                        .background(dotColor),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

private data class StatusStyle(
    val dotColor: Color,
    val bgColor: Color,
    val borderColor: Color,
    val text: String,
    val shouldPulse: Boolean,
)

@Composable
fun StationEmblemHero(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 198.dp,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_benji_official_logo)
    } else {
        null
    }

    val infiniteTransition = rememberInfiniteTransition(label = "emblem_aura")
    val auraScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "aura_scale",
    )
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ring_rotation",
    )

    Box(
        modifier = modifier.size(size + 32.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Outer luminous neon ring matching the official logo's cyan-magenta-orange arc
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = if (isPlaying) auraScale else 1f
                    scaleX = s
                    scaleY = s
                    rotationZ = if (isPlaying) rotationAngle else 0f
                },
        ) {
            val radius = this.size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonMagenta.copy(alpha = if (isPlaying) 0.24f else 0.12f),
                        NeonCyan.copy(alpha = if (isPlaying) 0.10f else 0.04f),
                        Color.Transparent,
                    ),
                ),
                radius = radius,
            )
            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(
                        NeonCyan.copy(alpha = if (isPlaying) 0.90f else 0.50f),
                        ElectricBlue.copy(alpha = if (isPlaying) 0.70f else 0.35f),
                        NeonMagenta.copy(alpha = if (isPlaying) 0.90f else 0.50f),
                        SunsetOrange.copy(alpha = if (isPlaying) 0.90f else 0.50f),
                        NeonCyan.copy(alpha = if (isPlaying) 0.90f else 0.50f),
                    ),
                ),
                radius = radius - 3.dp.toPx(),
                style = Stroke(width = 2.dp.toPx()),
            )
        }

        // Circular emblem holding the EXACT official Benji Radio logo without cropping or tinting
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(MidnightVoid)
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(LogoSpectrumColors),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = R.drawable.img_benji_official_logo,
                contentDescription = stringResource(R.string.cd_station_logo),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
            )
        }
    }
}

@Composable
fun CentralPlayButton(
    status: PlaybackStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPlaying = status == PlaybackStatus.PLAYING
    val isConnecting = status == PlaybackStatus.CONNECTING

    val infiniteTransition = rememberInfiniteTransition(label = "play_halo")
    val haloProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "halo_progress",
    )

    val cdText = if (isPlaying || isConnecting) {
        stringResource(R.string.cd_pause)
    } else {
        stringResource(R.string.cd_play)
    }

    Box(
        modifier = modifier.size(116.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (isPlaying || isConnecting) {
            val haloSize = 86.dp + (28.dp * haloProgress)
            Box(
                modifier = Modifier
                    .size(haloSize)
                    .alpha((1f - haloProgress) * 0.65f)
                    .clip(CircleShape)
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(
                            if (isPlaying) LogoSpectrumColors else listOf(ConnectingAmber, SunsetOrange),
                        ),
                        shape = CircleShape,
                    ),
            )
        }

        val interactionSource = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .size(84.dp)
                .testTag("play_pause_button")
                .semantics {
                    contentDescription = cdText
                }
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF00A8E8),
                            Color(0xFF7B2FF7),
                            Color(0xFFE02BFF),
                            Color(0xFFF26513),
                        ),
                    ),
                )
                .border(
                    width = 1.5.dp,
                    color = MetallicIceWhite.copy(alpha = 0.72f),
                    shape = CircleShape,
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true, color = MidnightVoid),
                    role = Role.Button,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (isConnecting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(34.dp),
                    color = MetallicIceWhite,
                    strokeWidth = 3.dp,
                )
            } else {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = MetallicIceWhite,
                    modifier = Modifier.size(44.dp),
                )
            }
        }
    }
}

@Composable
fun AudioEqualizerVisualizer(
    isActive: Boolean,
    isConnecting: Boolean,
    modifier: Modifier = Modifier,
    barCount: Int = 28,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "eq_wave")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "eq_phase",
    )

    val cdEqualizer = stringResource(R.string.cd_equalizer)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .semantics { contentDescription = cdEqualizer },
    ) {
        val totalWidth = size.width
        val height = size.height
        val slotWidth = totalWidth / barCount
        val barWidth = (slotWidth * 0.56f).coerceAtLeast(3.dp.toPx())
        val centerIdx = (barCount - 1) / 2f

        for (i in 0 until barCount) {
            val progress = i.toFloat() / (barCount - 1).coerceAtLeast(1)
            val distanceFromCenter = abs(i - centerIdx) / centerIdx
            val envelope = (1f - (distanceFromCenter * 0.55f)).coerceIn(0.3f, 1f)

            val level = when {
                isActive -> {
                    val w1 = (sin(phase + i * 0.52f) + 1f) * 0.5f
                    val w2 = (sin(phase * 2f - i * 0.87f) + 1f) * 0.5f
                    val w3 = (sin(phase * 1.4f + i * 1.31f) + 1f) * 0.5f
                    (0.18f + (w1 * 0.42f + w2 * 0.25f + w3 * 0.15f)) * envelope
                }
                isConnecting -> {
                    val w = (sin(phase * 1.5f - i * 0.35f) + 1f) * 0.5f
                    (0.15f + w * 0.30f) * envelope
                }
                else -> {
                    0.11f + (1f - distanceFromCenter) * 0.09f
                }
            }

            val barHeight = (height * level).coerceIn(4.dp.toPx(), height)
            val x = i * slotWidth + (slotWidth - barWidth) / 2f
            val y = (height - barHeight) / 2f
            val spectrumColor = sampleLogoSpectrum(progress)

            drawRoundRect(
                color = if (isActive || isConnecting) spectrumColor else spectrumColor.copy(alpha = 0.42f),
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
            )
        }
    }
}
