package com.wangzan101.mika.voicecall.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.wangzan101.mika.ui.theme.MikaTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dante: indicador circular estilo HUD ("reactor") que rodea la esfera de voz.
 * Anillos concéntricos que giran en sentidos opuestos, marcas de escala y un halo cian
 * que crece con [level] (0..1, nivel real de micrófono o altavoz). [speaking] cambia el tono
 * (cian al escuchar, azul eléctrico al hablar). Diseño original, dibujado con Canvas.
 * Se detiene fuera de pantalla y queda estático si el sistema tiene las animaciones desactivadas.
 */
@Composable
fun ArcReactor(
    level: Float,
    speaking: Boolean,
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = MikaTheme.reduceMotion
    var timeNanos by remember { mutableLongStateOf(0L) }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, reduceMotion) {
        if (reduceMotion) return@LaunchedEffect
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                withFrameNanos { timeNanos = it }
            }
        }
    }
    val smooth = remember { FloatArray(1) }
    Canvas(modifier) {
        val t = if (reduceMotion) 0f else timeNanos / 1e9f
        smooth[0] += (level.coerceIn(0f, 1f) - smooth[0]) * 0.25f
        drawReactor(t, smooth[0], speaking, active)
    }
}

private val Cyan = Color(0xFF22D3EE)
private val Electric = Color(0xFF3B82F6)
private val Ice = Color(0xFFBFF6FF)

private fun DrawScope.drawReactor(t: Float, level: Float, speaking: Boolean, active: Boolean) {
    val c = Offset(size.width / 2f, size.height / 2f)
    val r = size.minDimension / 2f
    val tone = if (speaking) Electric else Cyan
    val dim = if (active) 1f else 0.45f
    val pulse = 0.5f + 0.5f * sin(t * 2.2f)

    // Halo: un degradado radial que respira y crece con la voz
    val glow = (0.18f + 0.12f * pulse + 0.55f * level) * dim
    drawCircle(
        Brush.radialGradient(
            listOf(tone.copy(alpha = glow), tone.copy(alpha = glow * 0.35f), Color.Transparent),
            center = c, radius = r,
        ),
        radius = r, center = c,
    )

    // Anillo exterior de marcas (escala), gira lento
    val ticks = 72
    rotate(t * 6f, c) {
        for (i in 0 until ticks) {
            val a = (2 * PI * i / ticks).toFloat()
            val long = i % 6 == 0
            val r1 = r * 0.95f
            val r2 = r * (if (long) 0.86f else 0.90f)
            drawLine(
                tone.copy(alpha = (if (long) 0.8f else 0.35f) * dim),
                Offset(c.x + r1 * cos(a), c.y + r1 * sin(a)),
                Offset(c.x + r2 * cos(a), c.y + r2 * sin(a)),
                strokeWidth = if (long) r * 0.012f else r * 0.006f,
            )
        }
    }

    // Arcos segmentados en sentidos opuestos
    arcRing(c, r * 0.80f, r * 0.022f, segments = 3, sweep = 70f, start = -t * 40f, color = tone.copy(alpha = 0.85f * dim))
    arcRing(c, r * 0.72f, r * 0.010f, segments = 6, sweep = 34f, start = t * 65f, color = Ice.copy(alpha = 0.55f * dim))
    arcRing(c, r * 0.64f, r * 0.016f, segments = 2, sweep = 120f + 40f * level, start = -t * 25f + 90f, color = tone.copy(alpha = 0.7f * dim))

    // Anillo fino continuo + anillo de nivel (la voz lo "carga")
    drawCircle(tone.copy(alpha = 0.35f * dim), radius = r * 0.57f, center = c, style = Stroke(r * 0.006f))
    drawArc(
        Ice.copy(alpha = 0.9f * dim),
        startAngle = -90f, sweepAngle = 360f * (0.08f + 0.92f * level),
        useCenter = false,
        topLeft = Offset(c.x - r * 0.53f, c.y - r * 0.53f), size = Size(r * 1.06f, r * 1.06f),
        style = Stroke(r * 0.014f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.arcRing(c: Offset, radius: Float, width: Float, segments: Int, sweep: Float, start: Float, color: Color) {
    val step = 360f / segments
    for (i in 0 until segments) {
        drawArc(
            color, startAngle = start + i * step, sweepAngle = sweep, useCenter = false,
            topLeft = Offset(c.x - radius, c.y - radius), size = Size(radius * 2, radius * 2),
            style = Stroke(width, cap = StrokeCap.Round),
        )
    }
}
