package com.bloodpressure.app.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bloodpressure.app.BPWidgetProvider
import com.bloodpressure.app.data.DateUtils
import com.bloodpressure.app.data.Store
import com.bloodpressure.app.data.WdConfig
import com.bloodpressure.app.data.WebdavClient
import com.bloodpressure.app.model.BpRecord
import com.bloodpressure.app.model.Medicine
import com.bloodpressure.app.ui.components.BpCard
import com.bloodpressure.app.ui.components.BpDot
import com.bloodpressure.app.ui.components.BpPrimaryButton
import com.bloodpressure.app.ui.components.ConfirmDialog
import com.bloodpressure.app.ui.components.RecordSheet
import com.bloodpressure.app.ui.components.bpPressable
import com.bloodpressure.app.ui.theme.LocalFluidStyle
import com.bloodpressure.app.ui.theme.RedAlert
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun HomeScreen(modifier: Modifier = Modifier, openRecord: Boolean = false, onRecordClose: () -> Unit = {}) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    var records by remember { mutableStateOf<List<BpRecord>>(emptyList()) }
    var meds by remember { mutableStateOf<List<Medicine>>(emptyList()) }
    var medTaken by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    var showRecord by remember { mutableStateOf(false) }
    var pendingCancelMed by remember { mutableStateOf<Medicine?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(openRecord) {
        if (openRecord) showRecord = true
    }

    fun loadData() {
        records = Store.fetchRecords(context)
        meds = Store.fetchMedicines(context)
        medTaken = Store.getMedTaken(context)
    }

    fun autoBackup() {
        val cfg = Store.getWebdavConfig(context)
        if (cfg["url"].isNullOrBlank()) return
        scope.launch(Dispatchers.IO) {
            delay(3000)
            try {
                val t = WebdavClient.backup(
                    WdConfig(cfg["url"]!!, cfg["username"] ?: "", cfg["password"] ?: ""),
                    Store.fetchRecords(context),
                    Store.fetchMedicines(context)
                )
                Store.saveLastBackupTime(context, t)
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "已自动备份到云端", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "自动备份失败", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LaunchedEffect(Unit) { loadData() }

    val lastRec = records.firstOrNull()
    val todayCount = records.count { DateUtils.parseIso(it.measuredAt).time >= DateUtils.todayStart().time }
    val weekRecords = records.filter { DateUtils.parseIso(it.measuredAt).time >= DateUtils.daysAgo(7).time }
    val weekAvgSys = if (weekRecords.isEmpty()) null else weekRecords.map { it.systolic }.average().toInt()
    val weekAvgDia = if (weekRecords.isEmpty()) null else weekRecords.map { it.diastolic }.average().toInt()
    val medDone = meds.isNotEmpty() && meds.all { medTaken[it._id] == true }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(DateUtils.greeting(), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = scheme.onSurface)
                Text(DateUtils.todayStr(), fontSize = 13.sp, color = scheme.onSurfaceVariant, modifier = Modifier.padding(top = 3.dp))
            }
            if (meds.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (medDone) scheme.primaryContainer else scheme.surfaceVariant, RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BpDot(if (medDone) scheme.primary else RedAlert)
                    Text(
                        if (medDone) "已服药" else "待服药",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (medDone) scheme.onPrimaryContainer else scheme.onSurfaceVariant
                    )
                }
            }
        }

        BpCard(padding = 0.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatColumn(
                    Modifier.weight(1f),
                    lastRec?.systolic?.toString() ?: "--",
                    lastRec?.systolic != null && lastRec.systolic >= 140,
                    "高压"
                )
                VerticalDivider()
                StatColumn(
                    Modifier.weight(1f),
                    lastRec?.diastolic?.toString() ?: "--",
                    lastRec?.diastolic != null && lastRec.diastolic >= 90,
                    "低压"
                )
                VerticalDivider()
                StatColumn(
                    Modifier.weight(1f),
                    lastRec?.heartRate?.toString() ?: "--",
                    lastRec != null && (lastRec.heartRate > 100 || lastRec.heartRate < 60),
                    "心率"
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        BpCard {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("今日已记录", fontSize = 12.sp, color = scheme.onSurfaceVariant)
                    Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 4.dp)) {
                        Text("$todayCount", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = scheme.onSurface)
                        Text(" 次", fontSize = 12.sp, color = scheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 4.dp))
                    }
                }
                Box(Modifier.width(1.dp).height(40.dp).background(scheme.outlineVariant))
                Column(Modifier.weight(1f).padding(start = 18.dp)) {
                    Text("本周平均", fontSize = 12.sp, color = scheme.onSurfaceVariant)
                    Text(
                        if (weekAvgSys != null && weekAvgDia != null) "$weekAvgSys/$weekAvgDia" else "--",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (weekAvgSys != null && (weekAvgSys >= 140 || weekAvgDia!! >= 90)) RedAlert else scheme.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        BpCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("今日服药", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)
                Text(
                    if (meds.isEmpty()) "未设置" else if (medDone) "全部完成" else "点击打卡",
                    fontSize = 12.sp,
                    color = if (medDone) scheme.primary else scheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(12.dp))
            if (meds.isEmpty()) {
                Text("还没添加药品，去「我的」添加", fontSize = 13.sp, color = scheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
            } else {
                meds.forEach { med ->
                    MedRow(
                        name = med.name,
                        dose = "${med.dose}${med.unit}",
                        checked = medTaken[med._id] == true,
                        onToggle = {
                            if (medTaken[med._id] == true) {
                                pendingCancelMed = med
                            } else {
                                val next = medTaken.toMutableMap()
                                next[med._id] = true
                                medTaken = next
                                Store.saveMedTaken(context, next)
                                BPWidgetProvider.refresh(context)
                            }
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        BpPrimaryButton(text = "＋ 记录血压", height = 58.dp) { showRecord = true }

        Spacer(Modifier.height(28.dp))
    }

    if (showRecord) {
        RecordSheet(
            onClose = { showRecord = false; onRecordClose() },
            onSaved = { showRecord = false; loadData(); BPWidgetProvider.refresh(context); autoBackup(); onRecordClose() }
        )
    }

    pendingCancelMed?.let { med ->
        ConfirmDialog(
            title = "取消今日服药打卡？",
            message = "将「${med.name}」标记为未服药",
            confirmText = "取消打卡",
            onConfirm = {
                val next = medTaken.toMutableMap()
                next[med._id] = false
                medTaken = next
                Store.saveMedTaken(context, next)
                BPWidgetProvider.refresh(context)
                pendingCancelMed = null
            },
            onDismiss = { pendingCancelMed = null }
        )
    }
}

@Composable
private fun VerticalDivider() {
    val fluid = LocalFluidStyle.current
    Box(Modifier.width(1.dp).height(38.dp).background(fluid.borderStrong))
}

@Composable
private fun StatColumn(modifier: Modifier, value: String, abnormal: Boolean, label: String) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = if (abnormal) RedAlert else scheme.onSurface,
            letterSpacing = (-0.5).sp
        )
        Text(label, fontSize = 12.sp, color = scheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun MedRow(name: String, dose: String, checked: Boolean, onToggle: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .bpPressable { onToggle() }
            .background(if (checked) scheme.primaryContainer else scheme.surfaceVariant, shape)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = if (checked) scheme.onPrimaryContainer else scheme.onSurface
            )
            Text(
                dose,
                fontSize = 12.sp,
                color = if (checked) scheme.onPrimaryContainer.copy(alpha = 0.75f) else scheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(50))
                .background(if (checked) scheme.primary else Color.Transparent)
                .then(
                    if (checked) Modifier
                    else Modifier.border(1.5.dp, LocalFluidStyle.current.borderStrong, RoundedCornerShape(50))
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) Text("✓", color = scheme.onPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
    }
}