package com.example.mycoolfinapp.ui.category

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.mycoolfinapp.data.entities.IconEntity
import com.example.mycoolfinapp.ui.components.AppInput
import com.example.mycoolfinapp.ui.components.FormScaffold
import com.example.mycoolfinapp.ui.components.colorToHex
import com.example.mycoolfinapp.ui.components.iconNameToVector
import com.example.mycoolfinapp.ui.components.parseColor
import com.example.mycoolfinapp.ui.theme.CategoryColors
import com.example.mycoolfinapp.ui.theme.CornerXs
import com.example.mycoolfinapp.ui.theme.ElementDark
import com.example.mycoolfinapp.ui.theme.IconButtonSize
import com.example.mycoolfinapp.ui.theme.IconSize
import com.example.mycoolfinapp.ui.theme.InactiveGray
import com.example.mycoolfinapp.ui.theme.InputHeight
import com.example.mycoolfinapp.ui.theme.SpaceM
import com.example.mycoolfinapp.ui.theme.SpaceXs
import com.example.mycoolfinapp.ui.theme.SpaceXxs
import com.example.mycoolfinapp.ui.theme.TextWhite

@Composable
fun CategoryScreen(
    state: CategoryState,
    onEvent: (CategoryEvent) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    showCancel: Boolean = true,
    onDelete: (() -> Unit)? = null,
) {
    val typeLabel = if (state.typeId == 1) "INCOME" else "EXPENSE"
    val currentColor = parseColor(state.color)
    var showColorPicker by remember { mutableStateOf(false) }

    FormScaffold(
        title = "",
        onCancel = {
            onEvent(CategoryEvent.ClickCancel)
            onExit()
        },
        onSave = {
            onEvent(CategoryEvent.ClickSave)
            onExit()
        },
        modifier = modifier,
        showCancel = showCancel,
        onDelete = onDelete,
        scrollContent = false,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(SpaceXs),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "CATEGORY",
                style = MaterialTheme.typography.bodyLarge,
                color = TextWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = SpaceM),
            )
            AppInput(
                label = "NAME",
                value = state.name,
                onValueChange = { onEvent(CategoryEvent.SetName(it)) },
            )
            Surface(
                onClick = { onEvent(CategoryEvent.SetTypeId(if (state.typeId == 1) 2 else 1)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(InputHeight),
                shape = RoundedCornerShape(CornerXs),
                color = ElementDark,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = SpaceM),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "TYPE",
                        style = MaterialTheme.typography.bodyLarge,
                        color = InactiveGray,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = typeLabel,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextWhite,
                    )
                }
            }
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    onClick = { showColorPicker = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(InputHeight),
                    shape = RoundedCornerShape(CornerXs),
                    color = ElementDark,
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "COLOR",
                            style = MaterialTheme.typography.bodyLarge,
                            color = InactiveGray,
                            modifier = Modifier.padding(start = SpaceM),
                        )
                        Spacer(Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .size(IconButtonSize)
                                .clip(RoundedCornerShape(CornerXs))
                                .background(currentColor),
                        )
                    }
                }
                DropdownMenu(
                    expanded = showColorPicker,
                    onDismissRequest = { showColorPicker = false },
                    shape = RoundedCornerShape(CornerXs),
                    containerColor = ElementDark,
                    tonalElevation = 0.dp,
                    offset = DpOffset(x = SpaceM, y = SpaceXxs),
                    modifier = Modifier.width(maxWidth - SpaceM * 2),
                ) {
                    ColorGrid(
                        selectedColor = currentColor,
                        onSelect = {
                            onEvent(CategoryEvent.SetColor(colorToHex(it)))
                            showColorPicker = false
                        },
                    )
                }
            }
            Text(
                text = "ICON",
                style = MaterialTheme.typography.bodyLarge,
                color = TextWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = SpaceM),
            )
            IconGrid(
                icons = state.icons,
                selectedIconId = state.iconId,
                onSelectIcon = { onEvent(CategoryEvent.SetIconId(it)) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
            Spacer(Modifier.height(SpaceXs))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorGrid(
    selectedColor: androidx.compose.ui.graphics.Color,
    onSelect: (androidx.compose.ui.graphics.Color) -> Unit,
) {
    FlowRow(
        modifier = Modifier.padding(SpaceXs),
        horizontalArrangement = Arrangement.spacedBy(SpaceXs),
        verticalArrangement = Arrangement.spacedBy(SpaceXs),
    ) {
        CategoryColors.forEach { color ->
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(CornerXs))
                    .background(color)
                    .then(
                        if (color == selectedColor) {
                            Modifier.border(1.dp, TextWhite, RoundedCornerShape(CornerXs))
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onSelect(color) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IconGrid(
    icons: List<IconEntity>,
    selectedIconId: String?,
    onSelectIcon: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(SpaceXs),
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(SpaceXs),
            verticalArrangement = Arrangement.spacedBy(SpaceXs),
        ) {
            icons.forEach { icon ->
                Box(
                    modifier = Modifier
                        .size(IconButtonSize)
                        .clip(RoundedCornerShape(CornerXs))
                        .background(ElementDark)
                        .then(
                            if (icon.id == selectedIconId) {
                                Modifier.border(1.dp, TextWhite, RoundedCornerShape(CornerXs))
                            } else {
                                Modifier
                            }
                        )
                        .clickable { onSelectIcon(icon.id) },
                    contentAlignment = Alignment.Center,
                ) {
                    iconNameToVector(icon.name)?.let { vector ->
                        Icon(
                            imageVector = vector,
                            contentDescription = null,
                            tint = TextWhite,
                            modifier = Modifier.size(IconSize),
                        )
                    }
                }
            }
        }
    }
}
