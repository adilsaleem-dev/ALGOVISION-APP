package com.algovision.app.domain.algorithms.searching

import com.algovision.app.domain.engine.ExecutionRecorder
import com.algovision.app.domain.model.ExecutionResult
import com.algovision.app.domain.model.StructureSnapshot.ArraySnapshot
import com.algovision.app.domain.model.VisualizationEvent

object SearchingAlgorithms {

    enum class Algorithm {
        LINEAR_SEARCH,
        BINARY_SEARCH
    }

    fun execute(
        algorithm: Algorithm,
        input: List<Int>,
        target: Int
    ): ExecutionResult {
        val recorder = ExecutionRecorder()
        val arr = if (algorithm == Algorithm.BINARY_SEARCH) input.sorted() else input

        recorder.record(
            codeLine = 1,
            event = VisualizationEvent.Info("Initialized ${algorithm.name.lowercase().replace('_', ' ')}"),
            snapshot = ArraySnapshot(elements = arr, targetValue = target),
            variables = mapOf("n" to arr.size.toString(), "target" to target.toString()),
            explanation = if (algorithm == Algorithm.BINARY_SEARCH && input != arr) {
                "Binary Search requires a sorted array. Sorted input to $arr; searching for $target."
            } else {
                "Searching for target=$target in array of ${arr.size} element(s)."
            }
        )

        if (arr.isEmpty()) {
            recorder.record(
                codeLine = 2,
                event = VisualizationEvent.SearchNotFound(target.toString()),
                snapshot = ArraySnapshot(emptyList(), targetValue = target),
                variables = mapOf("result" to "-1"),
                explanation = "Array is empty; target $target not found."
            )
            return ExecutionResult(
                algorithmId = algorithm.name.lowercase(),
                title = if (algorithm == Algorithm.LINEAR_SEARCH) "Linear Search" else "Binary Search",
                cppCode = cppCodeFor(algorithm),
                steps = recorder.build()
            )
        }

        when (algorithm) {
            Algorithm.LINEAR_SEARCH -> {
                var found = false
                for (i in arr.indices) {
                    recorder.record(
                        codeLine = 3,
                        event = VisualizationEvent.CompareNodes(arr[i].toString(), target.toString()),
                        snapshot = ArraySnapshot(arr, comparingIndices = setOf(i), targetValue = target),
                        variables = mapOf("i" to i.toString(), "arr[i]" to arr[i].toString(), "target" to target.toString()),
                        explanation = "Checking index $i: comparing arr[$i]=${arr[i]} with target=$target."
                    )
                    if (arr[i] == target) {
                        found = true
                        recorder.record(
                            codeLine = 4,
                            event = VisualizationEvent.SearchFound(target.toString(), "index $i"),
                            snapshot = ArraySnapshot(arr, foundIndex = i, targetValue = target),
                            variables = mapOf("foundIndex" to i.toString()),
                            explanation = "Match found! Target $target is at index $i."
                        )
                        break
                    }
                }
                if (!found) {
                    recorder.record(
                        codeLine = 6,
                        event = VisualizationEvent.SearchNotFound(target.toString()),
                        snapshot = ArraySnapshot(arr, targetValue = target),
                        variables = mapOf("result" to "-1"),
                        explanation = "Scanned all ${arr.size} elements; $target was not found."
                    )
                }
            }

            Algorithm.BINARY_SEARCH -> {
                var low = 0
                var high = arr.lastIndex
                var found = false
                while (low <= high) {
                    val mid = low + (high - low) / 2
                    recorder.record(
                        codeLine = 4,
                        event = VisualizationEvent.HighlightRange(low, high),
                        snapshot = ArraySnapshot(arr, lowIndex = low, highIndex = high, midIndex = mid, activeRange = low..high, targetValue = target),
                        variables = mapOf("low" to low.toString(), "high" to high.toString(), "mid" to mid.toString(), "arr[mid]" to arr[mid].toString(), "target" to target.toString()),
                        explanation = "Search range [$low..$high], mid=$mid (arr[mid]=${arr[mid]})."
                    )
                    recorder.record(
                        codeLine = 5,
                        event = VisualizationEvent.CompareNodes(arr[mid].toString(), target.toString()),
                        snapshot = ArraySnapshot(arr, comparingIndices = setOf(mid), lowIndex = low, highIndex = high, midIndex = mid, activeRange = low..high, targetValue = target),
                        variables = mapOf("arr[mid]" to arr[mid].toString(), "target" to target.toString()),
                        explanation = "Comparing arr[$mid]=${arr[mid]} with target=$target."
                    )
                    when {
                        arr[mid] == target -> {
                            found = true
                            recorder.record(
                                codeLine = 5,
                                event = VisualizationEvent.SearchFound(target.toString(), "index $mid"),
                                snapshot = ArraySnapshot(arr, foundIndex = mid, lowIndex = low, highIndex = high, midIndex = mid, targetValue = target),
                                variables = mapOf("foundIndex" to mid.toString()),
                                explanation = "Found target $target at mid=$mid!"
                            )
                            break
                        }
                        arr[mid] < target -> {
                            low = mid + 1
                            recorder.record(
                                codeLine = 6,
                                event = VisualizationEvent.Info("Eliminated left half; low -> $low"),
                                snapshot = ArraySnapshot(arr, lowIndex = low, highIndex = high, activeRange = if (low <= high) low..high else null, targetValue = target),
                                variables = mapOf("low" to low.toString(), "high" to high.toString()),
                                explanation = "arr[$mid] < $target, so target must be in right half. Updated low = $low."
                            )
                        }
                        else -> {
                            high = mid - 1
                            recorder.record(
                                codeLine = 7,
                                event = VisualizationEvent.Info("Eliminated right half; high -> $high"),
                                snapshot = ArraySnapshot(arr, lowIndex = low, highIndex = high, activeRange = if (low <= high) low..high else null, targetValue = target),
                                variables = mapOf("low" to low.toString(), "high" to high.toString()),
                                explanation = "arr[$mid] > $target, so target must be in left half. Updated high = $high."
                            )
                        }
                    }
                }
                if (!found) {
                    recorder.record(
                        codeLine = 9,
                        event = VisualizationEvent.SearchNotFound(target.toString()),
                        snapshot = ArraySnapshot(arr, lowIndex = low, highIndex = high, targetValue = target),
                        variables = mapOf("low" to low.toString(), "high" to high.toString(), "result" to "-1"),
                        explanation = "Search space exhausted (low=$low > high=$high). Target $target not found."
                    )
                }
            }
        }

        return ExecutionResult(
            algorithmId = algorithm.name.lowercase(),
            title = if (algorithm == Algorithm.LINEAR_SEARCH) "Linear Search" else "Binary Search",
            cppCode = cppCodeFor(algorithm),
            steps = recorder.build()
        )
    }

    private fun cppCodeFor(algorithm: Algorithm): List<String> = when (algorithm) {
        Algorithm.LINEAR_SEARCH -> listOf(
            "int linearSearch(const vector<int>& arr, int target) {",
            "    for (int i = 0; i < arr.size(); ++i) {",
            "        if (arr[i] == target)",
            "            return i;",
            "    }",
            "    return -1;",
            "}"
        )
        Algorithm.BINARY_SEARCH -> listOf(
            "int binarySearch(const vector<int>& arr, int target) {",
            "    int low = 0, high = arr.size() - 1;",
            "    while (low <= high) {",
            "        int mid = low + (high - low) / 2;",
            "        if (arr[mid] == target) return mid;",
            "        else if (arr[mid] < target) low = mid + 1;",
            "        else high = mid - 1;",
            "    }",
            "    return -1;",
            "}"
        )
    }
}
