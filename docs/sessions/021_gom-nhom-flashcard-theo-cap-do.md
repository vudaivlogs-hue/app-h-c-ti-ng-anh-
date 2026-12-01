# Phiên 021 — Tái cấu trúc Hub Flashcard dạng Thẻ Nhóm Thu Gọn Theo Cấp Độ

> **Ngày thực hiện**: 2026-12-01  
> **Mục tiêu**: Giữ gọn khu vực **"Thư mục của tôi"** trên màn hình Sổ tay (bỏ danh sách liệt kê từ & khung gợi ý dài bên dưới để giao diện gọn gàng), đồng thời gom 38 chủ đề vào 8 **Thẻ Nhóm thu gọn (Expandable Group Cards)** theo trình độ/kỳ thi (`A1`, `A2`, `B1`, `B2`, `C1`, `C2`, `IELTS`, `TOEIC`) có nút **"Học cả nhóm"** và mở xổ danh sách chủ đề con bằng `AnimatedVisibility`.

---

## 1. Các hạng mục đã hoàn thành

### 1.1 Truy vấn học gộp theo Cấp độ & Model Nhóm
- Cập nhật [VocabPackLevel.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/core/model/VocabPackLevel.kt) thêm `groupTitleVi` rõ nghĩa (*Cơ bản (A1)*, *Sơ trung cấp (A2)*, *Trung cấp (B1)*, *Trung cao cấp (B2)*, *Cao cấp (C1)*, *Tinh thông (C2)*, *Luyện thi IELTS*, *Luyện thi TOEIC*).
- Bổ sung 2 truy vấn gộp theo cấp độ trong [SavedWordDao.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/data/local/dao/SavedWordDao.kt) (không thay đổi Room schema v5):
  - `getDueWordsByCefrLevel(cefrLevel, nowMillis, limit = 200)`
  - `getAllWordsByCefrLevel(cefrLevel, limit = 200)`
  - Chỉ lấy từ thuộc các bộ chủ đề hệ thống (`f.is_built_in = 1`), loại trừ thư mục cá nhân.

### 1.2 State Gom Nhóm & Luồng "Học cả nhóm" (`SrsViewModel`)
- Nâng cấp [SrsViewModel.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/srs/SrsViewModel.kt):
  - Thêm `VocabLevelGroupUi(level, topics, totalCount, masteredCount, dueCount)` và các trạng thái `levelGroups`, `expandedLevelCode`, `loadingLevelCode`.
  - `toggleExpandLevelGroup(levelCode)`: mặc định thu gọn toàn bộ 8 nhóm; khi chạm mở một nhóm sẽ tự động nạp `seedForLevelIfNeeded` nếu dữ liệu nhóm đó chưa sẵn sàng.
  - `startLevelGroupStudy(level)`: nạp/đảm bảo đầy đủ chủ đề thuộc cấp độ, lấy danh sách thẻ đến hạn (hoặc toàn bộ từ trong nhóm nếu không còn thẻ đến hạn) và mở thẳng `FlashcardReviewMode`.
  - Giữ nguyên luồng ôn từng chủ đề (`startBuiltInTopicStudy`), nút ôn nhanh thẻ đến hạn (`startQuickDueReview`), nạp ảnh minh họa Coil 50MB + prefetch 2 thẻ kế tiếp.

### 1.3 Giao diện Hub Flashcard Tinh Gọn (`FlashcardScreen`)
- Tái cấu trúc [FlashcardScreen.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/srs/FlashcardScreen.kt):
  - Giữ gọn khu vực **"Thư mục của tôi"** (dải thẻ thư mục cá nhân cuộn ngang, tạo/đổi tên/xóa thư mục tùy chỉnh, thanh tóm tắt & nút **"Ôn/Học"**), **loại bỏ hoàn toàn danh sách từ & khung gợi ý dài** bên dưới để màn hình Sổ tay gọn gàng.
  - Xây dựng `FlashcardHubScreen` gồm Header gọn (linh vật chú Dúi đổi sang `MascotMood.SMART` khi mở nhóm `B2–C2`/`IELTS`/`TOEIC` + tổng tiến độ + nút **"Ôn nhanh"**), khu vực **"Thư mục của tôi"** và danh sách 8 `LevelGroupCard`:
    - Mỗi `LevelGroupCard` hiển thị `CefrPill`, tên nhóm, số chủ đề con + tiến độ `đã_thuộc/tổng`, `LinearProgressIndicator` mảnh theo màu cấp độ, nút **"Học cả nhóm"** và mũi tên xoay mượt.
    - Khi chạm thẻ nhóm, `AnimatedVisibility` mở xổ các dòng `TopicSubRow` tối giản (icon + tên chủ đề + `đã_thuộc/tổng` + mũi tên, chạm để vào màn hình Flashcard).
  - Giữ nguyên hoàn toàn giao diện học thẻ `FlashcardReviewMode` kiểu 4English (lật 3D, ảnh minh họa Coil + shimmer/fallback vector, menu cài đặt ảnh góc trên phải, đánh giá SM-2, `FlashcardRecapCard`).

---

## 2. Kết quả Kiểm thử & Build

- Mở rộng [VocabPacksMigrationAndSeedTest.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/test/java/com/enziidict/app/data/local/VocabPacksMigrationAndSeedTest.kt) xác minh `getDueWordsByCefrLevel` / `getAllWordsByCefrLevel` trả về chính xác `A1 = 80`, `B1 = 110`, `IELTS = 80`, `TOEIC = 80` và không lẫn từ trong thư mục cá nhân.
- Chạy `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`:
  - **`BUILD SUCCESSFUL in 3m 9s`** (0 lỗi, 0 cảnh báo Kotlin).
  - Unit & Robolectric tests: **`64/64` passed** trên **`19` suites** (`0` fail, `0` error, `0` skipped).
  - Debug APK: `99,314,170` bytes (`~94.71 MB`).

---

## 3. Lưu ý & Việc tiếp theo
1. Mở máy ảo `start-emulator.bat`, cài bản Debug mới nhất để kiểm thử trực tiếp 8 Thẻ Nhóm thu gọn, thao tác mở/thu gọn từng cấp độ và nút **"Học cả nhóm"**.
2. Sau khi xác nhận ổn trên máy ảo, mới thực hiện `git commit`, `git push origin main` và tạo tag Release tiếp theo (`v0.6.1` hoặc `v0.7.0`) theo quy trình `AGENTS.md`.
