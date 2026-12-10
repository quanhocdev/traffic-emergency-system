package com.example.canhbao.ui.components.sos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ImageNotSupported
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.canhbao.data.network.AppConfig
import com.example.canhbao.ui.theme.TrafficAudioOrange
import com.example.canhbao.ui.theme.TrafficCancelRed
import com.example.canhbao.ui.theme.TrafficLightRedBg
import com.example.canhbao.ui.theme.TrafficSurfaceCardMuted
import com.example.canhbao.ui.theme.TrafficTextMutedGray
import com.example.canhbao.ui.theme.TrafficTextSlateCharcoal

@Composable
fun SosIncidentCard(
    sosId: Long,
    createdAt: String?,
    hinhAnh: String?,
    ghiChu: String?,
    diaChi: String?,
    viDo: Double?,
    kinhDo: Double?,
    ghiAm: String?,
    isPlaying: Boolean,
    onPlayRecording: (String, Long) -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = TrafficCancelRed,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Chi Tiết Sự Cố SOS",
                    fontWeight = FontWeight.Bold,
                    color = TrafficTextSlateCharcoal,
                    fontSize = 15.sp
                )
            }

            HorizontalDivider(color = TrafficSurfaceCardMuted)

            Text(
                text = "Mã số yêu cầu: #$sosId",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TrafficTextSlateCharcoal
            )
            Text(
                text = "Thời gian tạo: ${createdAt ?: "Không rõ"}",
                fontSize = 14.sp,
                color = TrafficTextSlateCharcoal
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(TrafficLightRedBg)
            ) {
                if (hinhAnh.isNullOrEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ImageNotSupported,
                            contentDescription = null,
                            tint = TrafficTextMutedGray,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Không có hình ảnh hiện trường",
                            fontSize = 12.sp,
                            color = TrafficTextMutedGray
                        )
                    }
                } else {
                    AsyncImage(
                        model = "${AppConfig.HTTP_BASE_URL}$hinhAnh",
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Text(
                text = "Ghi chú: ${ghiChu ?: "Không có ghi chú thêm"}",
                fontSize = 14.sp,
                color = TrafficTextSlateCharcoal
            )
            Text(
                text = "Vị trí báo cáo: ${diaChi ?: "Không rõ vị trí"}",
                fontSize = 14.sp,
                color = TrafficTextSlateCharcoal
            )
            Text(
                text = "Tọa độ: (${viDo ?: 0.0}, ${kinhDo ?: 0.0})",
                fontSize = 13.sp,
                color = TrafficTextMutedGray
            )

            if (!ghiAm.isNullOrEmpty()) {
                Button(
                    onClick = { onPlayRecording("${AppConfig.HTTP_BASE_URL}$ghiAm", sosId) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPlaying) Color.Black else TrafficAudioOrange
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isPlaying) "Dừng phát âm thanh cứu hộ" else "Nghe ghi âm hiện trường"
                    )
                }
            }
        }
    }
}