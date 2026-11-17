package com.nanova.language.meliya.presentation.screens.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nanova.language.meliya.presentation.screens.onboarding.age.AgeSelectionScreen
import com.nanova.language.meliya.core.designsystem.ContinueButtonBar
import com.nanova.language.meliya.presentation.screens.onboarding.common.Ink
import com.nanova.language.meliya.presentation.screens.onboarding.common.Muted
import com.nanova.language.meliya.presentation.screens.onboarding.common.OnboardingStepState
import com.nanova.language.meliya.presentation.screens.onboarding.common.onboardingPages
import com.nanova.language.meliya.presentation.screens.onboarding.current_level.CurrentLevelScreen
import com.nanova.language.meliya.presentation.screens.onboarding.gender.GenderScreen
import com.nanova.language.meliya.presentation.screens.onboarding.interests.InterestsScreen
import com.nanova.language.meliya.presentation.screens.onboarding.last_studied.LastStudiedScreen
import com.nanova.language.meliya.presentation.screens.onboarding.learner_name.LearnerNameScreen
import com.nanova.language.meliya.presentation.screens.onboarding.learning_experience.LearningExperienceScreen
import com.nanova.language.meliya.presentation.screens.onboarding.learning_goal.LearningGoalScreen
import com.nanova.language.meliya.presentation.screens.onboarding.native_language.NativeLanguageScreen
import com.nanova.language.meliya.presentation.screens.onboarding.personalized_plan.PersonalizedPlanScreen
import com.nanova.language.meliya.presentation.screens.onboarding.study_method.StudyMethodScreen
import com.nanova.language.meliya.presentation.screens.onboarding.superior_experience.SuperiorExperienceScreen
import com.nanova.language.meliya.presentation.screens.onboarding.target_level.TargetLevelScreen
import com.nanova.language.meliya.presentation.screens.onboarding.upcoming_event.UpcomingEventScreen
import com.nanova.language.meliya.presentation.screens.onboarding.usage_context.UsageContextScreen
import com.nanova.language.meliya.presentation.screens.onboarding.vocabulary_a1.VocabularyA1Screen
import com.nanova.language.meliya.presentation.screens.onboarding.vocabulary_b1.VocabularyB1Screen
import com.nanova.language.meliya.presentation.screens.onboarding.vocabulary_c1.VocabularyC1Screen
import com.nanova.language.meliya.presentation.screens.onboarding.vocabulary_result.VocabularyResultScreen
import kotlinx.coroutines.launch

@Composable
fun OnboardingFlowScreen(
    viewModel: OnboardingFlowViewModel,
    onBack: () -> Unit,
    onComplete: () -> Unit
) {
    var page by remember { mutableIntStateOf(2) }
    val selected = remember { mutableStateMapOf<Int, Set<String>>() }
    val session by viewModel.session.collectAsState()
    val scope = rememberCoroutineScope()
    val usesOwnScrollableLayout = page in 20..22
    var search by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    LaunchedEffect(session.answersByStep) {
        session.answersByStep.forEach { (step, answers) ->
            val rawOptions = answers["answer"] ?: answers["selected_options"]
            if (!rawOptions.isNullOrBlank()) {
                selected[step] = rawOptions.split(',').filter(String::isNotBlank).toSet()
            }
            if (step == 15) name = answers["user_name"].orEmpty()
            if (step == 20) email = answers["email"].orEmpty()
        }
    }

    fun toggle(id: String) {
        val current = selected[page].orEmpty()
        val multiple = onboardingPages[page]?.multi == true || page in 17..19
        selected[page] = if (!multiple) setOf(id) else if (id in current) current - id else current + id
    }

    fun goBack() {
        if (page == 2) onBack()
        else if (page == 15) page = 13
        else if (page == 17) page = 15
        else if (page == 22) page = 20
        else page--
    }

    fun canAdvance(): Boolean = when (page) {
        in listOf(2, 3, 4, 5, 6, 7, 10, 11, 13) -> selected[page].orEmpty().isNotEmpty()
        15 -> name.isNotBlank()
        20 -> email.isNotBlank() && email.contains("@")
        else -> true
    }

    fun advance() {
        if (!canAdvance()) return
        scope.launch {
            when (page) {
                15 -> viewModel.saveAnswer(page, "user_name", name.trim())
                20 -> viewModel.saveAnswer(page, "email", email.trim())
                else -> viewModel.saveAnswer(page, "answer", selected[page].orEmpty().joinToString(","))
            }
            if (page == 23) {
                onComplete()
            } else if (page == 13) {
                page = 15
            } else if (page == 15) {
                page = 17
            } else if (page == 20) {
                page = 22
            } else {
                page++
            }
        }
    }

    BackHandler(page > 2) { goBack() }

    val stepState = OnboardingStepState(
        selected = selected[page].orEmpty(),
        onToggle = ::toggle,
        search = search,
        onSearch = { search = it },
        name = name,
        onName = { name = it },
        email = email,
        onEmail = { email = it }
    )

    Box(Modifier.fillMaxSize().background(Ink)) {
        Column(Modifier.fillMaxSize()) {
            val pageContentModifier = if (usesOwnScrollableLayout) {
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
            } else {
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
            }
            Column(
                modifier = pageContentModifier,
                horizontalAlignment = if (onboardingPages.getValue(page).center) Alignment.CenterHorizontally else Alignment.Start
            ) {
                if (!usesOwnScrollableLayout) {
                    Spacer(Modifier.height(if (page == 3) 18.dp else 20.dp))
                }
                OnboardingPage(
                    page = page,
                    state = stepState,
                    onBack = ::goBack,
                    onAdvance = ::advance
                )
                if (!usesOwnScrollableLayout) {
                    Spacer(Modifier.height(108.dp))
                }
            }
        }
        if (page != 20) {
            ContinueButtonBar(
                enabled = canAdvance(),
                onClick = ::advance,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

}

@androidx.compose.ui.tooling.preview.Preview(name = "Onboarding flow", widthDp = 393, heightDp = 852)
@Composable
private fun OnboardingFlowPreview() =
    com.nanova.language.meliya.presentation.preview.OnboardingPreviewContent(2)

@Composable
internal fun OnboardingPage(
    page: Int,
    state: OnboardingStepState,
    onBack: () -> Unit = {},
    onAdvance: () -> Unit = {}
) {
    when (page) {
        2 -> NativeLanguageScreen(state)
        3 -> AgeSelectionScreen(state)
        4 -> GenderScreen(state)
        5 -> LearningGoalScreen(state)
        6 -> CurrentLevelScreen(state)
        7 -> TargetLevelScreen(state)
        8 -> LearningExperienceScreen(state)
        9 -> StudyMethodScreen(state)
        10 -> LastStudiedScreen(state)
        11 -> UsageContextScreen(state)
        12 -> InterestsScreen(state)
        13 -> UpcomingEventScreen(state)
        15 -> LearnerNameScreen(state)
        17 -> VocabularyA1Screen(state)
        18 -> VocabularyB1Screen(state)
        19 -> VocabularyC1Screen(state)
        20 -> VocabularyResultScreen(
            state = state,
            onBack = onBack,
            onContinue = onAdvance
        )
        22 -> PersonalizedPlanScreen(
            state = state,
            onBack = onBack,
            onContinue = onAdvance
        )
        23 -> SuperiorExperienceScreen(state)
    }
}
