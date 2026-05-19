package com.kitobxon.app.domain.model

data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val description: String?,
    val coverUrl: String?,
    val filePath: String?,
    val fileType: String?,
    val totalPages: Int?,
    val categoryId: Int?,
    val categoryName: String?,
    val tags: List<String>,
    val createdAt: String
)

data class Category(
    val id: Int,
    val name: String,
    val description: String?
)

data class User(
    val id: Int,
    val email: String,
    val fullName: String,
    val isAdmin: Boolean
)

data class Token(
    val accessToken: String,
    val refreshToken: String
)

data class LibraryItem(
    val id: Int,
    val bookId: Int,
    val book: Book?,
    val status: String,
    val isFavorite: Boolean,
    val currentPage: Int?,
    val audioPosition: Int?
)
