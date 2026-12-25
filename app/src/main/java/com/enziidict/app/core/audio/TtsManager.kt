package com.enziidict.app.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

enum class TtsAccent(val locale: Locale, val label: String) {
    UK(Locale.UK, "UK"),
    US(Locale.US, "US")
}

data class DeviceTtsVoice(
    val name: String,
    val labelVi: String,
    val localeTag: String
)

@Singleton
class TtsManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val completionCallbacks = ConcurrentHashMap<String, Pair<() -> Unit, (String) -> Unit>>()
    private val initLock = Any()
    private val pendingInitCallbacks = mutableListOf<Pair<() -> Unit, (String) -> Unit>>()
    private val audioManager = context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private var activeFocusRequest: AudioFocusRequest? = null

    @Volatile
    private var tts: TextToSpeech? = null

    @Volatile
    private var isReady: Boolean = false

    @Volatile
    private var isInitializing: Boolean = false

    private val audioFocusListener = AudioManager.OnAudioFocusChangeListener { change ->
        if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
            stop()
        }
    }

    private fun requestSpeechFocus() {
        val manager = audioManager ?: return
        if (activeFocusRequest == null) {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            activeFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(attrs)
                .setOnAudioFocusChangeListener(audioFocusListener)
                .build()
        }
        activeFocusRequest?.let { req ->
            runCatching { manager.requestAudioFocus(req) }
        }
    }

    private fun abandonSpeechFocus() {
        val manager = audioManager ?: return
        activeFocusRequest?.let { req ->
            runCatching { manager.abandonAudioFocusRequest(req) }
        }
    }

    private fun ensureInitialized(onReady: () -> Unit, onInitError: (String) -> Unit = {}) {
        val shouldCreate: Boolean
        synchronized(initLock) {
            if (tts != null && isReady) {
                shouldCreate = false
                mainHandler.post { onReady() }
                return
            }
            pendingInitCallbacks += onReady to onInitError
            if (isInitializing) {
                return
            }
            isInitializing = true
            shouldCreate = (tts == null)
        }

        if (shouldCreate) {
            tts = TextToSpeech(context) { status ->
                val succeeded = status == TextToSpeech.SUCCESS
                if (succeeded) {
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) = Unit

                        override fun onDone(utteranceId: String?) {
                            val cb = utteranceId?.let { completionCallbacks.remove(it) }
                            if (completionCallbacks.isEmpty()) {
                                abandonSpeechFocus()
                            }
                            if (cb != null) {
                                mainHandler.post { cb.first() }
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            val cb = utteranceId?.let { completionCallbacks.remove(it) }
                            if (completionCallbacks.isEmpty()) {
                                abandonSpeechFocus()
                            }
                            if (cb != null) {
                                mainHandler.post { cb.second("Lỗi phát giọng mẫu TTS.") }
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            val cb = utteranceId?.let { completionCallbacks.remove(it) }
                            if (completionCallbacks.isEmpty()) {
                                abandonSpeechFocus()
                            }
                            if (cb != null) {
                                mainHandler.post { cb.second("Lỗi phát giọng mẫu TTS (mã $errorCode).") }
                            }
                        }
                    })
                }
                val queued: List<Pair<() -> Unit, (String) -> Unit>>
                synchronized(initLock) {
                    isReady = succeeded
                    isInitializing = false
                    if (!succeeded) {
                        tts = null
                    }
                    queued = pendingInitCallbacks.toList()
                    pendingInitCallbacks.clear()
                }
                mainHandler.post {
                    queued.forEach { (readyCb, errCb) ->
                        if (succeeded) {
                            readyCb()
                        } else {
                            errCb("Thiết bị chưa sẵn sàng bộ đọc Text-to-Speech.")
                        }
                    }
                }
            }
        }
    }

    fun getAvailableEnglishVoices(onResult: (List<DeviceTtsVoice>) -> Unit) {
        ensureInitialized(
            onReady = {
                val engine = tts
                val voices = runCatching {
                    val all = engine?.voices.orEmpty()
                        .filter { v -> v.locale?.language.equals("en", ignoreCase = true) }
                        .sortedWith(
                            compareBy<android.speech.tts.Voice>(
                                { it.isNetworkConnectionRequired },
                                {
                                    when (it.locale?.country?.uppercase(Locale.ROOT)) {
                                        "US" -> 0
                                        "GB" -> 1
                                        "AU" -> 2
                                        "CA" -> 3
                                        else -> 4
                                    }
                                },
                                { it.name }
                            )
                        )
                        .take(12)

                    val regionCounter = mutableMapOf<String, Int>()
                    all.map { voice ->
                        val country = voice.locale?.country?.uppercase(Locale.ROOT).orEmpty()
                        val regionLabel = when (country) {
                            "US" -> "Anh - Mỹ"
                            "GB" -> "Anh - Anh"
                            "AU" -> "Anh - Úc"
                            "CA" -> "Anh - Canada"
                            "IN" -> "Anh - Ấn"
                            else -> "Tiếng Anh"
                        }
                        val count = (regionCounter[regionLabel] ?: 0) + 1
                        regionCounter[regionLabel] = count
                        val netTag = if (voice.isNetworkConnectionRequired) " · Online" else ""
                        DeviceTtsVoice(
                            name = voice.name,
                            labelVi = "$regionLabel (Giọng $count$netTag)",
                            localeTag = voice.locale?.toLanguageTag().orEmpty()
                        )
                    }
                }.getOrDefault(emptyList())
                onResult(voices)
            },
            onInitError = { onResult(emptyList()) }
        )
    }

    fun speak(
        text: String,
        accent: TtsAccent = TtsAccent.US,
        speechRate: Float = 1.0f,
        onDone: (() -> Unit)? = null,
        onError: ((String) -> Unit)? = null,
        voiceName: String? = null
    ) {
        if (text.isBlank()) {
            onDone?.invoke()
            return
        }
        ensureInitialized(
            onReady = {
                val engine = tts ?: return@ensureInitialized
                val utteranceId = "enzii_${System.nanoTime()}"
                completionCallbacks.clear()
                if (onDone != null || onError != null) {
                    completionCallbacks[utteranceId] = Pair(
                        onDone ?: {},
                        onError ?: {}
                    )
                }
                val matchedVoice = if (!voiceName.isNullOrBlank()) {
                    runCatching { engine.voices?.firstOrNull { it.name == voiceName } }.getOrNull()
                } else {
                    null
                }
                if (matchedVoice != null) {
                    engine.voice = matchedVoice
                } else {
                    engine.language = accent.locale
                }
                engine.setSpeechRate(speechRate)
                requestSpeechFocus()
                val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
                if (result == TextToSpeech.ERROR) {
                    completionCallbacks.remove(utteranceId)
                    abandonSpeechFocus()
                    onError?.invoke("Không thể phát giọng mẫu TTS.")
                }
            },
            onInitError = { msg -> onError?.invoke(msg) }
        )
    }

    fun speakWithLocale(
        text: String,
        locale: Locale,
        speechRate: Float = 1.0f,
        onDone: (() -> Unit)? = null,
        onError: ((String) -> Unit)? = null
    ) {
        if (text.isBlank()) {
            onDone?.invoke()
            return
        }
        ensureInitialized(
            onReady = {
                val engine = tts ?: run {
                    onDone?.invoke()
                    return@ensureInitialized
                }
                val avail = runCatching { engine.isLanguageAvailable(locale) }
                    .getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
                if (avail == TextToSpeech.LANG_MISSING_DATA || avail == TextToSpeech.LANG_NOT_SUPPORTED) {
                    onDone?.invoke()
                    return@ensureInitialized
                }
                val utteranceId = "enzii_loc_${System.nanoTime()}"
                completionCallbacks.clear()
                if (onDone != null || onError != null) {
                    completionCallbacks[utteranceId] = Pair(
                        onDone ?: {},
                        onError ?: {}
                    )
                }
                engine.language = locale
                engine.setSpeechRate(speechRate)
                requestSpeechFocus()
                val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
                if (result == TextToSpeech.ERROR) {
                    completionCallbacks.remove(utteranceId)
                    abandonSpeechFocus()
                    onDone?.invoke()
                }
            },
            onInitError = { onDone?.invoke() }
        )
    }

    fun stop() {
        completionCallbacks.clear()
        runCatching { tts?.stop() }
        abandonSpeechFocus()
    }

    fun shutdown() {
        completionCallbacks.clear()
        synchronized(initLock) {
            pendingInitCallbacks.clear()
            isInitializing = false
            isReady = false
        }
        runCatching { tts?.stop() }
        runCatching { tts?.shutdown() }
        tts = null
        abandonSpeechFocus()
    }
}
