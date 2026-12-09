package com.bloodpressure.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.bloodpressure.app.data.UpdateInfo
import com.bloodpressure.app.ui.theme.LocalFluidStyle

@Composable
fun UpdateDialog(
    info: UpdateInfo,
    onDismiss: () -> Unit,
    onDownload: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val fluid = LocalFluidStyle.current
    val shape = RoundedCornerShape(26.dp)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Brush.verticalGradient(listOf(fluid.cardTop, fluid.cardBottom)))
                .border(1.dp, fluid.border, shape)
                .padding(horizontal = 20.dp, vertical = 22.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(scheme.primaryContainer, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("新版本", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = scheme.onPrimaryContainer)
                }
                Text(
                    "v${info.version}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text("发现新版本可用", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = scheme.onSurface)
            Spacer(Modifier.height(14.dp))
            Text("更新内容", fontSize = 12.sp, color = scheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Text(
                info.changelog,
                fontSize = 14.sp,
                color = scheme.onSurface,
                lineHeight = 22.sp,
                modifier = Modifier
                    .heightIn(max = 200.dp)
                    .verticalScroll(rememberScrollState())
            )
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(50))
                        .background(scheme.surfaceVariant, RoundedCornerShape(50))
                        .bpPressable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("稍后再说", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = scheme.onSurfaceVariant)
                }
                Box(
                    modifier = Modifier
                        .weight(1.3f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(50))
                        .background(scheme.primary, RoundedCornerShape(50))
                        .bpPressable { onDownload(info.url) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("立即更新", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = scheme.onPrimary)
                }
            }
        }
    }
}