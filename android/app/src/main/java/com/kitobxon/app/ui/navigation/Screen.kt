package com.kitobxon.app.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object BookDetail : Screen("book/{id}") {
        fun create(id: Int) = "book/$id"
    }
    object Reader : Screen("reader/{id}") {
        fun create(id: Int) = "reader/$id"
    }
    object Player : Screen("player/{id}") {
        fun create(id: Int) = "player/$id"
    }
    object Library : Screen("library")
    object Profile : Screen("profile")
}
