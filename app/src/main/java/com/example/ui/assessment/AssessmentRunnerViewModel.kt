package com.example.ui.assessment

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.OfflineOnboardingRepository
import com.example.data.PsychometricQuestionBank
import com.example.data.local.AssessmentSessionEntity
import com.example.domain.model.AssessmentQuestion
import com.example.domain.model.EngagementStage
import com.example.domain.model.QuestionnaireType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class DimensionSummary(
    val dimension: String,
    val averageScore: Double
)

@Immutable
data class AssessmentRunnerUiState(
    val selectedQuestionnaire: QuestionnaireType = QuestionnaireType.DISC_BRIEF,
    val questions: List<AssessmentQuestion> = PsychometricQuestionBank.getQuestions(QuestionnaireType.DISC_BRIEF),
    val currentQuestionIndex: Int = 0,
    val answers: Map<String, Int> = emptyMap(),
    val isSubmitted: Boolean = false,
    val engagementStage: EngagementStage = EngagementStage.ONBOARD,
    val pendingSyncCount: Int = 0,
    val errorMessage: String? = null,
    val lastPersistedStatus: String? = null
) {
    val totalQuestions: Int get() = questions.size
    val answeredCount: Int get() = questions.count { it.id in answers }
    val completionFraction: Float
        get() = if (totalQuestions == 0) 0f else answeredCount.toFloat() / totalQuestions.toFloat()
    val completionPercent: Int
        get() = (completionFraction * 100f).toInt()
    val currentQuestion: AssessmentQuestion?
        get() = questions.getOrNull(currentQuestionIndex)
    val isComplete: Boolean
        get() = totalQuestions > 0 && answeredCount == totalQuestions

    val dimensionSummaries: List<DimensionSummary>
        get() = questions
            .groupBy { it.dimension }
            .map { (dim, qs) ->
                val scores = qs.mapNotNull { answers[it.id] }
                val avg = if (scores.isEmpty()) 0.0 else scores.average()
                DimensionSummary(dim, avg)
            }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AssessmentRunnerViewModel(
    private val repository: OfflineOnboardingRepository,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle()
) : ViewModel() {

    private val initialType = savedStateHandle.get<String>(KEY_QUESTIONNAIRE)
        ?.let { name -> QuestionnaireType.entries.firstOrNull { it.name == name } }
        ?: QuestionnaireType.DISC_BRIEF

    private val initialIndex = savedStateHandle.get<Int>(KEY_QUESTION_INDEX) ?: 0

    private val selectedTypeFlow = MutableStateFlow(initialType)

    private val _uiState = MutableStateFlow(
        AssessmentRunnerUiState(
            selectedQuestionnaire = initialType,
            questions = PsychometricQuestionBank.getQuestions(initialType),
            currentQuestionIndex = initialIndex.coerceIn(
                0,
                (PsychometricQuestionBank.getQuestions(initialType).size - 1).coerceAtLeast(0)
            )
        )
    )
    val uiState: StateFlow<AssessmentRunnerUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            selectedTypeFlow
                .flatMapLatest { type ->
                    combine(
                        repository.observeSession(type),
                        repository.engagementFlow,
                        repository.pendingOutboxCountFlow
                    ) { session, engagement, pendingCount ->
                        Triple(type to session, engagement, pendingCount)
                    }
                }
                .collectLatest { (typeAndSession, engagement, pendingCount) ->
                    val (type, session) = typeAndSession
                    val questions = PsychometricQuestionBank.getQuestions(type)
                    val restoredIndex = (savedStateHandle.get<Int>(KEY_QUESTION_INDEX)
                        ?: session?.currentQuestionIndex
                        ?: 0)
                        .coerceIn(0, (questions.size - 1).coerceAtLeast(0))

                    _uiState.update { current ->
                        current.copy(
                            selectedQuestionnaire = type,
                            questions = questions,
                            answers = session?.answers ?: emptyMap(),
                            currentQuestionIndex = restoredIndex,
                            isSubmitted = session?.isSubmitted ?: false,
                            engagementStage = engagement?.stage ?: EngagementStage.ONBOARD,
                            pendingSyncCount = pendingCount
                        )
                    }
                }
        }
    }

    fun selectQuestionnaire(type: QuestionnaireType) {
        savedStateHandle[KEY_QUESTIONNAIRE] = type.name
        savedStateHandle[KEY_QUESTION_INDEX] = 0
        selectedTypeFlow.value = type
        val questions = PsychometricQuestionBank.getQuestions(type)
        _uiState.update {
            it.copy(
                selectedQuestionnaire = type,
                questions = questions,
                currentQuestionIndex = 0,
                errorMessage = null,
                lastPersistedStatus = null
            )
        }
    }

    fun selectAnswer(score: Int) {
        val current = _uiState.value
        val question = current.currentQuestion ?: return
        val nextIndex = (current.currentQuestionIndex + 1)
            .coerceAtMost((current.questions.size - 1).coerceAtLeast(0))

        savedStateHandle[KEY_QUESTION_INDEX] = nextIndex

        // Optimistic update + immediate Room persistence on tap
        _uiState.update {
            it.copy(
                answers = it.answers + (question.id to score),
                currentQuestionIndex = nextIndex,
                errorMessage = null,
                lastPersistedStatus = "Answer saved locally"
            )
        }

        viewModelScope.launch {
            val savedSession: AssessmentSessionEntity = repository.saveAnswerImmediate(
                questionnaireType = current.selectedQuestionnaire,
                questionId = question.id,
                score = score,
                nextQuestionIndex = nextIndex
            )
            _uiState.update {
                it.copy(
                    answers = savedSession.answers,
                    isSubmitted = savedSession.isSubmitted
                )
            }
        }
    }

    fun navigateToQuestion(index: Int) {
        val current = _uiState.value
        val clamped = index.coerceIn(0, (current.questions.size - 1).coerceAtLeast(0))
        savedStateHandle[KEY_QUESTION_INDEX] = clamped
        _uiState.update { it.copy(currentQuestionIndex = clamped, errorMessage = null) }

        viewModelScope.launch {
            repository.updateCurrentQuestionIndex(current.selectedQuestionnaire, clamped)
        }
    }

    fun submitAssessment() {
        val type = _uiState.value.selectedQuestionnaire
        viewModelScope.launch {
            val result = repository.submitAssessment(type)
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isSubmitted = true,
                        engagementStage = EngagementStage.ANALYSE,
                        errorMessage = null,
                        lastPersistedStatus = "Assessment submitted & queued for analysis sync."
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(errorMessage = err.message ?: "Unable to submit assessment.")
                }
            }
        }
    }

    fun reopenForRecalibration() {
        val type = _uiState.value.selectedQuestionnaire
        savedStateHandle[KEY_QUESTION_INDEX] = 0
        viewModelScope.launch {
            repository.reopenAssessment(type)
        }
    }

    companion object {
        const val KEY_QUESTIONNAIRE = "assessment_selected_questionnaire"
        const val KEY_QUESTION_INDEX = "assessment_current_question_index"
    }
}
