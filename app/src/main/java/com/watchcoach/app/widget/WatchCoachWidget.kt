package com.watchcoach.app.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.color.ColorProvider
import com.watchcoach.app.MainActivity
import com.watchcoach.app.data.local.WidgetSnapshot
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class WatchCoachWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WatchCoachWidget()
}

class WatchCoachWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = WatchWidgets.load(context)
        val open = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN, "dashboard")
        }
        provideContent {
            GlanceTheme {
                WidgetBody(snapshot, open)
            }
        }
    }
}

@Composable
private fun WidgetBody(snapshot: WidgetSnapshot, open: Intent) {
    val steps = "%,d".format(snapshot.todaySteps)
    val goal = "%,d".format(snapshot.goal)
    val hr = snapshot.latestHr?.let { "$it bpm" } ?: "No heart rate yet"
    val synced = formatSync(snapshot.lastSyncEpochMs)
    val description = "Watch Coach. $steps of $goal steps. Heart rate $hr. $synced. Opens the app."
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.widgetBackground)
            .padding(16.dp)
            .clickable(actionStartActivity(open))
            .semantics { contentDescription = description },
    ) {
        Text(
            "Watch Coach",
            style = TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
        Text(
            "$steps / $goal",
            style = TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
        Text(
            "steps today",
            style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 13.sp),
        )
        Text(
            hr,
            style = TextStyle(
                color = ColorProvider(day = Color(0xFF9A3412), night = Color(0xFFFDBA74)),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
            ),
            maxLines = 1,
        )
        Text(
            synced,
            style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 12.sp),
            maxLines = 2,
        )
    }
}

private fun formatSync(epochMs: Long): String {
    if (epochMs <= 0L) return "Not synced yet"
    val whenTxt = DateTimeFormatter.ofPattern("d MMM, h:mm a")
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(epochMs))
    return "Synced $whenTxt"
}
