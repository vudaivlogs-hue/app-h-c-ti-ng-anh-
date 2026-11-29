# Phiên 015 — Nâng cấp Focus App Lock 3 Lớp Bền Bỉ (Chống Vuốt Tắt Đa Nhiệm)

> **Ngày**: 2026-11-29  
> **Mục tiêu**: Rà soát nguyên nhân Focus App Lock bị ngắt khi vuốt tắt Enzii Dict khỏi Recent Apps và nâng cấp lên kiến trúc khóa 3 lớp bền bỉ (`AccessibilityService` + `ForegroundService` / `AlarmManager` / `WorkManager` / `BOOT_COMPLETED` + kiểm tra 3 quyền thiết yếu & Autostart OEM).

---

## 1. Kết quả rà soát nguyên nhân cũ
- Trước phiên này, `AppBlockerService` chỉ chạy một `ForegroundService` polling `UsageStatsManager.queryEvents()` mỗi 1.000ms trong `serviceScope` nội bộ:
  1. Không có `AccessibilityService` được `system_server` bind trực tiếp.
  2. `AppBlockerService` không override `onTaskRemoved()`, chưa có `AlarmManager` restart sau 1.5s, chưa có `WorkManager` watchdog 15 phút và chưa có `BroadcastReceiver` lắng nghe `BOOT_COMPLETED`. Do đó khi vuốt tắt Enzii Dict khỏi Recent Apps (đặc biệt trên Xiaomi/OPPO/Samsung), tiến trình bị dọn và vòng lặp bị dừng.
  3. `FocusLockPolicyEvaluator.shouldBlockPackage` mới chỉ loại trừ chính `ownPackageName`, chưa có danh sách bảo vệ ứng dụng hệ thống (`Settings`, trình quay số khẩn cấp/Dialer, `SystemUI`, trình quản lý bảo mật OEM).

---

## 2. Những gì đã hoàn thành

### 2.1. Bảo vệ ứng dụng hệ thống & khẩn cấp (`FocusLockRepository.kt`)
- Bổ sung `FocusLockPolicyEvaluator.isProtectedSystemPackage(packageName, ownPackageName)` trong [FocusLockRepository.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/core/database/FocusLockRepository.kt): luôn bỏ qua chính Enzii Dict, Android Settings, `SystemUI`, trình quay số/cuộc gọi khẩn cấp (`.dialer`, `.incallui`, `.telecom`, `.emergency`), và trình bảo mật OEM (`com.miui.securitycenter`, `com.coloros.safecenter`, `com.oplus.safecenter`, `com.samsung.android.lool`...) ở cả tầng chặn lẫn danh sách app cho phép chọn khóa.

### 2.2. Lớp 1 — `EnziiAppLockAccessibilityService` (Cốt lõi)
- Tạo [enzii_accessibility_service_config.xml](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/res/xml/enzii_accessibility_service_config.xml) lắng nghe `typeWindowStateChanged` (`canRetrieveWindowContent="false"`, `notificationTimeout="80"`) và thêm chuỗi mô tả trong [strings.xml](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/res/values/strings.xml).
- Tạo [EnziiAppLockAccessibilityService.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/focuslock/EnziiAppLockAccessibilityService.kt): giữ cache danh sách app khóa reactive từ Room, kiểm tra tức thì theo `DailyStudyLog` và `emergencyUnlockedUntilMillis`; khi cần chặn sẽ gọi `performGlobalAction(GLOBAL_ACTION_HOME)` và mở `BlockedAppActivity` với `FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TOP or FLAG_ACTIVITY_SINGLE_TOP`.

### 2.3. Lớp 2 — `ForegroundService` + `onTaskRemoved()` Recovery + `WorkManager` Watchdog + `BOOT_COMPLETED`
- Tạo [FocusLockResilience.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/focuslock/FocusLockResilience.kt):
  - `FocusLockWatchdogScheduler`: lên lịch `AlarmManager` (`setExactAndAllowWhileIdle` nếu được phép hoặc fallback `setAndAllowWhileIdle` an toàn trên Android 12+) sau 1.5s và đồng bộ `PeriodicWorkRequest` (`FocusLockWatchdogWorker`) 15 phút/lần qua WorkManager.
  - `FocusLockRestartReceiver`: xử lý `ACTION_RESTART_APP_BLOCKER`, `BOOT_COMPLETED`, `LOCKED_BOOT_COMPLETED`, `MY_PACKAGE_REPLACED` dùng `goAsync()` + reset lượt khẩn cấp qua ngày mới + khởi động lại `AppBlockerService`.
- Nâng cấp [AppBlockerService.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/focuslock/AppBlockerService.kt): giữ `START_STICKY`, override `onTaskRemoved()` để kích hoạt `AlarmManager` + `WorkManager` ngay khi bị vuốt tắt khỏi đa nhiệm, và tự hủy lịch watchdog/alarm khi tính năng khóa tắt.

### 2.4. Lớp 3 — Kiểm tra 3 Quyền Thiết yếu & Autostart OEM (`FocusLockScreen`)
- Cập nhật [FocusLockPermissions.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/focuslock/FocusLockPermissions.kt), [FocusLockViewModel.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/focuslock/FocusLockViewModel.kt) và [FocusLockScreen.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/focuslock/FocusLockScreen.kt):
  - Hiển thị trạng thái **Xanh (`Đã cấp`) / Đỏ (`Chưa cấp`)** cho **3 quyền thiết yếu**: (1) Trợ năng (`AccessibilityService`), (2) Hiển thị trên ứng dụng khác (`SYSTEM_ALERT_WINDOW`), (3) Không hạn chế pin (`REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`) — kèm hàng quyền **Usage Access** dự phòng.
  - Bổ sung hộp hướng dẫn **Tự khởi chạy (Autostart)** theo hãng (Xiaomi/OPPO/Samsung/Android chuẩn) + nút mở thẳng trang cài đặt OEM tương ứng.

### 2.5. Manifest & ProGuard
- Khai báo `RECEIVE_BOOT_COMPLETED`, `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, `EnziiAppLockAccessibilityService` và `FocusLockRestartReceiver` trong [AndroidManifest.xml](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/AndroidManifest.xml).
- Thêm rule giữ Service / AccessibilityService / Receiver / Worker trong [proguard-rules.pro](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/proguard-rules.pro).

---

## 3. Kết quả Kiểm chứng Cục bộ *(chưa commit/push theo quy tắc test trước)*
- **Unit & Robolectric Tests**: Bổ sung test bảo vệ app hệ thống, khớp chuỗi Accessibility, hướng dẫn Autostart OEM và `scheduleImmediateRestartAlarm` trong [FocusLockMigrationAndPolicyTest.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/test/java/com/enziidict/app/data/local/FocusLockMigrationAndPolicyTest.kt).
- **`.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`**: `BUILD SUCCESSFUL` — **54/54** tests đạt trên **17** suites (`0` lỗi, `0` skipped).
- **APK Debug**: `app-debug.apk` = `99,361,343` bytes (`94.76 MB`), cài đặt lên `emulator-5554`.
- **Tồn đọng**: Người dùng test thực tế trên máy ảo/điện thoại (bật 3 quyền trên `FocusLockScreen`, khóa thử TikTok/Chrome, vuốt tắt Enzii Dict khỏi Recent Apps rồi mở app bị khóa để xác nhận vẫn chặn ngay lập tức) trước khi yêu cầu commit & phát hành tag mới.
