package com.example.sozo.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sozo.data.repo.PostRepository
import com.example.sozo.ui.add.AddScreen
import com.example.sozo.ui.add.AddViewModel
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

    Box(modifier = modifier.fillMaxSize().background(Ui.Bg)) {
        NavHost(
            navController = navController,
            startDestination = Routes.LIBRARY,
            modifier = Modifier.fillMaxSize(),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
        ) {
            composable(Routes.LIBRARY) {
                val vm: LibraryViewModel = viewModel(
                    factory = LibraryViewModel.Factory(repository)
                )
                LibraryScreen(
                    viewModel = vm,
                    onPostClick = { postId ->
                        navController.navigate(Routes.postDetail(postId))
                    },
                    onAddClick = {
                        navController.navigate(Routes.ADD)
                    },
                    onProfileClick = {
                        navController.navigate(Routes.PROFILE)
                    },
                )
            }

            composable(Routes.ADD) {
                val vm: AddViewModel = viewModel(
                    factory = AddViewModel.Factory(repository)
                )
                AddScreen(
                    viewModel = vm,
                    onSaved = { postId ->
                        navController.navigate(Routes.postDetail(postId)) { popUpTo(Routes.LIBRARY) }
                    },
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.PROFILE) {
                val vm: ProfileViewModel = viewModel(
                    factory = ProfileViewModel.Factory(repository)
                )
                ProfileScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(
                route = Routes.POST_DETAIL,
                arguments = listOf(navArgument("postId") { type = NavType.StringType })
            ) { backStack ->
                val postId = backStack.arguments?.getString("postId") ?: return@composable
                val vm: PostDetailViewModel = viewModel(
                    factory = PostDetailViewModel.Factory(repository, postId)
                )
                PostDetailScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
