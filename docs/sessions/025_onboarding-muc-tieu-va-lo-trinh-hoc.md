# Phiên 025 — Cá nhân hóa Mục tiêu & Lộ trình học (Onboarding / Goal Setup)

- **Ngày thực hiện**: 2026-12-02
- **Mục tiêu**: Xây dựng luồng khảo sát 3 bước gọn nhẹ (**Onboarding / Goal Setup**) cho **Enzii Dict**, chạy tự động cho người dùng mới (bảo vệ người dùng cũ cập nhật app không bị kẹt), mở lại bất cứ lúc nào từ **Cài đặt → Thiết lập lại mục tiêu học**, đồng bộ mục tiêu với `HomeScreen`, thanh tiến độ ngày, Nhiệm vụ hằng ngày và `FocusLockConfig`.

---

## 1. Quyết định Kỹ thuật & Thay đổi Chính

1. **Model & Lưu trữ cấu hình mục tiêu (`LearningGoalModels.kt` + `SettingsDataStore.kt`)**:
   - Tạo `LearningGoalTrack` gồm 5 nhóm trọng tâm: `A1–A2 Nền tảng`, `B1–B2 Giao tiếp`, `C1–C2 Học thuật`, `IELTS`, `TOEIC` (kèm ánh xạ `levelCodes` và lời thoại chú Dúi tương tác riêng).
   - Tạo `LearningGoalDefaults` cho các mức cam kết `5 / 10 / 15 / 30 phút/ngày`, mục tiêu thẻ ôn `5 / 10 / 15 / 20 / 30 thẻ/ngày`, tự động gợi ý số thẻ tương ứng và tính `dailyXpGoal`.
   - Lưu `onboarding_completed`, `goal_track`, `daily_study_minutes`, `daily_cards_goal` vào `SettingsDataStore`.
   - **Bảo vệ người dùng cũ**: khi khóa `onboarding_completed` chưa từng tồn tại, kiểm tra cả `prefs.asMap().isNotEmpty()` lẫn `savedWordDao.observeLearnedCount() > 0` trong `MainActivity` — nếu là người dùng cũ cập nhật lên thì tự đánh dấu hoàn tất onboarding mà không chặn vào màn hình chính.
2. **Luồng Onboarding 3 bước thân thiện (`feature/onboarding/`)**:
   - `OnboardingViewModel.kt` & `OnboardingScreen.kt`:
     - Có nút **Bỏ qua** (áp dụng mặc định nhanh) ở góc trên và thanh tiến độ 3 bước.
     - **Chú Dúi (`DuiMascotView`)** đổi sắc thái (`INQUISITIVE`, `FOCUSED`, `SMART`, `HAPPY`) và bong bóng lời thoại trực tiếp theo từng lựa chọn.
     - **Bước 1**: Chọn Mục tiêu & Trình độ (`A1–A2`, `B1–B2`, `C1–C2`, `IELTS`, `TOEIC`).
     - **Bước 2**: Chọn thời gian học/ngày (`5 / 10 / 15 / 30 phút`) & mục tiêu thẻ ôn/ngày (`5–30 thẻ`).
     - **Bước 3**: Tùy chọn bật **Focus App Lock** (nếu chọn Có → lưu cấu hình rồi chuyển thẳng sang `FocusLockScreen` để cấp quyền & chọn danh sách app khóa).
3. **Đồng bộ toàn bộ ứng dụng**:
   - `LearningProgressRepository.kt`: thêm `updateDailyXpGoal(...)` và mở rộng `StreakCalculator.buildDailyQuests(..., dailyCardsTarget, dailyMinutesTarget)` đồng bộ mục tiêu thẻ SRS & thời lượng nói AI.
   - `FocusLockRepository.updateGoals(...)`: tự động đồng bộ `requiredStudyMinutes` và `requiredKnowledgeCount` với cam kết người dùng vừa chọn.
   - `HomeViewModel.kt` & `HomeScreen.kt`: thêm thẻ **"Lộ trình: \<Nhóm mục tiêu\>"** hiển thị cam kết ngày, nút **"Đổi mục tiêu"** và danh sách tối đa 4 chủ đề Flashcard gợi ý ưu tiên theo trình độ đã chọn.
   - `SettingsViewModel.kt` & `SettingsScreen.kt`: thêm thẻ **"Mục tiêu & Lộ trình học"** với nút **"Thiết lập lại mục tiêu học"**.

---

## 2. Danh sách File Đã Tạo / Sửa

- **Tạo mới**:
  - `app/src/main/java/com/enziidict/app/core/model/LearningGoalModels.kt`
  - `app/src/main/java/com/enziidict/app/feature/onboarding/OnboardingViewModel.kt`
  - `app/src/main/java/com/enziidict/app/feature/onboarding/OnboardingScreen.kt`
  - `app/src/test/java/com/enziidict/app/core/model/LearningGoalModelsTest.kt`
- **Cập nhật**:
  - `app/src/main/java/com/enziidict/app/core/network/SettingsDataStore.kt`
  - `app/src/main/java/com/enziidict/app/core/database/LearningProgressRepository.kt`
  - `app/src/main/java/com/enziidict/app/feature/home/HomeViewModel.kt`
  - `app/src/main/java/com/enziidict/app/feature/home/HomeScreen.kt`
  - `app/src/main/java/com/enziidict/app/feature/settings/SettingsViewModel.kt`
  - `app/src/main/java/com/enziidict/app/feature/settings/SettingsScreen.kt`
  - `app/src/main/java/com/enziidict/app/MainActivity.kt`

---

## 3. Kết quả Kiểm chứng

- Lệnh kiểm thử: `$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"; .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`
- Kết quả: **`BUILD SUCCESSFUL`**
  - Unit & Robolectric Tests: **71/71 PASS** (`21` suites, gồm 3 test mới trong `LearningGoalModelsTest`).
  - Debug APK: `app-debug.apk` (`99,698,901` bytes = `~95.08 MB`), cài đặt lên máy ảo `emulator-5554`.

---

## 4. Đầu việc Còn tồn đọng

- Chờ người dùng kiểm tra thực tế luồng **Thiết lập lại mục tiêu học** (từ Cài đặt & từ thẻ Lộ trình trên Trang chủ) và kiểm tra gợi ý chủ đề/đồng bộ Focus Lock trên máy ảo `emulator-5554`.
- Chưa commit/push/tạo Release tag cho tới khi người dùng xác nhận test xong.
