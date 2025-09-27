package com.myapp.framework.provider

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import androidx.core.net.toUri
import com.myapp.BuildConfig
import com.myapp.di.ContentProviderEntryPoint
import com.myapp.framework.database.dao.UserDao
import com.myapp.framework.database.entity.UserEntity
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.runBlocking

class UserProvider() : ContentProvider() {

    companion object {
        const val AUTHORITY = BuildConfig.AUTHORITY

        // User Table URI
        val CONTENT_URI = "content://$AUTHORITY/user".toUri()

        // UserEntity Table
        const val USER_TABLE = "user"

        // UserEntity Column
        const val USER_COLUMN_ID = "id"
        const val USER_COLUMN_IMAGE = "image"
        const val USER_COLUMN_NAME = "name"
        const val USER_COLUMN_EMAIL_ID = "emailId"
    }

    private lateinit var userDao: UserDao

    private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
        addURI(AUTHORITY, USER_TABLE, 1) // All user
        addURI(AUTHORITY, "$USER_TABLE/#", 2) // Single user by ID
    }

    override fun onCreate(): Boolean {

        val context = context ?: return false

        val hiltEntryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext, ContentProviderEntryPoint::class.java
        )

        userDao = hiltEntryPoint.userDao()

        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String?>?,
        selection: String?,
        selectionArgs: Array<out String?>?,
        sortOrder: String?
    ): Cursor? {
        val matrixCursor = MatrixCursor(
            arrayOf(
                USER_COLUMN_ID,
                USER_COLUMN_IMAGE,
                USER_COLUMN_NAME,
                USER_COLUMN_EMAIL_ID
            )
        )

        runBlocking {
            when (uriMatcher.match(uri)) {
                1 -> {
                    val users = userDao.users()



                    users?.forEach {
                        matrixCursor.addRow(arrayOf(it.id, it.image, it.name, it.emailId))
                    }
                }

                2 -> {
                    val id = uri.lastPathSegment?.toIntOrNull()
                    id?.let {
                        val user = userDao.getUserFromId(id)
                        user?.let {
                            matrixCursor.addRow(arrayOf(it.id, it.image, it.name, it.emailId))
                        }
                    }

                }

                else -> throw IllegalArgumentException("Unsupported URI: $uri")
            }
        }

        return matrixCursor
    }

    override fun getType(uri: Uri): String? = when (uriMatcher.match(uri)) {
        1 -> "vnd.android.cursor.dir/vnd.$AUTHORITY.$USER_TABLE" // All users
        2 -> "vnd.android.cursor.item/vnd.$AUTHORITY.$USER_TABLE" // Single user
        else -> throw IllegalArgumentException("Unsupported URI: $uri")
    }

    override fun insert(
        uri: Uri,
        values: ContentValues?
    ): Uri? {
        val img = values?.getAsString(USER_COLUMN_IMAGE) ?: return null
        val name = values.getAsString(USER_COLUMN_NAME) ?: return null
        val email = values.getAsString(USER_COLUMN_EMAIL_ID) ?: return null

        val userEntity = UserEntity(image = img.toUri(), name = name, emailId = email)

        runBlocking {
            userDao.addUser(userEntity)
            context?.contentResolver?.notifyChange(uri, null)
        }

        return uri
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String?>?
    ): Int {
        if (uriMatcher.match(uri) != 2)
            throw IllegalArgumentException("Invalid uri for update: $uri")

        val id = uri.lastPathSegment?.toIntOrNull()
            ?: throw IllegalArgumentException("Invalid ID in uri: $uri")

        val image = values?.getAsString(USER_COLUMN_IMAGE)?.toUri() ?: return 0
        val name = values.getAsString(USER_COLUMN_NAME) ?: return 0
        val emailId = values.getAsString(USER_COLUMN_EMAIL_ID) ?: return 0

        val user = UserEntity(id, image, name, emailId)

        var rowUpdated = 0

        runBlocking {
            rowUpdated = userDao.updateUser(user)
            context?.contentResolver?.notifyChange(uri, null)
        }

        return rowUpdated
    }

    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<out String?>?
    ): Int {
        if (uriMatcher.match(uri) != 2)
            throw IllegalArgumentException("Invalid uri for delete: $uri")

        val id = uri.lastPathSegment?.toIntOrNull()
            ?: throw IllegalArgumentException("Invalid ID in uri: $uri")

        var rowDeleted = 0

        runBlocking {
            rowDeleted = userDao.deleteUser(id)
            context?.contentResolver?.notifyChange(uri, null)
        }

        return rowDeleted
    }
}