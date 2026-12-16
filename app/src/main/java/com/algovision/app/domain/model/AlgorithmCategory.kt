package com.algovision.app.domain.model

enum class AlgorithmCategory(
    val id: String,
    val title: String,
    val shortDescription: String
) {
    LINKED_LISTS(
        id = "linked_lists",
        title = "Linked Lists",
        shortDescription = "Singly, doubly, and circular pointer-based sequences"
    ),
    BST(
        id = "bst",
        title = "Binary Search Trees",
        shortDescription = "Ordered binary trees, recursive operations, and traversals"
    ),
    AVL(
        id = "avl",
        title = "AVL Trees",
        shortDescription = "Self-balancing trees with height tracking and rotations"
    ),
    STACKS(
        id = "stacks",
        title = "Stacks",
        shortDescription = "LIFO structures using arrays and linked nodes"
    ),
    QUEUES(
        id = "queues",
        title = "Queues",
        shortDescription = "FIFO linear, linked, and circular buffer queues"
    ),
    HEAPS(
        id = "heaps",
        title = "Heaps",
        shortDescription = "Min/Max priority trees synchronized with array storage"
    ),
    HASH_TABLES(
        id = "hash_tables",
        title = "Hash Tables",
        shortDescription = "Hash functions, separate chaining, and linear probing"
    ),
    GRAPHS(
        id = "graphs",
        title = "Graphs",
        shortDescription = "Directed, undirected, weighted traversals with BFS & DFS"
    ),
    SORTING(
        id = "sorting",
        title = "Sorting",
        shortDescription = "Comparison, divide-and-conquer, and heap sorting"
    ),
    SEARCHING(
        id = "searching",
        title = "Searching",
        shortDescription = "Sequential linear scan and logarithmic binary search"
    )
}
