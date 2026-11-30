package com.rrequalizer.pro.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rrequalizer.pro.model.DspMasterState
import com.rrequalizer.pro.model.GenrePresetType
import com.rrequalizer.pro.preset.FriskPresetRepository
import kotlin.math.*

@Composable
fun FrequencyResponseCanvas(
    state: DspMasterState,
    modifier: Modifier = Modifier
) {
    val accentCyan = Color(0xFF00E5FF)
    val accentGold = Color(0xFFFFB300)
    val gridColor = Color(0xFF263238)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(175.dp)
            .background(Color(0xFF0D1318), RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFF1F2D36), RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val centerY = h / 2f
            val maxDbRange = 16f

            val dbLines = listOf(-12f, -6f, 0f, 6f, 12f)
            dbLines.forEach { db ->
                val y = centerY - (db / maxDbRange) * (h / 2f)
                drawLine(
                    color = if (db == 0f) Color(0xFF455A64) else gridColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = if (db == 0f) 2f else 1f
                )
            }

            val minLog = log10(25f)
            val maxLog = log10(20000f)
            listOf(31f, 62f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f, 16000f).forEach { freq ->
                val x = ((log10(freq) - minLog) / (maxLog - minLog)) * w
                drawLine(color = gridColor, start = Offset(x, 0f), end = Offset(x, h), strokeWidth = 1f)
            }

            val steps = 140
            val curvePath = Path()
            val fillPath = Path()

            for (step in 0..steps) {
                val fraction = step.toFloat() / steps
                val logFreq = minLog + fraction * (maxLog - minLog)
                val freq = 10f.pow(logFreq)

                var totalDb = 0f

                FriskPresetRepository.GRAPHIC_FREQUENCIES.forEachIndexed { idx, centerFreq ->
                    val gain = state.graphicBandsDb.getOrElse(idx) { 0f }
                    val octaves = abs(log2(freq / centerFreq))
                    totalDb += gain * exp(-octaves * octaves * 1.6f)
                }

                state.parametricBands.filter { it.enabled }.forEach { band ->
                    val octaves = abs(log2(freq / band.frequencyHz))
                    val qSharpness = (band.qFactor * 0.9f).coerceIn(0.4f, 9f)
                    totalDb += band.gainDb * exp(-octaves * octaves * qSharpness)
                }

                if (state.bassBoostStrength > 0.01f && freq < 160f) {
                    val bassFactor = 1f - (freq / 160f)
                    totalDb += state.bassBoostStrength * 4.5f * bassFactor
                }

                if (state.clarityStrength > 0.01f) {
                    val presOct = abs(log2(freq / 3300f))
                    val airOct = abs(log2(freq / 11500f))
                    totalDb += state.clarityStrength * (2.8f * exp(-presOct * presOct * 1.4f) +
                            3.5f * exp(-airOct * airOct * 1.1f))
                }

                val clampedDb = totalDb.coerceIn(-maxDbRange, maxDbRange)
                val x = fraction * w
                val y = centerY - (clampedDb / maxDbRange) * (h / 2f)

                if (step == 0) {
                    curvePath.moveTo(x, y)
                    fillPath.moveTo(x, centerY)
                    fillPath.lineTo(x, y)
                } else {
                    curvePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }

                if (step == steps) {
                    fillPath.lineTo(x, centerY)
                    fillPath.close()
                }
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        accentCyan.copy(alpha = 0.28f),
                        accentGold.copy(alpha = 0.05f)
                    )
                )
            )

            drawPath(
                path = curvePath,
                brush = Brush.horizontalGradient(listOf(accentGold, accentCyan)),
                style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        val activeTitle = if (state.activePreset == GenrePresetType.CUSTOM && !state.customPresetName.isNullOrBlank()) {
            "MANUAL: ${state.customPresetName.uppercase()}"
        } else {
            state.activePreset.title.uppercase()
        }

        Row(
            modifier = Modifier.align(Alignment.TopStart),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "RR EQUALIZER • $activeTitle",
                color = Color(0xFF90A4AE),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
