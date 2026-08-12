package com.example.mycoolfinapp.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycoolfinapp.data.dao.AccountDao
import com.example.mycoolfinapp.data.dao.CategoryDao
import com.example.mycoolfinapp.data.dao.CurrencyDao
import com.example.mycoolfinapp.data.dao.IconDao
import com.example.mycoolfinapp.data.dao.TransactionDao
import com.example.mycoolfinapp.data.dao.TypeDao
import com.example.mycoolfinapp.data.entities.AccountEntity
import com.example.mycoolfinapp.data.entities.CategoryEntity
import com.example.mycoolfinapp.data.entities.CurrencyEntity
import com.example.mycoolfinapp.data.entities.IconEntity
import com.example.mycoolfinapp.data.entities.TransactionEntity
import com.example.mycoolfinapp.data.entities.TypeEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(
    private val accountDao: AccountDao,
    private val transactionDao: TransactionDao,
    private val typeDao: TypeDao,
    private val categoryDao: CategoryDao,
    private val currencyDao: CurrencyDao,
    private val iconDao: IconDao,
) : ViewModel() {
    private val _state = MutableStateFlow(MainState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                accountDao.getAllAccounts(),
                typeDao.getTypes(),
                transactionDao.getAllTransactions(),
                categoryDao.getAllCategories(),
                currencyDao.getAllCurrencies(),
                iconDao.getIcons(),
            ) { args ->
                val accounts = args[0] as List<AccountEntity>
                val types = args[1] as List<TypeEntity>
                val transactions = args[2] as List<TransactionEntity>
                val categories = args[3] as List<CategoryEntity>
                val currencies = args[4] as List<CurrencyEntity>
                val icons = args[5] as List<IconEntity>
                _state.value.copy(
                    accounts = accounts,
                    selectedAccountId = accounts.firstOrNull()?.id ?: "",
                    types = types,
                    activeTypeId = if (types.any { it.id == 2 }) 2 else (types.firstOrNull()?.id ?: 0),
                    transactions = transactions,
                    categories = categories,
                    currencies = currencies,
                    icons = icons,
                )
            }.collect { newState ->
                _state.value = newState
            }
        }
    }

    fun onEvent(event: MainEvent) {
        when (event) {
            is MainEvent.SelectDateRange -> {
                _state.update { it.copy(startDate = event.start, endDate = event.end) }
            }
            MainEvent.ToggleActiveType -> {
                val current = _state.value.activeTypeId
                val next = if (current == 1) 2 else 1
                _state.update { it.copy(activeTypeId = next) }
            }
            is MainEvent.HoverChartCategory -> {
                _state.update { it.copy(hoveredCategory = event.categoryId) }
            }
            MainEvent.ClickResetBalance -> {
                viewModelScope.launch {
                    val accountId = _state.value.selectedAccountId
                    val account = accountDao.getAccount(accountId) ?: return@launch
                    transactionDao.resetAccountBalanceToTarget(
                        accountId = accountId,
                        targetBalance = account.startBalance,
                        accountDao = accountDao
                    )
                }
            }
            is MainEvent.SelectAccount -> {
                _state.update { it.copy(selectedAccountId = event.accountId, isAccountDropdownOpen = false) }
            }
        }
    }
}
