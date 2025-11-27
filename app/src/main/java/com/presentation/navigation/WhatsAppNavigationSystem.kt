package com.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.presentation.splashscreen.SplashScreen
import com.presentation.homeScreen.HomeScreen
import com.presentation.updateScreen.UpdatesScreen
import com.presentation.callScreen.CallsScreen
import com.presentation.contactScreen.ContactsScreen
import com.presentation.userRegistrationScreen.UserRegistrationScreen
import com.presentation.welcomeScreen.WelcomeScreen
import com.presentation.profile.UserProfileSetScreen
import com.presentation.viewModel.PhoneAuthViewModel
import com.presentation.settings.SettingsScreen
import com.presentation.viewModel.ThemeViewModel
import kotlinx.coroutines.delay

@Composable
fun AppNavigation(themeViewModel: ThemeViewModel) {
    val navController = rememberNavController()

    val firebaseUser = FirebaseAuth.getInstance().currentUser

    NavHost(
        navController = navController,
        startDestination = if (firebaseUser != null)
            Routes.HomeScreen.route
        else
            Routes.SplashScreen.route
    ) {

        composable(Routes.SettingsScreen.route) {
            SettingsScreen(
                navController = navController,
                themeViewModel = themeViewModel
            )
        }

        composable(Routes.HomeScreen.route) {
            HomeScreen(navController)
        }

        // 🚀 Splash – only used when user is NOT logged in
        composable(Routes.SplashScreen.route) {
            LaunchedEffect(Unit) {
                delay(1500)

                // After splash, go to Welcome (login flow)
                navController.navigate(Routes.WelcomeScreen.route) {
                    popUpTo(Routes.SplashScreen.route) { inclusive = true }
                }
            }
            SplashScreen()
        }

        composable(Routes.WelcomeScreen.route) {
            WelcomeScreen(navController)
        }

        composable(Routes.UserRegistrationScreen.route) {
            UserRegistrationScreen(navController)
        }

        composable(Routes.HomeScreen.route) {
            HomeScreen(navController)
        }

        composable(Routes.UpdatesScreen.route) {
            UpdatesScreen(navController)
        }

        composable(Routes.CallsScreen.route) {
            CallsScreen(navController)
        }

        composable(Routes.ContactsScreen.route) {
            ContactsScreen(navController = navController)
        }

        composable(Routes.UserProfileSetScreen.route) {
            val vm: PhoneAuthViewModel = hiltViewModel()
            UserProfileSetScreen(
                phoneAuthViewModel = vm,
                navHostController = navController
            )
        }

        composable(Routes.SettingsScreen.route) {
            SettingsScreen(
                navController = navController,
                themeViewModel = themeViewModel
            )
        }
    }
}
