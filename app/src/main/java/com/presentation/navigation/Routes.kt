package com.presentation.navigation
sealed class Routes(val route: String) {

    data object SplashScreen : Routes("splash")
    data object WelcomeScreen : Routes("welcome")
    data object UserRegistrationScreen : Routes("register")
    data object HomeScreen : Routes("home")
    data object UpdatesScreen : Routes("updates")
    data object CallsScreen : Routes("calls")
    data object ContactsScreen : Routes("contacts")
    data object UserProfileSetScreen : Routes("user_profile_set")

    // ✅ NEW
    data object SettingsScreen : Routes("settings")
}
