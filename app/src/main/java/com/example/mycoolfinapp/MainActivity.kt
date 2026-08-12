package com.example.mycoolfinapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.LayoutDirection
import com.example.mycoolfinapp.data.entities.AccountEntity
import com.example.mycoolfinapp.ui.account.AccountEvent
import com.example.mycoolfinapp.ui.account.AccountScreen
import com.example.mycoolfinapp.ui.account.AccountViewModel
import com.example.mycoolfinapp.ui.category.CategoryEvent
import com.example.mycoolfinapp.ui.category.CategoryScreen
import com.example.mycoolfinapp.ui.category.CategoryViewModel
import com.example.mycoolfinapp.ui.main.MainScreen
import com.example.mycoolfinapp.ui.main.MainViewModel
import com.example.mycoolfinapp.ui.theme.BackgroundDark
import com.example.mycoolfinapp.ui.theme.MyCoolFinAppTheme
import com.example.mycoolfinapp.ui.theme.TextWhite
import com.example.mycoolfinapp.ui.transaction.TransactionScreen
import com.example.mycoolfinapp.ui.transaction.TransactionEvent
import com.example.mycoolfinapp.ui.transaction.TransactionViewModel
import com.example.mycoolfinapp.widget.BalanceWidgetUpdater

class MainActivity : ComponentActivity() {

    private val pendingExpenseAccount = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingExpenseAccount.value = intent?.getStringExtra(EXTRA_ACCOUNT_ID)?.takeIf {
            intent?.getBooleanExtra(EXTRA_OPEN_EXPENSE, false) == true
        }
        setContent {
            MyCoolFinAppTheme {
                val database = (application as MyCoolFinApp).database
                val accounts by produceState<List<AccountEntity>?>(initialValue = null) {
                    database.accountDao.getAllAccounts().collect { value = it }
                }
                val hasAccounts = accounts?.isNotEmpty() == true
                val isLoading = accounts == null

                var screenKey by rememberSaveable { mutableStateOf("main") }
                var editingAccountId by rememberSaveable { mutableStateOf<String?>(null) }
                var transactionTypeId by rememberSaveable { mutableStateOf(0) }
                var transactionAccountId by rememberSaveable { mutableStateOf("") }
                var editingCategoryId by rememberSaveable { mutableStateOf<String?>(null) }
                var categoryTypeId by rememberSaveable { mutableStateOf(2) }
                var editingTransactionId by rememberSaveable { mutableStateOf<String?>(null) }

                LaunchedEffect(accounts, pendingExpenseAccount.value) {
                    val loadedAccounts = accounts
                    if (loadedAccounts != null) {
                        val pendingAccount = pendingExpenseAccount.value
                        if (loadedAccounts.isEmpty()) {
                            screenKey = "account"
                        } else if (screenKey == "main" && pendingAccount != null) {
                            transactionTypeId = 2
                            transactionAccountId = loadedAccounts.firstOrNull { it.id == pendingAccount }?.id
                                ?: loadedAccounts.first().id
                            screenKey = "transaction"
                        }
                        pendingExpenseAccount.value = null
                        BalanceWidgetUpdater.updateAll(this@MainActivity)
                    }
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    when {
                        isLoading -> LoadingScreen()
                        screenKey == "account" -> {
                            val accountViewModel = remember { AccountViewModel(database.accountDao, database.currencyDao) }
                            LaunchedEffect(editingAccountId) {
                                editingAccountId?.let { accountViewModel.loadAccount(it) }
                            }
                            val state by accountViewModel.state.collectAsState()
                            val editingAccount = editingAccountId?.let { id -> accounts.orEmpty().find { it.id == id } }
                            AccountScreen(
                                state = state,
                                onEvent = accountViewModel::onEvent,
                                onExit = { screenKey = "main" },
                                showCancel = hasAccounts,
                                onDelete = editingAccount?.let { account ->
                                    {
                                        accountViewModel.onEvent(AccountEvent.DeleteAccount(account))
                                        screenKey = "main"
                                    }
                                },
                                modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()),
                            )
                        }
                        screenKey == "transaction" -> {
                            val transactionViewModel = remember {
                                TransactionViewModel(
                                    transactionDao = database.transactionDao,
                                    accountDao = database.accountDao,
                                    categoryDao = database.categoryDao,
                                    iconDao = database.iconDao,
                                )
                            }
                            LaunchedEffect(editingTransactionId, transactionTypeId, transactionAccountId) {
                                val editingId = editingTransactionId
                                if (editingId != null) {
                                    transactionViewModel.loadTransaction(editingId)
                                } else {
                                    transactionViewModel.initForm(transactionTypeId, transactionAccountId)
                                }
                            }
                            val state by transactionViewModel.state.collectAsState()
                            TransactionScreen(
                                state = state,
                                onEvent = transactionViewModel::onEvent,
                                onExit = {
                                    editingTransactionId = null
                                    screenKey = "main"
                                },
                                onAddCategory = {
                                    editingCategoryId = null
                                    categoryTypeId = if (transactionTypeId == 1) 1 else 2
                                    screenKey = "category"
                                },
                                onEditCategory = { categoryId ->
                                    editingCategoryId = categoryId
                                    screenKey = "category"
                                },
                                onDelete = if (state.editingTransactionId != null) {
                                    {
                                        transactionViewModel.onEvent(TransactionEvent.ClickDelete)
                                        editingTransactionId = null
                                        screenKey = "main"
                                    }
                                } else null,
                                modifier = Modifier.padding(
                                    start = innerPadding.calculateStartPadding(LayoutDirection.Ltr),
                                    end = innerPadding.calculateEndPadding(LayoutDirection.Ltr),
                                    bottom = innerPadding.calculateBottomPadding(),
                                ),
                            )
                        }
                        screenKey == "category" -> {
                            val categoryViewModel = remember {
                                CategoryViewModel(
                                    categoryDao = database.categoryDao,
                                    typeDao = database.typeDao,
                                    iconDao = database.iconDao,
                                )
                            }
                            LaunchedEffect(editingCategoryId) {
                                editingCategoryId?.let { categoryViewModel.loadCategory(it) }
                                    ?: categoryViewModel.initForm(categoryTypeId)
                            }
                            val state by categoryViewModel.state.collectAsState()
                            CategoryScreen(
                                state = state,
                                onEvent = categoryViewModel::onEvent,
                                onExit = { screenKey = "transaction" },
                                onDelete = if (editingCategoryId != null) {
                                    {
                                        categoryViewModel.onEvent(CategoryEvent.ClickDelete)
                                        screenKey = "transaction"
                                    }
                                } else null,
                                modifier = Modifier.padding(
                                    start = innerPadding.calculateStartPadding(LayoutDirection.Ltr),
                                    end = innerPadding.calculateEndPadding(LayoutDirection.Ltr),
                                    bottom = innerPadding.calculateBottomPadding(),
                                ),
                            )
                        }
                        else -> {
                            val mainViewModel = remember {
                                MainViewModel(
                                    accountDao = database.accountDao,
                                    transactionDao = database.transactionDao,
                                    typeDao = database.typeDao,
                                    categoryDao = database.categoryDao,
                                    currencyDao = database.currencyDao,
                                    iconDao = database.iconDao,
                                )
                            }
                            val state by mainViewModel.state.collectAsState()
                            MainScreen(
                                state = state,
                                onEvent = mainViewModel::onEvent,
                                onNavigateToAccount = {
                                    editingAccountId = null
                                    screenKey = "account"
                                },
                                onNavigateToTransaction = { typeId, accountId ->
                                    transactionTypeId = typeId
                                    transactionAccountId = accountId
                                    screenKey = "transaction"
                                },
                                onEditAccount = { accountId ->
                                    editingAccountId = accountId
                                    screenKey = "account"
                                },
                                onEditTransaction = { transactionId, typeId ->
                                    editingTransactionId = transactionId
                                    transactionTypeId = typeId
                                    screenKey = "transaction"
                                },
                                modifier = Modifier.padding(
                                    start = innerPadding.calculateStartPadding(LayoutDirection.Ltr),
                                    end = innerPadding.calculateEndPadding(LayoutDirection.Ltr),
                                    bottom = innerPadding.calculateBottomPadding(),
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingExpenseAccount.value = intent.getStringExtra(EXTRA_ACCOUNT_ID)?.takeIf {
            intent.getBooleanExtra(EXTRA_OPEN_EXPENSE, false)
        }
    }

    companion object {
        const val EXTRA_OPEN_EXPENSE = "com.example.mycoolfinapp.EXTRA_OPEN_EXPENSE"
        const val EXTRA_ACCOUNT_ID = "com.example.mycoolfinapp.EXTRA_ACCOUNT_ID"
    }
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(color = TextWhite)
    }
}
