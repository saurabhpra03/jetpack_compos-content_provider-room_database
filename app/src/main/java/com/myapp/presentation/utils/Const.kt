package com.myapp.presentation.utils

import android.content.Context
import android.widget.Toast

object Const {

    fun Context.toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()

}