package org.kde.kdeconnect.continuity

import android.app.PendingIntent
import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.core.service.quicksettings.PendingIntentActivityWrapper
import androidx.core.service.quicksettings.TileServiceCompat
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.ui.MainActivity

class ConnectedDevicesTile : TileService() {

    private val callbackKey = "ConnectedDevicesTile"

    private fun refreshTile() {
        val count = KdeConnect.getInstance().devices.values.count {
            it.isPaired && it.isReachable
        }

        qsTile?.apply {
            label = "Connected Devices"
            subtitle = if (count == 0) {
                "No connected devices"
            } else {
                "$count connected"
            }

            state = if (count > 0) {
                Tile.STATE_ACTIVE
            } else {
                Tile.STATE_INACTIVE
            }

            updateTile()
        }
    }

    override fun onStartListening() {
        super.onStartListening()

        KdeConnect.getInstance().addDeviceListChangedCallback(
            callbackKey
        ) {
            mainExecutor.execute { refreshTile() }
        }

        refreshTile()
    }

    override fun onStopListening() {
        KdeConnect.getInstance()
            .removeDeviceListChangedCallback(callbackKey)

        super.onStopListening()
    }

    override fun onDestroy() {
        KdeConnect.getInstance()
            .removeDeviceListChangedCallback(callbackKey)

        super.onDestroy()
    }

    override fun onClick() {
        super.onClick()

        unlockAndRun {
            TileServiceCompat.startActivityAndCollapse(
                this,
                PendingIntentActivityWrapper(
                    this,
                    0,
                    Intent(this, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    },
                    PendingIntent.FLAG_ONE_SHOT,
                    true
                )
            )
        }
    }
}
