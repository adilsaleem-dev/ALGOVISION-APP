package com.algovision.app

import com.algovision.app.domain.algorithms.sorting.SortingAlgorithms
import com.algovision.app.presentation.viewmodels.VisualizerViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExecutionEngineAndViewModelTest {

    @Test
    fun executionSteps_haveSequentialIndicesAndValidCodeLines() {
        val result = SortingAlgorithms.execute(SortingAlgorithms.Algorithm.BUBBLE_SORT, listOf(5, 2, 8, 1))
        assertTrue(result.steps.isNotEmpty())
        result.steps.forEachIndexed { idx, step ->
            assertEquals(idx, step.stepIndex)
            assertTrue("Invalid codeLine ${step.codeLine}", step.codeLine in 1..result.cppCode.size)
            assertTrue(step.explanation.isNotBlank())
        }
    }

    @Test
    fun visualizerViewModel_nextPreviousAndResetRestoreExactSnapshots() {
        val vm = VisualizerViewModel()
        vm.loadAlgorithm("bubble_sort")

        val initialState = vm.uiState.value
        assertEquals(0, initialState.currentIndex)
        assertFalse(initialState.canStepBack)
        assertTrue(initialState.canStepForward)

        vm.nextStep()
        vm.nextStep()
        assertEquals(2, vm.uiState.value.currentIndex)
        assertEquals(initialState.steps[2], vm.uiState.value.currentStep)

        vm.previousStep()
        assertEquals(1, vm.uiState.value.currentIndex)
        assertEquals(initialState.steps[1], vm.uiState.value.currentStep)

        vm.reset()
        assertEquals(0, vm.uiState.value.currentIndex)
        assertEquals(initialState.steps[0], vm.uiState.value.currentStep)
    }
}
