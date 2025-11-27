package com.presentation.contactScreen   // 👈 NOTE the 's' here

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.presentation.navigation.Routes   // ✅ This will now resolve

data class ContactItem(
    val name: String,
    val phone: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(navController: NavHostController) {

    val contacts = listOf(
        ContactItem("Rohit Sharma", "+91 99999 00001"),
        ContactItem("Ananya Singh", "+91 99999 00002"),
        ContactItem("Priya Mehta", "+91 99999 00003"),
        ContactItem("Abdul Khan", "+91 99999 00004"),
        ContactItem("Aman Gupta", "+91 99999 00005"),
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Select contact",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                actions = {
                    IconButton(onClick = { /* search contacts */ }) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                    IconButton(onClick = { /* menu */ }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = {
                        // ✅ go back to Chats
                        navController.navigate(Routes.HomeScreen.route) {
                            popUpTo(Routes.HomeScreen.route) { inclusive = false }
                        }
                    },
                    icon = { Icon(Icons.Default.Message, contentDescription = null) },
                    label = { Text("Chats") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = {
                        navController.navigate(Routes.UpdatesScreen.route)
                    },
                    icon = { Icon(Icons.Default.Search, contentDescription = null) },
                    label = { Text("Updates") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = {
                        navController.navigate(Routes.CallsScreen.route)
                    },
                    icon = { Icon(Icons.Default.Call, contentDescription = null) },
                    label = { Text("Calls") }
                )
            }
        }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F0FF))
                .padding(paddingValues)
        ) {
            items(contacts) { contact ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            // TODO later: navController.navigate("chat/${contact.phone}")
                            navController.popBackStack() // for now just go back to previous screen
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Simple circle avatar with initials
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFF7B4DFF), shape = MaterialTheme.shapes.small),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = contact.name.first().toString(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(contact.name, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text(contact.phone, color = Color.Gray, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
