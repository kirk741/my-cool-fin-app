package com.example.mycoolfinapp.ui.transaction

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mycoolfinapp.data.entities.CategoryEntity
import com.example.mycoolfinapp.data.entities.IconEntity
import com.example.mycoolfinapp.ui.components.AppInput
import com.example.mycoolfinapp.ui.components.FABAddButton
import com.example.mycoolfinapp.ui.components.FormScaffold
import com.example.mycoolfinapp.ui.components.iconNameToVector
import com.example.mycoolfinapp.ui.components.parseColor
import com.example.mycoolfinapp.ui.theme.BackgroundDark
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
import kotlinx.coroutines.flow.collect
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val CalculatorKeys = listOf("/", "*", "-", "+", "=")

private fun formatTransactionDate(timestamp: Long): String {
    if (timestamp == 0L) return ""
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp)).uppercase()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionScreen(
    state: TransactionState,
    onEvent: (TransactionEvent) -> Unit,
    onExit: () -> Unit,
    onAddCategory: () -> Unit,
    onEditCategory: (String) -> Unit,
    modifier: Modifier = Modifier,
    showCancel: Boolean = true,
    onDelete: (() -> Unit)? = null,
) {
    val typeLabel = when (state.typeId) {
        1 -> "INCOME"
        2 -> "EXPENSE"
        else -> "TRANSACTION"
    }

    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.date
        )
        val datePickerScheme = darkColorScheme(
            primary = TextWhite,
            onPrimary = ElementDark,
            surface = ElementDark,
            onSurface = TextWhite,
            onSurfaceVariant = InactiveGray,
            surfaceVariant = BackgroundDark,
            primaryContainer = BackgroundDark,
            onPrimaryContainer = TextWhite,
            secondaryContainer = BackgroundDark,
            onSecondaryContainer = TextWhite,
            outline = InactiveGray,
        )
        MaterialTheme(colorScheme = datePickerScheme) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            pickerState.selectedDateMillis?.let {
                                onEvent(TransactionEvent.SetDate(it))
                            }
                            showDatePicker = false
                        }
                    ) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("CANCEL")
                    }
                },
            ) {
                DatePicker(
                    state = pickerState,
                    showModeToggle = false,
                )
            }
        }
    }

    FormScaffold(
        title = "",
        onCancel = {
            onEvent(TransactionEvent.ClickCancel)
            onExit()
        },
        onSave = {
            onEvent(TransactionEvent.ClickSave)
            onExit()
        },
        modifier = modifier,
        showCancel = showCancel,
        onDelete = onDelete,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(SpaceXs),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = typeLabel,
                style = MaterialTheme.typography.bodyLarge,
                color = TextWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = SpaceM),
            )
            AppInput(
                label = "DATE",
                value = formatTransactionDate(state.date),
                onValueChange = {},
                onClick = { showDatePicker = true },
            )
            CommentInput(
                label = "COMMENT",
                value = state.comment,
                onValueChange = { onEvent(TransactionEvent.SetComment(it)) },
            )
            Text(
                text = "CATEGORIES",
                style = MaterialTheme.typography.bodyLarge,
                color = TextWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = SpaceM),
            )
            CategoryGrid(
                categories = state.categories,
                icons = state.icons,
                selectedCategoryId = state.selectedCategoryId,
                onSelectCategory = { onEvent(TransactionEvent.SelectCategory(it)) },
                onLongClickCategory = { onEditCategory(it) },
                onAddCategory = onAddCategory,
            )
            AppInput(
                label = "AMOUNT",
                value = state.amount,
                onValueChange = { onEvent(TransactionEvent.SetAmount(it)) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = { onEvent(TransactionEvent.PressCalculatorKey("=")) },
                ),
                balanceMode = true,
            )
            CalculatorRow(
                onKey = { onEvent(TransactionEvent.PressCalculatorKey(it)) },
            )
            Spacer(Modifier.height(SpaceXs))
        }
    }
}

@Composable
private fun CommentInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberTextFieldState(initialText = value)
    val focusRequester = remember { FocusRequester() }
    val bringIntoViewRequester = remember { BringIntoViewRequester() }

    LaunchedEffect(value) {
        val current = state.text.toString()
        if (value != current) {
            state.setTextAndPlaceCursorAtEnd(value)
        }
    }

    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }
            .collect { text ->
                if (text != value) {
                    onValueChange(text)
                }
            }
    }

    CompositionLocalProvider(
        LocalTextSelectionColors provides TextSelectionColors(
            handleColor = InactiveGray,
            backgroundColor = InactiveGray.copy(alpha = 0.4f),
        )
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(CornerXs))
                .background(ElementDark)
                .padding(horizontal = SpaceM, vertical = SpaceM),
            verticalArrangement = Arrangement.spacedBy(SpaceXxs),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = InactiveGray,
            )
            BasicTextField(
                state = state,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = TextWhite,
                ),
                cursorBrush = SolidColor(InactiveGray),
                lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3, maxHeightInLines = 3),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .bringIntoViewRequester(bringIntoViewRequester),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryGrid(
    categories: List<CategoryEntity>,
    icons: List<IconEntity>,
    selectedCategoryId: String?,
    onSelectCategory: (String?) -> Unit,
    onLongClickCategory: (String) -> Unit,
    onAddCategory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val iconMap = remember(icons) { icons.associateBy { it.id } }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 150.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(SpaceXs),
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(SpaceXs),
            verticalArrangement = Arrangement.spacedBy(SpaceXs),
        ) {
            categories.forEach { cat ->
                CategoryCell(
                    name = cat.name,
                    color = parseColor(cat.color),
                    icon = cat.iconId?.let { id -> iconMap[id]?.name }
                        ?.let { name -> iconNameToVector(name) },
                    selected = cat.id == selectedCategoryId,
                    onClick = {
                        onSelectCategory(if (cat.id == selectedCategoryId) null else cat.id)
                    },
                    onLongClick = { onLongClickCategory(cat.id) },
                )
            }
            AddCategoryCell(onClick = onAddCategory)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CategoryCell(
    name: String,
    color: Color,
    icon: ImageVector?,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .width(IconButtonSize),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(IconButtonSize)
                .clip(RoundedCornerShape(CornerXs))
                .background(color)
                .then(
                    if (selected) Modifier.border(1.dp, TextWhite, RoundedCornerShape(CornerXs))
                    else Modifier
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TextWhite,
                    modifier = Modifier.size(IconSize),
                )
            }
        }
        Spacer(Modifier.height(SpaceXxs))
        Text(
            text = name.uppercase(),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, lineHeight = 12.sp),
            color = if (selected) TextWhite else InactiveGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun AddCategoryCell(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.width(IconButtonSize),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FABAddButton(onClick = onClick)
        Spacer(Modifier.height(SpaceXxs))
        Text(
            text = "ADD",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, lineHeight = 12.sp),
            color = InactiveGray,
            maxLines = 1,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun CalculatorRow(
    onKey: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SpaceXs),
    ) {
        CalculatorKeys.forEach { key ->
            Surface(
                onClick = { onKey(key) },
                modifier = Modifier
                    .weight(1f)
                    .height(InputHeight),
                shape = RoundedCornerShape(CornerXs),
                color = ElementDark,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = key,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextWhite,
                    )
                }
            }
        }
    }
}
