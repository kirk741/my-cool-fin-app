package com.example.mycoolfinapp.ui

sealed class AppScreen {
    data object Main : AppScreen()
    data class Account(val editingAccountId: String? = null) : AppScreen()
    data class Transaction(
        val typeId: Int,
        val editingTransactionId: String? = null
    ) : AppScreen()
    data class Category(val editingCategoryId: String? = null) : AppScreen()
}
