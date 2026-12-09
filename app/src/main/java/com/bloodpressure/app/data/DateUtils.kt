package com.bloodpressure.app.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {

    private fun calOf(date: Date): Calendar = Calendar.getInstance().apply { time = date }

    fun periodLabel(period: String): String = when (period) {
        "morning" -> "早上"
        "noon" -> "中午"
        "evening" -> "傍晚"
        "night" -> "晚上"
        else -> ""
    }

    fun getPeriod(date: Date): String {
        val h = calOf(date).get(Calendar.HOUR_OF_DAY)
        return when (h) {
            in 6..10 -> "morning"
            in 11..13 -> "noon"
            in 17..20 -> "evening"
            else -> "night"
        }
    }

    fun formatTime(date: Date): String {
        val c = calOf(date)
        return String.format(Locale.getDefault(), "%02d:%02d", c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE))
    }

    fun formatDateTime(date: Date): String {
        val c = calOf(date)
        return "${c.get(Calendar.MONTH) + 1}/${c.get(Calendar.DAY_OF_MONTH)} ${formatTime(date)}"
    }

    fun formatDate(date: Date): String {
        val c = calOf(date)
        return "${c.get(Calendar.MONTH) + 1}月${c.get(Calendar.DAY_OF_MONTH)}日"
    }

    fun daysAgo(n: Int): Date {
        val c = Calendar.getInstance()
        c.add(Calendar.DAY_OF_MONTH, -n)
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.time
    }

    fun todayStart(): Date {
        val c = Calendar.getInstance()
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.time
    }

    fun greeting(): String {
        val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (h) {
            in 0..5 -> "夜深了"
            in 6..10 -> "早上好"
            in 11..13 -> "中午好"
            in 14..17 -> "下午好"
            else -> "晚上好"
        }
    }

    fun todayStr(): String {
        val c = Calendar.getInstance()
        val week = "日一二三四五六"[c.get(Calendar.DAY_OF_WEEK) - 1]
        return "${c.get(Calendar.MONTH) + 1}月${c.get(Calendar.DAY_OF_MONTH)}日 星期$week"
    }

    fun parseIso(s: String): Date =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.getDefault()).parse(s) ?: Date()
}
