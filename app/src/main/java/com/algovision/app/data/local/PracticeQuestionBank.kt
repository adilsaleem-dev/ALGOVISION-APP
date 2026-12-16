package com.algovision.app.data.local

import com.algovision.app.domain.algorithms.sorting.SortingAlgorithms
import com.algovision.app.domain.algorithms.searching.SearchingAlgorithms
import com.algovision.app.domain.model.ExecutionStep

enum class PracticeMode(val title: String, val subtitle: String) {
    MCQ("Conceptual MCQ", "Data structures, pointers, and algorithm properties"),
    PREDICT_NEXT("Predict Next Step", "Pause live algorithm execution and predict the next step"),
    OUTPUT_PREDICTION("C++ Output", "Trace C++ code snippets and predict the output"),
    AVL_ROTATION("AVL Rotations", "Identify LL, RR, LR, or RL rotations from insertion sequences"),
    TRAVERSAL("Tree Traversals", "Inorder, Preorder, Postorder, and Level-order sequences"),
    COMPLEXITY("Complexity Analysis", "Time and space complexity across best, average, and worst cases")
}

data class PracticeQuestion(
    val id: String,
    val mode: PracticeMode,
    val prompt: String,
    val codeSnippet: List<String> = emptyList(),
    val executionPreview: ExecutionStep? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

object PracticeQuestionBank {

    fun questionsFor(mode: PracticeMode): List<PracticeQuestion> = when (mode) {
        PracticeMode.MCQ -> mcqQuestions
        PracticeMode.PREDICT_NEXT -> buildPredictNextQuestions()
        PracticeMode.OUTPUT_PREDICTION -> outputQuestions
        PracticeMode.AVL_ROTATION -> avlQuestions
        PracticeMode.TRAVERSAL -> traversalQuestions
        PracticeMode.COMPLEXITY -> complexityQuestions
    }

    private fun buildPredictNextQuestions(): List<PracticeQuestion> {
        val bubble = SortingAlgorithms.execute(SortingAlgorithms.Algorithm.BUBBLE_SORT, listOf(25, 10, 30, 5))
        val bubbleStepIdx = 1.coerceAtMost(bubble.steps.lastIndex - 1)
        val bubbleCurrent = bubble.steps[bubbleStepIdx]
        val bubbleNext = bubble.steps[bubbleStepIdx + 1]

        val binSearch = SearchingAlgorithms.execute(SearchingAlgorithms.Algorithm.BINARY_SEARCH, listOf(4, 12, 18, 25, 31, 42, 55), target = 42)
        val binIdx = 2.coerceAtMost(binSearch.steps.lastIndex - 1)
        val binCurrent = binSearch.steps[binIdx]
        val binNext = binSearch.steps[binIdx + 1]

        return listOf(
            PracticeQuestion(
                id = "pn_bubble",
                mode = PracticeMode.PREDICT_NEXT,
                prompt = "Bubble Sort is paused at Step ${bubbleCurrent.stepIndex}. Based on the current state, what happens in the very next execution step?",
                executionPreview = bubbleCurrent,
                options = listOf(
                    bubbleNext.explanation,
                    "Algorithm terminates immediately and marks all indices sorted.",
                    "Swaps index 0 with the last index.",
                    "Resets j back to 0 without comparing."
                ),
                correctIndex = 0,
                explanation = "Actual next step from engine: ${bubbleNext.explanation}"
            ),
            PracticeQuestion(
                id = "pn_binary",
                mode = PracticeMode.PREDICT_NEXT,
                prompt = "Binary Search for target=42 is paused at Step ${binCurrent.stepIndex}. What happens next?",
                executionPreview = binCurrent,
                options = listOf(
                    "Decrements high to mid - 1 because arr[mid] > target.",
                    binNext.explanation,
                    "Returns -1 immediately.",
                    "Switches to Linear Search."
                ),
                correctIndex = 1,
                explanation = "Actual next step from engine: ${binNext.explanation}"
            )
        )
    }

    private val mcqQuestions = listOf(
        PracticeQuestion(
            id = "mcq_1",
            mode = PracticeMode.MCQ,
            prompt = "When deleting a node with TWO children from a Binary Search Tree, which value replaces it to preserve the BST invariant?",
            options = listOf(
                "The inorder successor (minimum in right subtree) or inorder predecessor",
                "Always the root node of the entire tree",
                "The maximum value in the right subtree",
                "Any leaf node at the deepest level"
            ),
            correctIndex = 0,
            explanation = "The inorder successor is the smallest value greater than the deleted node, keeping all left children smaller and remaining right children larger."
        ),
        PracticeQuestion(
            id = "mcq_2",
            mode = PracticeMode.MCQ,
            prompt = "In Linear Probing, why should a deleted hash table slot be marked as DELETED (tombstone) rather than EMPTY?",
            options = listOf(
                "To save memory allocation overhead",
                "So searches for keys that collided past that slot do not stop prematurely",
                "Because C++ arrays cannot store null values",
                "To automatically sort the hash table"
            ),
            correctIndex = 1,
            explanation = "Search stops when it encounters EMPTY. A tombstone lets probing continue to keys inserted later in the probe chain."
        ),
        PracticeQuestion(
            id = "mcq_3",
            mode = PracticeMode.MCQ,
            prompt = "What condition causes an infinite loop when traversing a Circular Linked List?",
            options = listOf(
                "Checking while (curr != nullptr) instead of stopping when curr returns to head",
                "Starting traversal from head",
                "Using a fast and slow pointer",
                "Storing negative integers in nodes"
            ),
            correctIndex = 0,
            explanation = "A Circular Linked List has no nullptr terminator; tail->next points back to head."
        )
    )

    private val outputQuestions = listOf(
        PracticeQuestion(
            id = "out_1",
            mode = PracticeMode.OUTPUT_PREDICTION,
            prompt = "What is printed by this stack sequence?",
            codeSnippet = listOf(
                "stack<int> s;",
                "s.push(10); s.push(20); s.pop();",
                "s.push(30);",
                "cout << s.top() << \" \" << s.size();"
            ),
            options = listOf("30 2", "20 2", "10 1", "30 3"),
            correctIndex = 0,
            explanation = "10 pushed -> [10], 20 pushed -> [10,20], 20 popped -> [10], 30 pushed -> [10,30]. Top is 30, size is 2."
        ),
        PracticeQuestion(
            id = "out_2",
            mode = PracticeMode.OUTPUT_PREDICTION,
            prompt = "In a Circular Queue of capacity 4 with front = 2, rear = 3, after one enqueue(99), what is the new rear index?",
            codeSnippet = listOf(
                "rear = (rear + 1) % 4;",
                "arr[rear] = 99;"
            ),
            options = listOf("0", "4", "1", "2"),
            correctIndex = 0,
            explanation = "(3 + 1) % 4 = 0. Modulo arithmetic wraps rear back to index 0."
        )
    )

    private val avlQuestions = listOf(
        PracticeQuestion(
            id = "avl_1",
            mode = PracticeMode.AVL_ROTATION,
            prompt = "You insert 30, then 20, then 10 into an empty AVL tree. Which rotation restores balance?",
            options = listOf("LL (Single Right Rotation)", "RR (Single Left Rotation)", "LR (Left-Right Double Rotation)", "RL (Right-Left Double Rotation)"),
            correctIndex = 0,
            explanation = "30 -> 20 (left) -> 10 (left) creates a Left-Left imbalance at 30 (BF = +2, left child BF = +1), fixed by a single Right Rotation."
        ),
        PracticeQuestion(
            id = "avl_2",
            mode = PracticeMode.AVL_ROTATION,
            prompt = "You insert 30, then 10, then 20 into an empty AVL tree. Which rotation restores balance?",
            options = listOf("LL (Single Right Rotation)", "RR (Single Left Rotation)", "LR (Left-Right Double Rotation)", "RL (Right-Left Double Rotation)"),
            correctIndex = 2,
            explanation = "10 is left of 30, and 20 is right of 10. This is a Left-Right (LR) zig-zag imbalance, requiring Left Rotate(10) then Right Rotate(30)."
        ),
        PracticeQuestion(
            id = "avl_3",
            mode = PracticeMode.AVL_ROTATION,
            prompt = "You insert 10, then 30, then 20 into an empty AVL tree. Which rotation restores balance?",
            options = listOf("LL (Single Right Rotation)", "RR (Single Left Rotation)", "LR (Left-Right Double Rotation)", "RL (Right-Left Double Rotation)"),
            correctIndex = 3,
            explanation = "30 is right of 10, and 20 is left of 30. This is a Right-Left (RL) imbalance, requiring Right Rotate(30) then Left Rotate(10)."
        )
    )

    private val traversalQuestions = listOf(
        PracticeQuestion(
            id = "trav_1",
            mode = PracticeMode.TRAVERSAL,
            prompt = "For BST built from [50, 30, 70, 20, 40], what is the Inorder traversal?",
            options = listOf("20, 30, 40, 50, 70", "50, 30, 20, 40, 70", "20, 40, 30, 70, 50", "50, 30, 70, 20, 40"),
            correctIndex = 0,
            explanation = "Inorder traversal (Left → Node → Right) of any valid BST always produces elements in ascending sorted order."
        ),
        PracticeQuestion(
            id = "trav_2",
            mode = PracticeMode.TRAVERSAL,
            prompt = "For BST built from [50, 30, 70, 20, 40], what is the Level-Order traversal?",
            options = listOf("20, 30, 40, 50, 70", "50, 30, 70, 20, 40", "50, 30, 20, 40, 70", "20, 40, 30, 70, 50"),
            correctIndex = 1,
            explanation = "Level 0: 50. Level 1: 30, 70. Level 2: 20, 40."
        )
    )

    private val complexityQuestions = listOf(
        PracticeQuestion(
            id = "comp_1",
            mode = PracticeMode.COMPLEXITY,
            prompt = "What is the worst-case time complexity of Merge Sort, and what is its auxiliary space complexity?",
            options = listOf(
                "O(n log n) time, O(n) space",
                "O(n²) time, O(1) space",
                "O(n log n) time, O(1) space",
                "O(n) time, O(log n) space"
            ),
            correctIndex = 0,
            explanation = "Merge Sort always divides log(n) times and merges O(n) elements per level, requiring O(n) temporary merge buffers."
        ),
        PracticeQuestion(
            id = "comp_2",
            mode = PracticeMode.COMPLEXITY,
            prompt = "What is the time complexity of Floyd's bottom-up Build Heap on an array of n elements?",
            options = listOf("O(n)", "O(n log n)", "O(log n)", "O(n²)"),
            correctIndex = 0,
            explanation = "Most nodes are near the bottom of the tree and sift down at most a few levels, summing to O(n) total work."
        )
    )
}
