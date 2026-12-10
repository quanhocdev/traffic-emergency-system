package com.example.canhbao.ui.components.doitien

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.HorizontalDivider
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
import com.example.canhbao.ui.theme.TrafficBlueSoft
import com.example.canhbao.ui.theme.TrafficGreen
import com.example.canhbao.ui.theme.TrafficSurfaceMuted

@Composable
fun LichSuDoiTienItemRow(
    soDiemDoi: Int,
    ngayDoi: String,
    giaTri: Long,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(TrafficBlueSoft, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MonetizationOn,
                    contentDescription = null,
                    tint = TrafficBlue
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Đổi -$soDiemDoi điểm",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = ngayDoi.ifEmpty { "Giao dịch thành công" },
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            Text(
                text = "+${String.format("%,d", giaTri)}đ",
                fontWeight = FontWeight.Black,
                color = TrafficGreen
            )
        }
        HorizontalDivider(color = TrafficSurfaceMuted, thickness = 1.dp)
    }
}