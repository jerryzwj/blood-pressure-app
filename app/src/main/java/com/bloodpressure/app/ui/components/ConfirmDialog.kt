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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.bloodpressure.app.ui.theme.LocalFluidStyle

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String = "取消",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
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
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = scheme.onSurface)
            Spacer(Modifier.height(8.dp))
            Text(message, fontSize = 13.sp, color = scheme.onSurfaceVariant, lineHeight = 19.sp)
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(scheme.surfaceVariant, RoundedCornerShape(50))
                        .bpPressable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(dismissText, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = scheme.onSurfaceVariant)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(scheme.error, RoundedCornerShape(50))
                        .bpPressable { onConfirm() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(confirmText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = scheme.onError)
                }
            }
        }
    }
}