package com.myapp.framework.repository

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import android.net.Uri
import androidx.core.net.toUri
import com.myapp.R
import com.myapp.framework.provider.UserProvider
import com.myapp.framework.database.entity.UserEntity
import com.myapp.presentation.utils.Resources
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context
) : UserRepository{

    override suspend fun addUser(userEntity: UserEntity): Resources<String> = withContext(Dispatchers.IO){
       try {
           val values = ContentValues().apply {
               put(UserProvider.USER_COLUMN_IMAGE, userEntity.image.toString())
               put(UserProvider.USER_COLUMN_NAME, userEntity.name)
               put(UserProvider.USER_COLUMN_EMAIL_ID, userEntity.emailId)
           }

           val response = context.contentResolver.insert(UserProvider.CONTENT_URI, values)

           response?.let {
               Resources.Success(context.getString(R.string.created_message))
           } ?: run {
               Resources.Failed(context.getString(R.string.something_went_wrong))
           }
       }catch (e: SQLiteConstraintException){
           Resources.Failed(context.getString(R.string.email_id_already_exists))
       }catch (e: Exception){
           Resources.Failed(e.message ?: context.getString(R.string.something_went_wrong))
       }
    }

    override suspend fun getUser(id: Int): Resources<UserEntity> = withContext(Dispatchers.IO) {
        try {
            val uri = Uri.withAppendedPath(UserProvider.CONTENT_URI, "$id")

            val cursor = context.contentResolver.query(
                uri, null, null, null, null)

            var userEntity: UserEntity? = null

            cursor?.use {
                if (it.moveToFirst()){
                    val id = it.getInt(it.getColumnIndexOrThrow(UserProvider.USER_COLUMN_ID))
                    val image = it.getString(it.getColumnIndexOrThrow(UserProvider.USER_COLUMN_IMAGE)).toUri()
                    val name = it.getString(it.getColumnIndexOrThrow(UserProvider.USER_COLUMN_NAME))
                    val emailId = it.getString(it.getColumnIndexOrThrow(UserProvider.USER_COLUMN_EMAIL_ID))

                    userEntity = UserEntity(id, image, name, emailId)
                }
            }

            userEntity?.let {
                Resources.Success(userEntity)
            } ?: run {
                Resources.Failed(context.getString(R.string.no_data_found))
            }
        }catch (e: Exception){
            Resources.Failed(e.message ?: context.getString(R.string.no_data_found))
        }
    }

    override suspend fun getUsers(): Resources<MutableList<UserEntity>> = withContext(Dispatchers.IO) {
        try {
            val cursor = context.contentResolver.query(
                UserProvider.CONTENT_URI, null, null, null, null
            )

            val list = mutableListOf<UserEntity>()

            cursor?.use {
                val columnId = it.getColumnIndex(UserProvider.USER_COLUMN_ID)
                val columnImage = it.getColumnIndex(UserProvider.USER_COLUMN_IMAGE)
                val columnName = it.getColumnIndex(UserProvider.USER_COLUMN_NAME)
                val columnEmailId = it.getColumnIndex(UserProvider.USER_COLUMN_EMAIL_ID)

                while (it.moveToNext()){
                    val id = it.getInt(columnId)
                    val image = it.getString(columnImage).toUri()
                    val name = it.getString(columnName)
                    val emailId = it.getString(columnEmailId)

                    list.add(UserEntity(id, image, name, emailId))
                }
            }

            if (list.isEmpty()) Resources.Failed(context.getString(R.string.no_data_found)) else Resources.Success(list)

        }catch (e: Exception){
            Resources.Failed(e.message ?: context.getString(R.string.no_data_found))
        }
    }

    override suspend fun updateUser(userEntity: UserEntity): Resources<String> = withContext(
        Dispatchers.IO) {
        try {
            val values = ContentValues().apply {
                put(UserProvider.USER_COLUMN_IMAGE, userEntity.image.toString())
                put(UserProvider.USER_COLUMN_NAME, userEntity.name)
                put(UserProvider.USER_COLUMN_EMAIL_ID, userEntity.emailId)
            }

            val uri = Uri.withAppendedPath(UserProvider.CONTENT_URI, "${userEntity.id}")
            val response = context.contentResolver.update(uri, values, null, null)

            if (response > 0) Resources.Success(context.getString(R.string.updated_message)) else Resources.Failed(context.getString(R.string.something_went_wrong))

        }catch (e: Exception){
            Resources.Failed(e.message ?: context.getString(R.string.something_went_wrong))
        }
    }

    override suspend fun deleteUser(id: Int): Resources<String> = withContext(Dispatchers.IO) {
        try {
            val uri = Uri.withAppendedPath(UserProvider.CONTENT_URI,"$id")
            val response = context.contentResolver.delete(uri, null, null)

            if (response > 0) Resources.Success(context.getString(R.string.deleted_message)) else Resources.Failed(context.getString(R.string.something_went_wrong))

        }catch (e: Exception){
            Resources.Failed(e.message ?: context.getString(R.string.something_went_wrong))
        }
    }
}