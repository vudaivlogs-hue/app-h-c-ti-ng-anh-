package com.enziidict.app.feature.shadowing

import android.content.Context
import com.enziidict.app.core.model.VocabPackLevel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class ShadowingPacksRoot(
    val items: List<ShadowingPackDto> = emptyList()
)

@Serializable
data class ShadowingPackDto(
    val id: String,
    @SerialName("level_code") val levelCode: String,
    @SerialName("sentence_en") val sentenceEn: String,
    @SerialName("meaning_vi") val meaningVi: String,
    val ipa: String = ""
) {
    fun toShadowingItem(): ShadowingItem {
        val lvl = VocabPackLevel.fromCode(levelCode) ?: VocabPackLevel.A1
        return ShadowingItem(
            id = id,
            sentenceEn = sentenceEn,
            meaningVi = meaningVi,
            ipa = ipa,
            sourceLabel = lvl.code,
            levelCode = lvl.code,
            keywordForSrs = sentenceEn.split(" ").take(3).joinToString(" ")
        )
    }
}

@Singleton
class ShadowingRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json
) {
    private val mutex = Mutex()
    private var cached: List<ShadowingItem>? = null

    suspend fun getPackItems(): List<ShadowingItem> = mutex.withLock {
        cached?.let { return it }
        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                val raw = context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
                json.decodeFromString<ShadowingPacksRoot>(raw).items.map { it.toShadowingItem() }
            }.getOrDefault(emptyList())
        }
        cached = loaded
        loaded
    }

    companion object {
        const val ASSET_FILE = "shadowing_packs.json"
    }
}
