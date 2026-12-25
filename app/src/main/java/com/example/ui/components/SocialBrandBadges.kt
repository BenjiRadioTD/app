package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MetallicIceWhite
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.WarmSandSecondary

enum class SocialPlatform {
    FACEBOOK,
    INSTAGRAM,
    X,
    YOUTUBE,
    THREADS,
    WEBSITE,
    ZENO,
}

private val LogoGradientColors = listOf(
    NeonCyan,
    ElectricBlue,
    Color(0xFF7B2FF7),
    NeonMagenta,
    Color(0xFFFF4DA6),
    SunsetOrange,
)

private val FineGoldBorderColors = listOf(
    Color(0xFFFFE59D),
    Color(0xFFD9A648),
    Color(0xFFF6D587),
    Color(0xFFBA842D),
)

@Composable
fun SocialBrandCircleButton(
    platform: SocialPlatform,
    label: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    circleSize: Dp = 46.dp,
    glyphSize: Dp = 22.dp,
    showLabel: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 32.dp, color = NeonCyan),
                role = Role.Button,
                onClick = onClick,
            )
            .testTag(testTag)
            .semantics { contentDescription = label }
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Box(
            modifier = Modifier
                .size(circleSize + 6.dp)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFA23BFF).copy(alpha = 0.50f),
                                Color(0xFFF6D587).copy(alpha = 0.24f),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = size.minDimension * 0.56f,
                        ),
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(circleSize)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = LogoGradientColors,
                            start = Offset.Zero,
                            end = Offset(150f, 150f),
                        ),
                    )
                    .border(
                        width = 1.6.dp,
                        brush = Brush.linearGradient(FineGoldBorderColors),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                // Subtle dark center vignette so white brand glyphs stay ultra crisp
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.08f),
                                    Color.Black.copy(alpha = 0.30f),
                                ),
                            ),
                        ),
                )
                Canvas(modifier = Modifier.size(glyphSize)) {
                    when (platform) {
                        SocialPlatform.FACEBOOK -> drawFacebookMark(MetallicIceWhite)
                        SocialPlatform.INSTAGRAM -> drawInstagramMark(MetallicIceWhite)
                        SocialPlatform.X -> drawXMark(MetallicIceWhite)
                        SocialPlatform.YOUTUBE -> drawYouTubeMark(MetallicIceWhite)
                        SocialPlatform.THREADS -> drawThreadsMark(MetallicIceWhite)
                        SocialPlatform.WEBSITE -> drawWebsiteGlobeMark(MetallicIceWhite)
                        SocialPlatform.ZENO -> drawZenoMark(MetallicIceWhite)
                    }
                }
            }
        }

        if (showLabel) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xCC04050E))
                    .padding(horizontal = 4.dp, vertical = 1.5.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.sp,
                        lineHeight = 10.sp,
                        letterSpacing = 0.2.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MetallicIceWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/**
 * Fila fija visible SIN scroll justo arriba de la barra En Vivo / Programación.
 * Transparente para que la silueta dorada y plateada de la CDMX brille claramente detrás.
 */
@Composable
fun DockedSocialIconsRow(
    onOpenFacebook: () -> Unit,
    onOpenInstagram: () -> Unit,
    onOpenX: () -> Unit,
    onOpenYouTube: () -> Unit,
    onOpenThreads: () -> Unit,
    onOpenWebsite: () -> Unit,
    onOpenZeno: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        val isWide = maxWidth >= 560.dp
        val circleSize = if (isWide) 52.dp else if (maxWidth >= 390.dp) 46.dp else 42.dp
        val glyphSize = if (isWide) 24.dp else if (maxWidth >= 390.dp) 21.dp else 19.dp

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SocialBrandCircleButton(
                platform = SocialPlatform.FACEBOOK,
                label = stringResource(R.string.social_facebook),
                testTag = "social_facebook_button",
                onClick = onOpenFacebook,
                circleSize = circleSize,
                glyphSize = glyphSize,
                modifier = Modifier.weight(1f),
            )
            SocialBrandCircleButton(
                platform = SocialPlatform.INSTAGRAM,
                label = stringResource(R.string.social_instagram),
                testTag = "social_instagram_button",
                onClick = onOpenInstagram,
                circleSize = circleSize,
                glyphSize = glyphSize,
                modifier = Modifier.weight(1f),
            )
            SocialBrandCircleButton(
                platform = SocialPlatform.X,
                label = stringResource(R.string.social_x),
                testTag = "social_x_button",
                onClick = onOpenX,
                circleSize = circleSize,
                glyphSize = glyphSize,
                modifier = Modifier.weight(1f),
            )
            SocialBrandCircleButton(
                platform = SocialPlatform.YOUTUBE,
                label = stringResource(R.string.social_youtube),
                testTag = "social_youtube_button",
                onClick = onOpenYouTube,
                circleSize = circleSize,
                glyphSize = glyphSize,
                modifier = Modifier.weight(1f),
            )
            SocialBrandCircleButton(
                platform = SocialPlatform.THREADS,
                label = stringResource(R.string.social_threads),
                testTag = "social_threads_button",
                onClick = onOpenThreads,
                circleSize = circleSize,
                glyphSize = glyphSize,
                modifier = Modifier.weight(1f),
            )
            SocialBrandCircleButton(
                platform = SocialPlatform.WEBSITE,
                label = if (isWide) stringResource(R.string.social_website) else "Web",
                testTag = "social_website_button",
                onClick = onOpenWebsite,
                circleSize = circleSize,
                glyphSize = glyphSize,
                modifier = Modifier.weight(1f),
            )
            SocialBrandCircleButton(
                platform = SocialPlatform.ZENO,
                label = stringResource(R.string.social_zeno),
                testTag = "social_zeno_button",
                onClick = onOpenZeno,
                circleSize = circleSize,
                glyphSize = glyphSize,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

private fun DrawScope.drawFacebookMark(color: Color) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.60f, h * 0.94f)
        lineTo(w * 0.43f, h * 0.94f)
        lineTo(w * 0.43f, h * 0.54f)
        lineTo(w * 0.28f, h * 0.54f)
        lineTo(w * 0.28f, h * 0.39f)
        lineTo(w * 0.43f, h * 0.39f)
        lineTo(w * 0.43f, h * 0.29f)
        cubicTo(
            w * 0.43f, h * 0.13f,
            w * 0.52f, h * 0.06f,
            w * 0.66f, h * 0.06f,
        )
        lineTo(w * 0.78f, h * 0.06f)
        lineTo(w * 0.78f, h * 0.20f)
        lineTo(w * 0.69f, h * 0.20f)
        cubicTo(
            w * 0.62f, h * 0.20f,
            w * 0.60f, h * 0.24f,
            w * 0.60f, h * 0.31f,
        )
        lineTo(w * 0.60f, h * 0.39f)
        lineTo(w * 0.77f, h * 0.39f)
        lineTo(w * 0.74f, h * 0.54f)
        lineTo(w * 0.60f, h * 0.54f)
        close()
    }
    drawPath(path = path, color = color)
}

private fun DrawScope.drawInstagramMark(color: Color) {
    val w = size.width
    val h = size.height
    val stroke = Stroke(width = w * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawRoundRect(
        color = color,
        topLeft = Offset(w * 0.10f, h * 0.10f),
        size = Size(w * 0.80f, h * 0.80f),
        cornerRadius = CornerRadius(w * 0.23f, w * 0.23f),
        style = stroke,
    )
    drawCircle(
        color = color,
        radius = w * 0.20f,
        center = center,
        style = stroke,
    )
    drawCircle(
        color = color,
        radius = w * 0.055f,
        center = Offset(w * 0.73f, h * 0.27f),
    )
}

private fun DrawScope.drawXMark(color: Color) {
    val w = size.width
    val h = size.height
    val slashStroke = Stroke(width = w * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val band = Path().apply {
        moveTo(w * 0.14f, h * 0.12f)
        lineTo(w * 0.34f, h * 0.12f)
        lineTo(w * 0.86f, h * 0.88f)
        lineTo(w * 0.66f, h * 0.88f)
        close()
    }
    drawPath(path = band, color = color)
    drawLine(
        color = color,
        start = Offset(w * 0.82f, h * 0.13f),
        end = Offset(w * 0.18f, h * 0.87f),
        strokeWidth = slashStroke.width,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawYouTubeMark(color: Color) {
    val w = size.width
    val h = size.height
    drawRoundRect(
        color = color,
        topLeft = Offset(w * 0.05f, h * 0.18f),
        size = Size(w * 0.90f, h * 0.64f),
        cornerRadius = CornerRadius(w * 0.19f, w * 0.19f),
    )
    val playTri = Path().apply {
        moveTo(w * 0.42f, h * 0.35f)
        lineTo(w * 0.67f, h * 0.50f)
        lineTo(w * 0.42f, h * 0.65f)
        close()
    }
    drawPath(path = playTri, color = Color(0xFF421759))
}

private fun DrawScope.drawThreadsMark(color: Color) {
    val w = size.width
    val h = size.height
    val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawArc(
        color = color,
        startAngle = 42f,
        sweepAngle = 292f,
        useCenter = false,
        topLeft = Offset(w * 0.10f, h * 0.08f),
        size = Size(w * 0.80f, h * 0.84f),
        style = stroke,
    )
    val inner = Path().apply {
        moveTo(w * 0.63f, h * 0.50f)
        cubicTo(
            w * 0.63f, h * 0.36f,
            w * 0.40f, h * 0.34f,
            w * 0.37f, h * 0.50f,
        )
        cubicTo(
            w * 0.35f, h * 0.65f,
            w * 0.56f, h * 0.70f,
            w * 0.64f, h * 0.56f,
        )
        cubicTo(
            w * 0.70f, h * 0.46f,
            w * 0.73f, h * 0.66f,
            w * 0.84f, h * 0.56f,
        )
    }
    drawPath(path = inner, color = color, style = stroke)
}

private fun DrawScope.drawWebsiteGlobeMark(color: Color) {
    val w = size.width
    val h = size.height
    val stroke = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
    val r = w * 0.41f
    drawCircle(color = color, radius = r, center = center, style = stroke)
    drawOval(
        color = color,
        topLeft = Offset(w * 0.30f, h * 0.09f),
        size = Size(w * 0.40f, h * 0.82f),
        style = stroke,
    )
    drawLine(
        color = color,
        start = Offset(w * 0.10f, h * 0.38f),
        end = Offset(w * 0.90f, h * 0.38f),
        strokeWidth = stroke.width * 0.9f,
    )
    drawLine(
        color = color,
        start = Offset(w * 0.10f, h * 0.62f),
        end = Offset(w * 0.90f, h * 0.62f),
        strokeWidth = stroke.width * 0.9f,
    )
}

private fun DrawScope.drawZenoMark(color: Color) {
    val w = size.width
    val h = size.height
    val stroke = Stroke(width = w * 0.115f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val zPath = Path().apply {
        moveTo(w * 0.17f, h * 0.23f)
        lineTo(w * 0.73f, h * 0.23f)
        lineTo(w * 0.21f, h * 0.79f)
        lineTo(w * 0.78f, h * 0.79f)
    }
    drawPath(path = zPath, color = color, style = stroke)

    val arcStroke = Stroke(width = w * 0.068f, cap = StrokeCap.Round)
    drawArc(
        color = color,
        startAngle = -72f,
        sweepAngle = 56f,
        useCenter = false,
        topLeft = Offset(w * 0.56f, h * 0.06f),
        size = Size(w * 0.38f, h * 0.38f),
        style = arcStroke,
    )
    drawCircle(
        color = color,
        radius = w * 0.055f,
        center = Offset(w * 0.84f, h * 0.36f),
    )
}
