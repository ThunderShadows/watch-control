package com.watchcoach.app.notifications

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.watchcoach.app.WatchCoachApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class WatchNotificationListener : NotificationListenerService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val app = applicationContext as? WatchCoachApplication ?: return
        scope.launch { runCatching { WatchNotificationForwarder.onPosted(app, sbn) } }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        val app = applicationContext as? WatchCoachApplication ?: return
        scope.launch { runCatching { WatchNotificationForwarder.onRemoved(app, sbn) } }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
