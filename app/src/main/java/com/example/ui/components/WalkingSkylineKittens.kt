package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

private const val FULL_CROSS_SECONDS = 34f
private const val FRAME_INTERVAL_MS = 40L // ~25 FPS: suave y muy ligero para batería

/**
 * Dos gatitos pequeños en silueta dorada y plateada caminando despacio de izquierda a derecha
 * por la base del skyline de la CDMX.
 * La animación se pausa automáticamente cuando la app pasa a segundo plano (Lifecycle RESUMED),
 * sin afectar el audio en reproducción.
 */
@Composable
fun WalkingSkylineKittens(
    modifier: Modifier = Modifier,
) {
    val isPreview = LocalInspectionMode.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // En vista previa los mostramos caminando en la zona izquierda visible del horizonte
    var progress by remember { mutableFloatStateOf(if (isPreview) 0.24f else 0.12f) }
    var walkPhase by remember { mutableFloatStateOf(if (isPreview) 0.8f else 0f) }

    LaunchedEffect(lifecycleOwner, isPreview) {
        if (isPreview) return@LaunchedEffect
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var lastTimeNs = System.nanoTime()
            while (true) {
                delay(FRAME_INTERVAL_MS)
                val nowNs = System.nanoTime()
                val dt = ((nowNs - lastTimeNs) / 1_000_000_000f).coerceIn(0f, 0.2f)
                lastTimeNs = nowNs

                progress = (progress + dt / FULL_CROSS_SECONDS) % 1f
                walkPhase = (walkPhase + dt * 5.2f) % (2f * PI.toFloat())
            }
        }
    }

    val goldBodyBrush = remember {
        Brush.verticalGradient(
            listOf(
                Color(0xFFFFEBA8),
                Color(0xFFE0AC4C),
                Color(0xFFAA7622),
            ),
        )
    }
    val silverBodyBrush = remember {
        Brush.verticalGradient(
            listOf(
                Color(0xFFF6F9FF),
                Color(0xFFC5D0E0),
                Color(0xFF8391A6),
            ),
        )
    }
    val goldRimColor = Color(0xFFFFF0BC)
    val silverRimColor = Color(0xFFFFFFFF)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(24.dp),
    ) {
        val marginPx = 42.dp.toPx()
        val travelSpan = size.width + (marginPx * 2f)
        val leadX = -marginPx + (travelSpan * progress)
        val trailOffset = 30.dp.toPx()

        // Gatito dorado (líder, ligeramente más grande)
        val goldWidth = 23.dp.toPx()
        val goldHeight = 18.dp.toPx()
        val goldTopY = size.height - goldHeight - 1.dp.toPx()
        drawWalkingKitten(
            leftX = leadX,
            topY = goldTopY,
            width = goldWidth,
            height = goldHeight,
            phase = walkPhase,
            fillBrush = goldBodyBrush,
            rimColor = goldRimColor,
            glowColor = Color(0xFFF6D587),
        )

        // Gatito plateado (compañero, caminando detrás con paso ligeramente desfasado)
        val silverWidth = 19.dp.toPx()
        val silverHeight = 15.dp.toPx()
        val silverTopY = size.height - silverHeight - 1.dp.toPx()
        drawWalkingKitten(
            leftX = leadX - trailOffset,
            topY = silverTopY,
            width = silverWidth,
            height = silverHeight,
            phase = walkPhase + 1.85f,
            fillBrush = silverBodyBrush,
            rimColor = silverRimColor,
            glowColor = Color(0xFFD5E1F2),
        )
    }
}

private fun DrawScope.drawWalkingKitten(
    leftX: Float,
    topY: Float,
    width: Float,
    height: Float,
    phase: Float,
    fillBrush: Brush,
    rimColor: Color,
    glowColor: Color,
) {
    // Si está completamente fuera de la pantalla horizontalmente, no dibuja nada
    if (leftX + width < -16f || leftX > size.width + 16f) return

    val strideA = sin(phase)
    val strideB = sin(phase + PI.toFloat())
    val bobY = (kotlin.math.abs(sin(phase)) * height * 0.045f)
    val tailWave = sin(phase * 0.9f) * width * 0.07f

    translate(left = leftX, top = topY - bobY) {
        // Sombra suave de contacto en la base para despegar la silueta sobre tramos dorados brillantes
        drawOval(
            color = Color(0xFF040307).copy(alpha = 0.52f),
            topLeft = Offset(width * 0.22f, height * 0.90f + bobY * 0.6f),
            size = androidx.compose.ui.geometry.Size(width * 0.56f, height * 0.14f),
        )
        // Sutil contraste oscuro + halo metálico para resaltar sobre fondo oscuro y bloques dorados
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF06040A).copy(alpha = 0.36f), Color.Transparent),
                center = Offset(width * 0.52f, height * 0.56f),
                radius = width * 0.72f,
            ),
            radius = width * 0.72f,
            center = Offset(width * 0.52f, height * 0.56f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor.copy(alpha = 0.20f), Color.Transparent),
                center = Offset(width * 0.54f, height * 0.56f),
                radius = width * 0.62f,
            ),
            radius = width * 0.62f,
            center = Offset(width * 0.54f, height * 0.56f),
        )

        val legStroke = Stroke(
            width = (width * 0.088f).coerceAtLeast(1.6f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        val tailStroke = Stroke(
            width = (width * 0.072f).coerceAtLeast(1.4f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        val rimStroke = Stroke(
            width = (width * 0.032f).coerceAtLeast(0.75f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        // Cola curvada balanceándose suavemente (lado izquierdo = atrás)
        val tailPath = Path().apply {
            moveTo(width * 0.24f, height * 0.50f)
            cubicTo(
                width * 0.07f, height * 0.44f,
                width * 0.03f + tailWave, height * 0.20f,
                width * 0.14f + tailWave * 0.8f, height * 0.10f,
            )
        }
        drawPath(path = tailPath, brush = fillBrush, style = tailStroke)

        // Patitas alternadas caminando (izquierda = atrás, derecha = adelante)
        val hipY = height * 0.68f
        val footY = height * 0.98f

        // Patas del fondo (ligeramente desfasadas)
        drawLine(
            brush = fillBrush,
            start = Offset(width * 0.30f, hipY),
            end = Offset(width * 0.28f + strideB * width * 0.10f, footY),
            strokeWidth = legStroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            brush = fillBrush,
            start = Offset(width * 0.63f, hipY),
            end = Offset(width * 0.65f + strideB * width * 0.10f, footY),
            strokeWidth = legStroke.width,
            cap = StrokeCap.Round,
        )

        // Patas frontales
        drawLine(
            brush = fillBrush,
            start = Offset(width * 0.34f, hipY),
            end = Offset(width * 0.32f + strideA * width * 0.10f, footY),
            strokeWidth = legStroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            brush = fillBrush,
            start = Offset(width * 0.68f, hipY),
            end = Offset(width * 0.70f + strideA * width * 0.10f, footY),
            strokeWidth = legStroke.width,
            cap = StrokeCap.Round,
        )

        // Cuerpo estilizado mirando hacia la derecha
        val bodyPath = Path().apply {
            moveTo(width * 0.22f, height * 0.56f)
            cubicTo(
                width * 0.22f, height * 0.42f,
                width * 0.42f, height * 0.40f,
                width * 0.62f, height * 0.42f,
            )
            cubicTo(
                width * 0.74f, height * 0.43f,
                width * 0.77f, height * 0.56f,
                width * 0.73f, height * 0.68f,
            )
            cubicTo(
                width * 0.66f, height * 0.75f,
                width * 0.36f, height * 0.76f,
                width * 0.24f, height * 0.68f,
            )
            close()
        }
        drawPath(path = bodyPath, brush = fillBrush)
        drawPath(path = bodyPath, color = rimColor.copy(alpha = 0.65f), style = rimStroke)

        // Cabecita + dos orejas puntiagudas mirando a la derecha
        val headCenter = Offset(width * 0.77f, height * 0.33f)
        val headRadius = width * 0.155f
        val leftEar = Path().apply {
            moveTo(headCenter.x - headRadius * 0.75f, headCenter.y - headRadius * 0.28f)
            lineTo(headCenter.x - headRadius * 0.46f, headCenter.y - headRadius * 1.48f)
            lineTo(headCenter.x + headRadius * 0.05f, headCenter.y - headRadius * 0.72f)
            close()
        }
        val rightEar = Path().apply {
            moveTo(headCenter.x + headRadius * 0.12f, headCenter.y - headRadius * 0.74f)
            lineTo(headCenter.x + headRadius * 0.58f, headCenter.y - headRadius * 1.45f)
            lineTo(headCenter.x + headRadius * 0.80f, headCenter.y - headRadius * 0.25f)
            close()
        }
        drawPath(path = leftEar, brush = fillBrush)
        drawPath(path = rightEar, brush = fillBrush)
        drawCircle(
            brush = fillBrush,
            radius = headRadius,
            center = headCenter,
        )
        drawCircle(
            color = rimColor.copy(alpha = 0.7f),
            radius = headRadius,
            center = headCenter,
            style = rimStroke,
        )

        // Pequeño hocico sutil
        drawCircle(
            brush = fillBrush,
            radius = headRadius * 0.38f,
            center = Offset(headCenter.x + headRadius * 0.86f, headCenter.y + headRadius * 0.16f),
        )
    }
}
