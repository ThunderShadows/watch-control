package com.watchcoach.app.ui.settings

import android.content.ComponentName
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.watchcoach.app.notifications.SuggestedApps
import com.watchcoach.app.notifications.WatchNotificationListener
import com.watchcoach.app.ui.activityViewModel
import com.watchcoach.app.ui.alerts.AlertsViewModel
import com.watchcoach.app.ui.components.SectionLabel
import com.watchcoach.app.ui.components.WatchCoachTopBar

@Composable
fun WatchNotificationsScreen(
    onBack: () -> Unit,
    viewModel: AlertsViewModel = activityViewModel(),
) {
    val features by viewModel.features.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val listenerOn = NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
    var extra by remember { mutableStateOf("") }

    Scaffold(topBar = { WatchCoachTopBar(title = "Watch notifications", onBack = onBack) }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Unverified on the Everest 2.0", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Messages use Gadgetbridge’s GloryFit command: UTF-16BE text in 20-byte C5 chunks on 33F1, then C5 FD. " +
                            "WhatsApp is type 7, SMS type 3, email type 19, calls type 0 plus the call-vibration packet. " +
                            "Firmware RH363LPCMV009873 has not been checked. Replies are written to the raw log. " +
                            "Force-stop CB SmartFit first so this app can hold the Bluetooth link.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            if (!listenerOn) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Allow notification access", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Android will ask you to turn on Watch Coach in Notification access. " +
                                "On Android 13 and later, if the switch is greyed out, open App info for Watch Coach and choose Allow restricted settings, then come back.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Button(
                            onClick = {
                                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        ) { Text("Open notification access") }
                    }
                }
            } else {
                Text("Notification access is on.", style = MaterialTheme.typography.bodyMedium)
            }
            Card(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp).heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Forward to the watch", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Only the apps you turn on below are sent. Nothing is uploaded.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = features.watchNotifyEnabled,
                        onCheckedChange = viewModel::setWatchNotifyEnabled,
                        modifier = Modifier.semantics { contentDescription = "Forward notifications to the watch" },
                    )
                }
            }
            SectionLabel("Suggested apps", "Turn on the ones you want on your wrist.")
            SuggestedApps.all.forEach { app ->
                val on = app.packages.any { it in features.watchNotifyPackages }
                Card(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp).heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(app.label, style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (app.calls) "Incoming call alert, then a clear when the call notification goes away."
                                else app.packages.joinToString(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = on,
                            onCheckedChange = { enabled ->
                                val next = features.watchNotifyPackages.toMutableSet()
                                if (enabled) next += app.packages else next -= app.packages.toSet()
                                viewModel.setWatchNotifyPackages(next)
                            },
                            modifier = Modifier.semantics { contentDescription = "Forward ${app.label}" },
                        )
                    }
                }
            }
            OutlinedTextField(
                value = extra,
                onValueChange = { extra = it.trim() },
                label = { Text("Other app package") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedButton(
                onClick = {
                    if (!extra.contains('.')) {
                        Toast.makeText(context, "Enter a package name such as com.example.app", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.setWatchNotifyPackages(features.watchNotifyPackages + extra)
                        extra = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) { Text("Add package") }
            if (features.watchNotifyPackages.isNotEmpty()) {
                Text(
                    "Allowed: ${features.watchNotifyPackages.joinToString()}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Text(
                "Listener component: ${ComponentName(context, WatchNotificationListener::class.java).flattenToShortString()}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
