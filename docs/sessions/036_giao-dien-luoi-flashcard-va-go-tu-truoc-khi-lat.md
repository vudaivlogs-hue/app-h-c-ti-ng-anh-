# Phiên 036 — Thiết kế lại Giao diện Lưới Flashcard & Cổng Ghi từ Bắt buộc trước khi Lật thẻ

> **Ngày**: 2026-12-13  
> **Mục tiêu**: Thiết kế lại Hub Flashcard thành dạng ô lưới 2 cột tối giản (chỉ giữ tiêu đề, lược bỏ toàn bộ chú thích/số đếm rườm rà) và bổ sung cơ chế Active Recall bắt buộc người học gõ/dịch lại từ vựng trước khi được lật thẻ.

---

## 1. Các Quyết định Kỹ thuật

1. **Giao diện Lưới 2 cột & Chỉ giữ Tiêu đề (`FlashcardScreen`, `FlashcardComponents`)**:
   - **Kho chủ đề**: Thay danh sách thẻ dọc mở rộng tại chỗ bằng lưới 2 cột gồm 8 ô cấp độ (`A1`, `A2`, `B1`, `B2`, `C1`, `C2`, `IELTS`, `TOEIC`) qua `LevelGridTile` (chỉ gồm pill cấp độ + tiêu đề).
   - **Màn hình chủ đề con (`LevelTopicsGridScreen`)**: Khi bấm vào 1 cấp độ, mở màn hình lưới 2 cột (`LazyVerticalGrid(columns = GridCells.Fixed(2))`) hiển thị các `TopicGridTile` chỉ có icon + tên chủ đề, giữ nút **Học cả nhóm** ở thanh tiêu đề và `BackHandler` để quay lại Hub 8 cấp độ.
   - **Lược bỏ toàn bộ chú thích/ghi chú**: Dọn sạch dòng phụ dưới header (`Đến hạn...`), badge số đếm trên `FolderFilterCard`, tổng đếm `8/1240 đã thuộc`, ghi chú dưới mặt trước (`Chạm vào thẻ...`) và dòng `SM-2: EF...` ở mặt sau.

2. **Cơ chế Ghi từ Ngẫu nhiên theo từng thẻ & Mở thẻ sau khi gõ (`FlashcardRecallValidator`, `SrsViewModel`, `FlashcardComponents`)**:
   - Tạo [FlashcardRecallValidator.kt](../../app/src/main/java/com/enziidict/app/feature/srs/FlashcardRecallValidator.kt) chấm đối chiếu linh hoạt 2 chiều:
     - **Gõ tiếng Anh (`TYPE_ENGLISH`)**: Mặt trước ẩn từ tiếng Anh/IPA, hiển thị nghĩa tiếng Việt + nút **Nghe UK / Nghe US**, người học gõ lại từ tiếng Anh.
     - **Dịch tiếng Việt (`TRANSLATE_VI`)**: Mặt trước hiển thị từ tiếng Anh + IPA + audio, người học gõ nghĩa tiếng Việt (hỗ trợ cả có dấu và không dấu, tách nghĩa theo dấu `,`/`;`/`/`, bỏ phần chú thích ngoặc đơn).
   - **Ngẫu nhiên theo từng thẻ**: `SrsViewModel` tự động random `TYPE_ENGLISH` hoặc `TRANSLATE_VI` mỗi khi mở thẻ mới (không hiển thị thanh chọn thủ công từng loại).
   - **Mở thẻ ngay sau khi gõ**: Người học chỉ cần gõ câu trả lời (không trống) rồi bấm **Mở thẻ** (hoặc phím Done trên bàn phím); app chấm đúng/sai (kèm âm thanh phản hồi Micro-SFX) và **lật mở thẻ ngay lập tức** dù câu trả lời đúng hay chưa khớp, hiển thị nhãn **"Bạn gõ: ... • Chính xác / Chưa khớp"** ở mặt sau để đối chiếu và chấm SM-2.
   - Bổ sung `Modifier.imePadding()` ở `FlashcardReviewMode` để bàn phím ảo không che ô nhập liệu và nút **Mở thẻ**.

---

## 2. Danh sách File Đã Thêm / Sửa

- **Thêm mới**:
  - `app/src/main/java/com/enziidict/app/feature/srs/FlashcardRecallValidator.kt`
  - `app/src/test/java/com/enziidict/app/feature/srs/FlashcardRecallValidatorTest.kt`
- **Cập nhật**:
  - `app/src/main/java/com/enziidict/app/feature/srs/SrsViewModel.kt`
  - `app/src/main/java/com/enziidict/app/feature/srs/FlashcardScreen.kt`
  - `app/src/main/java/com/enziidict/app/feature/srs/FlashcardComponents.kt`
  - `docs/PROJECT_STATE.md`

---

## 3. Kết quả Kiểm thử & Build

```powershell
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain
```

- **Kết quả**: `BUILD SUCCESSFUL`
- **Unit & Robolectric Tests**: **28 suites / 96 tests — 0 failures, 0 errors, 0 skipped**.
- **Compiler Warnings**: 0 warnings.
- **Debug APK**: `100,293,608` bytes (`95.65 MB`) tại `C:\Users\ADMIN\AppData\Local\Temp\EnziiDictBuild\app\outputs\apk\debug\app-debug.apk`.

---

## 4. Đầu việc Còn tồn đọng

- Chưa commit, push lên GitHub hoặc tạo tag Release theo quy tắc `AGENTS.md`. Chờ người dùng cài thử bản Debug local trên máy ảo/thiết bị Android và xác nhận trải nghiệm trước khi phát hành.
