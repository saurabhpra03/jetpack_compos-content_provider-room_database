package com.myapp.framework.database.entity

import android.net.Uri
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user",
    indices = [Index(
        value = ["emailId"],
        unique = true
    )]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val image: Uri,
    val name: String,
    val emailId: String
)