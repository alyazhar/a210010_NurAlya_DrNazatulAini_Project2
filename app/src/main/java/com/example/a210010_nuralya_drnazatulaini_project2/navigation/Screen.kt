package com.example.a210010_nuralya_drnazatulaini_project2.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Dashboard : Screen("dashboard")
    object CreatePoll : Screen("create_poll")
    object EditProfile : Screen("edit_profile")
    object LiveData : Screen("live_data")       // Screen 7: Web API
    object Location : Screen("location")        // Screen 8: GPS Sensor
    object Community : Screen("community")      // Screen 9: Firebase Cloud

    object PollDetail : Screen("poll_detail/{pollId}") {
        fun createRoute(id: Int) = "poll_detail/$id"
    }
}
