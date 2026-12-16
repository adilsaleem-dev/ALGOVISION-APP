package com.algovision.app.domain.algorithms.queue

import com.algovision.app.domain.engine.ExecutionRecorder
import com.algovision.app.domain.model.ExecutionResult
import com.algovision.app.domain.model.MemoryBlock
import com.algovision.app.domain.model.StructureSnapshot.QueueSnapshot
import com.algovision.app.domain.model.StructureSnapshot.QueueSnapshot.QueueVariant
import com.algovision.app.domain.model.VisualizationEvent

object QueueAlgorithms {

    enum class Operation {
        ENQUEUE,
        DEQUEUE,
        FRONT,
        REAR,
        IS_EMPTY,
        IS_FULL
    }

    fun execute(
        variant: QueueVariant,
        operation: Operation,
        initialElements: List<Int>,
        capacity: Int = 5,
        valueArg: Int = 77
    ): ExecutionResult {
        val recorder = ExecutionRecorder()
        val cap = if (variant == QueueVariant.LINKED_LIST) maxOf(capacity, initialElements.size + 1) else capacity
        val slots = MutableList<Int?>(cap) { null }
        val initial = initialElements.take(cap)
        var front = if (initial.isEmpty()) -1 else 0
        var rear = if (initial.isEmpty()) -1 else initial.lastIndex
        var size = initial.size
        initial.forEachIndexed { i, v -> slots[i] = v }

        val linkedAddresses = mutableListOf<String>()
        fun syncLinkedMemory(highlightedAddr: String? = null) {
            if (variant != QueueVariant.LINKED_LIST) return
            val activeValues = slots.filterNotNull()
            while (linkedAddresses.size < activeValues.size) {
                linkedAddresses.add(recorder.allocateAddress())
            }
            activeValues.forEachIndexed { idx, v ->
                val addr = linkedAddresses[idx]
                val nextAddr = if (idx < activeValues.lastIndex) linkedAddresses[idx + 1] else "NULL"
                recorder.putMemoryBlock(
                    MemoryBlock(
                        address = addr,
                        label = "QNode($v)",
                        data = v.toString(),
                        nextAddress = nextAddr,
                        allocated = true,
                        highlighted = addr == highlightedAddr
                    )
                )
            }
        }
        syncLinkedMemory()

        fun snap(
            highlightedIndex: Int? = null,
            overflow: Boolean = false,
            underflow: Boolean = false
        ) = QueueSnapshot(
            variant = variant,
            capacity = cap,
            slots = slots.toList(),
            frontIndex = front,
            rearIndex = rear,
            size = size,
            highlightedIndex = highlightedIndex,
            isOverflow = overflow,
            isUnderflow = underflow
        )

        recorder.record(
            codeLine = 1,
            event = VisualizationEvent.Info("Initialized ${variant.name.lowercase()} queue"),
            snapshot = snap(),
            variables = mapOf("front" to front.toString(), "rear" to rear.toString(), "size" to size.toString()),
            explanation = "Queue initialized with $size element(s). front=$front, rear=$rear."
        )

        when (operation) {
            Operation.ENQUEUE -> {
                val isFull = when (variant) {
                    QueueVariant.ARRAY -> rear == cap - 1
                    QueueVariant.CIRCULAR -> size == cap
                    QueueVariant.LINKED_LIST -> false
                }
                if (isFull) {
                    recorder.record(
                        codeLine = 2,
                        event = VisualizationEvent.Overflow("Queue"),
                        snapshot = snap(overflow = true),
                        variables = mapOf("front" to front.toString(), "rear" to rear.toString(), "error" to "OVERFLOW"),
                        explanation = "Queue Overflow! Cannot enqueue $valueArg because the queue is full."
                    )
                } else {
                    if (front == -1) {
                        front = 0
                        rear = 0
                    } else if (variant == QueueVariant.CIRCULAR) {
                        rear = (rear + 1) % cap
                    } else {
                        rear += 1
                    }
                    if (rear >= slots.size) slots.add(valueArg) else slots[rear] = valueArg
                    size++
                    if (variant == QueueVariant.LINKED_LIST) {
                        val addr = recorder.allocateAddress()
                        linkedAddresses.add(addr)
                        syncLinkedMemory(addr)
                    }
                    recorder.record(
                        codeLine = 5,
                        event = VisualizationEvent.EnqueueElement(valueArg.toString()),
                        snapshot = snap(highlightedIndex = rear),
                        variables = mapOf("front" to front.toString(), "rear" to rear.toString(), "size" to size.toString()),
                        explanation = "Enqueued $valueArg at index $rear${if (variant == QueueVariant.CIRCULAR) " (using (rear + 1) % $cap)" else ""}."
                    )
                }
            }

            Operation.DEQUEUE -> {
                if (size == 0 || front == -1) {
                    recorder.record(
                        codeLine = 2,
                        event = VisualizationEvent.Underflow("Queue"),
                        snapshot = snap(underflow = true),
                        variables = mapOf("front" to front.toString(), "size" to "0", "error" to "UNDERFLOW"),
                        explanation = "Queue Underflow! Cannot dequeue from an empty queue."
                    )
                } else {
                    val removed = slots[front]
                    slots[front] = null
                    size--
                    if (variant == QueueVariant.LINKED_LIST && linkedAddresses.isNotEmpty()) {
                        val freed = linkedAddresses.removeAt(0)
                        recorder.markMemoryDeallocated(freed)
                        syncLinkedMemory()
                    }
                    if (size == 0) {
                        front = -1
                        rear = -1
                    } else if (variant == QueueVariant.CIRCULAR) {
                        front = (front + 1) % cap
                    } else {
                        front++
                    }
                    recorder.record(
                        codeLine = 5,
                        event = VisualizationEvent.DequeueElement(removed.toString()),
                        snapshot = snap(highlightedIndex = if (front >= 0) front else null),
                        variables = mapOf("dequeued" to removed.toString(), "front" to front.toString(), "rear" to rear.toString(), "size" to size.toString()),
                        explanation = "Dequeued $removed. New front=$front, rear=$rear, size=$size."
                    )
                }
            }

            Operation.FRONT -> {
                if (size == 0 || front == -1) {
                    recorder.record(
                        codeLine = 2,
                        event = VisualizationEvent.Underflow("Queue"),
                        snapshot = snap(underflow = true),
                        variables = mapOf("front" to "-1"),
                        explanation = "Queue is empty; no front element."
                    )
                } else {
                    val f = slots[front]
                    recorder.record(
                        codeLine = 3,
                        event = VisualizationEvent.VisitNode(f.toString()),
                        snapshot = snap(highlightedIndex = front),
                        variables = mapOf("front" to front.toString(), "arr[front]" to f.toString()),
                        explanation = "Front element at index $front is $f."
                    )
                }
            }

            Operation.REAR -> {
                if (size == 0 || rear == -1) {
                    recorder.record(
                        codeLine = 2,
                        event = VisualizationEvent.Underflow("Queue"),
                        snapshot = snap(underflow = true),
                        variables = mapOf("rear" to "-1"),
                        explanation = "Queue is empty; no rear element."
                    )
                } else {
                    val r = slots[rear]
                    recorder.record(
                        codeLine = 3,
                        event = VisualizationEvent.VisitNode(r.toString()),
                        snapshot = snap(highlightedIndex = rear),
                        variables = mapOf("rear" to rear.toString(), "arr[rear]" to r.toString()),
                        explanation = "Rear element at index $rear is $r."
                    )
                }
            }

            Operation.IS_EMPTY -> {
                val empty = size == 0
                recorder.record(
                    codeLine = 2,
                    event = VisualizationEvent.Info("isEmpty() -> $empty"),
                    snapshot = snap(),
                    variables = mapOf("size" to size.toString(), "isEmpty" to empty.toString()),
                    explanation = "Queue size is $size, so isEmpty() returns $empty."
                )
            }

            Operation.IS_FULL -> {
                val full = when (variant) {
                    QueueVariant.ARRAY -> rear == cap - 1
                    QueueVariant.CIRCULAR -> size == cap
                    QueueVariant.LINKED_LIST -> false
                }
                recorder.record(
                    codeLine = 2,
                    event = VisualizationEvent.Info("isFull() -> $full"),
                    snapshot = snap(),
                    variables = mapOf("size" to size.toString(), "capacity" to cap.toString(), "isFull" to full.toString()),
                    explanation = "isFull() evaluated to $full."
                )
            }
        }

        return ExecutionResult(
            algorithmId = "queue_${variant.name.lowercase()}",
            title = "${variant.name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }} Queue",
            cppCode = cppCodeFor(variant, operation),
            steps = recorder.build()
        )
    }

    private fun cppCodeFor(variant: QueueVariant, op: Operation): List<String> = when (op) {
        Operation.ENQUEUE -> if (variant == QueueVariant.CIRCULAR) listOf(
            "void enqueue(int x) {",
            "    if (size == CAPACITY) { /* Overflow */ return; }",
            "    if (front == -1) front = 0;",
            "    rear = (rear + 1) % CAPACITY;",
            "    arr[rear] = x; size++;",
            "}"
        ) else listOf(
            "void enqueue(int x) {",
            "    if (rear == CAPACITY - 1) { /* Overflow */ return; }",
            "    if (front == -1) front = 0;",
            "    rear++;",
            "    arr[rear] = x; size++;",
            "}"
        )
        Operation.DEQUEUE -> listOf(
            "int dequeue() {",
            "    if (size == 0) { /* Underflow */ return -1; }",
            "    int val = arr[front];",
            "    if (front == rear) { front = -1; rear = -1; }",
            "    else front = ${if (variant == QueueVariant.CIRCULAR) "(front + 1) % CAPACITY" else "front + 1"}; size--;",
            "    return val;",
            "}"
        )
        Operation.FRONT -> listOf("int getFront() {", "    if (isEmpty()) return -1;", "    return arr[front];", "}")
        Operation.REAR -> listOf("int getRear() {", "    if (isEmpty()) return -1;", "    return arr[rear];", "}")
        Operation.IS_EMPTY -> listOf("bool isEmpty() {", "    return size == 0;", "}")
        Operation.IS_FULL -> listOf("bool isFull() {", "    return size == CAPACITY;", "}")
    }
}
