package com.example.data.notification

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.example.MainActivity
import com.example.R
import com.example.data.repository.ShiftRepository
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.localizedNextShiftHoursRemaining
import com.example.ui.i18n.localizedNextShiftTitle
import java.time.LocalDateTime
import java.util.Locale

/**
 * Android Quick Settings Tile Service for PROSHIFT.
 * Displays live duty countdown in active mode, and next shift countdown in rest mode.
 */
class ShiftControlTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTileState()
    }

    override fun onClick() {
        super.onClick()
        val context = applicationContext
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startActivityAndCollapse(pendingIntent)
            } else {
                @Suppress("DEPRECATION")
                startActivityAndCollapse(intent)
            }
        } catch (_: Throwable) {
            // Fallback
        }
        updateTileState()
    }

    private fun updateTileState() {
        val tile = qsTile ?: return
        val context = applicationContext
        val repository = ShiftRepository(context)
        val settings = repository.userSettings.value
        val cfg = context.resources.configuration
        val sysLocale = if (!cfg.locales.isEmpty) cfg.locales[0] else Locale.getDefault()
        val isEnglish = AppLanguage.resolveIsEnglish(settings.appLanguage, sysLocale)

        val telemetry = repository.calculateDutyTelemetry(LocalDateTime.now())

        if (telemetry.isOnDuty) {
            tile.state = Tile.STATE_ACTIVE
            tile.label = if (isEnglish) "PROSHIFT • Duty" else "PROSHIFT • Nöbet"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.subtitle = telemetry.remainingFormatted
            }
        } else {
            tile.state = Tile.STATE_INACTIVE
            tile.label = if (isEnglish) "PROSHIFT • Off" else "PROSHIFT • İstirahat"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val nextTitle = telemetry.localizedNextShiftTitle(isEnglish)
                val remaining = telemetry.localizedNextShiftHoursRemaining(isEnglish)
                tile.subtitle = "$nextTitle ($remaining)"
            }
        }
        runCatching {
            tile.icon = Icon.createWithResource(context, R.drawable.ic_notification_proshift)
        }
        tile.updateTile()
    }
}
