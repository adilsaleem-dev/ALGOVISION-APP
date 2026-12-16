package com.algovision.app.domain.algorithms.sorting

import com.algovision.app.domain.engine.ExecutionRecorder
import com.algovision.app.domain.model.ExecutionResult
import com.algovision.app.domain.model.StructureSnapshot.ArraySnapshot
import com.algovision.app.domain.model.VisualizationEvent

object SortingAlgorithms {

    enum class Algorithm {
        BUBBLE_SORT,
        SELECTION_SORT,
        INSERTION_SORT,
        MERGE_SORT,
        QUICK_SORT,
        HEAP_SORT
    }

    fun execute(algorithm: Algorithm, input: List<Int>): ExecutionResult {
        val recorder = ExecutionRecorder()
        val arr = input.toMutableList()
        val sorted = mutableSetOf<Int>()

        recorder.record(
            codeLine = 1,
            event = VisualizationEvent.Info("Initialized array (${arr.size} elements)"),
            snapshot = ArraySnapshot(elements = arr.toList()),
            variables = mapOf("n" to arr.size.toString(), "arr" to arr.toString()),
            explanation = "Starting ${algorithm.name.lowercase().replace('_', ' ')} on ${arr.size} element(s)."
        )

        if (arr.size <= 1) {
            if (arr.size == 1) sorted.add(0)
            recorder.record(
                codeLine = 2,
                event = VisualizationEvent.Info("Array already sorted"),
                snapshot = ArraySnapshot(elements = arr.toList(), sortedIndices = sorted.toSet()),
                variables = mapOf("n" to arr.size.toString()),
                explanation = "An array of size ${arr.size} is trivially sorted."
            )
            return ExecutionResult(
                algorithmId = algorithm.name.lowercase(),
                title = algorithm.name.lowercase().replace('_', ' ').split(' ').joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } },
                cppCode = cppCodeFor(algorithm),
                steps = recorder.build()
            )
        }

        when (algorithm) {
            Algorithm.BUBBLE_SORT -> {
                val n = arr.size
                for (i in 0 until n - 1) {
                    var swappedAny = false
                    for (j in 0 until n - i - 1) {
                        recorder.record(
                            codeLine = 4,
                            event = VisualizationEvent.CompareNodes(arr[j].toString(), arr[j + 1].toString()),
                            snapshot = ArraySnapshot(arr.toList(), comparingIndices = setOf(j, j + 1), sortedIndices = sorted.toSet()),
                            variables = mapOf("i" to i.toString(), "j" to j.toString(), "arr[j]" to arr[j].toString(), "arr[j+1]" to arr[j + 1].toString()),
                            explanation = "Comparing arr[$j]=${arr[j]} and arr[${j + 1}]=${arr[j + 1]}."
                        )
                        if (arr[j] > arr[j + 1]) {
                            val tmp = arr[j]; arr[j] = arr[j + 1]; arr[j + 1] = tmp
                            swappedAny = true
                            recorder.record(
                                codeLine = 5,
                                event = VisualizationEvent.SwapElements(j, j + 1),
                                snapshot = ArraySnapshot(arr.toList(), swappedIndices = setOf(j, j + 1), sortedIndices = sorted.toSet()),
                                variables = mapOf("swapped" to "$j <-> ${j + 1}", "arr" to arr.toString()),
                                explanation = "${arr[j + 1]} > ${arr[j]}, so swapped indices $j and ${j + 1}."
                            )
                        }
                    }
                    sorted.add(n - i - 1)
                    recorder.record(
                        codeLine = 7,
                        event = VisualizationEvent.MarkSorted(n - i - 1),
                        snapshot = ArraySnapshot(arr.toList(), sortedIndices = sorted.toSet()),
                        variables = mapOf("pass" to i.toString(), "lockedIndex" to (n - i - 1).toString()),
                        explanation = "Pass $i complete: ${arr[n - i - 1]} is now in its final sorted position."
                    )
                    if (!swappedAny) {
                        for (k in 0 until n - i - 1) sorted.add(k)
                        break
                    }
                }
                sorted.addAll(arr.indices)
            }

            Algorithm.SELECTION_SORT -> {
                val n = arr.size
                for (i in 0 until n - 1) {
                    var minIdx = i
                    for (j in i + 1 until n) {
                        recorder.record(
                            codeLine = 5,
                            event = VisualizationEvent.CompareNodes(arr[j].toString(), arr[minIdx].toString()),
                            snapshot = ArraySnapshot(arr.toList(), comparingIndices = setOf(j, minIdx), sortedIndices = sorted.toSet()),
                            variables = mapOf("i" to i.toString(), "j" to j.toString(), "minIdx" to minIdx.toString(), "arr[minIdx]" to arr[minIdx].toString()),
                            explanation = "Scanning for minimum: comparing arr[$j]=${arr[j]} with current min arr[$minIdx]=${arr[minIdx]}."
                        )
                        if (arr[j] < arr[minIdx]) minIdx = j
                    }
                    if (minIdx != i) {
                        val tmp = arr[i]; arr[i] = arr[minIdx]; arr[minIdx] = tmp
                        recorder.record(
                            codeLine = 7,
                            event = VisualizationEvent.SwapElements(i, minIdx),
                            snapshot = ArraySnapshot(arr.toList(), swappedIndices = setOf(i, minIdx), sortedIndices = sorted.toSet()),
                            variables = mapOf("i" to i.toString(), "minIdx" to minIdx.toString()),
                            explanation = "Placed minimum ${arr[i]} at index $i by swapping with index $minIdx."
                        )
                    }
                    sorted.add(i)
                }
                sorted.add(n - 1)
            }

            Algorithm.INSERTION_SORT -> {
                sorted.add(0)
                for (i in 1 until arr.size) {
                    val key = arr[i]
                    var j = i - 1
                    recorder.record(
                        codeLine = 3,
                        event = VisualizationEvent.VisitNode("key=$key (idx $i)"),
                        snapshot = ArraySnapshot(arr.toList(), comparingIndices = setOf(i), sortedIndices = sorted.toSet()),
                        variables = mapOf("i" to i.toString(), "key" to key.toString(), "j" to j.toString()),
                        explanation = "Selected key=$key at index $i to insert into sorted prefix [0..${i - 1}]."
                    )
                    while (j >= 0 && arr[j] > key) {
                        recorder.record(
                            codeLine = 5,
                            event = VisualizationEvent.CompareNodes(arr[j].toString(), key.toString()),
                            snapshot = ArraySnapshot(arr.toList(), comparingIndices = setOf(j, j + 1), sortedIndices = sorted.toSet()),
                            variables = mapOf("j" to j.toString(), "arr[j]" to arr[j].toString(), "key" to key.toString()),
                            explanation = "arr[$j]=${arr[j]} > key=$key; shifting ${arr[j]} right to index ${j + 1}."
                        )
                        arr[j + 1] = arr[j]
                        j--
                    }
                    arr[j + 1] = key
                    sorted.add(i)
                    recorder.record(
                        codeLine = 7,
                        event = VisualizationEvent.InsertNode(key.toString(), "index ${j + 1}"),
                        snapshot = ArraySnapshot(arr.toList(), swappedIndices = setOf(j + 1), sortedIndices = sorted.toSet()),
                        variables = mapOf("insertedAt" to (j + 1).toString(), "key" to key.toString()),
                        explanation = "Inserted key=$key at index ${j + 1}. Prefix [0..$i] is now sorted."
                    )
                }
            }

            Algorithm.MERGE_SORT -> {
                fun merge(l: Int, m: Int, r: Int) {
                    val left = arr.subList(l, m + 1).toList()
                    val right = arr.subList(m + 1, r + 1).toList()
                    var i = 0; var j = 0; var k = l
                    while (i < left.size && j < right.size) {
                        recorder.record(
                            codeLine = 8,
                            event = VisualizationEvent.CompareNodes(left[i].toString(), right[j].toString()),
                            snapshot = ArraySnapshot(arr.toList(), comparingIndices = setOf(k), activeRange = l..r, subArrayValues = left + right),
                            variables = mapOf("l" to l.toString(), "m" to m.toString(), "r" to r.toString(), "left[i]" to left[i].toString(), "right[j]" to right[j].toString()),
                            explanation = "Merging [$l..$m] and [${m + 1}..$r]: comparing ${left[i]} and ${right[j]}."
                        )
                        if (left[i] <= right[j]) {
                            arr[k++] = left[i++]
                        } else {
                            arr[k++] = right[j++]
                        }
                    }
                    while (i < left.size) arr[k++] = left[i++]
                    while (j < right.size) arr[k++] = right[j++]
                    recorder.record(
                        codeLine = 11,
                        event = VisualizationEvent.HighlightRange(l, r),
                        snapshot = ArraySnapshot(arr.toList(), activeRange = l..r),
                        variables = mapOf("merged" to "[$l..$r]", "arr" to arr.subList(l, r + 1).toString()),
                        explanation = "Merged subarray [$l..$r] -> ${arr.subList(l, r + 1)}."
                    )
                }

                fun mergeSortRec(l: Int, r: Int) {
                    recorder.pushCall("mergeSort", "l=$l, r=$r")
                    recorder.record(
                        codeLine = 2,
                        event = VisualizationEvent.RecursiveCall("mergeSort", "l=$l, r=$r"),
                        snapshot = ArraySnapshot(arr.toList(), activeRange = l..r),
                        variables = mapOf("l" to l.toString(), "r" to r.toString()),
                        explanation = "Dividing range [$l..$r]."
                    )
                    if (l < r) {
                        val m = l + (r - l) / 2
                        mergeSortRec(l, m)
                        mergeSortRec(m + 1, r)
                        merge(l, m, r)
                    }
                    recorder.popCall("void")
                }
                mergeSortRec(0, arr.lastIndex)
                sorted.addAll(arr.indices)
            }

            Algorithm.QUICK_SORT -> {
                fun partition(low: Int, high: Int): Int {
                    val pivot = arr[high]
                    var i = low - 1
                    recorder.record(
                        codeLine = 6,
                        event = VisualizationEvent.VisitNode("pivot=$pivot (idx $high)"),
                        snapshot = ArraySnapshot(arr.toList(), pivotIndex = high, activeRange = low..high, sortedIndices = sorted.toSet()),
                        variables = mapOf("low" to low.toString(), "high" to high.toString(), "pivot" to pivot.toString()),
                        explanation = "Partitioning [$low..$high] around pivot arr[$high]=$pivot."
                    )
                    for (j in low until high) {
                        recorder.record(
                            codeLine = 8,
                            event = VisualizationEvent.CompareNodes(arr[j].toString(), pivot.toString()),
                            snapshot = ArraySnapshot(arr.toList(), comparingIndices = setOf(j, high), pivotIndex = high, activeRange = low..high, sortedIndices = sorted.toSet()),
                            variables = mapOf("j" to j.toString(), "i" to i.toString(), "arr[j]" to arr[j].toString(), "pivot" to pivot.toString()),
                            explanation = "Comparing arr[$j]=${arr[j]} with pivot=$pivot."
                        )
                        if (arr[j] <= pivot) {
                            i++
                            if (i != j) {
                                val tmp = arr[i]; arr[i] = arr[j]; arr[j] = tmp
                                recorder.record(
                                    codeLine = 9,
                                    event = VisualizationEvent.SwapElements(i, j),
                                    snapshot = ArraySnapshot(arr.toList(), swappedIndices = setOf(i, j), pivotIndex = high, activeRange = low..high, sortedIndices = sorted.toSet()),
                                    variables = mapOf("i" to i.toString(), "j" to j.toString()),
                                    explanation = "arr[$j] <= pivot, swapped index $i and $j."
                                )
                            }
                        }
                    }
                    val tmp = arr[i + 1]; arr[i + 1] = arr[high]; arr[high] = tmp
                    sorted.add(i + 1)
                    recorder.record(
                        codeLine = 11,
                        event = VisualizationEvent.SwapElements(i + 1, high),
                        snapshot = ArraySnapshot(arr.toList(), swappedIndices = setOf(i + 1, high), pivotIndex = i + 1, sortedIndices = sorted.toSet()),
                        variables = mapOf("pivotFinalIdx" to (i + 1).toString()),
                        explanation = "Placed pivot $pivot at its final sorted position ${i + 1}."
                    )
                    return i + 1
                }

                fun quickSortRec(low: Int, high: Int) {
                    recorder.pushCall("quickSort", "low=$low, high=$high")
                    if (low < high) {
                        val pi = partition(low, high)
                        quickSortRec(low, pi - 1)
                        quickSortRec(pi + 1, high)
                    } else if (low == high && low in arr.indices) {
                        sorted.add(low)
                    }
                    recorder.popCall("void")
                }
                quickSortRec(0, arr.lastIndex)
                sorted.addAll(arr.indices)
            }

            Algorithm.HEAP_SORT -> {
                fun heapify(n: Int, i: Int) {
                    var largest = i
                    val l = 2 * i + 1
                    val r = 2 * i + 2
                    if (l < n && arr[l] > arr[largest]) largest = l
                    if (r < n && arr[r] > arr[largest]) largest = r
                    if (largest != i) {
                        val tmp = arr[i]; arr[i] = arr[largest]; arr[largest] = tmp
                        recorder.record(
                            codeLine = 6,
                            event = VisualizationEvent.SwapElements(i, largest),
                            snapshot = ArraySnapshot(arr.toList(), swappedIndices = setOf(i, largest), sortedIndices = sorted.toSet()),
                            variables = mapOf("heapSize" to n.toString(), "swapped" to "$i <-> $largest"),
                            explanation = "Heapify: swapped arr[$i] and arr[$largest] within active heap size $n."
                        )
                        heapify(n, largest)
                    }
                }
                val n = arr.size
                for (i in n / 2 - 1 downTo 0) heapify(n, i)
                for (i in n - 1 downTo 1) {
                    val tmp = arr[0]; arr[0] = arr[i]; arr[i] = tmp
                    sorted.add(i)
                    recorder.record(
                        codeLine = 9,
                        event = VisualizationEvent.SwapElements(0, i),
                        snapshot = ArraySnapshot(arr.toList(), swappedIndices = setOf(0, i), sortedIndices = sorted.toSet()),
                        variables = mapOf("extracted" to arr[i].toString(), "sortedIndex" to i.toString()),
                        explanation = "Extracted max ${arr[i]} to index $i and restored max-heap on [0..${i - 1}]."
                    )
                    heapify(i, 0)
                }
                sorted.add(0)
            }
        }

        recorder.record(
            codeLine = cppCodeFor(algorithm).size,
            event = VisualizationEvent.Info("Array sorted"),
            snapshot = ArraySnapshot(arr.toList(), sortedIndices = arr.indices.toSet()),
            variables = mapOf("sorted" to arr.toString()),
            explanation = "Sorting complete! Final sorted array: $arr."
        )

        return ExecutionResult(
            algorithmId = algorithm.name.lowercase(),
            title = algorithm.name.lowercase().replace('_', ' ').split(' ').joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } },
            cppCode = cppCodeFor(algorithm),
            steps = recorder.build()
        )
    }

    private fun cppCodeFor(algorithm: Algorithm): List<String> = when (algorithm) {
        Algorithm.BUBBLE_SORT -> listOf(
            "void bubbleSort(vector<int>& arr) {",
            "    int n = arr.size();",
            "    for (int i = 0; i < n - 1; ++i) {",
            "        for (int j = 0; j < n - i - 1; ++j) {",
            "            if (arr[j] > arr[j + 1]) swap(arr[j], arr[j + 1]);",
            "        }",
            "        // arr[n - i - 1] is now sorted",
            "    }",
            "}"
        )
        Algorithm.SELECTION_SORT -> listOf(
            "void selectionSort(vector<int>& arr) {",
            "    int n = arr.size();",
            "    for (int i = 0; i < n - 1; ++i) {",
            "        int minIdx = i;",
            "        for (int j = i + 1; j < n; ++j)",
            "            if (arr[j] < arr[minIdx]) minIdx = j;",
            "        swap(arr[i], arr[minIdx]);",
            "    }",
            "}"
        )
        Algorithm.INSERTION_SORT -> listOf(
            "void insertionSort(vector<int>& arr) {",
            "    for (int i = 1; i < arr.size(); ++i) {",
            "        int key = arr[i], j = i - 1;",
            "        while (j >= 0 && arr[j] > key) {",
            "            arr[j + 1] = arr[j]; j--;",
            "        }",
            "        arr[j + 1] = key;",
            "    }",
            "}"
        )
        Algorithm.MERGE_SORT -> listOf(
            "void mergeSort(vector<int>& arr, int l, int r) {",
            "    if (l >= r) return;",
            "    int m = l + (r - l) / 2;",
            "    mergeSort(arr, l, m);",
            "    mergeSort(arr, m + 1, r);",
            "    merge(arr, l, m, r);",
            "}",
            "// Inside merge: compare left[i] and right[j]",
            "// Copy remaining elements",
            "// Subarray [l..r] is merged",
            "// Return to caller"
        )
        Algorithm.QUICK_SORT -> listOf(
            "void quickSort(vector<int>& arr, int low, int high) {",
            "    if (low < high) {",
            "        int pi = partition(arr, low, high);",
            "        quickSort(arr, low, pi - 1);",
            "        quickSort(arr, pi + 1, high);",
            "    }",
            "    // Pivot = arr[high]",
            "    // Compare arr[j] <= pivot",
            "    // Swap arr[i] and arr[j]",
            "    // Place pivot at i + 1",
            "}"
        )
        Algorithm.HEAP_SORT -> listOf(
            "void heapSort(vector<int>& arr) {",
            "    int n = arr.size();",
            "    for (int i = n / 2 - 1; i >= 0; --i) heapify(arr, n, i);",
            "    for (int i = n - 1; i > 0; --i) {",
            "        swap(arr[0], arr[i]);",
            "        heapify(arr, i, 0);",
            "    }",
            "    // Max element placed at sorted index",
            "}"
        )
    }
}
