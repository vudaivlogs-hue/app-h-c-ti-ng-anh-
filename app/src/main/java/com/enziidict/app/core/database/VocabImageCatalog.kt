package com.enziidict.app.core.database

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

data class VocabVisualMeta(
    val imageQuery: String,
    val imageUrl: String,
    val iconName: String,
    val accentHex: String
)

/**
 * Reads visual cue metadata (`imageQuery`, `imageUrl`, topic icon & accent color) lazily from
 * bundled vocabulary pack JSON files so Flashcards stay lightweight and work fully offline.
 */
@Singleton
class VocabImageCatalog @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json
) {
    private val mutex = Mutex()

    @Volatile
    private var loaded = false

    @Volatile
    private var byTopicWord: Map<String, VocabVisualMeta> = emptyMap()

    @Volatile
    private var byWord: Map<String, VocabVisualMeta> = emptyMap()

    suspend fun ensureLoaded() {
        if (loaded) return
        mutex.withLock {
            if (loaded) return
            val topicMap = LinkedHashMap<String, VocabVisualMeta>(640)
            val wordMap = LinkedHashMap<String, VocabVisualMeta>(640)

            withContext(Dispatchers.IO) {
                VocabPackAsset.entries.forEach { asset ->
                    val raw = runCatching {
                        context.assets.open(asset.fileName).bufferedReader(Charsets.UTF_8).use { it.readText() }
                    }.getOrNull() ?: return@forEach

                    val root = runCatching { json.decodeFromString<VocabPacksRootDto>(raw) }.getOrNull()
                        ?: return@forEach

                    root.packs.forEach { pack ->
                        pack.topics.forEach { topic ->
                            topic.words.forEach { item ->
                                val normalizedWord = item.word.trim().lowercase()
                                if (normalizedWord.isEmpty()) return@forEach

                                val meta = VocabVisualMeta(
                                    imageQuery = item.imageQuery.trim(),
                                    imageUrl = item.imageUrl.trim(),
                                    iconName = topic.iconName.ifBlank { "school" },
                                    accentHex = topic.colorHex.ifBlank { "#0D9488" }
                                )
                                topicMap["${topic.topicId}:$normalizedWord"] = meta
                                wordMap.putIfAbsent(normalizedWord, meta)
                            }
                        }
                    }
                }
            }

            byTopicWord = topicMap
            byWord = wordMap
            loaded = true
        }
    }

    fun lookup(word: String, topicKey: String? = null): VocabVisualMeta? {
        val normalized = word.trim().lowercase()
        if (normalized.isEmpty()) return null
        if (!topicKey.isNullOrBlank()) {
            byTopicWord["$topicKey:$normalized"]?.let { return it }
        }
        return byWord[normalized]
    }
}
