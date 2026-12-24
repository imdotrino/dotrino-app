package com.dotrino.app

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.dotrino.sdk.VaultNotice
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** The real notification path of a vault notice, looked at through the system's NotificationManager. */
@RunWith(AndroidJUnit4::class)
class NoticeNotificationTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val ctx: Context = instrumentation.targetContext
    private val manager = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    @Before fun allowAndClear() {
        if (Build.VERSION.SDK_INT >= 33) instrumentation.uiAutomation.grantRuntimePermission(ctx.packageName, Manifest.permission.POST_NOTIFICATIONS)
        manager.cancelAll()
        waitFor(0)
    }

    @After fun clear() = manager.cancelAll()

    /** Posting is asynchronous: waits for [count], and then a bit more for one that should not come. */
    private fun waitFor(count: Int): Int {
        val end = SystemClock.elapsedRealtime() + 5_000
        while (manager.activeNotifications.size != count && SystemClock.elapsedRealtime() < end) SystemClock.sleep(100)
        SystemClock.sleep(1_000)
        return manager.activeNotifications.size
    }

    @Test fun anUpdateIsOneNotification() {
        PushService.notifyUpdated(ctx, VaultNotice(id = "u", ev = "updated", version = "1.0.0", from = "0.9.0", ts = 1))
        assertEquals(1, waitFor(1))
    }

    private fun titles() = manager.activeNotifications.map { it.notification.extras.getCharSequence(Notification.EXTRA_TITLE).toString() }

    @Test fun aContestedPairingSaysSo() {
        PushService.notifyUpdated(ctx, VaultNotice(id = "p", ev = "pairing-contested", version = "", from = "", ts = 3))
        assertEquals(1, waitFor(1))
        assertEquals(listOf(ctx.getString(R.string.notif_contested_title)), titles())
    }

    @Test fun whatAnUnattendedDeviceTookIsNone() {
        PushService.notifyUpdated(ctx, VaultNotice(id = "d", ev = "delivered", version = "", from = "", ts = 2,
            deviceId = "AB12-CD34", label = "server", ns = "demo", kind = "secrets"))
        assertEquals(0, waitFor(0))
    }
}
