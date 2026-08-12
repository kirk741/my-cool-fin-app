package com.example.mycoolfinapp.ui.account

import com.example.mycoolfinapp.data.entities.AccountEntity
import com.example.mycoolfinapp.data.entities.CurrencyEntity

data class AccountState(
    val editingAccountId: String? = null,
    val name: String = "My Cool Account",
    val currencyCode: String = "USD",
    val resetDate: Long = System.currentTimeMillis(),
    val currentBalance: Long = 0L,
    val startBalance: Long = 0L,
    val currencies: List<CurrencyEntity> = emptyList(),
)
