# Phiên 031 — Hệ thống Animation Chuyển động Tương tác Linh vật Chú Dúi

- **Ngày thực hiện**: 2026-12-02
- **Mục tiêu**: Xây dựng bộ điều khiển animation mượt mà, sinh động và tương tác chạm cho linh vật chú Dúi (`INQUISITIVE`, `FOCUSED`, `HAPPY`, `SLEEPY`, `SMART`), tối ưu GPU/vòng đời, hỗ trợ Lottie + fallback vector động và công tắc bật/tắt trong Cài đặt.

---

## 1. Các quyết định kỹ thuật & Thay đổi chính

### A. Bộ điều khiển Chuyển động & Tương tác (`DuiMascotMotion.kt` & `DuiMascotView.kt`)
- **Chuyển động đặc trưng cho từng trạng thái (`MascotMotionSpecs`)**:
  - `INQUISITIVE`: nghiêng đầu tò mò (`-4.5°..+3.5°`), nhún nhẹ (`3.4dp` ở mức EXPRESSIVE), dấu `?` nổi nhẹ nhàng.
  - `FOCUSED`: nhịp thở đều điềm tĩnh (`scale 1.0..1.028`, `tilt ±1.2°`), vòng tập trung teal nhấp nháy êm dịu.
  - `HAPPY`: nhún nhảy vui tươi (`5.6dp`, `tilt ±5°`, chu kỳ `1150ms`) kèm tia sáng lấp lánh vàng cam (`drawSparkle`).
  - `SLEEPY`: chuyển động chậm rãi (`3100ms`), gật gù nhẹ (`-5°..+1.5°`) và chữ `z` trôi dần lên.
  - `SMART`: thần thái tự tin (`3.8dp`), quầng sáng tím/vàng xoay nhẹ quanh viền.
- **Tương tác chạm (`pointerInput` + `detectTapGestures`)**:
  - Thu nhỏ nhẹ khi nhấn giữ (`0.91f` spring), bật nhún (`-6.dp`) + lắc nhẹ (`±6°`) + haptic tap khi thả.
  - Nếu không ghi đè `onClick`, chú Dúi đổi tạm thời sang biểu cảm phản hồi (`MascotQuipCatalog.reactionMoodFor`) trong `1.2s` và bật bong bóng lời thoại `Popup` thân thiện tự ẩn sau `2.7s` (không làm xô lệch bố cục xung quanh).
  - Nếu có `onClick` (như Header Trang chủ), vẫn phản hồi nhún + haptic và kích hoạt điều hướng tức thì.

### B. Tối ưu Hiệu năng, Lottie & Tiết chế theo Ngữ cảnh
- **Thuần GPU & An toàn vòng đời**:
  - Mọi `translationY`, `rotationZ`, `scaleX`, `scaleY` áp dụng trực tiếp trong `Modifier.graphicsLayer { ... }` để tránh relayout.
  - Chỉ khởi tạo `rememberInfiniteTransition` khi `effectiveMotion != MascotMotionLevel.OFF`, tránh chạy frame ngầm khi tắt animation hoặc khi chuyển màn hình (`LaunchedEffect`/`Animatable` tự hủy theo composition).
- **Tích hợp `lottie-compose` (`6.6.2`)**:
  - Thêm `com.airbnb.android:lottie-compose` trong `gradle/libs.versions.toml` & `app/build.gradle.kts` kèm rule R8 trong `app/proguard-rules.pro`.
  - `MascotLottieResolver` kiểm tra file asset tùy chọn `assets/mascot/lottie_dui_<mood>.json`; khi chưa có file JSON, tự động dùng ảnh WebP chú Dúi kết hợp `MascotVectorAccentOverlay` mượt mà.
- **Phân tầng biên độ theo màn hình (`MascotMotionLevel`)**:
  - `EXPRESSIVE`: `HomeScreen`, `SpeakingScreen`, `LearningSummaryScreen`, `SessionRecapComponents`, `AchievementUiComponents`.
  - `SUBTLE` (tiết chế tối đa, tắt lớp vector phụ): `FlashcardScreen`, `ExamRunnerScreen`, `DictionaryScreen`, `ListeningScreen`.
  - `STANDARD`: mặc định cho các màn hình còn lại (`ExamHubScreen`, `ShadowingScreen`, `OnboardingScreen`, `FocusLockScreen`).

### C. Tùy chọn Bật / Tắt Toàn cục trong Cài đặt
- Thêm `mascotAnimationsEnabled` (mặc định `true`) vào `SettingsDataStore` & `SettingsViewModel`.
- Cung cấp toàn app qua `CompositionLocalProvider(LocalMascotAnimationEnabled provides settings.mascotAnimationsEnabled)` trong `MainActivity.kt`.
- Bổ sung dòng công tắc **"Chuyển động linh vật chú Dúi"** kèm chú Dúi preview trực tiếp trong mục Giao diện của `SettingsScreen.kt`.

---

## 2. Danh sách File đã Thêm / Chỉnh sửa

- **Thêm mới**:
  - `app/src/main/java/com/enziidict/app/ui/components/DuiMascotMotion.kt`
  - `app/src/test/java/com/enziidict/app/ui/components/DuiMascotMotionTest.kt`
  - `docs/sessions/031_animation-linh-vat-chu-dui.md`
- **Cập nhật**:
  - `gradle/libs.versions.toml`, `app/build.gradle.kts`, `app/proguard-rules.pro`
  - `app/src/main/java/com/enziidict/app/ui/components/DuiMascotView.kt`
  - `app/src/main/java/com/enziidict/app/core/network/SettingsDataStore.kt`
  - `app/src/main/java/com/enziidict/app/feature/settings/SettingsViewModel.kt`
  - `app/src/main/java/com/enziidict/app/feature/settings/SettingsScreen.kt`
  - `app/src/main/java/com/enziidict/app/MainActivity.kt`
  - `HomeScreen.kt`, `SpeakingScreen.kt`, `LearningSummaryScreen.kt`, `SessionRecapComponents.kt`, `AchievementUiComponents.kt`, `FlashcardScreen.kt`, `ExamRunnerScreen.kt`, `DictionaryScreen.kt`, `ListeningScreen.kt`
  - `docs/PROJECT_STATE.md`

---

## 3. Kết quả Kiểm chứng Thực tế

- **Gradle Build & Test** (`.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`):
  - `BUILD SUCCESSFUL`
  - **25 suites / 85 tests — 0 Failures, 0 Errors, 0 Skipped** (bao gồm 3 test mới trong `DuiMascotMotionTest` kiểm chứng biên độ 5 trạng thái × 4 mức độ, lời thoại/Lottie fallback và lưu cài đặt DataStore).
  - Debug APK: `C:\Users\ADMIN\AppData\Local\Temp\EnziiDictBuild\app\outputs\apk\debug\app-debug.apk` (`95.42 MB`).
- **Cài đặt máy ảo**: Đã cài đặt thành công APK mới lên `emulator-5554` (`adb -s emulator-5554 install -r`).

---

## 4. Việc cần làm tiếp ở phiên sau
- Người dùng test trực quan animation chú Dúi trên máy ảo `emulator-5554` (Trang chủ, Nói AI, Cài đặt bật/tắt animation, Flashcard, Luyện thi) trước khi xác nhận commit / push / phát hành bản cập nhật theo `AGENTS.md`.
