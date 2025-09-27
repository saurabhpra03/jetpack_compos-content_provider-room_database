package com.myapp.framework.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.myapp.framework.database.entity.UserEntity

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.Companion.ABORT)
    suspend fun addUser(userEntity: UserEntity): Long

    @Update
    suspend fun updateUser(userEntity: UserEntity): Int

    @Query("SELECT * FROM user WHERE id = :id")
    suspend fun getUserFromId(id: Int): UserEntity?

    @Query("SELECT * FROM user ORDER BY id ASC")
    suspend fun users(): List<UserEntity>?

    @Query("DELETE FROM user WHERE id = :id")
    suspend fun deleteUser(id: Int): Int
}