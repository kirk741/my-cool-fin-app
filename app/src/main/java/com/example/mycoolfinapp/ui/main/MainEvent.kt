package com.example.mycoolfinapp.ui.main

sealed interface MainEvent {
    data class SelectDateRange(val start: Long, val end: Long) : MainEvent
    object ToggleActiveType : MainEvent
    data class HoverChartCategory(val categoryId: String?) : MainEvent
    object ClickResetBalance : MainEvent
    data class SelectAccount(val accountId: String) : MainEvent
}
