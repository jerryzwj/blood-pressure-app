package com.bloodpressure.app.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bloodpressure.app.ui.components.bpPressable
import com.bloodpressure.app.ui.theme.LocalFluidStyle

private data class Tab(
    val label: String,
    val icon: @Composable (Modifier, Color) -> Unit
)

private val tabs = listOf(
    Tab("首页", { mod, tint -> HomeIcon(mod, tint) }),
    Tab("记录", { mod, tint -> ListIcon(mod, tint) }),
    Tab("趋势", { mod, tint -> TrendIcon(mod, tint) }),
    Tab("我的", { mod, tint -> PersonIcon(mod, tint) })
)

@Composable
fun BpBottomBar(currentTab: Int, onTabChange: (Int) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val fluid = LocalFluidStyle.current
    val barShape = RoundedCornerShape(30.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = 4.dp, bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(barShape)
                .background(
                    Brush.verticalGradient(
                        listOf(fluid.cardTop.copy(alpha = 0.97f), fluid.cardBottom.copy(alpha = 0.97f))
                    )
                )
                .border(1.dp, fluid.border, barShape),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, tab ->
                val selected = currentTab == index
                val pillShape = RoundedCornerShape(50)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                        .bpPressable { onTabChange(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .clip(pillShape)
                            .background(if (selected) scheme.primary else Color.Transparent, pillShape)
                            .padding(horizontal = 15.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        tab.icon(
                            Modifier.size(20.dp),
                            if (selected) scheme.onPrimary else scheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            tab.label,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) scheme.onPrimary else scheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}