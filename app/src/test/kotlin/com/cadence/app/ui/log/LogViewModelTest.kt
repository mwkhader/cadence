package com.cadence.app.ui.log

import com.cadence.app.FakeCycleRepository
import com.cadence.core.model.CycleEntry
import com.cadence.core.model.FlowLevel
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
class LogViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var repo: FakeCycleRepository
    private lateinit var vm: LogViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repo = FakeCycleRepository()
        vm = LogViewModel(repository = repo)
    }

    @After
    fun teardown() = Dispatchers.resetMain()

    // --- Initial form state ---

    @Test
    fun `initial state has no flow level selected`() = runTest {
        val state = vm.formState.first()
        assertNull(state.flowLevel)
    }

    @Test
    fun `initial state has empty symptoms`() = runTest {
        val state = vm.formState.first()
        assertTrue(state.symptoms.isEmpty())
    }

    @Test
    fun `initial state is not saved`() = runTest {
        val state = vm.formState.first()
        assertFalse(state.isSaved)
    }

    // --- Form mutations ---

    @Test
    fun `selecting flow level updates state`() = runTest {
        vm.setFlowLevel(FlowLevel.HEAVY)
        val state = vm.formState.first()
        assertEquals(FlowLevel.HEAVY, state.flowLevel)
    }

    @Test
    fun `toggling a symptom adds it`() = runTest {
        vm.toggleSymptom(com.cadence.core.model.Symptom.CRAMPS)
        val state = vm.formState.first()
        assertTrue(state.symptoms.contains(com.cadence.core.model.Symptom.CRAMPS))
    }

    @Test
    fun `toggling the same symptom twice removes it`() = runTest {
        vm.toggleSymptom(com.cadence.core.model.Symptom.CRAMPS)
        vm.toggleSymptom(com.cadence.core.model.Symptom.CRAMPS)
        val state = vm.formState.first()
        assertFalse(state.symptoms.contains(com.cadence.core.model.Symptom.CRAMPS))
    }

    @Test
    fun `setting notes updates state`() = runTest {
        vm.setNotes("felt rough today")
        val state = vm.formState.first()
        assertEquals("felt rough today", state.notes)
    }

    // --- Save creates a cycle entry ---

    @Test
    fun `saving with flow level on a new period start inserts a cycle`() = runTest {
        val today = LocalDate.now()
        vm.setDate(today)
        vm.setFlowLevel(FlowLevel.MEDIUM)
        vm.save()

        val all = repo.getAll()
        assertEquals(1, all.size)
    }

    @Test
    fun `saved state is reflected after save`() = runTest {
        vm.setDate(LocalDate.now())
        vm.setFlowLevel(FlowLevel.LIGHT)
        vm.save()

        val state = vm.formState.first { it.isSaved }
        assertTrue(state.isSaved)
    }

    @Test
    fun `saving without flow level (no period) does not insert a cycle entry`() = runTest {
        vm.setDate(LocalDate.now())
        // No flow level set — this is a symptom/mood log, not a period start
        vm.save()

        val all = repo.getAll()
        assertTrue(all.isEmpty())
    }
}
