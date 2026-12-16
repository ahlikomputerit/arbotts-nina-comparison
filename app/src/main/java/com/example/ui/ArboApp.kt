package com.example.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.screens.ChapterCompareScreen
import com.example.ui.screens.ModelsScreen
import com.example.ui.screens.StudioScreen
import kotlinx.serialization.Serializable

@Serializable
object StudioRoute

@Serializable
object ChapterCompareRoute

@Serializable
object ModelsRoute

private data class TopDestination(
    val route: Any,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

@Composable
fun ArboApp(
    widthSizeClass: WindowWidthSizeClass,
    viewModel: ArboTtsViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val destinations = listOf(
        TopDestination(
            route = StudioRoute,
            labelRes = R.string.nav_studio,
            selectedIcon = Icons.Filled.GraphicEq,
            unselectedIcon = Icons.Outlined.GraphicEq,
            testTag = "nav_studio",
        ),
        TopDestination(
            route = ChapterCompareRoute,
            labelRes = R.string.nav_compare,
            selectedIcon = Icons.Filled.CompareArrows,
            unselectedIcon = Icons.Outlined.CompareArrows,
            testTag = "nav_compare",
        ),
        TopDestination(
            route = ModelsRoute,
            labelRes = R.string.nav_models,
            selectedIcon = Icons.Filled.Memory,
            unselectedIcon = Icons.Outlined.Memory,
            testTag = "nav_models",
        ),
    )

    val useRail = widthSizeClass != WindowWidthSizeClass.Compact
    val isExpanded = widthSizeClass == WindowWidthSizeClass.Expanded

    fun navigateTo(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (!useRail) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    destinations.forEach { dest ->
                        val selected = currentDestination?.hasRoute(dest.route::class) == true
                        val label = stringResource(dest.labelRes)
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTo(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = label,
                                )
                            },
                            label = { Text(label) },
                            modifier = Modifier.testTag(dest.testTag),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (useRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    destinations.forEach { dest ->
                        val selected = currentDestination?.hasRoute(dest.route::class) == true
                        val label = stringResource(dest.labelRes)
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTo(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = label,
                                )
                            },
                            label = { Text(label) },
                            modifier = Modifier.testTag(dest.testTag),
                        )
                    }
                }
            }

            NavHost(
                navController = navController,
                startDestination = StudioRoute,
                modifier = Modifier.fillMaxSize(),
            ) {
                composable<StudioRoute> {
                    StudioScreen(
                        state = state,
                        viewModel = viewModel,
                        isExpandedWidth = isExpanded,
                    )
                }
                composable<ChapterCompareRoute> {
                    ChapterCompareScreen(
                        state = state,
                        viewModel = viewModel,
                        isExpandedWidth = isExpanded,
                    )
                }
                composable<ModelsRoute> {
                    ModelsScreen(
                        state = state,
                        viewModel = viewModel,
                        onSelectTierAndOpenStudio = { tier ->
                            viewModel.selectTier(tier)
                            navigateTo(StudioRoute)
                        },
                    )
                }
            }
        }
    }
}
