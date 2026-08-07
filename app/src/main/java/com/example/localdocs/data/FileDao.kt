package com.example.localdocs.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FileDao {

    @Insert
    suspend fun insert(file: FileEntity): Long

    @Update
    suspend fun update(file: FileEntity)

    @Delete
    suspend fun delete(file: FileEntity)

    @Query("SELECT * FROM files WHERE id = :id")
    suspend fun getById(id: Long): FileEntity?

    // Empty query returns everything; otherwise filter by title (case-insensitive).
    @Query(
        """
        SELECT * FROM files
        WHERE (:query = '' OR title LIKE '%' || :query || '%')
        ORDER BY dateAdded DESC
        """
    )
    fun search(query: String): Flow<List<FileEntity>>

    @Query("UPDATE files SET groupId = :groupId WHERE id IN (:ids)")
    suspend fun assignGroup(ids: List<Long>, groupId: Long?)
}
