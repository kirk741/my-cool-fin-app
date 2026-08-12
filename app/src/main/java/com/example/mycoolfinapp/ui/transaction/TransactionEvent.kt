package com.example.mycoolfinapp.ui.transaction

sealed interface TransactionEvent {
    data class SetDate(val date: Long) : TransactionEvent
    data class SetComment(val comment: String) : TransactionEvent
    data class SetAmount(val amount: String) : TransactionEvent
    data class SelectCategory(val categoryId: String?) : TransactionEvent
    data class LongClickCategory(val categoryId: String) : TransactionEvent
    object ClickAddCategory : TransactionEvent
    data class PressCalculatorKey(val key: String) : TransactionEvent
    object ClickSave : TransactionEvent
    object ClickDelete : TransactionEvent
    object ClickCancel : TransactionEvent
}
