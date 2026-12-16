package com.algovision.app.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.ui.graphics.vector.ImageVector

enum class Destination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    Home("home", "Home", Icons.Outlined.Home),
    Explore("explore", "Explore", Icons.Outlined.Explore),
    Playground("playground", "Playground", Icons.Outlined.Code),
    Practice("practice", "Practice", Icons.Outlined.Quiz),
    Profile("profile", "Profile", Icons.Outlined.Person)
}

object Routes {
    const val LEARNING = "learning/{algorithmId}"
    const val VISUALIZER = "visualizer/{algorithmId}"
    const val VISUALIZER_CUSTOM = "visualizer_custom"

    fun learning(algorithmId: String) = "learning/$algorithmId"
    fun visualizer(algorithmId: String) = "visualizer/$algorithmId"
}
