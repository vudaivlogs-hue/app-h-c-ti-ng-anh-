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

data class VocabLevelManifest(
    val levelCode: String,
    val topicCount: Int,
    val wordCount: Int
)

/**
 * Reads visual cue metadata (`imageQuery`, `imageUrl`, topic icon & accent color) and lightweight
 * per-level topic/word counts lazily from bundled per-level vocabulary JSON files so the Flashcard
 * hub displays accurate group totals immediately before lazy-seeding into Room.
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

    @Volatile
    private var levelManifests: Map<String, VocabLevelManifest> = emptyMap()

    suspend fun ensureLoaded() {
        if (loaded) return
        mutex.withLock {
            if (loaded) return
            val topicMap = LinkedHashMap<String, VocabVisualMeta>(1_400)
            val wordMap = LinkedHashMap<String, VocabVisualMeta>(1_400)
            val manifests = LinkedHashMap<String, VocabLevelManifest>(10)

            withContext(Dispatchers.IO) {
                VocabPackAsset.entries.forEach { asset ->
                    val raw = runCatching {
                        context.assets.open(asset.fileName).bufferedReader(Charsets.UTF_8).use { it.readText() }
                    }.getOrNull() ?: return@forEach

                    val root = runCatching { json.decodeFromString<VocabPacksRootDto>(raw) }.getOrNull()
                        ?: return@forEach

                    var assetTopics = 0
                    var assetWords = 0

                    root.packs.forEach { pack ->
                        pack.topics.forEach { topic ->
                            assetTopics += 1
                            topic.words.forEach { item ->
                                assetWords += 1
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

                    manifests[asset.levelCode] = VocabLevelManifest(
                        levelCode = asset.levelCode,
                        topicCount = assetTopics,
                        wordCount = assetWords
                    )
                }
            }

            byTopicWord = topicMap
            byWord = wordMap
            levelManifests = manifests
            loaded = true
        }
    }

    fun getLevelManifest(levelCode: String): VocabLevelManifest? {
        return levelManifests[levelCode.trim().uppercase()]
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
