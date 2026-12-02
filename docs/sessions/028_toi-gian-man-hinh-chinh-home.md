# Phiên 028 — Thiết kế lại Màn hình chính (`HomeScreen`) tối giản & Dời Lộ trình vào Cài đặt

- **Ngày thực hiện**: 2026-12-02
- **Mục tiêu**: Thiết kế lại `HomeScreen` của **Enzii Dict** theo phong cách tối giản, thoáng mắt, tập trung hoàn toàn vào 5 thẻ truy cập nhanh các chức năng học cốt lõi (tương thích Light/Dark Mode), đồng thời dời toàn bộ khu vực xem và chỉnh sửa **Lộ trình & Mục tiêu học tập** vào `SettingsScreen`.

---

## 1. Quyết định Kỹ thuật & Thay đổi Chính

1. **Dọn dẹp `HomeScreen` & Chuyển Lộ trình học vào `SettingsScreen`**:
   - Loại bỏ khỏi `HomeScreen`: thẻ **Lộ trình học tập (Roadmap Card)**, banner tooltip chú Dúi dài, thẻ lịch Streak 7 ngày/Freeze/Daily Quests, Từ vựng mỗi ngày, thẻ Đọc/Dịch và popup Luyện thi lúc mới mở app.
   - `SettingsViewModel.kt` & `SettingsScreen.kt`:
     - Inject `WordFolderDao` để tải danh sách chủ đề ưu tiên (`recommendedTopicNames`) khớp với mục tiêu `goalTrack`.
     - Nâng cấp thẻ **"Lộ trình & Mục tiêu học tập"** ngay đầu `SettingsScreen`: hiển thị badge mục tiêu (`A1–A2`, `B1–B2`, `C1–C2`, `IELTS`, `TOEIC`), mô tả, cam kết ngày (`phút/ngày • thẻ SRS • XP/ngày`), các chip chủ đề ưu tiên theo lộ trình và nút **"Chỉnh sửa lộ trình & mục tiêu"**.
2. **Thiết kế `HomeScreen` tối giản với Header gọn & 5 Thẻ Chức năng 1 chạm**:
   - `MainActivity.kt`: Ẩn `TopAppBar` mặc định khi đang ở tab `HOME` (tránh lặp 2 thanh tiêu đề), chỉ giữ ở 4 tab còn lại.
   - `HomeViewModel.kt`: Gọn nhẹ hóa, kết nối trực tiếp `FocusLockRepository.observeEvaluation()` cùng Streak/XP và số liệu SRS (`dueCardsCount`, `learnedCount`, `totalSavedCount`).
   - `HomeScreen.kt`:
     - **Header tối giản**: Linh vật chú Dúi nhỏ (`48.dp`), lời chào `"Học thôi nào!"`, badge **Streak** (`🔥 X ngày`) + **XP** (`⚡ X/Y XP`) có thể chạm để mở `LearningSummaryScreen`, và nút **Cài đặt** (kèm chấm đỏ nếu có bản cập nhật mới).
     - **Thẻ 1 – Ôn tập SRS & Học nhanh**: Hiển thị chính xác `{dueCardsCount} thẻ đến hạn hôm nay · {learnedCount} từ đã học`, nút **"Học nhanh 3 phút"**, chạm vào thẻ mở phiên ôn SRS (hoặc hiện hộp thoại hướng dẫn sang Bộ từ vựng nếu `dueCount == 0`).
     - **Thẻ 2 – Bộ từ vựng Flashcard**: Mở thẳng kho `A1–C2`, `IELTS`, `TOEIC` (1.240 từ).
     - **Thẻ 3 – Luyện thi 4 kỹ năng**: Mở Trung tâm Luyện thi (`A1–B1`, `B2–C2`, `IELTS`, `TOEIC` — Mini Test & Full Test).
     - **Thẻ 4 – Nói AI & Shadowing**: Gồm 2 nút 1 chạm **"Nói AI"** và **"Shadowing"**.
     - **Thẻ 5 – Focus App Lock**: Thẻ trạng thái gọn nhẹ hiển thị trạng thái khóa hiện tại, tiến độ mở khóa hôm nay (`phút`, `từ/câu` + `LinearProgressIndicator`) và lối tắt mở `FocusLockScreen`.

---

## 2. Danh sách File Đã Tạo / Sửa

- **Tạo mới**:
  - `docs/sessions/028_toi-gian-man-hinh-chinh-home.md`
- **Cập nhật**:
  - `app/src/main/java/com/enziidict/app/feature/home/HomeViewModel.kt`
  - `app/src/main/java/com/enziidict/app/feature/home/HomeScreen.kt`
  - `app/src/main/java/com/enziidict/app/feature/settings/SettingsViewModel.kt`
  - `app/src/main/java/com/enziidict/app/feature/settings/SettingsScreen.kt`
  - `app/src/main/java/com/enziidict/app/MainActivity.kt`
  - `docs/PROJECT_STATE.md`

---

## 3. Kết quả Kiểm chứng

- Lệnh kiểm thử: `$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"; .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`
- Kết quả: **`BUILD SUCCESSFUL`**
  - Unit & Robolectric Tests: **78/78 PASS** (`23` suites, `0` failed).
  - Debug APK: `app-debug.apk` (`112,277,044` bytes ≈ `107.08 MB`), đã cài đặt thành công (`Success`) lên `emulator-5554`.

---

## 4. Đầu việc Còn tồn đọng

- Chờ người dùng test trực tiếp giao diện `HomeScreen` tối giản (Light Mode & Dark Mode) và mục **Lộ trình & Mục tiêu học tập** trong `SettingsScreen` trên máy ảo / điện thoại.
- Giữ mã nguồn ở local (chưa `git commit`/`push`/tạo Release tag theo `AGENTS.md`) tới khi người dùng xác nhận xong.
