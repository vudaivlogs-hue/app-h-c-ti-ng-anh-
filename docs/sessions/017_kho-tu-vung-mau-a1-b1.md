# Phiên 017 — Kho Bộ Từ Vựng Mẫu CEFR (A1–B1) & Giao diện Chọn Chủ Đề

> **Ngày**: 2026-11-30  
> **Mục tiêu**: Xây dựng kho bộ từ vựng mẫu chuẩn CEFR (A1–B1) chia theo chủ đề thực tế, tự động nạp một lần vào Room v5 an toàn (idempotent), và nâng cấp màn hình Sổ tay / Flashcard thành 2 khu vực rõ ràng với nút **"Học ngay"**.

---

## 1. Những gì đã hoàn thành

### 1.1. Bộ dữ liệu chuẩn CEFR A1–B1 (`vocab_packs_a1_b1.json`)
- Tạo script [generate_vocab_packs_a1_b1.py](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/scripts/generate_vocab_packs_a1_b1.py) và sinh tệp [vocab_packs_a1_b1.json](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/assets/vocab_packs_a1_b1.json):
  - **3 cấp độ (`A1`, `A2`, `B1`) × 5 chủ đề/cấp = 15 chủ đề**, mỗi chủ đề gồm **16 từ cốt lõi** (**240 từ** tổng cộng).
  - Mỗi mục từ có đủ: `word`, `phonetic` (IPA), `partOfSpeech`, `meaningVi`, `exampleEn`, `exampleVi`, `level`, `topicId`, `imageQuery`, `imageUrl`.

### 1.2. Room Schema v5 & Rebuild `dictionary.db`
- Cập nhật [WordFolder.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/data/local/entity/WordFolder.kt): bổ sung `isBuiltIn` (`is_built_in`), `cefrLevel` (`cefr_level`), `topicKey` (`topic_key`, unique index).
- Nâng cấp [EnziiDatabase.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/data/local/EnziiDatabase.kt) lên `version = 5`, thêm `MIGRATION_4_5` (`ALTER TABLE word_folders ADD COLUMN ...`, giữ nguyên toàn bộ `saved_words` cá nhân) trong [EnziiDatabaseMigrations.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/data/local/EnziiDatabaseMigrations.kt) & [DatabaseModule.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/data/local/DatabaseModule.kt).
- Đồng bộ [build_dictionary_db.py](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/scripts/build_dictionary_db.py) (không dùng SQL `DEFAULT`), rebuild `dictionary.db` (`33,624,064` bytes = `32.07 MB`) và xuất schema [5.json](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/schemas/com.enziidict.app.data.local.EnziiDatabase/5.json).
- Cập nhật [WordFolderDao.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/data/local/dao/WordFolderDao.kt) (`mastered_count`, `findByTopicKey`, `countBuiltInFolders`), [SavedWordDao.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/data/local/dao/SavedWordDao.kt) (`getAllWordsByFolderId`), [DictionaryRepository.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/core/database/DictionaryRepository.kt) (bảo vệ thư mục có sẵn khỏi sửa/xóa) và [SaveToFolderBottomSheet.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/ui/components/SaveToFolderBottomSheet.kt).

### 1.3. Cơ chế Pre-Seed Idempotent & Giao diện Hub 2 Khu vực
- Tạo [VocabPackSeeder.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/core/database/VocabPackSeeder.kt) gồm `VocabPackSeeder`, `@HiltWorker VocabPackSeedWorker` và `VocabPackSeedScheduler` (`ExistingWorkPolicy.KEEP`), gắn vào [EnziiApplication.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/EnziiApplication.kt) & [MainActivity.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/MainActivity.kt).
- Cập nhật [SrsViewModel.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/srs/SrsViewModel.kt) & [FlashcardScreen.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/srs/FlashcardScreen.kt): tách rõ **"Thư mục của tôi"** và **"Kho chủ đề A1–B1 có sẵn"** kèm bộ lọc `Tất cả` / `A1` / `A2` / `B1`, thẻ chủ đề hiển thị icon, badge `CefrPill`, tiến độ `mastered/total đã thuộc` và nút **"Học ngay"** mở thẳng Flashcard.

---

## 2. Kết quả Kiểm chứng Cục bộ *(chưa commit/push theo quy tắc test trước)*
- **Tests mới**: [VocabPacksMigrationAndSeedTest.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/test/java/com/enziidict/app/data/local/VocabPacksMigrationAndSeedTest.kt) (kiểm tra JSON 15 chủ đề, migration v4 → v5, nạp idempotent 2 lần không trùng lặp và giữ nguyên dữ liệu cá nhân).
- **`.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`**: `BUILD SUCCESSFUL` — **56/56** tests đạt trên **18** suites (`0` lỗi, `0` skipped).
- **APK Debug**: `app-debug.apk` = `99,182,661` bytes (`94.59 MB`), cài đặt lên `emulator-5554`.
- **Tồn đọng**: Người dùng test tab **Sổ tay** trên `emulator-5554` (lọc `A1`/`A2`/`B1`, bấm **Học ngay** ở 1 chủ đề, kiểm tra tiến độ `đã thuộc`) trước khi xác nhận commit/push/release.
