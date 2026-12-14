# Phiên 033 — Tách Nền Linh Vật & Hệ Thống Động Tác Chú Dúi Kiểu Duolingo

- **Ngày thực hiện**: 2026-12-04
- **Mục tiêu**: Thực hiện Phương án 1: tách nền trong suốt hoàn toàn (RGBA) cho bộ ảnh chú Dúi, gỡ khung tròn nền kem để linh vật đứng tự do trên cả Light Mode & Dark Mode với bóng đổ co giãn dưới chân, và xây dựng bộ 10 động tác theo kịch bản sự kiện (chào mừng lúc mở app, nhảy ăn mừng giống video Duolingo, vào học kỹ năng, nghe nhịp, cổ vũ thi, lắc đầu khi sai, nói AI...) gắn đồng bộ toàn app.

---

## 1. Các quyết định kỹ thuật & Thay đổi chính

### A. Tách nền RGBA WebP không viền (`scripts/optimize_mascot_assets.py`)
- Nâng cấp hàm `convert_square_webp(...)` dùng `_remove_background_to_rgba(...)`:
  - Lấy mẫu màu nền studio từ 4 góc/dải viền trên, chạy **4-connected BFS flood-fill** từ biên ảnh để loại bỏ nền bên ngoài và bóng đổ sàn studio (giữ an toàn hoàn toàn má kem, bụng kem, mũ ngủ, gối trắng của `sleepy`, cuộn giấy của `smart`, mắt trắng và hoa giấy `happy`).
  - Làm sạch khe hở vòm tai nghe ở 18% đỉnh ảnh, xóa đốm nhiễu rời `< 12 px`, làm mượt alpha 2px ở rìa lông và khử ám màu viền để hiển thị sắc nét trên nền tối (`#131F24`) không bị viền kem.
  - Căn chỉnh lại tỷ lệ gọn (`_fit_cutout_to_square`), giữ chân đứng chuẩn ~94% chiều cao khung `384×384` RGBA WebP (tổng 5 ảnh mascot + banner + adaptive foreground = `143.3 KB`).

### B. State Machine Động tác & Rig Pose (`DuiMascotMotion.kt`)
- Bổ sung `MascotAction` (10 hành động tương tác có thời lượng & loại 1-lần / lặp):
  - `IDLE` (*Thư giãn*), `WELCOME_WAVE` (*Chào mừng* `1350ms`), `CELEBRATE_JUMP` (*Nhảy ăn mừng* `1200ms` theo đúng 4 pha video Duolingo: nhún lấy đà → bật nhảy cao khỏi bóng đổ + giơ tay + mắt sáng + tung hoa giấy → tiếp đất nhún êm → ổn định), `STUDY_START` (*Vào học* `1100ms`), `LISTEN_GROOVE` (*Nghe nhịp*), `EXAM_CHEER` (*Cổ vũ thi* `1200ms`), `THINKING_PEEK` (*Suy nghĩ*), `WRONG_OOPS` (*Ối, thử lại* `950ms` lắc đầu ngang + giọt mồ hôi + gật nhẹ động viên), `TALKING_SPEAK` (*Đang nói* khớp `speakingAmplitude`), `SLEEPY_YAWN` (*Buồn ngủ*).
- Thêm `MascotActionTransform` và `MascotActionChoreography.evaluate(...)` điều phối chuyển động cho cả **Dúi 3D tách nền** lẫn **Hoạt hình 2D** (trả về identity khi `MascotMotionLevel.OFF`).
- Mở rộng `DuiRigPose` và `DuiRigPoseCalculator.computePose(...)` thêm `bodyOffsetXFraction`, `sparkleEyes`, `showBookProp`, `showMagnifierProp`, `showTrophyStarProp`, `showMusicNotes`, `showSweatDrop`, `confettiProgress`, cùng `MascotQuipCatalog.quipForAction(...)`.
- Đổi nhãn hiển thị `MascotVisualStyle.ILLUSTRATED` thành `"Dúi 3D tách nền"`.

### C. Nhân vật Không Khung Nền & Màn hình Chào (`DuiVectorCharacter.kt`, `DuiMascotView.kt`)
- **`DuiVectorCharacter.kt`**: Xóa nền kem `drawRect`, thay bóng đổ dưới chân trung tính co giãn theo độ cao bật nhảy, phóng nhẹ thân/đầu (~10%) cho cân đối khung trong suốt, bổ sung mắt lấp lánh (`sparkleEyes`), sách nhỏ, kính lúp, huy chương sao, nốt nhạc `♪`, giọt mồ hôi và pháo hoa confetti.
- **`DuiMascotView.kt`**:
  - Gỡ bỏ `Surface(shape = CircleShape)` và `.clip(CircleShape)`; hiển thị trực tiếp trên nền màn hình, bổ sung `IllustratedCutoutCharacter` với bóng đổ oval co giãn độc lập dưới chân.
  - Tự động phát động tác 1-lần theo `(action, actionTriggerKey)`, phản ứng ngẫu nhiên nhẹ mỗi `6.5s` ở trạng thái `EXPRESSIVE` + `IDLE`, và xoay vòng động tác kèm câu thoại khi người dùng chạm vào chú Dúi.
  - Nâng cấp **`EnziiSplashOverlay`**: Chú Dúi không khung cỡ lớn (`156.dp`) nhảy vẫy tay chào (`WELCOME_WAVE`) kèm câu chào thân thiện ngay khi mở app.

### D. Gắn Động tác theo Ngữ cảnh Học trên Toàn bộ Màn hình
- **`HomeScreen`**: Header dùng `WELCOME_WAVE` (`52.dp`), thẻ **Luyện thi** dùng `EXAM_CHEER` (`54.dp`).
- **`GrammarScreen`**: Phản ứng trực tiếp theo từng câu trả lời mới trong tab Thực hành (`CELEBRATE_JUMP` khi đúng, `WRONG_OOPS` khi sai, `STUDY_START` khi mới vào).
- **`ListeningScreen`**: Trình phát dùng `LISTEN_GROOVE` khi đang phát và `STUDY_START` khi dừng (tiết chế `SUBTLE` khi gõ chép chính tả); kết quả Nghe hiểu & Chép chính tả phản ứng `CELEBRATE_JUMP` / `WRONG_OOPS`.
- **`ExamHubScreen` & `ExamRunnerScreen`**: Thẻ đề gợi ý dùng `EXAM_CHEER`; trong bài thi đặt chú Dúi nhỏ `38.dp` mức `SUBTLE` cổ vũ ngắn rồi giữ yên không gây xao nhãng; màn tổng kết kết quả dùng `CELEBRATE_JUMP` (`>= 70%`) hoặc `WRONG_OOPS`.
- **`FlashcardScreen` & `ReadingScreen`**: Dùng `STUDY_START` khi mở kho từ / bài đọc.
- **`ShadowingScreen` & `SpeakingScreen`**: Đồng bộ theo `LISTEN_GROOVE` (nghe mẫu/lắng nghe), `TALKING_SPEAK` (nói/đối thoại AI), `CELEBRATE_JUMP` (điểm cao) và `WRONG_OOPS` (cần thử lại).
- **`DictionaryScreen`, `SessionRecapComponents`, `AchievementUiComponents`**: Dùng `THINKING_PEEK` khi tra/gợi ý và `CELEBRATE_JUMP` khi hoàn thành phiên/đạt huy hiệu.
- **`SettingsScreen`**: Khung xem trước `84.dp` kèm 8 chip thử nhanh từng động tác (`Chào mừng`, `Nhảy ăn mừng`, `Vào học`, `Nghe nhịp`, `Cổ vũ thi`, `Suy nghĩ`, `Ối, thử lại`, `Đang nói`).

---

## 2. Danh sách File đã Chỉnh sửa / Thêm mới

- **Cập nhật**:
  - `scripts/optimize_mascot_assets.py` & 5 tệp `app/src/main/res/drawable-nodpi/mascot_dui_*.webp`
  - `app/src/main/java/com/enziidict/app/ui/components/DuiMascotMotion.kt`
  - `app/src/main/java/com/enziidict/app/ui/components/DuiVectorCharacter.kt`
  - `app/src/main/java/com/enziidict/app/ui/components/DuiMascotView.kt`
  - `app/src/main/java/com/enziidict/app/feature/home/HomeScreen.kt`
  - `app/src/main/java/com/enziidict/app/feature/grammar/GrammarScreen.kt`
  - `app/src/main/java/com/enziidict/app/feature/listening/ListeningScreen.kt`
  - `app/src/main/java/com/enziidict/app/feature/exam/ExamHubScreen.kt`
  - `app/src/main/java/com/enziidict/app/feature/exam/ExamRunnerScreen.kt`
  - `app/src/main/java/com/enziidict/app/feature/srs/FlashcardScreen.kt`
  - `app/src/main/java/com/enziidict/app/feature/reading/ReadingScreen.kt`
  - `app/src/main/java/com/enziidict/app/feature/shadowing/ShadowingScreen.kt`
  - `app/src/main/java/com/enziidict/app/feature/speaking/SpeakingScreen.kt`
  - `app/src/main/java/com/enziidict/app/feature/dictionary/DictionaryScreen.kt`
  - `app/src/main/java/com/enziidict/app/feature/progress/SessionRecapComponents.kt`
  - `app/src/main/java/com/enziidict/app/feature/progress/AchievementUiComponents.kt`
  - `app/src/main/java/com/enziidict/app/feature/settings/SettingsScreen.kt`
  - `app/src/test/java/com/enziidict/app/ui/components/DuiMascotMotionTest.kt`
  - `docs/PROJECT_STATE.md`
- **Thêm mới**:
  - `docs/sessions/033_tach-nen-va-dong-tac-chu-dui-duolingo.md`

---

## 3. Kết quả Kiểm chứng Thực tế

- **Tách nền RGBA (`python scripts/optimize_mascot_assets.py`)**:
  - 5 ảnh cutout RGBA kiểm tra góc `alpha == 0` và tâm `alpha > 200`, đối chiếu trực quan trên nền sáng & nền tối (`#131F24`) qua ảnh tổng hợp kiểm thử.
- **Gradle Build & Test (`.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain`)**:
  - `BUILD SUCCESSFUL`
  - **25 suites / 88 tests — 0 Failures, 0 Errors, 0 Skipped** (`DuiMascotMotionTest` bổ sung `actionChoreography_producesJumpArcShakeAndNeutralOffTransform` và `rigPoseCalculator_drivesActionPropsAndActionQuips`).
  - Debug APK: `C:\Users\ADMIN\AppData\Local\Temp\EnziiDictBuild\app\outputs\apk\debug\app-debug.apk` (`95.9 MB`).

---

## 4. Việc cần làm tiếp ở phiên sau
- Người dùng cài và kiểm tra trực quan bản Debug APK trên máy ảo `emulator-5554` / điện thoại thật (cả Light Mode & Dark Mode ở chế độ `Hoạt hình 2D` và `Dúi 3D tách nền` + các chip thử động tác trong Cài đặt) trước khi yêu cầu `git commit` / `git push` phát hành bản cập nhật mới (`AGENTS.md`).
