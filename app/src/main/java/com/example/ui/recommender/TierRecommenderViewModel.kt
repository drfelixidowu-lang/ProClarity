package com.example.ui.recommender

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import com.example.data.ProClarityRepository
import com.example.domain.model.ExperienceBand
import com.example.domain.model.PrimaryGoal
import com.example.domain.model.TierRecommendationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Immutable
data class TierRecommenderUiState(
    val selectedExperience: ExperienceBand = ExperienceBand.MID_CAREER,
    val selectedGoal: PrimaryGoal = PrimaryGoal.CAREER_ACCELERATION,
    val needsInternationalPositioning: Boolean = false,
    val recommendation: TierRecommendationResult
)

class TierRecommenderViewModel(
    private val repository: ProClarityRepository = ProClarityRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        TierRecommenderUiState(
            recommendation = repository.recommend(
                experienceBand = ExperienceBand.MID_CAREER,
                primaryGoal = PrimaryGoal.CAREER_ACCELERATION,
                needsInternationalPositioning = false
            )
        )
    )
    val uiState: StateFlow<TierRecommenderUiState> = _uiState.asStateFlow()

    fun selectExperience(band: ExperienceBand) {
        _uiState.update { current ->
            current.copy(
                selectedExperience = band,
                recommendation = repository.recommend(
                    experienceBand = band,
                    primaryGoal = current.selectedGoal,
                    needsInternationalPositioning = current.needsInternationalPositioning
                )
            )
        }
    }

    fun selectGoal(goal: PrimaryGoal) {
        _uiState.update { current ->
            current.copy(
                selectedGoal = goal,
                recommendation = repository.recommend(
                    experienceBand = current.selectedExperience,
                    primaryGoal = goal,
                    needsInternationalPositioning = current.needsInternationalPositioning
                )
            )
        }
    }

    fun setInternationalPositioning(enabled: Boolean) {
        _uiState.update { current ->
            current.copy(
                needsInternationalPositioning = enabled,
                recommendation = repository.recommend(
                    experienceBand = current.selectedExperience,
                    primaryGoal = current.selectedGoal,
                    needsInternationalPositioning = enabled
                )
            )
        }
    }

    fun reset() {
        _uiState.value = TierRecommenderUiState(
            selectedExperience = ExperienceBand.MID_CAREER,
            selectedGoal = PrimaryGoal.CAREER_ACCELERATION,
            needsInternationalPositioning = false,
            recommendation = repository.recommend(
                experienceBand = ExperienceBand.MID_CAREER,
                primaryGoal = PrimaryGoal.CAREER_ACCELERATION,
                needsInternationalPositioning = false
            )
        )
    }
}
