package com.cadence.app.ui.home

import com.cadence.app.AppFixtures
import com.cadence.app.FakeCycleRepository
import com.cadence.core.engine.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var repo: FakeCycleRepository
    private lateinit var vm: HomeViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repo = FakeCycleRepository()
        vm = HomeViewModel(
            repository = repo,
            predictor = CyclePredictor(),
            regularityAnalyzer = RegularityAnalyzer(),
            fertileWindowEstimator = FertileWindowEstimator()
        )
    }

    @After
    fun teardown() = Dispatchers.resetMain()

    @Test
    fun `empty history produces cold start state`() = runTest {
        val state = vm.uiState.first()
        assertTrue(state is HomeUiState.ColdStart)
    }

    @Test
    fun `cold start shows zero cycles logged`() = runTest {
        val state = vm.uiState.first() as HomeUiState.ColdStart
        assertEquals(0, state.cyclesLogged)
    }

    @Test
    fun `regular cycle history produces loaded state`() = runTest {
        for (c in AppFixtures.regularCycles(count = 3)) repo.insert(c)
        val state = vm.uiState.first { it is HomeUiState.Loaded }
        assertNotNull(state)
    }

    @Test
    fun `loaded state contains a next period prediction`() = runTest {
        for (c in AppFixtures.regularCycles(count = 3, startDate = LocalDate.now().minusDays(84)))
            repo.insert(c)
        val state = vm.uiState.first { it is HomeUiState.Loaded } as HomeUiState.Loaded
        assertNotNull(state.nextPeriodPrediction)
    }

    @Test
    fun `loaded state contains current cycle day`() = runTest {
        for (c in AppFixtures.regularCycles(count = 3, startDate = LocalDate.now().minusDays(84)))
            repo.insert(c)
        val state = vm.uiState.first { it is HomeUiState.Loaded } as HomeUiState.Loaded
        assertTrue("Current cycle day must be >= 1", state.currentCycleDay >= 1)
    }

    @Test
    fun `prediction is the visual hero — center date is present`() = runTest {
        for (c in AppFixtures.regularCycles(count = 3, startDate = LocalDate.now().minusDays(84)))
            repo.insert(c)
        val state = vm.uiState.first { it is HomeUiState.Loaded } as HomeUiState.Loaded
        assertNotNull(state.nextPeriodPrediction?.centerDate)
    }

    @Test
    fun `state updates when new cycle is inserted`() = runTest {
        val state1 = vm.uiState.first()
        assertTrue(state1 is HomeUiState.ColdStart)
        for (c in AppFixtures.regularCycles(count = 3, startDate = LocalDate.now().minusDays(84)))
            repo.insert(c)
        val state2 = vm.uiState.first { it is HomeUiState.Loaded }
        assertNotNull(state2)
    }

    @Test
    fun `fertile window present when prediction has sufficient confidence`() = runTest {
        for (c in AppFixtures.regularCycles(count = 6, startDate = LocalDate.now().minusDays(168)))
            repo.insert(c)
        val state = vm.uiState.first { it is HomeUiState.Loaded } as HomeUiState.Loaded
        assertNotNull(state.fertileWindow)
    }
}
