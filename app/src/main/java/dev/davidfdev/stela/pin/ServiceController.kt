package dev.davidfdev.stela.pin

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import dev.davidfdev.stela.ui.canPostNotifications

/// Starts and stops the pin service. Abstracted so the pin flow's start/stop
/// decision can be unit-tested without the Android service runtime.
interface ServiceController {
    fun start()
    fun stop()
}

class PinServiceController(private val context: Context) : ServiceController {
    override fun start() {
        // No permission means the foreground notification can't show, so starting is pointless.
        if (!canPostNotifications(context)) return
        synchronized(lock) {
            pendingStarts++
            try {
                ContextCompat.startForegroundService(context, Intent(context, PinService::class.java))
            } catch (e: IllegalStateException) {
                // A background start outside an FGS-start exemption throws on API 31+; nothing to recover.
                pendingStarts--
            }
        }
    }

    /// Stops the service, unless a start is still on its way to it: the system kills the process if a
    /// service is stopped before honouring a foreground start. The service re-checks the lifecycle rule
    /// on every start, so in that case it stops itself.
    override fun stop() {
        synchronized(lock) {
            if (pendingStarts == 0) context.stopService(Intent(context, PinService::class.java))
        }
    }

    companion object {
        private val lock = Any()

        // Foreground starts requested but not yet honoured by the service.
        private var pendingStarts = 0

        /// Called by the service once it has entered the foreground for a requested start.
        fun onStartHandled() = synchronized(lock) {
            pendingStarts = (pendingStarts - 1).coerceAtLeast(0)
        }
    }
}
