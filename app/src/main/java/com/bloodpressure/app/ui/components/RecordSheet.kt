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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.bloodpressure.app.data.DateUtils
import com.bloodpressure.app.data.Store
import com.bloodpressure.app.model.BpRecord
import com.bloodpressure.app.ui.theme.LocalFluidStyle
import com.bloodpressure.app.ui.theme.RedAlert
import java.util.Date

@Composable
fun RecordSheet(onClose: () -> Unit, onSaved: () -> Unit) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val fluid = LocalFluidStyle.current
    var systolic by remember { mutableStateOf("") }
    var diastolic by remember { mutableStateOf("") }
    var heartRate by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    val shape = RoundedCornerShape(26.dp)

    fun save() {
        val sys = systolic.toIntOrNull()
        val dia = diastolic.toIntOrNull()
        val hr = heartRate.toIntOrNull()
        if (sys == null || dia == null || hr == null) {
            error = "请填写高压、低压和心率"
            return
        }
        if (sys < 60 || sys > 250) {
            error = "高压数值异常，请检查"
            return
        }
        val now = Date()
        val record = BpRecord(
            _id = Store.genId(),
            createdAt = Store.nowIso(),
            systolic = sys,
            diastolic = dia,
            heartRate = hr,
            measuredAt = Store.nowIso(),
            period = DateUtils.getPeriod(now),
            takenMed = false,
            medicineName = "",
            medicineDose = "",
            note = note.trim()
        )
        Store.addRecord(context, record)
        onSaved()
    }

    Dialog(onDismissRequest = onClose) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Brush.verticalGradient(listOf(fluid.cardTop, fluid.cardBottom)))
                .border(1.dp, fluid.border, shape)
                .padding(horizontal = 20.dp, vertical = 22.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("记录血压", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = scheme.onSurface)
            Text("填写本次测量结果", fontSize = 12.sp, color = scheme.onSurfaceVariant, modifier = Modifier.padding(top = 3.dp))
            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NumberTile(Modifier.weight(1f), systolic, "高压", systolic.toIntOrNull()?.let { it >= 140 }) { systolic = it }
                NumberTile(Modifier.weight(1f), diastolic, "低压", diastolic.toIntOrNull()?.let { it >= 90 }) { diastolic = it }
                NumberTile(Modifier.weight(1f), heartRate, "心率", heartRate.toIntOrNull()?.let { it > 100 || it < 60 }) { heartRate = it }
            }

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                placeholder = { Text("备注（可选）如头晕、运动后", fontSize = 13.sp, color = scheme.onSurfaceVariant.copy(alpha = 0.7f)) },
                textStyle = TextStyle(fontSize = 13.sp, color = scheme.onSurface),
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = scheme.primary,
                    unfocusedBorderColor = scheme.outline.copy(alpha = 0.45f),
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                )
            )

            if (error.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(error, color = RedAlert, fontSize = 12.sp)
            }

            Spacer(Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(50))
                        .background(scheme.surfaceVariant, RoundedCornerShape(50))
                        .bpPressable { onClose() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("取消", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = scheme.onSurfaceVariant)
                }
                Box(
                    modifier = Modifier
                        .weight(1.4f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(50))
                        .background(scheme.primary, RoundedCornerShape(50))
                        .bpPressable { save() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("保存记录", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = scheme.onPrimary)
                }
            }
        }
    }
}

@Composable
private fun NumberTile(
    modifier: Modifier,
    value: String,
    label: String,
    abnormal: Boolean?,
    onChange: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val fluid = LocalFluidStyle.current
    val shape = RoundedCornerShape(20.dp)
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(shape)
                .background(scheme.surfaceVariant, shape)
                .border(1.dp, fluid.border, shape),
            contentAlignment = Alignment.Center
        ) {
            BasicTextField(
                value = value,
                onValueChange = { v -> onChange(v.filter { it.isDigit() }.take(3)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = TextStyle(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = if (abnormal == true) RedAlert else scheme.onSurface
                ),
                cursorBrush = SolidColor(scheme.primary),
                modifier = Modifier.fillMaxWidth()
            )
            if (value.isEmpty()) {
                Text("--", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = scheme.onSurfaceVariant.copy(alpha = 0.4f))
            }
        }
        Text(label, fontSize = 12.sp, color = scheme.onSurfaceVariant, modifier = Modifier.padding(top = 5.dp))
    }
}