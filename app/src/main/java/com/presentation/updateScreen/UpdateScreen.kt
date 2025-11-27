package com.presentation.updateScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.presentation.navigation.Routes

data class StatusItem(
    val name: String,
    val subtitle: String,
    val image: Int
)

data class ChannelItem(
    val title: String,
    val description: String,
    val image: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatesScreen(navController: NavHostController) {

    val myStatus = StatusItem(
        name = "My Status",
        subtitle = "Tap to add status update",
        image = R.drawable.profile1
    )

    val otherStatuses = listOf(
        StatusItem("Karan Verma", "Just now", R.drawable.profile2),
        StatusItem("Aayushi Jain", "10 minutes ago", R.drawable.profile3),
        StatusItem("Ravi Kumar", "1 hour ago", R.drawable.profile4)
    )

    val channels = listOf(
        ChannelItem("Neat Roots", "Latest news in tech.", R.drawable.profile5),
        ChannelItem("Food Lovers", "Discover new recipes.", R.drawable.profile3)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Updates",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                actions = {
                    IconButton(onClick = { /* Camera */ }) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = "Camera"
                        )
                    }

                    IconButton(onClick = { /* Search */ }) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search"
                        )
                    }

                    IconButton(onClick = { /* Menu */ }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu"
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = false,
                    onClick = {
                        navController.navigate(Routes.HomeScreen.route) {
                            popUpTo(Routes.HomeScreen.route)
                        }
                    },
                    icon = { Icon(Icons.Default.Message, contentDescription = null) },
                    label = { Text("Chats") }
                )
                NavigationBarItem(
                    selected = true,
                    onClick = { /* already here */ },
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
                // 👇 Swipe: RIGHT → Chats, LEFT → Calls
                .pointerInput(Unit) {
                    var dragX = 0f
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount ->
                            dragX += dragAmount
                        },
                        onDragEnd = {
                            when {
                                dragX > 120f -> { // swipe RIGHT
                                    navController.navigate(Routes.HomeScreen.route) {
                                        launchSingleTop = true
                                    }
                                }
                                dragX < -120f -> { // swipe LEFT
                                    navController.navigate(Routes.CallsScreen.route) {
                                        launchSingleTop = true
                                    }
                                }
                            }
                            dragX = 0f
                        }
                    )
                }
        ) {

            // STATUS SECTION
            item {
                Text(
                    text = "Status",
                    modifier = Modifier
                        .padding(start = 16.dp, top = 16.dp, bottom = 8.dp),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }

            // My Status
            item {
                StatusRow(
                    status = myStatus,
                    isMyStatus = true
                )
            }

            // Other statuses
            items(otherStatuses) { status ->
                StatusRow(status = status)
            }

            // CHANNELS SECTION
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Channels",
                    modifier = Modifier.padding(start = 16.dp, top = 8.dp),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
                Text(
                    text = "Stay updated on topics that matter to you. Find channels to follow below.",
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }

            items(channels) { channel ->
                ChannelRow(channel)
            }
        }
    }
}

@Composable
fun StatusRow(status: StatusItem, isMyStatus: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* open status */ }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Image(
            painter = painterResource(id = status.image),
            contentDescription = null,
            modifier = Modifier.size(55.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = status.name,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
            Text(
                text = status.subtitle,
                color = Color.Gray,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun ChannelRow(channel: ChannelItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Image(
            painter = painterResource(id = channel.image),
            contentDescription = null,
            modifier = Modifier.size(48.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = channel.title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
            Text(
                text = channel.description,
                color = Color.Gray,
                fontSize = 13.sp
            )
        }

        Button(
            onClick = { /* Follow channel */ },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF7B4DFF),
                contentColor = Color.White
            ),
            modifier = Modifier.height(36.dp)
        ) {
            Text(text = "Follow")
        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun UpdatesScreenPreview() {
    val navController = rememberNavController()
    UpdatesScreen(navController = navController)
}
