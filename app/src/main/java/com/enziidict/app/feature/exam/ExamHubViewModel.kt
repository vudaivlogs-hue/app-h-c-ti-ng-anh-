package com.enziidict.app.feature.exam

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enziidict.app.core.model.ExamCatalogItem
import com.enziidict.app.core.model.ExamLaunchConfig
import com.enziidict.app.core.model.ExamSkill
import com.enziidict.app.core.model.ExamTrack
import com.enziidict.app.core.network.SettingsDataStore
import com.enziidict.app.data.local.dao.ExamAttemptDao
import com.enziidict.app.data.local.entity.ExamAttemptEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExamHubUiState(
    val selectedTrack: ExamTrack = ExamTrack.IELTS,
    val selectedSkill: ExamSkill = ExamSkill.READING,
    val selectedTestNumber: Int = 1,
    val expandedTestNumber: Int? = null,
    val catalog: List<ExamCatalogItem> = ExamBankGenerator.buildCatalog(ExamTrack.IELTS, ExamSkill.READING),
    val latestAttemptByKey: Map<String, ExamAttemptEntity> = emptyMap(),
    val recommendedTest: ExamCatalogItem? = null,
    val completedCountInSkill: Int = 0
) {
    val selectedCatalogItem: ExamCatalogItem
        get() = catalog.firstOrNull { it.testNumber == selectedTestNumber } ?: catalog.first()
}

@HiltViewModel
class ExamHubViewModel @Inject constructor(
    private val examAttemptDao: ExamAttemptDao,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val trackFlow = MutableStateFlow(ExamTrack.IELTS)
    private val skillFlow = MutableStateFlow(ExamSkill.READING)
    private val selectedTestNumberFlow = MutableStateFlow(1)
    private val expandedTestNumberFlow = MutableStateFlow<Int?>(null)

    init {
        viewModelScope.launch {
            val goal = settingsDataStore.settingsFlow.first().goalTrack
            trackFlow.value = ExamTrack.fromGoalTrack(goal)
        }
    }

    val uiState: StateFlow<ExamHubUiState> = combine(
        trackFlow,
        skillFlow,
        selectedTestNumberFlow,
        expandedTestNumberFlow,
        examAttemptDao.observeAllAttempts()
    ) { track, skill, selectedNum, expandedNum, allAttempts ->
        val catalog = ExamBankGenerator.buildCatalog(track, skill)
        val latestMap = buildMap<String, ExamAttemptEntity> {
            allAttempts.forEach { attempt ->
                if (attempt.examKey !in this) {
                    put(attempt.examKey, attempt)
                }
            }
        }

        val recommended = catalog.firstOrNull { it.examKey !in latestMap }
            ?: catalog.minByOrNull { latestMap[it.examKey]?.scorePercent ?: 0 }
            ?: catalog.first()

        val completedInSkill = catalog.count { it.examKey in latestMap }
        val normalizedSelected = if (catalog.any { it.testNumber == selectedNum }) {
            selectedNum
        } else {
            recommended.testNumber
        }

        ExamHubUiState(
            selectedTrack = track,
            selectedSkill = skill,
            selectedTestNumber = normalizedSelected,
            expandedTestNumber = expandedNum,
            catalog = catalog,
            latestAttemptByKey = latestMap,
            recommendedTest = recommended,
            completedCountInSkill = completedInSkill
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExamHubUiState())

    fun applyInitialSelection(track: ExamTrack?, skill: ExamSkill?) {
        if (track != null) {
            trackFlow.value = track
        }
        if (skill != null) {
            skillFlow.value = skill
        }
        expandedTestNumberFlow.value = null
        selectedTestNumberFlow.value = 1
    }

    fun selectTrack(track: ExamTrack) {
        trackFlow.value = track
        expandedTestNumberFlow.value = null
        selectedTestNumberFlow.value = 1
    }

    fun selectSkill(skill: ExamSkill) {
        skillFlow.value = skill
        expandedTestNumberFlow.value = null
        selectedTestNumberFlow.value = 1
    }

    fun selectTest(testNumber: Int) {
        selectedTestNumberFlow.value = testNumber
    }

    fun toggleExpandTest(testNumber: Int) {
        expandedTestNumberFlow.value = if (expandedTestNumberFlow.value == testNumber) {
            null
        } else {
            testNumber
        }
    }

    fun buildSingleLaunchConfig(item: ExamCatalogItem): ExamLaunchConfig {
        return ExamBankGenerator.buildSingleTestLaunch(item)
    }

    fun buildMiniTestLaunchConfig(): ExamLaunchConfig {
        val current = uiState.value
        return ExamBankGenerator.buildMiniTestLaunch(
            track = current.selectedTrack,
            skill = current.selectedSkill
        )
    }

    fun buildFullTestLaunchConfig(
        selectedSkills: List<ExamSkill>,
        testNumber: Int
    ): ExamLaunchConfig {
        return ExamBankGenerator.buildFullTestLaunch(
            track = uiState.value.selectedTrack,
            selectedSkills = selectedSkills,
            testNumber = testNumber
        )
    }
}
