# Phiên 020 — Tổng kết Kho Từ Vựng A1–C2 / IELTS / TOEIC, Ảnh Minh Họa Flashcard & Phát hành `v0.6.0`

> **Ngày thực hiện**: 2026-12-01 (Tổng kết chuỗi triển khai từ phiên 017 → 019 & phát hành `v0.6.0`)  
> **Mục tiêu**: Đóng gói ngữ cảnh toàn bộ đợt nâng cấp **Kho Bộ Từ Vựng Mẫu A1–C2 + IELTS + TOEIC**, hệ thống **Hình ảnh minh họa Flashcard** (Coil 50MB DiskCache + `VocabImageResolver` + Fallback vector offline), và ghi nhận trạng thái sau khi push `origin/main` + tag Release `v0.6.0`.

---

## 1. Những gì đã hoàn thành

### 1.1 Kho Bộ Từ Vựng Mẫu CEFR `A1–C2` & Luyện thi `IELTS` / `TOEIC`
- **4 bộ dữ liệu JSON tách biệt trong `app/src/main/assets/`** (tổng **38 chủ đề**, **595 từ vựng** chuẩn, 0 trùng lặp `topicId`/`titleVi`):
  - [vocab_packs_a1_b1.json](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/assets/vocab_packs_a1_b1.json): **15 chủ đề × 16 từ = 240 từ** (`A1`, `A2`, `B1`).
  - [vocab_packs_b1_c2.json](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/assets/vocab_packs_b1_c2.json): **13 chủ đề × 15 từ = 195 từ** (`B1+`, `B2`, `C1`, `C2`).
  - [vocab_pack_ielts.json](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/assets/vocab_pack_ielts.json): **5 chủ đề × 16 từ = 80 từ** luyện thi IELTS Academic.
  - [vocab_pack_toeic.json](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/assets/vocab_pack_toeic.json): **5 chủ đề × 16 từ = 80 từ** luyện thi TOEIC Công sở.
  - Đầy đủ IPA, từ loại, nghĩa tiếng Việt, `collocation` + `collocationVi` (cho B1+–C2/IELTS/TOEIC), ví dụ song ngữ, `imageQuery`.
- **Database Room v5 & Nạp thông minh (`idempotent`)**:
  - Mở rộng `WordFolder` (`is_built_in`, `cefr_level`, `topic_key`, `idx_word_folders_topic_key`), nâng cấp [EnziiDatabase.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/data/local/EnziiDatabase.kt) lên `version = 5`, bổ sung `MIGRATION_4_5` tại [EnziiDatabaseMigrations.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/data/local/EnziiDatabaseMigrations.kt) và đóng gói lại `dictionary.db` (`113,933` từ điển + `5` bài đọc, `32.07 MB`).
  - [VocabPackSeeder.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/core/database/VocabPackSeeder.kt) nạp lõi `A1–B1` nhanh lúc khởi động (`seedCoreIfNeeded()`), nạp tức thì gói khi người dùng chọn filter (`seedForLevelIfNeeded`), đồng thời chạy nền `VocabPackSeedWorker` (trì hoãn 4 giây) bổ sung các chủ đề còn thiếu mà không đụng chạm thư mục cá nhân hay tiến độ SM-2 cũ.
- **UI Hub & Linh vật Dúi Học Giả**:
  - [VocabPackLevel.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/core/model/VocabPackLevel.kt), badge màu riêng cho `IELTS` / `TOEIC` (`CefrPill`), dải filter `Tất cả / A1 / A2 / B1 / B2 / C1 / C2 / IELTS / TOEIC`.
  - Chú Dúi chuyển sang sắc thái `MascotMood.SMART` ở các cấp độ cao (`B2`, `C1`, `C2`, `IELTS`, `TOEIC`) cả trên Header chọn chủ đề ([DuiMascotView.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/ui/components/DuiMascotView.kt)) lẫn thẻ tổng kết sau phiên ([SessionRecapComponents.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/progress/SessionRecapComponents.kt)).

### 1.2 Hình ảnh Minh họa Trực quan Flashcard (Coil 50MB Cache & Fallback Offline)
- Tích hợp `io.coil-kt:coil-compose:2.7.0`, cấu hình `ImageLoaderFactory` trong [EnziiApplication.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/EnziiApplication.kt) với `DiskCache` **50 MB** (`vocab_image_cache`), `MemoryCache` `20%`, `.respectCacheHeaders(false)` và `User-Agent` chuẩn Wikimedia.
- Xây dựng [VocabImageResolver.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/core/network/VocabImageResolver.kt): phân giải ảnh qua `explicitImageUrl` -> cache cục bộ `SharedPreferences` + `ConcurrentHashMap` -> **Wikipedia REST Page Summary** -> **Wikimedia Commons MediaWiki Search** (`buildOptimizedQuery`, lọc `.svg`/logo/flag/disambiguation).
- Tạo `FlashcardIllustrationCard` tại [VocabIllustrationBanner.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/ui/components/VocabIllustrationBanner.kt) (shimmer skeleton + fallback đồ họa vector chủ đề thẩm mỹ khi offline hoặc từ trừu tượng) cùng menu cài đặt (`Tune`) góc trên phải [FlashcardScreen.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/srs/FlashcardScreen.kt) lưu qua [SettingsDataStore.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/core/network/SettingsDataStore.kt) (**"Hiển thị ảnh minh họa"** & **"Đặt ảnh ở mặt trước"**).

### 1.3 Kiểm thử, Build & Phát hành GitHub (`v0.6.0`)
- Chạy `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`:
  - **`BUILD SUCCESSFUL`**, **`64/64` tests passed** trên **`19` suites** (`0` fail, `0` error, `0` skipped).
  - Debug APK: `99,314,170` bytes (`~94.71 MB`, không nhúng ảnh tĩnh làm phình APK), cài đặt thành công lên `emulator-5554`.
- Đẩy lên GitHub: commit `1db84fe` trên `origin/main` và annotated tag **`v0.6.0`** (`7417a9aa457c4d8f9d258a26953e0ad68070e493`) kích hoạt CI build APK Release ký số cho cập nhật OTA.

---

## 2. Các File Chính Đã Tạo / Sửa
- **Scripts & Assets**: `scripts/generate_vocab_packs_a1_b1.py`, `scripts/generate_vocab_packs_advanced.py`, `scripts/build_dictionary_db.py`, `app/src/main/assets/dictionary.db`, `vocab_packs_a1_b1.json`, `vocab_packs_b1_c2.json`, `vocab_pack_ielts.json`, `vocab_pack_toeic.json`.
- **Database & Core**: `WordFolder.kt`, `EnziiDatabase.kt`, `EnziiDatabaseMigrations.kt`, `DatabaseModule.kt`, `WordFolderDao.kt`, `SavedWordDao.kt`, `DictionaryRepository.kt`, `VocabPackSeeder.kt`, `VocabImageCatalog.kt`, `VocabPackLevel.kt`, `VocabImageResolver.kt`, `SettingsDataStore.kt`, `EnziiApplication.kt`, `MainActivity.kt`.
- **UI & Feature**: `Color.kt`, `EnziiDesignComponents.kt`, `DuiMascotView.kt`, `VocabIllustrationBanner.kt`, `SaveToFolderBottomSheet.kt`, `SessionRecapComponents.kt`, `SrsViewModel.kt`, `FlashcardScreen.kt`.
- **Tests**: `VocabPacksMigrationAndSeedTest.kt`, `VocabImageResolverTest.kt`, `WordFolderMigrationTest.kt`, `StudyProgressMigrationAndLogicTest.kt`, `FocusLockMigrationAndPolicyTest.kt`.

---

## 3. Các Lỗi Đã Khắc Phục Trong Đợt Nâng Cấp
1. **Nguy cơ mất `saved_words` khi migrate v4 → v5**: Tránh `DROP TABLE word_folders` (có `ON DELETE CASCADE` sang `saved_words`); dùng `ALTER TABLE word_folders ADD COLUMN ...` an toàn.
2. **Lỗi mismatch Room asset validation với `dictionary.db`**: Không khai báo SQL `DEFAULT` trong `build_dictionary_db.py` hay `@ColumnInfo(defaultValue = ...)` trên `WordFolder.kt`.
3. **Lỗi biên dịch `VocabIllustrationBanner.kt`**: Sửa tên tham số `hex` → `colorHex` khi gọi `parseFolderColor(...)` và thay `Icons.Default.Article` deprecated sang `Icons.AutoMirrored.Filled.Article`.
4. **Lỗi Robolectric SQLite `PRAGMA journal_mode=WAL` trên Windows (`SQLITE_CANTOPEN`)**: Chỉ định `.setJournalMode(RoomDatabase.JournalMode.TRUNCATE)` cho test DB file ở [VocabPacksMigrationAndSeedTest.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/test/java/com/enziidict/app/data/local/VocabPacksMigrationAndSeedTest.kt).
5. **Chặn Wikimedia HTTP 403 & giữ cache offline**: Gắn header `User-Agent` cho cả `VocabImageResolver` và Coil `ImageLoader`, kết hợp `.respectCacheHeaders(false)` và không ghi cache lỗi khi mất mạng để tự phục hồi khi có kết nối.

---

## 4. Những Điểm Cần Lưu Ý & Bước Tiếp Theo
- Giữ Room tại `version = 5`; không sửa cột trong `word_folders`/`dictionary_entries` nếu chưa cập nhật đồng bộ `build_dictionary_db.py` và xuất lại `app/schemas/`.
- **Bước tiếp theo cho phiên sau**:
  1. Xác nhận bản Release OTA **`v0.6.0`** build xanh trên GitHub Actions và kiểm tra cập nhật trên điện thoại thật qua **Cài đặt → Kiểm tra cập nhật**.
  2. Xây dựng **Lịch sử tra cứu Từ điển & Lịch sử dịch** lưu offline trong Room để người dùng xem lại nhanh từ các tab Từ điển / Dịch.
  3. Theo dõi chất lượng URL ảnh Wikimedia thực tế trên các chủ đề trừu tượng `C1`/`C2` để tinh chỉnh thêm `imageQuery` nếu cần.
