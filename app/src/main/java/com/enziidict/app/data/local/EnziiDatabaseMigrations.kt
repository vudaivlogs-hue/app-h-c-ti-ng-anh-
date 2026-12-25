package com.enziidict.app.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object EnziiDatabaseMigrations {

    /**
     * Schema v1 -> v2:
     * - Introduces `word_folders` table with preset folders ("Mặc định", "Oxford 3000", "Từ lưu từ hội thoại")
     *   plus any custom `folder_name` already used by existing rows in `saved_words`.
     * - Rebuilds `saved_words` to add `folder_id` with FK -> `word_folders(id)` while preserving
     *   all existing SM-2 progress, timestamps, and folder assignments.
     */
    val MIGRATION_1_2: Migration = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            val now = System.currentTimeMillis()

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `word_folders` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `name` TEXT NOT NULL,
                    `icon_name` TEXT NOT NULL,
                    `color_hex` TEXT NOT NULL,
                    `created_at` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE UNIQUE INDEX IF NOT EXISTS `idx_word_folders_name_unique`
                ON `word_folders` (`name`)
                """.trimIndent()
            )

            // Seed preset folders
            db.execSQL(
                "INSERT OR IGNORE INTO `word_folders` (`name`, `icon_name`, `color_hex`, `created_at`) VALUES ('Mặc định', 'folder', '#1D4ED8', ?)",
                arrayOf(now)
            )
            db.execSQL(
                "INSERT OR IGNORE INTO `word_folders` (`name`, `icon_name`, `color_hex`, `created_at`) VALUES ('Oxford 3000', 'school', '#0F766E', ?)",
                arrayOf(now + 1)
            )
            db.execSQL(
                "INSERT OR IGNORE INTO `word_folders` (`name`, `icon_name`, `color_hex`, `created_at`) VALUES ('Từ lưu từ hội thoại', 'chat', '#7C3AED', ?)",
                arrayOf(now + 2)
            )

            // Preserve any custom folders already referenced by v1 saved_words
            db.execSQL(
                """
                INSERT OR IGNORE INTO `word_folders` (`name`, `icon_name`, `color_hex`, `created_at`)
                SELECT DISTINCT TRIM(`folder_name`), 'label', '#EA580C', ?
                FROM `saved_words`
                WHERE `folder_name` IS NOT NULL AND TRIM(`folder_name`) != ''
                """.trimIndent(),
                arrayOf(now + 3)
            )

            // Rebuild saved_words with folder_id FK -> word_folders(id)
            db.execSQL(
                """
                CREATE TABLE `saved_words_new` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `entry_id` INTEGER NOT NULL,
                    `folder_id` INTEGER NOT NULL,
                    `folder_name` TEXT NOT NULL,
                    `ease_factor` REAL NOT NULL,
                    `interval_days` INTEGER NOT NULL,
                    `repetitions` INTEGER NOT NULL,
                    `lapses` INTEGER NOT NULL,
                    `state` TEXT NOT NULL,
                    `next_review_at` INTEGER NOT NULL,
                    `last_reviewed_at` INTEGER,
                    `created_at` INTEGER NOT NULL,
                    FOREIGN KEY(`entry_id`) REFERENCES `dictionary_entries`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`folder_id`) REFERENCES `word_folders`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )

            db.execSQL(
                """
                INSERT OR IGNORE INTO `saved_words_new` (
                    `id`, `entry_id`, `folder_id`, `folder_name`,
                    `ease_factor`, `interval_days`, `repetitions`, `lapses`,
                    `state`, `next_review_at`, `last_reviewed_at`, `created_at`
                )
                SELECT
                    sw.`id`,
                    sw.`entry_id`,
                    COALESCE(
                        (SELECT wf.`id` FROM `word_folders` wf WHERE wf.`name` = TRIM(sw.`folder_name`) LIMIT 1),
                        (SELECT wf.`id` FROM `word_folders` wf WHERE wf.`name` = 'Mặc định' LIMIT 1)
                    ),
                    COALESCE(
                        (SELECT wf.`name` FROM `word_folders` wf WHERE wf.`name` = TRIM(sw.`folder_name`) LIMIT 1),
                        'Mặc định'
                    ),
                    sw.`ease_factor`,
                    sw.`interval_days`,
                    sw.`repetitions`,
                    sw.`lapses`,
                    sw.`state`,
                    sw.`next_review_at`,
                    sw.`last_reviewed_at`,
                    sw.`created_at`
                FROM `saved_words` sw
                """.trimIndent()
            )

            db.execSQL("DROP TABLE `saved_words`")
            db.execSQL("ALTER TABLE `saved_words_new` RENAME TO `saved_words`")

            db.execSQL(
                """
                CREATE UNIQUE INDEX IF NOT EXISTS `idx_saved_words_unique_entry_folder_id`
                ON `saved_words` (`folder_id`, `entry_id`)
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE INDEX IF NOT EXISTS `idx_saved_words_due_queue`
                ON `saved_words` (`folder_id`, `next_review_at`)
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE INDEX IF NOT EXISTS `idx_saved_words_entry_id`
                ON `saved_words` (`entry_id`)
                """.trimIndent()
            )
        }
    }

    /**
     * Schema v2 -> v3:
     * - Adds `daily_study_logs` and `user_streak_state` tables for Duolingo-style
     *   XP, daily quests, Streak Freeze, and weekly/monthly learning summaries.
     */
    val MIGRATION_2_3: Migration = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `daily_study_logs` (
                    `date_yyyy_mm_dd` TEXT NOT NULL,
                    `words_reviewed` INTEGER NOT NULL,
                    `words_learned` INTEGER NOT NULL,
                    `speaking_minutes` INTEGER NOT NULL,
                    `shadowing_count` INTEGER NOT NULL,
                    `xp_earned` INTEGER NOT NULL,
                    `goal_completed` INTEGER NOT NULL,
                    PRIMARY KEY(`date_yyyy_mm_dd`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `user_streak_state` (
                    `id` INTEGER NOT NULL,
                    `current_streak` INTEGER NOT NULL,
                    `longest_streak` INTEGER NOT NULL,
                    `freeze_count` INTEGER NOT NULL,
                    `last_active_date` TEXT,
                    `daily_xp_goal` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                INSERT OR IGNORE INTO `user_streak_state` (
                    `id`, `current_streak`, `longest_streak`, `freeze_count`, `last_active_date`, `daily_xp_goal`
                ) VALUES (1, 0, 0, 1, NULL, 50)
                """.trimIndent()
            )
        }
    }

    /**
     * Schema v3 -> v4:
     * - Adds `focus_lock_config` and `locked_apps` tables for Focus App Lock
     *   (daily learning goals & limited daily emergency unlocks).
     */
    val MIGRATION_3_4: Migration = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `focus_lock_config` (
                    `id` INTEGER NOT NULL,
                    `is_enabled` INTEGER NOT NULL,
                    `required_study_minutes` INTEGER NOT NULL,
                    `required_knowledge_count` INTEGER NOT NULL,
                    `require_both` INTEGER NOT NULL,
                    `emergency_unlock_duration_minutes` INTEGER NOT NULL,
                    `max_emergency_unlocks_per_day` INTEGER NOT NULL,
                    `emergency_unlocked_until_millis` INTEGER NOT NULL,
                    `emergency_used_count_today` INTEGER NOT NULL,
                    `emergency_usage_date` TEXT NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `locked_apps` (
                    `package_name` TEXT NOT NULL,
                    `app_label` TEXT NOT NULL,
                    `added_at` INTEGER NOT NULL,
                    PRIMARY KEY(`package_name`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                INSERT OR IGNORE INTO `focus_lock_config` (
                    `id`, `is_enabled`, `required_study_minutes`, `required_knowledge_count`,
                    `require_both`, `emergency_unlock_duration_minutes`, `max_emergency_unlocks_per_day`,
                    `emergency_unlocked_until_millis`, `emergency_used_count_today`, `emergency_usage_date`
                ) VALUES (1, 0, 20, 10, 0, 5, 2, 0, 0, '')
                """.trimIndent()
            )
        }
    }

    /**
     * Schema v4 -> v5:
     * - Extends `word_folders` with `is_built_in`, `cefr_level`, and `topic_key`
     *   to support pre-packaged CEFR A1-B1 vocabulary topic packs alongside personal folders.
     */
    val MIGRATION_4_5: Migration = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `word_folders` ADD COLUMN `is_built_in` INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE `word_folders` ADD COLUMN `cefr_level` TEXT")
            db.execSQL("ALTER TABLE `word_folders` ADD COLUMN `topic_key` TEXT")
            db.execSQL(
                """
                CREATE UNIQUE INDEX IF NOT EXISTS `idx_word_folders_topic_key`
                ON `word_folders` (`topic_key`)
                """.trimIndent()
            )
        }
    }

    /**
     * Schema v5 -> v6:
     * - Adds `achievements` and `focus_discipline_days` tables for persistent
     *   badge/milestone tracking and Focus discipline streak days.
     */
    val MIGRATION_5_6: Migration = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `achievements` (
                    `achievement_id` TEXT NOT NULL,
                    `unlocked_at` INTEGER NOT NULL,
                    `unlocked_date` TEXT NOT NULL,
                    `seen_by_user` INTEGER NOT NULL,
                    PRIMARY KEY(`achievement_id`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `focus_discipline_days` (
                    `date_yyyy_mm_dd` TEXT NOT NULL,
                    `unlocked_at` INTEGER NOT NULL,
                    PRIMARY KEY(`date_yyyy_mm_dd`)
                )
                """.trimIndent()
            )
        }
    }

    /**
     * Schema v6 -> v7:
     * - Adds `exam_attempts` table + indexes for Exam Hub & Mock Tests history/scores.
     */
    val MIGRATION_6_7: Migration = object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `exam_attempts` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `exam_key` TEXT NOT NULL,
                    `exam_type` TEXT NOT NULL,
                    `skill` TEXT NOT NULL,
                    `test_number` INTEGER NOT NULL,
                    `title` TEXT NOT NULL,
                    `correct_count` INTEGER NOT NULL,
                    `total_questions` INTEGER NOT NULL,
                    `score_percent` INTEGER NOT NULL,
                    `band_or_score_label` TEXT NOT NULL,
                    `duration_spent_sec` INTEGER NOT NULL,
                    `ai_feedback_summary` TEXT,
                    `completed_at` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE INDEX IF NOT EXISTS `idx_exam_attempts_lookup`
                ON `exam_attempts` (`exam_type`, `skill`, `test_number`, `completed_at`)
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE INDEX IF NOT EXISTS `idx_exam_attempts_key`
                ON `exam_attempts` (`exam_key`, `completed_at`)
                """.trimIndent()
            )
        }
    }

    /**
     * Schema v7 -> v8:
     * - Adds `listening_progress` and `grammar_progress` tables for dedicated
     *   Listening (Comprehension & Dictation) and Grammar progress tracking.
     */
    val MIGRATION_7_8: Migration = object : Migration(7, 8) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `listening_progress` (
                    `lesson_id` TEXT NOT NULL,
                    `comprehension_best_score` INTEGER NOT NULL,
                    `dictation_best_score` INTEGER NOT NULL,
                    `completed_comprehension` INTEGER NOT NULL,
                    `completed_dictation` INTEGER NOT NULL,
                    `updated_at` INTEGER NOT NULL,
                    PRIMARY KEY(`lesson_id`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `grammar_progress` (
                    `topic_id` TEXT NOT NULL,
                    `correct_count` INTEGER NOT NULL,
                    `total_exercises` INTEGER NOT NULL,
                    `best_score_percent` INTEGER NOT NULL,
                    `is_completed` INTEGER NOT NULL,
                    `updated_at` INTEGER NOT NULL,
                    PRIMARY KEY(`topic_id`)
                )
                """.trimIndent()
            )
        }
    }

    /**
     * Schema v8 -> v9:
     * - Adds `lookup_history` and `translation_history` tables for recent dictionary lookups
     *   and translation/AI analysis history.
     */
    val MIGRATION_8_9: Migration = object : Migration(8, 9) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `lookup_history` (
                    `word_normalized` TEXT NOT NULL,
                    `word` TEXT NOT NULL,
                    `entry_id` INTEGER,
                    `ipa` TEXT NOT NULL,
                    `meaning_preview` TEXT NOT NULL,
                    `looked_up_at` INTEGER NOT NULL,
                    PRIMARY KEY(`word_normalized`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE INDEX IF NOT EXISTS `idx_lookup_history_time`
                ON `lookup_history` (`looked_up_at`)
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `translation_history` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `source_text` TEXT NOT NULL,
                    `translated_text` TEXT NOT NULL,
                    `en_to_vi` INTEGER NOT NULL,
                    `is_ai_analysis` INTEGER NOT NULL,
                    `created_at` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE INDEX IF NOT EXISTS `idx_translation_history_time`
                ON `translation_history` (`created_at`)
                """.trimIndent()
            )
        }
    }

    /**
     * Schema v9 -> v10:
     * - Adds `writing_submissions` table for standalone Writing practice drafts & feedback.
     */
    val MIGRATION_9_10: Migration = object : Migration(9, 10) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `writing_submissions` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `prompt_id` TEXT NOT NULL,
                    `level_code` TEXT NOT NULL,
                    `prompt_title_vi` TEXT NOT NULL,
                    `user_text` TEXT NOT NULL,
                    `word_count` INTEGER NOT NULL,
                    `score_percent` INTEGER NOT NULL,
                    `band_label` TEXT NOT NULL,
                    `ai_feedback_json` TEXT,
                    `updated_at` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE INDEX IF NOT EXISTS `idx_writing_submissions_prompt`
                ON `writing_submissions` (`prompt_id`, `updated_at`)
                """.trimIndent()
            )
        }
    }

    /**
     * Schema v10 -> v11:
     * - Adds `mistake_items` table for Smart Mistake Notebook cross-skill review.
     */
    val MIGRATION_10_11: Migration = object : Migration(10, 11) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `mistake_items` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `mistake_key` TEXT NOT NULL,
                    `source_skill` TEXT NOT NULL,
                    `prompt_text` TEXT NOT NULL,
                    `expected_answer` TEXT NOT NULL,
                    `user_answer` TEXT NOT NULL,
                    `explanation_vi` TEXT NOT NULL,
                    `wrong_count` INTEGER NOT NULL,
                    `consecutive_correct` INTEGER NOT NULL,
                    `is_resolved` INTEGER NOT NULL,
                    `updated_at` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE UNIQUE INDEX IF NOT EXISTS `idx_mistake_items_key`
                ON `mistake_items` (`mistake_key`)
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE INDEX IF NOT EXISTS `idx_mistake_items_status`
                ON `mistake_items` (`is_resolved`, `updated_at`)
                """.trimIndent()
            )
        }
    }
}
