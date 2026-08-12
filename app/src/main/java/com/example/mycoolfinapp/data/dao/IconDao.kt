package com.example.mycoolfinapp.data.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.mycoolfinapp.data.entities.IconEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IconDao {
    @Query("SELECT * FROM icons")
    fun getIcons(): Flow<List<IconEntity>>
}
