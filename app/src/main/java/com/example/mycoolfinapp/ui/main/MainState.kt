package com.example.mycoolfinapp.ui.main

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.mycoolfinapp.data.entities.AccountEntity
import com.example.mycoolfinapp.data.entities.CategoryEntity
import com.example.mycoolfinapp.data.entities.CurrencyEntity
import com.example.mycoolfinapp.data.entities.IconEntity
import com.example.mycoolfinapp.data.entities.TransactionEntity
import com.example.mycoolfinapp.data.entities.TypeEntity

data class MainState(
    val accounts: List<AccountEntity> = emptyList(),
    val selectedAccountId: String = "",
    val startDate: Long = 0L,
    val endDate: Long = 0L,
    val types: List<TypeEntity> = emptyList(),
    val activeTypeId: Int = 0,
    val categories: List<CategoryEntity> = emptyList(),
    val currencies: List<CurrencyEntity> = emptyList(),
    val icons: List<IconEntity> = emptyList(),
    val hoveredCategory: String? = null,
    val transactions: List<TransactionEntity> = emptyList(),
    val isAccountDropdownOpen: Boolean = false,
)

data class ChartCategoryData(
    val categoryId: String,
    val categoryName: String,
    val color: Color,
    val total: Long,
    val fraction: Float,
)

data class TransactionDisplayItem(
    val id: String,
    val categoryId: String?,
    val categoryName: String,
    val categoryColor: Color,
    val icon: ImageVector?,
    val amount: Long,
    val percentage: Float,
    val date: Long,
    val comment: String,
    val isReset: Boolean,
    val typeId: Int,
)
