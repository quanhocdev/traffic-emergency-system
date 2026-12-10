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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.example.canhbao.ui.theme.TrafficInfoBlue
import com.example.canhbao.ui.theme.TrafficNeutralBadgeBg
import com.example.canhbao.ui.theme.TrafficStarGold
import com.example.canhbao.ui.theme.TrafficSurfaceCardMuted
import com.example.canhbao.ui.theme.TrafficTextMutedGray
import com.example.canhbao.ui.theme.TrafficTextSlateCharcoal

@Composable
fun ReporterInfoCard(
    userName: String?,
    userEmail: String?,
    isVip: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = TrafficInfoBlue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Thông Tin Người Báo Cáo",
                    fontWeight = FontWeight.Bold,
                    color = TrafficTextSlateCharcoal,
                    fontSize = 15.sp
                )
            }

            HorizontalDivider(color = TrafficSurfaceCardMuted)

            Text(
                text = "Họ và tên: ${userName ?: "Không rõ"}",
                fontSize = 14.sp,
                color = TrafficTextSlateCharcoal
            )
            Text(
                text = "Email liên hệ: ${userEmail ?: "Chưa cập nhật"}",
                fontSize = 14.sp,
                color = TrafficTextSlateCharcoal
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Hạng tài khoản: ",
                    fontSize = 14.sp,
                    color = TrafficTextSlateCharcoal
                )
                if (isVip) {
                    Box(
                        modifier = Modifier
                            .background(TrafficStarGold, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "VIP",
                            color = Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .background(TrafficNeutralBadgeBg, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "THƯỜNG",
                            color = TrafficTextMutedGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}