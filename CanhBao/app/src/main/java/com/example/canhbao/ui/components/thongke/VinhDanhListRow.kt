package com.example.canhbao.ui.components.thongke

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canhbao.data.model.tien.vinhdanh.VinhDanhDTO
import com.example.canhbao.ui.theme.TrafficGreen
import com.example.canhbao.ui.theme.TrafficHonorAmountGreen
import com.example.canhbao.ui.theme.TrafficSosResponseBg
import com.example.canhbao.ui.theme.TrafficSurfaceMuted

@Composable
fun VinhDanhListRow(
    item: VinhDanhDTO,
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
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(TrafficSosResponseBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.tenHienThi.take(1).uppercase(),
                    fontWeight = FontWeight.Bold,
                    color = TrafficGreen
                )
            }

            Spacer(Modifier.width(16.dp))

            Text(
                text = item.tenHienThi,
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Text(
                text = "${String.format("%,d", item.tongDongGop)}đ",
                color = TrafficHonorAmountGreen,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp
            )
        }
        HorizontalDivider(color = TrafficSurfaceMuted, thickness = 1.dp)
    }
}