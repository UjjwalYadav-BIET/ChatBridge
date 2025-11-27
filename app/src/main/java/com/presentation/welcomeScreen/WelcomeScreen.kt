package com.presentation.welcomeScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.chatbridge.R

@Composable
fun WelcomeScreen(navHostController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F0FF))
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Image(
            painter = painterResource(id = R.drawable.whatsapp),
            contentDescription = "Logo",
            modifier = Modifier.size(250.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Welcome to ChatBridge",
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row {
                Text("Read our ", color = Color.Gray)
                Text("Privacy Policy", color = Color(0xFF1E88E5))
            }

            Text(
                text = "Tap 'Agree and Continue' to accept the",
                color = Color.Gray
            )

            Row {
                Text("Terms of Service", color = Color(0xFF1E88E5))
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // ✅ AGREE & CONTINUE BUTTON
        Button(
            onClick = {
                // go to registration screen
                navHostController.navigate("register") {
                    popUpTo("welcome") { inclusive = true }
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF7B4DFF)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(
                text = "AGREE AND CONTINUE",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
