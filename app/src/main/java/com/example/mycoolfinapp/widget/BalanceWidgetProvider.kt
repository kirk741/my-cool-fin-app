package com.example.mycoolfinapp.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.widget.RemoteViews
import com.example.mycoolfinapp.MainActivity
import com.example.mycoolfinapp.MyCoolFinApp
import com.example.mycoolfinapp.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BalanceWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        BalanceWidgetUpdater.update(context, appWidgetIds)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val editor = prefs(context).edit()
        appWidgetIds.forEach { editor.remove(accountKey(it)) }
        editor.apply()
    }

    companion object {
        private const val PREFS_NAME = "balance_widget_prefs"

        internal fun prefs(context: Context): SharedPreferences =
            context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        internal fun accountKey(appWidgetId: Int): String = "account_$appWidgetId"
    }
}

object BalanceWidgetUpdater {

    fun update(context: Context, appWidgetIds: IntArray) {
        if (appWidgetIds.isEmpty()) return
        val appContext = context.applicationContext
        val app = appContext as MyCoolFinApp
        val prefs = BalanceWidgetProvider.prefs(appContext)
        val requested = mutableListOf<Pair<Int, String>>()
        for (widgetId in appWidgetIds) {
            val accountId = prefs.getString(BalanceWidgetProvider.accountKey(widgetId), null)
                ?: continue
            requested.add(widgetId to accountId)
        }
        if (requested.isEmpty()) return

        val db = app.database
        CoroutineScope(Dispatchers.IO).launch {
            val accounts = db.accountDao.getAllAccounts().first()
            val currencies = db.currencyDao.getAllCurrencies().first()
            val accountMap = accounts.associateBy { it.id }
            val symbolByCode = currencies.associate { it.code to it.symbol }
            val manager = AppWidgetManager.getInstance(appContext)

            requested.forEach { (widgetId, accountId) ->
                val account = accountMap[accountId] ?: return@forEach
                val symbol = symbolByCode[account.currencyCode] ?: account.currencyCode
                val views = RemoteViews(appContext.packageName, R.layout.widget_balance).apply {
                    setTextViewText(R.id.widget_balance_value, "${account.currentBalance} $symbol")
                    val launchIntent = Intent(appContext, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        putExtra(MainActivity.EXTRA_OPEN_EXPENSE, true)
                        putExtra(MainActivity.EXTRA_ACCOUNT_ID, accountId)
                    }
                    val pendingIntent = PendingIntent.getActivity(
                        appContext,
                        widgetId,
                        launchIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                    )
                    setOnClickPendingIntent(R.id.widget_balance_root, pendingIntent)
                }
                manager.updateAppWidget(widgetId, views)
            }
        }
    }

    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, BalanceWidgetProvider::class.java))
        if (ids.isNotEmpty()) {
            update(context, ids)
        }
    }
}
