# Phiên 019 — Hình ảnh Minh họa Trực quan Flashcard (Coil 50MB Cache & Fallback Offline)

> **Ngày thực hiện**: 2026-11-30  
> **Mục tiêu**: Bổ sung hình ảnh minh họa trực quan phong cách gọn gàng 4English cho thẻ Flashcard (`FlashcardScreen`) với Coil DiskCache ~50MB, `VocabImageResolver` phân giải ảnh tự động & cache URL bền vững offline, hiệu ứng shimmer khi đang nạp, fallback vector biểu tượng chủ đề thẩm mỹ khi offline/từ trừu tượng, và menu bật/tắt nhanh ở góc trên bên phải.

---

## 1. Các hạng mục đã hoàn thành

### 1.1 Tầng Tải & Lưu Cache Ảnh (`EnziiApplication`, `VocabImageResolver`)
- Nâng cấp `ImageLoaderFactory` trong [EnziiApplication.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/EnziiApplication.kt):
  - Cấu hình Coil `DiskCache` dung lượng **50 MB** (`vocab_image_cache`) và `MemoryCache` `20%` RAM ứng dụng.
  - Gắn `OkHttpClient` kèm header `User-Agent` chuẩn (`EnziiDict/1.0`) giúp tải ảnh Wikimedia/Wikipedia không bị HTTP 403.
  - Đặt `.respectCacheHeaders(false)` và `.crossfade(true)` để ảnh đã tải hiển thị tức thì ngay cả khi mất mạng ở các lần ôn sau.
- Xây dựng [VocabImageResolver.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/core/network/VocabImageResolver.kt):
  - Ưu tiên `explicitImageUrl` nếu có -> tra cứu cache `ConcurrentHashMap` + `SharedPreferences` (`enzii_vocab_image_url_cache`) -> gọi **Wikipedia REST Page Summary** -> fallback **Wikimedia Commons MediaWiki Search API** theo `buildOptimizedQuery` tối ưu cho danh từ/động từ (`+ " action"` với động từ đơn) và `imageQuery`.
  - Lọc bỏ `.svg`, `.pdf`, `flag_of`, `coat_of_arms`, `logo`, `icon_`, trang định hướng `disambiguation`.
  - Xử lý lỗi mạng an toàn (trả `null`, không throw, không ghi đè cache lỗi để tự thử lại khi có mạng).

### 1.2 UI Thẻ Ảnh Minh Họa, Shimmer & Menu Cài đặt (`FlashcardScreen`, `SrsViewModel`)
- Nâng cấp [VocabIllustrationBanner.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/ui/components/VocabIllustrationBanner.kt) bổ sung `FlashcardIllustrationCard`:
  - Khung bo góc `16.dp`, chiều cao `142.dp` (mặt trước) / `136.dp` (mặt sau), `ContentScale.Crop` kèm scrim gradient & nhãn ngữ cảnh.
  - `IllustrationShimmerPlaceholder`: shimmer quét ngang mượt mà trong lúc đang phân giải URL hoặc Coil đang tải ảnh lần đầu.
  - `AestheticVectorIllustrationFallback`: đồ họa vector chuyển sắc theo màu chủ đề/trình độ + biểu tượng chủ đề + gợi ý `imageQuery` khi offline hoặc với từ trừu tượng không có ảnh, không bao giờ hiện khung trắng hay icon ảnh vỡ.
- Bổ sung tùy chọn `showFlashcardImages` (mặc định `true`) và `flashcardImageOnFront` (mặc định `true`) trong [SettingsDataStore.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/core/network/SettingsDataStore.kt).
- Tích hợp prefetch 2 thẻ kế tiếp (`ensureImageResolvedForQueue`) trong [SrsViewModel.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/srs/SrsViewModel.kt) và menu cài đặt nhanh (biểu tượng `Tune` góc trên phải) trong [FlashcardScreen.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/main/java/com/enziidict/app/feature/srs/FlashcardScreen.kt) cho phép bật/tắt **"Hiển thị ảnh minh họa"** và chuyển vị trí **"Đặt ảnh ở mặt trước"** / mặt sau.

---

## 2. Kết quả Kiểm thử & Build

- Tạo [VocabImageResolverTest.kt](file:///c:/O_D/app%20h%E1%BB%8Dc%20ti%E1%BA%BFng%20anh/app/src/test/java/com/enziidict/app/core/network/VocabImageResolverTest.kt) (5 test cases kiểm chứng tối ưu query, lọc định dạng ảnh, ưu tiên `explicitImageUrl`, lưu cache `SharedPreferences` dùng lại khi offline và phục hồi an toàn khi mất mạng).
- Chạy `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`:
  - **`BUILD SUCCESSFUL in 3m 39s`**
  - Unit & Robolectric tests: **`64/64` passed** trên **`19` suites** (`0` fail, `0` error, `0` skipped).
  - Debug APK: `99,314,170` bytes (`~94.71 MB` — giữ nguyên độ gọn nhẹ, không nhúng ảnh tĩnh vào APK).
- Cài đặt lên `emulator-5554`: `adb -s emulator-5554 install -r` -> **`Performing Streamed Install` / `Success`**.

---

## 3. Việc tiếp theo
1. Mở tab **Sổ tay** trên máy ảo `emulator-5554` (`Enzii_Pixel_API34`), học thử một chủ đề có sẵn và kiểm tra:
   - Khung ảnh minh họa + shimmer trên mặt trước Flashcard (hoặc chuyển sang mặt sau / tắt hẳn qua nút cài đặt góc trên phải).
   - Thử tắt mạng sau lần xem đầu tiên để xác nhận cache offline từ Coil 50MB và fallback vector hoạt động mượt.
2. Sau khi xác nhận ổn định, thực hiện commit & push lên GitHub phát hành bản cập nhật theo quy trình `AGENTS.md`.
