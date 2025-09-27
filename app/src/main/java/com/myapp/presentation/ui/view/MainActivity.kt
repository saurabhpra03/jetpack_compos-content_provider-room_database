package com.myapp.presentation.ui.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.myapp.presentation.theme.JetpackComposeRoomDBContentProviderTheme
import com.myapp.presentation.theme.White
import com.myapp.presentation.utils.Screens
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            val windowWidthSizeClass = currentWindowAdaptiveInfo().windowSizeClass.windowWidthSizeClass
            val navController = rememberNavController()

            JetpackComposeRoomDBContentProviderTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(White),) {

                    NavHost(
                        navController = navController,
                        startDestination = Screens.UserList.route
                    ){
                        composable(Screens.UserList.route) {
                            UserListScreen(windowWidthSizeClass){ id ->
                                navController.navigate(Screens.ManageUser.route
                                    .replace("{id}","$id")){
                                    popUpTo(Screens.UserList.route){
                                        inclusive = false
                                    }
                                }
                            }
                        }

                        composable(Screens.ManageUser.route){
                            val id = it.arguments?.getString("id") ?: "0"

                            ManageUserScreen(id.toInt()){
                                navController.popBackStack()
                            }
                        }
                    }
                }
            }
        }
    }
}