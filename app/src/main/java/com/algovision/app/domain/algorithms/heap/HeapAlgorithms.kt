package com.algovision.app.domain.algorithms.heap

import com.algovision.app.domain.engine.ExecutionRecorder
import com.algovision.app.domain.model.ExecutionResult
import com.algovision.app.domain.model.StructureSnapshot.HeapSnapshot
import com.algovision.app.domain.model.VisualizationEvent

object HeapAlgorithms {

    enum class Operation {
        INSERT,
        DELETE_ROOT,
        BUILD_HEAP,
        HEAP_SORT
    }

    fun execute(
        isMinHeap: Boolean,
        operation: Operation,
        initialElements: List<Int>,
        valueArg: Int = 5
    ): ExecutionResult {
        val recorder = ExecutionRecorder()
        val heap = initialElements.toMutableList()

        fun shouldSwap(parentVal: Int, childVal: Int): Boolean =
            if (isMinHeap) childVal < parentVal else childVal > parentVal

        fun heapifyUp(startIdx: Int) {
            var idx = startIdx
            while (idx > 0) {
                val parent = (idx - 1) / 2
                recorder.record(
                    codeLine = 5,
                    event = VisualizationEvent.CompareNodes(heap[parent].toString(), heap[idx].toString()),
                    snapshot = HeapSnapshot(isMinHeap, heap.toList(), comparingIndices = setOf(parent, idx)),
                    variables = mapOf("idx" to idx.toString(), "parent" to parent.toString(), "heap[idx]" to heap[idx].toString(), "heap[parent]" to heap[parent].toString()),
                    explanation = "Comparing child heap[$idx]=${heap[idx]} with parent heap[$parent]=${heap[parent]}."
                )
                if (shouldSwap(heap[parent], heap[idx])) {
                    val tmp = heap[parent]
                    heap[parent] = heap[idx]
                    heap[idx] = tmp
                    recorder.record(
                        codeLine = 6,
                        event = VisualizationEvent.SwapElements(parent, idx),
                        snapshot = HeapSnapshot(isMinHeap, heap.toList(), swappedIndices = setOf(parent, idx)),
                        variables = mapOf("swapped" to "$parent <-> $idx"),
                        explanation = "Heap property violated; swapped heap[$parent] and heap[$idx]. Continuing upward."
                    )
                    idx = parent
                } else {
                    break
                }
            }
        }

        fun heapifyDown(startIdx: Int, size: Int) {
            var idx = startIdx
            while (true) {
                val left = 2 * idx + 1
                val right = 2 * idx + 2
                var target = idx
                if (left < size) {
                    recorder.record(
                        codeLine = 5,
                        event = VisualizationEvent.CompareNodes(heap[target].toString(), heap[left].toString()),
                        snapshot = HeapSnapshot(isMinHeap, heap.toList(), comparingIndices = setOf(target, left), heapSize = size),
                        variables = mapOf("idx" to idx.toString(), "left" to left.toString(), "heapSize" to size.toString()),
                        explanation = "Comparing node heap[$target]=${heap[target]} with left child heap[$left]=${heap[left]}."
                    )
                    if (shouldSwap(heap[target], heap[left])) target = left
                }
                if (right < size) {
                    recorder.record(
                        codeLine = 6,
                        event = VisualizationEvent.CompareNodes(heap[target].toString(), heap[right].toString()),
                        snapshot = HeapSnapshot(isMinHeap, heap.toList(), comparingIndices = setOf(target, right), heapSize = size),
                        variables = mapOf("target" to target.toString(), "right" to right.toString(), "heapSize" to size.toString()),
                        explanation = "Comparing current best heap[$target]=${heap[target]} with right child heap[$right]=${heap[right]}."
                    )
                    if (shouldSwap(heap[target], heap[right])) target = right
                }
                if (target != idx) {
                    val tmp = heap[idx]
                    heap[idx] = heap[target]
                    heap[target] = tmp
                    recorder.record(
                        codeLine = 8,
                        event = VisualizationEvent.SwapElements(idx, target),
                        snapshot = HeapSnapshot(isMinHeap, heap.toList(), swappedIndices = setOf(idx, target), heapSize = size),
                        variables = mapOf("swapped" to "$idx <-> $target"),
                        explanation = "Swapped heap[$idx] and heap[$target] to restore heap property."
                    )
                    idx = target
                } else {
                    break
                }
            }
        }

        // If operation is INSERT or DELETE_ROOT, ensure initialElements is a valid heap first
        if (operation == Operation.INSERT || operation == Operation.DELETE_ROOT) {
            for (i in (heap.size / 2 - 1) downTo 0) {
                var idx = i
                while (true) {
                    val left = 2 * idx + 1
                    val right = 2 * idx + 2
                    var target = idx
                    if (left < heap.size && shouldSwap(heap[target], heap[left])) target = left
                    if (right < heap.size && shouldSwap(heap[target], heap[right])) target = right
                    if (target != idx) {
                        val tmp = heap[idx]; heap[idx] = heap[target]; heap[target] = tmp
                        idx = target
                    } else break
                }
            }
        }

        recorder.record(
            codeLine = 1,
            event = VisualizationEvent.Info("Initialized ${if (isMinHeap) "Min" else "Max"} Heap"),
            snapshot = HeapSnapshot(isMinHeap, heap.toList()),
            variables = mapOf("size" to heap.size.toString()),
            explanation = "Starting ${operation.name.lowercase().replace('_', ' ')} on ${if (isMinHeap) "Min" else "Max"} Heap with ${heap.size} element(s)."
        )

        when (operation) {
            Operation.INSERT -> {
                heap.add(valueArg)
                recorder.record(
                    codeLine = 3,
                    event = VisualizationEvent.InsertNode(valueArg.toString(), "index ${heap.lastIndex}"),
                    snapshot = HeapSnapshot(isMinHeap, heap.toList(), highlightedIndex = heap.lastIndex),
                    variables = mapOf("inserted" to valueArg.toString(), "index" to heap.lastIndex.toString()),
                    explanation = "Appended $valueArg at the end of the heap array (index ${heap.lastIndex}). Now running Heapify-Up."
                )
                heapifyUp(heap.lastIndex)
            }

            Operation.DELETE_ROOT -> {
                if (heap.isEmpty()) {
                    recorder.record(
                        codeLine = 2,
                        event = VisualizationEvent.Underflow("Heap"),
                        snapshot = HeapSnapshot(isMinHeap, emptyList()),
                        variables = mapOf("size" to "0"),
                        explanation = "Heap is empty; cannot extract root."
                    )
                } else {
                    val rootVal = heap[0]
                    val lastVal = heap.removeAt(heap.lastIndex)
                    if (heap.isNotEmpty()) {
                        heap[0] = lastVal
                        recorder.record(
                            codeLine = 4,
                            event = VisualizationEvent.DeleteNode(rootVal.toString(), "root"),
                            snapshot = HeapSnapshot(isMinHeap, heap.toList(), highlightedIndex = 0),
                            variables = mapOf("removedRoot" to rootVal.toString(), "movedLast" to lastVal.toString()),
                            explanation = "Removed root $rootVal, moved last element $lastVal to index 0, now running Heapify-Down."
                        )
                        heapifyDown(0, heap.size)
                    } else {
                        recorder.record(
                            codeLine = 4,
                            event = VisualizationEvent.DeleteNode(rootVal.toString(), "root"),
                            snapshot = HeapSnapshot(isMinHeap, emptyList()),
                            variables = mapOf("removedRoot" to rootVal.toString(), "size" to "0"),
                            explanation = "Removed the only element $rootVal. Heap is now empty."
                        )
                    }
                }
            }

            Operation.BUILD_HEAP -> {
                for (i in (heap.size / 2 - 1) downTo 0) {
                    recorder.record(
                        codeLine = 2,
                        event = VisualizationEvent.VisitNode("index $i (${heap[i]})"),
                        snapshot = HeapSnapshot(isMinHeap, heap.toList(), highlightedIndex = i),
                        variables = mapOf("i" to i.toString(), "n/2-1" to (heap.size / 2 - 1).toString()),
                        explanation = "Bottom-up Build Heap: calling heapifyDown at internal node index $i (${heap[i]})."
                    )
                    heapifyDown(i, heap.size)
                }
            }

            Operation.HEAP_SORT -> {
                for (i in (heap.size / 2 - 1) downTo 0) {
                    heapifyDown(i, heap.size)
                }
                for (end in heap.lastIndex downTo 1) {
                    val tmp = heap[0]
                    heap[0] = heap[end]
                    heap[end] = tmp
                    recorder.record(
                        codeLine = 4,
                        event = VisualizationEvent.SwapElements(0, end),
                        snapshot = HeapSnapshot(isMinHeap, heap.toList(), swappedIndices = setOf(0, end), heapSize = end),
                        variables = mapOf("sortedIndex" to end.toString(), "placed" to heap[end].toString()),
                        explanation = "Moved heap root ${heap[end]} to sorted position $end; shrinking active heap size to $end."
                    )
                    heapifyDown(0, end)
                }
            }
        }

        recorder.record(
            codeLine = 9,
            event = VisualizationEvent.Info("Heap operation complete"),
            snapshot = HeapSnapshot(isMinHeap, heap.toList()),
            variables = mapOf("heap" to heap.toString()),
            explanation = "Completed ${operation.name.lowercase().replace('_', ' ')}. Result: $heap."
        )

        return ExecutionResult(
            algorithmId = if (isMinHeap) "heap_min" else "heap_max",
            title = "${if (isMinHeap) "Min" else "Max"} Heap",
            cppCode = cppCodeFor(operation),
            steps = recorder.build()
        )
    }

    private fun cppCodeFor(op: Operation): List<String> = when (op) {
        Operation.INSERT -> listOf(
            "void insertHeap(vector<int>& h, int val) {",
            "    h.push_back(val);",
            "    int i = h.size() - 1;",
            "    while (i > 0) {",
            "        int p = (i - 1) / 2;",
            "        if (violatesHeap(h[p], h[i])) swap(h[p], h[i]);",
            "        else break;",
            "        i = p;",
            "    }",
            "}"
        )
        Operation.DELETE_ROOT -> listOf(
            "int extractRoot(vector<int>& h) {",
            "    if (h.empty()) return -1;",
            "    int root = h[0];",
            "    h[0] = h.back(); h.pop_back();",
            "    heapifyDown(h, 0, h.size());",
            "    return root;",
            "}"
        )
        Operation.BUILD_HEAP -> listOf(
            "void buildHeap(vector<int>& h) {",
            "    for (int i = h.size() / 2 - 1; i >= 0; --i) {",
            "        heapifyDown(h, i, h.size());",
            "    }",
            "}"
        )
        Operation.HEAP_SORT -> listOf(
            "void heapSort(vector<int>& arr) {",
            "    buildHeap(arr);",
            "    for (int end = arr.size() - 1; end > 0; --end) {",
            "        swap(arr[0], arr[end]);",
            "        heapifyDown(arr, 0, end);",
            "    }",
            "}"
        )
    }
}
