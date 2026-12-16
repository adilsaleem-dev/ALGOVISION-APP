package com.algovision.app.domain.algorithms.linkedlist

import com.algovision.app.domain.engine.ExecutionRecorder
import com.algovision.app.domain.model.ExecutionResult
import com.algovision.app.domain.model.MemoryBlock
import com.algovision.app.domain.model.StructureSnapshot.LinkedListSnapshot
import com.algovision.app.domain.model.StructureSnapshot.LinkedListSnapshot.LinkedListVariant
import com.algovision.app.domain.model.StructureSnapshot.LinkedListSnapshot.ListNodeSnapshot
import com.algovision.app.domain.model.VisualizationEvent

object LinkedListAlgorithms {

    enum class Operation {
        INSERT_BEGIN,
        INSERT_END,
        INSERT_AT_POSITION,
        DELETE_BEGIN,
        DELETE_END,
        DELETE_AT_POSITION,
        SEARCH,
        REVERSE,
        TRAVERSE
    }

    private data class MutableNode(
        val address: String,
        var value: Int,
        var next: MutableNode? = null,
        var prev: MutableNode? = null
    )

    fun execute(
        variant: LinkedListVariant,
        operation: Operation,
        initialValues: List<Int>,
        valueArg: Int = 42,
        positionArg: Int = 1
    ): ExecutionResult {
        val recorder = ExecutionRecorder()
        var head: MutableNode? = null
        var tail: MutableNode? = null

        // Build initial list in simulated memory
        for (v in initialValues) {
            val addr = recorder.allocateAddress()
            val node = MutableNode(addr, v)
            if (head == null) {
                head = node
                tail = node
            } else {
                tail?.next = node
                if (variant == LinkedListVariant.DOUBLY) {
                    node.prev = tail
                }
                tail = node
            }
        }
        if (variant == LinkedListVariant.CIRCULAR && tail != null && head != null) {
            tail.next = head
        }
        syncAllMemory(recorder, head, variant)

        val cppCode = cppCodeFor(variant, operation)

        fun snap(
            pointers: Map<String, String> = emptyMap(),
            highlighted: Set<String> = emptySet(),
            comparing: Set<String> = emptySet()
        ): LinkedListSnapshot {
            val list = collectNodes(head, variant)
            return LinkedListSnapshot(
                variant = variant,
                nodes = list.map {
                    ListNodeSnapshot(
                        address = it.address,
                        value = it.value,
                        nextAddress = it.next?.address,
                        prevAddress = it.prev?.address
                    )
                },
                headAddress = head?.address,
                tailAddress = tail?.address,
                activePointerLabels = pointers,
                highlightedAddresses = highlighted,
                comparingAddresses = comparing
            )
        }

        recorder.record(
            codeLine = 1,
            event = VisualizationEvent.Info("Initialized ${variant.name.lowercase()} linked list"),
            snapshot = snap(),
            variables = mapOf(
                "head" to (head?.address ?: "NULL"),
                "tail" to (tail?.address ?: "NULL")
            ),
            explanation = "Starting ${operation.name.lowercase().replace('_', ' ')} on ${variant.name.lowercase()} linked list with ${initialValues.size} node(s)."
        )

        when (operation) {
            Operation.INSERT_BEGIN -> {
                val newAddr = recorder.allocateAddress()
                val newNode = MutableNode(newAddr, valueArg)
                recorder.putMemoryBlock(
                    MemoryBlock(newAddr, "Node($valueArg)", valueArg.toString(), nextAddress = "NULL", highlighted = true)
                )
                recorder.record(
                    codeLine = 2,
                    event = VisualizationEvent.AllocateMemory(newAddr, valueArg.toString()),
                    snapshot = snap(highlighted = setOf(newAddr)),
                    variables = mapOf("newNode" to newAddr, "val" to valueArg.toString(), "head" to (head?.address ?: "NULL")),
                    explanation = "Allocated a new node at simulated address $newAddr with data = $valueArg."
                )

                if (head == null) {
                    head = newNode
                    tail = newNode
                    if (variant == LinkedListVariant.CIRCULAR) newNode.next = newNode
                } else {
                    newNode.next = head
                    if (variant == LinkedListVariant.DOUBLY) {
                        head.prev = newNode
                    }
                    head = newNode
                    if (variant == LinkedListVariant.CIRCULAR) {
                        tail?.next = head
                    }
                }
                syncAllMemory(recorder, head, variant, setOf(newAddr))
                recorder.record(
                    codeLine = 5,
                    event = VisualizationEvent.InsertNode(valueArg.toString(), "head"),
                    snapshot = snap(pointers = mapOf("head" to newAddr), highlighted = setOf(newAddr)),
                    variables = mapOf("head" to (head?.address ?: "NULL"), "tail" to (tail?.address ?: "NULL")),
                    explanation = "Updated newNode->next and moved head to $newAddr. Node $valueArg is now at the front."
                )
            }

            Operation.INSERT_END -> {
                val newAddr = recorder.allocateAddress()
                val newNode = MutableNode(newAddr, valueArg)
                recorder.putMemoryBlock(
                    MemoryBlock(newAddr, "Node($valueArg)", valueArg.toString(), nextAddress = "NULL", highlighted = true)
                )
                recorder.record(
                    codeLine = 2,
                    event = VisualizationEvent.AllocateMemory(newAddr, valueArg.toString()),
                    snapshot = snap(highlighted = setOf(newAddr)),
                    variables = mapOf("newNode" to newAddr, "val" to valueArg.toString()),
                    explanation = "Allocated new node at $newAddr with data = $valueArg."
                )

                if (head == null) {
                    head = newNode
                    tail = newNode
                    if (variant == LinkedListVariant.CIRCULAR) newNode.next = newNode
                    syncAllMemory(recorder, head, variant, setOf(newAddr))
                    recorder.record(
                        codeLine = 4,
                        event = VisualizationEvent.UpdatePointer("head", newAddr),
                        snapshot = snap(pointers = mapOf("head" to newAddr), highlighted = setOf(newAddr)),
                        variables = mapOf("head" to newAddr, "tail" to newAddr),
                        explanation = "List was empty, so head and tail both point to $newAddr."
                    )
                } else {
                    var curr = head
                    var stepCount = 0
                    while (curr != null && curr != tail) {
                        recorder.record(
                            codeLine = 7,
                            event = VisualizationEvent.VisitNode(curr.value.toString()),
                            snapshot = snap(pointers = mapOf("curr" to curr.address), highlighted = setOf(curr.address)),
                            variables = mapOf("curr" to curr.address, "curr->data" to curr.value.toString()),
                            explanation = "Traversing to tail: curr is at ${curr.address} (value ${curr.value})."
                        )
                        curr = curr.next
                        stepCount++
                        if (stepCount > 50) break
                    }
                    tail?.next = newNode
                    if (variant == LinkedListVariant.DOUBLY) {
                        newNode.prev = tail
                    }
                    tail = newNode
                    if (variant == LinkedListVariant.CIRCULAR) {
                        tail.next = head
                    }
                    syncAllMemory(recorder, head, variant, setOf(newAddr))
                    recorder.record(
                        codeLine = 10,
                        event = VisualizationEvent.InsertNode(valueArg.toString(), "tail"),
                        snapshot = snap(pointers = mapOf("tail" to newAddr), highlighted = setOf(newAddr)),
                        variables = mapOf("head" to (head?.address ?: "NULL"), "tail" to newAddr),
                        explanation = "Linked previous tail->next to $newAddr and updated tail."
                    )
                }
            }

            Operation.INSERT_AT_POSITION -> {
                val nodes = collectNodes(head, variant)
                if (positionArg < 0 || positionArg > nodes.size) {
                    recorder.record(
                        codeLine = 3,
                        event = VisualizationEvent.Info("Invalid position $positionArg"),
                        snapshot = snap(),
                        variables = mapOf("pos" to positionArg.toString(), "size" to nodes.size.toString()),
                        explanation = "Position $positionArg is out of bounds for list of size ${nodes.size}."
                    )
                } else if (positionArg == 0) {
                    return execute(variant, Operation.INSERT_BEGIN, initialValues, valueArg, 0)
                } else if (positionArg == nodes.size) {
                    return execute(variant, Operation.INSERT_END, initialValues, valueArg, positionArg)
                } else {
                    var curr = head
                    for (i in 0 until positionArg - 1) {
                        if (curr != null) {
                            recorder.record(
                                codeLine = 5,
                                event = VisualizationEvent.VisitNode(curr.value.toString()),
                                snapshot = snap(pointers = mapOf("curr" to curr.address), highlighted = setOf(curr.address)),
                                variables = mapOf("i" to i.toString(), "curr" to curr.address),
                                explanation = "Advancing curr to index $i (${curr.value}) before insertion point $positionArg."
                            )
                            curr = curr.next
                        }
                    }
                    val newAddr = recorder.allocateAddress()
                    val newNode = MutableNode(newAddr, valueArg)
                    recorder.putMemoryBlock(MemoryBlock(newAddr, "Node($valueArg)", valueArg.toString(), highlighted = true))
                    val nextNode = curr?.next
                    newNode.next = nextNode
                    curr?.next = newNode
                    if (variant == LinkedListVariant.DOUBLY) {
                        newNode.prev = curr
                        nextNode?.prev = newNode
                    }
                    syncAllMemory(recorder, head, variant, setOf(newAddr))
                    recorder.record(
                        codeLine = 9,
                        event = VisualizationEvent.InsertNode(valueArg.toString(), "pos $positionArg"),
                        snapshot = snap(pointers = mapOf("curr" to (curr?.address ?: "NULL"), "newNode" to newAddr), highlighted = setOf(newAddr)),
                        variables = mapOf("newNode" to newAddr, "pos" to positionArg.toString()),
                        explanation = "Inserted $valueArg at position $positionArg and rewired next${if (variant == LinkedListVariant.DOUBLY) "/prev" else ""} pointers."
                    )
                }
            }

            Operation.DELETE_BEGIN -> {
                if (head == null) {
                    recorder.record(
                        codeLine = 2,
                        event = VisualizationEvent.Underflow("LinkedList"),
                        snapshot = snap(),
                        variables = mapOf("head" to "NULL"),
                        explanation = "Cannot delete from an empty list (head is NULL)."
                    )
                } else {
                    val temp = head
                    val deletedVal = temp.value
                    recorder.record(
                        codeLine = 4,
                        event = VisualizationEvent.UpdatePointer("temp", temp.address),
                        snapshot = snap(pointers = mapOf("temp" to temp.address), highlighted = setOf(temp.address)),
                        variables = mapOf("temp" to temp.address, "head" to temp.address),
                        explanation = "Saved current head (${temp.address}, value $deletedVal) in temp before advancing head."
                    )
                    if (head == tail) {
                        head = null
                        tail = null
                    } else {
                        head = head.next
                        if (variant == LinkedListVariant.DOUBLY) head?.prev = null
                        if (variant == LinkedListVariant.CIRCULAR) tail?.next = head
                    }
                    recorder.markMemoryDeallocated(temp.address)
                    syncAllMemory(recorder, head, variant)
                    recorder.record(
                        codeLine = 7,
                        event = VisualizationEvent.DeallocateMemory(temp.address, deletedVal.toString()),
                        snapshot = snap(pointers = mapOf("head" to (head?.address ?: "NULL"))),
                        variables = mapOf("head" to (head?.address ?: "NULL"), "freed" to temp.address),
                        explanation = "Moved head to ${head?.address ?: "NULL"} and freed node at ${temp.address}."
                    )
                }
            }

            Operation.DELETE_END -> {
                if (head == null) {
                    recorder.record(
                        codeLine = 2,
                        event = VisualizationEvent.Underflow("LinkedList"),
                        snapshot = snap(),
                        variables = mapOf("head" to "NULL"),
                        explanation = "List is empty; nothing to delete from the end."
                    )
                } else if (head == tail) {
                    val temp = head
                    val valDeleted = temp.value
                    head = null
                    tail = null
                    recorder.markMemoryDeallocated(temp.address)
                    recorder.record(
                        codeLine = 5,
                        event = VisualizationEvent.DeallocateMemory(temp.address, valDeleted.toString()),
                        snapshot = snap(),
                        variables = mapOf("head" to "NULL", "tail" to "NULL"),
                        explanation = "Deleted the only node (${temp.address}, value $valDeleted). List is now empty."
                    )
                } else {
                    var curr = head
                    while (curr?.next != tail && curr?.next != null) {
                        recorder.record(
                            codeLine = 8,
                            event = VisualizationEvent.VisitNode(curr.value.toString()),
                            snapshot = snap(pointers = mapOf("curr" to curr.address), highlighted = setOf(curr.address)),
                            variables = mapOf("curr" to curr.address),
                            explanation = "Finding second-to-last node: curr is at ${curr.address} (${curr.value})."
                        )
                        curr = curr.next
                    }
                    val removed = tail!!
                    curr?.next = if (variant == LinkedListVariant.CIRCULAR) head else null
                    tail = curr
                    recorder.markMemoryDeallocated(removed.address)
                    syncAllMemory(recorder, head, variant)
                    recorder.record(
                        codeLine = 11,
                        event = VisualizationEvent.DeallocateMemory(removed.address, removed.value.toString()),
                        snapshot = snap(pointers = mapOf("tail" to (tail?.address ?: "NULL"))),
                        variables = mapOf("tail" to (tail?.address ?: "NULL"), "freed" to removed.address),
                        explanation = "Updated tail to ${tail?.address ?: "NULL"} and deallocated ${removed.address} (${removed.value})."
                    )
                }
            }

            Operation.DELETE_AT_POSITION -> {
                val nodes = collectNodes(head, variant)
                if (positionArg < 0 || positionArg >= nodes.size) {
                    recorder.record(
                        codeLine = 3,
                        event = VisualizationEvent.Info("Invalid position $positionArg"),
                        snapshot = snap(),
                        variables = mapOf("pos" to positionArg.toString(), "size" to nodes.size.toString()),
                        explanation = "Position $positionArg is out of bounds (valid range: 0..${(nodes.size - 1).coerceAtLeast(0)})."
                    )
                } else if (positionArg == 0) {
                    return execute(variant, Operation.DELETE_BEGIN, initialValues, valueArg, 0)
                } else if (positionArg == nodes.size - 1) {
                    return execute(variant, Operation.DELETE_END, initialValues, valueArg, positionArg)
                } else {
                    val prev = nodes[positionArg - 1]
                    val target = nodes[positionArg]
                    val nextNode = target.next
                    recorder.record(
                        codeLine = 6,
                        event = VisualizationEvent.VisitNode(target.value.toString()),
                        snapshot = snap(pointers = mapOf("prev" to prev.address, "target" to target.address), highlighted = setOf(target.address)),
                        variables = mapOf("prev" to prev.address, "target" to target.address),
                        explanation = "Located node at position $positionArg: ${target.address} (value ${target.value})."
                    )
                    prev.next = nextNode
                    if (variant == LinkedListVariant.DOUBLY) {
                        nextNode?.prev = prev
                    }
                    recorder.markMemoryDeallocated(target.address)
                    syncAllMemory(recorder, head, variant)
                    recorder.record(
                        codeLine = 9,
                        event = VisualizationEvent.DeallocateMemory(target.address, target.value.toString()),
                        snapshot = snap(pointers = mapOf("prev" to prev.address)),
                        variables = mapOf("freed" to target.address),
                        explanation = "Bypassed ${target.address} by linking ${prev.address}->next to ${nextNode?.address ?: "NULL"} and freed ${target.address}."
                    )
                }
            }

            Operation.SEARCH -> {
                var curr = head
                var idx = 0
                var found = false
                val nodes = collectNodes(head, variant)
                for (node in nodes) {
                    recorder.record(
                        codeLine = 4,
                        event = VisualizationEvent.CompareNodes(node.value.toString(), valueArg.toString()),
                        snapshot = snap(pointers = mapOf("curr" to node.address), comparing = setOf(node.address)),
                        variables = mapOf("index" to idx.toString(), "curr->data" to node.value.toString(), "target" to valueArg.toString()),
                        explanation = "Comparing curr->data (${node.value}) at index $idx with target ($valueArg)."
                    )
                    if (node.value == valueArg) {
                        recorder.record(
                            codeLine = 5,
                            event = VisualizationEvent.SearchFound(valueArg.toString(), "index $idx (${node.address})"),
                            snapshot = snap(pointers = mapOf("found" to node.address), highlighted = setOf(node.address)),
                            variables = mapOf("index" to idx.toString(), "foundAt" to node.address),
                            explanation = "Target $valueArg found at index $idx (address ${node.address})."
                        )
                        found = true
                        break
                    }
                    idx++
                }
                if (!found) {
                    recorder.record(
                        codeLine = 8,
                        event = VisualizationEvent.SearchNotFound(valueArg.toString()),
                        snapshot = snap(),
                        variables = mapOf("target" to valueArg.toString(), "result" to "-1"),
                        explanation = "Reached the end of the list without finding $valueArg."
                    )
                }
            }

            Operation.REVERSE -> {
                if (head == null || head == tail) {
                    recorder.record(
                        codeLine = 2,
                        event = VisualizationEvent.Info("List has 0 or 1 nodes; already reversed"),
                        snapshot = snap(),
                        variables = mapOf("head" to (head?.address ?: "NULL")),
                        explanation = "A list with fewer than 2 nodes remains unchanged when reversed."
                    )
                } else {
                    val nodes = collectNodes(head, variant)
                    if (variant == LinkedListVariant.CIRCULAR) {
                        tail?.next = null
                    }
                    var prev: MutableNode? = null
                    var curr: MutableNode? = head
                    val oldHead = head
                    while (curr != null) {
                        val nextNode = curr.next
                        recorder.record(
                            codeLine = 5,
                            event = VisualizationEvent.UpdatePointer("${curr.address}->next", prev?.address ?: "NULL"),
                            snapshot = snap(
                                pointers = buildMap {
                                    prev?.let { put("prev", it.address) }
                                    put("curr", curr!!.address)
                                    nextNode?.let { put("next", it.address) }
                                },
                                highlighted = setOf(curr.address)
                            ),
                            variables = mapOf(
                                "prev" to (prev?.address ?: "NULL"),
                                "curr" to curr.address,
                                "next" to (nextNode?.address ?: "NULL")
                            ),
                            explanation = "Reversing ${curr.address} (${curr.value}): pointing next to ${prev?.address ?: "NULL"}."
                        )
                        curr.next = prev
                        if (variant == LinkedListVariant.DOUBLY) {
                            curr.prev = nextNode
                        }
                        prev = curr
                        curr = nextNode
                    }
                    head = prev
                    tail = oldHead
                    if (variant == LinkedListVariant.CIRCULAR) {
                        tail?.next = head
                    }
                    syncAllMemory(recorder, head, variant)
                    recorder.record(
                        codeLine = 10,
                        event = VisualizationEvent.UpdatePointer("head", head?.address ?: "NULL"),
                        snapshot = snap(pointers = mapOf("head" to (head?.address ?: "NULL"), "tail" to (tail?.address ?: "NULL"))),
                        variables = mapOf("head" to (head?.address ?: "NULL"), "tail" to (tail?.address ?: "NULL")),
                        explanation = "Reversal complete. New head is ${head?.address ?: "NULL"} (${nodes.last().value})."
                    )
                }
            }

            Operation.TRAVERSE -> {
                val nodes = collectNodes(head, variant)
                if (nodes.isEmpty()) {
                    recorder.record(
                        codeLine = 2,
                        event = VisualizationEvent.Info("List is empty"),
                        snapshot = snap(),
                        variables = mapOf("head" to "NULL"),
                        explanation = "Head is NULL; nothing to traverse."
                    )
                } else {
                    nodes.forEachIndexed { idx, node ->
                        recorder.record(
                            codeLine = 4,
                            event = VisualizationEvent.VisitNode(node.value.toString()),
                            snapshot = snap(pointers = mapOf("curr" to node.address), highlighted = setOf(node.address)),
                            variables = mapOf("step" to idx.toString(), "curr" to node.address, "curr->data" to node.value.toString()),
                            explanation = "Visiting node $idx at ${node.address} with value ${node.value}; next is ${node.next?.address ?: "NULL"}."
                        )
                    }
                }
            }
        }

        return ExecutionResult(
            algorithmId = "linked_list_${variant.name.lowercase()}",
            title = "${variant.name.lowercase().replaceFirstChar { it.uppercase() }} Linked List",
            cppCode = cppCode,
            steps = recorder.build()
        )
    }

    private fun collectNodes(head: MutableNode?, variant: LinkedListVariant): List<MutableNode> {
        if (head == null) return emptyList()
        val result = mutableListOf<MutableNode>()
        var curr: MutableNode? = head
        val seen = mutableSetOf<String>()
        while (curr != null && curr.address !in seen) {
            seen.add(curr.address)
            result.add(curr)
            curr = curr.next
            if (variant == LinkedListVariant.CIRCULAR && curr == head) break
        }
        return result
    }

    private fun syncAllMemory(
        recorder: ExecutionRecorder,
        head: MutableNode?,
        variant: LinkedListVariant,
        highlighted: Set<String> = emptySet()
    ) {
        for (node in collectNodes(head, variant)) {
            recorder.putMemoryBlock(
                MemoryBlock(
                    address = node.address,
                    label = "Node(${node.value})",
                    data = node.value.toString(),
                    nextAddress = node.next?.address ?: "NULL",
                    prevAddress = if (variant == LinkedListVariant.DOUBLY) (node.prev?.address ?: "NULL") else null,
                    allocated = true,
                    highlighted = node.address in highlighted
                )
            )
        }
    }

    private fun cppCodeFor(variant: LinkedListVariant, op: Operation): List<String> {
        val nextField = if (variant == LinkedListVariant.DOUBLY) "Node* prev; Node* next;" else "Node* next;"
        return when (op) {
            Operation.INSERT_BEGIN -> listOf(
                "void insertBegin(Node*& head, int val) {",
                "    Node* newNode = new Node(val);",
                "    newNode->next = head;",
                "    if (head != nullptr) /* link prev if doubly */",
                "    head = newNode;",
                "}"
            )
            Operation.INSERT_END -> listOf(
                "void insertEnd(Node*& head, int val) {",
                "    Node* newNode = new Node(val);",
                "    if (head == nullptr) {",
                "        head = newNode; return;",
                "    }",
                "    Node* curr = head;",
                "    while (curr->next != nullptr) {",
                "        curr = curr->next;",
                "    }",
                "    curr->next = newNode;",
                "}"
            )
            Operation.INSERT_AT_POSITION -> listOf(
                "void insertAt(Node*& head, int pos, int val) {",
                "    if (pos < 0) return;",
                "    if (pos == 0) { insertBegin(head, val); return; }",
                "    Node* curr = head;",
                "    for (int i = 0; i < pos - 1 && curr; ++i)",
                "        curr = curr->next;",
                "    if (!curr) return;",
                "    Node* newNode = new Node(val);",
                "    newNode->next = curr->next;",
                "    curr->next = newNode;",
                "}"
            )
            Operation.DELETE_BEGIN -> listOf(
                "void deleteBegin(Node*& head) {",
                "    if (head == nullptr) return;",
                "    Node* temp = head;",
                "    head = head->next;",
                "    delete temp;",
                "}"
            )
            Operation.DELETE_END -> listOf(
                "void deleteEnd(Node*& head) {",
                "    if (head == nullptr) return;",
                "    if (head->next == nullptr) {",
                "        delete head; head = nullptr; return;",
                "    }",
                "    Node* curr = head;",
                "    while (curr->next->next != nullptr)",
                "        curr = curr->next;",
                "    delete curr->next;",
                "    curr->next = nullptr;",
                "}"
            )
            Operation.DELETE_AT_POSITION -> listOf(
                "void deleteAt(Node*& head, int pos) {",
                "    if (head == nullptr || pos < 0) return;",
                "    if (pos == 0) { deleteBegin(head); return; }",
                "    Node* prev = head;",
                "    for (int i = 0; i < pos - 1 && prev; ++i)",
                "        prev = prev->next;",
                "    if (!prev || !prev->next) return;",
                "    Node* target = prev->next;",
                "    prev->next = target->next;",
                "    delete target;",
                "}"
            )
            Operation.SEARCH -> listOf(
                "int search(Node* head, int target) {",
                "    Node* curr = head; int idx = 0;",
                "    while (curr != nullptr) {",
                "        if (curr->data == target)",
                "            return idx;",
                "        curr = curr->next; idx++;",
                "    }",
                "    return -1;",
                "}"
            )
            Operation.REVERSE -> listOf(
                "Node* reverse(Node* head) {",
                "    if (!head || !head->next) return head;",
                "    Node* prev = nullptr; Node* curr = head;",
                "    while (curr != nullptr) {",
                "        Node* next = curr->next;",
                "        curr->next = prev;",
                "        prev = curr;",
                "        curr = next;",
                "    }",
                "    return prev;",
                "}"
            )
            Operation.TRAVERSE -> listOf(
                "// $nextField",
                "void traverse(Node* head) {",
                "    Node* curr = head;",
                "    while (curr != nullptr) {",
                "        visit(curr->data);",
                "        curr = curr->next;",
                "    }",
                "}"
            )
        }
    }
}
