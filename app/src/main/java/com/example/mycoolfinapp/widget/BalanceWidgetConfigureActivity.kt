package com.example.mycoolfinapp.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.example.mycoolfinapp.MyCoolFinApp
import com.example.mycoolfinapp.ui.theme.BackgroundDark
import com.example.mycoolfinapp.ui.theme.CornerXs
import com.example.mycoolfinapp.ui.theme.ElementDark
import com.example.mycoolfinapp.ui.theme.MyCoolFinAppTheme
import com.example.mycoolfinapp.ui.theme.SpaceM
import com.example.mycoolfinapp.ui.theme.SpaceXs
import com.example.mycoolfinapp.ui.theme.TextWhite

class BalanceWidgetConfigureActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        setResult(RESULT_CANCELED)

        setContent {
            MyCoolFinAppTheme {
                val database = (application as MyCoolFinApp).database
                val accounts by database.accountDao.getAllAccounts()
                    .collectAsState(initial = emptyList())
                val currencies by database.currencyDao.getAllCurrencies()
                    .collectAsState(initial = emptyList())
                val symbols = currencies.associate { it.code to it.symbol }

                fun selectAccount(accountId: String) {
                    BalanceWidgetProvider.prefs(this@BalanceWidgetConfigureActivity)
                        .edit()
                        .putString(BalanceWidgetProvider.accountKey(appWidgetId), accountId)
                        .apply()
                    BalanceWidgetUpdater.update(
                        this@BalanceWidgetConfigureActivity,
                        intArrayOf(appWidgetId)
                    )
                    val result = Intent().putExtra(
                        AppWidgetManager.EXTRA_APPWIDGET_ID,
                        appWidgetId
                    )
                    setResult(RESULT_OK, result)
                    finish()
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(BackgroundDark)
                        .statusBarsPadding()
                        .padding(SpaceM),
                    verticalArrangement = Arrangement.spacedBy(SpaceXs),
                ) {
                    Text(
                        text = "CHOOSE ACCOUNT FOR WIDGET",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextWhite,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = SpaceM),
                    )
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(SpaceXs),
                    ) {
                        items(accounts, key = { it.id }) { account ->
                            Surface(
                                onClick = { selectAccount(account.id) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(CornerXs),
                                color = ElementDark,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(SpaceM),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = account.name.uppercase(),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TextWhite,
                                        maxLines = 1,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = "${account.currentBalance} ${symbols[account.currencyCode] ?: account.currencyCode}",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TextWhite,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
