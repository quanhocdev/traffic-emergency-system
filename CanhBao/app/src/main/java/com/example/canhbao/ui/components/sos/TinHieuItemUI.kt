package com.example.canhbao.ui.components.sos

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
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
import com.example.canhbao.data.model.sos.tinhieu.TheoDoiSOSItemResponseDTO
import com.example.canhbao.data.network.AppConfig
import com.example.canhbao.ui.theme.TrafficBorderRed
import com.example.canhbao.ui.theme.TrafficCancelRed
import com.example.canhbao.ui.theme.TrafficLightRedBg
import com.example.canhbao.ui.theme.TrafficTextMutedGray
import com.example.canhbao.ui.theme.TrafficTextSlateCharcoal

@Composable
fun TinHieuItemUI(
    item: TheoDoiSOSItemResponseDTO,
    onDetailClick: (Long) -> Unit,
    onCancelClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val itemId = item.id ?: return

    OutlinedCard(
        onClick = { onDetailClick(itemId) },
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, TrafficBorderRed),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(65.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(TrafficLightRedBg)
                ) {
                    if (item.hinhAnh.isNullOrEmpty()) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = TrafficCancelRed,
                            modifier = Modifier
                                .size(24.dp)
                                .align(Alignment.Center)
                        )
                    } else {
                        AsyncImage(
                            model = "${AppConfig.HTTP_BASE_URL}${item.hinhAnh}",
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Mã cứu hộ: #${item.id}",
                        color = TrafficTextSlateCharcoal,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = null,
                            tint = TrafficTextMutedGray,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Trạm: ${item.tenTruSo ?: "Đang tìm kiếm..."}",
                            color = TrafficTextMutedGray,
                            fontSize = 12.sp
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = TrafficTextMutedGray,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = item.createdAt ?: "Không rõ thời gian",
                            color = TrafficTextMutedGray,
                            fontSize = 12.sp
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.ArrowForwardIos,
                    contentDescription = null,
                    tint = Color.LightGray,
                    modifier = Modifier
                        .size(16.dp)
                        .padding(end = 4.dp)
                )
            }

            if (item.trangThai == "DA_TIEP_NHAN") {
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { onCancelClick(itemId) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp),
                    border = BorderStroke(1.dp, TrafficCancelRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TrafficCancelRed),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Hủy tín hiệu", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}