package com.myapp.presentation.utils

sealed class Resources<out R> {
    data object Loading: Resources<Nothing>()
    data class Success<out R>(val data: R): Resources<R>()
    data class Failed(val message: String): Resources<Nothing>()
}