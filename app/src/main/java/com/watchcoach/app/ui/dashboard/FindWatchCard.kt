package com.watchcoach.app.ui.dashboard

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.watchcoach.app.WatchCoachApplication
import com.watchcoach.app.ui.activityViewModel
import com.watchcoach.app.ui.sync.WatchSyncViewModel
import kotlinx.coroutines.launch

@Composable
fun FindWatchCard(viewModel: WatchSyncViewModel = activityViewModel()) {
    val device by viewModel.device.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val app = context.applicationContext as WatchCoachApplication
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Find my watch", style = MaterialTheme.typography.titleMedium)
            Text(
                "Sends Gadgetbridge’s find-bracelet command (AB 00 00 00 01 02 07 01 on 33F1) so the watch can vibrate. " +
                    "Unverified on Everest 2.0 firmware RH363LPCMV009873. The raw reply is in the log. " +
                    "Force-stop CB SmartFit if the watch is busy.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = {
                    val paired = device
                    busy = true
                    scope.launch {
                        val result = app.gloryFitClient.findWatch(
                            paired?.address ?: "78:02:B7:55:68:40",
                            paired?.name,
                        )
                        status = result.fold({ it }, { it.message ?: "Find watch failed" })
                        busy = false
                        Toast.makeText(context, status, Toast.LENGTH_LONG).show()
                    }
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) { Text(if (busy) "Ringing the watch…" else "Find my watch") }
            status?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
}
