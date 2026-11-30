package com.watchcoach.app.notifications

import android.app.Notification
import com.watchcoach.app.ble.gloryfit.GloryFitProtocol

data class SuggestedApp(
    val label: String,
    val packages: List<String>,
    val type: Int,
    val calls: Boolean = false,
)

object SuggestedApps {
    val all: List<SuggestedApp> = listOf(
        SuggestedApp("WhatsApp", listOf("com.whatsapp", "com.whatsapp.w4b"), GloryFitProtocol.NOTIFY_WHATSAPP),
        SuggestedApp(
            "SMS",
            listOf(
                "com.google.android.apps.messaging",
                "com.android.mms",
                "com.samsung.android.messaging",
            ),
            GloryFitProtocol.NOTIFY_SMS,
        ),
        SuggestedApp(
            "Calls",
            listOf(
                "com.google.android.dialer",
                "com.android.dialer",
                "com.samsung.android.incallui",
                "com.android.server.telecom",
            ),
            GloryFitProtocol.NOTIFY_CALL,
            calls = true,
        ),
        SuggestedApp("Gmail", listOf("com.google.android.gm"), GloryFitProtocol.NOTIFY_EMAIL),
    )

    private val callPackages = all.filter { it.calls }.flatMap { it.packages }.toSet()

    fun typeFor(packageName: String): Int =
        all.firstOrNull { packageName in it.packages }?.type ?: GloryFitProtocol.NOTIFY_UNKNOWN

    fun isCall(packageName: String, category: String?): Boolean =
        packageName in callPackages || category == Notification.CATEGORY_CALL
}
