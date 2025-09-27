package com.myapp.di

import android.content.Context
import androidx.room.Room
import com.myapp.framework.database.MyAppDB
import com.myapp.framework.database.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    fun provideMyAppDB(@ApplicationContext context: Context): MyAppDB = Room.databaseBuilder(
        context, MyAppDB::class.java, "myapp.db"
    )
        .build()

    @Provides
    fun provideUserDao(db: MyAppDB): UserDao = db.userDao()

}