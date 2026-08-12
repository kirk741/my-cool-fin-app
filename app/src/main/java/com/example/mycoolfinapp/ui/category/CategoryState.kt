package com.example.mycoolfinapp.ui.category

import com.example.mycoolfinapp.data.entities.IconEntity
import com.example.mycoolfinapp.data.entities.TypeEntity

data class CategoryState(
    val editingCategoryId: String? = null,
    val name: String = "",
    val typeId: Int = 0,
    val color: String = "#111111",
    val iconId: String? = null,
    val types: List<TypeEntity> = emptyList(),
    val icons: List<IconEntity> = emptyList(),
)
