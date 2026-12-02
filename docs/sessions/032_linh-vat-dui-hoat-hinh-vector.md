# Phiên 032 — Chú Dúi Hoạt hình Vector 2D Tách Bộ Phận (Kiểu Duolingo)

- **Ngày thực hiện**: 2026-12-02
- **Mục tiêu**: Xây dựng nhân vật Chú Dúi hoạt hình 2D cử động từng bộ phận (rigging bằng Jetpack Compose `Canvas`: chớp mắt, tai rung, vẫy tay, nghiêng đầu, nhún nhảy co giãn, khẩu hình mấp máy theo giọng nói và phụ kiện theo sắc thái) kèm tùy chọn chuyển giữa **Hoạt hình 2D** và **Ảnh vẽ** trong Cài đặt.

---

## 1. Các quyết định kỹ thuật & Thay đổi chính

### A. Bộ tính tư thế & Kiểu hiển thị (`DuiMascotMotion.kt`)
- Thêm `MascotVisualStyle` (`VECTOR_ANIMATED("Hoạt hình 2D")` mặc định và `ILLUSTRATED("Ảnh vẽ")`) cùng `LocalMascotVisualStyle`.
- Xây dựng `DuiRigPose` & `DuiRigPoseCalculator.computePose(...)`: tính góc nghiêng đầu (`headTiltDeg`), góc hai tai (`leftEarDeg`, `rightEarDeg`), biên độ nâng/vẫy hai tay (`pawsRaised`, `leftPawDeg`, `rightPawDeg`), độ đóng mí mắt (`eyelidCover`), hướng đồng tử (`pupilOffsetX/Y`), cười tít `^ ^` (`happyEyeArc`), khẩu hình miệng (`mouthOpen` theo `speakingAmplitude` & `tapBurst`) và cờ phụ kiện cho cả 5 trạng thái × 4 mức độ chuyển động (`OFF`, `SUBTLE`, `STANDARD`, `EXPRESSIVE`).
- Khi `level == OFF`, trả về tư thế tĩnh chuẩn sạch (tránh `-0.0f`), vẫn giữ kính học giả (`SMART`) hoặc tai nghe (`FOCUSED`) để giữ đúng bản sắc.

### B. Nhân vật Chú Dúi Vector 2D (`DuiVectorCharacter.kt`)
- Vẽ toàn bộ bằng GPU `Canvas` không tốn thêm tài nguyên ảnh/dung lượng:
  - Bóng đổ dưới chân thu hẹp tự nhiên khi chú Dúi bật nhảy lên.
  - Thân nâu kem mũm mĩm, khăn quàng Enzii Teal (`#0D9488`) + chuông vàng (`#F59E0B`), biến dạng squash-and-stretch mềm mại.
  - Hai tay trước cử động xoay quanh khớp vai: giơ cao vẫy liên tục khi `HAPPY` hoặc khi chạm vào chú Dúi; đưa tay lên suy nghĩ khi `INQUISITIVE`.
  - Đầu xoay quanh khớp cổ mang theo tai tròn viền hồng tự rung rinh, má ửng hồng, mũi tam giác + răng thỏ trắng dễ thương, miệng mở có lưỡi hồng khi nói chuyện (`speakingAmplitude > 0`) hoặc hò reo.
  - Tự động chớp mắt ngẫu nhiên (`85ms` nhắm → `115ms` mở, thỉnh thoảng nháy đúp tự nhiên) bằng `Animatable` + `LaunchedEffect` tự hủy khi `OFF` hoặc rời màn hình.
  - Phụ kiện riêng từng mood: Kính học giả lóe sáng (`SMART`), Tai nghe Enzii có chấm LED cam (`FOCUSED`), Sao vàng lấp lánh 4 cánh (`HAPPY`), Chữ `Zzz` trôi dần (`SLEEPY`), Dấu tư duy (`INQUISITIVE`).

### C. Kết nối Hệ thống & Cài đặt
- `DuiMascotView.kt`: thêm `speakingAmplitude` vào `MascotState`, hỗ trợ `tapBurstAnim` nhún bật & cười tít khi chạm vào chú Dúi 2D, ưu tiên `Lottie` nếu có asset -> mặc định `DuiVectorCharacter` (`VECTOR_ANIMATED`) -> ảnh WebP (`ILLUSTRATED`).
- `SpeakingScreen.kt`: truyền `speakingAmplitude` trực tiếp từ sóng âm `state.aiAmplitude` (hoặc `0.55f` khi TTS trả lời) để chú Dúi mấp máy miệng khớp nhịp nói AI.
- `SettingsDataStore.kt`, `SettingsViewModel.kt`, `SettingsScreen.kt` & `MainActivity.kt`: lưu `mascotVisualStyle`, truyền `LocalMascotVisualStyle` toàn app, bổ sung 2 nút chuyển nhanh **Hoạt hình 2D / Ảnh vẽ** cùng dải chip xem trước cả 5 biểu cảm (`Vui vẻ`, `Tò mò`, `Tập trung`, `Học giả`, `Buồn ngủ`) ngay trong Cài đặt.

---

## 2. Danh sách File đã Thêm / Chỉnh sửa

- **Thêm mới**:
  - `app/src/main/java/com/enziidict/app/ui/components/DuiVectorCharacter.kt`
  - `docs/sessions/032_linh-vat-dui-hoat-hinh-vector.md`
- **Cập nhật**:
  - `app/src/main/java/com/enziidict/app/ui/components/DuiMascotMotion.kt`
  - `app/src/main/java/com/enziidict/app/ui/components/DuiMascotView.kt`
  - `app/src/main/java/com/enziidict/app/core/network/SettingsDataStore.kt`
  - `app/src/main/java/com/enziidict/app/MainActivity.kt`
  - `app/src/main/java/com/enziidict/app/feature/speaking/SpeakingScreen.kt`
  - `app/src/main/java/com/enziidict/app/feature/settings/SettingsViewModel.kt`
  - `app/src/main/java/com/enziidict/app/feature/settings/SettingsScreen.kt`
  - `app/src/test/java/com/enziidict/app/ui/components/DuiMascotMotionTest.kt`
  - `docs/PROJECT_STATE.md`

---

## 3. Kết quả Kiểm chứng Thực tế

- **Gradle Build & Test** (`.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`):
  - `BUILD SUCCESSFUL`
  - **25 suites / 86 tests — 0 Failures, 0 Errors, 0 Skipped** (`DuiMascotMotionTest` bổ sung kiểm chứng `DuiRigPoseCalculator` và lưu `MascotVisualStyle`).
  - Debug APK: `C:\Users\ADMIN\AppData\Local\Temp\EnziiDictBuild\app\outputs\apk\debug\app-debug.apk` (`95.88 MB`).
- **Cài đặt máy ảo**: Đã cài đặt thành công APK mới lên `emulator-5554` (`adb -s emulator-5554 install -r`).

---

## 4. Việc cần làm tiếp ở phiên sau
- Người dùng trải nghiệm thử Chú Dúi Hoạt hình 2D trên máy ảo `emulator-5554` (Trang chủ, Nói AI, và phần xem trước 5 biểu cảm trong Cài đặt), góp ý chỉnh dáng/chi tiết nếu cần trước khi commit/push và phát hành bản cập nhật mới (`AGENTS.md`).
