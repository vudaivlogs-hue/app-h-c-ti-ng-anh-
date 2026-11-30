# Phiên 016 — Tổng kết Nâng cấp Focus Lock 3 Lớp, Khôi phục Flashcard & Phát hành `v0.5.0`

> **Ngày**: 2026-11-30  
> **Mục tiêu**: Lưu trọn vẹn kết quả phiên làm việc 29–30/11/2026 gồm rà soát/nâng cấp Focus App Lock 3 lớp chống vuốt tắt đa nhiệm, thử nghiệm & hoàn tác thiết kế Flashcard, và đẩy phát hành bản cập nhật `v0.5.0` lên GitHub.

---

## 1. Những gì đã hoàn thành
1. **Kiến trúc Focus App Lock 3 lớp bền bỉ chống vuốt tắt đa nhiệm** *(chi tiết kỹ thuật tại [015_focus-app-lock-3-lop-ben-bi.md](./015_focus-app-lock-3-lop-ben-bi.md))*:
   - **Lớp 1 (`EnziiAppLockAccessibilityService`)**: Bắt sự kiện `TYPE_WINDOW_STATE_CHANGED` từ `system_server` với độ trễ gần bằng 0, kiểm tra cache app khóa & `DailyStudyLog` / `emergencyUnlockedUntilMillis` từ Room, tự đưa về Home (`GLOBAL_ACTION_HOME`) và bật `BlockedAppActivity` đè lên ngay cả khi Enzii Dict đã bị vuốt tắt khỏi Recent Apps.
   - **Lớp 2 (`AppBlockerService` + `FocusLockResilience`)**: Trả về `START_STICKY`, override `onTaskRemoved()` đặt lịch `AlarmManager` sau 1.5s (`setExactAndAllowWhileIdle` nếu được cấp quyền hoặc fallback `setAndAllowWhileIdle` an toàn trên Android 12+) gọi `FocusLockRestartReceiver` khởi động lại service; kèm `FocusLockWatchdogWorker` (WorkManager 15 phút/lần) và nhận `BOOT_COMPLETED` / `LOCKED_BOOT_COMPLETED` / `MY_PACKAGE_REPLACED`.
   - **Lớp 3 (`FocusLockScreen`, `FocusLockViewModel`, `FocusLockPermissions`)**: Hiển thị trạng thái **Xanh (`Đã cấp`) / Đỏ (`Chưa cấp`)** cho **3 quyền thiết yếu** (Trợ năng, Hiển thị trên ứng dụng khác `SYSTEM_ALERT_WINDOW`, Không hạn chế pin `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`), giữ quyền Usage Access làm lớp dự phòng và thêm hướng dẫn + nút mở **Tự khởi chạy (Autostart)** riêng cho Xiaomi/OPPO/Samsung.
   - **An toàn hệ thống**: Bổ sung `FocusLockPolicyEvaluator.isProtectedSystemPackage(...)` để không bao giờ chặn nhầm chính Enzii Dict, Android `Settings`, `SystemUI`, trình quản lý bảo mật OEM và các gói quay số / cuộc gọi khẩn cấp (`.dialer`, `.incallui`, `.telecom`, `.emergency`).
2. **Thử nghiệm & Hoàn tác (Undo) thiết kế lại Flashcard**:
   - Đã thử nghiệm phương án thiết kế lại `FlashcardScreen` tối giản theo phong cách 4English, sau đó theo yêu cầu người dùng đã hoàn tác sạch 5 tệp (`FlashcardScreen.kt`, `SrsViewModel.kt`, `SettingsDataStore.kt`, `MainActivity.kt`, `Sm2SchedulerTest.kt`) về đúng trạng thái ổn định trên `HEAD` mà vẫn giữ nguyên toàn bộ nâng cấp Focus App Lock 3 lớp.
3. **Đẩy Git & Phát hành OTA `v0.5.0`**:
   - Đã commit (`fd259f2`, `14` tệp thay đổi, xác minh không có `keystore.properties` hay `.jks`), đẩy lên nhánh `main` (`063fdba..fd259f2`) và tạo tag `v0.5.0` kích hoạt GitHub Actions build + ký số `EnziiDict-v0.5.0-arm64-v8a.apk` cho In-App Update.

---

## 2. Các file chính đã tạo / sửa
- **Tạo mới**:
  - [EnziiAppLockAccessibilityService.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/focuslock/EnziiAppLockAccessibilityService.kt)
  - [FocusLockResilience.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/focuslock/FocusLockResilience.kt)
  - [enzii_accessibility_service_config.xml](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/res/xml/enzii_accessibility_service_config.xml)
  - [015_focus-app-lock-3-lop-ben-bi.md](./015_focus-app-lock-3-lop-ben-bi.md) và file tổng kết phiên này (`016_tong-ket-phien-focus-lock-3-lop-va-phat-hanh-v0-5-0.md`).
- **Chỉnh sửa**:
  - [FocusLockRepository.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/core/database/FocusLockRepository.kt)
  - [AppBlockerService.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/focuslock/AppBlockerService.kt)
  - [FocusLockPermissions.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/focuslock/FocusLockPermissions.kt), [FocusLockViewModel.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/focuslock/FocusLockViewModel.kt), [FocusLockScreen.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/focuslock/FocusLockScreen.kt)
  - [AndroidManifest.xml](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/AndroidManifest.xml), [strings.xml](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/res/values/strings.xml), [proguard-rules.pro](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/proguard-rules.pro)
  - [FocusLockMigrationAndPolicyTest.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/test/java/com/enziidict/app/data/local/FocusLockMigrationAndPolicyTest.kt) và [PROJECT_STATE.md](../PROJECT_STATE.md).

---

## 3. Lỗi đã khắc phục & Kiểm chứng
- Khắc phục lỗi smart-cast nullable `card` ngoài scope lambda trong lần thử Flashcard trước khi undo.
- Phòng tránh lỗi `SecurityException` của `AlarmManager.setExactAndAllowWhileIdle` trên Android 12+ bằng kiểm tra `canScheduleExactAlarms()` + fallback `setAndAllowWhileIdle`, và bọc `ContextCompat.startForegroundService` bằng `runCatching` khi gọi từ nền.
- **Kết quả kiểm thử cuối cùng (sau bước undo)**:
  - `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`: `BUILD SUCCESSFUL` — **54/54** test cases đạt trên **17** suites (`0` lỗi, `0` skipped).
  - **Debug APK**: `99,243,193` bytes (`94.65 MB`), đã cài đặt (`Success`) lên `emulator-5554`.

---

## 4. Điểm cần lưu ý cho phiên sau
- Không chỉnh sửa schema Room (`EnziiDatabase` giữ nguyên v4 khớp `dictionary.db` 113.933 từ).
- Nếu tiếp tục tinh chỉnh giao diện Flashcard ở phiên sau, nên hỏi rõ người dùng thích giữ/cải tiến từng phần nào (chỉ mặt thẻ, màu nút, hay bố cục tổng kết) trước khi sửa diện rộng.
- Kiểm tra trên điện thoại thật bản **`v0.5.0`** (đã phát hành qua GitHub Actions) khi vuốt tắt app trên ROM Xiaomi/OPPO/Samsung để tinh chỉnh thêm nếu cần.
