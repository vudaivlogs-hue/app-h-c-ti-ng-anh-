package com.enziidict.app.feature.writing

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
class WritingRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json
) {
    private val mutex = Mutex()
    private var cachedPrompts: List<WritingPrompt>? = null

    suspend fun getPrompts(): List<WritingPrompt> = mutex.withLock {
        cachedPrompts?.let { return it }
        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                val raw = context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
                json.decodeFromString<WritingPromptsRoot>(raw).prompts
            }.getOrDefault(emptyList())
        }
        cachedPrompts = loaded
        loaded
    }

    companion object {
        const val ASSET_FILE = "writing_prompts.json"
    }
}
