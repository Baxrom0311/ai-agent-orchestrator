package com.kitobxon.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.kitobxon.app.ui.auth.LoginScreen
import com.kitobxon.app.ui.auth.RegisterScreen
import com.kitobxon.app.ui.book.BookDetailScreen
import com.kitobxon.app.ui.home.HomeScreen
import com.kitobxon.app.ui.library.LibraryScreen
import com.kitobxon.app.ui.player.PlayerScreen
import com.kitobxon.app.ui.profile.ProfileScreen
import com.kitobxon.app.ui.reader.ReaderScreen
import com.kitobxon.app.ui.root.AuthState
import com.kitobxon.app.ui.root.RootViewModel

@Composable
fun AppNavGraph(navController: NavHostController) {
    val rootViewModel: RootViewModel = hiltViewModel()
    val authState by rootViewModel.authState.collectAsState()

    // Avoid a Login → Home flicker on cold start by waiting until DataStore
    // has emitted the persisted token state.
    if (authState is AuthState.Unknown) {
        Scaffold { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }
        return
    }

    val startDestination = if (authState is AuthState.Authenticated) {
        Route.Home.path
    } else {
        Route.Login.path
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(Route.Login.path) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Route.Home.path) {
                        popUpTo(Route.Login.path) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Route.Register.path) },
            )
        }
        composable(Route.Register.path) {
            RegisterScreen(
                onRegistered = { navController.popBackStack() },
                onBack = { navController.popBackStack() },
            )
        }
        composable(Route.Home.path) {
            HomeScreen(
                onBookClick = { id -> navController.navigate(Route.BookDetail.build(id)) },
                onLibraryClick = { navController.navigate(Route.Library.path) },
                onProfileClick = { navController.navigate(Route.Profile.path) },
            )
        }
        composable(Route.Library.path) {
            LibraryScreen(
                onBookClick = { id -> navController.navigate(Route.BookDetail.build(id)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(Route.Profile.path) {
            ProfileScreen(
                onLoggedOut = {
                    navController.navigate(Route.Login.path) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            Route.BookDetail.path,
            arguments = listOf(navArgument(Route.BookDetail.ARG_BOOK_ID) { type = NavType.LongType }),
        ) {
            BookDetailScreen(
                onRead = { id -> navController.navigate(Route.Reader.build(id)) },
                onListen = { id -> navController.navigate(Route.Player.build(id)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            Route.Reader.path,
            arguments = listOf(navArgument(Route.Reader.ARG_BOOK_ID) { type = NavType.LongType }),
        ) {
            ReaderScreen(onBack = { navController.popBackStack() })
        }
        composable(
            Route.Player.path,
            arguments = listOf(navArgument(Route.Player.ARG_BOOK_ID) { type = NavType.LongType }),
        ) {
            PlayerScreen(onBack = { navController.popBackStack() })
        }
    }
}
