package com.bloodpressure.app.model

/** 血压记录，字段对齐 WebView 版 localStorage 结构 */
data class BpRecord(
    val _id: String,
    val createdAt: String,
    val systolic: Int,
    val diastolic: Int,
    val heartRate: Int,
    val measuredAt: String,
    val period: String,
    val takenMed: Boolean,
    val medicineName: String,
    val medicineDose: String,
    val note: String
)

/** 常用药品 */
data class Medicine(
    val _id: String,
    val enabled: Boolean,
    val createdAt: String,
    val name: String,
    val dose: String,
    val unit: String
)

/** 超标判定：高压≥140、低压≥90、心率>100或<60 */
fun BpRecord.isAbnormal(): Boolean =
    systolic >= 140 || diastolic >= 90 || heartRate > 100 || heartRate < 60
