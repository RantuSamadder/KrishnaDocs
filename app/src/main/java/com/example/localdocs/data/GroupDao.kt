package com.example.localdocs.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupDao {
    @Insert
    suspend fun insert(group: GroupEntity): Long

    @Query("SELECT * FROM groups ORDER BY name")
    fun getAll(): Flow<List<GroupEntity>>
}
