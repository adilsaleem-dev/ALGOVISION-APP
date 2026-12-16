package com.algovision.app.data.local

import java.time.LocalDate

data class DailyChallenge(
    val id: String,
    val title: String,
    val prompt: String,
    val algorithmId: String,
    val hint: String
)

object DailyChallengeProvider {

    private val challenges = listOf(
        DailyChallenge(
            id = "dc_bst_delete",
            title = "Two-Child BST Deletion",
            prompt = "Trace how deleting node 30 from [50, 30, 70, 20, 40, 60, 80] uses its inorder successor.",
            algorithmId = "bst_delete",
            hint = "Look for the minimum value in the right subtree of 30."
        ),
        DailyChallenge(
            id = "dc_avl_ll",
            title = "AVL Imbalance & Rotation",
            prompt = "Insert 10 into an AVL tree containing [30, 20] and observe the balance factor trigger an LL right rotation.",
            algorithmId = "avl_insert",
            hint = "BF(30) becomes +2 while BF(20) is +1."
        ),
        DailyChallenge(
            id = "dc_quick_sort",
            title = "Quick Sort Partitioning",
            prompt = "Step through how pivot arr[high] partitions [10, 80, 30, 90, 40, 50, 70] in-place.",
            algorithmId = "quick_sort",
            hint = "Watch index i track the boundary of elements <= pivot."
        ),
        DailyChallenge(
            id = "dc_ll_reverse",
            title = "In-Place Pointer Reversal",
            prompt = "Follow prev, curr, and next pointers as a 4-node singly linked list reverses in O(1) space.",
            algorithmId = "ll_singly_reverse",
            hint = "curr->next must be saved before overwriting it with prev."
        ),
        DailyChallenge(
            id = "dc_hash_probe",
            title = "Linear Probing Collision",
            prompt = "Insert key 24 into a table of size 7 where slot 3 is occupied, and trace the probing sequence.",
            algorithmId = "hash_linear_probing",
            hint = "24 % 7 = 3, so probing advances to (3 + 1) % 7."
        )
    )

    fun todayChallenge(date: LocalDate = LocalDate.now()): DailyChallenge {
        val index = (date.dayOfYear - 1).mod(challenges.size)
        return challenges[index]
    }
}
