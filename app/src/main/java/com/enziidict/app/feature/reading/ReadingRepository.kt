package com.enziidict.app.feature.reading

import android.content.Context
import com.enziidict.app.core.model.BilingualParagraph
import com.enziidict.app.data.local.dao.ReadingDao
import com.enziidict.app.data.local.entity.BilingualArticle
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class ReadingSeedRoot(
    val articles: List<ReadingSeedArticle> = emptyList()
)

@Serializable
data class ReadingSeedArticle(
    @SerialName("title_en") val titleEn: String,
    @SerialName("title_vi") val titleVi: String,
    @SerialName("cefr_level") val cefrLevel: String,
    val category: String,
    val paragraphs: List<BilingualParagraph> = emptyList()
)

@Singleton
class ReadingRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val readingDao: ReadingDao,
    private val json: Json
) {
    private val mutex = Mutex()
    private var seededOnce = false

    suspend fun loadSeedArticlesFromAssets(): List<ReadingSeedArticle> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
            json.decodeFromString<ReadingSeedRoot>(raw).articles
        }.getOrDefault(emptyList())
    }

    suspend fun ensureSeeded() = mutex.withLock {
        if (seededOnce) return@withLock
        val seedArticles = loadSeedArticlesFromAssets()
        if (seedArticles.isEmpty()) {
            seededOnce = true
            return@withLock
        }
        val existingTitles = readingDao.getAllArticles().map { it.titleEn.trim().lowercase() }.toSet()
        val now = System.currentTimeMillis()
        seedArticles.forEach { seed ->
            if (seed.titleEn.trim().lowercase() !in existingTitles) {
                readingDao.insertArticle(
                    BilingualArticle(
                        titleEn = seed.titleEn,
                        titleVi = seed.titleVi,
                        cefrLevel = seed.cefrLevel,
                        category = seed.category,
                        paragraphsJson = json.encodeToString(seed.paragraphs),
                        readProgress = 0f,
                        updatedAt = now
                    )
                )
            }
        }
        seededOnce = true
    }

    companion object {
        const val ASSET_FILE = "reading_articles.json"
        const val CUSTOM_CATEGORY_PREFIX = "Tự tạo"
    }
}
