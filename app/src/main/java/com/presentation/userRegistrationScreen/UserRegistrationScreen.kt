package com.presentation.userRegistrationScreen

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.presentation.navigation.Routes
import com.presentation.viewModel.AuthState
import com.presentation.viewModel.PhoneAuthViewModel

@Composable
fun UserRegistrationScreen(
    navController: NavController,
    phoneAuthViewModel: PhoneAuthViewModel = hiltViewModel()
) {
    val authState = phoneAuthViewModel.authState.collectAsState()
    val context = LocalContext.current
    val activity = context as? Activity

    val selectedCountry = remember { mutableStateOf("India") }
    val countryCode = remember { mutableStateOf("+91") }
    val phoneNumber = remember { mutableStateOf("") }
    val otp = remember { mutableStateOf("") }

    // 🔽 dropdown open/close state
    val countryMenuExpanded = remember { mutableStateOf(false) }

    // simple country list (you can add more)
    val countries = listOf(
        "India" to "+91",
        "United States" to "+1",
        "United Kingdom" to "+44"
    )

    // ✅ HANDLE NAVIGATION STATES SAFELY
    when (val state = authState.value) {
        is AuthState.Success -> {
            LaunchedEffect(state.user.userId) {
                phoneAuthViewModel.resetAuthState()
                navController.navigate(Routes.UserProfileSetScreen.route) {
                    popUpTo(Routes.UserRegistrationScreen.route) { inclusive = true }
                }
            }
        }
        else -> Unit
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F0FF))
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Enter your phone number",
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF7B4DFF)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "ChatBridge will need to verify your phone number.",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(32.dp))

        // 🔹 COUNTRY ROW + DROPDOWN
        Column(modifier = Modifier.fillMaxWidth()) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { countryMenuExpanded.value = true },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = selectedCountry.value, fontSize = 16.sp)
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Select country"
                )
            }

            DropdownMenu(
                expanded = countryMenuExpanded.value,
                onDismissRequest = { countryMenuExpanded.value = false }
            ) {
                countries.forEach { (name, code) ->
                    DropdownMenuItem(
                        text = { Text(name) },
                        onClick = {
                            selectedCountry.value = name
                            countryCode.value = code
                            countryMenuExpanded.value = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Phone number row: +CC | phone
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = countryCode.value,
                fontSize = 18.sp,
                modifier = Modifier.width(60.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            OutlinedTextField(
                value = phoneNumber.value,
                onValueChange = { phoneNumber.value = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("phone number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text("Carrier charges may apply", fontSize = 12.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(24.dp))

        // ✅ STATUS TEXT
        when (val state = authState.value) {
            AuthState.Loading -> {
                Text("Processing...", color = Color.Gray)
            }
            is AuthState.Error -> {
                Text(state.message, color = Color.Red)
            }
            is AuthState.CodeSent -> {
                Text(
                    "OTP sent to ${countryCode.value}${phoneNumber.value}",
                    color = Color(0xFF2E7D32)
                )
            }
            else -> Unit
        }

        // ✅ OTP UI ONLY AFTER CODE SENT
        if (authState.value is AuthState.CodeSent) {

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = otp.value,
                onValueChange = { otp.value = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Enter OTP") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (otp.value.isNotBlank()) {
                        phoneAuthViewModel.verifyCode(
                            otp = otp.value.trim(),
                            context = context
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B4DFF))
            ) {
                Text("Verify OTP", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ✅ SEND OTP BUTTON
        Button(
            onClick = {
                if (activity != null && phoneNumber.value.isNotBlank()) {
                    val fullNumber = countryCode.value + phoneNumber.value.trim()
                    phoneAuthViewModel.sendVerificationCode(fullNumber, activity)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            enabled = authState.value !is AuthState.Loading &&
                    authState.value !is AuthState.CodeSent,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B4DFF))
        ) {
            Text(
                text = if (authState.value is AuthState.CodeSent) "OTP Sent" else "Next",
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
