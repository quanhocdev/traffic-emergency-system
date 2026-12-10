package com.example.canhbao.ui.components.baocao

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canhbao.data.model.info.truso.TruSoMapDto
import com.example.canhbao.ui.theme.TrafficCancelRed
import com.example.canhbao.ui.theme.TrafficLightGreenBg
import com.example.canhbao.ui.theme.TrafficLightRedBg
import com.example.canhbao.ui.theme.TrafficSuccessGreen
import com.example.canhbao.ui.theme.TrafficSurfaceCardMuted
import com.example.canhbao.ui.theme.TrafficTextMutedGray
import com.example.canhbao.ui.theme.TrafficTextSlateCharcoal

@Composable
fun HandlingStationCard(
    trangThaiXuLy: String?,
    truSo: TruSoMapDto?,
    modifier: Modifier = Modifier
) {
    val isHandled = trangThaiXuLy == "DA_XU_LY"

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.HomeWork,
                    contentDescription = null,
                    tint = TrafficSuccessGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Đơn Vị Xử Lý & Trạng Thái",
                    fontWeight = FontWeight.Bold,
                    color = TrafficTextSlateCharcoal,
                    fontSize = 15.sp
                )
            }

            HorizontalDivider(color = TrafficSurfaceCardMuted)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Trạng thái xử lý:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Box(
                    modifier = Modifier
                        .background(
                            color = if (isHandled) TrafficLightGreenBg else TrafficLightRedBg,
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = trangThaiXuLy ?: "CHO_XU_LY",
                        color = if (isHandled) TrafficSuccessGreen else TrafficCancelRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (truSo != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TrafficSurfaceCardMuted, RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Tên trụ sở: ${truSo.tenTruSo}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TrafficTextSlateCharcoal
                        )
                        Text(
                            text = "Mã trụ sở: #${truSo.id}",
                            fontSize = 13.sp,
                            color = TrafficTextMutedGray
                        )
                        Text(
                            text = "Địa chỉ: ${truSo.diaChi ?: "Không rõ địa chỉ"}",
                            fontSize = 13.sp,
                            color = TrafficTextSlateCharcoal
                        )
                        Text(
                            text = "Tọa độ đơn vị: ${truSo.viDo}, ${truSo.kinhDo}",
                            fontSize = 12.sp,
                            color = TrafficTextMutedGray
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TrafficSurfaceCardMuted, RoundedCornerShape(8.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Đang tìm kiếm đơn vị tiếp nhận quản lý...",
                        fontSize = 13.sp,
                        color = TrafficTextMutedGray
                    )
                }
            }
        }
    }
}