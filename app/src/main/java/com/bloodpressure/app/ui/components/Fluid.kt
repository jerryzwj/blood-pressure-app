package com.bloodpressure.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bloodpressure.app.ui.theme.LocalFluidStyle

private val CardShape = RoundedCornerShape(26.dp)
private val TileShape = RoundedCornerShape(20.dp)

/** 页面背景上的流体光晕，铺在内容下方 */
@Composable
fun FluidBackdrop(modifier: Modifier = Modifier) {
    val fluid = LocalFluidStyle.current
    val scheme = MaterialTheme.colorScheme
    Box(modifier.fillMaxSize().background(scheme.background)) {
        Canvas(Modifier.fillMaxSize()) {
            val r1 = size.width * 0.95f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(fluid.glowA, Color.Transparent),
                    center = Offset(size.width * 0.88f, -size.height * 0.02f),
                    radius = r1
                ),
                radius = r1,
                center = Offset(size.width * 0.88f, -size.height * 0.02f)
            )
            val r2 = size.width * 0.8f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(fluid.glowB, Color.Transparent),
                    center = Offset(size.width * 0.02f, size.height * 0.30f),
                    radius = r2
                ),
                radius = r2,
                center = Offset(size.width * 0.02f, size.height * 0.30f)
            )
        }
    }
}

/** 流体云主卡片：微渐变 + 细描边，无投影 */
@Composable
fun BpCard(
    modifier: Modifier = Modifier,
    padding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val fluid = LocalFluidStyle.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Brush.verticalGradient(listOf(fluid.cardTop, fluid.cardBottom)))
            .border(1.dp, fluid.border, CardShape)
            .padding(padding),
        content = content
    )
}

/** 卡片内的小色块（用于条目、次要信息区） */
@Composable
fun BpTile(
    modifier: Modifier = Modifier,
    color: Color,
    shape: RoundedCornerShape = TileShape,
    padding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(color, shape)
            .padding(padding),
        content = content
    )
}

/** 小节标题 */
@Composable
fun BpSectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
        letterSpacing = 0.3.sp
    )
}

/** 页面级标题 */
@Composable
fun BpPageTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier,
        letterSpacing = 0.2.sp
    )
}

/** 胶囊筛选/标签 */
@Composable
fun BpPill(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (selected) scheme.primary else Color.Transparent)
            .then(
                if (selected) Modifier
                else Modifier.border(1.dp, LocalFluidStyle.current.borderStrong, shape)
            )
            .bpPressable { onClick() }
            .padding(horizontal = 15.dp, vertical = 7.dp)
    ) {
        Text(
            text,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) scheme.onPrimary else scheme.onSurfaceVariant
        )
    }
}

/** 胶囊按钮组容器 */
@Composable
fun BpPillRow(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

/** 主操作按钮：实心胶囊，按压缩放 */
@Composable
fun BpPrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    height: Dp = 56.dp,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .bpPressable(enabled = enabled, onClick = onClick)
            .background(if (enabled) scheme.primary else scheme.surfaceVariant, shape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (enabled) scheme.onPrimary else scheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp
        )
    }
}

/** 状态小圆点 */
@Composable
fun BpDot(color: Color, size: Dp = 7.dp) {
    Box(
        Modifier
            .size(size)
            .clip(RoundedCornerShape(50))
            .background(color)
    )
}