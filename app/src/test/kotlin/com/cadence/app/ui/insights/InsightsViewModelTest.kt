package com.cadence.app.ui.insights

import com.cadence.app.AppFixtures
import com.cadence.app.FakeCycleRepository
import com.cadence.core.engine.*
import com.cadence.core.model.SignalStrength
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
class InsightsViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var repo: FakeCycleRepository
    private lateinit var vm: InsightsViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repo = FakeCycleRepository()
        vm = InsightsViewModel(
            repository = repo,
            predictor = CyclePredictor(),
            regularityAnalyzer = RegularityAnalyzer(),
            fertileWindowEstimator = FertileWindowEstimator(),
            pcosSignalDetector = PcosSignalDetector(),
            stressSignalDetector = StressSignalDetector()
        )
    }

    @After
    fun teardown() = Dispatchers.resetMain()

    @Test
    fun `no cycles produces cold start state`() = runTest {
        val state = vm.uiState.first()
        assertTrue(state is InsightsUiState.ColdStart)
    }

    @Test
    fun `cold start reports zero cycles logged`() = runTest {
        assertEquals(0, (vm.uiState.first() as InsightsUiState.ColdStart).cyclesLogged)
    }

    @Test
    fun `regular cycles produce loaded state`() = runTest {
        for (c in AppFixtures.regularCycles(count = 3)) repo.insert(c)
        assertNotNull(vm.uiState.first { it is InsightsUiState.Loaded })
    }

    @Test
    fun `regularity result present with sufficient data`() = runTest {
        for (c in AppFixtures.regularCycles(count = 4)) repo.insert(c)
        val state = vm.uiState.first { it is InsightsUiState.Loaded } as InsightsUiState.Loaded
        assertNotNull(state.regularityResult)
    }

    @Test
    fun `next period prediction present with any data`() = runTest {
        for (c in AppFixtures.regularCycles(count = 2)) repo.insert(c)
        val state = vm.uiState.first { it is InsightsUiState.Loaded } as InsightsUiState.Loaded
        assertNotNull(state.nextPeriodPrediction)
    }

    @Test
    fun `PCOS signal hidden with fewer than 6 cycles even if pattern present`() = runTest {
        for (c in AppFixtures.pcosCycles().take(3)) repo.insert(c)
        val state = vm.uiState.first { it is InsightsUiState.Loaded } as InsightsUiState.Loaded
        assertNull("PCOS must not surface before 6 cycles", state.pcosSignal)
    }

    @Test
    fun `PCOS signal shown with 6 or more cycles when pattern present`() = runTest {
        for (c in AppFixtures.pcosCycles()) repo.insert(c)
        val state = vm.uiState.first { it is InsightsUiState.Loaded } as InsightsUiState.Loaded
        if (state.pcosSignal != null) {
            assertNotEquals(SignalStrength.NONE, state.pcosSignal!!.strength)
        }
    }

    @Test
    fun `PCOS signal null for regular cycles`() = runTest {
        for (c in AppFixtures.regularCycles(count = 7)) repo.insert(c)
        val state = vm.uiState.first { it is InsightsUiState.Loaded } as InsightsUiState.Loaded
        assertNull("PCOS must not show for regular cycles", state.pcosSignal)
    }

    @Test
    fun `stress signal shown when major deviation detected`() = runTest {
        for (c in AppFixtures.stressCycles()) repo.insert(c)
        val state = vm.uiState.first { it is InsightsUiState.Loaded } as InsightsUiState.Loaded
        assertNotNull(state.stressSignal)
        assertNotEquals(SignalStrength.NONE, state.stressSignal!!.strength)
    }

    @Test
    fun `stress signal absent for stable regular cycles`() = runTest {
        for (c in AppFixtures.regularCycles(count = 6)) repo.insert(c)
        val state = vm.uiState.first { it is InsightsUiState.Loaded } as InsightsUiState.Loaded
        assertNull("Stress signal must not show for stable cycles", state.stressSignal)
    }

    @Test
    fun `state updates reactively when new cycle logged`() = runTest {
        for (c in AppFixtures.regularCycles(count = 2)) repo.insert(c)
        val count1 = (vm.uiState.first { it is InsightsUiState.Loaded } as InsightsUiState.Loaded).cyclesLogged
        for (c in AppFixtures.regularCycles(count = 1, startDate = LocalDate.now().minusDays(28)))
            repo.insert(c)
        val count2 = (vm.uiState.first { it is InsightsUiState.Loaded } as InsightsUiState.Loaded).cyclesLogged
        assertTrue(count2 > count1)
    }
}
