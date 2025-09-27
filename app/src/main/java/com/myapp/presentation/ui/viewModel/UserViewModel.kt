package com.myapp.presentation.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myapp.framework.database.entity.UserEntity
import com.myapp.framework.repository.UserRepository
import com.myapp.presentation.utils.Resources
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val userRepository: UserRepository
): ViewModel() {

    private val _userFlow = MutableStateFlow<Resources<String>?>(null)
    val userFlow: StateFlow<Resources<String>?> get() = _userFlow

    private var _userEntityFlow = MutableStateFlow<Resources<UserEntity>?>(null)
    val userEntityFlow: StateFlow<Resources<UserEntity>?> get() = _userEntityFlow

    private var _usersFlow = MutableStateFlow<Resources<List<UserEntity>>?>(null)
    val usersFlow: StateFlow<Resources<List<UserEntity>>?> get() = _usersFlow


    fun addUser(userEntity: UserEntity) = viewModelScope.launch(Dispatchers.IO) {
        _userFlow.value = Resources.Loading
        _userFlow.value = userRepository.addUser(userEntity)
    }

    fun updateUser(userEntity: UserEntity) = viewModelScope.launch(Dispatchers.IO) {
        _userFlow.value = Resources.Loading
        _userFlow.value = userRepository.updateUser(userEntity)
    }

    fun getUser(id: Int) = viewModelScope.launch(Dispatchers.IO) {
        _userEntityFlow.value = Resources.Loading
        _userEntityFlow.value = userRepository.getUser(id)
    }


    fun fetchUsers() = viewModelScope.launch(Dispatchers.IO) {
        _usersFlow.value = Resources.Loading
        _usersFlow.value = userRepository.getUsers()
    }

    fun deleteUser(id: Int) = viewModelScope.launch(Dispatchers.IO) {
        _userFlow.value = Resources.Loading
        _userFlow.value = userRepository.deleteUser(id)
    }

    fun clearFlow(){
        _userFlow.value = null
        _userEntityFlow.value = null
    }

}