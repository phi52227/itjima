package com.itjima.reminder.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {

    @Query(
        """
        SELECT * FROM todos WHERE isDone = 0
        ORDER BY
          CASE WHEN dueAt IS NULL THEN 1 ELSE 0 END,
          dueAt ASC,
          createdAt ASC
        """
    )
    fun observeActive(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE isDone = 1 ORDER BY updatedAt DESC")
    fun observeDone(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE id = :id")
    suspend fun getById(id: Long): TodoEntity?

    @Query("SELECT * FROM todos WHERE isDone = 0")
    suspend fun getAllActive(): List<TodoEntity>

    @Insert
    suspend fun insert(todo: TodoEntity): Long

    @Update
    suspend fun update(todo: TodoEntity)

    @Delete
    suspend fun delete(todo: TodoEntity)
}
