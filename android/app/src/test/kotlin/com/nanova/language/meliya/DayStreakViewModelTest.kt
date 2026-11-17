package com.nanova.language.meliya

import com.nanova.language.meliya.domain.model.StreakSummary
import com.nanova.language.meliya.domain.repository.DayStreakRepository
import com.nanova.language.meliya.domain.usecase.ObserveDayStreakUseCase
import com.nanova.language.meliya.presentation.screens.streak.DayStreakViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class DayStreakViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val today = LocalDate.now()
    private val fakeRepository = FakeDayStreakRepository(
        StreakSummary(5, 3, setOf(today, today.minusDays(1), today.minusDays(2)))
    )

    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    private fun createViewModel() = DayStreakViewModel(ObserveDayStreakUseCase(fakeRepository))

    @Test
    fun rendersRepositoryStreakAndCurrentMonthCalendar() = runTest {
        val viewModel = createViewModel()
        dispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.value
        assertEquals(5, state.streakCount)
        assertEquals(3, state.gemsCount)
        assertEquals(YearMonth.now().lengthOfMonth(), state.days.count { it.dayNumber > 0 })
        assertTrue(state.days.any { it.isToday })
        assertEquals(
            fakeRepository.summary.activeDates.count { YearMonth.from(it) == YearMonth.now() },
            state.days.count { it.isStreakDay }
        )
        assertFalse(state.isLoading)
    }

    @Test
    fun bannerDismissalAndCalendarNavigationWork() = runTest {
        val viewModel = createViewModel()
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.dismissWidgetBanner()
        viewModel.previousMonth()
        val previousMonth = YearMonth.now().minusMonths(1)
        val state = viewModel.uiState.value
        assertFalse(state.isWidgetBannerVisible)
        assertEquals(previousMonth.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy", java.util.Locale.ENGLISH)), state.currentMonthName)
        assertEquals(previousMonth.lengthOfMonth(), state.days.count { it.dayNumber > 0 })
        assertFalse(state.days.any { it.isToday })
    }

    @Test
    fun cannotNavigateCalendarIntoFutureMonths() = runTest {
        val viewModel = createViewModel()
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.nextMonth()
        assertEquals(YearMonth.now(), YearMonth.now().plusMonths(viewModel.uiState.value.monthOffset.toLong()))
    }
}

private class FakeDayStreakRepository(val summary: StreakSummary) : DayStreakRepository {
    override fun observeStreak(): Flow<StreakSummary> = flowOf(summary)
}
