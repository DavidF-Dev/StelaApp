package dev.davidfdev.stela.pin

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.davidfdev.stela.MainActivity
import dev.davidfdev.stela.StelaApp
import dev.davidfdev.stela.notifications.AndroidNotificationController.Companion.QUICK_ADD_NOTIFICATION_ID
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PinServiceControllerTest {

    private lateinit var app: StelaApp
    private lateinit var manager: NotificationManager
    private lateinit var scenario: ActivityScenario<MainActivity>

    @Before
    fun setUp() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context: Context = instrumentation.targetContext
        instrumentation.uiAutomation.grantRuntimePermission(
            context.packageName,
            Manifest.permission.POST_NOTIFICATIONS,
        )
        app = context.applicationContext as StelaApp
        manager = context.getSystemService(NotificationManager::class.java)
        runBlocking { app.container.settingsRepository.setQuickAddEnabled(false) }
        // A foreground service may only be started while the app is visible.
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    @After
    fun tearDown() {
        runBlocking { app.container.settingsRepository.setQuickAddEnabled(true) }
        scenario.close()
    }

    // The system kills the process if a service is stopped between its foreground start being requested
    // and the service entering the foreground.
    @Test
    fun stopImmediatelyAfterStart_doesNotCrash_andSettlesOnLifecycleRule() {
        repeat(20) {
            app.container.serviceController.start()
            app.container.serviceController.stop()
        }
        Thread.sleep(1_000)

        // Quick-add is off, so only notes already pinned on the device can keep the service up.
        val shouldRun = runBlocking { app.container.noteRepository.countPinned() } > 0
        waitUntil { isServiceNotificationShown() == shouldRun }
        assertEquals(shouldRun, isServiceNotificationShown())
    }

    private fun isServiceNotificationShown(): Boolean =
        manager.activeNotifications.any { it.id == QUICK_ADD_NOTIFICATION_ID }

    private fun waitUntil(timeoutMs: Long = 5_000, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < end) {
            if (condition()) return
            Thread.sleep(50)
        }
    }
}
