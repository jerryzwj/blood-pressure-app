package com.bloodpressure.app.ui

import androidx.compose.foundation.background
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bloodpressure.app.data.DateUtils
import com.bloodpressure.app.data.Store
import com.bloodpressure.app.model.BpRecord
import com.bloodpressure.app.ui.components.BpCard
import com.bloodpressure.app.ui.components.BpPageTitle
import com.bloodpressure.app.ui.components.BpPill
import com.bloodpressure.app.ui.components.BpPillRow
import com.bloodpressure.app.ui.components.LineChart
import com.bloodpressure.app.ui.components.RefLine
import com.bloodpressure.app.ui.theme.RedAlert

@Composable
fun StatsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    var records by remember { mutableStateOf<List<BpRecord>>(emptyList()) }
    var range by remember { mutableStateOf(7) }

    LaunchedEffect(Unit) { records = Store.fetchRecords(context) }

    val filtered = records
        .filter { DateUtils.parseIso(it.measuredAt).time >= DateUtils.daysAgo(range).time }
        .sortedBy { DateUtils.parseIso(it.measuredAt).time }

    val sys = filtered.map { it.systolic.toFloat() }
    val dia = filtered.map { it.diastolic.toFloat() }
    val hr = filtered.map { it.heartRate.toFloat() }

    val ranges = listOf(7 to "7天", 30 to "30天", 90 to "90天")

    val avgSys = if (filtered.isEmpty()) null else filtered.map { it.systolic }.average().toInt()
    val avgDia = if (filtered.isEmpty()) null else filtered.map { it.diastolic }.average().toInt()
    val avgHr = if (filtered.isEmpty()) null else filtered.map { it.heartRate }.average().toInt()
    val abnormalCount = filtered.count { isAbnormalRecord(it) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(bottom = 24.dp)
    ) {
        BpPageTitle("血压趋势", Modifier.padding(top = 12.dp, bottom = 12.dp))

        BpPillRow(modifier = Modifier.padding(bottom = 12.dp)) {
            ranges.forEach { (val_, label) ->
                BpPill(label, range == val_) { range = val_ }
            }
        }

        BpCard {
            Text("收缩压 / 舒张压", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = scheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            LineChart(
                series = sys,
                lineColor = RedAlert,
                yMin = 50f,
                yMax = 200f,
                refLines = listOf(
                    RefLine(140f, Color(0xFFF8ADB0)),
                    RefLine(90f, Color(0xFFF6C99A))
                ),
                secondSeries = dia,
                secondColor = Color(0xFF3B82F6),
                abnormal = { it >= 140f }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(top = 10.dp)) {
                Legend(RedAlert, "高压")
                Legend(Color(0xFF3B82F6), "低压")
                Legend(Color(0xFFF8ADB0), "140 线")
                Legend(Color(0xFFF6C99A), "90 线")
            }
        }

        Spacer(Modifier.height(14.dp))

        BpCard {
            Text("心率", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = scheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            LineChart(
                series = hr,
                lineColor = scheme.primary,
                yMin = 40f,
                yMax = 140f,
                refLines = listOf(
                    RefLine(100f, Color(0xFFF8ADB0)),
                    RefLine(60f, Color(0xFFA9CBF7))
                ),
                abnormal = { it > 100f || it < 60f }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(top = 10.dp)) {
                Legend(scheme.primary, "心率")
                Legend(Color(0xFFF8ADB0), "100 上限")
                Legend(Color(0xFFA9CBF7), "60 下限")
            }
        }

        Spacer(Modifier.height(14.dp))

        BpCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("统计摘要", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = scheme.onSurfaceVariant)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (abnormalCount > 0) scheme.error.copy(alpha = 0.10f) else scheme.primaryContainer,
                            RoundedCornerShape(50)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        "超标 $abnormalCount / ${filtered.size}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (abnormalCount > 0) scheme.error else scheme.onPrimaryContainer
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatItem(avgSys?.toString() ?: "--", "平均高压", Modifier.weight(1f))
                StatItem(avgDia?.toString() ?: "--", "平均低压", Modifier.weight(1f))
                StatItem(avgHr?.toString() ?: "--", "平均心率", Modifier.weight(1f))
            }
        }
    }
}

private fun isAbnormalRecord(r: BpRecord): Boolean =
    r.systolic >= 140 || r.diastolic >= 90 || r.heartRate > 100 || r.heartRate < 60

@Composable
private fun Legend(color: Color, label: String) {
    val scheme = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(12.dp).height(3.dp).clip(RoundedCornerShape(50)).background(color))
        Text(label, fontSize = 11.sp, color = scheme.onSurfaceVariant, modifier = Modifier.padding(start = 5.dp))
    }
}

@Composable
private fun StatItem(value: String, label: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = scheme.onSurface)
        Text(label, fontSize = 11.sp, color = scheme.onSurfaceVariant, modifier = Modifier.padding(top = 3.dp))
    }
}