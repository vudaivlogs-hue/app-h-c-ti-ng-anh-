# Phiên 035 — Gói B & C: Tối ưu Cuộn `LazyColumn`, Micro-SFX, Lịch sử Room v9 & Tách UI Component

> **Ngày**: 2026-12-06  
> **Mục tiêu**: Triển khai hoàn chỉnh Gói B (hiệu năng cuộn, hiệu ứng âm thanh phản hồi học tập, lịch sử tra từ & dịch offline) và Gói C (loại bỏ trùng lặp `WordLookupBottomSheet`, tách 6 file `*Screen.kt` cỡ lớn thành các file thành phần gọn gàng).

---

## 1. Các Quyết định Kỹ thuật

1. **Chuyển danh sách dài sang `LazyColumn` có `key` ổn định (Gói B1)**:
   - `ExamRunnerScreen`: chuyển vùng câu hỏi và các phần thi từ `Column.verticalScroll(...)` sang `LazyColumn` với `key` riêng cho banner cảnh báo giờ, kết quả, lỗi và từng `ExamSection`.
   - `GrammarScreen` (`GrammarPracticeTab`): chuyển danh sách câu hỏi thực hành sang `LazyColumn` + `itemsIndexed(key = { _, ex -> ex.id })`.
   - `ListeningScreen` (`ListeningLessonWorkspace`): chuyển toàn bộ workspace sang `LazyColumn`, tách header Transcript và render từng dòng transcript qua `itemsIndexed` khi bật `showTranscript` để tránh compose đồng loạt cả bài nghe dài.

2. **Hiệu ứng Âm thanh Học tập Micro-SFX (`EnziiSoundEffects`, Gói B2)**:
   - Tạo [EnziiSoundEffects.kt](../../app/src/main/java/com/enziidict/app/core/audio/EnziiSoundEffects.kt): tổng hợp sóng âm sine PCM 16-bit (`22050 Hz`) trong bộ nhớ (`EnziiToneSynthesizer`) với đường bao mượt cho 4 trạng thái `CORRECT` (C5-E5-G5), `WRONG` (Eb4-C4), `FLIP` (740Hz ngắn) và `COMPLETE` (C5-E5-G5-C6). Không làm phình APK vì không cần nhúng file `.mp3`/`.wav`.
   - Phát bất đồng bộ trên `CoroutineScope(Dispatchers.Default)` bằng `AudioTrack` (`MODE_STATIC`, `USAGE_ASSISTANCE_SONIFICATION`) và tự dọn tài nguyên sau phát, bọc `runCatching` an toàn trên JVM/Robolectric.
   - Bổ sung `soundEffectsEnabled` vào `UserSettings` / [SettingsDataStore.kt](../../app/src/main/java/com/enziidict/app/core/network/SettingsDataStore.kt), cung cấp `LocalSoundEffectsEnabled` tại [MainActivity.kt](../../app/src/main/java/com/enziidict/app/MainActivity.kt), thêm công tắc bật/tắt trong [SettingsComponents.kt](../../app/src/main/java/com/enziidict/app/feature/settings/SettingsComponents.kt), và gắn vào `FlashcardScreen`, `GrammarScreen`, `ListeningScreen`, `ExamRunnerScreen`.

3. **Lịch sử Tra từ điển & Lịch sử Dịch (Room v9, Gói B3)**:
   - Thêm [LookupHistoryEntity.kt](../../app/src/main/java/com/enziidict/app/data/local/entity/LookupHistoryEntity.kt) (`lookup_history`, khóa chính `word_normalized` + index `idx_lookup_history_time`), [TranslationHistoryEntity.kt](../../app/src/main/java/com/enziidict/app/data/local/entity/TranslationHistoryEntity.kt) (`translation_history` + index `idx_translation_history_time`), và [HistoryDao.kt](../../app/src/main/java/com/enziidict/app/data/local/dao/HistoryDao.kt).
   - Nâng [EnziiDatabase.kt](../../app/src/main/java/com/enziidict/app/data/local/EnziiDatabase.kt) lên `version = 9`, thêm `MIGRATION_8_9` vào [EnziiDatabaseMigrations.kt](../../app/src/main/java/com/enziidict/app/data/local/EnziiDatabaseMigrations.kt) & [DatabaseModule.kt](../../app/src/main/java/com/enziidict/app/data/local/DatabaseModule.kt), đồng bộ `SCHEMA_SQL` trong [build_dictionary_db.py](../../scripts/build_dictionary_db.py) và chạy rebuild `assets/dictionary.db` (`113.933` mục từ).
   - Cập nhật 8 file test migration hiện có để bổ sung `MIGRATION_8_9`.
   - Nối **Tra gần đây** (dải `InputChip` cuộn ngang + nút xóa từng từ/xóa hết) vào `DictionaryViewModel` & `DictionaryScreen`; nối **Lịch sử dịch** (hỗ trợ cả ML Kit Offline lẫn Gemini AI, chạm khôi phục 1 chạm, tự giới hạn 40 bản ghi gần nhất) vào `TranslateViewModel` & `TranslateScreen`.

4. **Gom Shared BottomSheet & Tách 6 Màn hình Cỡ lớn (Gói C)**:
   - Tạo [SharedWordLookupBottomSheet.kt](../../app/src/main/java/com/enziidict/app/ui/components/SharedWordLookupBottomSheet.kt) dùng chung cho cả `ReadingScreen` và `ListeningScreen`, loại bỏ 2 bản cài đặt trùng lặp.
   - Tách 6 màn hình lớn sang cặp `*Screen.kt` + `*Components.kt` (`internal` trong cùng package):
     - `ListeningScreen.kt` (`495` dòng) + `ListeningComponents.kt` (`764` dòng)
     - `FlashcardScreen.kt` (`505` dòng) + `FlashcardComponents.kt` (`842` dòng)
     - `ShadowingScreen.kt` (`877` dòng) + `ShadowingComponents.kt` (`272` dòng)
     - `SettingsScreen.kt` (`196` dòng) + `SettingsComponents.kt` (`1.077` dòng)
     - `GrammarScreen.kt` (`752` dòng) + `GrammarComponents.kt` (`403` dòng)
     - `ExamRunnerScreen.kt` (`443` dòng) + `ExamRunnerComponents.kt` (`550` dòng)

---

## 2. Danh sách File Đã Thêm / Sửa chính

- **Thêm mới**:
  - `app/src/main/java/com/enziidict/app/core/audio/EnziiSoundEffects.kt`
  - `app/src/main/java/com/enziidict/app/data/local/entity/LookupHistoryEntity.kt`
  - `app/src/main/java/com/enziidict/app/data/local/entity/TranslationHistoryEntity.kt`
  - `app/src/main/java/com/enziidict/app/data/local/dao/HistoryDao.kt`
  - `app/src/main/java/com/enziidict/app/ui/components/SharedWordLookupBottomSheet.kt`
  - `app/src/main/java/com/enziidict/app/feature/listening/ListeningComponents.kt`
  - `app/src/main/java/com/enziidict/app/feature/srs/FlashcardComponents.kt`
  - `app/src/main/java/com/enziidict/app/feature/shadowing/ShadowingComponents.kt`
  - `app/src/main/java/com/enziidict/app/feature/settings/SettingsComponents.kt`
  - `app/src/main/java/com/enziidict/app/feature/grammar/GrammarComponents.kt`
  - `app/src/main/java/com/enziidict/app/feature/exam/ExamRunnerComponents.kt`
  - `app/src/test/java/com/enziidict/app/core/audio/EnziiSoundEffectsTest.kt`
  - `app/src/test/java/com/enziidict/app/data/local/HistoryDaoAndMigrationTest.kt`
  - `app/schemas/com.enziidict.app.data.local.EnziiDatabase/9.json`
- **Cập nhật**:
  - `EnziiDatabase.kt`, `EnziiDatabaseMigrations.kt`, `DatabaseModule.kt`, `scripts/build_dictionary_db.py`, `app/src/main/assets/dictionary.db`
  - `SettingsDataStore.kt`, `MainActivity.kt`, `SettingsViewModel.kt`, `SettingsScreen.kt`
  - `DictionaryViewModel.kt`, `DictionaryScreen.kt`, `TranslateViewModel.kt`, `TranslateScreen.kt`
  - `ReadingScreen.kt`, `ListeningScreen.kt`, `FlashcardScreen.kt`, `ShadowingScreen.kt`, `GrammarScreen.kt`, `ExamRunnerScreen.kt`
  - 8 file test migration (`AchievementsMigrationAndLogicTest`, `ExamHubMigrationAndBankTest`, `FocusLockMigrationAndPolicyTest`, `LargeDictionaryPackTest`, `ListeningAndGrammarModuleTest`, `StudyProgressMigrationAndLogicTest`, `VocabPacksMigrationAndSeedTest`, `WordFolderMigrationTest`)

---

## 3. Kết quả Kiểm thử & Build

Lệnh xác minh sau chỉnh sửa cuối cùng:
```powershell
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain
```

- **Kết quả**: `BUILD SUCCESSFUL`
- **Unit & Robolectric Tests**: **27 suites / 93 tests — 0 failures, 0 errors, 0 skipped** (gồm 3 test mới trong `EnziiSoundEffectsTest` và `HistoryDaoAndMigrationTest`).
- **Compiler / Deprecation Warnings**: 0 warnings.
- **Room Schema**: `app/schemas/com.enziidict.app.data.local.EnziiDatabase/9.json` tạo & xác thực khớp hoàn toàn; `dictionary.db` = `33,693,696` bytes (`32.13 MB`).
- **Debug APK**: `117,067,760` bytes (`111.64 MB`) tại `C:\Users\ADMIN\AppData\Local\Temp\EnziiDictBuild\app\outputs\apk\debug\app-debug.apk`.

---

## 4. Đầu việc Còn tồn đọng

- Chưa commit, push lên `origin/main` hay tạo tag Release theo quy định trong `AGENTS.md`. Chờ người dùng cài bản Debug local để kiểm thử toàn bộ luồng phiên `033`–`035` trước khi phát hành.
