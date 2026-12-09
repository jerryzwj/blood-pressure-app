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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bloodpressure.app.data.DateUtils
import com.bloodpressure.app.data.ExportUtil
import com.bloodpressure.app.data.Store
import com.bloodpressure.app.model.BpRecord
import com.bloodpressure.app.ui.components.BpPageTitle
import com.bloodpressure.app.ui.components.BpPill
import com.bloodpressure.app.ui.components.BpPillRow
import com.bloodpressure.app.ui.components.ConfirmDialog
import com.bloodpressure.app.ui.components.bpPressable
import com.bloodpressure.app.ui.theme.LocalFluidStyle
import com.bloodpressure.app.ui.theme.RedAlert

@Composable
fun HistoryScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    var records by remember { mutableStateOf<List<BpRecord>>(emptyList()) }
    var range by remember { mutableStateOf(30) }
    var pendingDeleteId by remember { mutableStateOf("") }

    fun loadData() {
        records = Store.fetchRecords(context)
    }

    LaunchedEffect(Unit) { loadData() }

    val filtered = records.filter {
        range == 9999 || DateUtils.parseIso(it.measuredAt).time >= DateUtils.daysAgo(range).time
    }

    val groups = linkedMapOf<String, MutableList<BpRecord>>()
    filtered.forEach { r ->
        val d = DateUtils.parseIso(r.measuredAt)
        val key = java.text.SimpleDateFormat("yyyy-M-d", java.util.Locale.getDefault()).format(d)
        groups.getOrPut(key) { mutableListOf() }.add(r)
    }

    val ranges = listOf(7 to "近7天", 30 to "近30天", 90 to "近90天", 9999 to "全部")

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BpPageTitle("历史记录")
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(scheme.primaryContainer, RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 7.dp)
                    .bpPressable {
                        val sorted = filtered.sortedBy { DateUtils.parseIso(it.measuredAt).time }
                        val name = ExportUtil.exportToDownloads(context, sorted)
                        Toast.makeText(context, if (name != null) "已保存到 Download 目录：$name" else "导出失败", Toast.LENGTH_LONG).show()
                    }
            ) {
                Text("导出", fontSize = 13.sp, color = scheme.onPrimaryContainer, fontWeight = FontWeight.SemiBold)
            }
        }

        BpPillRow(modifier = Modifier.padding(bottom = 12.dp)) {
            ranges.forEach { (val_, label) ->
                BpPill(label, range == val_) { range = val_ }
            }
        }

        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("还没有记录", color = scheme.onSurfaceVariant, fontSize = 15.sp)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                groups.forEach { (date, list) ->
                    item {
                        val d = DateUtils.parseIso(list.first().measuredAt)
                        Text(
                            DateUtils.formatDate(d),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = scheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                        )
                    }
                    items(list) { rec ->
                        RecordCard(rec, onDelete = { pendingDeleteId = rec._id })
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    if (pendingDeleteId.isNotEmpty()) {
        ConfirmDialog(
            title = "删除这条记录？",
            message = "删除后无法恢复",
            confirmText = "删除",
            onConfirm = {
                Store.deleteRecord(context, pendingDeleteId)
                pendingDeleteId = ""
                loadData()
            },
            onDismiss = { pendingDeleteId = "" }
        )
    }
}

@Composable
private fun RecordCard(rec: BpRecord, onDelete: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val fluid = LocalFluidStyle.current
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.verticalGradient(listOf(fluid.cardTop, fluid.cardBottom)))
            .border(1.dp, fluid.border, shape)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    rec.systolic.toString(),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (rec.systolic >= 140) RedAlert else scheme.onSurface
                )
                Text(" / ", color = scheme.onSurfaceVariant.copy(alpha = 0.5f), fontSize = 14.sp)
                Text(
                    rec.diastolic.toString(),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (rec.diastolic >= 90) RedAlert else scheme.onSurface
                )
                Text(" mmHg", fontSize = 10.sp, color = scheme.onSurfaceVariant, modifier = Modifier.padding(start = 4.dp))
            }
            Text(
                "心率 ${rec.heartRate} · ${DateUtils.periodLabel(rec.period)}",
                fontSize = 12.sp,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
            if (rec.note.isNotBlank()) {
                Text("💬 ${rec.note}", fontSize = 12.sp, color = scheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(DateUtils.formatTime(DateUtils.parseIso(rec.measuredAt)), fontSize = 12.sp, color = scheme.onSurfaceVariant)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(scheme.error.copy(alpha = 0.10f), RoundedCornerShape(50))
                    .bpPressable { onDelete() }
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text("删除", fontSize = 12.sp, color = scheme.error, fontWeight = FontWeight.Medium)
            }
        }
    }
}