package com.example.mycoolfinapp.ui.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycoolfinapp.data.dao.AccountDao
import com.example.mycoolfinapp.data.dao.CurrencyDao
import com.example.mycoolfinapp.data.entities.AccountEntity
import com.github.f4b6a3.ulid.UlidCreator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AccountViewModel(
    private val accountDao: AccountDao,
    private val currencyDao: CurrencyDao,
): ViewModel() {
    private val _state = MutableStateFlow(AccountState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            currencyDao.getAllCurrencies().collect { currencies ->
                _state.update { it.copy(currencies = currencies) }
            }
        }
    }

    fun onEvent(event: AccountEvent) {
        when(event) {
            AccountEvent.ClickCancel -> {
                _state.update { AccountState() }
            }
            AccountEvent.ClickSave -> {
                val currencyCode = _state.value.currencyCode
                val currentBalance = _state.value.currentBalance
                val startBalance = _state.value.startBalance
                val name = _state.value.name
                val resetDate = _state.value.resetDate

                val account = AccountEntity(
                    id = _state.value.editingAccountId ?: UlidCreator.getUlid().toString(),
                    name = name,
                    resetDate = resetDate,
                    currencyCode = currencyCode,
                    currentBalance = currentBalance,
                    startBalance = startBalance
                )

                viewModelScope.launch {
                    accountDao.insertAccount(account)
                }
            }
            is AccountEvent.DeleteAccount -> {
                viewModelScope.launch {
                    accountDao.deleteAccount(event.account)
                }
            }
            is AccountEvent.SetCurrencyCode -> {
                _state.update { it.copy(
                    currencyCode = event.currencyCode
                ) }
            }
            is AccountEvent.SetCurrentBalance -> {
                _state.update { it.copy(
                    currentBalance = event.currentBalance
                ) }
            }
            is AccountEvent.SetStartBalance -> {
                _state.update { it.copy(
                    startBalance = event.startBalance
                ) }
            }
            is AccountEvent.SetName -> {
                _state.update { it.copy(
                    name = event.name
                ) }
            }
            is AccountEvent.SetResetDate -> {
                _state.update { it.copy(
                    resetDate = event.resetDate
                ) }
            }
        }
    }

    fun loadAccount(accountId: String) {
        viewModelScope.launch {
            val account = accountDao.getAccount(accountId) ?: return@launch
            _state.update {
                it.copy(
                    editingAccountId = account.id,
                    name = account.name,
                    currencyCode = account.currencyCode,
                    resetDate = account.resetDate,
                    currentBalance = account.currentBalance,
                    startBalance = account.startBalance
                )
            }
        }
    }
}