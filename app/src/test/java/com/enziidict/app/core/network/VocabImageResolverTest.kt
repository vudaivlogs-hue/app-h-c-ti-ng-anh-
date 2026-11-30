package com.enziidict.app.core.network

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class VocabImageResolverTest {

    private lateinit var context: Context
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("enzii_vocab_image_url_cache", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun `buildOptimizedQuery uses curated query or tailors single verbs`() {
        assertEquals(
            "red apple wooden desk",
            VocabImageResolver.buildOptimizedQuery("apple", "noun", "red apple, wooden desk!")
        )
        assertEquals(
            "run action",
            VocabImageResolver.buildOptimizedQuery("run", "verb", "")
        )
        assertEquals(
            "apple",
            VocabImageResolver.buildOptimizedQuery("apple", "noun", null)
        )
        assertEquals(
            "give up",
            VocabImageResolver.buildOptimizedQuery("give up", "phrasal verb", "")
        )
    }

    @Test
    fun `isUsableThumbnailUrl filters raster thumbnails and rejects logos or vectors`() {
        assertTrue(VocabImageResolver.isUsableThumbnailUrl("https://upload.wikimedia.org/wikipedia/commons/thumb/a/a1/Apple.jpg/320px-Apple.jpg"))
        assertTrue(VocabImageResolver.isUsableThumbnailUrl("https://example.org/photo.webp?w=400"))
        assertTrue(VocabImageResolver.isUsableThumbnailUrl("http://example.org/image.png"))

        assertFalse(VocabImageResolver.isUsableThumbnailUrl(null))
        assertFalse(VocabImageResolver.isUsableThumbnailUrl(""))
        assertFalse(VocabImageResolver.isUsableThumbnailUrl("https://upload.wikimedia.org/icon.svg"))
        assertFalse(VocabImageResolver.isUsableThumbnailUrl("https://upload.wikimedia.org/Flag_of_Vietnam.png"))
        assertFalse(VocabImageResolver.isUsableThumbnailUrl("https://upload.wikimedia.org/Wiktionary-logo.png"))
        assertFalse(VocabImageResolver.isUsableThumbnailUrl("https://example.org/doc.pdf"))
    }

    @Test
    fun `resolveImageUrl returns explicit url without making network calls`() = runTest {
        val networkCalls = AtomicInteger(0)
        val failingClient = OkHttpClient.Builder()
            .addInterceptor(Interceptor {
                networkCalls.incrementAndGet()
                throw IOException("Network should not be called")
            })
            .build()

        val resolver = VocabImageResolver(
            context = context,
            json = json,
            httpClient = failingClient,
            wikipediaSummaryBaseUrl = "https://en.wikipedia.org/api/rest_v1/page/summary",
            commonsApiBaseUrl = "https://commons.wikimedia.org/w/api.php"
        )

        val resolved = resolver.resolveImageUrl(
            word = "coffee",
            partOfSpeech = "noun",
            imageQuery = "cup of coffee",
            explicitImageUrl = "https://cdn.example.com/coffee.jpg"
        )
        assertEquals("https://cdn.example.com/coffee.jpg", resolved)
        assertEquals(0, networkCalls.get())
    }

    @Test
    fun `resolveImageUrl falls back to Wikimedia Commons and persists URL cache for offline reuse`() = runTest {
        val networkCalls = AtomicInteger(0)
        val mockClient = OkHttpClient.Builder()
            .addInterceptor(Interceptor { chain ->
                networkCalls.incrementAndGet()
                val reqUrl = chain.request().url.toString()
                val (code, bodyText) = when {
                    reqUrl.contains("en.wikipedia.org") -> {
                        200 to """{"type":"disambiguation","title":"Focus"}"""
                    }
                    reqUrl.contains("commons.wikimedia.org") -> {
                        200 to """
                            {
                              "query": {
                                "pages": {
                                  "10": {
                                    "imageinfo": [
                                      {"thumburl": "https://upload.wikimedia.org/wikipedia/commons/thumb/1/11/Study_lamp.jpg/640px-Study_lamp.jpg"}
                                    ]
                                  }
                                }
                              }
                            }
                        """.trimIndent()
                    }
                    else -> 404 to "{}"
                }
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(code)
                    .message("OK")
                    .body(bodyText.toResponseBody("application/json".toMediaType()))
                    .build()
            })
            .build()

        val onlineResolver = VocabImageResolver(
            context = context,
            json = json,
            httpClient = mockClient,
            wikipediaSummaryBaseUrl = "https://en.wikipedia.org/api/rest_v1/page/summary",
            commonsApiBaseUrl = "https://commons.wikimedia.org/w/api.php"
        )

        val expectedUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/1/11/Study_lamp.jpg/640px-Study_lamp.jpg"
        val first = onlineResolver.resolveImageUrl("focus", "noun", "focused study desk")
        assertEquals(expectedUrl, first)
        assertEquals(2, networkCalls.get())

        // A brand-new resolver while offline reads directly from SharedPreferences without hitting network
        val offlineCalls = AtomicInteger(0)
        val offlineClient = OkHttpClient.Builder()
            .addInterceptor(Interceptor {
                offlineCalls.incrementAndGet()
                throw IOException("Offline")
            })
            .build()
        val offlineResolver = VocabImageResolver(
            context = context,
            json = json,
            httpClient = offlineClient,
            wikipediaSummaryBaseUrl = "https://en.wikipedia.org/api/rest_v1/page/summary",
            commonsApiBaseUrl = "https://commons.wikimedia.org/w/api.php"
        )

        assertEquals(expectedUrl, offlineResolver.getCachedUrl("focus", "focused study desk"))
        assertEquals(expectedUrl, offlineResolver.resolveImageUrl("focus", "noun", "focused study desk"))
        assertEquals(0, offlineCalls.get())
    }

    @Test
    fun `resolveImageUrl returns null safely when offline and allows retry once back online`() = runTest {
        val offlineClient = OkHttpClient.Builder()
            .addInterceptor(Interceptor { throw IOException("No internet") })
            .build()
        val offlineResolver = VocabImageResolver(
            context = context,
            json = json,
            httpClient = offlineClient,
            wikipediaSummaryBaseUrl = "https://en.wikipedia.org/api/rest_v1/page/summary",
            commonsApiBaseUrl = "https://commons.wikimedia.org/w/api.php"
        )

        assertNull(offlineResolver.resolveImageUrl("banana", "noun", "yellow banana"))

        val wikiUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/8/8a/Banana.jpg/320px-Banana.jpg"
        val onlineClient = OkHttpClient.Builder()
            .addInterceptor(Interceptor { chain ->
                val bodyText = """{"type":"standard","thumbnail":{"source":"$wikiUrl"}}"""
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(bodyText.toResponseBody("application/json".toMediaType()))
                    .build()
            })
            .build()
        val recoveredResolver = VocabImageResolver(
            context = context,
            json = json,
            httpClient = onlineClient,
            wikipediaSummaryBaseUrl = "https://en.wikipedia.org/api/rest_v1/page/summary",
            commonsApiBaseUrl = "https://commons.wikimedia.org/w/api.php"
        )

        assertEquals(wikiUrl, recoveredResolver.resolveImageUrl("banana", "noun", "yellow banana"))
    }
}
