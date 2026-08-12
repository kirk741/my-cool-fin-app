package com.example.mycoolfinapp

import android.app.Application
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.mycoolfinapp.data.MyCoolFinAppDatabase

class MyCoolFinApp : Application() {
    val database: MyCoolFinAppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            MyCoolFinAppDatabase::class.java,
            "mycoolfinapp.db"
        ).addCallback(DatabaseCallback)
        .build()
    }

    private object DatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            seed(db)
        }

        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            seed(db)
        }

        private fun seed(db: SupportSQLiteDatabase) {
            db.execSQL("INSERT OR IGNORE INTO currencies (code, symbol) VALUES ('USD', '\$'), ('EUR', '€'), ('RUB', '₽')")
            db.execSQL("INSERT OR IGNORE INTO types (id, name) VALUES (1, 'Income'), (2, 'Expense'), (3, 'Reset')")
            db.execSQL("INSERT OR IGNORE INTO icons (id, name) VALUES " +
                "('ShoppingCart', 'ShoppingCart'), ('Home', 'Home'), ('Car', 'Car'), " +
                "('Tools', 'Tools'), ('ToolsKitchen', 'ToolsKitchen'), ('Mug', 'Mug'), " +
                "('Pizza', 'Pizza'), ('Wallet', 'Wallet'), ('Cash', 'Cash'), " +
                "('CreditCard', 'CreditCard'), ('Plane', 'Plane'), ('Train', 'Train'), " +
                "('Bus', 'Bus'), ('Bike', 'Bike'), ('Book', 'Book'), ('Phone', 'Phone'), " +
                "('Pill', 'Pill'), ('Music', 'Music'), ('Movie', 'Movie'), ('Trophy', 'Trophy'), " +
                "('Gift', 'Gift'), ('Star', 'Star'), ('Heart', 'Heart'), ('Tree', 'Tree'), " +
                "('Droplet', 'Droplet'), ('Camera', 'Camera'), ('Scissors', 'Scissors'), " +
                "('Receipt', 'Receipt'), ('Ticket', 'Ticket'), ('Brush', 'Brush'), " +
                "('Briefcase', 'Briefcase'), ('CurrencyDollar', 'CurrencyDollar'), " +
                "('ReportMoney', 'ReportMoney'), ('SmartHome', 'SmartHome'), ('Basket', 'Basket'), " +
                "('Run', 'Run'), ('Swimming', 'Swimming'), ('Diamond', 'Diamond'), " +
                "('Wifi', 'Wifi'), ('Clock', 'Clock'), ('IceCream', 'IceCream')")
        }
    }
}
