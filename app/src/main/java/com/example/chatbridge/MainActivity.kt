package com.example.chatbridge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.chatbridge.ui.theme.ChatBridgeTheme
import com.presentation.navigation.AppNavigation
import com.presentation.viewModel.ThemeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val themeViewModel: ThemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ChatBridgeTheme(darkTheme = themeViewModel.isDarkMode.value) {
                AppNavigation(themeViewModel = themeViewModel)
            }
        }
    }
}
