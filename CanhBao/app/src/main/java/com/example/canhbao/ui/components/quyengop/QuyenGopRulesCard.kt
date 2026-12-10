package com.example.canhbao.ui.components.quyengop

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canhbao.ui.theme.TrafficRed

@Composable
fun QuyenGopRulesCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = TrafficRed
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Quy tắc đóng góp",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "• Tỷ lệ quy đổi: 10 điểm = 1.000đ đóng góp quỹ cộng đồng.",
                fontSize = 13.sp,
                color = Color.DarkGray
            )
            Text(
                text = "• Tên cá nhân và giá trị đóng góp sẽ được vinh danh công khai.",
                fontSize = 13.sp,
                color = Color.DarkGray
            )
            Text(
                text = "• Mức đóng góp tối thiểu cho một giao dịch là 10 điểm.",
                fontSize = 13.sp,
                color = Color.DarkGray
            )
        }
    }
}