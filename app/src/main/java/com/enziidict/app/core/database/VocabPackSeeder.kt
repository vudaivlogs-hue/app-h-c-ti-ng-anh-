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
    val version: Int = 2,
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
    val levelCode: String,
    val fileName: String
) {
    A1("A1", "vocab_a1.json"),
    A2("A2", "vocab_a2.json"),
    B1("B1", "vocab_b1.json"),
    B2("B2", "vocab_b2.json"),
    C1("C1", "vocab_c1.json"),
    C2("C2", "vocab_c2.json"),
    IELTS("IELTS", "vocab_ielts.json"),
    TOEIC("TOEIC", "vocab_toeic.json");

    companion object {
        fun forLevel(levelCode: String?): VocabPackAsset? {
            val normalized = levelCode?.trim()?.uppercase() ?: return null
            return entries.firstOrNull { it.levelCode == normalized }
        }
    }
}

/**
 * Lazy, batch-transactional, and 100% idempotent vocabulary pack seeder.
 * Reads modular per-level JSON files (`vocab_a1.json` .. `vocab_toeic.json`) on demand,
 * detects both new topics and newly expanded words in existing topics, and batch-inserts
 * with `OnConflictStrategy.IGNORE` so existing user SRS progress is never overwritten.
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
        seedAssetLocked(VocabPackAsset.A1)
    }

    suspend fun seedForLevelIfNeeded(levelCode: String?): VocabSeedSummary = mutex.withLock {
        val normalized = levelCode?.trim()?.uppercase()?.takeIf { it.isNotEmpty() }
            ?: return@withLock seedAllAssetsLocked()

        val asset = VocabPackAsset.forLevel(normalized)
            ?: return@withLock VocabSeedSummary(topicsEnsured = 0, wordsLinked = 0, skippedAlreadySeeded = true)

        seedAssetLocked(asset)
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

    private suspend fun seedAssetLocked(asset: VocabPackAsset): VocabSeedSummary {
        val rawJson = withContext(Dispatchers.IO) {
            context.assets.open(asset.fileName).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }
        val root = json.decodeFromString<VocabPacksRootDto>(rawJson)
        val candidateTopics = root.packs.flatMap { pack ->
            pack.topics.map { topic ->
                if (topic.level.isBlank()) topic.copy(level = pack.level) else topic
            }
        }
        if (candidateTopics.isEmpty()) {
            return VocabSeedSummary(topicsEnsured = 0, wordsLinked = 0, skippedAlreadySeeded = true)
        }

        val existingCounts = wordFolderDao.getBuiltInTopicWordCounts()
            .associate { it.topicKey to it.wordCount }

        val topicsToSync = candidateTopics.filter { topic ->
            val currentCount = existingCounts[topic.topicId]
            currentCount == null || currentCount < topic.words.size
        }
        if (topicsToSync.isEmpty()) {
            return VocabSeedSummary(topicsEnsured = 0, wordsLinked = 0, skippedAlreadySeeded = true)
        }

        var ensuredTopics = 0
        var linkedWords = 0
        val baseNow = System.currentTimeMillis()

        withContext(Dispatchers.IO) {
            database.withTransaction {
                // 1. Batch-fetch all existing dictionary entries for words in this level
                val allNormalizedWords = topicsToSync
                    .asSequence()
                    .flatMap { it.words.asSequence() }
                    .map { it.word.trim().lowercase() }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .toList()

                val existingEntriesByWord = HashMap<String, MutableList<DictionaryEntry>>(allNormalizedWords.size)
                allNormalizedWords.chunked(200).forEach { chunk ->
                    dictionaryDao.findExactBatch(chunk).forEach { entry ->
                        existingEntriesByWord.getOrPut(entry.wordNormalized.lowercase()) { mutableListOf() }.add(entry)
                    }
                }

                // 2. Prepare batch inserts & updates for dictionary_entries
                val newEntriesToInsert = mutableListOf<DictionaryEntry>()
                val newWordKeys = HashSet<String>()
                val entriesToUpdate = LinkedHashMap<Long, DictionaryEntry>()

                topicsToSync.forEach { topic ->
                    topic.words.forEach { item ->
                        val normalizedWord = item.word.trim().lowercase()
                        if (normalizedWord.isEmpty()) return@forEach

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

                        val matches = existingEntriesByWord[normalizedWord]
                        val matchingPos = matches?.firstOrNull {
                            it.pos.equals(item.partOfSpeech, ignoreCase = true)
                        } ?: matches?.firstOrNull()

                        if (matchingPos != null) {
                            val current = entriesToUpdate[matchingPos.id] ?: matchingPos
                            val needsExamples = (current.examplesJson.isBlank() || current.examplesJson == "[]") && exampleList.isNotEmpty()
                            val needsCollocations = (current.collocationsJson.isBlank() || current.collocationsJson == "[]") && collocationsList.isNotEmpty()
                            val needsCefr = current.cefrLevel.isNullOrBlank()
                            val needsIpa = (current.ipaUs.isBlank() || current.ipaUk.isBlank()) && item.phonetic.isNotBlank()
                            if (needsExamples || needsCollocations || needsCefr || needsIpa) {
                                entriesToUpdate[current.id] = current.copy(
                                    ipaUk = if (current.ipaUk.isBlank()) item.phonetic else current.ipaUk,
                                    ipaUs = if (current.ipaUs.isBlank()) item.phonetic else current.ipaUs,
                                    examplesJson = if (needsExamples) encodedExamples else current.examplesJson,
                                    collocationsJson = if (needsCollocations) encodedCollocations else current.collocationsJson,
                                    cefrLevel = if (needsCefr) (item.level.ifBlank { topic.level }) else current.cefrLevel
                                )
                            }
                        } else if (newWordKeys.add(normalizedWord)) {
                            newEntriesToInsert.add(
                                DictionaryEntry(
                                    word = item.word.trim(),
                                    wordNormalized = normalizedWord,
                                    ipaUk = item.phonetic.trim(),
                                    ipaUs = item.phonetic.trim(),
                                    pos = item.partOfSpeech.trim().ifEmpty { "noun" },
                                    meaningVi = item.meaningVi.trim(),
                                    examplesJson = encodedExamples,
                                    synonymsJson = "[]",
                                    collocationsJson = encodedCollocations,
                                    cefrLevel = item.level.ifBlank { topic.level },
                                    frequencyRank = 4_500
                                )
                            )
                        }
                    }
                }

                if (entriesToUpdate.isNotEmpty()) {
                    dictionaryDao.updateEntries(entriesToUpdate.values.toList())
                }
                if (newEntriesToInsert.isNotEmpty()) {
                    val insertedRowIds = dictionaryDao.insertEntries(newEntriesToInsert)
                    newEntriesToInsert.forEachIndexed { idx, entry ->
                        val rowId = insertedRowIds.getOrNull(idx) ?: -1L
                        if (rowId > 0L) {
                            val persisted = entry.copy(id = rowId)
                            existingEntriesByWord.getOrPut(entry.wordNormalized.lowercase()) { mutableListOf() }
                                .add(persisted)
                        }
                    }
                    // Fallback re-query for any entry whose insert returned -1
                    val unresolved = newEntriesToInsert.filterIndexed { idx, _ ->
                        (insertedRowIds.getOrNull(idx) ?: -1L) <= 0L
                    }.map { it.wordNormalized }.distinct()
                    unresolved.chunked(200).forEach { chunk ->
                        dictionaryDao.findExactBatch(chunk).forEach { entry ->
                            existingEntriesByWord.getOrPut(entry.wordNormalized.lowercase()) { mutableListOf() }
                                .add(entry)
                        }
                    }
                }

                // 3. Ensure folders and batch-insert SavedWords with OnConflictStrategy.IGNORE
                topicsToSync.forEachIndexed { topicIdx, topic ->
                    val folder = ensureBuiltInFolder(topic, createdAtMillis = baseNow + topicIdx)
                    ensuredTopics += 1

                    val batchToLink = ArrayList<SavedWord>(topic.words.size)
                    topic.words.forEachIndexed { wordIdx, item ->
                        val normalizedWord = item.word.trim().lowercase()
                        if (normalizedWord.isEmpty()) return@forEachIndexed
                        val matches = existingEntriesByWord[normalizedWord] ?: return@forEachIndexed
                        val entry = matches.firstOrNull {
                            it.pos.equals(item.partOfSpeech, ignoreCase = true)
                        } ?: matches.firstOrNull() ?: return@forEachIndexed

                        batchToLink.add(
                            SavedWord(
                                entryId = entry.id,
                                folderId = folder.id,
                                folderName = folder.name,
                                easeFactor = 2.5,
                                intervalDays = 0,
                                repetitions = 0,
                                lapses = 0,
                                state = SrsState.NEW.name,
                                nextReviewAt = 0L,
                                lastReviewedAt = 0L,
                                createdAt = baseNow + wordIdx
                            )
                        )
                    }

                    if (batchToLink.isNotEmpty()) {
                        val results = savedWordDao.insertSavedWords(batchToLink)
                        linkedWords += results.count { it > 0L }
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

    companion object {
        const val ASSET_A1 = "vocab_a1.json"
        const val ASSET_A2 = "vocab_a2.json"
        const val ASSET_B1 = "vocab_b1.json"
        const val ASSET_B2 = "vocab_b2.json"
        const val ASSET_C1 = "vocab_c1.json"
        const val ASSET_C2 = "vocab_c2.json"
        const val ASSET_IELTS = "vocab_ielts.json"
        const val ASSET_TOEIC = "vocab_toeic.json"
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
            vocabPackSeeder.seedCoreIfNeeded()
            Result.success()
        }.getOrElse {
            Result.retry()
        }
    }
}

object VocabPackSeedScheduler {
    private const val SEED_WORK_NAME = "enzii_seed_vocab_core_v3"

    fun enqueueBackgroundPacksSeed(context: Context) {
        runCatching {
            val request = OneTimeWorkRequestBuilder<VocabPackSeedWorker>()
                .setInitialDelay(3L, TimeUnit.SECONDS)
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
