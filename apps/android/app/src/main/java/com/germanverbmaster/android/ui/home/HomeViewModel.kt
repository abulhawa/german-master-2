package com.germanverbmaster.android.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.germanverbmaster.android.BuildConfig
import com.germanverbmaster.android.data.local.AppPreferences
import com.germanverbmaster.android.data.repository.PREVIEW_PRACTICE_TASK_TYPE
import com.germanverbmaster.android.data.repository.PracticeRepository
import com.germanverbmaster.android.domain.model.PracticeMode
import com.germanverbmaster.android.domain.model.PracticeResult
import com.germanverbmaster.android.domain.model.SessionStats
import com.germanverbmaster.android.domain.model.TaskCard
import com.germanverbmaster.android.domain.usecase.GetNextTaskUseCase
import com.germanverbmaster.android.domain.usecase.SubmitAnswerUseCase
import com.germanverbmaster.android.speech.TextToSpeechHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import javax.inject.Inject

internal fun supportsWordOrder(level: String?): Boolean =
    level != "B2" || BuildConfig.BUILD_TYPE == "learnerPreview"

data class HomeUiState(
    val isLoading: Boolean = true,
    val isSyncing: Boolean = false,
    val isOffline: Boolean = false,
    val mode: PracticeMode = PracticeMode.ALL,
    val cefrLevel: String? = null,  // null = no level filter; set explicitly by user
    val queue: List<TaskCard> = emptyList(),
    val currentTask: TaskCard? = null,
    val stats: SessionStats = SessionStats(),
    val error: String? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getNextTask: GetNextTaskUseCase,
    private val submitAnswer: SubmitAnswerUseCase,
    private val tts: TextToSpeechHelper,
    private val prefs: AppPreferences,
    practiceRepository: PracticeRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        syncAndLoad()
        viewModelScope.launch {
            practiceRepository.observeTaskTypeStats().collect { rows ->
                val counts = rows.firstOrNull { it.taskType == PREVIEW_PRACTICE_TASK_TYPE }
                val correct = counts?.correctCount ?: 0
                val incorrect = (counts?.totalCount ?: 0) - correct
                _state.update { it.copy(stats = SessionStats(correct = correct, incorrect = incorrect)) }
            }
        }
    }

    fun speak(text: String) {
        tts.speak(text)
    }

    private fun syncAndLoad() = viewModelScope.launch {
        _state.update { it.copy(isLoading = true, error = null) }
        
        val savedLevel = prefs.getHomeCefrLevel()?.takeIf { it == "B1" || it == "B2" }
        val savedModeName = prefs.getHomePracticeMode()
        val savedMode = PracticeMode.entries.firstOrNull { it.name == savedModeName }
            ?: PracticeMode.ALL
        val mode = if (savedMode == PracticeMode.WORD_ORDER && !supportsWordOrder(savedLevel)) {
            PracticeMode.ALL
        } else savedMode
        _state.update { it.copy(mode = mode, cefrLevel = savedLevel, isLoading = false) }
    }

    fun refresh() {
        syncAndLoad()
    }

    private suspend fun loadNextBatch() {
        val tasks = getNextTask(
            mode = _state.value.mode,
            cefrLevel = _state.value.cefrLevel,
        )
        _state.update { it.copy(queue = tasks, currentTask = tasks.firstOrNull()) }
    }

    fun setMode(mode: PracticeMode) {
        _state.update { it.copy(mode = mode) }
        viewModelScope.launch { prefs.setHomePracticeMode(mode.name) }
    }

    fun setCefrLevel(level: String?) {
        val supportedLevel = level?.takeIf { it == "B1" || it == "B2" }
        val mode = _state.updateAndGet {
            if (it.mode == PracticeMode.WORD_ORDER && !supportsWordOrder(supportedLevel)) {
                it.copy(cefrLevel = supportedLevel, mode = PracticeMode.ALL)
            } else it.copy(cefrLevel = supportedLevel)
        }.mode
        viewModelScope.launch {
            prefs.setHomePracticeMode(mode.name)
            prefs.setHomeCefrLevel(supportedLevel)
        }
    }

    fun submitResult(task: TaskCard, isCorrect: Boolean, submitted: String, correct: String, responseMs: Int) {
        viewModelScope.launch {
            submitAnswer(
                result = PracticeResult(
                    taskId    = task.taskId,
                    lexemeId  = task.lexemeId,
                    pos       = task.pos,
                    taskType  = task.taskType,
                    renderer  = task.renderer,
                    result    = if (isCorrect) "correct" else "incorrect",
                    responseMs = responseMs,
                    cefrLevel = task.cefrLevel,
                ),
                lemma = task.lemma,
                submitted = submitted,
                correct = correct
            )
            val newStats = if (isCorrect)
                _state.value.stats.copy(correct = _state.value.stats.correct + 1)
            else
                _state.value.stats.copy(incorrect = _state.value.stats.incorrect + 1)

            val remaining = _state.value.queue.drop(1)
            val next = remaining.firstOrNull()
            _state.update { it.copy(stats = newStats, queue = remaining, currentTask = next) }
            if (remaining.size < 5) viewModelScope.launch { loadNextBatch() }
        }
    }
}
