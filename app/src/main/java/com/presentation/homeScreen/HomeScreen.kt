package com.presentation.homeScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.chatbridge.R
import com.google.firebase.auth.FirebaseAuth
import com.presentation.navigation.Routes

data class ChatItem(
    val name: String,
    val message: String,
    val time: String,
    val image: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController) {

    val chats = listOf(
        ChatItem("Rohit Sharma", "Hi", "10:00 am", R.drawable.profile1),
        ChatItem("Ananya Singh", "Hello", "10:00 am", R.drawable.profile2),
        ChatItem("Priya Mehta", "See you soon", "10:00 am", R.drawable.profile3),
        ChatItem("Abdul Khan", "Nice", "10:00 am", R.drawable.profile4),
        ChatItem("Aman Gupta", "Hello", "10:00 am", R.drawable.profile5)
    )

    // 🔽 state for 3-dot dropdown menu
    var isMenuExpanded by remember { mutableStateOf(false) }

    // ⭐ state for profile picture preview
    var selectedChatForPreview by remember { mutableStateOf<ChatItem?>(null) }

    // 🔍 search states
    var isSearchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    // 🔎 filter chats based on search
    val filteredChats = if (searchQuery.isBlank()) {
        chats
    } else {
        chats.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                    it.message.contains(searchQuery, ignoreCase = true)
        }
    }

    // 👆 swipe state for horizontal drag
    var dragOffsetX by remember { mutableStateOf(0f) }
    val swipeThreshold = 150f  // how much to drag to trigger navigation

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (isSearchActive) {
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search chats...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text(
                            text = "ChatBridge",
                            color = Color(0xFF7B4DFF),
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    // 👤 USER ICON – LEFT OF SEARCH
                    IconButton(
                        onClick = {
                            // Navigate to profile setup screen
                            navController.navigate(Routes.UserProfileSetScreen.route)
                        }
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.userprofile),
                            contentDescription = "My Profile",
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                        )
                    }

                    // 🔍 Search / Close
                    IconButton(
                        onClick = {
                            if (isSearchActive) {
                                isSearchActive = false
                                searchQuery = ""
                            } else {
                                isSearchActive = true
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (isSearchActive) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = "Search"
                        )
                    }

                    // ⋮ 3-dot menu
                    IconButton(onClick = { isMenuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More")
                    }

                    // ✅ WhatsApp-style dropdown menu
                    DropdownMenu(
                        expanded = isMenuExpanded,
                        onDismissRequest = { isMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("New group") },
                            onClick = {
                                isMenuExpanded = false
                                // TODO: handle New group
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("New broadcast") },
                            onClick = {
                                isMenuExpanded = false
                                // TODO: handle New broadcast
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Linked devices") },
                            onClick = {
                                isMenuExpanded = false
                                // TODO
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Settings") },
                            onClick = {
                                isMenuExpanded = false
                                navController.navigate(Routes.SettingsScreen.route)   // ✅ GO TO SETTINGS
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Logout") },
                            onClick = {
                                isMenuExpanded = false
                                FirebaseAuth.getInstance().signOut()
                                navController.navigate(Routes.WelcomeScreen.route) {
                                    popUpTo(Routes.HomeScreen.route) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            )
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    // ✅ Open Contacts screen
                    navController.navigate(Routes.ContactsScreen.route)
                },
                containerColor = Color(0xFF7B4DFF)
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "New Chat",
                    tint = Color.White
                )
            }
        },

        bottomBar = {
            NavigationBar {

                NavigationBarItem(
                    selected = true,
                    onClick = {
                        navController.navigate(Routes.HomeScreen.route) {
                            popUpTo(Routes.HomeScreen.route)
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

        // 👉 Wrap content in pointerInput to detect swipe
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount ->
                            dragOffsetX += dragAmount
                        },
                        onDragEnd = {
                            if (dragOffsetX < -swipeThreshold) {
                                // Swipe LEFT → Updates screen
                                navController.navigate(Routes.UpdatesScreen.route)
                            }
                            // reset for next gesture
                            dragOffsetX = 0f
                        },
                        onDragCancel = {
                            dragOffsetX = 0f
                        }
                    )
                }
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF5F0FF))
                    .padding(paddingValues)
            ) {
                items(filteredChats) { chat ->
                    ChatRow(
                        chat = chat,
                        onAvatarClick = { clickedChat ->
                            selectedChatForPreview = clickedChat
                        }
                    )
                }
            }

            // ⭐ Full-screen style preview dialog for profile picture
            val chatToShow = selectedChatForPreview
            if (chatToShow != null) {
                AlertDialog(
                    onDismissRequest = { selectedChatForPreview = null },
                    confirmButton = { /* no buttons, tap outside to dismiss */ },
                    title = {
                        Text(
                            text = chatToShow.name,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp
                        )
                    },
                    text = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = chatToShow.image),
                                contentDescription = "Profile picture of ${chatToShow.name}",
                                modifier = Modifier
                                    .size(220.dp)
                                    .clip(RoundedCornerShape(110.dp))
                            )
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    containerColor = Color.White
                )
            }
        }
    }
}

@Composable
fun ChatRow(
    chat: ChatItem,
    onAvatarClick: (ChatItem) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* TODO: open chat screen */ }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // 👇 avatar is clickable to open preview
        Image(
            painter = painterResource(id = chat.image),
            contentDescription = null,
            modifier = Modifier
                .size(55.dp)
                .clip(CircleShape)
                .clickable {
                    onAvatarClick(chat)
                }
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(chat.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(chat.message, color = Color.Gray, fontSize = 14.sp)
        }

        Text(chat.time, color = Color.Gray, fontSize = 12.sp)
    }
}

@Preview(showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    val navController = rememberNavController()
    HomeScreen(navController = navController)
}
