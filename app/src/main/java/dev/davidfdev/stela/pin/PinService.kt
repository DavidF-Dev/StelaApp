package dev.davidfdev.stela.pin

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import dev.davidfdev.stela.StelaApp
import dev.davidfdev.stela.notifications.AndroidNotificationController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/// Foreground service that keeps the process alive while there is something to keep
/// alive. It hosts the foreground notification (quick-add, or a minimal "running"
/// line) and re-asserts pinned notes on start (covering reboot and process restart).
class PinService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val container = (applicationContext as StelaApp).container
        // Enter foreground at once to meet the start deadline; swapped below if quick-add is off.
        val inForeground = startInForeground(container.notificationController.buildQuickAddNotification())
        // A null intent is the system restarting the service, not a requested start.
        if (intent != null) PinServiceController.onStartHandled()

        scope.launch {
            val quickAddEnabled = container.settingsRepository.settings.first().quickAddEnabled
            if (inForeground && !quickAddEnabled) {
                startInForeground(container.notificationController.buildServiceRunningNotification())
            }

            container.notePinner.reassertPinned()

            val shouldRun = ServiceLifecycle.shouldRun(container.noteRepository.countPinned(), quickAddEnabled)
            // Stopping by id leaves the service up if a newer start is already on its way.
            if (!inForeground || !shouldRun) stopSelf(startId)
        }
        return if (inForeground) START_STICKY else START_NOT_STICKY
    }

    /// Enters the foreground, or returns false if the system refuses: from API 31 that throws when the
    /// process is in the background without an exemption, as a system-initiated restart can be.
    private fun startInForeground(notification: android.app.Notification): Boolean = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                AndroidNotificationController.QUICK_ADD_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(AndroidNotificationController.QUICK_ADD_NOTIFICATION_ID, notification)
        }
        true
    } catch (e: IllegalStateException) {
        false
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
