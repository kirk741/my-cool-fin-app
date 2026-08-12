package com.example.mycoolfinapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import compose.icons.TablerIcons
import compose.icons.tablericons.ChevronDown
import com.example.mycoolfinapp.ui.theme.CornerXs
import com.example.mycoolfinapp.ui.theme.DropdownMaxHeight
import com.example.mycoolfinapp.ui.theme.ElementDark
import com.example.mycoolfinapp.ui.theme.InactiveGray
import com.example.mycoolfinapp.ui.theme.InputHeight
import com.example.mycoolfinapp.ui.theme.SpaceM
import com.example.mycoolfinapp.ui.theme.SpaceXxs
import com.example.mycoolfinapp.ui.theme.TextWhite

data class DropdownOption(
    val label: String,
    val value: String,
)

@Composable
fun AppDropdown(
    selectedValue: String,
    options: List<DropdownOption>,
    onOptionSelected: (String) -> Unit,
    onAddNew: (() -> Unit)? = null,
    onEditAccount: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(CornerXs),
            color = ElementDark,
            modifier = Modifier.fillMaxWidth().height(InputHeight),
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = SpaceM),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = selectedValue.uppercase(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextWhite,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = TablerIcons.ChevronDown,
                    contentDescription = null,
                    tint = InactiveGray,
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(0.9f).heightIn(max = DropdownMaxHeight),
            shape = RoundedCornerShape(CornerXs),
            containerColor = ElementDark,
            tonalElevation = 0.dp,
            offset = DpOffset(x = 0.dp, y = SpaceXxs),
        ) {
            options.forEach { option ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(InputHeight)
                        .then(
                            if (onEditAccount != null) {
                                Modifier.combinedClickable(
                                    onClick = {
                                        onOptionSelected(option.value)
                                        expanded = false
                                    },
                                    onLongClick = {
                                        expanded = false
                                        onEditAccount(option.value)
                                    },
                                )
                            } else {
                                Modifier.clickable {
                                    onOptionSelected(option.value)
                                    expanded = false
                                }
                            }
                        )
                        .padding(horizontal = SpaceM),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = option.label.uppercase(),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextWhite,
                    )
                }
            }
            if (onAddNew != null) {
                HorizontalDivider()
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "+ ADD NEW",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextWhite,
                        )
                    },
                    onClick = {
                        expanded = false
                        onAddNew()
                    },
                )
            }
        }
    }
}
