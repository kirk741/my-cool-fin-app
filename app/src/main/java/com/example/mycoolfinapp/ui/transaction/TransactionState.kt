package com.example.mycoolfinapp.ui.transaction

import com.example.mycoolfinapp.data.entities.CategoryEntity
import com.example.mycoolfinapp.data.entities.IconEntity

data class TransactionState(
    val typeId: Int = 0,
    val editingTransactionId: String? = null,
    val accountId: String = "",
    val date: Long = System.currentTimeMillis(),
    val comment: String = "",
    val categories: List<CategoryEntity> = emptyList(),
    val icons: List<IconEntity> = emptyList(),
    val selectedCategoryId: String? = null,
    val amount: String = "",
)
