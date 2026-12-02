package com.enziidict.app.feature.grammar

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
class GrammarRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json
) {
    private val mutex = Mutex()
    private var cachedTopics: List<GrammarTopic>? = null

    suspend fun getTopics(): List<GrammarTopic> = mutex.withLock {
        cachedTopics?.let { return it }
        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                val raw = context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
                json.decodeFromString<GrammarTopicsRoot>(raw).topics
            }.getOrDefault(emptyList())
        }
        cachedTopics = loaded
        loaded
    }

    companion object {
        const val ASSET_FILE = "grammar_topics.json"
    }
}
