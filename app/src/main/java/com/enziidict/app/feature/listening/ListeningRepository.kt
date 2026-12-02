package com.enziidict.app.feature.listening

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ListeningRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json
) {
    private val mutex = Mutex()
    private var cachedLessons: List<ListeningLesson>? = null

    suspend fun getLessons(): List<ListeningLesson> = mutex.withLock {
        cachedLessons?.let { return it }
        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                val raw = context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
                json.decodeFromString<ListeningLessonsRoot>(raw).lessons
            }.getOrDefault(emptyList())
        }
        cachedLessons = loaded
        loaded
    }

    companion object {
        const val ASSET_FILE = "listening_lessons.json"
    }
}
