package com.watchcoach.app.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.watchcoach.app.WatchCoachApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object WatchWidgets {
    private val scope = CoroutineScope(Dispatchers.Default)

    fun refresh(context: Context) {
        val appContext = context.applicationContext
        scope.launch {
            runCatching { WatchCoachWidget().updateAll(appContext) }
        }
    }

    suspend fun load(context: Context): com.watchcoach.app.data.local.WidgetSnapshot {
        val app = context.applicationContext as WatchCoachApplication
        val goal = runCatching { app.featureSettings.current().stepsGoal }.getOrDefault(8_000)
        return app.watchData.widgetSnapshot(goal)
    }
}
