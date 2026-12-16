package com.algovision.app.domain.algorithms.bst

import com.algovision.app.domain.engine.ExecutionRecorder
import com.algovision.app.domain.model.ExecutionResult
import com.algovision.app.domain.model.MemoryBlock
import com.algovision.app.domain.model.StructureSnapshot.TreeSnapshot
import com.algovision.app.domain.model.StructureSnapshot.TreeSnapshot.TreeNodeSnapshot
import com.algovision.app.domain.model.VisualizationEvent
import kotlin.math.max

object BstAlgorithms {

    enum class Operation {
        INSERT,
        SEARCH,
        DELETE,
        INORDER,
        PREORDER,
        POSTORDER,
        LEVEL_ORDER,
        HEIGHT,
        DIAMETER
    }

    private class BstNode(
        val id: Int,
        var value: Int,
        val address: String,
        var left: BstNode? = null,
        var right: BstNode? = null,
        var parent: BstNode? = null
    )

    fun execute(
        operation: Operation,
        initialValues: List<Int>,
        arg: Int = 25
    ): ExecutionResult {
        val recorder = ExecutionRecorder()
        var nextId = 1
        var root: BstNode? = null

        fun buildInsert(node: BstNode?, value: Int, parent: BstNode?): BstNode {
            if (node == null) {
                return BstNode(nextId++, value, recorder.allocateAddress(), parent = parent)
            }
            if (value < node.value) {
                node.left = buildInsert(node.left, value, node)
            } else if (value > node.value) {
                node.right = buildInsert(node.right, value, node)
            }
            return node
        }

        for (v in initialValues) {
            root = buildInsert(root, v, null)
        }

        fun syncMemory(highlightedIds: Set<Int> = emptySet()) {
            fun walk(n: BstNode?) {
                if (n == null) return
                recorder.putMemoryBlock(
                    MemoryBlock(
                        address = n.address,
                        label = "TreeNode(${n.value})",
                        data = n.value.toString(),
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
            traversalOrder: List<Int> = emptyList()
        ): TreeSnapshot {
            val list = mutableListOf<TreeNodeSnapshot>()
            fun collect(n: BstNode?) {
                if (n == null) return
                list.add(
                    TreeNodeSnapshot(
                        id = n.id,
                        value = n.value,
                        leftId = n.left?.id,
                        rightId = n.right?.id,
                        parentId = n.parent?.id,
                        address = n.address
                    )
                )
                collect(n.left)
                collect(n.right)
            }
            collect(root)
            return TreeSnapshot(
                nodes = list,
                rootId = root?.id,
                highlightedNodeIds = highlighted,
                comparingNodeIds = comparing,
                traversalOrder = traversalOrder
            )
        }

        syncMemory()
        recorder.record(
            codeLine = 1,
            event = VisualizationEvent.Info("Initialized BST"),
            snapshot = snap(),
            variables = mapOf("root" to (root?.value?.toString() ?: "NULL")),
            explanation = "Initialized Binary Search Tree with ${initialValues.size} initial values."
        )

        when (operation) {
            Operation.INSERT -> {
                fun insertRec(node: BstNode?, value: Int, parent: BstNode?): BstNode {
                    recorder.pushCall("insert", "node=${node?.value ?: "NULL"}, val=$value")
                    recorder.record(
                        codeLine = 1,
                        event = VisualizationEvent.RecursiveCall("insert", "node=${node?.value ?: "NULL"}, val=$value"),
                        snapshot = snap(highlighted = node?.let { setOf(it.id) } ?: emptySet()),
                        variables = mapOf("node" to (node?.value?.toString() ?: "NULL"), "val" to value.toString()),
                        explanation = "Entering insert(node=${node?.value ?: "NULL"}, val=$value)."
                    )
                    if (node == null) {
                        val addr = recorder.allocateAddress()
                        val created = BstNode(nextId++, value, addr, parent = parent)
                        recorder.putMemoryBlock(MemoryBlock(addr, "TreeNode($value)", value.toString(), leftAddress = "NULL", rightAddress = "NULL", highlighted = true))
                        recorder.record(
                            codeLine = 2,
                            event = VisualizationEvent.InsertNode(value.toString()),
                            snapshot = snap(highlighted = setOf(created.id)),
                            variables = mapOf("newNode" to addr, "val" to value.toString()),
                            explanation = "Reached NULL position. Allocated new TreeNode($value) at $addr."
                        )
                        recorder.popCall(addr)
                        return created
                    }
                    recorder.record(
                        codeLine = 3,
                        event = VisualizationEvent.CompareNodes(value.toString(), node.value.toString()),
                        snapshot = snap(comparing = setOf(node.id)),
                        variables = mapOf("val" to value.toString(), "node->val" to node.value.toString()),
                        explanation = "Comparing $value with node ${node.value}."
                    )
                    if (value < node.value) {
                        node.left = insertRec(node.left, value, node)
                    } else if (value > node.value) {
                        node.right = insertRec(node.right, value, node)
                    } else {
                        recorder.record(
                            codeLine = 7,
                            event = VisualizationEvent.Info("Duplicate value $value ignored"),
                            snapshot = snap(highlighted = setOf(node.id)),
                            variables = mapOf("val" to value.toString()),
                            explanation = "Value $value already exists in the BST; duplicates are skipped."
                        )
                    }
                    syncMemory(setOf(node.id))
                    recorder.popCall(node.address)
                    recorder.record(
                        codeLine = 8,
                        event = VisualizationEvent.ReturnFromCall("insert", node.value.toString()),
                        snapshot = snap(highlighted = setOf(node.id)),
                        variables = mapOf("returnNode" to node.value.toString()),
                        explanation = "Returning node ${node.value} up the recursion stack."
                    )
                    return node
                }
                root = insertRec(root, arg, null)
            }

            Operation.SEARCH -> {
                fun searchRec(node: BstNode?, target: Int): BstNode? {
                    recorder.pushCall("search", "node=${node?.value ?: "NULL"}, key=$target")
                    recorder.record(
                        codeLine = 1,
                        event = VisualizationEvent.RecursiveCall("search", "node=${node?.value ?: "NULL"}, key=$target"),
                        snapshot = snap(highlighted = node?.let { setOf(it.id) } ?: emptySet()),
                        variables = mapOf("node" to (node?.value?.toString() ?: "NULL"), "key" to target.toString()),
                        explanation = "Called search(node=${node?.value ?: "NULL"}, key=$target)."
                    )
                    if (node == null) {
                        recorder.record(
                            codeLine = 2,
                            event = VisualizationEvent.SearchNotFound(target.toString()),
                            snapshot = snap(),
                            variables = mapOf("result" to "NULL"),
                            explanation = "Reached NULL; $target is not in the BST."
                        )
                        recorder.popCall("NULL")
                        return null
                    }
                    recorder.record(
                        codeLine = 3,
                        event = VisualizationEvent.CompareNodes(target.toString(), node.value.toString()),
                        snapshot = snap(comparing = setOf(node.id)),
                        variables = mapOf("key" to target.toString(), "node->val" to node.value.toString()),
                        explanation = "Comparing target $target with current node ${node.value}."
                    )
                    val res = when {
                        node.value == target -> {
                            recorder.record(
                                codeLine = 4,
                                event = VisualizationEvent.SearchFound(target.toString(), node.address),
                                snapshot = snap(highlighted = setOf(node.id)),
                                variables = mapOf("found" to node.address),
                                explanation = "Match! Found $target at ${node.address}."
                            )
                            node
                        }
                        target < node.value -> searchRec(node.left, target)
                        else -> searchRec(node.right, target)
                    }
                    recorder.popCall(res?.address ?: "NULL")
                    return res
                }
                searchRec(root, arg)
            }

            Operation.DELETE -> {
                fun findMin(n: BstNode): BstNode {
                    var curr = n
                    while (curr.left != null) curr = curr.left!!
                    return curr
                }

                fun deleteRec(node: BstNode?, key: Int): BstNode? {
                    recorder.pushCall("deleteNode", "node=${node?.value ?: "NULL"}, key=$key")
                    recorder.record(
                        codeLine = 1,
                        event = VisualizationEvent.RecursiveCall("deleteNode", "node=${node?.value ?: "NULL"}, key=$key"),
                        snapshot = snap(highlighted = node?.let { setOf(it.id) } ?: emptySet()),
                        variables = mapOf("node" to (node?.value?.toString() ?: "NULL"), "key" to key.toString()),
                        explanation = "Entering deleteNode(node=${node?.value ?: "NULL"}, key=$key)."
                    )
                    if (node == null) {
                        recorder.record(
                            codeLine = 2,
                            event = VisualizationEvent.SearchNotFound(key.toString()),
                            snapshot = snap(),
                            variables = mapOf("key" to key.toString()),
                            explanation = "Key $key not found in this subtree."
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
                    if (key < node.value) {
                        node.left = deleteRec(node.left, key)
                        node.left?.parent = node
                    } else if (key > node.value) {
                        node.right = deleteRec(node.right, key)
                        node.right?.parent = node
                    } else {
                        // Found node to delete
                        if (node.left == null && node.right == null) {
                            recorder.markMemoryDeallocated(node.address)
                            recorder.record(
                                codeLine = 6,
                                event = VisualizationEvent.DeleteNode(node.value.toString(), "leaf"),
                                snapshot = snap(highlighted = setOf(node.id)),
                                variables = mapOf("case" to "Leaf node", "freed" to node.address),
                                explanation = "Case 1 (Leaf): ${node.value} has no children. Freeing ${node.address} and returning NULL."
                            )
                            recorder.popCall("NULL")
                            return null
                        } else if (node.left == null || node.right == null) {
                            val child = node.left ?: node.right
                            child?.parent = node.parent
                            recorder.markMemoryDeallocated(node.address)
                            recorder.record(
                                codeLine = 8,
                                event = VisualizationEvent.DeleteNode(node.value.toString(), "one child"),
                                snapshot = snap(highlighted = child?.let { setOf(it.id) } ?: emptySet()),
                                variables = mapOf("case" to "One child", "replacement" to (child?.value?.toString() ?: "NULL")),
                                explanation = "Case 2 (One Child): Replacing ${node.value} with its child ${child?.value} and freeing ${node.address}."
                            )
                            recorder.popCall(child?.address ?: "NULL")
                            return child
                        } else {
                            val successor = findMin(node.right!!)
                            recorder.record(
                                codeLine = 11,
                                event = VisualizationEvent.VisitNode(successor.value.toString()),
                                snapshot = snap(comparing = setOf(node.id, successor.id)),
                                variables = mapOf("case" to "Two children", "successor" to successor.value.toString()),
                                explanation = "Case 3 (Two Children): Found inorder successor ${successor.value} (minimum in right subtree)."
                            )
                            node.value = successor.value
                            syncMemory(setOf(node.id))
                            recorder.record(
                                codeLine = 12,
                                event = VisualizationEvent.UpdatePointer("node->val", successor.value.toString()),
                                snapshot = snap(highlighted = setOf(node.id)),
                                variables = mapOf("node->val" to node.value.toString()),
                                explanation = "Copied successor value ${successor.value} into node, now deleting duplicate ${successor.value} from right subtree."
                            )
                            node.right = deleteRec(node.right, successor.value)
                            node.right?.parent = node
                        }
                    }
                    syncMemory(setOf(node.id))
                    recorder.popCall(node.address)
                    return node
                }
                root = deleteRec(root, arg)
                syncMemory()
                recorder.record(
                    codeLine = 14,
                    event = VisualizationEvent.Info("BST deletion complete"),
                    snapshot = snap(),
                    variables = mapOf("root" to (root?.value?.toString() ?: "NULL")),
                    explanation = "Deletion complete. Updated BST structure."
                )
            }

            Operation.INORDER, Operation.PREORDER, Operation.POSTORDER -> {
                val order = mutableListOf<Int>()
                fun traverse(n: BstNode?) {
                    if (n == null) return
                    recorder.pushCall(operation.name.lowercase(), "node=${n.value}")
                    if (operation == Operation.PREORDER) {
                        order.add(n.value)
                        recorder.record(
                            codeLine = 3,
                            event = VisualizationEvent.VisitNode(n.value.toString()),
                            snapshot = snap(highlighted = setOf(n.id), traversalOrder = order.toList()),
                            variables = mapOf("visit" to n.value.toString(), "order" to order.joinToString()),
                            explanation = "Preorder: Visited ${n.value} before its left and right subtrees."
                        )
                    }
                    traverse(n.left)
                    if (operation == Operation.INORDER) {
                        order.add(n.value)
                        recorder.record(
                            codeLine = 4,
                            event = VisualizationEvent.VisitNode(n.value.toString()),
                            snapshot = snap(highlighted = setOf(n.id), traversalOrder = order.toList()),
                            variables = mapOf("visit" to n.value.toString(), "order" to order.joinToString()),
                            explanation = "Inorder: Visited ${n.value} after left subtree (produces sorted order in BST)."
                        )
                    }
                    traverse(n.right)
                    if (operation == Operation.POSTORDER) {
                        order.add(n.value)
                        recorder.record(
                            codeLine = 5,
                            event = VisualizationEvent.VisitNode(n.value.toString()),
                            snapshot = snap(highlighted = setOf(n.id), traversalOrder = order.toList()),
                            variables = mapOf("visit" to n.value.toString(), "order" to order.joinToString()),
                            explanation = "Postorder: Visited ${n.value} after both left and right subtrees."
                        )
                    }
                    recorder.popCall("void")
                }
                traverse(root)
            }

            Operation.LEVEL_ORDER -> {
                val order = mutableListOf<Int>()
                val queue = ArrayDeque<BstNode>()
                if (root != null) queue.addLast(root)
                while (queue.isNotEmpty()) {
                    val curr = queue.removeFirst()
                    order.add(curr.value)
                    recorder.record(
                        codeLine = 5,
                        event = VisualizationEvent.VisitNode(curr.value.toString()),
                        snapshot = snap(highlighted = setOf(curr.id), traversalOrder = order.toList()),
                        variables = mapOf("curr" to curr.value.toString(), "queue" to queue.map { it.value }.toString()),
                        explanation = "Dequeued ${curr.value} and added to level-order output; enqueuing its children."
                    )
                    curr.left?.let { queue.addLast(it) }
                    curr.right?.let { queue.addLast(it) }
                }
            }

            Operation.HEIGHT -> {
                fun heightRec(n: BstNode?): Int {
                    recorder.pushCall("height", "node=${n?.value ?: "NULL"}")
                    if (n == null) {
                        recorder.record(
                            codeLine = 2,
                            event = VisualizationEvent.ReturnFromCall("height", "0"),
                            snapshot = snap(),
                            variables = mapOf("node" to "NULL", "height" to "0"),
                            explanation = "Base case: NULL node has height 0."
                        )
                        recorder.popCall("0")
                        return 0
                    }
                    val lh = heightRec(n.left)
                    val rh = heightRec(n.right)
                    val h = 1 + max(lh, rh)
                    recorder.record(
                        codeLine = 5,
                        event = VisualizationEvent.UpdateHeight(n.value.toString(), h),
                        snapshot = snap(highlighted = setOf(n.id)),
                        variables = mapOf("node" to n.value.toString(), "leftH" to lh.toString(), "rightH" to rh.toString(), "height" to h.toString()),
                        explanation = "Height at ${n.value} = 1 + max($lh, $rh) = $h."
                    )
                    recorder.popCall(h.toString())
                    return h
                }
                heightRec(root)
            }

            Operation.DIAMETER -> {
                var maxDiameter = 0
                fun diameterRec(n: BstNode?): Int {
                    recorder.pushCall("diameterHeight", "node=${n?.value ?: "NULL"}")
                    if (n == null) {
                        recorder.popCall("0")
                        return 0
                    }
                    val lh = diameterRec(n.left)
                    val rh = diameterRec(n.right)
                    val localDiam = lh + rh
                    if (localDiam > maxDiameter) maxDiameter = localDiam
                    recorder.record(
                        codeLine = 6,
                        event = VisualizationEvent.Info("Diameter at ${n.value} = $localDiam (best=$maxDiameter)"),
                        snapshot = snap(highlighted = setOf(n.id)),
                        variables = mapOf("node" to n.value.toString(), "lh+rh" to localDiam.toString(), "maxDiameter" to maxDiameter.toString()),
                        explanation = "Path through ${n.value} has length $lh + $rh = $localDiam. Global max diameter = $maxDiameter."
                    )
                    val h = 1 + max(lh, rh)
                    recorder.popCall(h.toString())
                    return h
                }
                diameterRec(root)
            }
        }

        return ExecutionResult(
            algorithmId = "bst_${operation.name.lowercase()}",
            title = "BST ${operation.name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }}",
            cppCode = cppCodeFor(operation),
            steps = recorder.build()
        )
    }

    private fun cppCodeFor(op: Operation): List<String> = when (op) {
        Operation.INSERT -> listOf(
            "Node* insert(Node* node, int val) {",
            "    if (!node) return new Node(val);",
            "    if (val < node->val)",
            "        node->left = insert(node->left, val);",
            "    else if (val > node->val)",
            "        node->right = insert(node->right, val);",
            "    // ignore duplicates",
            "    return node;",
            "}"
        )
        Operation.SEARCH -> listOf(
            "Node* search(Node* node, int key) {",
            "    if (!node) return nullptr;",
            "    if (node->val == key)",
            "        return node;",
            "    if (key < node->val) return search(node->left, key);",
            "    return search(node->right, key);",
            "}"
        )
        Operation.DELETE -> listOf(
            "Node* deleteNode(Node* node, int key) {",
            "    if (!node) return nullptr;",
            "    if (key < node->val) node->left = deleteNode(node->left, key);",
            "    else if (key > node->val) node->right = deleteNode(node->right, key);",
            "    else {",
            "        if (!node->left && !node->right) { delete node; return nullptr; }",
            "        if (!node->left || !node->right) {",
            "            Node* child = node->left ? node->left : node->right; delete node; return child;",
            "        }",
            "        Node* succ = findMin(node->right);",
            "        node->val = succ->val;",
            "        node->right = deleteNode(node->right, succ->val);",
            "    }",
            "    return node;",
            "}"
        )
        Operation.INORDER, Operation.PREORDER, Operation.POSTORDER -> listOf(
            "void traverse(Node* node) {",
            "    if (!node) return;",
            "    // preorder: visit(node);",
            "    traverse(node->left); // inorder: visit(node);",
            "    traverse(node->right); // postorder: visit(node);",
            "}"
        )
        Operation.LEVEL_ORDER -> listOf(
            "void levelOrder(Node* root) {",
            "    if (!root) return;",
            "    queue<Node*> q; q.push(root);",
            "    while (!q.empty()) {",
            "        Node* curr = q.front(); q.pop(); visit(curr);",
            "        if (curr->left) q.push(curr->left);",
            "        if (curr->right) q.push(curr->right);",
            "    }",
            "}"
        )
        Operation.HEIGHT -> listOf(
            "int height(Node* node) {",
            "    if (!node) return 0;",
            "    int lh = height(node->left);",
            "    int rh = height(node->right);",
            "    return 1 + max(lh, rh);",
            "}"
        )
        Operation.DIAMETER -> listOf(
            "int diameterHeight(Node* node, int& ans) {",
            "    if (!node) return 0;",
            "    int lh = diameterHeight(node->left, ans);",
            "    int rh = diameterHeight(node->right, ans);",
            "    ans = max(ans, lh + rh);",
            "    return 1 + max(lh, rh);",
            "}"
        )
    }
}
