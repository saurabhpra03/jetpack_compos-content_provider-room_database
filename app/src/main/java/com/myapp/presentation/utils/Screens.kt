package com.myapp.presentation.utils

sealed class Screens(val route: String) {
    data object UserList: Screens("users")
    data object ManageUser: Screens("manage_user/{id}")
}