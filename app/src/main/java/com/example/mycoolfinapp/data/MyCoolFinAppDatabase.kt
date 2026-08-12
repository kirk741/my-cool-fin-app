package com.example.mycoolfinapp.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.mycoolfinapp.data.dao.AccountDao
import com.example.mycoolfinapp.data.dao.CategoryDao
import com.example.mycoolfinapp.data.dao.CurrencyDao
import com.example.mycoolfinapp.data.dao.IconDao
import com.example.mycoolfinapp.data.dao.TransactionDao
import com.example.mycoolfinapp.data.dao.TypeDao
import com.example.mycoolfinapp.data.entities.AccountEntity
import com.example.mycoolfinapp.data.entities.CategoryEntity
import com.example.mycoolfinapp.data.entities.CurrencyEntity
import com.example.mycoolfinapp.data.entities.IconEntity
import com.example.mycoolfinapp.data.entities.TransactionEntity
import com.example.mycoolfinapp.data.entities.TypeEntity

@Database(
    version = 1,
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        CurrencyEntity::class,
        IconEntity::class,
        TransactionEntity::class,
        TypeEntity::class
    ]
)
abstract class MyCoolFinAppDatabase: RoomDatabase() {
    abstract val accountDao: AccountDao
    abstract val categoryDao: CategoryDao
    abstract val transactionDao: TransactionDao
    abstract val currencyDao: CurrencyDao
    abstract val typeDao: TypeDao
    abstract val iconDao: IconDao
}