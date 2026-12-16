package com.algovision.app.domain.algorithms.avl

import com.algovision.app.domain.engine.ExecutionRecorder
import com.algovision.app.domain.model.ExecutionResult
import com.algovision.app.domain.model.MemoryBlock
import com.algovision.app.domain.model.StructureSnapshot.TreeSnapshot
import com.algovision.app.domain.model.StructureSnapshot.TreeSnapshot.TreeNodeSnapshot
import com.algovision.app.domain.model.VisualizationEvent
import kotlin.math.max

object AvlAlgorithms {

    enum class Operation {
        INSERT,
        DELETE
    }

    private class AvlNode(
        val id: Int,
        var value: Int,
        val address: String,
        var left: AvlNode? = null,
        var right: AvlNode? = null,
        var height: Int = 1
    )

    fun execute(
        operation: Operation,
        initialValues: List<Int>,
        arg: Int
    ): ExecutionResult {
        val recorder = ExecutionRecorder()
        var nextId = 1
        var root: AvlNode? = null

        fun h(n: AvlNode?): Int = n?.height ?: 0
        fun bf(n: AvlNode?): Int = if (n == null) 0 else h(n.left) - h(n.right)
        fun updateH(n: AvlNode) {
            n.height = 1 + max(h(n.left), h(n.right))
        }

        fun rightRotateSilent(y: AvlNode): AvlNode {
            val x = y.left!!
            val t2 = x.right
            x.right = y
            y.left = t2
            updateH(y)
            updateH(x)
            return x
        }

        fun leftRotateSilent(x: AvlNode): AvlNode {
            val y = x.right!!
            val t2 = y.left
            y.left = x
            x.right = t2
            updateH(x)
            updateH(y)
            return y
        }

        fun buildSilent(node: AvlNode?, value: Int): AvlNode {
            if (node == null) return AvlNode(nextId++, value, recorder.allocateAddress())
            if (value < node.value) node.left = buildSilent(node.left, value)
            else if (value > node.value) node.right = buildSilent(node.right, value)
            else return node
            updateH(node)
            val balance = bf(node)
            if (balance > 1 && value < node.left!!.value) return rightRotateSilent(node)
            if (balance < -1 && value > node.right!!.value) return leftRotateSilent(node)
            if (balance > 1 && value > node.left!!.value) {
                node.left = leftRotateSilent(node.left!!)
                return rightRotateSilent(node)
            }
            if (balance < -1 && value < node.right!!.value) {
                node.right = rightRotateSilent(node.right!!)
                return leftRotateSilent(node)
            }
            return node
        }

        for (v in initialValues) {
            root = buildSilent(root, v)
        }

        fun syncMemory(highlightedIds: Set<Int> = emptySet()) {
            fun walk(n: AvlNode?) {
                if (n == null) return
                recorder.putMemoryBlock(
                    MemoryBlock(
                        address = n.address,
                        label = "AVLNode(${n.value})",
                        data = "${n.value} (h=${n.height}, bf=${bf(n)})",
                        leftAddress = n.left?.address ?: "NULL",
                        rightAddress = n.right?.address ?: "NULL",
                        allocated = true,
                        highlighted = n.id in highlightedIds
                    )
                )
                walk(n.left)
                walk(n.right)
            }
            walk(root)
        }

        fun snap(
            highlighted: Set<Int> = emptySet(),
            comparing: Set<Int> = emptySet(),
            rotated: Set<Int> = emptySet()
        ): TreeSnapshot {
            val list = mutableListOf<TreeNodeSnapshot>()
            fun collect(n: AvlNode?, parentId: Int?) {
                if (n == null) return
                list.add(
                    TreeNodeSnapshot(
                        id = n.id,
                        value = n.value,
                        leftId = n.left?.id,
                        rightId = n.right?.id,
                        parentId = parentId,
                        height = n.height,
                        balanceFactor = bf(n),
                        address = n.address
                    )
                )
                collect(n.left, n.id)
                collect(n.right, n.id)
            }
            collect(root, null)
            return TreeSnapshot(
                nodes = list,
                rootId = root?.id,
                highlightedNodeIds = highlighted,
                comparingNodeIds = comparing,
                rotatedNodeIds = rotated,
                showBalanceFactors = true
            )
        }

        syncMemory()
        recorder.record(
            codeLine = 1,
            event = VisualizationEvent.Info("Initialized AVL Tree"),
            snapshot = snap(),
            variables = mapOf("root" to (root?.value?.toString() ?: "NULL")),
            explanation = "Initialized balanced AVL tree with ${initialValues.size} node(s). Balance factors (BF = leftH - rightH) are all in {-1, 0, +1}."
        )

        fun rightRotate(y: AvlNode, reason: String): AvlNode {
            val x = y.left!!
            val t2 = x.right
            x.right = y
            y.left = t2
            updateH(y)
            updateH(x)
            syncMemory(setOf(x.id, y.id))
            recorder.record(
                codeLine = 11,
                event = VisualizationEvent.PerformRotation(reason, y.value.toString()),
                snapshot = snap(rotated = setOf(x.id, y.id)),
                variables = mapOf("pivot" to y.value.toString(), "newRoot" to x.value.toString(), "BF(${x.value})" to bf(x).toString()),
                explanation = "Performed Right Rotation ($reason) around ${y.value}. ${x.value} moves up to restore AVL balance."
            )
            return x
        }

        fun leftRotate(x: AvlNode, reason: String): AvlNode {
            val y = x.right!!
            val t2 = y.left
            y.left = x
            x.right = t2
            updateH(x)
            updateH(y)
            syncMemory(setOf(x.id, y.id))
            recorder.record(
                codeLine = 13,
                event = VisualizationEvent.PerformRotation(reason, x.value.toString()),
                snapshot = snap(rotated = setOf(x.id, y.id)),
                variables = mapOf("pivot" to x.value.toString(), "newRoot" to y.value.toString(), "BF(${y.value})" to bf(y).toString()),
                explanation = "Performed Left Rotation ($reason) around ${x.value}. ${y.value} moves up to restore AVL balance."
            )
            return y
        }

        fun rebalance(node: AvlNode, contextVal: Int): AvlNode {
            updateH(node)
            recorder.record(
                codeLine = 7,
                event = VisualizationEvent.UpdateHeight(node.value.toString(), node.height),
                snapshot = snap(highlighted = setOf(node.id)),
                variables = mapOf("node" to node.value.toString(), "height" to node.height.toString()),
                explanation = "Updated height of ${node.value} to ${node.height}."
            )

            val balance = bf(node)
            recorder.record(
                codeLine = 8,
                event = VisualizationEvent.CalculateBalanceFactor(node.value.toString(), balance),
                snapshot = snap(comparing = setOf(node.id)),
                variables = mapOf("node" to node.value.toString(), "BF" to balance.toString()),
                explanation = "Balance factor at ${node.value}: BF = ${h(node.left)} - ${h(node.right)} = $balance."
            )

            // LL Case
            if (balance > 1 && bf(node.left) >= 0) {
                recorder.record(
                    codeLine = 10,
                    event = VisualizationEvent.Info("LL Imbalance detected at ${node.value}"),
                    snapshot = snap(comparing = setOf(node.id)),
                    variables = mapOf("imbalance" to "LL (Left-Left)", "pivot" to node.value.toString()),
                    explanation = "BF=${balance} (> 1) and left child is left-heavy: LL imbalance. Requires a single Right Rotation."
                )
                return rightRotate(node, "LL")
            }

            // RR Case
            if (balance < -1 && bf(node.right) <= 0) {
                recorder.record(
                    codeLine = 12,
                    event = VisualizationEvent.Info("RR Imbalance detected at ${node.value}"),
                    snapshot = snap(comparing = setOf(node.id)),
                    variables = mapOf("imbalance" to "RR (Right-Right)", "pivot" to node.value.toString()),
                    explanation = "BF=${balance} (< -1) and right child is right-heavy: RR imbalance. Requires a single Left Rotation."
                )
                return leftRotate(node, "RR")
            }

            // LR Case
            if (balance > 1 && bf(node.left) < 0) {
                recorder.record(
                    codeLine = 14,
                    event = VisualizationEvent.Info("LR Imbalance detected at ${node.value}"),
                    snapshot = snap(comparing = setOf(node.id)),
                    variables = mapOf("imbalance" to "LR (Left-Right)", "pivot" to node.value.toString()),
                    explanation = "BF=${balance} (> 1) and left child is right-heavy: LR imbalance. First Left Rotate left child ${node.left?.value}, then Right Rotate ${node.value}."
                )
                node.left = leftRotate(node.left!!, "LR step 1 (Left)")
                return rightRotate(node, "LR step 2 (Right)")
            }

            // RL Case
            if (balance < -1 && bf(node.right) > 0) {
                recorder.record(
                    codeLine = 16,
                    event = VisualizationEvent.Info("RL Imbalance detected at ${node.value}"),
                    snapshot = snap(comparing = setOf(node.id)),
                    variables = mapOf("imbalance" to "RL (Right-Left)", "pivot" to node.value.toString()),
                    explanation = "BF=${balance} (< -1) and right child is left-heavy: RL imbalance. First Right Rotate right child ${node.right?.value}, then Left Rotate ${node.value}."
                )
                node.right = rightRotate(node.right!!, "RL step 1 (Right)")
                return leftRotate(node, "RL step 2 (Left)")
            }

            return node
        }

        when (operation) {
            Operation.INSERT -> {
                fun insertRec(node: AvlNode?, key: Int): AvlNode {
                    recorder.pushCall("avlInsert", "node=${node?.value ?: "NULL"}, key=$key")
                    if (node == null) {
                        val addr = recorder.allocateAddress()
                        val created = AvlNode(nextId++, key, addr)
                        recorder.putMemoryBlock(MemoryBlock(addr, "AVLNode($key)", "$key (h=1, bf=0)", leftAddress = "NULL", rightAddress = "NULL", highlighted = true))
                        recorder.record(
                            codeLine = 2,
                            event = VisualizationEvent.InsertNode(key.toString()),
                            snapshot = snap(highlighted = setOf(created.id)),
                            variables = mapOf("newNode" to addr, "key" to key.toString()),
                            explanation = "Inserted new leaf node $key at $addr."
                        )
                        recorder.popCall(addr)
                        return created
                    }
                    recorder.record(
                        codeLine = 3,
                        event = VisualizationEvent.CompareNodes(key.toString(), node.value.toString()),
                        snapshot = snap(comparing = setOf(node.id)),
                        variables = mapOf("key" to key.toString(), "node->val" to node.value.toString()),
                        explanation = "Comparing $key with ${node.value}."
                    )
                    if (key < node.value) {
                        node.left = insertRec(node.left, key)
                    } else if (key > node.value) {
                        node.right = insertRec(node.right, key)
                    } else {
                        recorder.popCall(node.address)
                        return node
                    }
                    val balanced = rebalance(node, key)
                    recorder.popCall(balanced.address)
                    return balanced
                }
                root = insertRec(root, arg)
            }

            Operation.DELETE -> {
                fun minNode(n: AvlNode): AvlNode {
                    var curr = n
                    while (curr.left != null) curr = curr.left!!
                    return curr
                }
                fun deleteRec(node: AvlNode?, key: Int): AvlNode? {
                    recorder.pushCall("avlDelete", "node=${node?.value ?: "NULL"}, key=$key")
                    if (node == null) {
                        recorder.record(
                            codeLine = 2,
                            event = VisualizationEvent.SearchNotFound(key.toString()),
                            snapshot = snap(),
                            variables = mapOf("key" to key.toString()),
                            explanation = "Key $key not found in AVL tree."
                        )
                        recorder.popCall("NULL")
                        return null
                    }
                    recorder.record(
                        codeLine = 3,
                        event = VisualizationEvent.CompareNodes(key.toString(), node.value.toString()),
                        snapshot = snap(comparing = setOf(node.id)),
                        variables = mapOf("key" to key.toString(), "node->val" to node.value.toString()),
                        explanation = "Comparing $key with ${node.value}."
                    )
                    var curr: AvlNode? = node
                    if (key < node.value) {
                        node.left = deleteRec(node.left, key)
                    } else if (key > node.value) {
                        node.right = deleteRec(node.right, key)
                    } else {
                        if (node.left == null || node.right == null) {
                            val temp = node.left ?: node.right
                            recorder.markMemoryDeallocated(node.address)
                            recorder.record(
                                codeLine = 5,
                                event = VisualizationEvent.DeleteNode(node.value.toString()),
                                snapshot = snap(highlighted = temp?.let { setOf(it.id) } ?: emptySet()),
                                variables = mapOf("deleted" to node.value.toString(), "replacement" to (temp?.value?.toString() ?: "NULL")),
                                explanation = "Deleted ${node.value} and freed ${node.address}."
                            )
                            curr = temp
                        } else {
                            val succ = minNode(node.right!!)
                            node.value = succ.value
                            recorder.record(
                                codeLine = 6,
                                event = VisualizationEvent.UpdatePointer("node->val", succ.value.toString()),
                                snapshot = snap(highlighted = setOf(node.id)),
                                variables = mapOf("successor" to succ.value.toString()),
                                explanation = "Replaced ${key} with inorder successor ${succ.value}, now deleting ${succ.value} from right subtree."
                            )
                            node.right = deleteRec(node.right, succ.value)
                        }
                    }
                    if (curr == null) {
                        recorder.popCall("NULL")
                        return null
                    }
                    val balanced = rebalance(curr, key)
                    recorder.popCall(balanced.address)
                    return balanced
                }
                root = deleteRec(root, arg)
            }
        }

        syncMemory()
        recorder.record(
            codeLine = 18,
            event = VisualizationEvent.Info("AVL Tree balanced"),
            snapshot = snap(),
            variables = mapOf("root" to (root?.value?.toString() ?: "NULL"), "rootHeight" to h(root).toString()),
            explanation = "AVL operation complete. Tree is height-balanced (height = ${h(root)})."
        )

        return ExecutionResult(
            algorithmId = "avl_${operation.name.lowercase()}",
            title = "AVL ${operation.name.lowercase().replaceFirstChar { it.uppercase() }}",
            cppCode = cppCodeFor(operation),
            steps = recorder.build()
        )
    }

    private fun cppCodeFor(op: Operation): List<String> = listOf(
        "Node* avl${if (op == Operation.INSERT) "Insert" else "Delete"}(Node* node, int key) {",
        "    if (!node) return ${if (op == Operation.INSERT) "new Node(key)" else "nullptr"};",
        "    if (key < node->val) node->left = avlOp(node->left, key);",
        "    else if (key > node->val) node->right = avlOp(node->right, key);",
        "    else { /* handle equal / delete node */ }",
        "    // Update height & balance factor on unwind",
        "    node->height = 1 + max(height(node->left), height(node->right));",
        "    int bf = getBalance(node);",
        "    // Rebalance if |bf| > 1",
        "    if (bf > 1 && getBalance(node->left) >= 0)",
        "        return rightRotate(node); // LL",
        "    if (bf < -1 && getBalance(node->right) <= 0)",
        "        return leftRotate(node); // RR",
        "    if (bf > 1 && getBalance(node->left) < 0)",
        "        { node->left = leftRotate(node->left); return rightRotate(node); } // LR",
        "    if (bf < -1 && getBalance(node->right) > 0)",
        "        { node->right = rightRotate(node->right); return leftRotate(node); } // RL",
        "    return node;",
        "}"
    )
}
