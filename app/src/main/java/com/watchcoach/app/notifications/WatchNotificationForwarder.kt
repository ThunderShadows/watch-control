package com.watchcoach.app.notifications

import android.app.Notification
import android.service.notification.StatusBarNotification
import com.watchcoach.app.WatchCoachApplication
import com.watchcoach.app.ble.gloryfit.GloryFitProtocol

/**
 * Forwards an allow-listed phone notification to the watch with Gadgetbridge’s
 * C5 message push. Bytes match GloryFitSupport.sendNotification. They have
 * not been confirmed on Everest 2.0 firmware RH363LPCMV009873.
 */
object WatchNotificationForwarder {
    suspend fun onPosted(app: WatchCoachApplication, sbn: StatusBarNotification) {
        if (sbn.packageName == app.packageName) return
        val features = app.featureSettings.current()
        if (!features.watchNotifyEnabled) return
        val pkg = sbn.packageName ?: return
        if (pkg !in features.watchNotifyPackages) return
        val extras = sbn.notification.extras
        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()
            ?: extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
            ?: ""
        val call = SuggestedApps.isCall(pkg, sbn.notification.category)
        val type = if (call) GloryFitProtocol.NOTIFY_CALL else SuggestedApps.typeFor(pkg)
        val body = when {
            title.isNotBlank() && text.isNotBlank() -> "$title: $text"
            title.isNotBlank() -> title
            text.isNotBlank() -> text
            else -> return
        }
        val paired = app.deviceSettings.current()
        app.gloryFitClient.pushNotification(
            address = paired.address,
            name = paired.name,
            text = body,
            type = type,
            incomingCall = call,
        )
    }

    suspend fun onRemoved(app: WatchCoachApplication, sbn: StatusBarNotification) {
        val features = app.featureSettings.current()
        if (!features.watchNotifyEnabled) return
        val pkg = sbn.packageName ?: return
        if (pkg !in features.watchNotifyPackages) return
        if (!SuggestedApps.isCall(pkg, sbn.notification.category)) return
        val paired = app.deviceSettings.current()
        app.gloryFitClient.endCallAlert(paired.address, paired.name)
    }
}
