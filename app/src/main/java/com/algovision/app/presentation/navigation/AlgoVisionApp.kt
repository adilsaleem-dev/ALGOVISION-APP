package com.algovision.app.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.algovision.app.AlgoVisionApplication
import com.algovision.app.data.repository.LearningRepository
import com.algovision.app.presentation.screens.explore.ExploreScreen
import com.algovision.app.presentation.screens.home.HomeScreen
import com.algovision.app.presentation.screens.learning.AlgorithmLearningScreen
import com.algovision.app.presentation.screens.playground.PlaygroundScreen
import com.algovision.app.presentation.screens.practice.PracticeScreen
import com.algovision.app.presentation.screens.profile.ProfileScreen
import com.algovision.app.presentation.screens.visualizer.VisualizerScreen
import com.algovision.app.presentation.theme.AccentPurple
import com.algovision.app.presentation.theme.AccentPurpleDim
import com.algovision.app.presentation.theme.BgPrimary
import com.algovision.app.presentation.theme.BgSecondary
import com.algovision.app.presentation.theme.MonoValueStyle
import com.algovision.app.presentation.theme.TextMuted
import com.algovision.app.presentation.theme.TextPrimary
import com.algovision.app.presentation.theme.TextSecondary
import com.algovision.app.presentation.viewmodels.ExploreViewModel
import com.algovision.app.presentation.viewmodels.HomeViewModel
import com.algovision.app.presentation.viewmodels.LearningViewModel
import com.algovision.app.presentation.viewmodels.PlaygroundViewModel
import com.algovision.app.presentation.viewmodels.PracticeViewModel
import com.algovision.app.presentation.viewmodels.ProfileViewModel
import com.algovision.app.presentation.viewmodels.VisualizerViewModel

@Composable
fun AlgoVisionApp() {
    val context = LocalContext.current
    val repository = (context.applicationContext as AlgoVisionApplication).learningRepository
    val factory = RepoViewModelFactory(repository)

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val homeViewModel: HomeViewModel = viewModel(factory = factory)
    val exploreViewModel: ExploreViewModel = viewModel()
    val playgroundViewModel: PlaygroundViewModel = viewModel()
    val practiceViewModel: PracticeViewModel = viewModel(factory = factory)
    val profileViewModel: ProfileViewModel = viewModel(factory = factory)
    val learningViewModel: LearningViewModel = viewModel(factory = factory)
    val visualizerViewModel: VisualizerViewModel = viewModel()

    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
    val topLevelRoutes = Destination.entries.map { it.route }.toSet()
    val showBottomBar = currentRoute in topLevelRoutes

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = BgPrimary,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = BgSecondary) {
                    Destination.entries.forEach { destination ->
                        val selected = currentRoute == destination.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTopLevel(destination.route) },
                            icon = { Icon(destination.icon, contentDescription = destination.label) },
                            label = { Text(destination.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AccentPurple,
                                selectedTextColor = TextPrimary,
                                indicatorColor = AccentPurpleDim,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Destination.Home.route,
                modifier = Modifier.fillMaxSize()
            ) {
            composable(Destination.Home.route) {
                val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
                HomeScreen(
                    state = homeState,
                    onOpenAlgorithm = { id -> navController.navigate(Routes.learning(id)) },
                    onLaunchVisualizer = { id -> navController.navigate(Routes.visualizer(id)) },
                    onSelectCategory = { cat ->
                        exploreViewModel.selectCategory(cat)
                        navigateTopLevel(Destination.Explore.route)
                    },
                    onOpenExplore = { navigateTopLevel(Destination.Explore.route) },
                    onOpenPlayground = { navigateTopLevel(Destination.Playground.route) },
                    onOpenProfile = { navigateTopLevel(Destination.Profile.route) }
                )
            }

            composable(Destination.Explore.route) {
                val exploreState by exploreViewModel.uiState.collectAsStateWithLifecycle()
                ExploreScreen(
                    state = exploreState,
                    onQueryChange = exploreViewModel::updateQuery,
                    onSelectCategory = exploreViewModel::selectCategory,
                    onOpenLearning = { id -> navController.navigate(Routes.learning(id)) },
                    onOpenVisualizer = { id -> navController.navigate(Routes.visualizer(id)) }
                )
            }

            composable(Destination.Playground.route) {
                val pgState by playgroundViewModel.uiState.collectAsStateWithLifecycle()
                PlaygroundScreen(
                    state = pgState,
                    onSelectCategory = playgroundViewModel::selectCategory,
                    onPrimaryInputChange = playgroundViewModel::updatePrimaryInput,
                    onSecondaryArgChange = playgroundViewModel::updateSecondaryArg,
                    onPositionArgChange = playgroundViewModel::updatePositionArg,
                    onSelectOperation = playgroundViewModel::selectOperation,
                    onSelectVariant = playgroundViewModel::selectVariant,
                    onReset = playgroundViewModel::resetInputs,
                    onRun = {
                        val result = playgroundViewModel.execute()
                        if (result != null) {
                            visualizerViewModel.loadExecutionResult(
                                result = result,
                                initialSpeed = profileState.preferences.defaultSpeedMultiplier
                            )
                            navController.navigate(Routes.VISUALIZER_CUSTOM)
                        }
                    }
                )
            }

            composable(Destination.Practice.route) {
                val practiceState by practiceViewModel.uiState.collectAsStateWithLifecycle()
                PracticeScreen(
                    state = practiceState,
                    onStartMode = practiceViewModel::startMode,
                    onSelectOption = practiceViewModel::selectOption,
                    onSubmit = practiceViewModel::submitAnswer,
                    onNext = practiceViewModel::nextQuestion,
                    onExitMode = practiceViewModel::exitMode
                )
            }

            composable(Destination.Profile.route) {
                ProfileScreen(
                    state = profileState,
                    onOpenAlgorithm = { id -> navController.navigate(Routes.learning(id)) },
                    onSpeedChange = profileViewModel::setDefaultSpeed,
                    onShowMemoryChange = profileViewModel::setShowMemory,
                    onShowLineNumbersChange = profileViewModel::setShowLineNumbers,
                    onResetProgress = profileViewModel::resetProgress
                )
            }

            composable(
                route = Routes.LEARNING,
                arguments = listOf(navArgument("algorithmId") { type = NavType.StringType })
            ) { entry ->
                val algoId = entry.arguments?.getString("algorithmId").orEmpty()
                LaunchedEffect(algoId) {
                    learningViewModel.loadAlgorithm(algoId)
                }
                val learningState by learningViewModel.uiState.collectAsStateWithLifecycle()
                AlgorithmLearningScreen(
                    state = learningState,
                    onBack = { navController.popBackStack() },
                    onLaunchVisualizer = { id -> navController.navigate(Routes.visualizer(id)) },
                    onOpenRelated = { id -> navController.navigate(Routes.learning(id)) },
                    onToggleBookmark = learningViewModel::toggleBookmark,
                    onToggleCompleted = learningViewModel::toggleCompleted
                )
            }

            composable(
                route = Routes.VISUALIZER,
                arguments = listOf(navArgument("algorithmId") { type = NavType.StringType })
            ) { entry ->
                val algoId = entry.arguments?.getString("algorithmId").orEmpty()
                LaunchedEffect(algoId) {
                    visualizerViewModel.loadAlgorithm(
                        algorithmId = algoId,
                        initialSpeed = profileState.preferences.defaultSpeedMultiplier
                    )
                }
                val visState by visualizerViewModel.uiState.collectAsStateWithLifecycle()
                VisualizerScreen(
                    state = visState,
                    showLineNumbers = profileState.preferences.showLineNumbers,
                    showSimulatedMemory = profileState.preferences.showSimulatedMemory,
                    onBack = {
                        visualizerViewModel.pause()
                        navController.popBackStack()
                    },
                    onPlayPause = visualizerViewModel::togglePlayPause,
                    onPrevious = visualizerViewModel::previousStep,
                    onNext = visualizerViewModel::nextStep,
                    onReset = visualizerViewModel::reset,
                    onSpeedChange = visualizerViewModel::setSpeed
                )
            }

            composable(Routes.VISUALIZER_CUSTOM) {
                val visState by visualizerViewModel.uiState.collectAsStateWithLifecycle()
                VisualizerScreen(
                    state = visState,
                    showLineNumbers = profileState.preferences.showLineNumbers,
                    showSimulatedMemory = profileState.preferences.showSimulatedMemory,
                    onBack = {
                        visualizerViewModel.pause()
                        navController.popBackStack()
                    },
                    onPlayPause = visualizerViewModel::togglePlayPause,
                    onPrevious = visualizerViewModel::previousStep,
                    onNext = visualizerViewModel::nextStep,
                    onReset = visualizerViewModel::reset,
                    onSpeedChange = visualizerViewModel::setSpeed
                )
            }
        }

            Text(
                text = "adyy.c",
                style = MonoValueStyle,
                color = TextMuted,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = 6.dp)
                    .alpha(0.32f)
            )
        }
    }
}

private class RepoViewModelFactory(
    private val repository: LearningRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(HomeViewModel::class.java) -> HomeViewModel(repository) as T
        modelClass.isAssignableFrom(LearningViewModel::class.java) -> LearningViewModel(repository) as T
        modelClass.isAssignableFrom(PracticeViewModel::class.java) -> PracticeViewModel(repository) as T
        modelClass.isAssignableFrom(ProfileViewModel::class.java) -> ProfileViewModel(repository) as T
        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
