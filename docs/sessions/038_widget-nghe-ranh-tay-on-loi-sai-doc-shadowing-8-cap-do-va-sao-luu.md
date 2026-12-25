# Phiên 038: Widget Chú Dúi, Nghe Rảnh Tay, Sổ Tay Lỗi Sai (Room v11), Đọc/Shadowing 8 Cấp Độ & Sao Lưu Offline

- **Ngày thực hiện**: 2026-12-26
- **Mục tiêu phiên**: Triển khai đầy đủ cả 5 đề xuất nâng cấp thực tế để người dùng trải nghiệm trực tiếp trên thiết bị:
  1. Android Home Screen Widget hiển thị chú Dúi + Streak + từ vựng mỗi ngày.
  2. Chế độ **Nghe rảnh tay** (Audio / Commute Mode) chạy nền với điều khiển thông báo.
  3. **Sổ tay lỗi sai thông minh** (Room **v11**) tự động gom lỗi từ Flashcard, Ngữ pháp, Nghe & Shadowing.
  4. Đồng bộ **lưới 8 cấp độ** (`A1–C2`, `IELTS`, `TOEIC`) cho **Đọc song ngữ** (kèm dán văn bản / tạo bài bằng AI) và **Shadowing** (kèm phân tích âm cuối).
  5. **Sao lưu & Khôi phục offline** qua file `.json` trong Cài đặt (không xuất API Key).

---

## 1. Các quyết định kỹ thuật chính

1. **Room v11 (`mistake_items`) & Sổ tay lỗi sai liên kỹ năng**:
   - Tạo `MistakeItemEntity`, `MistakeDao`, `MIGRATION_10_11` (không dùng SQL `DEFAULT`), đồng bộ `scripts/build_dictionary_db.py` và rebuild `app/src/main/assets/dictionary.db` (`33,718,272` bytes ≈ `32.16 MB`).
   - Tự động bắt lỗi từ `SrsViewModel`, `GrammarViewModel`, `ListeningViewModel` (`q.promptEn` & dictation `< 75%`) và `ShadowingViewModel` (top 2 `trickyWords`).
   - Trả lời đúng **2 lần liên tiếp** tự động đánh dấu đã xử lý (`isResolved = true`) và cộng `+10 XP` qua `LearningProgressRepository.recordMistakeReviewed`.
2. **Home Screen Widget (`widget/`)**:
   - `EnziiWordWidgetProvider` dùng Hilt `@EntryPoint` + `goAsync()` đọc an toàn từ `SavedWordDao`, `DictionaryDao`, `StudyProgressDao`.
   - Đổi biểu cảm chú Dúi qua `EnziiWidgetDataHelper`, hỗ trợ Light/Dark (`values/colors.xml`, `values-night/colors.xml`), nút **"Ôn ngay"** và broadcast đổi từ `ACTION_NEXT_WORD`.
3. **Nghe rảnh tay (`feature/audio/`)**:
   - Mở rộng `TtsManager.speakWithLocale` hỗ trợ tiếng Việt có kiểm tra `isLanguageAvailable` an toàn.
   - `HandsFreeAudioService` khai báo `foregroundServiceType="mediaPlayback"` với nút điều khiển `Trước / Phát-Tạm dừng / Sau / Dừng` và hẹn giờ ngủ.
4. **Đọc song ngữ & Shadowing 8 cấp độ**:
   - Tạo `reading_articles.json` (**16 bài**, 2 bài/cấp độ), `ReadingRepository.ensureSeeded()`, `GeminiReadingGeneratorService`, và hộp thoại tạo bài đọc (dán văn bản tự dịch ML Kit hoặc AI Gemini).
   - Tạo `shadowing_packs.json` (**24 câu**, 3 câu/cấp độ), `ShadowingRepository`, bổ sung `PronunciationScorer.detectEndingSoundIssues` & `EndingSoundCoachSection`. Giữ `RecordingWaveBar` sẵn có trong `ShadowingComponents.kt`.
5. **Sao lưu & Khôi phục Offline (`core/backup/EnziiBackupManager.kt`)**:
   - Dùng `kotlinx.serialization.json.Json` + `database.withTransaction` xuất/nhập thư mục, từ đã lưu (SM-2, `easeFactor: Double`), streak, nhật ký học, huy hiệu, tiến độ nghe/ngữ pháp, bài viết, đề thi, lỗi sai và bài đọc tự tạo — **tuyệt đối không xuất Gemini API Key**.

---

## 2. Kết quả kiểm thử & Build

- `python scripts/build_dictionary_db.py`: **`113,933` mục từ & `5` bài đọc gốc** (`33,718,272` bytes ≈ `32.16 MB`).
- `$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"; .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`:
  - **`BUILD SUCCESSFUL`** (5m 49s), **0 cảnh báo**.
  - **32 suites / 107 test cases đạt** (`0` lỗi, `0` bỏ qua).
  - Đã sinh schema Room `app/schemas/com.enziidict.app.data.local.EnziiDatabase/11.json`.
  - Debug APK: `%TEMP%\EnziiDictBuild\app\outputs\apk\debug\app-debug.apk` (`100,639,872` bytes ≈ `95.98 MB`).

---

## 3. Đầu việc tiếp theo

- Cài đặt và trải nghiệm bản Debug local trên máy ảo Android / điện thoại thật trước khi xác nhận commit, push và gắn tag Release mới (`v0.11.0`).
