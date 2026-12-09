package com.bloodpressure.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.min

data class RefLine(val value: Float, val color: Color, val dashed: Boolean = true)

@Composable
fun LineChart(
    series: List<Float>,
    lineColor: Color,
    yMin: Float,
    yMax: Float,
    refLines: List<RefLine> = emptyList(),
    secondSeries: List<Float>? = null,
    secondColor: Color? = null,
    abnormal: ((Float) -> Boolean)? = null,
    modifier: Modifier = Modifier
) {
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    val pad = 16f

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .pointerInput(series, secondSeries) {
                detectTapGestures { offset ->
                    val n = series.size
                    if (n == 0) return@detectTapGestures
                    val left = pad
                    val right = size.width - pad
                    var best = 0
                    var bestDist = Float.MAX_VALUE
                    for (i in 0 until n) {
                        val x = if (n == 1) (left + right) / 2 else left + i / (n - 1).toFloat() * (right - left)
                        val d = abs(offset.x - x)
                        if (d < bestDist) { bestDist = d; best = i }
                    }
                    val threshold = (right - left) / n + 24f
                    selectedIndex = if (bestDist <= threshold) best else null
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val left = pad
        val right = w - pad
        val top = pad
        val bottom = h - pad

        fun xOf(i: Int, n: Int): Float =
            if (n == 1) (left + right) / 2 else left + i / (n - 1).toFloat() * (right - left)

        fun yOf(v: Float): Float {
            val t = (v - yMin) / (yMax - yMin)
            return bottom - t * (bottom - top)
        }

        fun selColor(v: Float): Color =
            if (abnormal != null && abnormal(v)) Color(0xFFEF4444) else Color(0xFF10B981)

        // 参考线
        refLines.forEach { ref ->
            val y = yOf(ref.value)
            if (ref.dashed) {
                val dash = 16f
                var x = left
                while (x < right) {
                    drawLine(
                        color = ref.color,
                        start = androidx.compose.ui.geometry.Offset(x, y),
                        end = androidx.compose.ui.geometry.Offset(min(x + dash, right), y),
                        strokeWidth = 1f
                    )
                    x += dash + 10f
                }
            } else {
                drawLine(ref.color, androidx.compose.ui.geometry.Offset(left, y), androidx.compose.ui.geometry.Offset(right, y), strokeWidth = 1f)
            }
        }

        if (series.isEmpty()) return@Canvas

        // 折线
        val path = Path()
        series.forEachIndexed { i, v ->
            val x = xOf(i, series.size)
            val y = yOf(v)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color = lineColor, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f))

        // 数据点
        series.forEachIndexed { i, v ->
            val x = xOf(i, series.size)
            val selected = selectedIndex == i
            drawCircle(if (selected) selColor(v) else lineColor, radius = if (selected) 7f else 4f, center = androidx.compose.ui.geometry.Offset(x, yOf(v)))
        }

        // 第二条系列（低压）
        if (secondSeries != null && secondColor != null) {
            val path2 = Path()
            secondSeries.forEachIndexed { i, v ->
                val x = xOf(i, secondSeries.size)
                val y = yOf(v)
                if (i == 0) path2.moveTo(x, y) else path2.lineTo(x, y)
            }
            drawPath(path2, color = secondColor, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f))
            secondSeries.forEachIndexed { i, v ->
                val x = xOf(i, secondSeries.size)
                drawCircle(secondColor, radius = 4f, center = androidx.compose.ui.geometry.Offset(x, yOf(v)))
            }
        }

        // 选中点数值标签
        selectedIndex?.let { idx ->
            if (idx < series.size) {
                val x = xOf(idx, series.size)
                val y = yOf(series[idx])
                val label = if (secondSeries != null && idx < secondSeries.size) {
                    "${series[idx].toInt()}/${secondSeries[idx].toInt()}"
                } else {
                    series[idx].toInt().toString()
                }
                val paint = android.graphics.Paint().apply {
                    color = selColor(series[idx]).toArgb()
                    textSize = 34f
                    isFakeBoldText = true
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                val labelY = if (y - 24f < top) y + 34f else y - 24f
                drawContext.canvas.nativeCanvas.drawText(label, x, labelY, paint)
            }
        }
    }
}
