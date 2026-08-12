package com.example.mycoolfinapp.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import compose.icons.TablerIcons
import compose.icons.tablericons.Refresh
import com.example.mycoolfinapp.data.entities.CategoryEntity
import com.example.mycoolfinapp.data.entities.IconEntity
import com.example.mycoolfinapp.data.entities.TransactionEntity
import com.example.mycoolfinapp.ui.components.AppDropdown
import com.example.mycoolfinapp.ui.components.DropdownOption
import com.example.mycoolfinapp.ui.components.FABAddButton
import com.example.mycoolfinapp.ui.components.FABSubtractButton
import com.example.mycoolfinapp.ui.components.iconNameToVector
import com.example.mycoolfinapp.ui.theme.BackgroundDark
import com.example.mycoolfinapp.ui.theme.CategoryColors
import com.example.mycoolfinapp.ui.theme.ChartHeight
import com.example.mycoolfinapp.ui.theme.CornerM
import com.example.mycoolfinapp.ui.theme.CornerXs
import com.example.mycoolfinapp.ui.theme.ElementDark
import com.example.mycoolfinapp.ui.theme.IconButtonSize
import com.example.mycoolfinapp.ui.theme.IconSize
import com.example.mycoolfinapp.ui.theme.InactiveGray
import com.example.mycoolfinapp.ui.theme.InputHeight
import com.example.mycoolfinapp.ui.theme.SpaceM
import com.example.mycoolfinapp.ui.theme.SpaceXs
import com.example.mycoolfinapp.ui.theme.SpaceXxxs
import com.example.mycoolfinapp.ui.theme.TextWhite
import kotlin.math.abs
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import androidx.compose.ui.unit.dp

private const val OTHER_CATEGORY_ID = "__other__"

private fun parseColor(hex: String): Color {
    val clean = hex.removePrefix("#")
    return try {
        Color(android.graphics.Color.parseColor("#$clean"))
    } catch (_: Exception) {
        CategoryColors[0]
    }
}

private fun makeChartData(
    transactions: List<TransactionEntity>,
    categories: List<CategoryEntity>,
    typeId: Int,
    accountId: String,
    startDate: Long,
    endDate: Long,
): List<ChartCategoryData> {
    val filtered = transactions.filter {
        it.typeId == typeId && it.accountId == accountId && it.date in startDate..endDate
    }
    if (filtered.isEmpty()) return emptyList()

    val grouped = filtered.groupBy { it.categoryId }
    val total = grouped.values.sumOf { txns -> txns.sumOf { abs(it.amount) } }.toFloat()
    if (total <= 0f) return emptyList()
    val catMap = categories.associateBy { it.id }

    return grouped.mapNotNull { (catId, txns) ->
        val sum = txns.sumOf { abs(it.amount) }
        if (sum <= 0L) return@mapNotNull null
        val cat = catId?.let { catMap[it] }
        ChartCategoryData(
            categoryId = cat?.id ?: OTHER_CATEGORY_ID,
            categoryName = cat?.name ?: "Other",
            color = if (cat != null) parseColor(cat.color) else InactiveGray,
            total = sum,
            fraction = sum / total,
        )
    }.sortedByDescending { it.total }
}

private fun makeTransactionItems(
    transactions: List<TransactionEntity>,
    categories: List<CategoryEntity>,
    icons: List<IconEntity>,
    typeId: Int,
    accountId: String,
    startDate: Long,
    endDate: Long,
): List<TransactionDisplayItem> {
    val filtered = transactions.filter {
        (it.typeId == typeId || it.typeId == 3) && it.accountId == accountId && it.date in startDate..endDate
    }
    if (filtered.isEmpty()) return emptyList()

    val total = filtered.filter { it.typeId != 3 }.sumOf { abs(it.amount) }.toFloat()
    val catMap = categories.associateBy { it.id }
    val iconMap = icons.associateBy { it.id }

    return filtered.map { txn ->
        val cat = txn.categoryId?.let { catMap[it] }
        val isReset = txn.typeId == 3
        val icon = if (isReset) null
        else cat?.iconId?.let { id -> iconMap[id]?.name }
            ?.let { name -> iconNameToVector(name) }
        TransactionDisplayItem(
            id = txn.id,
            categoryId = txn.categoryId,
            categoryName = if (isReset) "RESET" else (cat?.name ?: "Other"),
            categoryColor = if (isReset) InactiveGray else (if (cat != null) parseColor(cat.color) else InactiveGray),
            icon = icon,
            amount = txn.amount,
            percentage = if (total > 0f && !isReset) abs(txn.amount) / total else 0f,
            date = txn.date,
            comment = txn.comment,
            isReset = isReset,
            typeId = txn.typeId,
        )
    }
}

private fun formatDate(timestamp: Long): String {
    if (timestamp == 0L) return ""
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    state: MainState,
    onEvent: (MainEvent) -> Unit,
    onNavigateToAccount: () -> Unit,
    onNavigateToTransaction: (typeId: Int, accountId: String) -> Unit,
    onEditAccount: (accountId: String) -> Unit,
    onEditTransaction: (transactionId: String, typeId: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedAccount = state.accounts.find { it.id == state.selectedAccountId }
    val accountName = (selectedAccount?.name ?: "ACCOUNT").uppercase()
    val currency = selectedAccount?.currencyCode ?: ""
    val currencySymbol = state.currencies.find { it.code == currency }?.symbol ?: currency

    val startDate = if (state.startDate != 0L) state.startDate else selectedAccount?.resetDate ?: 0L
    val endDate = if (state.endDate != 0L) state.endDate else selectedAccount?.resetDate?.let { it + 30L * 24 * 60 * 60 * 1000 } ?: 0L

    val filteredTxns = state.transactions.filter {
        it.accountId == state.selectedAccountId && it.date in startDate..endDate
    }
    val expenseTotal = filteredTxns.filter { it.typeId == 2 }.sumOf { it.amount }
    val incomeTotal = filteredTxns.filter { it.typeId == 1 }.sumOf { it.amount }

    val chartData = remember(state.transactions, state.categories, state.activeTypeId, state.selectedAccountId, startDate, endDate) {
        makeChartData(state.transactions, state.categories, state.activeTypeId, state.selectedAccountId, startDate, endDate)
    }

    val transactionItems = remember(state.transactions, state.categories, state.icons, state.activeTypeId, state.selectedAccountId, startDate, endDate) {
        makeTransactionItems(state.transactions, state.categories, state.icons, state.activeTypeId, state.selectedAccountId, startDate, endDate)
    }

    val expenseLabel = (state.types.find { it.id == 2 }?.name ?: "Expenses").uppercase()
    val incomeLabel = (state.types.find { it.id == 1 }?.name ?: "Incomes").uppercase()

    var showDateRangePicker by remember { mutableStateOf(false) }

    if (showDateRangePicker) {
        val rangeState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = startDate.takeIf { it != 0L },
            initialSelectedEndDateMillis = endDate.takeIf { it != 0L },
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
                onDismissRequest = { showDateRangePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val s = rangeState.selectedStartDateMillis
                            val e = rangeState.selectedEndDateMillis
                            if (s != null && e != null) {
                                onEvent(MainEvent.SelectDateRange(s, e))
                            }
                            showDateRangePicker = false
                        }
                    ) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDateRangePicker = false }) {
                        Text("CANCEL")
                    }
                },
            ) {
                DateRangePicker(
                    state = rangeState,
                    showModeToggle = false,
                )
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ElementDark),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = SpaceM, end = SpaceM, top = SpaceM, bottom = SpaceXs),
            verticalArrangement = Arrangement.spacedBy(SpaceXs),
        ) {
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Text(
                text = accountName,
                style = MaterialTheme.typography.bodyLarge,
                color = TextWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selectedAccount?.let { onEditAccount(it.id) }
                    },
                textAlign = TextAlign.Center,
            )
            Text(
                text = "BALANCE: ${selectedAccount?.currentBalance} $currencySymbol",
                style = MaterialTheme.typography.bodyLarge,
                color = TextWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selectedAccount?.let { onEditAccount(it.id) }
                    },
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(SpaceXs))

            ChartWithTooltip(
                categories = chartData,
                selectedCategoryId = state.hoveredCategory,
                currencySymbol = currencySymbol,
                onCategoryTap = { catId ->
                    onEvent(
                        if (catId == state.hoveredCategory) MainEvent.HoverChartCategory(null)
                        else MainEvent.HoverChartCategory(catId)
                    )
                },
            )

            Text(
                text = "${formatDate(startDate)} — ${formatDate(endDate)}".uppercase(),
                style = MaterialTheme.typography.bodySmall,
                color = InactiveGray,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDateRangePicker = true },
                textAlign = TextAlign.Center,
            )

            StatsRow(
                activeTypeId = state.activeTypeId,
                expenseLabel = expenseLabel,
                expenseTotal = expenseTotal,
                incomeLabel = incomeLabel,
                incomeTotal = incomeTotal,
                currency = currencySymbol,
                onToggleActiveType = { onEvent(MainEvent.ToggleActiveType) },
                onResetBalance = { onEvent(MainEvent.ClickResetBalance) },
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(topStart = CornerM, topEnd = CornerM))
                .background(BackgroundDark),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = SpaceM, vertical = SpaceM),
                verticalArrangement = Arrangement.spacedBy(SpaceXs),
            ) {
                TransactionSurface(
                    items = transactionItems,
                    currencySymbol = currencySymbol,
                    onEditTransaction = onEditTransaction,
                )
            }

            BottomBar(
                accounts = state.accounts.map { DropdownOption(it.name, it.id) },
                selectedAccountId = state.selectedAccountId,
                onAccountSelected = { onEvent(MainEvent.SelectAccount(it)) },
                onAddNewAccount = onNavigateToAccount,
                onEditAccount = onEditAccount,
                onAddIncome = { selectedAccount?.let { onNavigateToTransaction(1, it.id) } },
                onAddExpense = { selectedAccount?.let { onNavigateToTransaction(2, it.id) } },
                modifier = Modifier.padding(horizontal = SpaceM, vertical = SpaceM),
            )
        }
    }
}

@Composable
private fun ChartWithTooltip(
    categories: List<ChartCategoryData>,
    selectedCategoryId: String?,
    currencySymbol: String,
    onCategoryTap: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        selectedCategoryId?.let { id ->
            val cat = categories.find { it.categoryId == id }
            if (cat != null) {
                val name = cat.categoryName.uppercase()
                Text(
                    text = if (name.isBlank()) "${cat.total} $currencySymbol"
                    else "$name — ${cat.total} $currencySymbol",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextWhite,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = SpaceXs),
                )
            }
        }

        if (categories.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ChartHeight)
                    .clip(RoundedCornerShape(CornerM))
                    .background(BackgroundDark),
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ChartHeight)
                    .clip(RoundedCornerShape(CornerM)),
                horizontalArrangement = Arrangement.spacedBy(SpaceXxxs),
            ) {
                categories.forEachIndexed { index, cat ->
                    val isSelected = cat.categoryId == selectedCategoryId
                    val borderShape = when {
                        categories.size == 1 -> RoundedCornerShape(CornerM)
                        index == 0 -> RoundedCornerShape(topStart = CornerM, bottomStart = CornerM)
                        index == categories.lastIndex -> RoundedCornerShape(topEnd = CornerM, bottomEnd = CornerM)
                        else -> RectangleShape
                    }
                    Box(
                        modifier = Modifier
                            .weight(cat.fraction)
                            .fillMaxHeight()
                            .background(cat.color)
                            .then(
                                if (isSelected) Modifier.border(1.dp, TextWhite, borderShape)
                                else Modifier
                            )
                            .clickable { onCategoryTap(cat.categoryId) },
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsRow(
    activeTypeId: Int,
    expenseLabel: String,
    expenseTotal: Long,
    incomeLabel: String,
    incomeTotal: Long,
    currency: String,
    onToggleActiveType: () -> Unit,
    onResetBalance: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onResetBalance,
            shape = RoundedCornerShape(CornerXs),
            color = BackgroundDark,
            modifier = Modifier.size(IconButtonSize),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = TablerIcons.Refresh,
                    contentDescription = "Reset",
                    tint = TextWhite,
                )
            }
        }

        Spacer(Modifier.weight(1f))

        Column(
            modifier = Modifier.clickable(onClick = onToggleActiveType),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (activeTypeId == 2) {
                Text(
                    text = "$expenseLabel: $expenseTotal $currency",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextWhite,
                )
                Text(
                    text = "$incomeLabel: $incomeTotal $currency",
                    style = MaterialTheme.typography.bodySmall,
                    color = InactiveGray,
                )
            } else {
                Text(
                    text = "$incomeLabel: $incomeTotal $currency",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextWhite,
                )
                Text(
                    text = "$expenseLabel: $expenseTotal $currency",
                    style = MaterialTheme.typography.bodySmall,
                    color = InactiveGray,
                )
            }
        }

        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun TransactionSurface(
    items: List<TransactionDisplayItem>,
    currencySymbol: String,
    onEditTransaction: (transactionId: String, typeId: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpaceXs),
    ) {
        items.forEach { txn ->
            TransactionRow(
                txn = txn,
                currencySymbol = currencySymbol,
                onClick = { onEditTransaction(txn.id, txn.typeId) },
            )
        }
    }
}

@Composable
private fun TransactionRow(
    txn: TransactionDisplayItem,
    currencySymbol: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isReset = txn.isReset
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CornerXs),
        color = ElementDark,
    ) {
        Row(
            modifier = Modifier.height(InputHeight),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(IconButtonSize)
                    .clip(RoundedCornerShape(CornerXs))
                    .background(txn.categoryColor),
                contentAlignment = Alignment.Center,
            ) {
                val icon = if (isReset) TablerIcons.Refresh else txn.icon
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = TextWhite,
                        modifier = Modifier.size(IconSize),
                    )
                }
            }
            Spacer(Modifier.width(SpaceXs))
            Text(
                text = txn.categoryName.uppercase(),
                style = MaterialTheme.typography.bodyLarge,
                color = if (isReset) InactiveGray else TextWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (!isReset) {
                Text(
                    text = "${(txn.percentage * 100).roundToInt()}%",
                    style = MaterialTheme.typography.bodyLarge,
                    color = InactiveGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(InputHeight),
                )
                Spacer(Modifier.width(SpaceM))
            }
            Text(
                text = "${txn.amount} $currencySymbol",
                style = MaterialTheme.typography.bodyLarge,
                color = if (isReset) InactiveGray else TextWhite,
                modifier = Modifier.padding(end = SpaceXs),
            )
        }
    }
}

@Composable
private fun BottomBar(
    accounts: List<DropdownOption>,
    selectedAccountId: String,
    onAccountSelected: (String) -> Unit,
    onAddNewAccount: () -> Unit,
    onEditAccount: (accountId: String) -> Unit,
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SpaceXs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppDropdown(
            selectedValue = accounts.find { it.value == selectedAccountId }?.label ?: "",
            options = accounts,
            onOptionSelected = onAccountSelected,
            onAddNew = onAddNewAccount,
            onEditAccount = onEditAccount,
            modifier = Modifier.weight(1f),
        )
        FABAddButton(onClick = onAddIncome)
        FABSubtractButton(onClick = onAddExpense)
    }
}
