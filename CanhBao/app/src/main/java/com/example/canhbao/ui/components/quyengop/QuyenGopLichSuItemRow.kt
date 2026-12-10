package com.example.canhbao.ui.components.quyengop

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
import androidx.compose.material.icons.filled.Favorite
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
import com.example.canhbao.ui.theme.TrafficDonateIconBg
import com.example.canhbao.ui.theme.TrafficGreen
import com.example.canhbao.ui.theme.TrafficRed
import com.example.canhbao.ui.theme.TrafficSurfaceMuted

@Composable
fun QuyenGopLichSuItemRow(
    soDiemQuyenGop: Int,
    noiDung: String,
    ngayQuyenGop: String,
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
                    .background(TrafficDonateIconBg, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = TrafficRed
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Đóng góp -$soDiemQuyenGop điểm",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                if (noiDung.isNotEmpty()) {
                    Text(
                        text = "\"$noiDung\"",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                } else {
                    Text(
                        text = ngayQuyenGop.ifEmpty { "Giao dịch thành công" },
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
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