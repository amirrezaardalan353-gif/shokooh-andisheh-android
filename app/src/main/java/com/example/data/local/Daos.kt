package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Query("SELECT COUNT(*) FROM students")
    suspend fun count(): Int

    @Query("SELECT * FROM students WHERE mobile = :mobile LIMIT 1")
    suspend fun getByMobile(mobile: String): StudentAccountEntity?

    @Query("SELECT * FROM students WHERE mobile = :mobile LIMIT 1")
    fun observeByMobile(mobile: String): Flow<StudentAccountEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(students: List<StudentAccountEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(student: StudentAccountEntity)

    @Update
    suspend fun update(student: StudentAccountEntity)

    @Query("DELETE FROM students")
    suspend fun deleteAll()
}
