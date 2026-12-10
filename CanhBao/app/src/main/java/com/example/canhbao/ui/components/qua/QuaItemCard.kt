package com.example.canhbao.ui.components.qua

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.canhbao.data.model.qua.QuaResponseDTO
import com.example.canhbao.data.network.AppConfig
import com.example.canhbao.ui.theme.TrafficBlue
import com.example.canhbao.ui.theme.TrafficSurfaceMuted
import java.time.LocalDateTime

@Composable
fun QuaItemCard(
    qua: QuaResponseDTO,
    userPoints: Int,
    onExchange: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isExpired = qua.ngayKetThuc?.let {
        try {
            val endTime = LocalDateTime.parse(it)
            endTime.isBefore(LocalDateTime.now())
        } catch (_: Exception) {
            false
        }
    } ?: false

    val isActive = qua.trangThai == "HOAT_DONG" && !isExpired
    val canExchange = userPoints >= qua.diem && isActive

    val imageUrl = "${AppConfig.HTTP_BASE_URL}/uploads/${qua.hinhAnh}"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (isActive) 1f else 0.5f),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) Color.White else TrafficSurfaceMuted
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop,
                    onError = {
                        Log.e("QUA_IMAGE", "LOAD FAIL: $imageUrl")
                    },
                    onSuccess = {
                        Log.d("QUA_IMAGE", "LOAD OK: $imageUrl")
                    }
                )

                val label = when {
                    isExpired -> "HẾT HẠN"
                    qua.trangThai == "NGUNG" -> "TẠM NGƯNG"
                    else -> ""
                }

                if (label.isNotEmpty()) {
                    Text(
                        text = label,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .background(Color.Black.copy(alpha = 0.6f))
                            .padding(4.dp)
                    )
                }
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = qua.ten,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (qua.loai == "VOUCHER") {
                    qua.giaTriGiamPercent?.let {
                        Text(
                            text = "Giảm $it% (Tối đa ${String.format("%,.0f", qua.giaTriToiDa ?: 0.0)}đ)",
                            color = TrafficBlue
                        )
                    }
                }

                Text(
                    text = qua.moTa ?: "",
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(8.dp))

                Text("${qua.diem} điểm")
            }

            Button(
                onClick = onExchange,
                enabled = canExchange
            ) {
                Text(
                    text = when {
                        !isActive -> "Ngưng"
                        canExchange -> "Đổi"
                        else -> "Thiếu"
                    }
                )
            }
        }
    }
}