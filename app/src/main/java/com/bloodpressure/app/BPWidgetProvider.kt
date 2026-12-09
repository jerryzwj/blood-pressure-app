package com.bloodpressure.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.bloodpressure.app.data.DateUtils
import com.bloodpressure.app.data.Store

class BPWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val records = Store.fetchRecords(context)
        val last = records.firstOrNull()
        val meds = Store.fetchMedicines(context)
        val medTaken = Store.getMedTaken(context)

        for (widgetId in ids) {
            val views = RemoteViews(context.packageName, R.layout.bp_widget)

            if (last != null) {
                views.setTextViewText(R.id.widget_systolic, last.systolic.toString())
                views.setTextViewText(R.id.widget_diastolic, last.diastolic.toString())
                views.setTextViewText(R.id.widget_heart, "心率 ${last.heartRate}")
                views.setTextViewText(R.id.widget_time, DateUtils.formatDateTime(DateUtils.parseIso(last.measuredAt)))

                val abnormal = last.systolic >= 140 || last.diastolic >= 90
                val color = if (abnormal) context.getColor(R.color.widget_danger) else context.getColor(R.color.widget_text)
                views.setTextColor(R.id.widget_systolic, color)
                views.setTextColor(R.id.widget_diastolic, color)
            }

            if (meds.isEmpty()) {
                views.setViewVisibility(R.id.widget_med, View.GONE)
            } else {
                views.setViewVisibility(R.id.widget_med, View.VISIBLE)
                val done = meds.all { medTaken[it._id] == true }
                if (done) {
                    views.setTextViewText(R.id.widget_med, "今日已服药")
                    views.setTextColor(R.id.widget_med, context.getColor(R.color.widget_accent))
                } else {
                    views.setTextViewText(R.id.widget_med, "今日未服药")
                    views.setTextColor(R.id.widget_med, context.getColor(R.color.widget_danger))
                }
            }

            val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            val pi = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_layout, pi)

            manager.updateAppWidget(widgetId, views)
        }
    }

    companion object {
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, BPWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            BPWidgetProvider().onUpdate(context, manager, ids)
        }
    }
}
