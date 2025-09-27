package com.myapp.framework.database

import android.net.Uri
import androidx.core.net.toUri
import androidx.room.TypeConverter

class Converters {

    @TypeConverter
    fun fromUriToString(uri: Uri): String = uri.toString()

    @TypeConverter
    fun toStringToUri(uriString: String): Uri = uriString.toUri()

}