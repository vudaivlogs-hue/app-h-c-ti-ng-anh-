package com.enziidict.app.feature.exam

import com.enziidict.app.core.model.ExamCatalogItem
import com.enziidict.app.core.model.ExamLaunchConfig
import com.enziidict.app.core.model.ExamMcqQuestion
import com.enziidict.app.core.model.ExamMode
import com.enziidict.app.core.model.ExamPaper
import com.enziidict.app.core.model.ExamSection
import com.enziidict.app.core.model.ExamSkill
import com.enziidict.app.core.model.ExamStandards
import com.enziidict.app.core.model.ExamTrack

object ExamBankGenerator {

    const val TESTS_PER_SKILL = 50

    private data class TopicBlueprint(
        val themeVi: String,
        val themeEn: String,
        val focusNoun: String,
        val keyStrategy: String,
        val primaryBenefit: String,
        val challengeNote: String,
        val expertName: String,
        val locationOrContext: String
    )

    private val TOPICS_BANK: List<TopicBlueprint> = listOf(
        TopicBlueprint("Đô thị xanh & Giao thông thông minh", "Smart Green Cities", "urban transit planning", "integrating electric micro-mobility with pedestrian zones", "lower carbon emissions by nearly 28%", "initial infrastructure funding from municipal budgets", "Dr. Maya Lin", "a metropolitan planning forum"),
        TopicBlueprint("Làm việc từ xa & Năng suất số", "Remote Collaboration", "asynchronous workflows", "replacing unnecessary status meetings with written briefs", "preserve deep-focus hours across time zones", "isolating junior team members without structured mentorship", "Daniel Carter", "an international tech summit"),
        TopicBlueprint("Kinh tế tuần hoàn & Tái chế", "Circular Economy", "material recovery systems", "redesigning packaging for modular reuse rather than single disposal", "reduce industrial landfill waste significantly", "higher upfront sorting costs at regional facilities", "Prof. Elena Rossi", "a sustainability panel"),
        TopicBlueprint("Ngôn ngữ & Tư duy phản biện", "Language & Cognition", "bilingual switching", "evaluating evidence before accepting headline claims", "strengthen executive attention and cultural empathy", "overcoming confirmation bias in rapid news feeds", "Dr. Thomas Ward", "a university linguistics lecture"),
        TopicBlueprint("Du lịch bền vững & Bảo tồn", "Sustainable Tourism", "eco-certified lodging", "capping daily visitor numbers in fragile coastal parks", "protect coral ecosystems while supporting local guides", "balancing seasonal income for small hospitality owners", "Linh Nguyen", "a heritage conservation workshop"),
        TopicBlueprint("Chuỗi cung ứng & Hậu cần hiện đại", "Supply Chain Resilience", "inventory forecasting", "diversifying regional suppliers instead of relying on one hub", "prevent sudden stockouts during port delays", "coordinating real-time customs data across borders", "Marcus Evans", "a logistics operations briefing"),
        TopicBlueprint("Trí tuệ nhân tạo trong Y tế", "AI in Healthcare", "diagnostic triage tools", "cross-checking scan patterns alongside experienced physicians", "cut waiting times for early screening", "ensuring strict patient privacy and audit transparency", "Dr. Hannah Kim", "a clinical innovation conference"),
        TopicBlueprint("Thói quen đọc sâu thời đại số", "Deep Reading Habits", "distraction-free reading", "setting aside twenty uninterrupted minutes with printed or offline texts", "improve long-term retention and analytical vocabulary", "constant notification interruptions on mobile devices", "Oliver Grant", "a literacy research seminar"),
        TopicBlueprint("Khởi nghiệp công nghệ sạch", "CleanTech Startups", "battery storage efficiency", "pairing rooftop solar grids with neighborhood micro-storage", "stabilize electricity prices during peak evening demand", "securing grid-connection permits from utility regulators", "Sophia Chen", "a venture showcase"),
        TopicBlueprint("Tâm lý học hành vi người tiêu dùng", "Behavioral Economics", "transparent pricing cues", "displaying total lifetime operating costs upfront", "help households make calmer financial choices", "complex subscription tiers that obscure renewal fees", "Prof. David Brooks", "a consumer policy roundtable"),
        TopicBlueprint("Kiến trúc tiết kiệm năng lượng", "Passive Architecture", "natural cross-ventilation", "orienting windows and shading louvers to block midday heat", "cut air-conditioning demand by more than a third", "retrofitting older concrete buildings in dense districts", "Ar. Kenji Sato", "an architectural design review"),
        TopicBlueprint("Nông nghiệp chính xác", "Precision Agriculture", "soil moisture telemetry", "delivering drip irrigation only where sensors detect dryness", "conserve freshwater reserves during dry seasons", "training smallholder farmers to calibrate field sensors", "Maria Silva", "an agritech field report"),
        TopicBlueprint("Quản trị dự án linh hoạt", "Agile Delivery", "sprint retrospectives", "breaking complex product launches into testable two-week milestones", "catch usability bottlenecks before full release", "scope creep when stakeholder requests change mid-sprint", "Rachel Adams", "a product leadership podcast"),
        TopicBlueprint("Âm nhạc & Khả năng tập trung", "Music & Focus", "instrumental ambient tempo", "choosing steady non-lyrical tracks while studying vocabulary", "reduce background auditory distractions in open spaces", "high-tempo lyrics competing with verbal working memory", "Liam O'Connor", "a cognitive acoustics briefing"),
        TopicBlueprint("Thương mại điện tử xuyên biên giới", "Cross-Border Commerce", "localized checkout support", "offering transparent duties calculation and local return hubs", "boost repeat trust among overseas buyers", "unexpected currency fluctuations and shipping customs", "Minh Tran", "an export trade webinar"),
        TopicBlueprint("Bảo mật thông tin cá nhân", "Digital Privacy", "zero-trust authentication", "storing sensitive credentials in hardware-backed encrypted vaults", "block unauthorized account takeovers", "users reusing predictable passwords across multiple apps", "Nadia Patel", "a cybersecurity briefing"),
        TopicBlueprint("Giáo dục khai phóng & Kỹ năng mềm", "Future Skills Education", "project-based mentoring", "combining technical labs with persuasive presentation coaching", "prepare graduates for multidisciplinary workplaces", "standardized testing that rewards rote memorization", "Dr. Robert Cole", "an academic curriculum board"),
        TopicBlueprint("Văn hóa cà phê & Không gian làm việc", "Third-Place Cafes", "acoustic zoning", "separating quiet study tables from social espresso counters", "allow remote workers and friends to share one venue comfortably", "limited power outlets during peak afternoon hours", "Claire Dubois", "a hospitality design feature"),
        TopicBlueprint("Năng lượng gió ngoài khơi", "Offshore Wind Power", "floating turbine anchors", "installing deep-water turbines where coastal winds stay steady", "generate clean baseload power near coastal cities", "corrosion maintenance in harsh marine weather", "Henrik Lind", "a renewable engineering digest"),
        TopicBlueprint("Phát triển nghề nghiệp bền vững", "Career Longevity", "deliberate skill stacking", "pairing domain expertise with clear communication and data fluency", "unlock cross-functional leadership roles", "burnout from neglecting recovery and personal boundaries", "Grace Miller", "an executive coaching session"),
        TopicBlueprint("Khoa học giấc ngủ & Trí nhớ", "Sleep & Memory Consolidation", "consistent sleep schedules", "avoiding bright blue-light screens forty minutes before bedtime", "consolidate newly reviewed vocabulary during deep sleep", "irregular shift schedules that fragment REM cycles", "Dr. Samuel Lee", "a neuroscience wellness talk"),
        TopicBlueprint("Bảo tàng số & Di sản văn hóa", "Digital Heritage", "high-resolution 3D archiving", "creating interactive virtual tours for fragile historical artifacts", "let global students inspect rare pieces safely", "preserving authentic color accuracy under museum lighting", "Elena Novak", "a cultural curation symposium"),
        TopicBlueprint("Tài chính cá nhân cho người trẻ", "Personal Budgeting", "automated savings allocation", "routing fixed percentages into emergency reserves before discretionary spending", "build calm resilience against unexpected expenses", "impulse purchases triggered by flash-sale alerts", "Kevin Park", "a financial literacy clinic"),
        TopicBlueprint("Vận tải đường sắt cao tốc", "High-Speed Rail", "intercity rail corridors", "connecting regional airports directly with downtown rail terminals", "replace short-haul domestic flights with lower emissions", "land acquisition delays across mountainous terrain", "Jean Moreau", "a transport infrastructure brief"),
        TopicBlueprint("Đổi mới bao bì thực phẩm", "Smart Food Packaging", "biodegradable cellulose films", "using plant-based moisture barriers that compost within weeks", "keep fresh produce crisp without microplastic residue", "higher unit costs compared with conventional polyethylene", "Priya Nair", "a food technology journal")
    )

    fun buildCatalog(track: ExamTrack, skill: ExamSkill): List<ExamCatalogItem> {
        val spec = ExamStandards.specFor(track, skill)
        return (1..TESTS_PER_SKILL).map { num ->
            val blueprint = topicFor(num, skill)
            val testLabel = "Test ${num.toString().padStart(2, '0')}"
            ExamCatalogItem(
                examKey = buildExamKey(track, skill, num),
                track = track,
                skill = skill,
                testNumber = num,
                title = testLabel,
                topicTitleVi = blueprint.themeVi,
                descriptionVi = "${blueprint.themeVi}: Luyện trọng tâm ${blueprint.themeEn}, chuẩn cấu trúc ${track.labelVi} ${skill.labelVi} (${spec.structureSummaryVi}).",
                spec = spec
            )
        }
    }

    fun buildSingleTestLaunch(item: ExamCatalogItem): ExamLaunchConfig {
        return ExamLaunchConfig(
            mode = ExamMode.SINGLE_TEST,
            track = item.track,
            skills = listOf(item.skill),
            testNumber = item.testNumber,
            title = "${item.track.labelVi} ${item.skill.labelVi} • ${item.title}",
            examKey = item.examKey,
            durationMinutes = item.spec.durationMinutes,
            officialQuestionsLabel = item.spec.structureSummaryVi,
            descriptionVi = item.descriptionVi,
            instructionsVi = item.spec.instructionsVi
        )
    }

    fun buildMiniTestLaunch(
        track: ExamTrack,
        skill: ExamSkill,
        randomSeedTestNumber: Int = (1..TESTS_PER_SKILL).random()
    ): ExamLaunchConfig {
        val blueprint = topicFor(randomSeedTestNumber, skill)
        val miniMinutes = when (skill) {
            ExamSkill.READING, ExamSkill.LISTENING -> 10
            ExamSkill.WRITING -> 12
            ExamSkill.SPEAKING -> 6
        }
        val miniLabel = when (skill) {
            ExamSkill.READING -> "1 bài đọc · 4 câu · $miniMinutes phút"
            ExamSkill.LISTENING -> "1 đoạn nghe · 4 câu · $miniMinutes phút"
            ExamSkill.WRITING -> "1 đề viết nhanh · $miniMinutes phút"
            ExamSkill.SPEAKING -> "2 phần nói nhanh · $miniMinutes phút"
        }
        return ExamLaunchConfig(
            mode = ExamMode.MINI_TEST,
            track = track,
            skills = listOf(skill),
            testNumber = randomSeedTestNumber,
            title = "Mini Test ${track.labelVi} ${skill.labelVi} (#${randomSeedTestNumber.toString().padStart(2, '0')})",
            examKey = "MINI_${track.code}_${skill.code}_$randomSeedTestNumber",
            durationMinutes = miniMinutes,
            officialQuestionsLabel = miniLabel,
            descriptionVi = "Đề ngẫu nhiên chủ đề \"${blueprint.themeVi}\" giúp luyện phản xạ nhanh chuẩn ${track.labelVi}.",
            instructionsVi = listOf(
                "Mini Test rút gọn giúp ôn luyện nhanh nhưng vẫn giữ đúng phong cách câu hỏi ${track.labelVi}.",
                "Kết quả Mini Test vẫn được chấm điểm và lưu lịch sử trong phòng thi."
            )
        )
    }

    fun buildFullTestLaunch(
        track: ExamTrack,
        selectedSkills: List<ExamSkill>,
        testNumber: Int = 1
    ): ExamLaunchConfig {
        val orderedSkills = ExamSkill.entries.filter { it in selectedSkills }
            .ifEmpty { ExamSkill.entries.toList() }
        val specs = orderedSkills.map { it to ExamStandards.specFor(track, it) }
        val totalMinutes = specs.sumOf { it.second.durationMinutes }
        val totalQuestions = specs.sumOf { it.second.officialQuestionsCount }
        val isAllFour = orderedSkills.size == ExamSkill.entries.size
        val testTag = "Test ${testNumber.toString().padStart(2, '0')}"
        val skillNames = if (isAllFour) {
            "Đủ 4 kỹ năng"
        } else {
            orderedSkills.joinToString(" · ") { it.labelVi }
        }
        return ExamLaunchConfig(
            mode = ExamMode.FULL_TEST,
            track = track,
            skills = orderedSkills,
            testNumber = testNumber,
            title = "Full Test ${track.labelVi} • $testTag ($skillNames)",
            examKey = "FULL_${track.code}_${orderedSkills.joinToString("_") { it.code }}_$testNumber",
            durationMinutes = totalMinutes,
            officialQuestionsLabel = "${orderedSkills.size} kỹ năng · $totalQuestions câu/phần · $totalMinutes phút",
            descriptionVi = "Mô phỏng phòng thi hoàn chỉnh $skillNames theo cấu trúc chuẩn quốc tế ${track.labelVi}.",
            instructionsVi = listOf(
                "Bạn có tổng cộng $totalMinutes phút cho ${orderedSkills.size} kỹ năng: ${orderedSkills.joinToString(", ") { it.labelVi }}.",
                "Có thể chuyển qua lại giữa các tab kỹ năng trong lúc làm bài trước khi bấm Nộp bài.",
                "Khi hết giờ, bài làm sẽ được tự động chấm và tổng kết Band/Điểm."
            )
        )
    }

    fun buildExamPaper(config: ExamLaunchConfig): ExamPaper {
        val isMini = config.mode == ExamMode.MINI_TEST
        val sections = config.skills.flatMap { skill ->
            buildSectionsForSkill(
                track = config.track,
                skill = skill,
                testNumber = config.testNumber,
                isMini = isMini
            )
        }
        return ExamPaper(config = config, sections = sections)
    }

    fun buildExamKey(track: ExamTrack, skill: ExamSkill, testNumber: Int): String {
        return "${track.code}_${skill.code}_${testNumber.toString().padStart(2, '0')}"
    }

    private fun topicFor(testNumber: Int, skill: ExamSkill): TopicBlueprint {
        val idx = ((testNumber - 1) + skill.ordinal * 7) % TOPICS_BANK.size
        return TOPICS_BANK[idx]
    }

    private fun buildSectionsForSkill(
        track: ExamTrack,
        skill: ExamSkill,
        testNumber: Int,
        isMini: Boolean
    ): List<ExamSection> {
        val primaryTopic = topicFor(testNumber, skill)
        val secondaryTopic = topicFor(testNumber + 11, skill)

        return when (skill) {
            ExamSkill.READING -> {
                val part1 = buildReadingSection(
                    id = "reading_p1_$testNumber",
                    partTitle = "Reading Part 1 • ${primaryTopic.themeVi}",
                    track = track,
                    topic = primaryTopic,
                    testNumber = testNumber,
                    questionOffset = 0
                )
                if (isMini) {
                    listOf(part1)
                } else {
                    val part2 = buildReadingSection(
                        id = "reading_p2_$testNumber",
                        partTitle = "Reading Part 2 • ${secondaryTopic.themeVi}",
                        track = track,
                        topic = secondaryTopic,
                        testNumber = testNumber + 25,
                        questionOffset = 4
                    )
                    listOf(part1, part2)
                }
            }

            ExamSkill.LISTENING -> {
                val part1 = buildListeningSection(
                    id = "listening_p1_$testNumber",
                    partTitle = "Listening Part 1 • ${primaryTopic.themeVi}",
                    track = track,
                    topic = primaryTopic,
                    testNumber = testNumber
                )
                if (isMini) {
                    listOf(part1)
                } else {
                    val part2 = buildListeningSection(
                        id = "listening_p2_$testNumber",
                        partTitle = "Listening Part 2 • ${secondaryTopic.themeVi}",
                        track = track,
                        topic = secondaryTopic,
                        testNumber = testNumber + 25
                    )
                    listOf(part1, part2)
                }
            }

            ExamSkill.WRITING -> {
                val task1Words = when (track) {
                    ExamTrack.A1_B1 -> 55
                    ExamTrack.TOEIC -> 90
                    else -> 150
                }
                val task1 = ExamSection(
                    id = "writing_t1_$testNumber",
                    skill = ExamSkill.WRITING,
                    titleVi = if (track == ExamTrack.IELTS) {
                        "Writing Task 1 • ${primaryTopic.themeVi}"
                    } else {
                        "Writing Part 1 • ${primaryTopic.themeVi}"
                    },
                    passageOrScriptEn = buildWritingPrompt(
                        track = track,
                        topic = primaryTopic,
                        isTaskTwo = false,
                        testNumber = testNumber
                    ),
                    writingMinWords = if (isMini) 60 else task1Words,
                    writingHintVi = "Gợi ý cấu trúc: Mở đoạn nêu khái quát xu hướng/mục đích chính → Thân bài nêu 2 chi tiết đối chiếu nổi bật (${primaryTopic.keyStrategy}) → Kết luận súc tích."
                )
                if (isMini) {
                    listOf(task1)
                } else {
                    val task2Words = when (track) {
                        ExamTrack.A1_B1 -> 100
                        ExamTrack.TOEIC -> 150
                        else -> 250
                    }
                    val task2 = ExamSection(
                        id = "writing_t2_$testNumber",
                        skill = ExamSkill.WRITING,
                        titleVi = if (track == ExamTrack.IELTS) {
                            "Writing Task 2 • ${secondaryTopic.themeVi}"
                        } else {
                            "Writing Part 2 • ${secondaryTopic.themeVi}"
                        },
                        passageOrScriptEn = buildWritingPrompt(
                            track = track,
                            topic = secondaryTopic,
                            isTaskTwo = true,
                            testNumber = testNumber
                        ),
                        writingMinWords = task2Words,
                        writingHintVi = "Gợi ý lập luận: Nêu quan điểm rõ ngay Mở bài → 2 đoạn thân bài phân tích lợi ích (${secondaryTopic.primaryBenefit}) và thách thức (${secondaryTopic.challengeNote}) kèm ví dụ thực tế → Khẳng định lại kết bài."
                    )
                    listOf(task1, task2)
                }
            }

            ExamSkill.SPEAKING -> {
                val part1 = ExamSection(
                    id = "speaking_p1_$testNumber",
                    skill = ExamSkill.SPEAKING,
                    titleVi = "Speaking Part 1 • Hỏi đáp mở đầu (${primaryTopic.themeVi})",
                    passageOrScriptEn = "Examiner: Let's talk about ${primaryTopic.themeEn.lowercase()}. " +
                        "How often do you encounter ${primaryTopic.focusNoun} in your daily routine, and why do you think ${primaryTopic.keyStrategy} matters today?",
                    speakingCuePoints = listOf(
                        "Trả lời trực tiếp 2–4 câu đầy đủ chủ ngữ + vị ngữ.",
                        "Đưa ít nhất 1 ví dụ cá nhân hoặc nhận xét về ${primaryTopic.primaryBenefit}."
                    )
                )
                val part2 = ExamSection(
                    id = "speaking_p2_$testNumber",
                    skill = ExamSkill.SPEAKING,
                    titleVi = "Speaking Part 2 • Cue Card (${secondaryTopic.themeVi})",
                    passageOrScriptEn = "Describe a real-world situation or initiative involving ${secondaryTopic.themeEn.lowercase()} that impressed you. " +
                        "You should explain how ${secondaryTopic.keyStrategy} worked, what challenge appeared (${secondaryTopic.challengeNote}), and why it stood out.",
                    speakingCuePoints = listOf(
                        "Bối cảnh: Nơi diễn ra và người/đơn vị thực hiện.",
                        "Điểm cốt lõi: Cách thức '${secondaryTopic.keyStrategy}' giúp '${secondaryTopic.primaryBenefit}'.",
                        "Cảm nhận & Bài học: Khó khăn thực tế và hướng cải thiện."
                    )
                )
                if (isMini) listOf(part1, part2) else {
                    val part3 = ExamSection(
                        id = "speaking_p3_$testNumber",
                        skill = ExamSkill.SPEAKING,
                        titleVi = "Speaking Part 3 • Thảo luận mở rộng",
                        passageOrScriptEn = "Examiner: In the next decade, should governments or private companies take primary responsibility for addressing ${secondaryTopic.challengeNote}? Support your argument clearly.",
                        speakingCuePoints = listOf(
                            "So sánh vai trò của Nhà nước (chính sách) vs Doanh nghiệp (công nghệ/vốn).",
                            "Dùng từ nối nâng cao: While, Consequently, In the long run."
                        )
                    )
                    listOf(part1, part2, part3)
                }
            }
        }
    }

    private fun buildReadingSection(
        id: String,
        partTitle: String,
        track: ExamTrack,
        topic: TopicBlueprint,
        testNumber: Int,
        questionOffset: Int
    ): ExamSection {
        val tonePrefix = when (track) {
            ExamTrack.IELTS -> "In a recent ${topic.locationOrContext}, researchers led by ${topic.expertName} examined how ${topic.themeEn.lowercase()} is reshaping regional priorities."
            ExamTrack.TOEIC -> "Internal Memorandum (#${100 + testNumber}) — During ${topic.locationOrContext}, project director ${topic.expertName} outlined our quarterly update on ${topic.themeEn.lowercase()}."
            ExamTrack.B2_C2 -> "Across contemporary policy circles, ${topic.expertName} argued at ${topic.locationOrContext} that ${topic.themeEn.lowercase()} demands deeper institutional reform."
            ExamTrack.A1_B1 -> "At ${topic.locationOrContext}, ${topic.expertName} shared practical ideas about ${topic.themeEn.lowercase()} for everyday learners."
        }
        val passage = buildString {
            appendLine(tonePrefix)
            appendLine()
            appendLine(
                "Central to the findings is ${topic.focusNoun}: organizations have started ${topic.keyStrategy} instead of continuing outdated habits. " +
                    "Early pilot data across three districts confirmed that this shift helped ${topic.primaryBenefit} within twelve months."
            )
            appendLine()
            append(
                "However, ${topic.expertName} cautioned that ${topic.challengeNote} remains an obstacle for rapid scaling. " +
                    "To bridge this gap, teams are advised to run small quarterly audits before committing long-term budgets."
            )
        }

        val q1Idx = (testNumber + questionOffset) % 4
        val q2Idx = (testNumber + questionOffset + 1) % 4
        val q3Idx = (testNumber + questionOffset + 2) % 4
        val q4Idx = (testNumber + questionOffset + 3) % 4

        val questions = listOf(
            createRotatedMcq(
                id = "${id}_q1",
                promptEn = "1. What is the main focus of ${topic.expertName}'s report?",
                correctOption = "Evaluating ${topic.focusNoun} by ${topic.keyStrategy}",
                distractors = listOf(
                    "Replacing every regional program with unverified software",
                    "Eliminating annual performance audits completely",
                    "Focusing strictly on historical trends from the 1970s"
                ),
                correctSlot = q1Idx,
                explanationVi = "Đoạn văn nêu trọng tâm là ${topic.focusNoun} thông qua chiến lược ${topic.keyStrategy}."
            ),
            createRotatedMcq(
                id = "${id}_q2",
                promptEn = "2. According to the pilot data, what positive outcome was achieved?",
                correctOption = "The initiative helped ${topic.primaryBenefit}",
                distractors = listOf(
                    "Pilot sites doubled their operational paperwork",
                    "Every regional office closed down during the first month",
                    "External consultants rejected all measurable targets"
                ),
                correctSlot = q2Idx,
                explanationVi = "Đoạn 2 khẳng định dữ liệu thử nghiệm cho thấy giải pháp giúp ${topic.primaryBenefit}."
            ),
            createRotatedMcq(
                id = "${id}_q3",
                promptEn = "3. Which challenge did ${topic.expertName} warn teams about?",
                correctOption = topic.challengeNote.replaceFirstChar { it.uppercase() },
                distractors = listOf(
                    "Excessive public enthusiasm making tickets free of charge",
                    "A complete absence of digital communication tools worldwide",
                    "Mandatory holidays interrupting every Friday schedule"
                ),
                correctSlot = q3Idx,
                explanationVi = "Đoạn cuối cảnh báo rào cản lớn hiện nay là: ${topic.challengeNote}."
            ),
            createRotatedMcq(
                id = "${id}_q4",
                promptEn = "4. What is the recommended next step before locking in long-term budgets?",
                correctOption = "Conducting small quarterly audits first",
                distractors = listOf(
                    "Waiting five years without collecting feedback",
                    "Canceling all pilot programs immediately",
                    "Avoiding collaboration with local teams"
                ),
                correctSlot = q4Idx,
                explanationVi = "Câu cuối khuyên các nhóm nên thực hiện các đợt rà soát nhỏ hằng quý (small quarterly audits) trước."
            )
        )

        return ExamSection(
            id = id,
            skill = ExamSkill.READING,
            titleVi = partTitle,
            passageOrScriptEn = passage,
            questions = questions
        )
    }

    private fun buildListeningSection(
        id: String,
        partTitle: String,
        track: ExamTrack,
        topic: TopicBlueprint,
        testNumber: Int
    ): ExamSection {
        val script = buildString {
            appendLine("Host: Welcome to today's ${track.shortLabel} briefing from ${topic.locationOrContext}. We are joined by ${topic.expertName} to discuss ${topic.themeEn.lowercase()}.")
            appendLine("${topic.expertName}: Thanks for having me. Lately, we noticed that ${topic.focusNoun} improves fastest when teams focus on ${topic.keyStrategy}.")
            appendLine("Host: Did your team measure concrete results from that change?")
            appendLine("${topic.expertName}: Yes! Within two quarters, participating groups managed to ${topic.primaryBenefit}. Our main remaining challenge is ${topic.challengeNote}, so we recommend starting with a thirty-day trial.")
        }

        val questions = listOf(
            createRotatedMcq(
                id = "${id}_q1",
                promptEn = "1. Who is speaking with the host in this recording?",
                correctOption = "${topic.expertName}, discussing ${topic.themeEn.lowercase()}",
                distractors = listOf(
                    "A travel agent cancelling an international flight",
                    "A hotel receptionist announcing breakfast hours",
                    "A sports coach reviewing stadium ticket prices"
                ),
                correctSlot = (testNumber + 1) % 4,
                explanationVi = "Người dẫn chương trình giới thiệu khách mời ${topic.expertName} chia sẻ về ${topic.themeEn}."
            ),
            createRotatedMcq(
                id = "${id}_q2",
                promptEn = "2. What approach produced the clearest progress according to the speaker?",
                correctOption = topic.keyStrategy.replaceFirstChar { it.uppercase() },
                distractors = listOf(
                    "Postponing all team reviews until next year",
                    "Eliminating customer feedback surveys entirely",
                    "Working without any written schedule"
                ),
                correctSlot = (testNumber + 2) % 4,
                explanationVi = "Diễn giả nhấn mạnh tiến bộ đến từ việc ${topic.keyStrategy}."
            ),
            createRotatedMcq(
                id = "${id}_q3",
                promptEn = "3. What measurable impact happened within two quarters?",
                correctOption = "Groups managed to ${topic.primaryBenefit}",
                distractors = listOf(
                    "Electricity costs tripled across every floor",
                    "Half of the staff relocated to another continent",
                    "No changes were recorded in the trial"
                ),
                correctSlot = (testNumber + 3) % 4,
                explanationVi = "Trong hai quý, các nhóm tham gia đã đạt kết quả: ${topic.primaryBenefit}."
            ),
            createRotatedMcq(
                id = "${id}_q4",
                promptEn = "4. How does the speaker advise listeners to begin?",
                correctOption = "Start with a thirty-day trial",
                distractors = listOf(
                    "Commit the entire five-year budget on day one",
                    "Wait for outside regulations to expire",
                    "Skip testing and launch publicly tonight"
                ),
                correctSlot = testNumber % 4,
                explanationVi = "Cuối đoạn nghe, diễn giả khuyên nên bắt đầu bằng đợt thử nghiệm 30 ngày (thirty-day trial)."
            )
        )

        return ExamSection(
            id = id,
            skill = ExamSkill.LISTENING,
            titleVi = partTitle,
            passageOrScriptEn = script,
            questions = questions
        )
    }

    private fun buildWritingPrompt(
        track: ExamTrack,
        topic: TopicBlueprint,
        isTaskTwo: Boolean,
        testNumber: Int
    ): String {
        return when {
            track == ExamTrack.TOEIC && !isTaskTwo ->
                "Prompt #${testNumber} (TOEIC Business Email): Your manager ${topic.expertName} asked for a brief proposal on ${topic.themeEn.lowercase()}. Write a polite, clear email recommending '${topic.keyStrategy}', explaining how it can ${topic.primaryBenefit} despite ${topic.challengeNote}."
            track == ExamTrack.A1_B1 && !isTaskTwo ->
                "Prompt #${testNumber} (Short Message): Write a short note to a classmate or colleague explaining why ${topic.themeEn.lowercase()} is useful and give one simple example of ${topic.focusNoun} in daily life."
            !isTaskTwo ->
                "Task 1 #${testNumber} (Report Summary): A recent survey from ${topic.locationOrContext} tracked three pilot zones adopting ${topic.focusNoun}. Zone A (${topic.keyStrategy}) achieved rapid gains to ${topic.primaryBenefit}, whereas Zone C lagged due to ${topic.challengeNote}. Summarize the main trends and make clear comparisons."
            else ->
                "Task 2 #${testNumber} (Argumentative Essay): Many experts, including ${topic.expertName}, believe ${topic.keyStrategy} is essential for ${topic.themeEn.lowercase()} today. However, critics point to ${topic.challengeNote}. To what extent do the long-term benefits outweigh the difficulties? Support your view with clear reasons and examples."
        }
    }

    private fun createRotatedMcq(
        id: String,
        promptEn: String,
        correctOption: String,
        distractors: List<String>,
        correctSlot: Int,
        explanationVi: String
    ): ExamMcqQuestion {
        val slot = correctSlot.coerceIn(0, 3)
        val merged = distractors.take(3).toMutableList()
        merged.add(slot, correctOption)
        return ExamMcqQuestion(
            id = id,
            promptEn = promptEn,
            options = merged,
            correctIndex = slot,
            explanationVi = explanationVi
        )
    }
}
