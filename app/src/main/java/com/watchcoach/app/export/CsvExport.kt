package com.watchcoach.app.export

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.watchcoach.app.data.local.HeartRateEntity
import com.watchcoach.app.data.local.StepHourEntity
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

object CsvExport {
    private val stamp = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    fun stepsCsv(rows: List<StepHourEntity>, zone: ZoneId): String {
        val lines = mutableListOf("date,hour,steps,running_steps,walking_steps")
        rows.sortedBy { it.epochHourMs }.forEach { row ->
            val time = Instant.ofEpochMilli(row.epochHourMs).atZone(zone)
            lines += listOf(
                time.toLocalDate().toString(),
                time.hour.toString(),
                row.totalSteps.toString(),
                row.runningSteps?.toString().orEmpty(),
                row.walkingSteps?.toString().orEmpty(),
            ).joinToString(",")
        }
        return lines.joinToString("\n") + "\n"
    }

    /** Non-live samples grouped into 10-minute bins. The watch history is already stored that way. */
    fun heartRateCsv(rows: List<HeartRateEntity>, zone: ZoneId): String {
        val lines = mutableListOf("bin_start,bpm")
        binHeartRate(rows).forEach { (startMs, bpm) ->
            val time = Instant.ofEpochMilli(startMs).atZone(zone)
            lines += "${stamp.format(time)},$bpm"
        }
        return lines.joinToString("\n") + "\n"
    }

    fun binHeartRate(rows: List<HeartRateEntity>): List<Pair<Long, Int>> {
        val tenMin = 10 * 60_000L
        return rows.filter { !it.live }
            .groupBy { it.epochMs / tenMin }
            .toSortedMap()
            .map { (bin, samples) ->
                val start = bin * tenMin
                val bpm = samples.map { it.bpm }.average().roundToInt()
                start to bpm
            }
    }

    fun share(context: Context, fileName: String, csv: String) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, fileName)
        file.writeText(csv)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, fileName)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(send, "Export CSV").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun write(context: Context, uri: Uri, csv: String) {
        context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray()) }
            ?: error("Couldn’t open the file you picked")
    }
}
