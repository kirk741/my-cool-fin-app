package com.example.mycoolfinapp.ui.category

sealed interface CategoryEvent {
    data class SetName(val name: String) : CategoryEvent
    data class SetTypeId(val typeId: Int) : CategoryEvent
    data class SetColor(val color: String) : CategoryEvent
    data class SetIconId(val iconId: String?) : CategoryEvent
    object ClickDelete : CategoryEvent
    object ClickSave : CategoryEvent
    object ClickCancel : CategoryEvent
}
