package com.example.a210010_nuralya_drnazatulaini_project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.a210010_nuralya_drnazatulaini_project2.navigation.Screen
import com.example.a210010_nuralya_drnazatulaini_project2.screens.*
import com.example.a210010_nuralya_drnazatulaini_project2.viewmodel.PollViewModel
import com.example.a210010_nuralya_drnazatulaini_project2.ui.theme.PickrTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            PickrTheme {

                val navController = rememberNavController()
                val viewModel: PollViewModel = viewModel()

                NavHost(
                    navController = navController,
                    startDestination = Screen.Login.route
                ) {

                    // Screen 1: Login
                    composable(Screen.Login.route) {
                        LoginScreen(navController, viewModel)
                    }

                    // Register Screen
                    composable(Screen.Register.route) {
                        RegisterScreen(navController, viewModel)
                    }

                    // Screen 2–4: Dashboard (contains PollList, CreatePoll, Profile tabs)
                    composable(Screen.Dashboard.route) {
                        DashboardScreen(navController, viewModel)
                    }

                    // Screen 5: Poll Detail
                    composable(
                        route = Screen.PollDetail.route,
                        arguments = listOf(
                            navArgument("pollId") { type = NavType.IntType }
                        )
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getInt("pollId")
                        id?.let {
                            PollDetailScreen(it, viewModel, navController)
                        }
                    }

                    // Screen 6: Edit Profile
                    composable(Screen.EditProfile.route) {
                        EditProfileScreen(navController, viewModel)
                    }

                    // Screen 7: Live Data (Web API - REST Countries)
                    composable(Screen.LiveData.route) {
                        LiveDataScreen(navController, viewModel)
                    }

                    // Screen 8: Location (GPS Sensor)
                    composable(Screen.Location.route) {
                        LocationScreen(navController, viewModel)
                    }

                    // Screen 9: Community Cloud (Firebase Firestore)
                    composable(Screen.Community.route) {
                        CommunityScreen(navController)
                    }
                }
            }
        }
    }
}
