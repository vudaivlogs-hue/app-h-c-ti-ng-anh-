package com.enziidict.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.enziidict.app.data.local.dao.AchievementDao
import com.enziidict.app.data.local.dao.DictionaryDao
import com.enziidict.app.data.local.dao.ExamAttemptDao
import com.enziidict.app.data.local.dao.FocusLockDao
import com.enziidict.app.data.local.dao.HistoryDao
import com.enziidict.app.data.local.dao.MistakeDao
import com.enziidict.app.data.local.dao.ReadingDao
import com.enziidict.app.data.local.dao.SavedWordDao
import com.enziidict.app.data.local.dao.SkillProgressDao
import com.enziidict.app.data.local.dao.SpeakingDao
import com.enziidict.app.data.local.dao.StudyProgressDao
import com.enziidict.app.data.local.dao.WordFolderDao
import com.enziidict.app.data.local.dao.WritingDao
import com.enziidict.app.data.local.entity.AchievementEntity
import com.enziidict.app.data.local.entity.BilingualArticle
import com.enziidict.app.data.local.entity.DailyStudyLog
import com.enziidict.app.data.local.entity.DictionaryEntry
import com.enziidict.app.data.local.entity.DictionaryFts
import com.enziidict.app.data.local.entity.ExamAttemptEntity
import com.enziidict.app.data.local.entity.FocusDisciplineDayEntity
import com.enziidict.app.data.local.entity.FocusLockConfig
import com.enziidict.app.data.local.entity.GrammarProgressEntity
import com.enziidict.app.data.local.entity.ListeningProgressEntity
import com.enziidict.app.data.local.entity.LockedAppEntity
import com.enziidict.app.data.local.entity.LookupHistoryEntity
import com.enziidict.app.data.local.entity.MistakeItemEntity
import com.enziidict.app.data.local.entity.SavedWord
import com.enziidict.app.data.local.entity.SpeakingMessage
import com.enziidict.app.data.local.entity.SpeakingSession
import com.enziidict.app.data.local.entity.TranslationHistoryEntity
import com.enziidict.app.data.local.entity.UserStreakState
import com.enziidict.app.data.local.entity.WordFolder
import com.enziidict.app.data.local.entity.WritingSubmissionEntity

@Database(
    entities = [
        DictionaryEntry::class,
        DictionaryFts::class,
        WordFolder::class,
        SavedWord::class,
        SpeakingSession::class,
        SpeakingMessage::class,
        BilingualArticle::class,
        DailyStudyLog::class,
        UserStreakState::class,
        FocusLockConfig::class,
        LockedAppEntity::class,
        AchievementEntity::class,
        FocusDisciplineDayEntity::class,
        ExamAttemptEntity::class,
        ListeningProgressEntity::class,
        GrammarProgressEntity::class,
        LookupHistoryEntity::class,
        TranslationHistoryEntity::class,
        WritingSubmissionEntity::class,
        MistakeItemEntity::class
    ],
    version = 11,
    exportSchema = true
)
abstract class EnziiDatabase : RoomDatabase() {
    abstract fun dictionaryDao(): DictionaryDao
    abstract fun wordFolderDao(): WordFolderDao
    abstract fun savedWordDao(): SavedWordDao
    abstract fun speakingDao(): SpeakingDao
    abstract fun readingDao(): ReadingDao
    abstract fun studyProgressDao(): StudyProgressDao
    abstract fun focusLockDao(): FocusLockDao
    abstract fun achievementDao(): AchievementDao
    abstract fun examAttemptDao(): ExamAttemptDao
    abstract fun skillProgressDao(): SkillProgressDao
    abstract fun historyDao(): HistoryDao
    abstract fun writingDao(): WritingDao
    abstract fun mistakeDao(): MistakeDao
}
