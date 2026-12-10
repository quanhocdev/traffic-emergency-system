package com.example.canhbao.ui.components.map

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.canhbao.ui.theme.TrafficRed

@Composable
fun MapBottomBar(
    isLoggedIn: Boolean,
    onMapClick: () -> Unit = {},
    onReportClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        containerColor = Color.White,
        modifier = modifier
    ) {
        NavigationBarItem(
            selected = true,
            onClick = onMapClick,
            icon = { Icon(Icons.Default.Map, contentDescription = null) },
            label = { Text("Bản đồ") }
        )
        NavigationBarItem(
            selected = false,
            onClick = onReportClick,
            icon = {
                Icon(
                    imageVector = Icons.Default.AddAlert,
                    contentDescription = null,
                    tint = if (isLoggedIn) TrafficRed else Color.Gray
                )
            },
            label = { Text("Báo cáo") }
        )
        NavigationBarItem(
            selected = false,
            onClick = onProfileClick,
            icon = { Icon(Icons.Default.Person, contentDescription = null) },
            label = { Text("Cá nhân") }
        )
    }
}