# Phiên 040: Chạy Đêm `N1`–`N5` — Mở Rộng Nội Dung, Dark Mode, Unit Test & Vòng Đời TTS

- **Ngày thực hiện**: 2026-12-29
- **Mục tiêu phiên**: Thực hiện trọn bộ `N1`–`N5` trong `docs/NIGHT_QUEUE.md` (giữ `N6` trống), tuân thủ nguyên tắc khóa gu & vùng cấm (không `git commit`/`push`/tag Release).

---

## 1. Hạng mục đã hoàn thành

- **`N1`**: Mở rộng `listening_lessons.json` (`16 → 24` bài, đổi ID trùng `list_exam_toeic_p3` thành `list_exam_toeic_catering`) và `writing_prompts.json` (`16 → 24` đề); cập nhật `WritingModuleAndMigrationTest.kt`.
- **`N2`**: Mở rộng `reading_articles.json` (`16 → 24` bài) và `shadowing_packs.json` (`24 → 40` câu ưu tiên âm cuối `-s/-es/-ed/-t/-d/-k/-p`); cập nhật `ReadingAndShadowingPacksTest.kt`.
- **`N3`**: Chuẩn hóa màu Dark/Light Mode tại `LearningSummaryScreen.kt` (bổ sung import `EnziiTheme`), `SessionRecapComponents.kt`, `FocusLockScreen.kt` và `FlashcardComponents.kt` (`Hard`/`Easy`).
- **`N4`**: Tạo `app/src/test/java/com/enziidict/app/feature/srs/NightAuditCoreFlowsTest.kt` (Flashcard lật tùy chọn không log lỗi sai khi bỏ trống, `HandsFreePlaybackController`, `ListeningTranscriptHelper`, `WritingPrompt` & `WritingTextHelper`).
- **`N5`**: Bổ sung `stopSpeaking()`/`onCleared()`/`DisposableEffect(ON_STOP, onDispose)` cho `ReadingViewModel`/`ReadingScreen`, `onCleared()` dừng TTS cho `SrsViewModel`, `key = { it.code }` cho `GrammarComponents.kt`; xác nhận **0** log rò rỉ API Key.

---

## 2. Kết quả kiểm thử & Build

- `$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"; .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`:
  - **`BUILD SUCCESSFUL`** (1m 18s), **0** cảnh báo biên dịch.
  - **33 suites / 111 test cases đạt** (`0` lỗi, `0` bỏ qua).
  - APK Debug: `%TEMP%\EnziiDictBuild\app\outputs\apk\debug\app-debug.apk` (`101,008,713` bytes ≈ `96.33 MB`).

---

## 3. Đầu việc tiếp theo

- Kiểm tra nhanh theo checklist trong `docs/NIGHT_REPORT.md` và xác nhận trước khi commit/push hoặc gắn tag Release mới (`v0.12.0`).
