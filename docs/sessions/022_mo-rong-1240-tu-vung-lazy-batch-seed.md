# Phiên 022 — Mở rộng Kho Từ Vựng Lên 62 Chủ đề (1.240 Từ) & Tối ưu Lazy Seed + Batch Insert

> **Ngày thực hiện**: 2026-12-01  
> **Mục tiêu**: Mở rộng gấp đôi kho bộ từ vựng mẫu cho đủ 8 nhóm (`A1`, `A2`, `B1`, `B2`, `C1`, `C2`, `IELTS`, `TOEIC`) sang 8 file JSON độc lập (`vocab_a1.json` → `vocab_toeic.json`), đồng thời nâng cấp `VocabPackSeeder` & DAO sang cơ chế **Lazy Seed + Batch Insert** không gây lag khi khởi động và bảo toàn 100% tiến độ SRS người dùng khi nâng cấp dữ liệu.

---

## 1. Các hạng mục đã hoàn thành

### 1.1 Bộ Dữ liệu 8 File JSON Tách Biệt (`app/src/main/assets/`)
- Xây dựng bộ script sinh & kiểm tra chéo dạng module trong `scripts/vocab_builder/`:
  - [build_all_vocab_packs.py](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/scripts/vocab_builder/build_all_vocab_packs.py)
  - [expansion_a1_b1.py](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/scripts/vocab_builder/expansion_a1_b1.py), [expansion_b2_c2.py](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/scripts/vocab_builder/expansion_b2_c2.py), [expansion_exams.py](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/scripts/vocab_builder/expansion_exams.py)
- Xuất **8 file JSON chuẩn UTF-8** (đã dọn 4 file JSON gộp cũ để không phình APK), tổng cộng **62 chủ đề duy nhất × 20 từ = 1.240 từ vựng** (giữ nguyên toàn bộ 38 `topicId` cũ và mở rộng mỗi chủ đề lên 20 từ + bổ sung 24 chủ đề mới):
  - `vocab_a1.json`: **8 chủ đề / 160 từ** (thêm *Động vật & Thú cưng*, *Cơ thể & Trang phục*, *Địa điểm trong Thành phố*)
  - `vocab_a2.json`: **8 chủ đề / 160 từ** (thêm *Nấu ăn & Nhà bếp*, *Thể thao & Rèn luyện*, *Cụm động từ Giao tiếp A2*)
  - `vocab_b1.json`: **9 chủ đề / 180 từ** (thêm *Tài chính Cá nhân & Tiêu dùng*, *Cụm động từ Cốt lõi B1*)
  - `vocab_b2.json`: **8 chủ đề / 160 từ** (thêm *Lãnh đạo & Quản trị Dự án*, *Pháp luật & Trách nhiệm Công dân*, *Đô thị hiện đại & Lối sống*, *Collocations & Thành ngữ B2*)
  - `vocab_c1.json`: **7 chủ đề / 140 từ** (thêm *Địa chính trị & Ngoại giao*, *Diễn đạt Học thuật Nâng cao C1*, *Nhận thức & Ra quyết định*)
  - `vocab_c2.json`: **6 chủ đề / 120 từ** (thêm *Ngôn ngữ Ngoại giao & Đàm phán Cấp cao*, *Phê bình Nghệ thuật & Thẩm mỹ*, *Thành ngữ & Sắc thái Bản xứ C2*)
  - `vocab_ielts.json`: **8 chủ đề / 160 từ** (thêm *Public Health & Medicine*, *Urbanization & Housing*, *Writing Task 2 Collocations*)
  - `vocab_toeic.json`: **8 chủ đề / 160 từ** (thêm *HR & Recruitment*, *Marketing & Customer Care*, *Office IT & Administration*)

### 1.2 Tối ưu Nạp Theo Nhu Cầu (`Lazy Seed + Batch Insert`)
- Giữ nguyên Room schema **v5** (không cần migration mới hay đóng gói lại `dictionary.db`).
- Bổ sung các hàm DAO batch:
  - [DictionaryDao.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/data/local/dao/DictionaryDao.kt): `findExactBatch(wordsNormalized)`, `insertEntries(entries)`, `updateEntries(entries)`.
  - [SavedWordDao.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/data/local/dao/SavedWordDao.kt): `insertSavedWords(savedWords)` (`@Insert(onConflict = OnConflictStrategy.IGNORE)`).
  - [WordFolderDao.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/data/local/dao/WordFolderDao.kt): `getBuiltInTopicWordCounts()` giúp phát hiện cả chủ đề mới lẫn chủ đề cũ vừa được mở rộng thêm từ (16 → 20 từ).
- Nâng cấp [VocabPackSeeder.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/core/database/VocabPackSeeder.kt):
  - Khởi động chỉ nạp lõi `A1` (`seedCoreIfNeeded()`) nhẹ nhàng; các cấp độ còn lại chỉ nạp khi người dùng bấm mở nhóm hoặc bấm **"Học cả nhóm"** trong 1 `database.withTransaction` batch trên `Dispatchers.IO`.
  - Mọi từ cũ đã ôn giữ nguyên 100% tiến độ SRS (`repetitions`, `intervalDays`, `easeFactor`, `nextReviewAt`).
- Nâng cấp [VocabImageCatalog.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/core/database/VocabImageCatalog.kt), [SrsViewModel.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/srs/SrsViewModel.kt) và [FlashcardScreen.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/srs/FlashcardScreen.kt): hiển thị chính xác tổng số chủ đề và tổng số từ của cả 8 nhóm ngay lập tức từ `VocabLevelManifest` trước khi lazy-seed vào Room.

---

## 2. Kết quả Kiểm thử & Build

- Cập nhật [VocabPacksMigrationAndSeedTest.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/test/java/com/enziidict/app/data/local/VocabPacksMigrationAndSeedTest.kt) kiểm chứng toàn bộ 8 file JSON (62 chủ đề, 1.240 từ), cơ chế lazy batch seed, nâng cấp chủ đề cũ từ 1 → 20 từ mà giữ nguyên SRS (`repetitions = 4`, `intervalDays = 10`, `easeFactor = 2.65`) và truy vấn "Học cả nhóm".
- Chạy `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`:
  - **`BUILD SUCCESSFUL in 4m 22s`** (0 lỗi, 0 cảnh báo).
  - Unit & Robolectric tests: **`63/63` passed** trên **`19` suites** (`0` fail, `0` error, `0` skipped).
  - Debug APK: `99,314,406` bytes (`~94.71 MB` — tăng chưa tới 1 KB so với bản 595 từ).

---

## 3. Việc tiếp theo
1. Kiểm thử trực tiếp trên máy ảo `emulator-5554`: bấm mở lần lượt `B2`, `C1`, `C2`, `IELTS`, `TOEIC` và nút **"Học cả nhóm"** để xác nhận Lazy Seed mượt mà, không giật lag.
2. Khi người dùng xác nhận ổn trên máy ảo, thực hiện commit, push `main` và tạo tag Release (`v0.7.0`) theo quy trình `AGENTS.md`.
