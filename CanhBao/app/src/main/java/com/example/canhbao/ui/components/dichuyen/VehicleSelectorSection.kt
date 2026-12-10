package com.example.canhbao.ui.components.dichuyen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canhbao.ui.theme.TrafficBlue

@Composable
fun VehicleSelectorSection(
    selectedVehicle: String,
    onSelectVehicle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Phương tiện di chuyển",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            VehicleItem(
                name = "Xe máy",
                icon = Icons.Default.DirectionsBike,
                isSelected = selectedVehicle == "Xe máy",
                activeColor = TrafficBlue,
                onClick = { onSelectVehicle("Xe máy") }
            )
            VehicleItem(
                name = "Ô tô",
                icon = Icons.Default.DirectionsCar,
                isSelected = selectedVehicle == "Ô tô",
                activeColor = TrafficBlue,
                onClick = { onSelectVehicle("Ô tô") }
            )
            VehicleItem(
                name = "Đi bộ",
                icon = Icons.Default.DirectionsWalk,
                isSelected = selectedVehicle == "Đi bộ",
                activeColor = TrafficBlue,
                onClick = { onSelectVehicle("Đi bộ") }
            )
        }
    }
}

@Composable
private fun VehicleItem(
    name: String,
    icon: ImageVector,
    isSelected: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(100.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) activeColor.copy(alpha = 0.1f) else Color.Transparent)
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isSelected) activeColor else Color.Gray,
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = name,
            color = if (isSelected) activeColor else Color.Gray,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 14.sp
        )
    }
}