package com.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.presentation.viewModel.ThemeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavHostController,
    themeViewModel: ThemeViewModel
) {
    // ✅ use shared state from ThemeViewModel instead of local remember
    val isDarkMode = themeViewModel.isDarkMode.value

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(if (isDarkMode) Color(0xFF121212) else Color(0xFFF5F0FF))
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {

            Text(
                text = "Appearance",
                fontSize = 18.sp,
                color = if (isDarkMode) Color.White else Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isDarkMode) "Dark mode" else "Light mode",
                    modifier = Modifier.weight(1f),
                    color = if (isDarkMode) Color.White else Color.Black
                )

                // ✅ this now actually toggles app-wide theme
                Switch(
                    checked = isDarkMode,
                    onCheckedChange = {
                        themeViewModel.toggleTheme()
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "This toggle controls the app theme (dark / light).",
                fontSize = 12.sp,
                color = if (isDarkMode) Color.LightGray else Color.DarkGray
            )
        }
    }
}
