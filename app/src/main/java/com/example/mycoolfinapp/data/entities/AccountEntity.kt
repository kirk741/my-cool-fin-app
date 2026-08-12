package com.example.mycoolfinapp.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.github.f4b6a3.ulid.UlidCreator

@Entity(
    tableName = "accounts",
    foreignKeys = [
        ForeignKey(
            entity = CurrencyEntity::class,
            parentColumns = ["code"],
            childColumns = ["currencyCode"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
    )
data class AccountEntity(
    @PrimaryKey val id: String = UlidCreator.getUlid().toString(),
    val name: String,
    val startBalance: Long,
    val resetDate: Long,
    val currentBalance: Long,
    val currencyCode: String
)
