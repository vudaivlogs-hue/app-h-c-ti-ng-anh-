# Phiên 030 — Nâng cấp Toàn diện Luyện nghe (`ListeningScreen`) & Ngữ pháp (`GrammarScreen`)

- **Ngày thực hiện**: 2026-12-02
- **Mục tiêu**: Xây dựng hai phân hệ học chuyên sâu trực quan, tương tác cao và lưu tiến độ thực tế trong Room (Schema v8), kết nối trực tiếp từ lưới 6 kỹ năng trên `HomeScreen`.

---

## 1. Các quyết định kỹ thuật & Thay đổi chính

### A. Tầng Dữ liệu Room v8 & Kho nội dung JSON
- **Entities & DAO mới**:
  - `SkillProgressEntities.kt`: thêm `ListeningProgressEntity` (`listening_progress` — lưu `comprehensionBestScore`, `dictationBestScore`, `completedComprehension`, `completedDictation`) và `GrammarProgressEntity` (`grammar_progress` — lưu `correctCount`, `totalExercises`, `bestScorePercent`, `isCompleted`).
  - `SkillProgressDao.kt`: cung cấp `Flow` quan sát & `upsert` cho cả hai bảng.
- **Database & Pre-packaged `dictionary.db`**:
  - Nâng `EnziiDatabase` lên `version = 8`, bổ sung `EnziiDatabaseMigrations.MIGRATION_7_8`, đăng ký vào `DatabaseModule` và bổ sung `MIGRATION_7_8` vào toàn bộ 7 file kiểm thử migration hiện có.
  - Đồng bộ `SCHEMA_SQL` trong `scripts/build_dictionary_db.py` (không dùng SQL `DEFAULT` lệch với Room) và chạy lại script tái tạo `app/src/main/assets/dictionary.db` (`113,933` từ, `5` bài đọc).
- **Progress XP**: Bổ sung `recordListeningCompleted(...)` và `recordGrammarCompleted(...)` trong `LearningProgressRepository.kt` để cộng XP và ghi nhận ngày học Streak.

### B. Phân hệ Luyện nghe (`feature/listening/` + `listening_lessons.json`)
- **Nội dung 4 nhóm trình độ**: Tạo `app/src/main/assets/listening_lessons.json` gồm 12 bài nghe thực tế chia đều cho `A1–A2`, `B1–B2`, `C1–C2` và `IELTS / TOEIC` (mỗi bài có hội thoại/bài nói nhiều câu kèm dịch tiếng Việt và bộ câu hỏi trắc nghiệm).
- **2 chế độ học**:
  - **Nghe hiểu (Comprehension)**: Nghe liên tục từng câu, làm trắc nghiệm và xem giải thích ngay khi chấm.
  - **Chép chính tả (Dictation)**: Nghe từng câu độc lập, gõ lại câu nghe được và dùng `PronunciationScorer.evaluateDetailed(...)` tô màu đối chiếu từng từ (Xanh = đúng, Vàng = sai chính tả/lệch, Đỏ = thiếu từ).
- **Trình phát TTS nâng cấp (`TtsManager.kt`)**:
  - Bổ sung `DeviceTtsVoice`, `getAvailableEnglishVoices(...)` và tham số `voiceName` trên `speak(...)` để chuyển đổi trực tiếp giữa các giọng đọc tiếng Anh khả dụng trên thiết bị (kèm fallback US/UK).
  - Thanh điều khiển Play/Pause, lùi 5s (quay lại câu trước/đầu câu), nghe lại câu hiện tại và tốc độ `0.75x / 1.0x / 1.25x`.
  - Bổ sung `DisposableEffect(lifecycleOwner)` (`ON_STOP` + `onDispose`) và `ViewModel.onCleared()` để dừng âm thanh an toàn.
- **Transcript tương tác & Lưu Flashcard**:
  - Bật/tắt Transcript kèm dịch tiếng Việt; chạm bất kỳ từ tiếng Anh nào mở `ModalBottomSheet` tra nghĩa/IPA từ `DictionaryRepository`, phát âm US/UK và lưu 1 chạm vào thư mục Flashcard chọn sẵn.

### C. Phân hệ Ngữ pháp (`feature/grammar/` + `grammar_topics.json` + `GeminiGrammarTutorService`)
- **Nội dung 7 nhóm trọng tâm**: Tạo `app/src/main/assets/grammar_topics.json` với 14 chủ điểm bao phủ *Các thì, Câu bị động, Câu điều kiện, Mệnh đề quan hệ, So sánh, Giới từ & Liên từ, Ngữ pháp TOEIC & IELTS*.
- **2 tab mượt mà**:
  - **Lý thuyết siêu gọn**: Tình huống sử dụng, khung **Công thức trọng tâm**, ví dụ song ngữ (có nút nghe TTS), và khung cảnh báo **Lỗi thường gặp (Sai ❌ vs. Đúng ✅)**.
  - **Thực hành tương tác 3 dạng**: Trắc nghiệm 4 lựa chọn (`MCQ`), Điền từ / Chia động từ (`FILL_BLANK` chuẩn hóa dấu cách & ngoặc nháy), và Chạm từ sắp xếp câu (`WORD_ORDER`).
- **Giải thích & Gia sư AI tùy chọn (`GeminiGrammarTutorService.kt`)**:
  - Hiển thị giải thích đúng/sai tức thì sau mỗi lượt trả lời.
  - Khi người dùng đã cấu hình API Key trong `SecureApiKeyStore`, bật nút **"Giải thích thêm với AI"** (kèm mẹo nhớ) và **"Sinh thêm câu luyện tập với AI"**; ẩn/nhắc nhẹ không gây phiền khi dùng offline.

### D. Kết nối Điều hướng (`HomeScreen` & `MainActivity`)
- Chuyển nút **Luyện nghe** trên lưới `HomeScreen` sang mở trực tiếp `ListeningScreen`.
- Chuyển nút **Ngữ pháp** trên lưới `HomeScreen` sang mở trực tiếp `GrammarScreen`.

---

## 2. Danh sách File đã Thêm / Chỉnh sửa

- **Thêm mới**:
  - `app/src/main/java/com/enziidict/app/data/local/entity/SkillProgressEntities.kt`
  - `app/src/main/java/com/enziidict/app/data/local/dao/SkillProgressDao.kt`
  - `app/src/main/assets/listening_lessons.json`
  - `app/src/main/assets/grammar_topics.json`
  - `app/src/main/java/com/enziidict/app/core/network/GeminiGrammarTutorService.kt`
  - `app/src/main/java/com/enziidict/app/feature/listening/ListeningModels.kt`
  - `app/src/main/java/com/enziidict/app/feature/listening/ListeningRepository.kt`
  - `app/src/main/java/com/enziidict/app/feature/listening/ListeningViewModel.kt`
  - `app/src/main/java/com/enziidict/app/feature/listening/ListeningScreen.kt`
  - `app/src/main/java/com/enziidict/app/feature/grammar/GrammarModels.kt`
  - `app/src/main/java/com/enziidict/app/feature/grammar/GrammarRepository.kt`
  - `app/src/main/java/com/enziidict/app/feature/grammar/GrammarViewModel.kt`
  - `app/src/main/java/com/enziidict/app/feature/grammar/GrammarScreen.kt`
  - `app/src/test/java/com/enziidict/app/data/local/ListeningAndGrammarModuleTest.kt`
  - `docs/sessions/030_luyen-nghe-va-ngu-phap.md`
- **Cập nhật**:
  - `EnziiDatabase.kt`, `EnziiDatabaseMigrations.kt`, `DatabaseModule.kt`, `LearningProgressRepository.kt`
  - `scripts/build_dictionary_db.py` & `app/src/main/assets/dictionary.db`
  - `app/src/main/java/com/enziidict/app/core/audio/TtsManager.kt`
  - `app/src/main/java/com/enziidict/app/feature/home/HomeScreen.kt`
  - `app/src/main/java/com/enziidict/app/MainActivity.kt`
  - 7 file test migration cũ (bổ sung `MIGRATION_7_8`) & `docs/PROJECT_STATE.md`

---

## 3. Kết quả Kiểm chứng Thực tế

- **Tạo lại `dictionary.db`**: `python scripts/build_dictionary_db.py` → `113933 dictionary entries and 5 articles` (kích thước `app/src/main/assets/dictionary.db`: `33,673,216` bytes).
- **Gradle Test & Build** (`.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`):
  - `BUILD SUCCESSFUL`
  - **24 suites / 82 tests — 0 Failures, 0 Errors, 0 Skipped** (bao gồm 4 test mới trong `ListeningAndGrammarModuleTest` kiểm chứng JSON `listening_lessons.json`, JSON `grammar_topics.json` đủ 7 nhóm & 3 dạng bài tập, Migration v7→v8 bảo toàn `exam_attempts` và lưu tiến độ Room, cùng `GeminiGrammarTutorService`).
  - Debug APK: `C:\Users\ADMIN\AppData\Local\Temp\EnziiDictBuild\app\outputs\apk\debug\app-debug.apk` (`107.08 MB`).
- **Cài đặt máy ảo**: Đã cài đặt thành công bản Debug APK lên `emulator-5554` (`adb -s emulator-5554 install -r`).

---

## 4. Việc cần làm tiếp ở phiên sau
- Người dùng test trực tiếp **Luyện nghe** và **Ngữ pháp** trên máy ảo `emulator-5554` trước khi xác nhận cho phép commit / push / tạo Release tag mới (`AGENTS.md`).
