package com.example.ui.components

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.repository.ShiftRepository
import java.time.LocalDateTime

/**
 * PROSHIFT Home Screen Widget Receiver (AppWidgetProvider).
 * Renders the live duty status, next shift time, and remaining duty hours
 * directly on the user's Android home launcher screen.
 */
class ShiftGlanceWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val repository = ShiftRepository(context.applicationContext)
        val telemetry = repository.calculateDutyTelemetry(LocalDateTime.now())

        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId, telemetry)
        }
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        telemetry: com.example.data.model.DutyTelemetry
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Create RemoteViews using layout
        val views = RemoteViews(context.packageName, android.R.layout.simple_list_item_2).apply {
            setTextViewText(
                android.R.id.text1,
                if (telemetry.isOnDuty) "PROSHIFT • Nöbetde" else "PROSHIFT • İstirahat"
            )
            setTextViewText(
                android.R.id.text2,
                "Kalan: ${telemetry.remainingFormatted} • ${telemetry.nextShiftTitle}"
            )
            setOnClickPendingIntent(android.R.id.text1, pendingIntent)
            setOnClickPendingIntent(android.R.id.text2, pendingIntent)
        }

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}
