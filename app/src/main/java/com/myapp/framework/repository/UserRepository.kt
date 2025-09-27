package com.myapp.framework.repository

import com.myapp.framework.database.entity.UserEntity
import com.myapp.presentation.utils.Resources

interface UserRepository {

    suspend fun addUser(userEntity: UserEntity): Resources<String>
    suspend fun getUser(id: Int): Resources<UserEntity>
    suspend fun getUsers(): Resources<MutableList<UserEntity>>
    suspend fun updateUser(userEntity: UserEntity): Resources<String>
    suspend fun deleteUser(id: Int): Resources<String>

}