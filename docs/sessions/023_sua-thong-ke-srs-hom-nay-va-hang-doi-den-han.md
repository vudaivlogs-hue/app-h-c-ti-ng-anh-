# Phiên 023 — Sửa Logic Thống Kê "SRS hôm nay" & Hàng Đợi Ôn Tập Đến Hạn

> **Ngày thực hiện**: 2026-12-01  
> **Mục tiêu**: Khắc phục lỗi toàn bộ từ vựng mẫu pre-seed chưa từng học bị tính là "thẻ đến hạn hôm nay", tách bạch **Từ mới chưa học** với **Từ đã đưa vào lộ trình SRS**, bổ sung `learnedCount`, hộp thoại thân thiện khi `dueCount == 0` trên `HomeScreen` và unit test kiểm chứng.

---

## 1. Các hạng mục đã hoàn thành

### 1.1 Chuẩn hóa Truy vấn Room DAO (`SavedWordDao` & `WordFolderDao`)
- Cập nhật [SavedWordDao.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/data/local/dao/SavedWordDao.kt):
  - `observeDueCount(nowMillis)`, `getDueWords(nowMillis, limit)`, `getDueWordsByFolderId(...)`, `getDueWordsByCefrLevel(...)`: chỉ tính là đến hạn khi `next_review_at > 0 AND next_review_at <= :nowMillis` **VÀ** từ đó đã từng được người dùng học (`COALESCE(last_reviewed_at, 0) > 0 OR repetitions > 0`) hoặc là từ cá nhân người dùng tự lưu (`f.is_built_in = 0`). Mọi từ pre-seed trong kho A1–C2/IELTS/TOEIC chưa từng học tuyệt đối không bị tính là đến hạn (kể cả dữ liệu cũ nâng cấp từ bản trước).
  - Thêm `observeLearnedCount()`: đếm tổng số từ đã từng học/đánh giá ít nhất 1 lần (`COALESCE(last_reviewed_at, 0) > 0 OR repetitions > 0`).
- Đồng bộ [WordFolderDao.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/data/local/dao/WordFolderDao.kt) `observeFoldersWithCounts(nowMillis)` theo đúng điều kiện trên.

### 1.2 Khởi tạo Pre-seed An Toàn (`VocabPackSeeder`)
- Cập nhật [VocabPackSeeder.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/core/database/VocabPackSeeder.kt): các từ pre-seed khởi tạo `repetitions = 0`, `lastReviewedAt = 0L`, `nextReviewAt = 0L` để không tự lọt vào hàng đợi đến hạn.

### 1.3 Giao diện & Luồng Bấm Thẻ "SRS hôm nay" (`HomeViewModel`, `HomeScreen`, `MainActivity`, `FlashcardScreen`)
- Cập nhật [HomeViewModel.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/home/HomeViewModel.kt) thêm `learnedCount` từ `observeLearnedCount()`.
- Cập nhật [HomeScreen.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/home/HomeScreen.kt):
  - Thẻ **"SRS hôm nay"** hiển thị số chính `dueCardsCount` và dòng mô tả phụ `"{dueCount} thẻ đến hạn • {learnedCount} đã học"`.
  - Khi bấm thẻ:
    - Nếu `dueCardsCount > 0`: chuyển sang tab Sổ tay và tự động mở ngay phiên ôn tập chỉ gồm các thẻ **đã học & đến hạn** (`autoStartDueReview = true` qua [MainActivity.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/MainActivity.kt) & [FlashcardScreen.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/srs/FlashcardScreen.kt)).
    - Nếu `dueCardsCount == 0`: hiển thị `AlertDialog` thân thiện cùng chú Dúi `HAPPY` và nút **"Chọn chủ đề học mới"** dẫn sang Hub chọn chủ đề.

---

## 2. Kết quả Kiểm thử & Build

- Bổ sung unit test `pre-seeded 1240 built-in words report zero dueCount and zero learnedCount until actually studied` trong [VocabPacksMigrationAndSeedTest.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/test/java/com/enziidict/app/data/local/VocabPacksMigrationAndSeedTest.kt):
  - Xác nhận khi nạp toàn bộ 1.240 từ pre-seed mà chưa học từ nào -> `totalCount == 1240`, `dueCount == 0`, `learnedCount == 0`, `getDueWords().isEmpty()`.
  - Xác nhận ngay sau khi người dùng đánh giá 1 thẻ và đến hạn -> `learnedCount == 1`, `dueCount == 1`.
- Chạy `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`:
  - **`BUILD SUCCESSFUL in 5m 36s`** (0 lỗi, 0 cảnh báo).
  - Unit & Robolectric tests: **`64/64` passed** trên **`19` suites** (`0` fail, `0` error, `0` skipped).
  - Debug APK: `99,653,771` bytes (`~95.04 MB`).

---

## 3. Việc tiếp theo
1. Kiểm thử trực tiếp trên máy ảo `emulator-5554`: kiểm tra thẻ **"SRS hôm nay"** trên Home (hiển thị `0` / `0 thẻ đến hạn • 0 đã học` khi chưa học, bấm vào hiện hộp thoại chuyển sang chọn chủ đề học mới; học thử 1 thẻ rồi quay lại Home xem `learnedCount` tăng đúng).
2. Khi bạn xác nhận đã test ổn trên máy ảo, thực hiện commit, push lên GitHub và tạo tag Release **`v0.7.0`** phát hành OTA.
