# Báo cáo Buổi sáng (Night Run Report) — Enzii Dict

> File này được AI Agent cập nhật sau mỗi phiên chạy ban đêm theo [NIGHT_QUEUE.md](./NIGHT_QUEUE.md).

- **Lần chạy gần nhất**: 2026-12-29 (00:16) — Phiên [040_chay-dem-n1-n5-mo-rong-noi-dung-dark-mode-test-va-vong-doi.md](./sessions/040_chay-dem-n1-n5-mo-rong-noi-dung-dark-mode-test-va-vong-doi.md)
- **Các mục đã xử lý**: `N1 [x]`, `N2 [x]`, `N3 [x]`, `N4 [x]`, `N5 [x]` (`N6 [ ]` đang để trống trong hàng đợi nên giữ nguyên, không tự bịa thêm tính năng ngoài yêu cầu).

---

## 1. Tóm tắt công việc đã hoàn thành
- **`N1` — Mở rộng Luyện nghe & Luyện viết (`16 → 24` mỗi loại)**:
  - `app/src/main/assets/listening_lessons.json`: bổ sung 8 bài nghe mới (đủ 3 bài/cấp độ `A1`, `A2`, `B1`, `B2`, `C1`, `C2`, `IELTS`, `TOEIC`), đầy đủ `level_code`, `level_group`, hội thoại song ngữ & câu hỏi trắc nghiệm hợp lệ. Đã phát hiện và sửa trùng ID `list_exam_toeic_p3` → `list_exam_toeic_catering` nhờ unit test.
  - `app/src/main/assets/writing_prompts.json`: bổ sung 8 đề viết mới (đủ 3 đề/cấp độ), đầy đủ `min_words`, `prompt_vi`, `outline_vi`, `keywords_en` & `sample_answer_en`.
  - Cập nhật `WritingModuleAndMigrationTest.kt` kiểm chứng đúng 24 bài nghe & 24 đề viết.
- **`N2` — Mở rộng Đọc song ngữ (`16 → 24`) & Shadowing (`24 → 40`)**:
  - `app/src/main/assets/reading_articles.json`: thêm 8 bài đọc mới (đủ 3 bài/cấp độ, 3 đoạn song ngữ/bài).
  - `app/src/main/assets/shadowing_packs.json`: thêm 16 câu luyện mới (đủ 5 câu/cấp độ), ưu tiên mật độ âm cuối `-s/-es/-ed/-t/-d/-k/-p` kèm IPA.
  - Cập nhật `ReadingAndShadowingPacksTest.kt` kiểm chứng đúng 24 bài đọc (`ensureSeeded()` idempotent) và 40 câu Shadowing.
- **`N3` — Đồng bộ Light/Dark Mode**:
  - `LearningSummaryScreen.kt`: đổi màu cứng Streak Freeze (`0xFFE0F2FE/0284C7/0369A1`) sang `secondaryContainer/primary/onSecondaryContainer`, và badge **Thành thạo** (`0xFFD5F2DC/0A4A23`) sang `EnziiTheme.semanticColors.successContainer/onSuccessContainer` (bổ sung import `EnziiTheme`).
  - `SessionRecapComponents.kt`: đổi icon/chữ Streak Freeze sang `MaterialTheme.colorScheme.primary` & `onSecondaryContainer`.
  - `FocusLockScreen.kt`: đổi màu cứng icon trạng thái quyền (`0xFF16A34A/DC2626`) sang `EnziiTheme.semanticColors.onSuccessContainer` / `MaterialTheme.colorScheme.error`.
  - `FlashcardComponents.kt`: đổi màu cứng 2 nút chấm điểm `Hard` & `Easy` sang `semantic.warningContainer/onWarningContainer` và `semantic.successContainer/onSuccessContainer`.
- **`N4` — Bổ sung Unit Test luồng cốt lõi**:
  - Tạo `app/src/test/java/com/enziidict/app/feature/srs/NightAuditCoreFlowsTest.kt` kiểm chứng:
    1. Flashcard gõ từ tùy chọn (để trống không ghi lỗi sai; gõ đúng không ghi lỗi; gõ sai vẫn lật thẻ và ghi nhận 1 lỗi sai).
    2. `HandsFreePlaybackController` (hàng đợi rỗng, `resetIndex`, tốc độ đọc, tắt ví dụ, hẹn giờ ngủ `20p -> 0`).
    3. `ListeningTranscriptHelper` (tách token, cắt dấu ngoặc kép thông minh/dấu câu).
    4. `WritingPrompt` ánh xạ cả 8 cấp độ → `ExamTrack` & `WritingTextHelper`.
- **`N5` — Rà soát vòng đời phần cứng, `key` & bảo mật API Key**:
  - `ReadingViewModel.kt` + `ReadingScreen.kt`: bổ sung `stopSpeaking()`, `onCleared()` và `DisposableEffect(lifecycleOwner)` (`ON_STOP` & `onDispose`) dừng TTS khi rời màn.
  - `SrsViewModel.kt`: bổ sung `override fun onCleared()` gọi `ttsManager.stop()`.
  - `GrammarComponents.kt`: thêm `key = { it.code }` cho `LazyRow` lọc `GrammarCategory.entries`.
  - Kiểm toán bảo mật: **0** điểm log/println rò rỉ `apiKey`; các màn `Dictionary`, `ExamRunner`, `Grammar`, `Listening`, `Mistakes`, `Shadowing`, `Speaking` và `HandsFreeAudioService` đều đã có dọn dẹp `ON_STOP`/`onCleared()` đầy đủ.

## 2. Kết quả Build & Kiểm thử thực tế
- **Lệnh kiểm chứng**: `$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"; .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`
- **Trạng thái**: **`BUILD SUCCESSFUL`** (1m 18s)
- **Số test / cảnh báo**: **33 suites / 111 tests đạt** (`FAIL=0`, `ERR=0`, `SKIP=0`), **0 warnings** biên dịch.
- **Đường dẫn APK Debug**: `C:\Users\ADMIN\AppData\Local\Temp\EnziiDictBuild\app\outputs\apk\debug\app-debug.apk` (`101,008,713` bytes ≈ `96.33 MB`).
- **Git**: Giữ nguyên thay đổi local — **chưa commit, chưa push, chưa gắn tag Release** đúng quy tắc `AGENTS.md`.

## 3. Danh sách bạn nên kiểm tra nhanh sáng nay
- [ ] Mở **Luyện nghe / Luyện viết / Đọc song ngữ** kiểm tra mỗi cấp độ hiển thị đúng **3 bài/đề**.
- [ ] Mở **Shadowing** kiểm tra mỗi cấp độ hiển thị đúng **5 câu**.
- [ ] Bật **Dark Mode** kiểm tra **Flashcard** (2 nút `Hard/Easy`), **Tổng kết học tập** (pill Streak Freeze & badge Thành thạo), và **Focus Lock** (icon trạng thái quyền).
- [ ] Trong **Đọc song ngữ**, bấm nghe đoạn văn rồi nhấn Home/quay lại để xác nhận TTS tắt ngay.

## 4. Bị chặn / Cần bạn chốt hướng xử lý
- Mục **`N6`** trong `docs/NIGHT_QUEUE.md` hiện để trống nên chưa thực hiện; bạn có thể ghi thêm yêu cầu riêng vào `N6` cho đêm tiếp theo.
