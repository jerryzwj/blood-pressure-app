package com.bloodpressure.app.data

import android.content.Context
import com.bloodpressure.app.model.BpRecord
import com.bloodpressure.app.model.Medicine
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object Store {
    private const val PREFS = "bp_prefs"
    private const val RECORDS_KEY = "bp_records"
    private const val MEDS_KEY = "bp_medicines"

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // ===== 血压记录 =====

    fun addRecord(ctx: Context, record: BpRecord) {
        val records = fetchRecords(ctx).toMutableList()
        records.add(0, record)
        saveRecords(ctx, records)
    }

    fun fetchRecords(ctx: Context): List<BpRecord> {
        val raw = prefs(ctx).getString(RECORDS_KEY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                BpRecord(
                    _id = o.getString("_id"),
                    createdAt = o.optString("createdAt"),
                    systolic = o.getInt("systolic"),
                    diastolic = o.getInt("diastolic"),
                    heartRate = o.getInt("heartRate"),
                    measuredAt = o.getString("measuredAt"),
                    period = o.optString("period"),
                    takenMed = o.optBoolean("takenMed", false),
                    medicineName = o.optString("medicineName", ""),
                    medicineDose = o.optString("medicineDose", ""),
                    note = o.optString("note", "")
                )
            }.sortedByDescending { it.measuredAt }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun deleteRecord(ctx: Context, id: String) {
        val records = fetchRecords(ctx).filterNot { it._id == id }
        saveRecords(ctx, records)
    }

    fun replaceRecords(ctx: Context, records: List<BpRecord>) {
        saveRecords(ctx, records)
    }

    fun parseRecords(arr: JSONArray?): List<BpRecord> {
        arr ?: return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            BpRecord(
                _id = o.getString("_id"),
                createdAt = o.optString("createdAt"),
                systolic = o.getInt("systolic"),
                diastolic = o.getInt("diastolic"),
                heartRate = o.getInt("heartRate"),
                measuredAt = o.getString("measuredAt"),
                period = o.optString("period"),
                takenMed = o.optBoolean("takenMed", false),
                medicineName = o.optString("medicineName", ""),
                medicineDose = o.optString("medicineDose", ""),
                note = o.optString("note", "")
            )
        }
    }

    fun parseMedicines(arr: JSONArray?): List<Medicine> {
        arr ?: return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Medicine(
                _id = o.getString("_id"),
                enabled = o.optBoolean("enabled", true),
                createdAt = o.optString("createdAt"),
                name = o.getString("name"),
                dose = o.optString("dose", ""),
                unit = o.optString("unit", "片")
            )
        }
    }

    private fun saveRecords(ctx: Context, records: List<BpRecord>) {        val arr = JSONArray()
        records.forEach { r ->
            arr.put(JSONObject().apply {
                put("_id", r._id)
                put("createdAt", r.createdAt)
                put("systolic", r.systolic)
                put("diastolic", r.diastolic)
                put("heartRate", r.heartRate)
                put("measuredAt", r.measuredAt)
                put("period", r.period)
                put("takenMed", r.takenMed)
                put("medicineName", r.medicineName)
                put("medicineDose", r.medicineDose)
                put("note", r.note)
            })
        }
        prefs(ctx).edit().putString(RECORDS_KEY, arr.toString()).apply()
    }

    // ===== 药品 =====

    fun fetchMedicines(ctx: Context): List<Medicine> {
        val raw = prefs(ctx).getString(MEDS_KEY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Medicine(
                    _id = o.getString("_id"),
                    enabled = o.optBoolean("enabled", true),
                    createdAt = o.optString("createdAt"),
                    name = o.getString("name"),
                    dose = o.optString("dose", ""),
                    unit = o.optString("unit", "片")
                )
            }.filter { it.enabled }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun addMedicine(ctx: Context, medicine: Medicine) {
        val raw = prefs(ctx).getString(MEDS_KEY, null)
        val arr = if (raw != null) JSONArray(raw) else JSONArray()
        arr.put(JSONObject().apply {
            put("_id", medicine._id)
            put("enabled", medicine.enabled)
            put("createdAt", medicine.createdAt)
            put("name", medicine.name)
            put("dose", medicine.dose)
            put("unit", medicine.unit)
        })
        prefs(ctx).edit().putString(MEDS_KEY, arr.toString()).apply()
    }

    fun deleteMedicine(ctx: Context, id: String) {
        val raw = prefs(ctx).getString(MEDS_KEY, null) ?: return
        val arr = JSONArray(raw)
        val out = JSONArray()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            if (o.getString("_id") == id) {
                o.put("enabled", false)
            }
            out.put(o)
        }
        prefs(ctx).edit().putString(MEDS_KEY, out.toString()).apply()
    }

    fun replaceMedicines(ctx: Context, medicines: List<Medicine>) {
        val arr = JSONArray()
        medicines.forEach { m ->
            arr.put(JSONObject().apply {
                put("_id", m._id); put("enabled", m.enabled); put("createdAt", m.createdAt)
                put("name", m.name); put("dose", m.dose); put("unit", m.unit)
            })
        }
        prefs(ctx).edit().putString(MEDS_KEY, arr.toString()).apply()
    }

    // ===== 当日服药打卡 =====

    fun medTakenKey(): String {
        val sdf = SimpleDateFormat("yyyy-M-d", Locale.getDefault())
        return "med_checkin_" + sdf.format(Date())
    }

    fun getMedTaken(ctx: Context): Map<String, Boolean> {
        val raw = prefs(ctx).getString(medTakenKey(), null) ?: return emptyMap()
        return try {
            val o = JSONObject(raw)
            val map = mutableMapOf<String, Boolean>()
            val keys = o.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                map[k] = o.optBoolean(k, false)
            }
            map
        } catch (e: Exception) {
            emptyMap()
        }
    }

    fun saveMedTaken(ctx: Context, taken: Map<String, Boolean>) {
        val o = JSONObject()
        taken.forEach { (k, v) -> o.put(k, v) }
        prefs(ctx).edit().putString(medTakenKey(), o.toString()).apply()
    }

    // ===== WebDAV 配置 =====

    fun saveWebdavConfig(ctx: Context, url: String, username: String, password: String) {
        val o = JSONObject().apply {
            put("url", url)
            put("username", username)
            put("password", password)
        }
        prefs(ctx).edit().putString("webdav_config", o.toString()).apply()
    }

    fun getWebdavConfig(ctx: Context): Map<String, String> {
        val raw = prefs(ctx).getString("webdav_config", null) ?: return emptyMap()
        return try {
            val o = JSONObject(raw)
            mapOf(
                "url" to o.optString("url", ""),
                "username" to o.optString("username", ""),
                "password" to o.optString("password", "")
            )
        } catch (e: Exception) {
            emptyMap()
        }
    }

    fun saveLastBackupTime(ctx: Context, time: String) {
        prefs(ctx).edit().putString("last_backup_time", time).apply()
    }

    fun getLastBackupTime(ctx: Context): String = prefs(ctx).getString("last_backup_time", "") ?: ""

    // ===== 工具 =====

    fun genId(): String {        return UUID.randomUUID().toString().replace("-", "").take(12)
    }

    fun nowIso(): String = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.getDefault()).format(Date())
}
