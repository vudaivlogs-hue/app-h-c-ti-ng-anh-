# Phiên 029 — Cập nhật bố cục `HomeScreen`: Luyện thi + Focus App Lock ở trên & Lưới 6 kỹ năng tối giản

- **Ngày thực hiện**: 2026-12-02
- **Mục tiêu**: Cập nhật `HomeScreen` của **Enzii Dict** theo bố cục gọn nhất: xóa bỏ thẻ/nút "Học nhanh 3 phút", giữ thẻ nổi **Luyện thi** + thẻ **Focus App Lock** ở phía trên, và tổ chức khu vực bên dưới thành **lưới 2 cột 6 thẻ chỉ hiển thị icon/linh vật + tên chức năng ngắn gọn** (không mô tả phụ), đồng bộ Light Mode / Dark Mode.

---

## 1. Quyết định Kỹ thuật & Thay đổi Chính

1. **Hỗ trợ điều hướng theo kỹ năng vào `ExamHubScreen`**:
   - `ExamHubViewModel.kt`: thay `applyInitialTrack(...)` bằng `applyInitialSelection(track: ExamTrack?, skill: ExamSkill?)` để mở thẳng đúng cấp độ và tab kỹ năng (`WRITING`, `LISTENING`, v.v.).
   - `ExamHubScreen.kt`: thêm tham số `initialSkill: ExamSkill? = null` và kích hoạt qua `LaunchedEffect(initialTrack, initialSkill)`.
2. **Thiết kế lại `HomeScreen.kt` (không "Học nhanh 3 phút", chỉ tên chức năng trên thẻ)**:
   - Xóa `SrsQuickReviewCard`, nút `"Học nhanh 3 phút"`, `NoDueCardsDialog` và toàn bộ chú thích/mô tả dài trên thẻ.
   - Bố cục từ trên xuống:
     1. **Header tối giản**: chú Dúi nhỏ (`44.dp`), `"Enzii Dict"`, chip Streak & XP (mở Tổng kết học tập), nút Cài đặt.
     2. **Thẻ nổi Luyện thi** ở phía trên: chú Dúi `SMART` + biểu tượng + tiêu đề **"Luyện thi"** → mở `ExamHubScreen`.
     3. **Thẻ Focus App Lock**: hiển thị tiêu đề **"Focus App Lock"** + badge trạng thái ngắn (`Chưa bật` / `Đang khóa` / `Đã mở khóa` / `Khẩn cấp`) → mở `FocusLockScreen`.
     4. **Lưới 2 cột 6 chức năng học** (3 hàng × 2 cột, chỉ icon + tên ngắn gọn, không mô tả phụ):
        - **Luyện nói Shadowing** → `ShadowingScreen`
        - **Từ vựng Flashcard** → tab `SRS` (Flashcard)
        - **Luyện đọc** → `ReadingScreen`
        - **Luyện viết** → `ExamHubScreen` (tab `WRITING`)
        - **Ngữ pháp** → tab `Translate` (Dịch & Ngữ pháp AI)
        - **Luyện nghe** → `ExamHubScreen` (tab `LISTENING`)
3. **Cập nhật điều hướng `MainActivity.kt`**:
   - Bổ sung `initialExamSkill` khi mở `ExamHubScreen` từ các ô lưới **Luyện viết** / **Luyện nghe**.

---

## 2. Danh sách File Đã Tạo / Sửa

- **Tạo mới**:
  - `docs/sessions/029_bo-cuc-home-luoi-6-ky-nang.md`
- **Cập nhật**:
  - `app/src/main/java/com/enziidict/app/feature/exam/ExamHubViewModel.kt`
  - `app/src/main/java/com/enziidict/app/feature/exam/ExamHubScreen.kt`
  - `app/src/main/java/com/enziidict/app/feature/home/HomeScreen.kt`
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

- Chờ người dùng kiểm tra giao diện `HomeScreen` mới trên `emulator-5554` (Light Mode & Dark Mode) và kiểm tra điều hướng của cả 6 ô lưới.
- Giữ mã nguồn ở local (chưa `git commit`/`push`/tạo tag Release theo `AGENTS.md`).
