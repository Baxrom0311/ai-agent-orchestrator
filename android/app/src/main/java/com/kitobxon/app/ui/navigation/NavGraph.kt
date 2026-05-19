package com.kitobxon.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.kitobxon.app.ui.auth.AuthViewModel
import com.kitobxon.app.ui.auth.LoginScreen
import com.kitobxon.app.ui.auth.RegisterScreen
import com.kitobxon.app.ui.book.BookDetailScreen
import com.kitobxon.app.ui.home.HomeScreen
import com.kitobxon.app.ui.library.LibraryScreen
import com.kitobxon.app.ui.player.PlayerScreen
import com.kitobxon.app.ui.profile.ProfileScreen
import com.kitobxon.app.ui.reader.ReaderScreen
import com.kitobxon.app.util.TokenManager
import javax.inject.Inject

@Composable
fun NavGraph(tokenManager: TokenManager = hiltViewModel<NavViewModel>().tokenManager) {
    val navController = rememberNavController()
    val startDest = if (tokenManager.isLoggedIn) Screen.Home.route else Screen.Login.route

    val bottomItems = listOf(
        Triple(Screen.Home.route, "Bosh sahifa", Icons.Default.Home),
        Triple(Screen.Library.route, "Kutubxona", Icons.Default.LibraryBooks),
        Triple(Screen.Profile.route, "Profil", Icons.Default.Person),
    )

    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route
    val showBottom = currentRoute in bottomItems.map { it.first }

    Scaffold(
        bottomBar = {
            if (showBottom) {
                NavigationBar {
                    bottomItems.forEach { (route, label, icon) ->
                        NavigationBarItem(
                            selected = currentRoute == route,
                            onClick = {
                                navController.navigate(route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(navController, startDestination = startDest, modifier = Modifier.padding(padding)) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onSuccess = { navController.navigate(Screen.Home.route) { popUpTo(0) { inclusive = true } } },
                    onRegister = { navController.navigate(Screen.Register.route) }
                )
            }
            composable(Screen.Register.route) {
                RegisterScreen(
                    onSuccess = { navController.navigate(Screen.Home.route) { popUpTo(0) { inclusive = true } } },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Home.route) {
                HomeScreen(onBookClick = { navController.navigate(Screen.BookDetail.create(it)) })
            }
            composable(Screen.BookDetail.route, arguments = listOf(navArgument("id") { type = NavType.IntType })) {
                val id = it.arguments!!.getInt("id")
                BookDetailScreen(
                    bookId = id,
                    onRead = { navController.navigate(Screen.Reader.create(id)) },
                    onListen = { navController.navigate(Screen.Player.create(id)) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Reader.route, arguments = listOf(navArgument("id") { type = NavType.IntType })) {
                ReaderScreen(bookId = it.arguments!!.getInt("id"), onBack = { navController.popBackStack() })
            }
            composable(Screen.Player.route, arguments = listOf(navArgument("id") { type = NavType.IntType })) {
                PlayerScreen(bookId = it.arguments!!.getInt("id"), onBack = { navController.popBackStack() })
            }
            composable(Screen.Library.route) {
                LibraryScreen(onBookClick = { navController.navigate(Screen.BookDetail.create(it)) })
            }
            composable(Screen.Profile.route) {
                ProfileScreen(onLogout = { navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } } })
            }
        }
    }
}
