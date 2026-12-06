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
import java.time.LocalDateTime

/**
 * Android Quick Settings Tile Service for PROSHIFT.
 * Allows users to check duty status and trigger 1-tap break/shift controls
 * directly from Android's quick settings notification shade.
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
        val repository = ShiftRepository(applicationContext)
        val telemetry = repository.calculateDutyTelemetry(LocalDateTime.now())

        if (telemetry.isOnDuty) {
            tile.state = Tile.STATE_ACTIVE
            tile.label = "PROSHIFT • Nöbet"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.subtitle = telemetry.remainingFormatted
            }
        } else {
            tile.state = Tile.STATE_INACTIVE
            tile.label = "PROSHIFT • İstirahat"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.subtitle = "Serbest Zaman"
            }
        }
        runCatching {
            tile.icon = Icon.createWithResource(applicationContext, R.drawable.ic_notification_proshift)
        }
        tile.updateTile()
    }
}
