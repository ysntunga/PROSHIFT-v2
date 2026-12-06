package com.example.ui.components

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.repository.ShiftRepository
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.localizedNextShiftDetails
import com.example.ui.i18n.localizedNextShiftTitle
import java.time.LocalDateTime
import java.util.Locale

/**
 * PROSHIFT Home Screen Widget Receiver (AppWidgetProvider).
 * Renders live duty status, next shift time, and remaining duty hours with dark titanium theme.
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
            updateAppWidget(context, appWidgetManager, appWidgetId, repository, telemetry)
        }
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        repository: ShiftRepository,
        telemetry: com.example.data.model.DutyTelemetry
    ) {
        val settings = repository.userSettings.value
        val cfg = context.resources.configuration
        val sysLocale = if (!cfg.locales.isEmpty) cfg.locales[0] else Locale.getDefault()
        val isEnglish = AppLanguage.resolveIsEnglish(settings.appLanguage, sysLocale)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val views = RemoteViews(context.packageName, R.layout.widget_proshift_status).apply {
            val statusText = if (telemetry.isOnDuty) {
                if (isEnglish) "ON DUTY" else "NÖBETTE"
            } else {
                if (isEnglish) "OFF DUTY" else "İSTİRAHATTE"
            }
            setTextViewText(R.id.widget_status_badge, statusText)
            setTextViewText(R.id.widget_main_timer, telemetry.remainingFormatted)
            val nextTitle = telemetry.localizedNextShiftTitle(isEnglish)
            val nextDetails = telemetry.localizedNextShiftDetails(isEnglish)
            setTextViewText(
                R.id.widget_subtitle,
                "$nextTitle • $nextDetails"
            )
            setOnClickPendingIntent(R.id.widget_container, pendingIntent)
        }

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    companion object {
        fun updateWidgets(context: Context) {
            val intent = Intent(context, ShiftGlanceWidget::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                val ids = AppWidgetManager.getInstance(context)
                    .getAppWidgetIds(ComponentName(context, ShiftGlanceWidget::class.java))
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            context.sendBroadcast(intent)
        }
    }
}
