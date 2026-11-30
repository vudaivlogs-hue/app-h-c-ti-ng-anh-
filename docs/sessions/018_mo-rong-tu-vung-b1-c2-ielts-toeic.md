# Phiên 018 — Mở rộng Kho Bộ Từ Vựng B1–C2, IELTS & TOEIC (A1–C2 + Kỳ thi)

> **Ngày thực hiện**: 2026-11-30  
> **Mục tiêu**: Mở rộng hệ thống phân cấp trình độ/kỳ thi (`A1`, `A2`, `B1`, `B2`, `C1`, `C2`, `IELTS`, `TOEIC`), tách dữ liệu JSON theo gói dễ bảo trì, đồng bộ thông minh theo nhu cầu + nền nhẹ nhàng (không chạm Room schema v5), hiển thị linh vật Dúi Học Giả (`MascotMood.SMART`) cho nhóm nâng cao và ảnh minh họa `Coil` disk cache + fallback offline.

---

## 1. Các hạng mục đã hoàn thành

### 1.1 Model Phân cấp, Màu Badge & Linh vật Dúi Học Giả
- Tạo [VocabPackLevel.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/core/model/VocabPackLevel.kt):
  - Chuẩn hóa 8 mức `A1`, `A2`, `B1`, `B2`, `C1`, `C2`, `IELTS`, `TOEIC` với `isExamTrack`, `isHighLevel` (`B2`, `C1`, `C2`, `IELTS`, `TOEIC`), và `sortOrder`.
- Mở rộng bảng màu badge trong [Color.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/ui/theme/Color.kt) (`CefrIeltsBg`/`CefrIeltsFg` đỏ ruby, `CefrToeicBg`/`CefrToeicFg` vàng hổ phách) và cập nhật `CefrPill` trong [EnziiDesignComponents.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/ui/components/EnziiDesignComponents.kt).
- Nâng cấp [DuiMascotView.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/ui/components/DuiMascotView.kt) và [SessionRecapComponents.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/progress/SessionRecapComponents.kt):
  - Thêm `badgeOverride` vào `MascotState` và helper `mascotStateForVocabFilter(...)`.
  - Khi chọn lọc `B2`, `C1`, `C2`, `IELTS`, `TOEIC` trên Hub hoặc hoàn thành phiên ôn Flashcard ở nhóm nâng cao, chú Dúi chuyển sang sắc thái **`MascotMood.SMART`** kèm huy hiệu trình độ/kỳ thi tương ứng.

### 1.2 Dữ liệu Từ vựng Chuẩn Tách Riêng Theo Gói (`app/src/main/assets/`)
- Viết script sinh & kiểm tra chéo [generate_vocab_packs_advanced.py](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/scripts/generate_vocab_packs_advanced.py) (xác minh 0 trùng lặp `topicId` và `titleVi` với `vocab_packs_a1_b1.json`):
  - [vocab_packs_b1_c2.json](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/assets/vocab_packs_b1_c2.json): **13 chủ đề × 15 từ = 195 từ** (`B1+` 2 chủ đề, `B2` 4 chủ đề, `C1` 4 chủ đề, `C2` 3 chủ đề).
  - [vocab_pack_ielts.json](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/assets/vocab_pack_ielts.json): **5 chủ đề × 16 từ = 80 từ** (*Environment & Sustainability*, *Technology & Society*, *Education & Research*, *Economy & Globalization*, *Abstract & Argumentative*).
  - [vocab_pack_toeic.json](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/assets/vocab_pack_toeic.json): **5 chủ đề × 16 từ = 80 từ** (*Business & Meetings*, *Negotiation & Deals*, *Logistics & Operations*, *Banking & Budgeting*, *Travel & Hospitality*).
  - Cộng dồn toàn hệ thống (cùng `vocab_packs_a1_b1.json`): **38 chủ đề, 595 từ vựng** đầy đủ IPA, từ loại, nghĩa tiếng Việt, `collocation`, ví dụ song ngữ, `imageQuery`.

### 1.3 Seeder Tăng Dần & Ảnh Minh Họa Coil Disk Cache Offline-Safe
- Giữ nguyên Room schema **v5** (không cần migration hay đóng gói lại `dictionary.db`).
- Bổ sung `WordFolderDao.getBuiltInTopicKeys()` trong [WordFolderDao.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/data/local/dao/WordFolderDao.kt).
- Nâng cấp [VocabPackSeeder.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/core/database/VocabPackSeeder.kt):
  - Nạp nhanh `seedCoreIfNeeded()` (`A1–B1`) lúc khởi động tại [MainActivity.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/MainActivity.kt).
  - Nạp theo nhu cầu `seedForLevelIfNeeded(levelCode)` ngay khi người dùng chạm tab trình độ/kỳ thi.
  - Chạy nền nhẹ nhàng phần còn lại qua `VocabPackSeedScheduler.enqueueBackgroundPacksSeed(...)` (trì hoãn 4 giây sau `Application.onCreate()`, dùng `ExistingWorkPolicy.KEEP`).
  - Bảo toàn dữ liệu cũ: kiểm tra `topic_key` đã tồn tại, tránh va chạm tên thư mục cá nhân và hỗ trợ lưu `collocation` vào `dictionary_entries.collocations_json`.
- Tích hợp `io.coil-kt:coil-compose:2.7.0` ([libs.versions.toml](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/gradle/libs.versions.toml), [app/build.gradle.kts](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/build.gradle.kts)):
  - Cấu hình `ImageLoaderFactory` trong [EnziiApplication.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/EnziiApplication.kt) với `diskCache` tối đa `25 MB` (`vocab_image_cache`) và `respectCacheHeaders(false)`.
  - Tạo [VocabImageCatalog.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/core/database/VocabImageCatalog.kt) và [VocabIllustrationBanner.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/ui/components/VocabIllustrationBanner.kt) hiển thị gợi ý trực quan & fallback hoàn toàn offline trên mặt sau Flashcard.

### 1.4 Giao diện Chọn Bộ Từ Vựng (`SrsViewModel` & `FlashcardScreen`)
- Nâng cấp [SrsViewModel.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/srs/SrsViewModel.kt) và [FlashcardScreen.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/srs/FlashcardScreen.kt):
  - Dải filter `LazyRow`: `Tất cả`, `A1`, `A2`, `B1`, `B2`, `C1`, `C2`, `IELTS`, `TOEIC` sắp xếp đúng thứ tự `VocabPackLevel.sortOrder`.
  - Hiển thị chú Dúi + thông điệp động theo từng cấp độ/kỳ thi và trạng thái `CircularProgressIndicator` khi đang nạp gói theo nhu cầu.

---

## 2. Kết quả Kiểm thử & Build

- Chạy `python scripts\generate_vocab_packs_advanced.py`: xuất đủ 3 file JSON mới, xác minh 38 chủ đề duy nhất không trùng lặp.
- Mở rộng [VocabPacksMigrationAndSeedTest.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/test/java/com/enziidict/app/data/local/VocabPacksMigrationAndSeedTest.kt) (xác thực toàn bộ 4 file JSON, kiểm tra `VocabPackLevel.isHighLevelCode`, kiểm thử nâng cấp tăng dần từ A1–B1 lên 38 chủ đề / 595 từ & idempotent).
- Chạy `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`:
  - **`BUILD SUCCESSFUL in 2m 1s`** (sạch cảnh báo Kotlin).
  - Unit & Robolectric tests: **`59/59` passed** trên **`18` suites** (`0` fail, `0` error, `0` skipped).
  - Debug APK: `99,198,019` bytes (`~94.60 MB`).
- Cài đặt lên máy ảo `emulator-5554`: `adb -s emulator-5554 install -r` -> **`Performing Streamed Install` / `Success`**.

---

## 3. Lưu ý & Việc tồn đọng cho Phiên sau
1. Kiểm thử trực tiếp trên máy ảo `Enzii_Pixel_API34` (`emulator-5554`): chuyển qua các filter `B2`, `C1`, `C2`, `IELTS`, `TOEIC` tại tab **Sổ tay**, kiểm tra chú Dúi Học Giả, Collocations & banner minh họa ở mặt sau Flashcard.
2. Sau khi người dùng xác nhận ổn trên máy ảo, mới thực hiện `git commit`, `git push origin main` và tạo tag Release (`v0.6.0`) theo quy tắc `AGENTS.md`.
