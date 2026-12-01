# Phiên 027 — Phân hệ Luyện thi (Exam Hub & Mock Tests)

- **Ngày thực hiện**: 2026-12-02
- **Mục tiêu**: Thiết kế và triển khai hoàn chỉnh phân hệ **Luyện thi (`ExamHubScreen`, `ExamInfoBottomSheet`, `ExamRunnerScreen`)** cho **Enzii Dict**, hỗ trợ 4 nhóm cấp độ/kỳ thi (`A1–B1`, `B2–C2`, `IELTS`, `TOEIC`), 4 kỹ năng (`Reading`, `Listening`, `Writing`, `Speaking`), danh sách **50 bài test/kỹ năng**, chế độ **Mini Test** & **Full Test**, đồng hồ thời gian chuẩn quốc tế, chấm điểm AI Writing/Speaking (kèm fallback offline), lưu lịch sử vào Room v7 và Popup/Thẻ nổi trên `HomeScreen`.

---

## 1. Quyết định Kỹ thuật & Thay đổi Chính

1. **Room Schema v7 (`exam_attempts`) + Đồng bộ `dictionary.db`**:
   - Tạo `ExamAttemptEntity` & `ExamAttemptDao` (`data/local/entity/ExamAttemptEntity.kt`, `data/local/dao/ExamAttemptDao.kt`) với 2 index (`idx_exam_attempts_lookup`, `idx_exam_attempts_key`) lưu điểm/band, thời gian làm bài và tóm tắt nhận xét AI.
   - Nâng `EnziiDatabase` lên `version = 7`, bổ sung `MIGRATION_6_7` trong `EnziiDatabaseMigrations.kt`, cung cấp `ExamAttemptDao` trong `DatabaseModule.kt`, đồng bộ `scripts/build_dictionary_db.py` và build lại `app/src/main/assets/dictionary.db` (`113,933` mục từ).
2. **Mô hình Kỳ thi, Thời gian Chuẩn Quốc tế & Ngân hàng 50 đề (`ExamModels.kt`, `ExamBankGenerator.kt`)**:
   - `ExamTrack`: `A1–B1`, `B2–C2`, `IELTS`, `TOEIC` (dạng enum dễ mở rộng, ánh xạ mặc định từ mục tiêu Onboarding của người dùng).
   - `ExamStandards`: cấu hình thời gian & cấu trúc chuẩn quốc tế cho từng kỳ thi/kỹ năng (IELTS: Reading 60p / Listening 30p / Writing 60p / Speaking 12p; TOEIC: Listening 45p / Reading 75p / Writing 60p / Speaking 20p; A1–B1 & B2–C2 theo từng kỹ năng).
   - `ExamBankGenerator`: sinh danh mục 50 bài test (`Test 01` – `Test 50`) mượt mà tức thì theo từng `(ExamTrack, ExamSkill)` từ 25 chủ đề thực tế quay vòng có ngữ cảnh riêng từng kỹ năng/cấp độ, không gây treo UI hay phình dung lượng APK.
   - `ExamScoreFormatter`: quy đổi Band IELTS (`4.0–9.0`), thang TOEIC (`10–990` / `5–495`) và mức CEFR (`A1–C2`).
3. **Giao diện Trung tâm Luyện thi & Phòng thi (`ExamHubScreen`, `ExamRunnerScreen`, `GeminiExamGraderService`)**:
   - `ExamHubScreen.kt` & `ExamHubViewModel.kt`:
     - Chuyển đổi cấp độ (`A1–B1`, `B2–C2`, `IELTS`, `TOEIC`) & 4 tab kỹ năng (`Reading`, `Listening`, `Writing`, `Speaking`).
     - 2 thẻ hành động nổi bật: **Mini Test** (đề ngẫu nhiên 6–12 phút) và **Full Test** (`FullTestConfigDialog` cho phép chọn đủ 4 kỹ năng chuẩn hoặc ghép kỹ năng tùy chọn kèm tổng thời gian dự kiến).
     - Khu vực **"Đề gợi ý tiếp theo"** (tính từ lịch sử Room) + danh sách 50 đề có badge trạng thái (`Chưa làm` hoặc Band/Điểm gần nhất), mở rộng xem mô tả và nút **"Bắt đầu"** cố định ở đáy màn hình.
     - **`ExamInfoBottomSheet`**: hiển thị thông tin chi tiết, thời gian chuẩn quốc tế, số câu/phần, lưu ý phòng thi và nút **"Bắt đầu thi"**.
   - `ExamRunnerScreen.kt` & `ExamRunnerViewModel.kt`:
     - Đồng hồ đếm ngược chính xác từng giây, cảnh báo khi sắp hết giờ (`<= 5 phút` hoặc `<= 20%`), tự động nộp/tổng kết khi về `00:00`.
     - Hỗ trợ đủ 4 kỹ năng: Reading (đoạn văn + trắc nghiệm), Listening (TTS UK/US tốc độ `0.85x–1.15x` + trắc nghiệm, ẩn transcript tới khi nộp bài), Writing (đếm từ trực tiếp + dàn ý gợi ý), Speaking (nghe câu hỏi TTS + ghi âm ASR với quyền `RECORD_AUDIO` + khung chỉnh sửa văn bản).
     - Chấm tự luận Writing & Speaking qua `GeminiExamGraderService` (hỗ trợ tự dò model 404 + `EncryptedSharedPreferences`, có chấm nhanh theo tiêu chí offline nếu thiếu key/mất mạng).
4. **Popup & Thẻ truy cập nhanh trên `HomeScreen` + Điều hướng (`MainActivity`)**:
   - Thêm thẻ Bento **"Trung tâm Luyện thi"** + **Popup chào đón luyện thi (`ExamPromoDialog`)** gắn chú Dúi `SMART` khi vào `HomeScreen` (đóng tạm thời trong phiên), nút **"Vào luyện thi ngay"** dẫn thẳng tới `ExamHubScreen`.

---

## 2. Danh sách File Đã Tạo / Sửa

- **Tạo mới**:
  - `app/src/main/java/com/enziidict/app/data/local/entity/ExamAttemptEntity.kt`
  - `app/src/main/java/com/enziidict/app/data/local/dao/ExamAttemptDao.kt`
  - `app/src/main/java/com/enziidict/app/core/model/ExamModels.kt`
  - `app/src/main/java/com/enziidict/app/core/network/GeminiExamGraderService.kt`
  - `app/src/main/java/com/enziidict/app/feature/exam/ExamBankGenerator.kt`
  - `app/src/main/java/com/enziidict/app/feature/exam/ExamHubViewModel.kt`
  - `app/src/main/java/com/enziidict/app/feature/exam/ExamHubScreen.kt`
  - `app/src/main/java/com/enziidict/app/feature/exam/ExamRunnerViewModel.kt`
  - `app/src/main/java/com/enziidict/app/feature/exam/ExamRunnerScreen.kt`
  - `app/src/test/java/com/enziidict/app/data/local/ExamHubMigrationAndBankTest.kt`
- **Cập nhật**:
  - `app/src/main/java/com/enziidict/app/data/local/EnziiDatabase.kt`, `EnziiDatabaseMigrations.kt`, `DatabaseModule.kt`
  - `app/src/main/java/com/enziidict/app/core/database/LearningProgressRepository.kt` (`recordExamCompleted`)
  - `app/src/main/java/com/enziidict/app/feature/home/HomeScreen.kt`
  - `app/src/main/java/com/enziidict/app/MainActivity.kt`
  - `scripts/build_dictionary_db.py` & `app/src/main/assets/dictionary.db`
  - Các test migration hiện có lên v7.

---

## 3. Kết quả Kiểm chứng

- Rebuild DB: `python scripts/build_dictionary_db.py` → `113,933` mục từ (`33,656,832` bytes).
- Lệnh kiểm thử: `$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"; .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`
- Kết quả: **`BUILD SUCCESSFUL`**
  - Unit & Robolectric Tests: **78/78 PASS** (`23` suites, `0` failed, gồm 4 test mới trong `ExamHubMigrationAndBankTest`).
  - Debug APK: `app-debug.apk` (`112,277,044` bytes ≈ `107.08 MB`).

---

## 4. Đầu việc Còn tồn đọng

- Chờ người dùng test thực tế luồng Popup Luyện thi từ `HomeScreen` → `ExamHubScreen` (50 đề/kỹ năng, Mini Test, Full Test 4 kỹ năng, `ExamInfoBottomSheet`) → `ExamRunnerScreen` trên máy ảo `emulator-5554`.
- Giữ mã nguồn tại local (chưa `git commit`/`push`/tạo tag Release theo `AGENTS.md`) cho tới khi người dùng xác nhận ổn và yêu cầu phát hành.
