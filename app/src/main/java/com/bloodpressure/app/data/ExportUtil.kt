package com.bloodpressure.app.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import com.bloodpressure.app.model.BpRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportUtil {

    fun buildContent(records: List<BpRecord>): String {
        val lines = mutableListOf<String>()
        lines.add("═══════════════════════════════")
        lines.add("       简·血压记录导出")
        lines.add("═══════════════════════════════")
        lines.add("导出时间：${SimpleDateFormat("yyyy-M-d HH:mm", Locale.getDefault()).format(Date())}")
        lines.add("共 ${records.size} 条记录")
        lines.add("")

        val groups = linkedMapOf<String, MutableList<BpRecord>>()
        records.forEach { r ->
            val d = DateUtils.parseIso(r.measuredAt)
            val key = SimpleDateFormat("yyyy-M-d", Locale.getDefault()).format(d)
            groups.getOrPut(key) { mutableListOf() }.add(r)
        }

        groups.toSortedMap().forEach { (date, list) ->
            lines.add("───────────────────────────────")
            lines.add("📅 $date")
            lines.add("───────────────────────────────")
            list.forEach { r ->
                val d = DateUtils.parseIso(r.measuredAt)
                val time = DateUtils.formatTime(d)
                val sysAb = if (r.systolic >= 140) " ⚠️偏高" else ""
                val diaAb = if (r.diastolic >= 90) " ⚠️偏高" else ""
                val hrAb = if (r.heartRate > 100 || r.heartRate < 60) " ⚠️" else ""
                lines.add("  $time  ${r.systolic}/${r.diastolic} mmHg  心率${r.heartRate}次$sysAb$diaAb$hrAb")
                if (r.note.isNotBlank()) lines.add("       备注：${r.note}")
                if (r.takenMed) lines.add("       已服药：${r.medicineName} ${r.medicineDose}")
            }
            lines.add("")
        }

        lines.add("═══════════════════════════════")
        lines.add("高压正常：<140 mmHg")
        lines.add("低压正常：<90 mmHg")
        lines.add("心率正常：60-100 次/分")
        lines.add("═══════════════════════════════")
        return lines.joinToString("\n")
    }

    /** 导出到公共 Download 目录，返回文件名（成功）或 null（失败） */
    fun exportToDownloads(context: Context, records: List<BpRecord>): String? {
        return try {
            val content = buildContent(records)
            val date = SimpleDateFormat("yyyy-M-d", Locale.getDefault()).format(Date())
            val fileName = "简·血压记录_$date.txt"
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "text/plain")
            }
            val uri: Uri? = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            uri ?: return null
            resolver.openOutputStream(uri)?.use { it.write(content.toByteArray(Charsets.UTF_8)) }
            fileName
        } catch (e: Exception) {
            null
        }
    }
}
