# Phiên 034 — Triển khai Gói A (Tối ưu Hiệu năng, Điều hướng, Dark Mode, Network & TTS) & Lược gọn Giao diện

- **Ngày thực hiện**: 2026-12-06
- **Mục tiêu**: Nâng cấp nền tảng vận hành cho Enzii Dict theo **Gói A** từ báo cáo review toàn dự án (Edge-to-Edge, `BackHandler` toàn app + màn hình con, giữ trạng thái xoay màn hình, bộ màu thích ứng Dark/Light Mode, `OkHttpClient` singleton, gỡ Retrofit thừa, hàng đợi khởi tạo & `AudioFocus` cho `TtsManager`, khử cấp phát `Path` trong `Canvas` chú Dúi, sửa sạch 3 cảnh báo deprecated) đồng thời lược gọn các chú thích/mô tả dài dòng trên giao diện.

---

## 1. Các thay đổi kỹ thuật chính (Gói A)

### A. Edge-to-Edge, `BackHandler`, Lưu trạng thái & Splash mượt (`MainActivity.kt`, `DuiMascotView.kt`)
- Bật `enableEdgeToEdge(statusBarStyle, navigationBarStyle)` tự động đổi sáng/tối đồng bộ theo `isDark`, thêm `.systemBarsPadding()` cho `EnziiSplashOverlay` và rút gọn thời lượng chào còn `1,150ms`.
- Chuyển các cờ màn hình (`showSplash`, `currentTab`, `showSettingsScreen`, `showFocusLockScreen`, `showReadingScreen`, `showListeningScreen`, `showGrammarScreen`, `showShadowingScreen`, `showLearningSummaryScreen`, `showExamHubScreen`, `showOnboardingScreen`, `autoStartSrsDueReview`) sang `rememberSaveable` để không bị mất màn đang mở hoặc phát lại Splash khi xoay màn hình.
- Thêm `BackHandler` tập trung trong `MainActivity` (lùi màn hình phụ về Trang chủ thay vì thoát thẳng app) và `BackHandler` lồng bên trong 5 màn hình con (`GrammarScreen`, `ListeningScreen`, `ReadingScreen`, `FlashcardScreen`, `ExamRunnerScreen` có xác nhận thoát khi đang làm bài thi).
- Bọc chuyển đổi route cấp cao bằng `AnimatedContent` (fade + scale nhẹ `180ms / 120ms`).
- Thêm `AppUpdateManager.checkLatestReleaseIfDue(...)` giới hạn tần suất kiểm tra bản cập nhật lúc khởi động (`6 giờ/lần` lưu qua `SharedPreferences`, giữ `checkLatestRelease()` kiểm tra trực tiếp cho nút thủ công trong Cài đặt).

### B. Bộ màu Trạng thái Thích ứng Light & Dark Mode (`Color.kt`, `Theme.kt`)
- Định nghĩa `EnziiSemanticColors` (`successContainer/onSuccessContainer`, `warningContainer/onWarningContainer`, `errorSoftContainer/onErrorSoftContainer`) qua `LocalEnziiSemanticColors` & `EnziiTheme.semanticColors`.
- Thay toàn bộ màu nền pastel sáng gắn cứng (`0xFFD8F5E3`, `0xFFD5F2DC`, `0xFFDCFCE7`, `0xFFFEF3C7`, `0xFFFEE2E2`) sang `EnziiTheme.semanticColors` ở `StructuredSpeakingFeedbackCard`, `HomeScreen`, `ShadowingScreen`, `ExamHubScreen`, `ExamRunnerScreen`, `GrammarScreen`, `ListeningScreen` và `FocusLockScreen` giúp dịu mắt và đủ tương phản khi bật Dark Mode.

### C. Gom `OkHttpClient` Singleton & Dọn Dependencies (`NetworkModule.kt`, `build.gradle.kts`)
- Tạo `NetworkModule` (`@Singleton OkHttpClient` với `ConnectionPool(5, 5L, MINUTES)`) kèm extension helper `asGeminiPostExecutor` / `asOnlineGetExecutor`.
- Tiêm chung `baseHttpClient` (dùng `.newBuilder()` khi cần timeout riêng) vào `EnziiApplication`, `AppUpdateManager`, `VocabImageResolver`, `OnlineDictionaryRepository`, `GeminiModelCatalogService`, `GeminiGrammarService`, `GeminiGrammarTutorService`, `GeminiExamGraderService`, `GeminiShadowingCoachService`, `GeminiSpeakingTurnService`, `GeminiLiveClient` và `SpeakingEvaluationService`.
- Gỡ 3 dependency thừa trong `app/build.gradle.kts`: `retrofit`, `retrofit-kotlinx-serialization`, `okhttp-logging`.

### D. Tối ưu Âm thanh TTS & Vẽ `Canvas` Chú Dúi (`TtsManager.kt`, `DuiVectorCharacter.kt`, `DuiMascotView.kt`)
- `TtsManager`: thêm `initLock` + hàng đợi `pendingInitCallbacks` để không rớt yêu cầu khi nhiều chỗ gọi TTS lúc đang khởi tạo dở; tích hợp `AudioFocusRequest` (`AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`, `USAGE_ASSISTANT`, `CONTENT_TYPE_SPEECH`) tự xin/trả focus âm thanh khi đọc, dừng hoặc tắt.
- `DuiMascotView`: tự động tạm dừng animation khi vòng đời về `ON_STOP` để tiết kiệm pin/GPU.
- `DuiVectorCharacter` & `MascotVectorAccentOverlay`: tái sử dụng các đối tượng `Path` bằng `remember { ... }` + `.reset()`, loại bỏ cấp phát `Path()` mới mỗi khung hình 60/120fps.

### E. Xử lý 0 Cảnh báo Biên dịch & Lược gọn Chú thích Giao diện
- Sửa 3 cảnh báo deprecated: chuyển `LocalLifecycleOwner` sang `androidx.lifecycle.compose.LocalLifecycleOwner` ở `GrammarScreen.kt` & `ListeningScreen.kt`; chuyển `Icons.Default.Assignment` sang `Icons.AutoMirrored.Filled.Assignment` ở `ExamHubScreen.kt`.
- Lược gọn các câu chú thích dài dòng dư thừa trên `SettingsScreen`, `ReadingScreen`, `FocusLockScreen`, `GrammarScreen`, `ListeningScreen`, `DictionaryScreen`, `TranslateScreen`, `SpeakingScreen`, `OnboardingScreen`, `ExamHubScreen` và `DuiMascotView` (Splash).

---

## 2. Danh sách File đã Thêm / Cập nhật

- **Thêm mới**:
  - `app/src/main/java/com/enziidict/app/core/network/NetworkModule.kt`
  - `docs/sessions/034_toi-uu-hieu-nang-va-gon-giao-dien.md`
- **Cập nhật**:
  - `app/build.gradle.kts`
  - `app/src/main/java/com/enziidict/app/EnziiApplication.kt`
  - `app/src/main/java/com/enziidict/app/MainActivity.kt`
  - `app/src/main/java/com/enziidict/app/ui/theme/Color.kt` & `Theme.kt`
  - `app/src/main/java/com/enziidict/app/ui/components/DuiMascotView.kt`, `DuiVectorCharacter.kt`, `StructuredSpeakingFeedbackCard.kt`
  - `app/src/main/java/com/enziidict/app/core/audio/TtsManager.kt`
  - `app/src/main/java/com/enziidict/app/core/network/AppUpdateManager.kt`, `VocabImageResolver.kt`, `OnlineDictionaryRepository.kt`, `GeminiModelCatalogService.kt`, `GeminiGrammarService.kt`, `GeminiGrammarTutorService.kt`, `GeminiExamGraderService.kt`, `GeminiShadowingCoachService.kt`, `GeminiSpeakingTurnService.kt`, `GeminiLiveClient.kt`, `SpeakingEvaluationService.kt`
  - Các màn hình: `HomeScreen.kt`, `SettingsScreen.kt`, `GrammarScreen.kt`, `ListeningScreen.kt`, `ReadingScreen.kt`, `ExamHubScreen.kt`, `ExamRunnerScreen.kt`, `FlashcardScreen.kt`, `FocusLockScreen.kt`, `DictionaryScreen.kt`, `TranslateScreen.kt`, `SpeakingScreen.kt`, `ShadowingScreen.kt`, `OnboardingScreen.kt`
  - Unit tests: `AppUpdateManagerTest.kt`, `DuiMascotMotionTest.kt`, `GeminiModelDiscoveryAndLiveProtocolTest.kt`
  - `docs/PROJECT_STATE.md`

---

## 3. Kết quả Kiểm chứng Thực tế

- **Gradle Build & Test** (`.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`):
  - `BUILD SUCCESSFUL` — **0 lỗi biên dịch, 0 cảnh báo deprecated Kotlin**.
  - **25 suites / 90 tests — 0 Failures, 0 Errors, 0 Skipped** (bổ sung test `checkLatestReleaseIfDue` throttle và `LightSemanticColors` vs `DarkSemanticColors`).
  - Debug APK: `C:\Users\ADMIN\AppData\Local\Temp\EnziiDictBuild\app\outputs\apk\debug\app-debug.apk` (`98.94 MB`).

---

## 4. Việc cần làm tiếp ở phiên sau
- Người dùng test bản Debug APK mới trên máy ảo / điện thoại thật (thao tác vuốt Back ở mọi màn hình, Dark/Light Mode ở Ngữ pháp/Nghe/Thi thử/Focus Lock, đọc TTS khi đang phát nhạc và kiểm tra giao diện đã lược gọn) trước khi yêu cầu commit/push lên Git (`AGENTS.md`).
- Nếu muốn làm tiếp **Gói B** sau khi test ổn: chuyển `ExamRunner` / `Grammar` / `Listening` sang `LazyColumn`, bổ sung Micro-SFX đúng/sai/lật thẻ và Lịch sử Tra từ/Dịch.
