package com.example.mycoolfinapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "types")
data class TypeEntity(
    @PrimaryKey val id: Int,
    val name: String
)
