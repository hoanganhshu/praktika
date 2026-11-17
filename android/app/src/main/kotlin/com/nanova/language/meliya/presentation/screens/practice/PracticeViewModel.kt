package com.nanova.language.meliya.presentation.screens.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import com.nanova.language.meliya.domain.model.PracticeModality
import com.nanova.language.meliya.domain.model.PracticeScenario
import com.nanova.language.meliya.domain.model.TopicCard
import com.nanova.language.meliya.domain.model.PracticeCampaign
import com.nanova.language.meliya.domain.model.PracticeCategory
import com.nanova.language.meliya.domain.model.CustomPracticeActivity
import com.nanova.language.meliya.domain.usecase.GetPracticeDashboardUseCase
import com.nanova.language.meliya.domain.usecase.PracticeDashboardData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class PracticeUiState(
    val streakCount: Int = 0,
    val modalities: List<PracticeModality> = emptyList(),
    val scenarios: List<PracticeScenario> = emptyList(),
    val topicCards: List<TopicCard> = emptyList(),
    val campaign: PracticeCampaign? = null,
    val categories: List<PracticeCategory> = emptyList(),
    val customActivities: List<CustomPracticeActivity> = emptyList(),
    val selectedNavIndex: Int = 1,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class PracticeViewModel @Inject constructor(
    private val getPracticeDashboardUseCase: GetPracticeDashboardUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PracticeUiState())
    val uiState: StateFlow<PracticeUiState> = _uiState.asStateFlow()

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        getPracticeDashboardUseCase()
            .onStart { _uiState.update { it.copy(isLoading = true, errorMessage = null) } }
            .onEach { dashboardData ->
                _uiState.update { current ->
                    current.copy(
                        streakCount = dashboardData.streakCount,
                        modalities = dashboardData.modalities,
                        scenarios = dashboardData.scenarios,
                        topicCards = dashboardData.topicCards,
                        campaign = dashboardData.campaign,
                        categories = dashboardData.categories,
                        customActivities = dashboardData.customActivities,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            }
            .catch { error ->
                _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
            }
            .launchIn(viewModelScope)
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedNavIndex = index) }
    }

}
