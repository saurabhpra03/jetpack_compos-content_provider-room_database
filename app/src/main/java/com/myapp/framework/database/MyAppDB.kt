package com.myapp.framework.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.myapp.framework.database.dao.UserDao
import com.myapp.framework.database.entity.UserEntity

@Database(
    entities = [UserEntity::class],
    version = 1
)
@TypeConverters(Converters::class)
abstract class MyAppDB: RoomDatabase() {

    abstract fun userDao(): UserDao

}