package com.example.mycoolfinapp.ui.transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycoolfinapp.data.dao.AccountDao
import com.example.mycoolfinapp.data.dao.CategoryDao
import com.example.mycoolfinapp.data.dao.IconDao
import com.example.mycoolfinapp.data.dao.TransactionDao
import com.example.mycoolfinapp.data.entities.TransactionEntity
import com.github.f4b6a3.ulid.UlidCreator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TransactionViewModel(
    private val transactionDao: TransactionDao,
    private val accountDao: AccountDao,
    private val categoryDao: CategoryDao,
    private val iconDao: IconDao
): ViewModel() {
    private val _state = MutableStateFlow(TransactionState())
    val state = _state.asStateFlow()

    fun onEvent(event: TransactionEvent) {
        when(event) {
            is TransactionEvent.SetDate -> {
                _state.update { it.copy(date = event.date) }
            }
            is TransactionEvent.SetComment -> {
                _state.update { it.copy(comment = event.comment) }
            }
            is TransactionEvent.SetAmount -> {
                _state.update { it.copy(amount = sanitizeAmount(event.amount)) }
            }
            is TransactionEvent.SelectCategory -> {
                _state.update { it.copy(selectedCategoryId = event.categoryId) }
            }
            is TransactionEvent.LongClickCategory -> {} // handled by navigation
            TransactionEvent.ClickAddCategory -> {} // handled by navigation
            is TransactionEvent.PressCalculatorKey -> {
                handleCalculatorKey(event.key)
            }
            TransactionEvent.ClickSave -> saveTransaction()
            TransactionEvent.ClickDelete -> deleteTransaction()
            TransactionEvent.ClickCancel -> {
                _state.update { TransactionState() }
            }
        }
    }

    fun loadTransaction(transactionId: String) {
        viewModelScope.launch {
            val transaction = withContext(Dispatchers.IO) {
                transactionDao.getTransaction(transactionId)
            } ?: return@launch
            _state.update {
                it.copy(
                    editingTransactionId = transaction.id,
                    accountId = transaction.accountId,
                    typeId = transaction.typeId,
                    date = transaction.date,
                    comment = transaction.comment,
                    selectedCategoryId = transaction.categoryId,
                    amount = transaction.amount.toString()
                )
            }
            loadCategories(transaction.typeId)
            loadIcons()
        }
    }

    fun initForm(typeId: Int, accountId: String) {
        _state.update {
            it.copy(
                typeId = typeId,
                accountId = accountId,
                editingTransactionId = null,
                date = System.currentTimeMillis(),
                comment = "",
                selectedCategoryId = null,
                amount = "",
            )
        }
        loadCategories(typeId)
        loadIcons()
    }

    fun loadCategories(typeId: Int) {
        viewModelScope.launch {
            categoryDao.getCategoriesByType(typeId).collect { categories ->
                _state.update { it.copy(categories = categories) }
            }
        }
    }

    fun loadIcons() {
        viewModelScope.launch {
            iconDao.getIcons().collect { icons ->
                _state.update { it.copy(icons = icons) }
            }
        }
    }

    private fun handleCalculatorKey(key: String) {
        val current = _state.value.amount
        _state.update {
            it.copy(amount = when (key) {
                "C" -> ""
                "=" -> {
                    try { eval(current).toLong().toString() } catch (_: Exception) { current }
                }
                else -> {
                    val next = if (current == "0" || current.isEmpty()) key else current + key
                    sanitizeAmount(next)
                }
            })
        }
    }

    private fun sanitizeAmount(input: String): String {
        val allowed = setOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9', '+', '-', '*', '/')
        val result = StringBuilder()
        for (ch in input) {
            if (ch !in allowed) continue
            val last = result.lastOrNull()
            val isOperator = ch == '+' || ch == '-' || ch == '*' || ch == '/'
            val lastIsOperator = last == '+' || last == '-' || last == '*' || last == '/'
            if (isOperator) {
                if (lastIsOperator) continue
                if (result.isEmpty() && ch != '-') continue
            }
            result.append(ch)
        }
        return result.toString()
    }

    private fun eval(expr: String): Double {
        val parser = object {
            var pos = -1
            var ch = 0

            fun nextChar() {
                ch = if (++pos < expr.length) expr[pos].code else -1
            }

            fun eat(charToEat: Int): Boolean {
                while (ch == ' '.code) nextChar()
                if (ch == charToEat) { nextChar(); return true }
                return false
            }

            fun parse(): Double {
                nextChar()
                val x = parseExpression()
                if (pos < expr.length) throw RuntimeException()
                return x
            }

            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    when {
                        eat('+'.code) -> x += parseTerm()
                        eat('-'.code) -> x -= parseTerm()
                        else -> return x
                    }
                }
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    when {
                        eat('*'.code) -> x *= parseFactor()
                        eat('/'.code) -> x /= parseFactor()
                        else -> return x
                    }
                }
            }

            fun parseFactor(): Double {
                if (eat('+'.code)) return parseFactor()
                if (eat('-'.code)) return -parseFactor()

                var x: Double
                val startPos = this.pos
                if (eat('('.code)) {
                    x = parseExpression()
                    eat(')'.code)
                } else if (ch in '0'.code..'9'.code || ch == '.'.code) {
                    while (ch in '0'.code..'9'.code || ch == '.'.code) nextChar()
                    x = expr.substring(startPos, this.pos).toDouble()
                } else {
                    throw RuntimeException()
                }
                return x
            }
        }
        return parser.parse()
    }

    private fun saveTransaction() {
        viewModelScope.launch {
            val s = _state.value
            val raw = s.amount.trim()
            val amount = raw.toLongOrNull()
                ?: try {
                    eval(raw).toLong()
                } catch (_: Exception) {
                    return@launch
                }

            val transaction = TransactionEntity(
                id = s.editingTransactionId ?: UlidCreator.getUlid().toString(),
                amount = amount,
                date = s.date,
                comment = s.comment,
                categoryId = s.selectedCategoryId,
                accountId = s.accountId, // set from navigation or selected account
                typeId = s.typeId
            )

            if (s.editingTransactionId != null) {
                transactionDao.updateTransaction(transaction)
            } else {
                when (s.typeId) {
                    1 -> transactionDao.saveIncomeAndUpdateBalance(transaction, accountDao)
                    2 -> transactionDao.saveExpenseAndUpdateBalance(transaction, accountDao)
                    else -> transactionDao.insertTransaction(transaction)
                }
            }
        }
    }

    private fun deleteTransaction() {
        viewModelScope.launch {
            val id = _state.value.editingTransactionId ?: return@launch
            val transaction = withContext(Dispatchers.IO) {
                transactionDao.getTransaction(id)
            } ?: return@launch
            transactionDao.deleteTransactionAndReverseBalance(transaction, accountDao)
        }
    }
}
