package com.algovision.app.data.local

import com.algovision.app.domain.engine.AlgorithmRunner
import com.algovision.app.domain.model.AlgorithmCategory
import com.algovision.app.domain.model.AlgorithmDefinition

object AlgorithmCatalog {

    private fun def(
        id: String,
        title: String,
        category: AlgorithmCategory,
        shortSummary: String,
        introduction: String,
        problemSolved: String,
        howItWorks: String,
        timeBest: String,
        timeAverage: String,
        timeWorst: String,
        spaceComplexity: String,
        commonMistakes: List<String>,
        relatedIds: List<String>
    ): AlgorithmDefinition = AlgorithmDefinition(
        id = id,
        title = title,
        category = category,
        shortSummary = shortSummary,
        introduction = introduction,
        problemSolved = problemSolved,
        howItWorks = howItWorks,
        cppCode = AlgorithmRunner.runDefault(id).cppCode,
        timeBest = timeBest,
        timeAverage = timeAverage,
        timeWorst = timeWorst,
        spaceComplexity = spaceComplexity,
        commonMistakes = commonMistakes,
        relatedIds = relatedIds
    )

    val allAlgorithms: List<AlgorithmDefinition> = listOf(
        // Linked Lists
        def(
            id = "ll_singly_insert",
            title = "Singly Linked List: Insertion",
            category = AlgorithmCategory.LINKED_LISTS,
            shortSummary = "Allocate a node and rewire next pointers in O(1) at head or O(n) at tail.",
            introduction = "A Singly Linked List stores elements in non-contiguous heap nodes where each node holds data and a single pointer to the next node.",
            problemSolved = "Dynamic sequences that require frequent insertions/deletions without shifting contiguous array elements.",
            howItWorks = "Allocate a new node, traverse until the target predecessor if inserting in the middle or at the tail, then update next pointers.",
            timeBest = "O(1) at head",
            timeAverage = "O(n)",
            timeWorst = "O(n)",
            spaceComplexity = "O(1) auxiliary",
            commonMistakes = listOf(
                "Losing the head reference by overwriting head before saving newNode->next = head.",
                "Dereferencing nullptr when the list is initially empty.",
                "Forgetting to handle position == 0 separately."
            ),
            relatedIds = listOf("ll_singly_delete", "ll_singly_reverse", "ll_doubly_insert")
        ),
        def(
            id = "ll_singly_delete",
            title = "Singly Linked List: Deletion",
            category = AlgorithmCategory.LINKED_LISTS,
            shortSummary = "Bypass a target node and free its memory safely.",
            introduction = "Deleting a node from a singly linked list requires updating the predecessor's next pointer to skip the removed node.",
            problemSolved = "Removing elements from a dynamic sequence while reclaiming heap memory.",
            howItWorks = "Locate the predecessor node, save target = prev->next, set prev->next = target->next, and delete target.",
            timeBest = "O(1) at head",
            timeAverage = "O(n)",
            timeWorst = "O(n)",
            spaceComplexity = "O(1) auxiliary",
            commonMistakes = listOf(
                "Deleting a node before saving its next pointer.",
                "Memory leaks from forgetting delete target in C++.",
                "Off-by-one traversal stopping at target instead of prev."
            ),
            relatedIds = listOf("ll_singly_insert", "ll_singly_reverse")
        ),
        def(
            id = "ll_singly_reverse",
            title = "Singly Linked List: Reverse",
            category = AlgorithmCategory.LINKED_LISTS,
            shortSummary = "In-place three-pointer reversal (prev, curr, next).",
            introduction = "Reversing a singly linked list flips every node's next pointer to point to its predecessor.",
            problemSolved = "Reordering a linked sequence in-place without allocating a second list.",
            howItWorks = "Maintain prev, curr, and next pointers. Save curr->next, point curr->next to prev, advance prev and curr.",
            timeBest = "O(n)",
            timeAverage = "O(n)",
            timeWorst = "O(n)",
            spaceComplexity = "O(1)",
            commonMistakes = listOf(
                "Overwriting curr->next before saving next.",
                "Returning the old head instead of prev at the end."
            ),
            relatedIds = listOf("ll_singly_insert", "ll_doubly_insert")
        ),
        def(
            id = "ll_doubly_insert",
            title = "Doubly Linked List: Insertion",
            category = AlgorithmCategory.LINKED_LISTS,
            shortSummary = "Bidirectional nodes maintaining both next and prev pointers.",
            introduction = "Each node in a Doubly Linked List stores pointers to both its successor and predecessor, enabling O(1) bidirectional navigation.",
            problemSolved = "Efficient insertion and deletion when you need to traverse or unlink in both directions.",
            howItWorks = "Link newNode->next and newNode->prev first, then update neighbor prev/next pointers.",
            timeBest = "O(1)",
            timeAverage = "O(n)",
            timeWorst = "O(n)",
            spaceComplexity = "O(1) auxiliary",
            commonMistakes = listOf(
                "Updating only next and forgetting to rewire prev pointers.",
                "Dereferencing nextNode->prev when inserting at the tail (nextNode is nullptr)."
            ),
            relatedIds = listOf("ll_singly_insert", "ll_circular_traverse")
        ),
        def(
            id = "ll_circular_traverse",
            title = "Circular Linked List: Traversal",
            category = AlgorithmCategory.LINKED_LISTS,
            shortSummary = "Tail points back to head, forming a closed ring.",
            introduction = "In a Circular Linked List, there is no NULL terminator; the last node's next pointer points back to head.",
            problemSolved = "Round-robin scheduling, cyclic buffers, and repeating playlists.",
            howItWorks = "Start at head and advance curr = curr->next until curr returns to head.",
            timeBest = "O(n)",
            timeAverage = "O(n)",
            timeWorst = "O(n)",
            spaceComplexity = "O(1)",
            commonMistakes = listOf(
                "Writing while (curr != nullptr) which causes an infinite loop.",
                "Forgetting to check for an empty list before starting a do-while loop."
            ),
            relatedIds = listOf("ll_singly_insert", "queue_circular")
        ),

        // BST
        def(
            id = "bst_insert",
            title = "BST: Insertion",
            category = AlgorithmCategory.BST,
            shortSummary = "Recursively descend left or right until a NULL slot is found.",
            introduction = "A Binary Search Tree maintains the invariant that every left descendant is smaller and every right descendant is larger.",
            problemSolved = "Dynamic ordered storage supporting fast lookup, insertion, and range queries.",
            howItWorks = "Compare the key with the current node; recurse left if smaller, right if larger, and allocate a new node at nullptr.",
            timeBest = "O(log n)",
            timeAverage = "O(log n)",
            timeWorst = "O(n) skewed",
            spaceComplexity = "O(h) recursion stack",
            commonMistakes = listOf(
                "Forgetting to assign node->left = insert(node->left, val).",
                "Assuming BSTs are always balanced without rotations."
            ),
            relatedIds = listOf("bst_search", "bst_delete", "avl_insert")
        ),
        def(
            id = "bst_search",
            title = "BST: Search",
            category = AlgorithmCategory.BST,
            shortSummary = "Discard half the subtree at each comparison.",
            introduction = "BST search exploits the ordering property to navigate directly toward the target key.",
            problemSolved = "Fast membership testing and key lookup in dynamic ordered data.",
            howItWorks = "At each node, return if equal, recurse left if key < node->val, or recurse right if key > node->val.",
            timeBest = "O(1)",
            timeAverage = "O(log n)",
            timeWorst = "O(n) skewed",
            spaceComplexity = "O(h) recursion stack",
            commonMistakes = listOf(
                "Not checking if node == nullptr before reading node->val."
            ),
            relatedIds = listOf("bst_insert", "binary_search")
        ),
        def(
            id = "bst_delete",
            title = "BST: Deletion (All 3 Cases)",
            category = AlgorithmCategory.BST,
            shortSummary = "Handles leaf, one-child, and two-child (inorder successor) deletion.",
            introduction = "Deleting from a BST must preserve the BST ordering invariant across all three structural cases.",
            problemSolved = "Removing keys from an ordered tree without rebuilding the structure.",
            howItWorks = "Leaf: return nullptr. One child: return the child. Two children: copy the minimum node from the right subtree (inorder successor) and recursively delete that successor.",
            timeBest = "O(log n)",
            timeAverage = "O(log n)",
            timeWorst = "O(n) skewed",
            spaceComplexity = "O(h) recursion stack",
            commonMistakes = listOf(
                "Forgetting to delete the duplicate successor node after copying its value.",
                "Memory leaks when unlinking leaf or one-child nodes."
            ),
            relatedIds = listOf("bst_insert", "avl_delete")
        ),
        def(
            id = "bst_inorder",
            title = "BST: Inorder Traversal",
            category = AlgorithmCategory.BST,
            shortSummary = "Left → Node → Right; produces sorted output on a BST.",
            introduction = "Inorder traversal visits the left subtree, then the current node, then the right subtree.",
            problemSolved = "Extracting all elements of a BST in ascending sorted order.",
            howItWorks = "Recursively traverse left, process node, then recursively traverse right.",
            timeBest = "O(n)",
            timeAverage = "O(n)",
            timeWorst = "O(n)",
            spaceComplexity = "O(h)",
            commonMistakes = listOf("Mixing up visit placement between preorder, inorder, and postorder."),
            relatedIds = listOf("bst_preorder", "bst_postorder", "bst_level_order")
        ),
        def(
            id = "bst_preorder",
            title = "BST: Preorder Traversal",
            category = AlgorithmCategory.BST,
            shortSummary = "Node → Left → Right; useful for serializing tree structure.",
            introduction = "Preorder traversal visits the root before either of its subtrees.",
            problemSolved = "Cloning or serializing a binary tree so it can be reconstructed.",
            howItWorks = "Visit node, recurse left, recurse right.",
            timeBest = "O(n)",
            timeAverage = "O(n)",
            timeWorst = "O(n)",
            spaceComplexity = "O(h)",
            commonMistakes = listOf("Confusing preorder with level-order traversal."),
            relatedIds = listOf("bst_inorder", "bst_postorder")
        ),
        def(
            id = "bst_postorder",
            title = "BST: Postorder Traversal",
            category = AlgorithmCategory.BST,
            shortSummary = "Left → Right → Node; ideal for deleting trees bottom-up.",
            introduction = "Postorder traversal processes both children before visiting the parent node.",
            problemSolved = "Bottom-up tree computations like freeing memory, height, and expression evaluation.",
            howItWorks = "Recurse left, recurse right, then visit node.",
            timeBest = "O(n)",
            timeAverage = "O(n)",
            timeWorst = "O(n)",
            spaceComplexity = "O(h)",
            commonMistakes = listOf("Freeing parent before children in C++ destructors."),
            relatedIds = listOf("bst_inorder", "bst_height")
        ),
        def(
            id = "bst_level_order",
            title = "BST: Level-Order Traversal",
            category = AlgorithmCategory.BST,
            shortSummary = "Breadth-first traversal using a FIFO queue.",
            introduction = "Level-order traversal visits nodes depth by depth from top to bottom, left to right.",
            problemSolved = "Finding shortest path to a leaf or printing a tree level by level.",
            howItWorks = "Push root to a queue; while non-empty, pop front, visit it, and enqueue its non-null children.",
            timeBest = "O(n)",
            timeAverage = "O(n)",
            timeWorst = "O(n)",
            spaceComplexity = "O(w) max width",
            commonMistakes = listOf("Forgetting to check if root is nullptr before pushing to the queue."),
            relatedIds = listOf("graph_bfs", "bst_inorder")
        ),
        def(
            id = "bst_height",
            title = "Tree Height",
            category = AlgorithmCategory.BST,
            shortSummary = "Computes 1 + max(leftHeight, rightHeight) recursively.",
            introduction = "The height of a binary tree is the number of nodes along the longest path from root to a leaf.",
            problemSolved = "Measuring tree balance and recursion depth.",
            howItWorks = "Base case nullptr returns 0; otherwise return 1 + max(height(left), height(right)).",
            timeBest = "O(n)",
            timeAverage = "O(n)",
            timeWorst = "O(n)",
            spaceComplexity = "O(h)",
            commonMistakes = listOf("Confusing node-count height (base 0) with edge-count height (base -1)."),
            relatedIds = listOf("bst_diameter", "avl_insert")
        ),
        def(
            id = "bst_diameter",
            title = "Tree Diameter",
            category = AlgorithmCategory.BST,
            shortSummary = "Longest path between any two nodes in O(n).",
            introduction = "The diameter of a tree is the length of the longest path between any two nodes, which may or may not pass through the root.",
            problemSolved = "Computing worst-case network distance in tree topologies.",
            howItWorks = "At each node, compute left and right heights, update global max with lh + rh, and return 1 + max(lh, rh).",
            timeBest = "O(n)",
            timeAverage = "O(n)",
            timeWorst = "O(n)",
            spaceComplexity = "O(h)",
            commonMistakes = listOf("Recomputing height inside every node, turning O(n) into O(n²)."),
            relatedIds = listOf("bst_height", "bst_postorder")
        ),

        // AVL
        def(
            id = "avl_insert",
            title = "AVL Tree: Insertion & Rotations",
            category = AlgorithmCategory.AVL,
            shortSummary = "Self-balancing BST using LL, RR, LR, and RL rotations.",
            introduction = "An AVL Tree keeps the balance factor (height(left) - height(right)) of every node in {-1, 0, +1}.",
            problemSolved = "Guaranteeing O(log n) worst-case height even on sorted insertions.",
            howItWorks = "Insert like a BST, then on recursive unwind update height, compute balance factor, and apply LL, RR, LR, or RL rotation if |BF| > 1.",
            timeBest = "O(log n)",
            timeAverage = "O(log n)",
            timeWorst = "O(log n)",
            spaceComplexity = "O(log n)",
            commonMistakes = listOf(
                "Forgetting to update heights of rotated nodes bottom-up (y before x).",
                "Confusing LR and RL double rotations."
            ),
            relatedIds = listOf("avl_delete", "bst_insert")
        ),
        def(
            id = "avl_delete",
            title = "AVL Tree: Deletion & Rebalancing",
            category = AlgorithmCategory.AVL,
            shortSummary = "Deletes a node and rebalances every ancestor on the unwind path.",
            introduction = "Unlike insertion which needs at most one rotation, AVL deletion can require rebalancing at multiple ancestors.",
            problemSolved = "Maintaining strict O(log n) height after arbitrary deletions.",
            howItWorks = "Perform standard BST deletion, then update height and rebalance every ancestor returning up the call stack.",
            timeBest = "O(log n)",
            timeAverage = "O(log n)",
            timeWorst = "O(log n)",
            spaceComplexity = "O(log n)",
            commonMistakes = listOf("Stopping rebalancing after the first rotation during deletion."),
            relatedIds = listOf("avl_insert", "bst_delete")
        ),

        // Stacks
        def(
            id = "stack_array",
            title = "Array-Based Stack",
            category = AlgorithmCategory.STACKS,
            shortSummary = "Fixed-capacity LIFO stack with O(1) push, pop, and peek.",
            introduction = "An array-based stack tracks a top index initialized to -1 and grows upward in contiguous memory.",
            problemSolved = "Function call frames, undo history, and expression parsing.",
            howItWorks = "Push increments top and writes arr[top]; pop reads arr[top] and decrements top. Guards against overflow and underflow.",
            timeBest = "O(1)",
            timeAverage = "O(1)",
            timeWorst = "O(1)",
            spaceComplexity = "O(n)",
            commonMistakes = listOf("Not checking top == CAPACITY - 1 before pushing (Overflow)."),
            relatedIds = listOf("stack_linked", "queue_array")
        ),
        def(
            id = "stack_linked",
            title = "Linked-List Stack",
            category = AlgorithmCategory.STACKS,
            shortSummary = "Dynamic LIFO stack allocating nodes at the head.",
            introduction = "A linked-list stack uses the list head as the top of the stack so push and pop never require resizing.",
            problemSolved = "Unbounded LIFO storage without contiguous capacity limits.",
            howItWorks = "Push allocates a node and links newNode->next = top; pop unlinks top and frees memory.",
            timeBest = "O(1)",
            timeAverage = "O(1)",
            timeWorst = "O(1)",
            spaceComplexity = "O(n)",
            commonMistakes = listOf("Popping when top == nullptr without checking for underflow."),
            relatedIds = listOf("stack_array", "ll_singly_insert")
        ),

        // Queues
        def(
            id = "queue_array",
            title = "Array-Based Queue",
            category = AlgorithmCategory.QUEUES,
            shortSummary = "FIFO buffer with front and rear indices.",
            introduction = "A linear array queue enqueues at rear and dequeues from front.",
            problemSolved = "Task scheduling, buffering, and breadth-first search.",
            howItWorks = "Increment rear on enqueue and front on dequeue; note that linear arrays cannot reuse freed front slots.",
            timeBest = "O(1)",
            timeAverage = "O(1)",
            timeWorst = "O(1)",
            spaceComplexity = "O(n)",
            commonMistakes = listOf("Failing to reset front = rear = -1 when the last element is dequeued."),
            relatedIds = listOf("queue_circular", "queue_linked")
        ),
        def(
            id = "queue_linked",
            title = "Linked-List Queue",
            category = AlgorithmCategory.QUEUES,
            shortSummary = "Dynamic FIFO queue with head (front) and tail (rear) pointers.",
            introduction = "A linked queue avoids fixed capacity by allocating nodes at rear and freeing nodes from front.",
            problemSolved = "Unbounded FIFO queues with O(1) enqueue and dequeue.",
            howItWorks = "Enqueue appends at tail; dequeue removes from head and updates head = head->next.",
            timeBest = "O(1)",
            timeAverage = "O(1)",
            timeWorst = "O(1)",
            spaceComplexity = "O(n)",
            commonMistakes = listOf("Forgetting to set rear = nullptr when the last node is dequeued."),
            relatedIds = listOf("queue_array", "queue_circular")
        ),
        def(
            id = "queue_circular",
            title = "Circular Queue",
            category = AlgorithmCategory.QUEUES,
            shortSummary = "Ring buffer using modulo wrap-around (rear + 1) % capacity.",
            introduction = "A Circular Queue wraps rear and front around the end of the array to reuse vacated slots.",
            problemSolved = "Fixed-memory streaming buffers, OS schedulers, and hardware IO queues.",
            howItWorks = "Advance rear = (rear + 1) % capacity on enqueue and front = (front + 1) % capacity on dequeue.",
            timeBest = "O(1)",
            timeAverage = "O(1)",
            timeWorst = "O(1)",
            spaceComplexity = "O(n)",
            commonMistakes = listOf("Not distinguishing full vs empty states without tracking size."),
            relatedIds = listOf("queue_array", "ll_circular_traverse")
        ),

        // Heaps
        def(
            id = "heap_min",
            title = "Min Heap: Insert & Heapify-Up",
            category = AlgorithmCategory.HEAPS,
            shortSummary = "Complete binary tree where every parent <= its children.",
            introduction = "A Min Heap stores the minimum element at index 0 while representing a complete binary tree inside a flat array.",
            problemSolved = "Priority queues, Dijkstra's algorithm, and streaming top-K queries.",
            howItWorks = "Append the new value at the end and bubble it up (Heapify-Up) while it is smaller than its parent at (i - 1) / 2.",
            timeBest = "O(1)",
            timeAverage = "O(log n)",
            timeWorst = "O(log n)",
            spaceComplexity = "O(1) auxiliary",
            commonMistakes = listOf("Using 1-based parent/child formulas on a 0-based array."),
            relatedIds = listOf("heap_max", "heap_build", "heap_sort")
        ),
        def(
            id = "heap_max",
            title = "Max Heap: Extract & Heapify-Down",
            category = AlgorithmCategory.HEAPS,
            shortSummary = "Extracts root max and restores heap property downward.",
            introduction = "A Max Heap keeps the largest element at the root and supports O(log n) extraction.",
            problemSolved = "Scheduling highest-priority tasks and implementing Heap Sort.",
            howItWorks = "Replace root with the last element, shrink size, and sink the new root down (Heapify-Down) by swapping with its larger child.",
            timeBest = "O(log n)",
            timeAverage = "O(log n)",
            timeWorst = "O(log n)",
            spaceComplexity = "O(1) auxiliary",
            commonMistakes = listOf("Forgetting to check if right child index < heapSize."),
            relatedIds = listOf("heap_min", "heap_sort")
        ),
        def(
            id = "heap_build",
            title = "Build Heap (Bottom-Up)",
            category = AlgorithmCategory.HEAPS,
            shortSummary = "Converts an arbitrary array into a heap in O(n) time.",
            introduction = "Floyd's bottom-up Build Heap algorithm heapifies internal nodes from n/2 - 1 down to 0.",
            problemSolved = "Constructing a priority queue from an existing array in linear time.",
            howItWorks = "Skip leaf nodes (indices >= n/2) and call heapifyDown from n/2 - 1 down to 0.",
            timeBest = "O(n)",
            timeAverage = "O(n)",
            timeWorst = "O(n)",
            spaceComplexity = "O(1)",
            commonMistakes = listOf("Thinking bottom-up Build Heap takes O(n log n) instead of O(n)."),
            relatedIds = listOf("heap_min", "heap_sort")
        ),

        // Hash Tables
        def(
            id = "hash_chaining",
            title = "Hash Table: Separate Chaining",
            category = AlgorithmCategory.HASH_TABLES,
            shortSummary = "Resolves hash collisions with linked buckets.",
            introduction = "Separate Chaining stores a linked list (chain) at each bucket index so colliding keys coexist cleanly.",
            problemSolved = "Average O(1) dictionary lookup, insertion, and deletion.",
            howItWorks = "Compute bucket = abs(key) % TABLE_SIZE and insert, search, or erase within buckets[bucket].",
            timeBest = "O(1)",
            timeAverage = "O(1 + α)",
            timeWorst = "O(n)",
            spaceComplexity = "O(n + m)",
            commonMistakes = listOf("Using a poor hash function or failing to handle negative keys with modulo."),
            relatedIds = listOf("hash_linear_probing")
        ),
        def(
            id = "hash_linear_probing",
            title = "Hash Table: Linear Probing",
            category = AlgorithmCategory.HASH_TABLES,
            shortSummary = "Open addressing that probes (idx + 1) % size on collision.",
            introduction = "Linear Probing stores all keys directly inside the table array and resolves collisions by scanning consecutive slots.",
            problemSolved = "Cache-friendly hash tables without per-node pointer overhead.",
            howItWorks = "Start at hash(key) and advance (idx + 1) % TABLE_SIZE until an EMPTY slot or matching key is found. Deletions use DELETED tombstones.",
            timeBest = "O(1)",
            timeAverage = "O(1 / (1 - α))",
            timeWorst = "O(n)",
            spaceComplexity = "O(m)",
            commonMistakes = listOf(
                "Setting a deleted slot to EMPTY instead of DELETED, which breaks search chains for later keys.",
                "Primary clustering when load factor approaches 1."
            ),
            relatedIds = listOf("hash_chaining")
        ),

        // Graphs
        def(
            id = "graph_bfs",
            title = "Breadth-First Search (BFS)",
            category = AlgorithmCategory.GRAPHS,
            shortSummary = "Level-by-level graph traversal using a FIFO queue.",
            introduction = "BFS explores all neighbors at distance d before exploring vertices at distance d + 1.",
            problemSolved = "Finding shortest paths in unweighted graphs and discovering connected components.",
            howItWorks = "Mark start visited, enqueue it, then repeatedly dequeue u and enqueue all unvisited neighbors of u.",
            timeBest = "O(V + E)",
            timeAverage = "O(V + E)",
            timeWorst = "O(V + E)",
            spaceComplexity = "O(V)",
            commonMistakes = listOf(
                "Marking vertices visited on dequeue instead of on enqueue (causes duplicate queue entries).",
                "Forgetting disconnected components."
            ),
            relatedIds = listOf("graph_dfs", "bst_level_order")
        ),
        def(
            id = "graph_dfs",
            title = "Depth-First Search (DFS)",
            category = AlgorithmCategory.GRAPHS,
            shortSummary = "Explores as deep as possible along each branch before backtracking.",
            introduction = "DFS traverses a graph by following unvisited edges recursively until a dead end is reached.",
            problemSolved = "Cycle detection, topological sorting, connected components, and pathfinding.",
            howItWorks = "Mark u visited, then recursively call dfs(v) for every unvisited neighbor v.",
            timeBest = "O(V + E)",
            timeAverage = "O(V + E)",
            timeWorst = "O(V + E)",
            spaceComplexity = "O(V)",
            commonMistakes = listOf("Infinite recursion on cyclic graphs when visited[] is not updated before recursing."),
            relatedIds = listOf("graph_bfs", "bst_preorder")
        ),

        // Sorting
        def(
            id = "bubble_sort",
            title = "Bubble Sort",
            category = AlgorithmCategory.SORTING,
            shortSummary = "Repeatedly swaps adjacent out-of-order elements.",
            introduction = "Bubble Sort compares adjacent pairs and bubbles the largest remaining element to the end of each pass.",
            problemSolved = "Introductory comparison sorting and detecting nearly sorted arrays.",
            howItWorks = "Run nested loops comparing arr[j] and arr[j+1]; swap if arr[j] > arr[j+1]. Stop early if no swaps occur.",
            timeBest = "O(n)",
            timeAverage = "O(n²)",
            timeWorst = "O(n²)",
            spaceComplexity = "O(1)",
            commonMistakes = listOf("Comparing arr[n-1] with arr[n] (out-of-bounds) in the inner loop."),
            relatedIds = listOf("selection_sort", "insertion_sort")
        ),
        def(
            id = "selection_sort",
            title = "Selection Sort",
            category = AlgorithmCategory.SORTING,
            shortSummary = "Selects the minimum element from the unsorted suffix each pass.",
            introduction = "Selection Sort partitions the array into a sorted prefix and unsorted suffix, performing at most n - 1 swaps.",
            problemSolved = "Sorting when write/swap operations are expensive.",
            howItWorks = "Find minIdx in [i..n-1] and swap arr[i] with arr[minIdx].",
            timeBest = "O(n²)",
            timeAverage = "O(n²)",
            timeWorst = "O(n²)",
            spaceComplexity = "O(1)",
            commonMistakes = listOf("Assuming Selection Sort is stable by default."),
            relatedIds = listOf("bubble_sort", "insertion_sort")
        ),
        def(
            id = "insertion_sort",
            title = "Insertion Sort",
            category = AlgorithmCategory.SORTING,
            shortSummary = "Inserts each element into its sorted prefix by shifting larger items.",
            introduction = "Insertion Sort builds the sorted array one item at a time, just like sorting playing cards in hand.",
            problemSolved = "Fast sorting of small or nearly sorted datasets.",
            howItWorks = "Pick key = arr[i], shift elements > key one position right, then place key in the gap.",
            timeBest = "O(n)",
            timeAverage = "O(n²)",
            timeWorst = "O(n²)",
            spaceComplexity = "O(1)",
            commonMistakes = listOf("Checking arr[j] > key before verifying j >= 0."),
            relatedIds = listOf("bubble_sort", "merge_sort")
        ),
        def(
            id = "merge_sort",
            title = "Merge Sort",
            category = AlgorithmCategory.SORTING,
            shortSummary = "Stable O(n log n) divide-and-conquer sorting.",
            introduction = "Merge Sort recursively splits the array in half and merges sorted halves back together.",
            problemSolved = "Guaranteed O(n log n) stable sorting for large datasets.",
            howItWorks = "Divide at mid = l + (r - l) / 2, sort left and right halves, then merge two sorted subarrays.",
            timeBest = "O(n log n)",
            timeAverage = "O(n log n)",
            timeWorst = "O(n log n)",
            spaceComplexity = "O(n)",
            commonMistakes = listOf("Integer overflow in (l + r) / 2 and forgetting to copy remaining tail elements during merge."),
            relatedIds = listOf("quick_sort", "heap_sort")
        ),
        def(
            id = "quick_sort",
            title = "Quick Sort",
            category = AlgorithmCategory.SORTING,
            shortSummary = "In-place divide-and-conquer sorting via pivot partitioning.",
            introduction = "Quick Sort chooses a pivot, partitions smaller elements left and larger elements right, and recurses on both sides.",
            problemSolved = "Fast in-place general-purpose sorting with strong cache locality.",
            howItWorks = "Partition [low..high] around pivot arr[high], place pivot at pi, then recurse on [low..pi-1] and [pi+1..high].",
            timeBest = "O(n log n)",
            timeAverage = "O(n log n)",
            timeWorst = "O(n²)",
            spaceComplexity = "O(log n) avg stack",
            commonMistakes = listOf("Recursing on [low..pi] instead of [low..pi-1], causing infinite recursion."),
            relatedIds = listOf("merge_sort", "heap_sort")
        ),
        def(
            id = "heap_sort",
            title = "Heap Sort",
            category = AlgorithmCategory.SORTING,
            shortSummary = "In-place O(n log n) sorting using a Max Heap.",
            introduction = "Heap Sort builds a max heap and repeatedly extracts the maximum element to the end of the array.",
            problemSolved = "Guaranteed O(n log n) sorting with O(1) auxiliary space.",
            howItWorks = "Build max heap, swap arr[0] with arr[i], and heapify(i, 0) for i from n - 1 down to 1.",
            timeBest = "O(n log n)",
            timeAverage = "O(n log n)",
            timeWorst = "O(n log n)",
            spaceComplexity = "O(1)",
            commonMistakes = listOf("Passing n instead of i as the active heap size after swapping root to the end."),
            relatedIds = listOf("heap_max", "quick_sort", "merge_sort")
        ),

        // Searching
        def(
            id = "linear_search",
            title = "Linear Search",
            category = AlgorithmCategory.SEARCHING,
            shortSummary = "Sequential scan checking each element from index 0.",
            introduction = "Linear Search checks every element in order until a match is found or the array ends.",
            problemSolved = "Searching unsorted arrays or small lists without preprocessing.",
            howItWorks = "Iterate i from 0 to n - 1; return i if arr[i] == target, else return -1.",
            timeBest = "O(1)",
            timeAverage = "O(n)",
            timeWorst = "O(n)",
            spaceComplexity = "O(1)",
            commonMistakes = listOf("Returning -1 inside the loop on the first mismatch."),
            relatedIds = listOf("binary_search")
        ),
        def(
            id = "binary_search",
            title = "Binary Search",
            category = AlgorithmCategory.SEARCHING,
            shortSummary = "Halves a sorted search space in O(log n) steps.",
            introduction = "Binary Search compares the target with the middle element of a sorted array and discards half the range each step.",
            problemSolved = "Logarithmic-time lookup on sorted collections.",
            howItWorks = "Maintain low and high; compute mid = low + (high - low) / 2; adjust low = mid + 1 or high = mid - 1.",
            timeBest = "O(1)",
            timeAverage = "O(log n)",
            timeWorst = "O(log n)",
            spaceComplexity = "O(1)",
            commonMistakes = listOf(
                "Running Binary Search on an unsorted array.",
                "Using while (low < high) when returning mid directly, missing single-element ranges."
            ),
            relatedIds = listOf("linear_search", "bst_search")
        )
    )

    fun byId(id: String): AlgorithmDefinition? = allAlgorithms.find { it.id == id }

    fun byCategory(category: AlgorithmCategory): List<AlgorithmDefinition> =
        allAlgorithms.filter { it.category == category }
}
