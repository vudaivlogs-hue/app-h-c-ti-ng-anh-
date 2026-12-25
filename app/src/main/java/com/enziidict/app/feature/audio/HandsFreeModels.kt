package com.enziidict.app.feature.audio

enum class HandsFreeSource(val labelVi: String) {
    SRS_DUE("Từ đến hạn"),
    ALL_SAVED("Tất cả đã lưu"),
    VOCAB_LEVEL("Theo cấp độ"),
    LISTENING("Bài nghe")
}

enum class HandsFreeStep(val labelVi: String) {
    IDLE("Sẵn sàng"),
    SPEAKING_EN("Đọc tiếng Anh"),
    PAUSING("Nghỉ để nhớ"),
    SPEAKING_VI("Đọc nghĩa tiếng Việt"),
    SPEAKING_EXAMPLE("Đọc ví dụ")
}

data class HandsFreeQueueItem(
    val id: String,
    val titleEn: String,
    val subtitleIpa: String = "",
    val meaningVi: String = "",
    val exampleEn: String = "",
    val sourceLabel: String = ""
)

data class HandsFreeConfig(
    val speechRate: Float = 0.9f,
    val pauseSeconds: Float = 2.5f,
    val speakVietnamese: Boolean = true,
    val speakExample: Boolean = true,
    val repeatEach: Int = 1,
    val loopPlaylist: Boolean = true,
    val sleepTimerMinutes: Int = 0
)

data class HandsFreePlaybackState(
    val queue: List<HandsFreeQueueItem> = emptyList(),
    val currentIndex: Int = 0,
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val currentStep: HandsFreeStep = HandsFreeStep.IDLE,
    val config: HandsFreeConfig = HandsFreeConfig(),
    val sleepEndsAtMillis: Long = 0L,
    val statusNote: String? = null
) {
    val currentItem: HandsFreeQueueItem?
        get() = queue.getOrNull(currentIndex)
}
