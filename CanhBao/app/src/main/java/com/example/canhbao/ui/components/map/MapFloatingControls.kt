package com.example.canhbao.ui.components.map

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BlurCircular
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.canhbao.ui.theme.TrafficActiveGreen
import com.example.canhbao.ui.theme.TrafficGoogleBlue

@Composable
fun MapFloatingControls(
    showRangeCircle: Boolean,
    onToggleRangeCircle: () -> Unit,
    isSoundOn: Boolean,
    onToggleSound: () -> Unit,
    onDirectionsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(bottom = 24.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SmallFloatingActionButton(
            onClick = onToggleRangeCircle,
            containerColor = if (showRangeCircle) TrafficGoogleBlue else Color.White,
            contentColor = if (showRangeCircle) Color.White else Color.Gray,
            shape = CircleShape
        ) {
            Icon(Icons.Default.BlurCircular, contentDescription = "Vòng 100m")
        }

        SmallFloatingActionButton(
            onClick = onToggleSound,
            containerColor = if (isSoundOn) TrafficActiveGreen else Color.White,
            contentColor = if (isSoundOn) Color.White else Color.Gray,
            shape = CircleShape
        ) {
            Icon(
                imageVector = if (isSoundOn) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                contentDescription = "Giọng nói"
            )
        }

        FloatingActionButton(
            onClick = onDirectionsClick,
            containerColor = TrafficGoogleBlue,
            contentColor = Color.White,
            shape = CircleShape
        ) {
            Icon(Icons.Default.Directions, contentDescription = "Chỉ đường")
        }
    }
}