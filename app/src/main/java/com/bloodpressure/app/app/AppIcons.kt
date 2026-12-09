package com.bloodpressure.app.app

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale

/**
 * 线性图标：统一 0~24 网格、圆头圆角描边，与启动图标同一套语言。
 */
private const val STROKE = 1.9f

private fun Path.homePath(): Path = apply {
    moveTo(4.0f, 10.4f)
    lineTo(12.0f, 3.6f)
    lineTo(20.0f, 10.4f)
    moveTo(6.4f, 9.6f)
    lineTo(6.4f, 20.0f)
    lineTo(17.6f, 20.0f)
    lineTo(17.6f, 9.6f)
}

private fun Path.listPath(): Path = apply {
    moveTo(4.5f, 7.0f); lineTo(19.5f, 7.0f)
    moveTo(4.5f, 12.0f); lineTo(19.5f, 12.0f)
    moveTo(4.5f, 17.0f); lineTo(13.5f, 17.0f)
}

private fun Path.trendPath(): Path = apply {
    moveTo(4.0f, 17.4f)
    lineTo(9.6f, 11.6f)
    lineTo(13.2f, 15.2f)
    lineTo(20.0f, 8.2f)
    moveTo(15.2f, 8.2f); lineTo(20.0f, 8.2f); lineTo(20.0f, 13.0f)
}

private fun Path.personPath(): Path = apply {
    addOval(androidx.compose.ui.geometry.Rect(center = Offset(12f, 8.2f), radius = 3.7f))
    moveTo(4.9f, 20.0f)
    cubicTo(4.9f, 16.4f, 8.1f, 14.4f, 12f, 14.4f)
    cubicTo(15.9f, 14.4f, 19.1f, 16.4f, 19.1f, 20.0f)
}

@Composable
private fun StrokeIcon(modifier: Modifier, tint: Color, pathBuilder: Path.() -> Unit) {
    Canvas(modifier = modifier) {
        val path = Path().apply(pathBuilder)
        val s = size.width / 24f
        scale(s, s, pivot = Offset(0f, 0f)) {
            drawPath(
                path = path,
                color = tint,
                style = Stroke(width = STROKE, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

@Composable
fun HomeIcon(modifier: Modifier, tint: Color) = StrokeIcon(modifier, tint) { homePath() }

@Composable
fun ListIcon(modifier: Modifier, tint: Color) = StrokeIcon(modifier, tint) { listPath() }

@Composable
fun TrendIcon(modifier: Modifier, tint: Color) = StrokeIcon(modifier, tint) { trendPath() }

@Composable
fun PersonIcon(modifier: Modifier, tint: Color) = StrokeIcon(modifier, tint) { personPath() }