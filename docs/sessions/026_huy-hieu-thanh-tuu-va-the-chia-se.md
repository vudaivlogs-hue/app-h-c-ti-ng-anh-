# Phiên 026 — Hệ thống Huy hiệu, Mốc thành tựu & Thẻ chia sẻ tiến độ

- **Ngày thực hiện**: 2026-12-02
- **Mục tiêu**: Xây dựng hệ thống **Huy hiệu & Mốc thành tựu (Achievements & Milestones)** lưu trữ bền vững trong Room (v6), màn hình/dialog ăn mừng gắn linh vật **chú Dúi (`HAPPY`)**, khu vực xem danh sách huy hiệu (đã đạt / chưa đạt) trên màn hình Tổng kết học tập và **Thẻ chia sẻ tiến độ** đồng bộ màu xanh mòng két (`#0D9488`) + vàng ấm (`#F59E0B`) hỗ trợ render thành `Bitmap` (`1080x1350` PNG) và chia sẻ qua `Intent.ACTION_SEND`.

---

## 1. Quyết định Kỹ thuật & Thay đổi Chính

1. **Room Schema v6 (`achievements` & `focus_discipline_days`) + Đồng bộ `dictionary.db`**:
   - Tạo `AchievementEntity` (`achievement_id`, `unlocked_at`, `unlocked_date`, `seen_by_user`) và `FocusDisciplineDayEntity` (`date_yyyy_mm_dd`, `unlocked_at`) tại `data/local/entity/AchievementEntities.kt`.
   - Tạo `AchievementDao.kt` hỗ trợ theo dõi huy hiệu đã mở khóa, hàng đợi ăn mừng chưa xem (`seen_by_user = 0`) và ghi nhận không trùng ngày kỷ luật Focus (`INSERT OR IGNORE`).
   - Nâng `EnziiDatabase` lên `version = 6`, bổ sung `MIGRATION_5_6`, cung cấp `AchievementDao` trong `DatabaseModule`, đồng bộ `scripts/build_dictionary_db.py` và build lại `app/src/main/assets/dictionary.db` (`113,933` mục từ + v6 schema).
2. **Danh mục 11 Huy hiệu & Bộ máy đánh giá (`AchievementModels.kt` + `AchievementRepository.kt`)**:
   - **Chuỗi ngày học (`STREAK`)**: `3 ngày`, `7 ngày`, `14 ngày`, `30 ngày`.
   - **Vốn từ vựng (`VOCAB`)**: `25 từ`, `100 từ`, `300 từ` đã học (`learnedCount`).
   - **Chinh phục chủ đề / trình độ (`MASTERY`)**: Hoàn thành ôn/học 1 chủ đề (`topic_completed_1`) và mở khóa nhóm trình độ nâng cao `B2`/`C1`/`C2`/`IELTS`/`TOEIC` (`advanced_level_unlocked`).
   - **Kỷ luật Focus (`FOCUS`)**: Hoàn thành mục tiêu học và mở khóa thành công app bị chặn trong ngày (`1 ngày` và `7 ngày kỷ luật Focus`).
   - `MainActivity.kt` theo dõi tự động biến động học tập / Focus Lock để gọi `achievementRepository.evaluateAndUnlockMilestones()` và bật `AchievementCelebrationDialog` mỗi khi có cột mốc mới chưa xem.
3. **Thẻ chia sẻ tiến độ, Render Bitmap an toàn & Khu vực Huy hiệu (`LearningSummaryScreen`)**:
   - Thêm `<cache-path name="shared_cards" path="shared_cards/" />` vào `app/src/main/res/xml/file_paths.xml`.
   - `ProgressCardBitmapRenderer.kt`: render thẻ `1080x1350` (`#0D9488` + `#F59E0B` + `mascot_dui_happy` + Streak / Từ đã học / XP / số huy hiệu) trên `Dispatchers.Default`, dọn file PNG cache cũ và luôn `recycle()` bitmap trong khối `finally` để tránh rò rỉ bộ nhớ, sau đó mở `Intent.ACTION_SEND` qua `FileProvider`.
   - `AchievementUiComponents.kt`: tạo `ShareableProgressCard`, `AchievementCelebrationDialog` (chú Dúi `HAPPY`, tên huy hiệu, mô tả, 3 chỉ số gọn, nút chia sẻ) và `ShareProgressPreviewDialog`.
   - `LearningSummaryScreen.kt` & `LearningSummaryViewModel.kt`: bổ sung nút Chia sẻ trên TopBar, khu vực **"Huy hiệu & Thành tựu"** với bộ lọc (`Tất cả`, `Đã đạt`, `Chưa đạt`), thanh tiến độ cho huy hiệu chưa đạt và chạm vào huy hiệu đã đạt để xem/chia sẻ lại bất cứ lúc nào.

---

## 2. Danh sách File Đã Tạo / Sửa

- **Tạo mới**:
  - `app/src/main/java/com/enziidict/app/data/local/entity/AchievementEntities.kt`
  - `app/src/main/java/com/enziidict/app/data/local/dao/AchievementDao.kt`
  - `app/src/main/java/com/enziidict/app/core/model/AchievementModels.kt`
  - `app/src/main/java/com/enziidict/app/core/database/AchievementRepository.kt`
  - `app/src/main/java/com/enziidict/app/feature/progress/ProgressCardBitmapRenderer.kt`
  - `app/src/main/java/com/enziidict/app/feature/progress/AchievementUiComponents.kt`
  - `app/src/test/java/com/enziidict/app/data/local/AchievementsMigrationAndLogicTest.kt`
- **Cập nhật**:
  - `app/src/main/java/com/enziidict/app/data/local/EnziiDatabase.kt`, `EnziiDatabaseMigrations.kt`, `DatabaseModule.kt`
  - `app/src/main/java/com/enziidict/app/data/local/dao/StudyProgressDao.kt`, `SavedWordDao.kt`, `WordFolderDao.kt`
  - `app/src/main/java/com/enziidict/app/feature/progress/LearningSummaryViewModel.kt`, `LearningSummaryScreen.kt`
  - `app/src/main/java/com/enziidict/app/MainActivity.kt`
  - `app/src/main/res/xml/file_paths.xml`
  - `scripts/build_dictionary_db.py` & `app/src/main/assets/dictionary.db`
  - Các test migration hiện có (`FocusLockMigrationAndPolicyTest.kt`, `StudyProgressMigrationAndLogicTest.kt`, `WordFolderMigrationTest.kt`, `VocabPacksMigrationAndSeedTest.kt`, `LargeDictionaryPackTest.kt`)

---

## 3. Kết quả Kiểm chứng

- Rebuild DB: `python scripts/build_dictionary_db.py` → `113,933` mục từ (`33,644,544` bytes).
- Lệnh kiểm thử: `$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"; .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`
- Kết quả: **`BUILD SUCCESSFUL`**
  - Unit & Robolectric Tests: **74/74 PASS** (`22` suites, `0` failed, gồm 3 test mới trong `AchievementsMigrationAndLogicTest`).
  - Debug APK: `app-debug.apk` (`113,021,750` bytes ≈ `107.79 MB`).

---

## 4. Đầu việc Còn tồn đọng

- Chờ người dùng kiểm tra trực tiếp khu vực **Huy hiệu & Thành tựu**, dialog ăn mừng chú Dúi và chia sẻ thẻ PNG trên máy ảo `emulator-5554`.
- Chưa commit/push/tạo Release tag theo quy tắc dự án (`AGENTS.md`) cho tới khi người dùng xác nhận xong.
