package com.kitobxon.app.ui.navigation

sealed class Route(val path: String) {
    data object Login : Route("login")
    data object Register : Route("register")
    data object Home : Route("home")
    data object Library : Route("library")
    data object Profile : Route("profile")

    data object BookDetail : Route("book/{bookId}") {
        fun build(bookId: Long) = "book/$bookId"
        const val ARG_BOOK_ID = "bookId"
    }

    data object Reader : Route("reader/{bookId}") {
        fun build(bookId: Long) = "reader/$bookId"
        const val ARG_BOOK_ID = "bookId"
    }

    data object Player : Route("player/{bookId}") {
        fun build(bookId: Long) = "player/$bookId"
        const val ARG_BOOK_ID = "bookId"
    }
}
