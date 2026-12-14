package com.enziidict.app.core.network

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.ConnectionPool
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideBaseOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectionPool(ConnectionPool(5, 5L, TimeUnit.MINUTES))
        .connectTimeout(12L, TimeUnit.SECONDS)
        .readTimeout(25L, TimeUnit.SECONDS)
        .writeTimeout(15L, TimeUnit.SECONDS)
        .build()
}

internal fun OkHttpClient.asGeminiPostExecutor(mediaType: MediaType): GeminiHttpExecutor =
    GeminiHttpExecutor { url, jsonBody ->
        val req = Request.Builder()
            .url(url)
            .post(jsonBody.toRequestBody(mediaType))
            .build()
        newCall(req).execute().use { resp ->
            HttpPostResponse(resp.code, resp.body?.string().orEmpty())
        }
    }

internal fun OkHttpClient.asOnlineGetExecutor(): OnlineHttpGetExecutor =
    OnlineHttpGetExecutor { url ->
        val req = Request.Builder()
            .url(url)
            .get()
            .build()
        newCall(req).execute().use { resp ->
            HttpPostResponse(
                statusCode = resp.code,
                body = resp.body?.string().orEmpty()
            )
        }
    }
