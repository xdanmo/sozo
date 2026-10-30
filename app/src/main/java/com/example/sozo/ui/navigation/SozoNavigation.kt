package com.example.sozo.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sozo.data.repo.PostRepository
import com.example.sozo.ui.add.AddScreen
import com.example.sozo.ui.add.AddViewModel
import com.example.sozo.ui.components.BottomTab
import com.example.sozo.ui.components.GlassBottomBar
import com.example.sozo.ui.library.LibraryScreen
import com.example.sozo.ui.library.LibraryViewModel
import com.example.sozo.ui.library.PostDetailScreen
import com.example.sozo.ui.library.PostDetailViewModel
import com.example.sozo.ui.profile.ProfileScreen
import com.example.sozo.ui.profile.ProfileViewModel
import com.example.sozo.ui.theme.Ui

object Routes {
    const val LIBRARY = "library"
    const val ADD = "add"
    const val PROFILE = "profile"
    const val POST_DETAIL = "post/{postId}"

    fun postDetail(postId: String) = "post/$postId"
}

@Composable
fun SozoNavigation(
    repository: PostRepository,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Determine which tab is selected based on current route
    val selectedTab = when {
        currentRoute == Routes.LIBRARY -> BottomTab.Library
        currentRoute == Routes.ADD -> BottomTab.Add
        currentRoute == Routes.PROFILE -> BottomTab.Profile
        currentRoute?.startsWith("post/") == true -> BottomTab.Library
        else -> BottomTab.Library
    }

    // Show bottom bar only on top-level destinations
    val showBottomBar = currentRoute in listOf(Routes.LIBRARY, Routes.ADD, Routes.PROFILE)

    Box(modifier = modifier.fillMaxSize().background(Ui.Bg)) {
        NavHost(
            navController = navController,
            startDestination = Routes.LIBRARY,
            modifier = Modifier.fillMaxSize(),
            enterTransition = { fadeIn(spring(stiffness = 600f)) },
            exitTransition = { fadeOut(spring(stiffness = 600f)) },
        ) {
            composable(Routes.LIBRARY) {
                val vm: LibraryViewModel = viewModel(
                    factory = LibraryViewModel.Factory(repository),
                )
                LibraryScreen(
                    viewModel = vm,
                    onPostClick = { postId ->
                        navController.navigate(Routes.postDetail(postId))
                    },
                )
            }

            composable(Routes.ADD) {
                val vm: AddViewModel = viewModel(
                    factory = AddViewModel.Factory(repository),
                )
                AddScreen(
                    viewModel = vm,
                    onSaved = { postId ->
                        // Navigate to the new post's detail screen
                        navController.navigate(Routes.postDetail(postId)) {
                            popUpTo(Routes.LIBRARY)
                        }
                    },
                )
            }

            composable(Routes.PROFILE) {
                val vm: ProfileViewModel = viewModel(
                    factory = ProfileViewModel.Factory(repository),
                )
                ProfileScreen(viewModel = vm)
            }

            composable(
                route = Routes.POST_DETAIL,
                arguments = listOf(navArgument("postId") { type = NavType.StringType }),
            ) { backStack ->
                val postId = backStack.arguments?.getString("postId") ?: return@composable
                val vm: PostDetailViewModel = viewModel(
                    factory = PostDetailViewModel.Factory(repository, postId),
                )
                PostDetailScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                )
            }
        }

        // Floating glass bottom bar
        AnimatedVisibility(
            visible = showBottomBar,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding(),
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            GlassBottomBar(
                selectedTab = selectedTab,
                onTabSelected = { tab ->
                    val route = when (tab) {
                        BottomTab.Library -> Routes.LIBRARY
                        BottomTab.Add -> Routes.ADD
                        BottomTab.Profile -> Routes.PROFILE
                    }
                    if (route != currentRoute) {
                        navController.navigate(route) {
                            popUpTo(Routes.LIBRARY) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
            )
        }
    }
}
