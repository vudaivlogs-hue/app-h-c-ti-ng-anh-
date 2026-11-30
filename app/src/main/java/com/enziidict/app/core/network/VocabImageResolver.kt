package com.enziidict.app.core.network

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Resolves lightweight visual thumbnail URLs for vocabulary flashcards using Wikipedia REST
 * summaries and Wikimedia Commons search, persisting resolved URLs locally so repeat reviews
 * render instantaneously offline together with Coil's 50MB DiskCache.
 */
@Singleton
class VocabImageResolver internal constructor(
    context: Context,
    private val json: Json,
    private val httpClient: OkHttpClient,
    private val wikipediaSummaryBaseUrl: String,
    private val commonsApiBaseUrl: String
) {
    @Inject
    constructor(
        @ApplicationContext context: Context,
        json: Json
    ) : this(
        context = context,
        json = json,
        httpClient = defaultClient(),
        wikipediaSummaryBaseUrl = WIKIPEDIA_SUMMARY_BASE,
        commonsApiBaseUrl = COMMONS_API_BASE
    )

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )
    private val memoryCache = ConcurrentHashMap<String, String>()

    fun getCachedUrl(
        word: String,
        imageQuery: String?,
        explicitImageUrl: String? = null
    ): String? {
        val explicit = explicitImageUrl?.trim().orEmpty()
        if (explicit.startsWith("https://") || explicit.startsWith("http://")) {
            return explicit
        }
        val key = buildCacheKey(word, imageQuery)
        memoryCache[key]?.let { return it }
        val persisted = prefs.getString(key, null)?.trim()?.takeIf { it.isNotEmpty() }
        if (persisted != null) {
            memoryCache[key] = persisted
            return persisted
        }
        return null
    }

    suspend fun resolveImageUrl(
        word: String,
        partOfSpeech: String,
        imageQuery: String?,
        explicitImageUrl: String? = null
    ): String? {
        getCachedUrl(word, imageQuery, explicitImageUrl)?.let { return it }
        val normalizedWord = word.trim()
        if (normalizedWord.isEmpty()) return null

        return withContext(Dispatchers.IO) {
            // Re-check cache after dispatcher switch
            getCachedUrl(normalizedWord, imageQuery, explicitImageUrl)?.let { return@withContext it }

            val key = buildCacheKey(normalizedWord, imageQuery)
            val fromWikipedia = queryWikipediaThumbnail(normalizedWord)
            val resolved = fromWikipedia ?: queryCommonsThumbnail(
                buildOptimizedQuery(normalizedWord, partOfSpeech, imageQuery)
            )

            if (!resolved.isNullOrBlank()) {
                memoryCache[key] = resolved
                prefs.edit().putString(key, resolved).apply()
            }
            resolved
        }
    }

    private fun queryWikipediaThumbnail(word: String): String? {
        val cleanTitle = word.trim()
            .replace(Regex("[^\\p{L}\\p{N}\\s-]"), " ")
            .replace(Regex("\\s+"), "_")
            .trim('_')
        if (cleanTitle.isEmpty()) return null

        val encoded = URLEncoder.encode(cleanTitle, "UTF-8").replace("+", "_")
        val url = "${wikipediaSummaryBaseUrl.trimEnd('/')}/$encoded"
        val body = executeGet(url) ?: return null

        return runCatching {
            val root = json.parseToJsonElement(body).jsonObject
            val pageType = root["type"]?.jsonPrimitive?.contentOrNull.orEmpty()
            if (pageType.equals("disambiguation", ignoreCase = true)) {
                return@runCatching null
            }
            val thumb = root["thumbnail"]?.jsonObject
                ?.get("source")?.jsonPrimitive?.contentOrNull
                ?.trim()
            thumb?.takeIf { isUsableThumbnailUrl(it) }
        }.getOrNull()
    }

    private fun queryCommonsThumbnail(query: String): String? {
        if (query.isBlank()) return null
        val encodedQuery = URLEncoder.encode(query, "UTF-8")
        val separator = if (commonsApiBaseUrl.contains('?')) '&' else '?'
        val url = "${commonsApiBaseUrl}${separator}action=query&format=json&generator=search" +
            "&gsrnamespace=6&gsrlimit=6&gsrsearch=$encodedQuery" +
            "&prop=imageinfo&iiprop=url&iiurlwidth=640"

        val body = executeGet(url) ?: return null

        return runCatching {
            val root = json.parseToJsonElement(body).jsonObject
            val pages = root["query"]?.jsonObject?.get("pages")?.jsonObject ?: return@runCatching null
            pages.values.asSequence()
                .mapNotNull { pageEl ->
                    val info = pageEl.jsonObject["imageinfo"]?.jsonArray?.firstOrNull()?.jsonObject
                        ?: return@mapNotNull null
                    info["thumburl"]?.jsonPrimitive?.contentOrNull
                        ?: info["url"]?.jsonPrimitive?.contentOrNull
                }
                .map { it.trim() }
                .firstOrNull { isUsableThumbnailUrl(it) }
        }.getOrNull()
    }

    private fun executeGet(url: String): String? {
        return runCatching {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                response.body?.string()
            }
        }.getOrNull()
    }

    companion object {
        private const val PREFS_NAME = "enzii_vocab_image_url_cache"
        private const val USER_AGENT = "EnziiDict/1.0 (Android; Educational Vocabulary App)"
        private const val WIKIPEDIA_SUMMARY_BASE = "https://en.wikipedia.org/api/rest_v1/page/summary"
        private const val COMMONS_API_BASE = "https://commons.wikimedia.org/w/api.php"

        private val RASTER_EXTENSIONS = setOf(".jpg", ".jpeg", ".png", ".webp")
        private val UNUSABLE_TOKENS = listOf(
            "svg",
            "flag_of",
            "coat_of_arms",
            "blank_map",
            "wikisource",
            "wiktionary",
            "icon_",
            "logo",
            "commons-logo",
            "crystal_clear"
        )

        private fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(6L, TimeUnit.SECONDS)
            .readTimeout(8L, TimeUnit.SECONDS)
            .build()

        fun buildCacheKey(word: String, imageQuery: String?): String {
            return "${word.trim().lowercase()}|${imageQuery?.trim()?.lowercase().orEmpty()}"
        }

        fun buildOptimizedQuery(word: String, partOfSpeech: String, imageQuery: String?): String {
            val explicitQuery = imageQuery?.trim()
                ?.replace(Regex("[^\\p{L}\\p{N}\\s-]"), " ")
                ?.replace(Regex("\\s+"), " ")
                ?.trim()
            if (!explicitQuery.isNullOrEmpty()) {
                return explicitQuery
            }

            val cleanWord = word.trim()
                .replace(Regex("[^\\p{L}\\p{N}\\s-]"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
            if (cleanWord.isEmpty()) return ""

            val posLower = partOfSpeech.trim().lowercase()
            return if (!cleanWord.contains(' ') && posLower.startsWith("verb")) {
                "$cleanWord action"
            } else {
                cleanWord
            }
        }

        fun isUsableThumbnailUrl(url: String?): Boolean {
            val trimmed = url?.trim().orEmpty()
            if (!trimmed.startsWith("https://") && !trimmed.startsWith("http://")) {
                return false
            }
            val pathLower = trimmed.substringBefore('?').substringBefore('#').lowercase()
            val hasRasterExtension = RASTER_EXTENSIONS.any { pathLower.endsWith(it) }
            if (!hasRasterExtension) return false

            val fullLower = trimmed.lowercase()
            return UNUSABLE_TOKENS.none { token -> fullLower.contains(token) }
        }
    }
}
