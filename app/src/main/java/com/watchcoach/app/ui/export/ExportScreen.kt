package com.watchcoach.app.ui.export

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import com.watchcoach.app.WatchCoachApplication
import com.watchcoach.app.export.CsvExport
import com.watchcoach.app.ui.components.WatchCoachTopBar
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as WatchCoachApplication
    val scope = rememberCoroutineScope()
    val zone = ZoneId.systemDefault()
    var from by remember { mutableStateOf(LocalDate.now().minusDays(6)) }
    var to by remember { mutableStateOf(LocalDate.now()) }
    var pendingHeart by remember { mutableStateOf(false) }
    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val csv = buildCsv(app, from, to, pendingHeart, zone)
                CsvExport.write(context, uri, csv)
                Toast.makeText(context, "Saved the CSV", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, it.message ?: "Couldn’t save the file", Toast.LENGTH_LONG).show()
            }
        }
    }

    Scaffold(topBar = { WatchCoachTopBar(title = "Export", onBack = onBack) }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Hourly steps and 10-minute heart-rate bins from the watch history stored on this phone.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("From ${from.format()} to ${to.format()}", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(
                        onClick = { from = from.minusDays(1) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) { Text("Start one day earlier") }
                    OutlinedButton(
                        onClick = { if (from.isBefore(to)) from = from.plusDays(1) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) { Text("Start one day later") }
                    OutlinedButton(
                        onClick = { if (to.isAfter(from)) to = to.minusDays(1) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) { Text("End one day earlier") }
                    OutlinedButton(
                        onClick = { if (to.isBefore(LocalDate.now())) to = to.plusDays(1) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) { Text("End one day later") }
                }
            }
            Button(
                onClick = {
                    scope.launch {
                        runCatching {
                            val csv = buildCsv(app, from, to, heart = false, zone)
                            CsvExport.share(context, "watch-coach-steps.csv", csv)
                        }.onFailure { Toast.makeText(context, it.message, Toast.LENGTH_LONG).show() }
                    }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) { Text("Share steps CSV") }
            OutlinedButton(
                onClick = {
                    pendingHeart = false
                    saver.launch("watch-coach-steps.csv")
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) { Text("Save steps CSV") }
            Button(
                onClick = {
                    scope.launch {
                        runCatching {
                            val csv = buildCsv(app, from, to, heart = true, zone)
                            CsvExport.share(context, "watch-coach-heart-rate.csv", csv)
                        }.onFailure { Toast.makeText(context, it.message, Toast.LENGTH_LONG).show() }
                    }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) { Text("Share heart-rate CSV") }
            OutlinedButton(
                onClick = {
                    pendingHeart = true
                    saver.launch("watch-coach-heart-rate.csv")
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) { Text("Save heart-rate CSV") }
            Text(
                "Share opens the Android share sheet. Save uses the system file picker.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private suspend fun buildCsv(
    app: WatchCoachApplication,
    from: LocalDate,
    to: LocalDate,
    heart: Boolean,
    zone: ZoneId,
): String {
    val end = to.plusDays(1)
    return if (heart) {
        CsvExport.heartRateCsv(app.watchData.heartRatesBetween(from, end, zone), zone)
    } else {
        CsvExport.stepsCsv(app.watchData.stepsBetween(from, end, zone), zone)
    }
}

private fun LocalDate.format(): String = format(DateTimeFormatter.ofPattern("d MMM yyyy"))
