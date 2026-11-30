package com.enziidict.app.core.database

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.room.withTransaction
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.enziidict.app.core.model.CollocationItem
import com.enziidict.app.core.model.ExampleItem
import com.enziidict.app.core.model.SrsState
import com.enziidict.app.data.local.EnziiDatabase
import com.enziidict.app.data.local.dao.DictionaryDao
import com.enziidict.app.data.local.dao.SavedWordDao
import com.enziidict.app.data.local.dao.WordFolderDao
import com.enziidict.app.data.local.entity.DictionaryEntry
import com.enziidict.app.data.local.entity.SavedWord
import com.enziidict.app.data.local.entity.WordFolder
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class VocabPacksRootDto(
    val version: Int = 1,
    val packs: List<VocabLevelPackDto> = emptyList()
)

@Serializable
data class VocabLevelPackDto(
    val level: String,
    val titleVi: String = "",
    val descriptionVi: String = "",
    val topics: List<VocabTopicDto> = emptyList()
)

@Serializable
data class VocabTopicDto(
    val topicId: String,
    val titleVi: String,
    val level: String = "",
    val iconName: String = "school",
    val colorHex: String = "#0D9488",
    val words: List<VocabWordDto> = emptyList()
)

@Serializable
data class VocabWordDto(
    val word: String,
    val phonetic: String = "",
    val partOfSpeech: String = "noun",
    val meaningVi: String,
    val collocation: String = "",
    val collocationVi: String = "",
    val exampleEn: String = "",
    val exampleVi: String = "",
    val level: String = "",
    val topicId: String = "",
    val imageQuery: String = "",
    val imageUrl: String = ""
)

data class VocabSeedSummary(
    val topicsEnsured: Int,
    val wordsLinked: Int,
    val skippedAlreadySeeded: Boolean
)

enum class VocabPackAsset(
    val fileName: String,
    val levels: Set<String>
) {
    CORE_A1_B1("vocab_packs_a1_b1.json", setOf("A1", "A2", "B1")),
    ADVANCED_B1_C2("vocab_packs_b1_c2.json", setOf("B1", "B2", "C1", "C2")),
    EXAM_IELTS("vocab_pack_ielts.json", setOf("IELTS")),
    EXAM_TOEIC("vocab_pack_toeic.json", setOf("TOEIC"))
}

/**
 * Incrementally and idempotently imports curated CEFR (A1-C2) and exam (IELTS, TOEIC)
 * topic packs from bundled JSON assets into Room without duplicating existing built-in packs
 * or altering user-saved personal folders / SM-2 review history.
 */
@Singleton
class VocabPackSeeder @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: EnziiDatabase,
    private val dictionaryDao: DictionaryDao,
    private val wordFolderDao: WordFolderDao,
    private val savedWordDao: SavedWordDao,
    private val json: Json
) {
    private val mutex = Mutex()

    suspend fun seedCoreIfNeeded(): VocabSeedSummary = mutex.withLock {
        seedAssetLocked(VocabPackAsset.CORE_A1_B1)
    }

    suspend fun seedForLevelIfNeeded(levelCode: String?): VocabSeedSummary = mutex.withLock {
        val normalized = levelCode?.trim()?.uppercase()?.takeIf { it.isNotEmpty() }
            ?: return@withLock seedAllAssetsLocked()

        val targetAssets = VocabPackAsset.entries.filter { normalized in it.levels }
        if (targetAssets.isEmpty()) {
            return@withLock VocabSeedSummary(topicsEnsured = 0, wordsLinked = 0, skippedAlreadySeeded = true)
        }

        var totalTopics = 0
        var totalWords = 0
        var allSkipped = true
        targetAssets.forEach { asset ->
            val summary = seedAssetLocked(asset, levelFilter = normalized)
            totalTopics += summary.topicsEnsured
            totalWords += summary.wordsLinked
            if (!summary.skippedAlreadySeeded) allSkipped = false
        }
        VocabSeedSummary(
            topicsEnsured = totalTopics,
            wordsLinked = totalWords,
            skippedAlreadySeeded = allSkipped
        )
    }

    suspend fun seedAllIfNeeded(): VocabSeedSummary = mutex.withLock {
        seedAllAssetsLocked()
    }

    suspend fun seedIfNeeded(): VocabSeedSummary = seedAllIfNeeded()

    private suspend fun seedAllAssetsLocked(): VocabSeedSummary {
        var totalTopics = 0
        var totalWords = 0
        var allSkipped = true
        VocabPackAsset.entries.forEach { asset ->
            val summary = seedAssetLocked(asset)
            totalTopics += summary.topicsEnsured
            totalWords += summary.wordsLinked
            if (!summary.skippedAlreadySeeded) allSkipped = false
        }
        return VocabSeedSummary(
            topicsEnsured = totalTopics,
            wordsLinked = totalWords,
            skippedAlreadySeeded = allSkipped
        )
    }

    private suspend fun seedAssetLocked(
        asset: VocabPackAsset,
        levelFilter: String? = null
    ): VocabSeedSummary {
        val rawJson = withContext(Dispatchers.IO) {
            context.assets.open(asset.fileName).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }
        val root = json.decodeFromString<VocabPacksRootDto>(rawJson)
        val candidateTopics = root.packs.flatMap { pack ->
            pack.topics.map { topic ->
                if (topic.level.isBlank()) topic.copy(level = pack.level) else topic
            }
        }.filter { topic ->
            levelFilter == null || topic.level.equals(levelFilter, ignoreCase = true)
        }

        if (candidateTopics.isEmpty()) {
            return VocabSeedSummary(topicsEnsured = 0, wordsLinked = 0, skippedAlreadySeeded = true)
        }

        val existingKeys = wordFolderDao.getBuiltInTopicKeys().toHashSet()
        val missingTopics = candidateTopics.filter { it.topicId !in existingKeys }
        if (missingTopics.isEmpty()) {
            return VocabSeedSummary(topicsEnsured = 0, wordsLinked = 0, skippedAlreadySeeded = true)
        }

        var ensuredTopics = 0
        var linkedWords = 0
        val baseNow = System.currentTimeMillis()

        database.withTransaction {
            missingTopics.forEachIndexed { topicIdx, topic ->
                val folder = ensureBuiltInFolder(topic, createdAtMillis = baseNow + topicIdx)
                ensuredTopics += 1

                topic.words.forEachIndexed { wordIdx, item ->
                    val normalizedWord = item.word.trim().lowercase()
                    if (normalizedWord.isEmpty()) return@forEachIndexed

                    val entryId = ensureDictionaryEntry(
                        item = item,
                        normalizedWord = normalizedWord,
                        fallbackLevel = topic.level
                    )
                    val inserted = savedWordDao.insertSavedWord(
                        SavedWord(
                            entryId = entryId,
                            folderId = folder.id,
                            folderName = folder.name,
                            easeFactor = 2.5,
                            intervalDays = 0,
                            repetitions = 0,
                            lapses = 0,
                            state = SrsState.NEW.name,
                            nextReviewAt = baseNow + wordIdx,
                            lastReviewedAt = null,
                            createdAt = baseNow + wordIdx
                        )
                    )
                    if (inserted > 0L) {
                        linkedWords += 1
                    }
                }
            }
        }

        return VocabSeedSummary(
            topicsEnsured = ensuredTopics,
            wordsLinked = linkedWords,
            skippedAlreadySeeded = false
        )
    }

    private suspend fun ensureBuiltInFolder(topic: VocabTopicDto, createdAtMillis: Long): WordFolder {
        wordFolderDao.findByTopicKey(topic.topicId)?.let { return it }

        val existingByName = wordFolderDao.findByName(topic.titleVi)
        if (existingByName != null && existingByName.isBuiltIn) {
            return existingByName
        }

        val levelLabel = topic.level.ifBlank { "A1" }
        val safeName = if (existingByName == null) {
            topic.titleVi
        } else {
            val candidate = "${topic.titleVi} ($levelLabel)"
            if (wordFolderDao.findByName(candidate) == null) candidate else "${topic.titleVi} (${topic.topicId})"
        }

        val folder = WordFolder(
            name = safeName,
            iconName = topic.iconName.ifBlank { "school" },
            colorHex = topic.colorHex.ifBlank { "#0D9488" },
            createdAt = createdAtMillis,
            isBuiltIn = true,
            cefrLevel = levelLabel,
            topicKey = topic.topicId
        )
        val insertedId = wordFolderDao.insertFolder(folder)
        return if (insertedId > 0L) {
            folder.copy(id = insertedId)
        } else {
            wordFolderDao.findByTopicKey(topic.topicId)
                ?: wordFolderDao.findByName(safeName)
                ?: wordFolderDao.getAllFolders().first()
        }
    }

    private suspend fun ensureDictionaryEntry(
        item: VocabWordDto,
        normalizedWord: String,
        fallbackLevel: String
    ): Long {
        val exampleList = if (item.exampleEn.isNotBlank()) {
            listOf(ExampleItem(en = item.exampleEn.trim(), vi = item.exampleVi.trim()))
        } else {
            emptyList()
        }
        val collocationsList = if (item.collocation.isNotBlank()) {
            listOf(
                CollocationItem(
                    phrase = item.collocation.trim(),
                    meaningVi = item.collocationVi.trim().ifBlank { item.meaningVi.trim() },
                    example = item.exampleEn.trim()
                )
            )
        } else {
            emptyList()
        }
        val encodedExamples = json.encodeToString(exampleList)
        val encodedCollocations = json.encodeToString(collocationsList)

        val matches = dictionaryDao.findExact(normalizedWord)
        val matchingPos = matches.firstOrNull {
            it.pos.equals(item.partOfSpeech, ignoreCase = true)
        } ?: matches.firstOrNull()

        if (matchingPos != null) {
            val needsExamples = (matchingPos.examplesJson.isBlank() || matchingPos.examplesJson == "[]") && exampleList.isNotEmpty()
            val needsCollocations = (matchingPos.collocationsJson.isBlank() || matchingPos.collocationsJson == "[]") && collocationsList.isNotEmpty()
            val needsCefr = matchingPos.cefrLevel.isNullOrBlank()
            val needsIpa = (matchingPos.ipaUs.isBlank() || matchingPos.ipaUk.isBlank()) && item.phonetic.isNotBlank()
            if (needsExamples || needsCollocations || needsCefr || needsIpa) {
                dictionaryDao.updateEntry(
                    matchingPos.copy(
                        ipaUk = if (matchingPos.ipaUk.isBlank()) item.phonetic else matchingPos.ipaUk,
                        ipaUs = if (matchingPos.ipaUs.isBlank()) item.phonetic else matchingPos.ipaUs,
                        examplesJson = if (needsExamples) encodedExamples else matchingPos.examplesJson,
                        collocationsJson = if (needsCollocations) encodedCollocations else matchingPos.collocationsJson,
                        cefrLevel = if (needsCefr) (item.level.ifBlank { fallbackLevel }) else matchingPos.cefrLevel
                    )
                )
            }
            return matchingPos.id
        }

        val newEntry = DictionaryEntry(
            word = item.word.trim(),
            wordNormalized = normalizedWord,
            ipaUk = item.phonetic.trim(),
            ipaUs = item.phonetic.trim(),
            pos = item.partOfSpeech.trim().ifEmpty { "noun" },
            meaningVi = item.meaningVi.trim(),
            examplesJson = encodedExamples,
            synonymsJson = "[]",
            collocationsJson = encodedCollocations,
            cefrLevel = item.level.ifBlank { fallbackLevel },
            frequencyRank = 4_500
        )
        val insertedId = dictionaryDao.insertEntry(newEntry)
        return if (insertedId > 0L) {
            insertedId
        } else {
            dictionaryDao.findExact(normalizedWord).first().id
        }
    }

    companion object {
        const val ASSET_FILE_NAME = "vocab_packs_a1_b1.json"
        const val ASSET_B1_C2 = "vocab_packs_b1_c2.json"
        const val ASSET_IELTS = "vocab_pack_ielts.json"
        const val ASSET_TOEIC = "vocab_pack_toeic.json"
        val ALL_ASSET_FILES = VocabPackAsset.entries.map { it.fileName }
    }
}

@HiltWorker
class VocabPackSeedWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val vocabPackSeeder: VocabPackSeeder
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return runCatching {
            vocabPackSeeder.seedAllIfNeeded()
            Result.success()
        }.getOrElse {
            Result.retry()
        }
    }
}

object VocabPackSeedScheduler {
    private const val SEED_WORK_NAME = "enzii_seed_vocab_packs_v2_all"

    fun enqueueBackgroundPacksSeed(context: Context) {
        runCatching {
            val request = OneTimeWorkRequestBuilder<VocabPackSeedWorker>()
                .setInitialDelay(4L, TimeUnit.SECONDS)
                .build()
            WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                SEED_WORK_NAME,
                ExistingWorkPolicy.KEEP,
                request
            )
        }
    }

    fun enqueueOneTimeSeed(context: Context) {
        enqueueBackgroundPacksSeed(context)
    }
}
