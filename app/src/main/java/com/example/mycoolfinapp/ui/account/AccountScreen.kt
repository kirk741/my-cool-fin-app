package com.example.mycoolfinapp.ui.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import com.example.mycoolfinapp.ui.components.AppDropdown
import com.example.mycoolfinapp.ui.components.AppInput
import com.example.mycoolfinapp.ui.components.DropdownOption
import com.example.mycoolfinapp.ui.components.FormScaffold
import com.example.mycoolfinapp.ui.theme.BackgroundDark
import com.example.mycoolfinapp.ui.theme.ElementDark
import com.example.mycoolfinapp.ui.theme.InactiveGray
import com.example.mycoolfinapp.ui.theme.SpaceM
import com.example.mycoolfinapp.ui.theme.SpaceXs
import com.example.mycoolfinapp.ui.theme.TextWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val DefaultCurrencies = listOf("USD", "EUR", "RUB")

private fun formatAccountDate(timestamp: Long): String {
    if (timestamp == 0L) return ""
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    sdf.timeZone = TimeZone.getTimeZone("UTC")
    return sdf.format(Date(timestamp)).uppercase()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    state: AccountState,
    onEvent: (AccountEvent) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    showCancel: Boolean = true,
    onDelete: (() -> Unit)? = null,
) {
    val currencyOptions = (state.currencies.map { it.code } + DefaultCurrencies)
        .distinct()
        .map { DropdownOption(it, it) }

    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.resetDate.takeIf { it != 0L }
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
                                onEvent(AccountEvent.SetResetDate(it))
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
            onEvent(AccountEvent.ClickCancel)
            onExit()
        },
        onSave = {
            onEvent(AccountEvent.ClickSave)
            onExit()
        },
        modifier = modifier,
        showCancel = showCancel,
        onDelete = onDelete,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(SpaceXs),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "ACCOUNT",
                style = MaterialTheme.typography.bodyLarge,
                color = TextWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = SpaceM),
            )
            AppInput(
                label = "NAME",
                value = state.name.uppercase(),
                onValueChange = { onEvent(AccountEvent.SetName(it)) },
            )
            AppDropdown(
                selectedValue = state.currencyCode,
                options = currencyOptions,
                onOptionSelected = { onEvent(AccountEvent.SetCurrencyCode(it)) },
            )
            AppInput(
                label = "RESET DATE",
                value = formatAccountDate(state.resetDate),
                onValueChange = {},
                onClick = { showDatePicker = true },
            )
            Text(
                text = "BALANCE",
                style = MaterialTheme.typography.bodyLarge,
                color = TextWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = SpaceM),
            )
            AppInput(
                label = "CURRENT",
                value = state.currentBalance.toString().takeIf { it != "0" } ?: "",
                onValueChange = { onEvent(AccountEvent.SetCurrentBalance(it.toLongOrNull() ?: 0L)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                balanceMode = true,
            )
            AppInput(
                label = "START",
                value = state.startBalance.toString().takeIf { it != "0" } ?: "",
                onValueChange = { onEvent(AccountEvent.SetStartBalance(it.toLongOrNull() ?: 0L)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                balanceMode = true,
            )
            Spacer(Modifier.height(SpaceXs))
        }
    }
}
