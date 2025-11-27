package com.presentation.callScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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

data class FavoriteContact(
    val name: String,
    val image: Int
)

data class CallLogItem(
    val name: String,
    val subtitle: String,
    val image: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallsScreen(navController: NavHostController) {

    val favorites = listOf(
        FavoriteContact("Rohit", R.drawable.profile1),
        FavoriteContact("Ananya", R.drawable.profile2),
        FavoriteContact("Raj", R.drawable.profile3),
        FavoriteContact("Priya", R.drawable.profile4),
        FavoriteContact("Aman", R.drawable.profile5)
    )

    val recentCalls = listOf(
        CallLogItem("Rohit Sharma", "Yesterday, 8:30 PM", R.drawable.profile1),
        CallLogItem("Ananya Singh", "Today, 10:15 AM", R.drawable.profile2),
        CallLogItem("Raj Verma", "Today, 2:00 PM", R.drawable.profile3),
        CallLogItem("Priya Mehta", "Nov, 8:30 PM", R.drawable.profile4),
        CallLogItem("Aman Gupta", "Oct, 10:15 AM", R.drawable.profile5)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Calls",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                actions = {
                    IconButton(onClick = { /* search */ }) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                    IconButton(onClick = { /* menu */ }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* start new call */ },
                containerColor = Color(0xFF7B4DFF)
            ) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = "New Call",
                    tint = Color.White
                )
            }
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
                    selected = false,
                    onClick = {
                        navController.navigate(Routes.UpdatesScreen.route)
                    },
                    icon = { Icon(Icons.Default.Search, contentDescription = null) },
                    label = { Text("Updates") }
                )
                NavigationBarItem(
                    selected = true,
                    onClick = { /* already here */ },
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
                // 👇 Swipe RIGHT → Updates
                .pointerInput(Unit) {
                    var dragX = 0f
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount ->
                            dragX += dragAmount
                        },
                        onDragEnd = {
                            if (dragX > 120f) { // swipe RIGHT
                                navController.navigate(Routes.UpdatesScreen.route) {
                                    launchSingleTop = true
                                }
                            }
                            dragX = 0f
                        }
                    )
                }
        ) {

            // Favorites header + row
            item {
                Text(
                    text = "Favorites",
                    modifier = Modifier
                        .padding(start = 16.dp, top = 16.dp, bottom = 8.dp),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, bottom = 16.dp)
                ) {
                    items(favorites) { fav ->
                        FavoriteItemView(favorite = fav)
                    }
                }
            }

            // Start a new call button
            item {
                Button(
                    onClick = { /* start call */ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF7B4DFF),
                        contentColor = Color.White
                    )
                ) {
                    Text(text = "Start a new call")
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Recent Calls",
                    modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }

            // Recent calls list
            items(recentCalls) { call ->
                CallLogRow(call)
            }
        }
    }
}

@Composable
fun FavoriteItemView(favorite: FavoriteContact) {
    Column(
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .clickable { /* open contact */ },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = favorite.image),
            contentDescription = null,
            modifier = Modifier.size(60.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = favorite.name,
            fontSize = 12.sp
        )
    }
}

@Composable
fun CallLogRow(call: CallLogItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* open call details */ }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Image(
            painter = painterResource(id = call.image),
            contentDescription = null,
            modifier = Modifier.size(50.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = call.name,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
            Text(
                text = call.subtitle,
                color = Color.Gray,
                fontSize = 13.sp
            )
        }

        Icon(
            imageVector = Icons.Default.Call,
            contentDescription = "Call",
            tint = Color(0xFF7B4DFF)
        )
    }
}

@Preview(showSystemUi = true)
@Composable
fun CallsScreenPreview() {
    val navController = rememberNavController()
    CallsScreen(navController = navController)
}
