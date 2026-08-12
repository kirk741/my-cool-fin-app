package com.example.mycoolfinapp.ui.account

import com.example.mycoolfinapp.data.entities.AccountEntity

sealed interface AccountEvent {
    data class SetName(val name: String) : AccountEvent
    data class SetCurrencyCode(val currencyCode: String) : AccountEvent
    data class SetResetDate(val resetDate: Long) : AccountEvent
    data class SetCurrentBalance(val currentBalance: Long) : AccountEvent
    data class SetStartBalance(val startBalance: Long) : AccountEvent
    data class DeleteAccount(val account: AccountEntity) : AccountEvent
    object ClickSave : AccountEvent
    object ClickCancel : AccountEvent
}
