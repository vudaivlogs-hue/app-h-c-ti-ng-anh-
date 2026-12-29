# Hàng đợi Việc Ban đêm & Nguyên tắc Khóa Gu — Enzii Dict

Tài liệu này dùng để AI Agent tự động phát triển **Enzii Dict** (`com.enziidict.app`) theo đúng ý bạn trong lúc bạn ngủ (kết hợp lệnh `/goal`), đồng thời khóa chặt các giới hạn an toàn để sáng dậy kiểm tra gọn gàng.

---

## 1. Gu & Nguyên tắc Khóa cứng (Bắt buộc)

- **Giao diện tối giản**: Các lưới kỹ năng trên `HomeScreen` và lưới 8 cấp độ (`A1`, `A2`, `B1`, `B2`, `C1`, `C2`, `IELTS`, `TOEIC`) chỉ hiển thị nhãn/tiêu đề và số lượng bài/đề gọn nhẹ — **không thêm slogan, chú thích hoặc mô tả dài dòng**.
- **Trải nghiệm học thoải mái (không ép buộc)**:
  - Phần học thẻ Flashcard luôn mở khóa lật thẻ ngay cả khi người dùng để trống, gõ đúng hay gõ sai (phần gõ từ chỉ là tùy chọn).
  - Mọi màn hình dùng nút back phải hoạt động mượt theo tầng (`BackHandler`).
- **Đồng bộ Light Mode & Dark Mode**: Luôn dùng `MaterialTheme.colorScheme` và `EnziiTheme.semanticColors`, tránh hardcode màu trắng/đen lên nền hay thẻ.
- **Offline-first & Bảo mật BYOK**:
  - Gemini API Key chỉ đọc từ `SecureApiKeyStore` (`EncryptedSharedPreferences`), tuyệt đối không log/commit/đưa vào file sao lưu `.json`.
  - Mọi tính năng gọi AI phải có đường lui (fallback) offline rõ ràng khi mất mạng hoặc thiếu key.
- **Chuẩn Database & Build**:
  - Mọi thay đổi bảng/index Room phải đồng bộ `scripts/build_dictionary_db.py`, rebuild `dictionary.db` và khớp `app/schemas/` (không đặt SQL `DEFAULT` lệch với Room).
  - Mọi thay đổi code phải kết thúc bằng `$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"; .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain` đạt **`BUILD SUCCESSFUL`**, **0 warnings**, **100% tests pass**.

---

## 2. Vùng cấm ban đêm (Không được tự ý làm)

- **Không** chạy `git commit`, `git push` hoặc tạo/đẩy tag Release (`v*`) — chỉ giữ bản local để sáng người dùng kiểm thử trước.
- **Không** tự nâng `compileSdk`/`targetSdk` lên 35 hoặc thêm thư viện nặng mới ngoài bộ dependency hiện có.
- **Không** tự đổi kiến trúc single-module `:app` hoặc thay đổi bố cục `HomeScreen` nếu mục trong hàng đợi không yêu cầu rõ.
- **Không** xóa hoặc ghi đè tiến độ học hiện có của người dùng trong Room migrations.
- Nếu gặp yêu cầu mơ hồ hoặc cần quyết định thiết kế mới: **dừng ở hạng mục đó, ghi vào mục "Cần bạn chốt" trong `docs/NIGHT_REPORT.md`**, rồi chuyển sang hạng mục rõ ràng tiếp theo.

---

## 3. Hàng đợi Ưu tiên Ban đêm

> Quy ước trạng thái: `[ ]` Chờ làm · `[~]` Đang làm / làm dở · `[x]` Đã xong & pass test/build · `[!]` Bị chặn / cần bạn chốt

- [x] **`N1` — Mở rộng kho Luyện nghe & Luyện viết (`assets/`)**:
  - Tăng `listening_lessons.json` từ **16 → 24 bài** (3 bài/cấp độ `A1–C2`, `IELTS`, `TOEIC`, đầy đủ `level_code`, `level_group`, câu thoại song ngữ & câu hỏi trắc nghiệm hợp lệ).
  - Tăng `writing_prompts.json` từ **16 → 24 đề** (3 đề/cấp độ, đầy đủ `min_words`, `prompt_vi`, `outline_vi`, `keywords_en`, `sample_answer_en`).
  - Tiêu chí đạt: cập nhật unit test kiểm tra đúng 24 bài/đề và `testDebugUnitTest assembleDebug` xanh sạch.

- [x] **`N2` — Mở rộng kho Đọc song ngữ & Shadowing (`assets/`)**:
  - Tăng `reading_articles.json` từ **16 → 24 bài** (3 bài/cấp độ, mỗi bài 3–4 đoạn song ngữ tự nhiên).
  - Tăng `shadowing_packs.json` từ **24 → 40 câu** (5 câu/cấp độ, ưu tiên nhiều câu luyện rõ âm cuối `-s/-es/-ed/-t/-d`).
  - Tiêu chí đạt: cập nhật `ReadingAndShadowingPacksTest` và `testDebugUnitTest assembleDebug` xanh sạch.

- [x] **`N3` — Rà soát giao diện Light/Dark Mode & lược gọn chú thích thừa**:
  - Quét các màn hình còn lại (`Dictionary`, `Translate`, `Speaking`, `FocusLock`, `Settings`, `LearningSummary`) để thay màu hardcode chưa hợp Dark Mode bằng `MaterialTheme.colorScheme` / `EnziiTheme.semanticColors`.
  - Lược bỏ các câu hướng dẫn/chú thích dài không cần thiết để giao diện thoáng gọn hơn.
  - Tiêu chí đạt: không đổi luồng chức năng, 0 deprecated warnings, `testDebugUnitTest assembleDebug` xanh sạch.

- [x] **`N4` — Bổ sung Unit Test cho các luồng quan trọng**:
  - Viết thêm test kiểm chứng: `SrsViewModel` / logic Flashcard (lật thẻ tự do không khóa khi để trống, không ghi lỗi sai khi bỏ qua), `HandsFreeModels` / điều khiển hàng đợi, `ListeningTranscriptHelper` & `WritingViewModel` helper logic.
  - Tiêu chí đạt: toàn bộ unit tests cũ & mới pass 100% (0 skipped/error).

- [x] **`N5` — Rà soát hiệu năng, vòng đời phần cứng & an toàn dữ liệu**:
  - Kiểm tra mọi màn dùng `TtsManager`, `MediaRecorder`, `SpeechRecognizer`, WebSocket đều giải phóng đúng ở `ON_STOP`, `onDispose` và `onCleared()`.
  - Kiểm tra không có log rò rỉ API Key hay phép cấp phát nặng trong `Canvas` / `LazyColumn` thiếu `key`.
  - Tiêu chí đạt: ghi rõ phát hiện & các sửa đổi an toàn vào `docs/NIGHT_REPORT.md`, build & test xanh sạch.

- [ ] **`N6` — Mục tùy chỉnh của bạn (ghi yêu cầu riêng vào đây trước khi ngủ)**:
  - *(Trống — bạn có thể điền bất kỳ tính năng nhỏ/lỗi cần sửa nào trước khi chạy `/goal`)*

---

## 4. Lệnh kích hoạt nhanh trước khi đi ngủ

Copy một trong các câu sau gửi cho mình:

- Làm theo thứ tự 1–2 việc đầu:
  > `/goal Đọc docs/NIGHT_QUEUE.md, thực hiện mục N1 và N2 theo đúng nguyên tắc khóa gu và vùng cấm. Xong thì tick [x], chạy testDebugUnitTest assembleDebug và ghi báo cáo buổi sáng vào docs/NIGHT_REPORT.md (không git commit/push).`

- Muốn rà nhanh UI + test + tối ưu hiệu năng:
  > `/goal Đọc docs/NIGHT_QUEUE.md, thực hiện mục N3, N4 và N5. Cập nhật trạng thái, docs/PROJECT_STATE.md và ghi tóm tắt đầy đủ vào docs/NIGHT_REPORT.md (không git commit/push).`

- Muốn bàn thêm 2–3 phút trước khi ngủ để thêm việc `N6`:
  > `/grill-me giúp tôi chốt thêm yêu cầu cho mục N6 trong docs/NIGHT_QUEUE.md trước khi tôi chạy /goal đi ngủ.`
