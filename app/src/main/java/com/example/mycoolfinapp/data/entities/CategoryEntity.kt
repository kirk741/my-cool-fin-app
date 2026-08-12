package com.example.mycoolfinapp.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.github.f4b6a3.ulid.UlidCreator

@Entity(
    tableName = "categories",
    foreignKeys = [
        ForeignKey(
            entity = IconEntity::class,
            parentColumns = ["id"],
            childColumns = ["iconId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = TypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["typeId"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class CategoryEntity(
    @PrimaryKey val id: String = UlidCreator.getUlid().toString(),
    val name: String,
    val color: String,
    val iconId: String?,
    val typeId: Int
)
