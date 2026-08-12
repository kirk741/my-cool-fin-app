package com.example.mycoolfinapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.mycoolfinapp.data.entities.TransactionEntity
import kotlinx.coroutines.flow.Flow

private const val RESET_PREVIOUS_BALANCE_PREFIX = "reset-prev:"

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :transactionId LIMIT 1")
    fun getTransaction(transactionId: String): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    @Transaction
    suspend fun saveExpenseAndUpdateBalance(
        transaction: TransactionEntity,
        accountDao: AccountDao
    ) {
        if (transaction.typeId == 2) {
            insertTransaction(transaction)
            accountDao.decreaseAccountBalance(transaction.accountId, transaction.amount)
        }
    }

    @Transaction
    suspend fun saveIncomeAndUpdateBalance(
        transaction: TransactionEntity,
        accountDao: AccountDao
    ) {
        if (transaction.typeId == 1) {
            insertTransaction(transaction)
            accountDao.increaseAccountBalance(transaction.accountId, transaction.amount)
        }
    }

    @Transaction
    suspend fun resetAccountBalanceToTarget(
        accountId: String,
        targetBalance: Long,
        resetTypeId: Int = 3,
        accountDao: AccountDao
    ) {
        val account = accountDao.getAccount(accountId) ?: return
        val current = account.currentBalance
        val difference = targetBalance - current

        if (difference != 0L) {
            val correctionTransaction = TransactionEntity(
                amount = kotlin.math.abs(difference),
                accountId = accountId,
                categoryId = null,
                typeId = resetTypeId,
                date = System.currentTimeMillis(),
                comment = "$RESET_PREVIOUS_BALANCE_PREFIX$current"
            )
            insertTransaction(correctionTransaction)
            accountDao.updateAccountBalance(accountId, targetBalance)
        }
    }

    @Transaction
    suspend fun deleteTransactionAndReverseBalance(
        transaction: TransactionEntity,
        accountDao: AccountDao
    ) {
        when (transaction.typeId) {
            1 -> accountDao.decreaseAccountBalance(transaction.accountId, transaction.amount)
            2 -> accountDao.increaseAccountBalance(transaction.accountId, transaction.amount)
            3 -> {
                val previousBalance = transaction.comment
                    .removePrefix(RESET_PREVIOUS_BALANCE_PREFIX)
                    .toLongOrNull()
                if (previousBalance != null) {
                    accountDao.updateAccountBalance(transaction.accountId, previousBalance)
                }
            }
        }
        deleteTransaction(transaction)
    }
}
