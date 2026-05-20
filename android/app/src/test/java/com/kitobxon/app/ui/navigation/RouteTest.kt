package com.kitobxon.app.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class RouteTest {
    @Test
    fun `BookDetail build replaces the bookId placeholder`() {
        assertEquals("book/42", Route.BookDetail.build(42L))
        assertEquals("book/0", Route.BookDetail.build(0L))
    }

    @Test
    fun `Reader and Player share the same bookId arg name`() {
        // The NavGraph wires these as NavType.LongType with the SAME arg name
        // both routes use ("bookId"); regression-protect that contract.
        assertEquals("bookId", Route.BookDetail.ARG_BOOK_ID)
        assertEquals("bookId", Route.Reader.ARG_BOOK_ID)
        assertEquals("bookId", Route.Player.ARG_BOOK_ID)
    }

    @Test
    fun `Reader and Player build use their own path prefixes`() {
        assertEquals("reader/7", Route.Reader.build(7L))
        assertEquals("player/7", Route.Player.build(7L))
    }

    @Test
    fun `static routes have stable paths`() {
        // These paths are referenced by hand from the NavHost — pin them so
        // a typo in NavGraph doesn't silently break navigation.
        assertEquals("login", Route.Login.path)
        assertEquals("register", Route.Register.path)
        assertEquals("home", Route.Home.path)
        assertEquals("library", Route.Library.path)
        assertEquals("profile", Route.Profile.path)
    }
}
