package com.example.canhbao.ui.components.doitien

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
import com.example.canhbao.ui.theme.TrafficBlue

@Composable
fun DoiTienRulesCard(modifier: Modifier = Modifier) {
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
                    tint = TrafficBlue
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Quy tắc đổi tiền",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "• Tỷ lệ quy đổi tiêu chuẩn: 100 điểm = 10.000đ.",
                fontSize = 13.sp,
                color = Color.DarkGray
            )
            Text(
                text = "• Mức đổi tối thiểu cho một giao dịch là 100 điểm.",
                fontSize = 13.sp,
                color = Color.DarkGray
            )
            Text(
                text = "• Tiền sẽ được cộng trực tiếp vào ví tài khoản của bạn ngay lập tức.",
                fontSize = 13.sp,
                color = Color.DarkGray
            )
        }
    }
}