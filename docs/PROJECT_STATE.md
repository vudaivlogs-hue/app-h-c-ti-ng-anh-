# Trạng thái Dự án — Enzii Dict (`com.enziidict.app`)

> **Cập nhật lần cuối**: 2026-12-29 (00:16)  
> **Phiên gần nhất**: [040_chay-dem-n1-n5-mo-rong-noi-dung-dark-mode-test-va-vong-doi.md](./sessions/040_chay-dem-n1-n5-mo-rong-noi-dung-dark-mode-test-va-vong-doi.md)  
> **Trạng thái build**: `BUILD SUCCESSFUL` — **111/111** unit & Robolectric tests đạt (`testDebugUnitTest`, 33 suites, 0 failed/skipped), 0 warnings, Room **v11** (`dictionary.db` = `33,718,272` bytes ≈ `32.16 MB`), `assembleDebug` (`96.33 MB`); nhánh `main` đã đồng bộ & phát hành tag `v0.12.0` (phiên `039`–`040`).

---

## 1. Kiến trúc & Tech Stack đã chốt

| Thành phần | Lựa chọn đã chốt | Ghi chú |
| :--- | :--- | :--- |
| **Tên ứng dụng / Package ID** | **Enzii Dict** / `com.enziidict.app` | `minSdk = 26`, `compileSdk = 34`, `targetSdk = 34` |
| **Ngôn ngữ & UI** | Kotlin `2.0.21` + Jetpack Compose (Material 3 BOM `2024.10.01`) | Light/Dark Mode chuẩn hóa, Bento Grid Home, Haptic Feedback |
| **Tổ chức mã nguồn** | Single-module (`:app`) chia package rõ theo `core/`, `data/local/`, `feature/`, `ui/` | Build nhẹ, nhanh, dễ quản lý ở giai đoạn đầu |
| **Database Offline** | Room `2.6.1` + SQLite Pre-packaged (`createFromAsset("dictionary.db")`) + **FTS4** (`dictionary_fts`) | Index B-Tree `idx_dict_word_prefix` (< 15ms) + 4 trigger đồng bộ FTS4 |
| **Dependency Injection** | Hilt `2.52` + KSP `2.0.21-1.0.28` | Export Room schema tự động tại `app/schemas/` |
| **Dịch thuật & Ngữ pháp** | **Hybrid**: Google ML Kit Translate (`17.0.3`) offline EN ↔ VI + **Gemini API (BYOK)** | API Key mã hóa AES-256 bằng `EncryptedSharedPreferences` (`security-crypto`) |
| **AI Speaking Partner** | **Gemini Live API** (WebSocket `BidiGenerateContent` qua OkHttp `4.12.0`, PCM 16kHz/24kHz + `AcousticEchoCanceler`) + Fallback STT/TTS | Dùng chung API Key BYOK, tự động chấm điểm & gợi ý sửa câu sau buổi nói |
| **Shadowing & Âm thanh** | `TextToSpeech` (UK/US, 0.75x/1.0x/1.15x, Loop) + `MediaRecorder` (`.m4a` AAC) + `MediaPlayer` + `SpeechRecognizer` + Gemini Multimodal Audio | Hỗ trợ thuần offline và tăng cường AI phân tích trọng âm/nối âm |
| **Cấu hình & Lưu trữ nhẹ** | Preferences DataStore (`1.1.1`) + `EncryptedSharedPreferences` + `SharedPreferences` JSON | Lưu theme, streak, thư mục tự tạo, model Gemini và log luyện Shadowing |
| **Build Toolchain** | AGP `8.6.1`, Gradle Wrapper `8.9`, OpenJDK 17, Android SDK 34 | Kiểm thử JVM + Robolectric `4.13` (API 34) |

---

## 2. Cấu trúc Thư mục Hiện tại

```text
c:\O_D\app học tiếng anh\
├── AGENTS.md                            # Quy tắc workspace tự động nạp cho Antigravity
├── README.md                            # Hướng dẫn tổng quan, build & chạy máy ảo
├── keystore.properties.example          # Mẫu cấu hình ký số Release (copy sang keystore.properties)
├── .github/workflows/release-apk.yml    # CI tự động build, ký & phát hành APK Release lên GitHub Releases
├── docs/
│   ├── PROJECT_STATE.md                           # Tài liệu trạng thái hiện tại (file này)
│   ├── NIGHT_QUEUE.md                             # Hàng đợi việc ban đêm & nguyên tắc khóa gu cho /goal
│   ├── NIGHT_REPORT.md                            # Báo cáo tổng hợp buổi sáng sau mỗi phiên chạy ban đêm
│   └── sessions/
│       ├── 001_khoi-tao-va-ke-hoach.md                 # Nhật ký kiến trúc & kế hoạch khởi tạo
│       ├── 002_trien-khai-mvp-va-luu-ngu-canh.md       # Nhật ký triển khai MVP, lỗi đã sửa & lưu ngữ cảnh
│       ├── 003_thu-muc-so-tay-wordfolder.md            # Nhật ký nâng cấp WordFolder, Migration v1->v2 & SaveToFolderBottomSheet
│       ├── 004_tra-tu-dien-online-va-cache-offline.md  # Nhật ký tra cứu Online (Free Dictionary + ML Kit/Gemini) & cache Room
│       ├── 005_cau-hinh-release-apk-r8-keystore.md     # Nhật ký cấu hình Release R8/ProGuard, Keystore & arm64-v8a
│       ├── 006_hoan-thien-release-va-khoi-tao-git.md   # Nhật ký keystore.properties, .vscode Wrapper & Git init sạch
│       ├── 007_tu-dong-cap-nhat-github-releases.md     # Nhật ký In-App Update (GitHub Releases) & CI signed release
│       ├── 008_thong-bao-nhac-hoc-workmanager.md       # Nhật ký thông báo WorkManager, POST_NOTIFICATIONS & Deep Link
│       ├── 009_theo-doi-tien-do-duolingo-va-tong-ket.md # Nhật ký Room v3, Streak Freeze, Daily Quests & Tổng kết học tập
│       ├── 010_tich-hop-logo-va-linh-vat-chu-dui.md     # Nhật ký WebP chú Dúi (85.6 KB), Adaptive Icon & DuiMascotView
│       ├── 011_tong-ket-phien-thong-bao-tien-do-va-linh-vat-dui.md # Tổng hợp toàn bộ đợt nâng cấp 008 -> 010 & lỗi đã sửa
│       ├── 012_nap-tu-dien-fvdp-109k.md                 # Nhật ký nạp bộ FVDP 113.933 từ, DictionaryPackUpgrader & benchmark
│       ├── 013_focus-app-lock-va-mo-khan-cap.md         # Nhật ký Focus App Lock, AppBlockerService, BlockedAppActivity & Room v4
│       ├── 014_fix-gemini-404-va-live-speaking.md       # Nhật ký sửa lỗi Gemini HTTP 404, Model Discovery & Live Speaking fallback
│       ├── 015_focus-app-lock-3-lop-ben-bi.md           # Nhật ký nâng cấp Focus Lock 3 lớp chống vuốt tắt đa nhiệm
│       ├── 016_tong-ket-phien-focus-lock-3-lop-va-phat-hanh-v0-5-0.md # Tổng kết Focus Lock 3 lớp, hoàn tác Flashcard & phát hành v0.5.0
│       ├── 017_kho-tu-vung-mau-a1-b1.md                 # Nhật ký Kho bộ từ vựng mẫu CEFR A1-B1 (240 từ), Room v5 & Hub 2 khu vực
│       ├── 018_mo-rong-tu-vung-b1-c2-ielts-toeic.md     # Nhật ký mở rộng kho từ vựng B1-C2, IELTS, TOEIC (38 chủ đề, 595 từ), Dúi SMART & Coil cache
│       ├── 019_hinh-anh-minh-hoa-flashcard-coil.md      # Nhật ký Ảnh minh họa Flashcard (Coil 50MB cache, VocabImageResolver, Shimmer & Vector fallback)
│       ├── 020_tong-ket-kho-tu-vung-anh-minh-hoa-va-phat-hanh-v0-6-0.md # Tổng kết phiên kho từ vựng A1-C2/IELTS/TOEIC, ảnh Flashcard & release v0.6.0
│       ├── 021_gom-nhom-flashcard-theo-cap-do.md       # Tái cấu trúc Hub Flashcard dạng 8 Thẻ Nhóm thu gọn (Expandable Group) & Học cả nhóm
│       ├── 022_mo-rong-1240-tu-vung-lazy-batch-seed.md # Mở rộng 8 file JSON (62 chủ đề / 1.240 từ) & Lazy Seed + Batch Insert
│       ├── 023_sua-thong-ke-srs-hom-nay-va-hang-doi-den-han.md # Sửa logic đếm dueCount/learnedCount SRS hôm nay (tách từ pre-seed chưa học)
│       ├── 024_phan-hoi-sua-loi-shadowing-noi-ai.md     # Phản hồi sửa lỗi 3 phần cho Luyện Shadowing & Nói AI + Dúi FOCUSED/HAPPY + Đọc lại / Câu tiếp theo
│       ├── 025_onboarding-muc-tieu-va-lo-trinh-hoc.md   # Luồng Onboarding 3 bước cá nhân hóa mục tiêu học, đồng bộ Home/Daily Quests/FocusLock & mở lại từ Cài đặt
│       ├── 026_huy-hieu-thanh-tuu-va-the-chia-se.md     # Hệ thống Huy hiệu & Mốc thành tựu (Room v6) + Thẻ chia sẻ tiến độ PNG (`Intent.ACTION_SEND`) + Dúi HAPPY
│       ├── 027_luyen-thi-exam-hub-va-50-de-thi.md       # Phân hệ Luyện thi (Exam Hub & Mock Tests): A1–B1, B2–C2, IELTS, TOEIC × 4 kỹ năng × 50 đề, Mini/Full Test, Room v7
│       ├── 028_toi-gian-man-hinh-chinh-home.md          # Tái thiết kế HomeScreen tối giản (Header gọn + 5 Thẻ Chức năng học 1 chạm) & dời Lộ trình học vào Cài đặt
│       ├── 029_bo-cuc-home-luoi-6-ky-nang.md            # Cập nhật HomeScreen: gỡ "Học nhanh 3 phút", giữ Luyện thi + Focus Lock ở trên & Lưới 2 cột 6 kỹ năng chỉ tên chức năng
│       ├── 030_luyen-nghe-va-ngu-phap.md                # Nâng cấp toàn diện Luyện nghe (Nghe hiểu + Chép chính tả + Transcript tương tác) & Ngữ pháp (Lý thuyết + Thực hành 3 dạng + AI Tutor), Room v8
│       ├── 031_animation-linh-vat-chu-dui.md            # Hệ thống animation tương tác chú Dúi (DuiMascotMotion + Lottie fallback + chạm phản ứng + tiết chế khi thi/thẻ + tắt/bật trong Cài đặt)
│       ├── 032_linh-vat-dui-hoat-hinh-vector.md         # Nâng cấp chú Dúi Hoạt hình 2D tách bộ phận kiểu Duolingo (Compose Canvas rigging: chớp mắt, tai, vẫy tay, khẩu hình nói, kính/tai nghe) & bộ chọn trong Cài đặt
│       ├── 033_tach-nen-va-dong-tac-chu-dui-duolingo.md # Tách nền RGBA 5 sắc thái chú Dúi, gỡ khung tròn nền kem (bóng đổ co giãn dưới chân), Splash chào mừng & bộ 10 động tác theo ngữ cảnh toàn app
│       ├── 034_toi-uu-hieu-nang-va-gon-giao-dien.md # Gói A: Edge-to-Edge, BackHandler + rememberSaveable, EnziiSemanticColors Dark/Light, OkHttpClient singleton, TtsManager AudioFocus, Canvas 0-alloc & lược gọn chú thích UI
│       ├── 035_goi-b-c-lazycolumn-sfx-lich-su-va-tach-component.md # Gói B + C: LazyColumn, Micro-SFX PCM, Lịch sử tra từ & dịch Room v9, SharedWordLookupBottomSheet & tách 6 màn hình lớn thành *Components.kt
│       ├── 036_giao-dien-luoi-flashcard-va-go-tu-truoc-khi-lat.md # Hub Flashcard lưới 2 cột chỉ giữ tiêu đề + kiểm tra gõ từ ngẫu nhiên (Gõ EN / Dịch VI) & mở thẻ ngay sau khi nhập
│       ├── 037_tach-rieng-luyen-nghe-va-luyen-viet-luoi-8-cap-do.md # Tách riêng Luyện nghe & Luyện viết khỏi Luyện thi với giao diện lưới 8 cấp độ tối giản, Room v10 (`writing_submissions`) & 16 bài/đề
│       ├── 038_widget-nghe-ranh-tay-on-loi-sai-doc-shadowing-8-cap-do-va-sao-luu.md # Home Widget chú Dúi, Nghe rảnh tay foreground service, Sổ tay lỗi sai (Room v11), lưới 8 cấp độ Đọc/Shadowing + AI/Ending sounds & Sao lưu/Khôi phục JSON
│       ├── 039_mo-khoa-the-flashcard-go-tu-tuy-chon.md # Mở khóa thẻ Flashcard mọi lúc — biến phần gõ từ/dịch nghĩa thành bài luyện thêm tùy chọn
│       └── 040_chay-dem-n1-n5-mo-rong-noi-dung-dark-mode-test-va-vong-doi.md # Chạy đêm N1–N5: mở rộng 24 Nghe/Viết/Đọc & 40 Shadowing, chuẩn Dark Mode, thêm unit test & khóa vòng đời TTS
├── scripts/
│   ├── build_dictionary_db.py           # Parse FVDP 109K / Wiktionary JSONL / seed -> assets/dictionary.db
│   ├── generate_vocab_packs_a1_b1.py    # Dữ liệu gốc A1-B1 (15 chủ đề)
│   ├── generate_vocab_packs_advanced.py # Dữ liệu gốc B1-C2/IELTS/TOEIC (23 chủ đề)
│   ├── vocab_builder/                   # build_all_vocab_packs.py + expansion_*.py -> 8 file vocab_<level>.json (62 chủ đề / 1.240 từ)
│   ├── export_keystore_base64.ps1       # Xuất enzii-release.jks sang Base64 vào Clipboard cho GitHub Secrets
│   └── optimize_mascot_assets.py        # Nén logo/5 sắc thái chú Dúi sang WebP + Adaptive Icon
├── tools/dict-builder/
│   ├── seed_dictionary.json             # 40 mục từ chi tiết (IPA UK/US, ví dụ, đồng nghĩa, collocations)
│   └── seed_articles.json               # 5 bài đọc song ngữ A2 – C1
├── start-emulator.bat                   # Mở nhanh máy ảo Android 14 (Enzii_Pixel_API34)
└── app/src/
    ├── main/
    │   ├── AndroidManifest.xml          # MainActivity + QuickLookupActivity + BlockedAppActivity + AppBlockerService
    │   ├── assets/                      # dictionary.db (32.16 MB) + 8 file vocab_<level>.json + listening_lessons.json (24 bài) + grammar_topics.json + writing_prompts.json (24 đề) + reading_articles.json (24 bài) + shadowing_packs.json (40 câu)
    │   ├── res/                         # drawable-nodpi (7 WebP chú Dúi 85.6 KB), Widget Light/Dark XML & Adaptive Icon (#0D9488 / #F59E0B)
    │   └── java/com/enziidict/app/
    │       ├── MainActivity.kt          # EnziiSplashOverlay + LocalSoundEffectsEnabled + DictionaryPackUpgrader + VocabPackSeeder + Focus Lock + Listening/Writing/Grammar/Mistakes/HandsFree + 5 tab đáy
    │       ├── widget/                  # EnziiWordWidgetProvider & EnziiWidgetDataHelper (Home Screen Widget chú Dúi + Streak + đổi từ)
    │       ├── ui/
    │       │   ├── theme/               # Color.kt, Type.kt, Theme.kt (Light & Dark Mode + EnziiSemanticColors)
    │       │   └── components/          # BentoCard, DuiVectorCharacter, DuiMascotView & DuiMascotMotion, FlashcardIllustrationCard, SharedWordLookupBottomSheet, SaveToFolderBottomSheet, PosPill, CefrPill, IpaAudioPill, EnziiHaptics
    │       ├── data/local/              # EnziiDatabase (v11), EnziiDatabaseMigrations (1->11), DatabaseModule, entity/ (kèm MistakeItemEntity, WritingSubmissionEntity, LookupHistoryEntity, TranslationHistoryEntity, ListeningProgressEntity, GrammarProgressEntity) & dao/ (kèm MistakeDao, WritingDao, HistoryDao, SkillProgressDao)
    │       ├── core/
    │       │   ├── backup/              # EnziiBackupManager (Xuất/Nhập tiến độ offline JSON, không chứa API Key)
    │       │   ├── model/               # Dictionary, SRS, Speaking, Grammar, Reading models, LearningGoalModels, VocabPackLevel, AchievementModels & ExamModels
    │       │   ├── database/            # DictionaryRepository, DictionaryPackUpgrader, VocabPackSeeder (nạp tăng dần + Worker), VocabImageCatalog, LearningProgressRepository, FocusLockRepository & AchievementRepository
    │       │   ├── audio/               # EnziiSoundEffects (Micro-SFX PCM), TtsManager (chọn giọng thiết bị EN + speed), OnlineAudioPlayer, LiveAudioManager, ShadowingAudioController, ShadowingSpeechRecognizer, PronunciationScorer
    │       │   ├── network/             # SecureApiKeyStore, SettingsDataStore, VocabImageResolver, GeminiModelCatalogService, GeminiSpeakingTurnService, OfflineMlKitTranslator, OnlineDictionaryRepository, AppUpdateManager, GeminiGrammarService, GeminiGrammarTutorService, GeminiLiveClient, SpeakingEvaluationService, GeminiShadowingCoachService, GeminiExamGraderService
    │       │   └── notification/        # EnziiNotificationHelper (Daily, Word, Focus Lock), StudyNotificationScheduler, DailyStudyReminderWorker, DailyWordNotificationWorker
    │       └── feature/
    │           ├── home/                # HomeScreen (Header chú Dúi + Streak/XP + Cài đặt, Thẻ Luyện thi + Focus App Lock + hàng Ôn lỗi sai / Nghe rảnh tay, Lưới 2 cột 6 kỹ năng)
    │           ├── mistakes/            # MistakesScreen + MistakesViewModel (Sổ tay lỗi sai liên kỹ năng, lọc nguồn, kiểm tra & tự xóa sau 2 lần đúng liên tiếp)
    │           ├── audio/               # HandsFreeScreen + HandsFreeViewModel + HandsFreeAudioService + HandsFreePlaybackController (Nghe rảnh tay foreground + hẹn giờ ngủ)
    │           ├── listening/           # ListeningScreen + ListeningComponents, ListeningViewModel, ListeningRepository, ListeningModels (Lưới 8 cấp độ 2 cột + Nghe hiểu/Chính tả/Transcript)
    │           ├── writing/             # WritingScreen + WritingComponents, WritingViewModel, WritingRepository, WritingModels (Lưới 8 cấp độ 2 cột + Soạn bài, đếm từ, gợi ý/từ khóa, AI/chấm nhanh, bài mẫu & lịch sử Room v10)
    │           ├── grammar/             # GrammarScreen + GrammarComponents, GrammarViewModel, GrammarRepository, GrammarModels (LazyColumn + Lý thuyết/Thực hành 3 dạng/AI Tutor)
    │           ├── exam/                # ExamHubScreen, ExamHubViewModel, ExamBankGenerator, ExamRunnerScreen + ExamRunnerComponents, ExamRunnerViewModel
    │           ├── onboarding/          # OnboardingScreen & OnboardingViewModel (3 bước cá nhân hóa mục tiêu học)
    │           ├── progress/            # LearningSummaryScreen, LearningSummaryViewModel, SessionRecapComponents, AchievementUiComponents & ProgressCardBitmapRenderer
    │           ├── dictionary/          # DictionaryScreen (113.933 từ + Online + Tra gần đây từ Room v9), DictionaryViewModel
    │           ├── quicklookup/         # QuickLookupActivity (popup nổi ACTION_PROCESS_TEXT)
    │           ├── srs/                 # FlashcardScreen + FlashcardComponents + FlashcardRecallValidator (Hub 8 ô lưới 2 cột tối giản + lưới chủ đề con + gõ từ ngẫu nhiên theo thẻ Gõ EN / Dịch VI trước khi mở thẻ 3D SM-2)
    │           ├── reading/             # ReadingScreen (5 bài A2–C1, SharedWordLookupBottomSheet, Shadowing từng đoạn)
    │           ├── translate/           # TranslateScreen (Tầng 1 ML Kit + Tầng 2 Gemini + Lịch sử dịch Room v9), TranslateViewModel
    │           ├── speaking/            # SpeakingScreen & SpeakingHistoryScreen
    │           ├── shadowing/           # ShadowingScreen + ShadowingComponents (chunks, 0.75x–1.15x, loop, ghi âm đối chiếu, AI stress/linking)
    │           ├── focuslock/           # FocusLockScreen, FocusLockViewModel, FocusLockPermissions, EnziiAppLockAccessibilityService, AppBlockerService, FocusLockResilience & BlockedAppActivity
    │           └── settings/            # SettingsScreen + SettingsComponents (Lộ trình, Theme, Chú Dúi, SFX toggle, BYOK AES-256, model Gemini, ML Kit, thông báo, Focus Lock)
    └── test/java/com/enziidict/app/     # 33 bộ test (111 test cases) — 100% PASS
```

---

## 3. Trạng thái Các Module

### Đã hoàn thành & Kiểm thử
- [x] **Bộ Từ điển Lớn FVDP 109K (`113.933` mục từ, `DictionaryPackUpgrader`)**: Tải & chuẩn hóa `anhviet109K.txt`, đóng gói `dictionary.db` (`32.05 MB`), ưu tiên rank từ CEFR phổ biến, tối ưu truy vấn 3 tầng (`11–29ms`), tự động nâng cấp cho máy cài bản cũ mà bảo toàn `saved_words`/`user_streak_state`.
- [x] **Bộ Logo, Adaptive Icon & Linh vật Chú Dúi (`res/drawable-nodpi`, `DuiMascotView`)**: Nén 7 tệp WebP tổng `85.6 KB`, Adaptive Icon an toàn không cắt viền (`#0D9488` + `#F59E0B`), `EnziiSplashOverlay`, `MascotMood` (`INQUISITIVE`, `FOCUSED`, `HAPPY`, `SLEEPY`, `SMART`), `MascotLevel` (`BASIC`, `INTERMEDIATE`, `ADVANCED`) và tooltip ngữ cảnh tích hợp tại Splash, Home, Dictionary, Speaking, Shadowing, Recap & Learning Summary.
- [x] **Tầng dữ liệu Room + Pre-packaged SQLite (`data/local`, `scripts/build_dictionary_db.py`)**: Schema v3 (`113.933` từ, `dictionary_fts` FTS4 + 4 trigger, `word_folders`, `daily_study_logs`, `user_streak_state`, `MIGRATION_1_2`, `MIGRATION_2_3`).
- [x] **Trang chủ Bento Grid & Hệ thống UI/UX (`feature/home`, `ui/theme`, `ui/components`)**: Light/Dark Mode, Typography rõ cấp bậc, `PosPill`/`CefrPill`/`IpaAudioPill`, Haptic Feedback, Streak Hero + lịch 7 ngày + Freeze + 3 Nhiệm vụ hằng ngày.
- [x] **Theo dõi Tiến độ, Post-Session Recap & Tổng kết (`LearningProgressRepository`, `feature/progress`)**: Tự động ghi XP/từ/phút từ SRS, Shadowing, Reading và AI Speaking; bảo vệ chuỗi bằng Streak Freeze; màn chúc mừng sau phiên Flashcard & Speaking; `LearningSummaryScreen` (biểu đồ cột 7/30 ngày, số từ thành thạo Mastered, điểm mạnh nhất, từ vựng tiêu biểu tuần).
- [x] **Tra cứu Từ điển Hybrid (Offline + Online) (`feature/dictionary`, `OnlineDictionaryRepository`) & Tra nhanh (`feature/quicklookup`)**: Tìm kiếm 3 tầng offline (113.933 từ, lemmatization) kết hợp tra cứu trực tuyến qua Free Dictionary API + ML Kit / Gemini AI, tự động lưu cache vào Room để tra lại offline, hỗ trợ nút **"Mở rộng Online"** (Anh–Anh, audio bản xứ `OnlineAudioPlayer`, từ trái nghĩa) và gắn nhãn nguồn `Offline`/`Online`.
- [x] **Sổ tay Từ vựng, Thư mục `WordFolder` & Flashcard SM-2 (`feature/srs`, `ui/components/SaveToFolderBottomSheet`)**: Room v2 (`word_folders` + `saved_words.folder_id` + `MIGRATION_1_2` an toàn), `SaveToFolderBottomSheet` chọn/tạo nhanh thư mục từ Chi tiết từ & `QuickLookupActivity`, hiển thị trạng thái `Đã lưu • <Thư mục>`, dải thẻ thư mục lọc trực tiếp và ôn Flashcard 3D SM-2 riêng từng chủ đề.
- [x] **Đọc Song ngữ (`feature/reading`)**: 5 bài đọc A2–C1, ẩn/hiện bản dịch toàn bài & từng đoạn, chạm bất kỳ từ nào mở `ModalBottomSheet` tra từ + nghe UK/US + lưu SRS.
- [x] **Dịch Hybrid & Cài đặt (`feature/translate`, `feature/settings`)**: ML Kit dịch offline hai chiều + quản lý tải/xóa gói ngôn ngữ, Gemini API phân tích ngữ pháp/idioms/sắc thái từ, mã hóa API Key AES-256, xử lý lỗi thiếu key/mất mạng.
- [x] **AI Speaking Partner & Lịch sử (`feature/speaking`)**: `LiveAudioManager` (PCM 16kHz + `AcousticEchoCanceler` + `AudioTrack` 24kHz), Gemini Live WebSocket, 5 kịch bản & 3 trình độ, sóng âm động, phụ đề song ngữ, lưu `speaking_sessions`/`speaking_messages`, đánh giá AI sau buổi nói & lưu từ mới vào SRS.
- [x] **Luyện Shadowing + AI Coach (`feature/shadowing`)**: Tách cụm nhịp (chunks), mở từ Từ điển/Đọc/4 chủ đề mẫu, UK/US `0.75x–1.15x`, Loop, tự động thu sau khi nghe (3-2-1), `MediaRecorder` `.m4a` + đối chiếu `Giọng mẫu ↔ Giọng của bạn`, `SpeechRecognizer` offline + highlight 3 màu từng từ, Gemini phân tích trọng âm/nối âm, lưu lịch sử tiến bộ & từ hay vấp.
- [x] **Máy ảo Android 14 (`Enzii_Pixel_API34`)**: Đã cài Emulator (WHPX), AVD Pixel 6 (2GB RAM) và tạo [start-emulator.bat](../start-emulator.bat).
- [x] **Cấu hình Release APK, Keystore, R8/ProGuard & ABI `arm64-v8a`**: `.gitignore` bảo mật secret, `keystore.properties.example`, `app/build.gradle.kts` (`isMinifyEnabled = true`, `isShrinkResources = true`, `abiFilters = ["arm64-v8a"]`), `app/proguard-rules.pro` cho Room/Hilt/ML Kit/Kotlinx Serialization/Tink; `assembleRelease` thành công.
- [x] **Tự động Cập nhật Trong App (GitHub Releases) & CI/CD Signed Release**: `AppUpdateManager` + `FileProvider` + thẻ cập nhật trong `SettingsScreen` + badge `MainActivity` + workflow `.github/workflows/release-apk.yml` tự tăng `versionCode` và ký bằng `enzii-release.jks` qua GitHub Secrets.
- [x] **Thông báo Học tập Thông minh (`core/notification`, `WorkManager`)**: Xin quyền `POST_NOTIFICATIONS` trên Android 13+, nhắc học giữ Streak (`DailyStudyReminderWorker` với `TimePickerDialog`), thông báo Từ vựng / Mẫu câu mỗi ngày (`DailyWordNotificationWorker` 1–2 lần/ngày, `BigTextStyle`) kèm nút hành động & Deep Link mở thẳng Từ điển/Flashcard/Shadowing.
- [x] **Focus App Lock 3 Lớp Bền Bỉ & Mở khẩn cấp (`feature/focuslock`, Room v4)**: `EnziiAppLockAccessibilityService` (bắt `TYPE_WINDOW_STATE_CHANGED` tức thì & không bị kill khi vuốt tắt app), `AppBlockerService` (`START_STICKY` + `onTaskRemoved()` lên lịch `AlarmManager` + `WorkManager` watchdog 15p + `BOOT_COMPLETED` receiver), kiểm tra 3 quyền thiết yếu Xanh/Đỏ (Trợ năng, Overlay, Pin không hạn chế) + hướng dẫn Autostart OEM, bảo vệ tuyệt đối Enzii Dict / Settings / Dialer khẩn cấp và cơ chế mở khẩn cấp tự reset qua ngày mới.
- [x] **Tự động Đồng bộ Model Gemini & Sửa Live Speaking (`GeminiModelCatalogService`, `GeminiSpeakingTurnService`, `GeminiLiveClient`)**: Truy vấn `/v1beta/models` kiểm tra Key & tải model khả dụng ngay trong Cài đặt, tự phục hồi HTTP 404 trên toàn bộ dịch vụ REST, hỗ trợ binary frame (`ByteString`) + `setupComplete` gate cho WebSocket và fallback **AI Giọng nói (STT + Gemini + TTS)** mượt mà trên mọi tài khoản/API Key.
- [x] **Kho Bộ Từ Vựng Mẫu Mở Rộng (`A1–C2`, `IELTS`, `TOEIC`) (`vocab_<level>.json`, `VocabPackSeeder`, `VocabImageCatalog`)**: Tổng cộng **62 chủ đề × 20 từ = 1.240 từ** chia thành 8 file JSON độc lập (`vocab_a1.json` 160 từ, `vocab_a2.json` 160 từ, `vocab_b1.json` 180 từ, `vocab_b2.json` 160 từ, `vocab_c1.json` 140 từ, `vocab_c2.json` 120 từ, `vocab_ielts.json` 160 từ, `vocab_toeic.json` 160 từ) đầy đủ IPA, nghĩa, `collocation`, ví dụ song ngữ, `imageQuery`; **Lazy Seed + Batch Insert** (chỉ nạp lõi `A1` lúc khởi động, nạp batch transaction `OnConflictStrategy.IGNORE` khi người dùng mở nhóm hoặc bấm "Học cả nhóm"), tự bổ sung từ mới vào chủ đề cũ mà bảo toàn 100% tiến độ SRS; hiển thị chú Dúi Học Giả (`MascotMood.SMART`) cho nhóm `B2–C2`/`IELTS`/`TOEIC`.
- [x] **Hình ảnh Minh họa Trực quan Flashcard (`VocabImageResolver`, `FlashcardIllustrationCard`, Coil 50MB Cache)**: Nạp thumbnail từ Wikipedia REST / Wikimedia Commons theo `imageQuery` & từ loại (`User-Agent` chuẩn), lưu cache URL (`SharedPreferences`) + `DiskCache` 50MB (`respectCacheHeaders(false)`) hiển thị tức thì offline ở các lần ôn sau, shimmer loading khi nạp lần đầu, fallback đồ họa vector biểu tượng chủ đề thẩm mỹ khi offline/từ trừu tượng, kèm menu góc trên phải cho phép bật/tắt **"Hiển thị ảnh minh họa"** và chọn **"Đặt ảnh ở mặt trước"** / mặt sau.

- [x] **Hub Flashcard Gọn Gàng Dạng Thẻ Nhóm Thu Gọn (`FlashcardScreen`, `SrsViewModel`, `SavedWordDao`)**: Giữ gọn khu vực **"Thư mục của tôi"** (dải thẻ thư mục + tạo/đổi tên/xóa + nút Ôn/Học, loại bỏ danh sách từ & khung gợi ý dài bên dưới); gom 38 chủ đề vào 8 **Expandable Group Cards** (`A1`–`C2`, `IELTS`, `TOEIC`) mặc định thu gọn, hiển thị badge cấp độ, số chủ đề con, tổng tiến độ + `LinearProgressIndicator`, nút **"Học cả nhóm"** (ôn gộp toàn bộ từ trong cấp độ) và `AnimatedVisibility` mở danh sách chủ đề con tối giản.

- [x] **Chuẩn hóa Thống kê & Hàng đợi "SRS hôm nay" (`SavedWordDao`, `WordFolderDao`, `VocabPackSeeder`, `HomeScreen`)**: Khởi tạo từ pre-seed với `lastReviewedAt = 0L`, `nextReviewAt = 0L`; lọc chặt `dueCount` chỉ tính từ đã học (`lastReviewedAt > 0` hoặc `repetitions > 0`) hoặc từ cá nhân tự lưu; thêm `observeLearnedCount()`, hiển thị `"{dueCount} thẻ đến hạn • {learnedCount} đã học"` và hộp thoại thân thiện dẫn tới chọn chủ đề mới khi `dueCount == 0`.
- [x] **Phản hồi Sửa lỗi 3 Phần Shadowing & Nói AI (`GeminiShadowingCoachService`, `GeminiSpeakingTurnService`, `StructuredSpeakingFeedbackCard`)**: Trả về phản hồi 3 phần (**Điểm làm tốt**, **Cần cải thiện**, **Gợi ý đọc lại tự nhiên** + TTS nghe mẫu), nút **Đọc lại câu này** / **Câu tiếp theo** và chú Dúi `FOCUSED` / `HAPPY`.
- [x] **Onboarding / Goal Setup 3 Bước (`feature/onboarding`, `LearningGoalModels`, `SettingsDataStore`)**: Khảo sát mục tiêu (`A1–A2`, `B1–B2`, `C1–C2`, `IELTS`, `TOEIC`), cam kết phút/thẻ hằng ngày, tùy chọn Focus Lock, chú Dúi tương tác theo lựa chọn, bảo vệ người dùng cũ không bị kẹt và đồng bộ gợi ý chủ đề trên `HomeScreen` + `FocusLockConfig`.
- [x] **Hệ thống Huy hiệu, Mốc thành tựu & Thẻ chia sẻ Tiến độ (`AchievementRepository`, Room v6, `ProgressCardBitmapRenderer`, `AchievementUiComponents`)**: Lưu trạng thái mở khóa & ngày đạt mốc 11 huy hiệu (Streak, Vốn từ, Chủ đề/Trình độ nâng cao, Kỷ luật Focus 7 ngày) trong Room v6; dialog ăn mừng chú Dúi `HAPPY`; thẻ tổng kết `#0D9488` + `#F59E0B` render `Bitmap` `1080x1350` PNG an toàn trên nền & chia sẻ qua `Intent.ACTION_SEND`; khu vực Huy hiệu trên `LearningSummaryScreen`.
- [x] **Phân hệ Luyện thi (`feature/exam`, `ExamModels`, `GeminiExamGraderService`, Room v7)**: Hỗ trợ 4 cấp độ (`A1–B1`, `B2–C2`, `IELTS`, `TOEIC`) × 4 kỹ năng (`Reading`, `Listening`, `Writing`, `Speaking`) × **50 đề/kỹ năng**, **Mini Test** (ngẫu nhiên) & **Full Test** (popup chọn đủ 4 kỹ năng chuẩn hoặc ghép tùy ý), **`ExamInfoBottomSheet`**, đồng hồ đếm ngược chuẩn quốc tế (tự động nộp khi hết giờ), chấm trắc nghiệm tức thì + chấm Writing/Speaking bằng Gemini AI (kèm fallback offline), lưu lịch sử điểm/band (`exam_attempts`).
- [x] **HomeScreen Tối giản & Lưới 6 Kỹ năng (`HomeScreen`, `HomeViewModel`, `ExamHubScreen`, `SettingsScreen`, `MainActivity`)**: Gỡ hoàn toàn "Học nhanh 3 phút" và các mô tả dài dòng khỏi `HomeScreen`; giữ thẻ nổi **Luyện thi** + **Focus App Lock** ở phía trên, bên dưới là **lưới 2 cột 6 thẻ chỉ hiển thị tên chức năng** (**Luyện nói Shadowing**, **Từ vựng Flashcard**, **Luyện đọc**, **Luyện viết**, **Ngữ pháp**, **Luyện nghe**), hỗ trợ mở thẳng tab kỹ năng `WRITING`/`LISTENING` trong `ExamHubScreen`; khu vực xem & chỉnh sửa Lộ trình học giữ gọn trong `SettingsScreen`.
- [x] **Luyện nghe Toàn diện (`feature/listening`, `listening_lessons.json`, Room v8)**: 12 bài nghe 4 cấp độ (`A1–A2`, `B1–B2`, `C1–C2`, `IELTS/TOEIC`); 2 chế độ **Nghe hiểu** (trắc nghiệm có giải thích) & **Nghe chép chính tả** (so khớp từng từ xanh/vàng/đỏ qua `PronunciationScorer`); trình phát TTS Play/Pause, lùi 5s / nghe lại câu, `0.75x/1.0x/1.25x` và bộ chọn giọng đọc tiếng Anh khả dụng trên thiết bị (`TtsManager`); Transcript song ngữ ẩn/hiện có chạm từng từ tra nghĩa offline + lưu 1 chạm vào thư mục Flashcard; đồng bộ tiến độ vào `listening_progress`.
- [x] **Ngữ pháp Tương tác & AI Tutor (`feature/grammar`, `grammar_topics.json`, `GeminiGrammarTutorService`, Room v8)**: 14 chủ điểm chia theo 7 nhóm (*Các thì, Bị động, Điều kiện, Mệnh đề quan hệ, So sánh, Giới từ & Liên từ, TOEIC/IELTS*); mỗi bài gồm 2 tab **Lý thuyết siêu gọn** (tình huống dùng, khung công thức, ví dụ phát âm TTS, khung cảnh báo **Lỗi thường gặp Sai vs. Đúng**) và **Thực hành tương tác** 3 dạng (*Trắc nghiệm 4 lựa chọn, Điền từ/Chia động từ, Chạm sắp xếp câu*); giải thích ngay khi chọn + tùy chọn BYOK **"Giải thích thêm với AI"** & **"Sinh thêm câu luyện tập với AI"**; đồng bộ số câu đúng/hoàn thành vào `grammar_progress`.
- [x] **Hệ thống Animation Tương tác Linh vật Chú Dúi (`DuiMascotMotion`, `DuiMascotView`, `lottie-compose`, `SettingsScreen`)**: Animation GPU (`graphicsLayer` + `InfiniteTransition` + `animateFloatAsState`) đặc trưng cho cả 5 trạng thái (`INQUISITIVE`, `FOCUSED`, `HAPPY`, `SLEEPY`, `SMART`); tích hợp `Lottie` (`MascotLottieResolver`) tự fallback sang WebP + lớp vector động mượt mà (`MascotVectorAccentOverlay`); chạm linh vật nhún nảy + đổi biểu cảm tạm thời + bong bóng lời thoại `Popup` tự đóng; tiết chế theo ngữ cảnh (`EXPRESSIVE` ở Home/Nói AI/Tổng kết/Recap/Thành tựu, `SUBTLE` ở Flashcard/Làm bài thi/Từ điển/Nghe) và công tắc bật/tắt toàn cục trong Cài đặt (`LocalMascotAnimationEnabled`).
- [x] **Chú Dúi Hoạt hình 2D Tách Bộ Phận Kiểu Duolingo (`DuiVectorCharacter`, `DuiRigPoseCalculator`, `MascotVisualStyle`)**: Dựng nhân vật chú Dúi 2D bằng Compose `Canvas` có khung xương tách từng bộ phận: bóng đổ mặt đất co giãn theo nhịp nhảy, thân tròn khăn quàng teal + chuông vàng, hai tay giơ vẫy độc lập, đầu nghiêng độc lập, hai tai rung rinh, mắt tự chớp theo chu kỳ + đồng tử liếc + cong `^ ^` khi vui, má ửng hồng, mũi & răng thỏ đặc trưng cùng khẩu hình mấp máy theo `speakingAmplitude` ở màn Nói AI, và phụ kiện kính học giả (`SMART`) / tai nghe (`FOCUSED`) / `Zzz` (`SLEEPY`) / sao lấp lánh (`HAPPY`). Hỗ trợ chuyển tức thì giữa **Hoạt hình 2D** và **Ảnh vẽ** cùng preview 5 biểu cảm ngay trong Cài đặt.
- [x] **Tách Nền Hoàn Toàn & Bộ 10 Động Tác Chú Dúi Theo Yêu Cầu (`optimize_mascot_assets.py`, `MascotActionChoreography`, `DuiMascotView`)**: Tách nền RGBA không viền cho toàn bộ 5 ảnh `mascot_dui_*.webp`, gỡ bỏ khung tròn nền kem ở cả chế độ **Hoạt hình 2D** và **Dúi 3D tách nền** để linh vật đứng tự do trên Light/Dark Mode với bóng đổ oval co giãn dưới chân; xây dựng 10 động tác theo kịch bản (`WELCOME_WAVE` ở Splash/Home, `CELEBRATE_JUMP` 4 pha bật nhảy tung hoa giấy khi đúng/vượt bài, `STUDY_START`, `LISTEN_GROOVE`, `EXAM_CHEER`, `THINKING_PEEK`, `WRONG_OOPS`, `TALKING_SPEAK`, `SLEEPY_YAWN`) gắn trên mọi màn hình học tập, thi thử và cho phép bấm thử trực tiếp trong Cài đặt.
- [x] **Tối Ưu Hiệu Năng, Điều Hướng, Dark Mode & Gọn Giao Diện (Gói A — Phiên 034)**: Bật `enableEdgeToEdge()` đồng bộ thanh trạng thái Sáng/Tối, bổ sung `BackHandler` cho `MainActivity` + 5 màn hình chi tiết (`Grammar`, `Listening`, `Reading`, `Flashcard`, `ExamRunner`), lưu trạng thái điều hướng qua `rememberSaveable` + chuyển trang `AnimatedContent`, cache `checkLatestReleaseIfDue` (6h/lần); tạo `EnziiSemanticColors` cho Dark/Light Mode ở 8 màn hình; gom `@Singleton OkHttpClient` (`NetworkModule`) cho toàn bộ dịch vụ Gemini/Online/Image và gỡ Retrofit thừa; bổ sung hàng đợi init + `AudioFocusRequest` trong `TtsManager`; tạm dừng animation chú Dúi khi `ON_STOP` và khử cấp phát `Path` trong `Canvas`; sửa sạch 3 cảnh báo deprecated và lược gọn các mô tả dài dòng trên UI.
- [x] **Gói B & Gói C — LazyColumn, Micro-SFX, Lịch sử Room v9 & Tái Cấu Trúc UI (Phiên 035)**: Chuyển các danh sách dài sang `LazyColumn` có `key` ổn định (`ExamRunnerScreen`, `GrammarPracticeTab`, `ListeningLessonWorkspace` + từng dòng transcript); bổ sung âm thanh phản hồi học tập `EnziiSoundEffects` (tổng hợp sóng PCM 16-bit offline không cần asset nặng, công tắc bật/tắt `soundEffectsEnabled` trong `SettingsDataStore`/`SettingsScreen`, gắn vào Flashcard/Grammar/Listening/ExamRunner); nâng cấp Room v9 (`lookup_history` + `translation_history`, `HistoryDao`, `MIGRATION_8_9`, đồng bộ `build_dictionary_db.py` + `dictionary.db`) hiển thị **Tra gần đây** ở `DictionaryScreen` và **Lịch sử dịch** 1 chạm ở `TranslateScreen`; gom `SharedWordLookupBottomSheet` dùng chung cho Đọc & Nghe và tách 6 file Screen lớn thành `*Screen.kt` + `*Components.kt`.
- [x] **Giao diện Lưới Flashcard & Kiểm tra Ghi từ Ngẫu nhiên (Phiên 036)**: Chuyển Hub **Kho chủ đề** và danh sách chủ đề con sang dạng **ô lưới 2 cột tối giản** (`LevelGridTile`, `LevelTopicsGridScreen`, `TopicGridTile`), bỏ toàn bộ chú thích/số đếm rườm rà trên Hub và mặt thẻ; thêm [FlashcardRecallValidator](../../app/src/main/java/com/enziidict/app/feature/srs/FlashcardRecallValidator.kt) tự động random theo từng thẻ giữa **Gõ tiếng Anh** (`TYPE_ENGLISH`) và **Dịch tiếng Việt** (`TRANSLATE_VI`), yêu cầu gõ câu trả lời rồi nhấn **Mở thẻ** để phát SFX chấm đúng/sai và lật thẻ ngay (hiển thị **"Bạn gõ: ... • Chính xác / Chưa khớp"** ở mặt sau).
- [x] **Tách riêng Luyện nghe & Luyện viết với Lưới 8 Cấp Độ (Phiên 037)**: Sửa `HomeScreen` & `MainActivity` để **Luyện nghe** (`ListeningScreen`) và **Luyện viết** (`WritingScreen`) mở thẳng hai màn hình học độc lập thay vì đi qua `ExamHubScreen`; chuẩn hóa cả hai màn hình sang **ô lưới 2 cột 8 cấp độ** (`A1–C2`, `IELTS`, `TOEIC`) chỉ hiển thị nhãn cấp độ và số bài/đề gọn nhẹ; mở rộng `listening_lessons.json` thành **16 bài** (2 bài/cấp độ) và tạo mới `writing_prompts.json` (**16 đề**, 2 đề/cấp độ); nâng cấp Room **v10** (`writing_submissions`, `WritingDao`, `MIGRATION_9_10`, đồng bộ `dictionary.db`) hỗ trợ trình soạn thảo, đếm từ trực tiếp, dàn ý/chèn từ khóa 1 chạm, bài mẫu tham khảo, chấm điểm AI Gemini (hoặc chấm nhanh + mở bài mẫu khi offline) và lịch sử bài viết.
- [x] **5 Nâng Cấp Lớn: Widget, Nghe Rảnh Tay, Sổ Tay Lỗi Sai (Room v11), Đọc/Shadowing 8 Cấp Độ & Sao Lưu Offline (Phiên 038)**:
  - **Sổ tay lỗi sai (`feature/mistakes`, Room v11)**: bảng `mistake_items`, `MistakeDao`, `MIGRATION_10_11`, `MistakeRepository` + tự động ghi nhận lỗi từ Flashcard (gõ sai / `AGAIN`), Ngữ pháp (cả 3 dạng), Nghe hiểu & Chính tả (`< 75%`), Shadowing (top 2 từ vấp); tự xóa lỗi sau **2 lần đúng liên tiếp** (+10 XP).
  - **Home Screen Widget (`widget/`)**: `EnziiWordWidgetProvider` hỗ trợ Light/Dark Mode, hiển thị từ vựng + IPA + nghĩa + Streak + chú Dúi đổi biểu cảm theo tiến độ hôm nay, nút **"Ôn ngay"** và đổi từ trực tiếp trên màn hình chính.
  - **Nghe rảnh tay (`feature/audio/`)**: `HandsFreeAudioService` (`mediaPlayback` foreground service) + `TtsManager.speakWithLocale` (EN/VI tự bỏ qua an toàn khi thiếu gói giọng VI), điều khiển `Prev/Play-Pause/Next/Stop` trên thanh thông báo, tốc độ/khoảng nghỉ/hẹn giờ ngủ và 4 nguồn phát.
  - **Đọc song ngữ & Shadowing đồng bộ lưới 8 cấp độ**: `reading_articles.json` (**16 bài**, 2 bài/cấp độ) + hộp thoại tạo bài đọc tự dán (ML Kit offline) / tạo bằng AI Gemini (`GeminiReadingGeneratorService`); `shadowing_packs.json` (**24 câu**, 3 câu/cấp độ) + `PronunciationScorer.detectEndingSoundIssues` (`EndingSoundCoachSection` nhắc bật âm cuối `-s/-es/-ed/-t/-d/-k/-p`).
  - **Sao lưu & Khôi phục Offline (`core/backup/EnziiBackupManager`)**: xuất/nhập file `.json` qua SAF (`CreateDocument`/`OpenDocument`) trong Cài đặt, khôi phục trong transaction Room và tuyệt đối không xuất Gemini API Key.
- [x] **Mở khóa Thẻ Flashcard — Gõ Từ Tùy Chọn (Phiên 039)**: Chỉnh `SrsViewModel`, `FlashcardScreen` và `FlashcardComponents` để ô gõ từ tiếng Anh / dịch tiếng Việt chỉ là phần luyện thêm tùy chọn; nút **Mở thẻ** (và chạm trực tiếp lên thẻ / nhấn Done) luôn mở khóa ngay kể cả khi để trống, gõ đúng hay gõ sai, không còn biểu tượng khóa hay phát âm báo sai khi bỏ trống.
- [x] **Chạy Đêm `N1`–`N5` theo `NIGHT_QUEUE.md` (Phiên 040)**: Mở rộng `listening_lessons.json` (`24` bài, sửa trùng ID `list_exam_toeic_catering`), `writing_prompts.json` (`24` đề), `reading_articles.json` (`24` bài), `shadowing_packs.json` (`40` câu luyện âm cuối); thay màu hardcode ở `LearningSummaryScreen`, `SessionRecapComponents`, `FocusLockScreen` và `FlashcardComponents` sang token Dark/Light Mode; thêm `NightAuditCoreFlowsTest` (**111/111** tests pass); bổ sung `ON_STOP`/`onCleared()` dừng TTS ở `ReadingScreen`/`ReadingViewModel`/`SrsViewModel` và `key` ổn định cho `GrammarComponents`.

### Bước Tiếp Theo Cần Làm Khi Mở Lại Dự Án (Thứ tự Ưu tiên)
1. **Xem [NIGHT_REPORT.md](../NIGHT_REPORT.md) và test nhanh bản Debug local phiên `040`**: kiểm tra số lượng bài/đề mới (Nghe/Viết/Đọc 3/cấp độ, Shadowing 5/cấp độ), giao diện Dark Mode ở Flashcard / Tổng kết / Focus Lock và tự tắt TTS ở Đọc song ngữ trước khi xác nhận commit/push & tạo Release mới.
2. **Tinh chỉnh từ khóa minh họa (`imageQuery`) cho nhóm trừu tượng `C1`/`C2`** dựa trên trải nghiệm thực tế (nếu có).

---

## 4. Quy ước Code & Lưu ý Kỹ thuật Quan trọng

1. **Đường dẫn Windows có dấu tiếng Việt (`c:\O_D\app học tiếng anh`)**:
   - `gradle.properties` bắt buộc giữ `android.overridePathCheck=true` và các cờ TLS/IPv4: `-Djdk.tls.client.protocols=TLSv1.2 -Dhttps.protocols=TLSv1.2 -Djava.net.preferIPv4Stack=true`.
   - `gradlew.bat` dùng đường dẫn tương đối `gradle\wrapper\gradle-wrapper.jar` khi chạy tại thư mục gốc để tránh lỗi `ClassNotFoundException` do CP437/CP1252.
   - Root `build.gradle.kts` tự động chuyển `layout.buildDirectory` sang `%TEMP%\EnziiDictBuild\<project>` khi đường dẫn gốc chứa ký tự non-ASCII (nhằm tránh lỗi `@argfile` CP1252 của JVM test worker). Khi build từ đường dẫn hiện tại, APK nằm tại:  
     `C:\Users\ADMIN\AppData\Local\Temp\EnziiDictBuild\app\outputs\apk\debug\app-debug.apk`.
2. **Tương thích Android SDK 34**:
   - Giữ `compileSdk = 34`, `targetSdk = 34`, `core-ktx = 1.13.1`, `activity-compose = 1.9.3` (tránh nâng bản yêu cầu `compileSdk = 35` trừ khi cài thêm `platforms;android-35`).
3. **Đồng bộ Room Schema & Pre-packaged `dictionary.db`**:
   - Không đặt `@ColumnInfo(defaultValue = ...)` và không đặt SQL `DEFAULT` trong `build_dictionary_db.py` để tránh lỗi mismatch khi Room validate `createFromAsset("dictionary.db")`.
   - Mọi thay đổi schema bảng trong `EnziiDatabase` phải cập nhật đồng thời `scripts/build_dictionary_db.py`, chạy lại script và xác minh khớp với `app/schemas/.../1.json`.
   - Với FTS4 trên SQLite Android: luôn giữ tầng 3 `searchByMeaning` (`LIKE`) cho tra ngược tiếng Việt có dấu mở rộng (`ế`, `ộ`, `ư`, `đ`, ...).
4. **An toàn Vòng đời Phần cứng (Audio / Mic / WebSocket)**:
   - Mọi màn hình dùng micro/loa/WebSocket (`SpeakingScreen`, `ShadowingScreen`) phải có `DisposableEffect(lifecycleOwner)` giải phóng tài nguyên ở `ON_STOP` & `onDispose`, kết hợp dọn dẹp trong `ViewModel.onCleared()`.
5. **Offline-First & Xử lý lỗi BYOK**:
   - Mọi tính năng gọi Gemini API phải đọc key từ `SecureApiKeyStore` (không lưu plain text ở DataStore) và luôn có đường lui (fallback) rõ ràng khi chưa có API key hoặc mất mạng.
