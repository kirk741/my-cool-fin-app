package com.example.mycoolfinapp.ui.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycoolfinapp.data.dao.CategoryDao
import com.example.mycoolfinapp.data.dao.IconDao
import com.example.mycoolfinapp.data.dao.TypeDao
import com.example.mycoolfinapp.data.entities.CategoryEntity
import com.github.f4b6a3.ulid.UlidCreator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CategoryViewModel(
    private val categoryDao: CategoryDao,
    private val typeDao: TypeDao,
    private val iconDao: IconDao
): ViewModel() {
    private val _state = MutableStateFlow(CategoryState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            typeDao.getTypes().collect { types ->
                _state.update { it.copy(types = types) }
            }
        }
        viewModelScope.launch {
            iconDao.getIcons().collect { icons ->
                _state.update { it.copy(icons = icons) }
            }
        }
    }

    fun onEvent(event: CategoryEvent) {
        when(event) {
            CategoryEvent.ClickCancel -> {
                _state.update { CategoryState() }
            }
            CategoryEvent.ClickSave -> {
                val name = _state.value.name
                val typeId = _state.value.typeId
                val color = _state.value.color
                val iconId = _state.value.iconId

                val category = CategoryEntity(
                    id = _state.value.editingCategoryId ?: UlidCreator.getUlid().toString(),
                    name = name,
                    typeId = typeId,
                    color = color,
                    iconId = iconId
                )

                viewModelScope.launch {
                    if (_state.value.editingCategoryId != null) {
                        categoryDao.updateCategory(category)
                    } else {
                        categoryDao.insertCategory(category)
                    }
                }
            }
            CategoryEvent.ClickDelete -> {
                viewModelScope.launch {
                    val id = _state.value.editingCategoryId ?: return@launch
                    withContext(Dispatchers.IO) {
                        categoryDao.getCategory(id)?.let { categoryDao.deleteCategory(it) }
                    }
                }
            }
            is CategoryEvent.SetColor -> {
                _state.update { it.copy(
                    color = event.color
                ) }
            }
            is CategoryEvent.SetIconId -> {
                _state.update { it.copy(
                    iconId = event.iconId
                ) }
            }
            is CategoryEvent.SetName -> {
                _state.update { it.copy(
                    name = event.name
                ) }
            }
            is CategoryEvent.SetTypeId -> {
                _state.update { it.copy(
                    typeId = event.typeId
                ) }
            }
        }
    }

    fun initForm(typeId: Int) {
        _state.update {
            it.copy(
                editingCategoryId = null,
                name = "",
                typeId = typeId,
                color = "#111111",
                iconId = null,
            )
        }
    }

    fun loadCategory(categoryId: String) {
        viewModelScope.launch {
            val category = withContext(Dispatchers.IO) {
                categoryDao.getCategory(categoryId)
            } ?: return@launch
            _state.update {
                it.copy(
                    editingCategoryId = category.id,
                    name = category.name,
                    typeId = category.typeId,
                    color = category.color,
                    iconId = category.iconId
                )
            }
        }
    }
}
