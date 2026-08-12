package com.example.mycoolfinapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.github.f4b6a3.ulid.UlidCreator

@Entity(tableName = "icons")
data class IconEntity(
    @PrimaryKey val id: String = UlidCreator.getUlid().toString(),
    val name: String
)
