# Phiên 024 — Nâng cấp Phản hồi Sửa lỗi 3 Phần cho Luyện Shadowing & Nói AI

- **Ngày thực hiện**: 2026-12-01
- **Mục tiêu**: Nâng cấp đồng bộ cả **Luyện Shadowing** và **Luyện Nói AI (AI Speaking Partner)** để trả về phản hồi sửa lỗi cụ thể, ngắn gọn, dễ hiểu gồm 3 phần sau mỗi lượt đọc/nói, đi kèm nút nghe phát âm mẫu (`TTS`), trạng thái linh vật chú Dúi (`FOCUSED` / `HAPPY`) và luồng luyện tập liên tục (**Đọc lại câu này** / **Câu tiếp theo**).

---

## 1. Quyết định Kỹ thuật & Thay đổi Chính

1. **Nâng cấp tầng Gemini AI (tương thích dynamic model discovery & BYOK `EncryptedSharedPreferences`)**:
   - `GeminiShadowingCoachService.kt`:
     - Mở rộng `ShadowingAiFeedback` với 4 trường cấu trúc mới: `whatWentWell`, `needsImprovement`, `naturalRetryTipVi`, `sampleRepeatPhrase` (kèm `isGoodTurn` khi `fluencyScore >= 75`) và chuẩn hóa fallback an toàn nếu phản hồi thiếu trường hoặc dùng schema cũ.
     - Cập nhật prompt JSON yêu cầu AI phân tích gọn rõ bằng tiếng Việt: từ/nhịp đọc tốt, lỗi phát âm/nuốt âm/nối âm/trọng âm cần sửa và câu gợi ý đọc lại tự nhiên.
   - `GeminiSpeakingTurnService.kt`:
     - Bổ sung `SpeakingTurnFeedback` (`score`, `whatWentWell`, `needsImprovement`, `naturalRetryTipVi`, `sampleRepeatPhrase`, `isGoodTurn`) và mở rộng `SpeakingTurnOutcome.Success(replyText, turnFeedback)`.
     - Khi hội thoại có lượt nói của người dùng, yêu cầu Gemini trả JSON gồm đồng thời lời thoại tự nhiên (`reply_text` cho TTS) và thẻ phản hồi sửa lỗi 3 phần (`turn_feedback`), kèm fallback tự động về văn bản thường nếu AI không trả JSON.
2. **Thẻ phản hồi 3 phần dùng chung (`StructuredSpeakingFeedbackCard`)**:
   - Tạo `ui/components/StructuredSpeakingFeedbackCard.kt` hiển thị gọn gàng:
     1. **Điểm làm tốt** (nền xanh lá dịu).
     2. **Cần cải thiện** (nền vàng hổ phách dịu).
     3. **Gợi ý đọc lại tự nhiên** (mẹo tiếng Việt + câu tiếng Anh mẫu + nút **Nghe phát âm mẫu** qua TTS).
   - Đặt ngay bên dưới 2 nút hành động: **"Đọc lại câu này"** và **"Câu tiếp theo"**.
3. **Tích hợp vào Shadowing & Speaking + Linh vật chú Dúi**:
   - `ShadowingViewModel.kt` & `ShadowingScreen.kt`:
     - Tự động gọi AI phân tích ngay khi dừng ghi âm (nếu đã nhập API Key), giữ fallback offline rõ ràng nếu thiếu key/mất mạng.
     - Bổ sung `speakSamplePhrase()`, `retryCurrentSentence()`, `moveToNextSentence()` (tự chuyển câu tiếp theo trong chủ đề hoặc sang chủ đề kế tiếp).
     - Chú Dúi chuyển `FOCUSED` khi đang nghe/thu âm/chấm điểm và `HAPPY` kèm bong bóng khen ngợi ngắn khi đạt `>= 75/100`.
   - `SpeakingViewModel.kt` & `SpeakingScreen.kt`:
     - Bổ sung `latestTurnFeedback`, `turnFeedbackError`, `retryLastTurnWithVoice()`, `continueToNextTurn()` vào `SpeakingUiState` / `SpeakingViewModel`.
     - Hiển thị `StructuredSpeakingFeedbackCard` ngay trong phiên luyện nói (`LiveCallView`) cùng nút nghe mẫu TTS, **"Đọc lại câu này"** (mở lại micro ngay) và **"Câu tiếp theo"**.
     - Chú Dúi trong cuộc gọi chuyển `FOCUSED` khi nghe/AI phân tích và `HAPPY` kèm bong bóng khích lệ khi lượt nói tốt (`>= 75/100`).
     - Xử lý rõ lỗi thiếu API Key, mất mạng hoặc lỗi API bằng thẻ thông báo gọn mà không treo UI.

---

## 2. Danh sách File Đã Tạo / Sửa

- **Tạo mới**:
  - `app/src/main/java/com/enziidict/app/ui/components/StructuredSpeakingFeedbackCard.kt`
  - `app/src/test/java/com/enziidict/app/core/network/SpeakingAndShadowingFeedbackTest.kt`
- **Cập nhật**:
  - `app/src/main/java/com/enziidict/app/core/network/GeminiShadowingCoachService.kt`
  - `app/src/main/java/com/enziidict/app/core/network/GeminiSpeakingTurnService.kt`
  - `app/src/main/java/com/enziidict/app/feature/shadowing/ShadowingViewModel.kt`
  - `app/src/main/java/com/enziidict/app/feature/shadowing/ShadowingScreen.kt`
  - `app/src/main/java/com/enziidict/app/feature/speaking/SpeakingViewModel.kt`
  - `app/src/main/java/com/enziidict/app/feature/speaking/SpeakingScreen.kt`

---

## 3. Kết quả Kiểm chứng

- Lệnh kiểm thử: `$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"; .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`
- Kết quả: **`BUILD SUCCESSFUL`**
  - Unit & Robolectric Tests: **68/68 PASS** (`20` suites, gồm 4 test mới trong `SpeakingAndShadowingFeedbackTest`).
  - Debug APK: `app-debug.apk` (`99,683,400` bytes = `~95.07 MB`), đã cài đặt thành công (`Success`) lên máy ảo `emulator-5554`.

---

## 4. Đầu việc Còn tồn đọng

- Chờ người dùng kiểm tra trực tiếp trên máy ảo `emulator-5554` cả luồng **Luyện Shadowing** và **Luyện Nói AI** (bao gồm trường hợp có API Key và không có API Key/offline).
- Khi người dùng xác nhận ổn và yêu cầu phát hành, mới tiến hành `git commit`, `git push origin main` và tạo tag Release (`v*`).
