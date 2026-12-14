# Phiên 037: Tách riêng Luyện nghe & Luyện viết theo Lưới 8 Cấp độ (Room v10)

- **Ngày thực hiện**: 2026-12-14
- **Mục tiêu phiên**:
  1. Sửa triệt để luồng điều hướng từ `HomeScreen` / `MainActivity` để **Luyện nghe** mở đúng `ListeningScreen` và **Luyện viết** mở riêng `WritingScreen` (không đi vòng qua `ExamHubScreen`).
  2. Thiết kế màn hình đầu vào cho cả **Luyện nghe** và **Luyện viết** theo dạng **ô lưới 2 cột 8 cấp độ** (`A1`, `A2`, `B1`, `B2`, `C1`, `C2`, `IELTS`, `TOEIC`) tối giản, chỉ giữ tên/nhãn cấp độ và số bài/đề gọn nhẹ (tương đồng phong cách Flashcard).
  3. Hoàn thiện dữ liệu `listening_lessons.json` (16 bài, 2 bài/cấp độ) và tạo mới hoàn chỉnh phân hệ **Luyện viết** (`writing_prompts.json` 16 đề, Room **v10**, AI nhận xét BYOK + fallback offline/bài mẫu, đếm từ & lịch sử bài viết).

---

## 1. Các quyết định kỹ thuật chính

1. **Điều hướng độc lập trên `HomeScreen` & `MainActivity`**:
   - Bổ sung tham số `onOpenWriting: () -> Unit` cho `HomeScreen` và nối nút **"Luyện viết"** trực tiếp sang `onOpenWriting()` (giữ lưới kỹ năng chỉ hiển thị icon + tên chức năng).
   - Bổ sung trạng thái `showWritingScreen` (`rememberSaveable`), `BackHandler`, `topRouteKey`, nhánh `AnimatedContent` `"writing"` và callback `onOpenSettings` trong `MainActivity`.
2. **Lưới 8 cấp độ tối giản cho Luyện nghe & Luyện viết**:
   - Sử dụng lại chuẩn `VocabPackLevel` (`A1`, `A2`, `B1`, `B2`, `C1`, `C2`, `IELTS`, `TOEIC`) và `CefrPill` kết hợp màu nhấn đồng bộ Light/Dark Mode.
   - Bỏ dải `FilterChip` dài và các mô tả/slogan thừa ở màn chọn cấp độ; sử dụng `BackHandler` 2 tầng (`bài/đề chi tiết -> danh sách cấp độ -> lưới 8 cấp độ -> Home`).
   - Mở rộng `listening_lessons.json` từ 12 lên **16 bài** (thêm 4 bài cho `A2`, `B1`, `C2`, `TOEIC`) và giữ nguyên `level_group` song song `level_code` để tương thích ngược hoàn toàn.
3. **Phân hệ Luyện viết (`feature/writing`) & Room Schema v10**:
   - Thiết kế bảng `writing_submissions` (`WritingSubmissionEntity`, `WritingDao`, `MIGRATION_9_10`, index `idx_writing_submissions_prompt`) không dùng SQL `DEFAULT`; đồng bộ `scripts/build_dictionary_db.py` và build lại `app/src/main/assets/dictionary.db` (`33,701,888` bytes ≈ `32.14 MB`).
   - Xây dựng `writing_prompts.json` gồm 16 đề thực hành trải đều 8 cấp độ với `min_words`, bản dịch đề (`prompt_vi`), dàn ý 3 ý (`outline_vi`), từ khóa chạm để chèn (`keywords_en`) và bài mẫu (`sample_answer_en`).
   - Dùng `GeminiExamGraderService.evaluateProductiveSubmission` khi có Gemini API Key (AES-256 `SecureApiKeyStore`), tự động fallback chấm nhanh cục bộ + mở **Bài mẫu tham khảo** khi chưa có key hoặc mất mạng, đồng thời cộng XP qua `LearningProgressRepository.recordWritingCompleted` và phát SFX khi nộp bài.

---

## 2. Danh sách file đã thêm mới / chỉnh sửa

### Thêm mới
- `app/src/main/java/com/enziidict/app/data/local/entity/WritingSubmissionEntity.kt`
- `app/src/main/java/com/enziidict/app/data/local/dao/WritingDao.kt`
- `app/src/main/assets/writing_prompts.json`
- `app/src/main/java/com/enziidict/app/feature/writing/WritingModels.kt`
- `app/src/main/java/com/enziidict/app/feature/writing/WritingRepository.kt`
- `app/src/main/java/com/enziidict/app/feature/writing/WritingViewModel.kt`
- `app/src/main/java/com/enziidict/app/feature/writing/WritingComponents.kt`
- `app/src/main/java/com/enziidict/app/feature/writing/WritingScreen.kt`
- `app/src/test/java/com/enziidict/app/feature/writing/WritingModuleAndMigrationTest.kt`
- `app/schemas/com.enziidict.app.data.local.EnziiDatabase/10.json`
- `docs/sessions/037_tach-rieng-luyen-nghe-va-luyen-viet-luoi-8-cap-do.md`

### Chỉnh sửa
- `app/src/main/java/com/enziidict/app/data/local/EnziiDatabase.kt`, `EnziiDatabaseMigrations.kt`, `DatabaseModule.kt`
- `app/src/main/java/com/enziidict/app/core/database/LearningProgressRepository.kt`
- `scripts/build_dictionary_db.py` & `app/src/main/assets/dictionary.db`
- `app/src/main/assets/listening_lessons.json`
- `app/src/main/java/com/enziidict/app/feature/listening/ListeningModels.kt`, `ListeningViewModel.kt`, `ListeningComponents.kt`, `ListeningScreen.kt`
- `app/src/main/java/com/enziidict/app/feature/home/HomeScreen.kt`
- `app/src/main/java/com/enziidict/app/MainActivity.kt`
- 9 file test migration hiện có bổ sung `EnziiDatabaseMigrations.MIGRATION_9_10`
- `docs/PROJECT_STATE.md`

---

## 3. Kết quả kiểm thử & Build

- `python scripts/build_dictionary_db.py`:
  - `Built c:\O_D\app học tiếng anh\app\src\main\assets\dictionary.db with 113933 dictionary entries and 5 articles` (`33,701,888` bytes ≈ `32.14 MB`).
- `$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"; .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`:
  - Kết quả: **`BUILD SUCCESSFUL`** (4m 3s), **0** cảnh báo deprecated.
  - Kiểm thử đơn vị: **29 suites / 100 test cases đạt** (`0` lỗi, `0` bỏ qua).
  - APK Debug: `C:\Users\ADMIN\AppData\Local\Temp\EnziiDictBuild\app\outputs\apk\debug\app-debug.apk` (`113,535,016` bytes ≈ `108.28 MB`).
  - Schema Room `10.json`: đã sinh và khớp thành công (`app/schemas/com.enziidict.app.data.local.EnziiDatabase/10.json`).

---

## 4. Đầu việc tiếp theo

- Cài đặt và kiểm tra trực tiếp bản Debug local trên máy ảo Android (`emulator-5554`) cho cả **Luyện nghe** và **Luyện viết** ở Light/Dark Mode trước khi xác nhận commit/push và tạo tag Release.
