package com.enziidict.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.enziidict.app.MainActivity
import com.enziidict.app.R
import com.enziidict.app.core.notification.EnziiNotificationHelper
import com.enziidict.app.data.local.dao.DictionaryDao
import com.enziidict.app.data.local.dao.SavedWordDao
import com.enziidict.app.data.local.dao.StudyProgressDao
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

class EnziiWordWidgetProvider : AppWidgetProvider() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface WidgetEntryPoint {
        fun savedWordDao(): SavedWordDao
        fun dictionaryDao(): DictionaryDao
        fun studyProgressDao(): StudyProgressDao
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_NEXT_WORD) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val currentOffset = prefs.getInt(KEY_OFFSET, 0)
            prefs.edit().putInt(KEY_OFFSET, currentOffset + 1).apply()
            refreshAllWidgets(context)
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        refreshWidgets(context, appWidgetManager, appWidgetIds)
    }

    private fun refreshAllWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, EnziiWordWidgetProvider::class.java))
        if (ids.isNotEmpty()) {
            refreshWidgets(context, manager, ids)
        }
    }

    private fun refreshWidgets(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope.launch {
            try {
                val entryPoint = EntryPointAccessors.fromApplication(
                    appContext,
                    WidgetEntryPoint::class.java
                )
                val now = System.currentTimeMillis()
                val dueCount = runCatching { entryPoint.savedWordDao().observeDueCount(now).first() }.getOrDefault(0)
                val streakState = runCatching { entryPoint.studyProgressDao().getStreakState() }.getOrNull()
                val todayLog = runCatching { entryPoint.studyProgressDao().getLogForDate(LocalDate.now().toString()) }.getOrNull()
                val streakDays = streakState?.currentStreak ?: 0
                val studiedToday = (todayLog?.xpEarned ?: 0) > 0 || todayLog?.goalCompleted == true

                val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                val offset = prefs.getInt(KEY_OFFSET, 0)

                val savedWords = runCatching { entryPoint.savedWordDao().observeAllSavedWords().first() }.getOrDefault(emptyList())
                val selectedEntry = if (savedWords.isNotEmpty()) {
                    savedWords[offset % savedWords.size].entry
                } else {
                    val popular = runCatching { entryPoint.dictionaryDao().getTopPopularWords(20) }.getOrDefault(emptyList())
                    if (popular.isNotEmpty()) popular[offset % popular.size] else null
                }

                val wordText = selectedEntry?.word ?: "resilient"
                val ipaText = selectedEntry?.ipaUs?.takeIf { it.isNotBlank() } ?: selectedEntry?.ipaUk.orEmpty()
                val meaningText = selectedEntry?.meaningVi
                    ?.lineSequence()
                    ?.firstOrNull()
                    ?.trim()
                    ?: "kiên cường, bền bỉ"

                val views = RemoteViews(appContext.packageName, R.layout.widget_enzii_word).apply {
                    setImageViewResource(
                        R.id.widget_mascot_img,
                        EnziiWidgetDataHelper.resolveMascotDrawableRes(studiedToday, streakDays)
                    )
                    setTextViewText(R.id.widget_streak_pill, EnziiWidgetDataHelper.formatStreakText(streakDays))
                    setTextViewText(R.id.widget_status_text, EnziiWidgetDataHelper.formatStatusText(dueCount, studiedToday))
                    setTextViewText(R.id.widget_word_text, wordText)
                    setTextViewText(R.id.widget_ipa_text, ipaText)
                    setTextViewText(R.id.widget_meaning_text, meaningText)

                    val openWordIntent = Intent(appContext, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        putExtra(EnziiNotificationHelper.EXTRA_DEST, EnziiNotificationHelper.DEST_DICTIONARY_WORD)
                        putExtra(EnziiNotificationHelper.EXTRA_WORD, wordText)
                    }
                    setOnClickPendingIntent(
                        R.id.widget_word_area,
                        PendingIntent.getActivity(
                            appContext,
                            REQ_OPEN_WORD,
                            openWordIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                    )

                    val openSrsIntent = Intent(appContext, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        putExtra(EnziiNotificationHelper.EXTRA_DEST, EnziiNotificationHelper.DEST_SRS)
                    }
                    setOnClickPendingIntent(
                        R.id.widget_review_btn,
                        PendingIntent.getActivity(
                            appContext,
                            REQ_OPEN_SRS,
                            openSrsIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                    )
                    setOnClickPendingIntent(
                        R.id.widget_mascot_img,
                        PendingIntent.getActivity(
                            appContext,
                            REQ_OPEN_SRS,
                            openSrsIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                    )

                    val nextIntent = Intent(appContext, EnziiWordWidgetProvider::class.java).apply {
                        action = ACTION_NEXT_WORD
                    }
                    setOnClickPendingIntent(
                        R.id.widget_next_btn,
                        PendingIntent.getBroadcast(
                            appContext,
                            REQ_NEXT_WORD,
                            nextIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                    )
                }

                appWidgetIds.forEach { widgetId ->
                    appWidgetManager.updateAppWidget(widgetId, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_NEXT_WORD = "com.enziidict.app.widget.ACTION_NEXT_WORD"
        private const val PREFS_NAME = "enzii_widget_prefs"
        private const val KEY_OFFSET = "word_offset"
        private const val REQ_OPEN_WORD = 2011
        private const val REQ_OPEN_SRS = 2012
        private const val REQ_NEXT_WORD = 2013

        fun requestUpdate(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(ComponentName(appContext, EnziiWordWidgetProvider::class.java))
            if (ids.isEmpty()) return
            val intent = Intent(appContext, EnziiWordWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            appContext.sendBroadcast(intent)
        }
    }
}
