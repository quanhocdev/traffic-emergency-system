package com.example.canhbao.ui.components.hoadon

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canhbao.ui.theme.TrafficCancelRed
import com.example.canhbao.ui.theme.TrafficLightRedBg
import com.example.canhbao.ui.theme.TrafficPaidBadgeBg
import com.example.canhbao.ui.theme.TrafficPaidGreen
import com.example.canhbao.ui.theme.TrafficTextLabelGray
import com.example.canhbao.ui.theme.TrafficTextSlateCharcoal
import java.math.BigDecimal
@Composable
fun HoaDonInfoCard(
    hoaDonId: Long?,
    truSoId: Long?,
    tenTruSo: String?,
    userName: String?,
    userEmail: String?,
    noiDungXuLy: String?,
    thanhTien: BigDecimal?,
    createdAt: String?,
    trangThai: String?,
    modifier: Modifier = Modifier
) {
    val isPaid = trangThai == "PAID"

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "THÔNG TIN ĐƠN HÀNG",
                color = TrafficCancelRed,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            HoaDonInfoRow(label = "Mã hóa đơn", value = "#${hoaDonId ?: ""}")
            HoaDonInfoRow(label = "Mã trụ sở cứu hộ", value = "${truSoId ?: ""}")
            HoaDonInfoRow(label = "Tên trụ sở cứu hộ", value = tenTruSo ?: "")
            HoaDonInfoRow(label = "Tên người dùng", value = userName ?: "N/A")
            HoaDonInfoRow(label = "Email", value = userEmail ?: "N/A")
            HoaDonInfoRow(label = "Nội dung xử lý", value = noiDungXuLy ?: "Không có")
            HoaDonInfoRow(
                label = "Chi phí",
                value = thanhTien?.toPlainString() ?: "0",
                valueColor = TrafficCancelRed,
                isBoldValue = true
            )
            HoaDonInfoRow(label = "Ngày tạo", value = createdAt ?: "")

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Trạng thái",
                    color = TrafficTextLabelGray,
                    fontSize = 14.sp
                )

                Box(
                    modifier = Modifier
                        .background(
                            color = if (isPaid) TrafficPaidBadgeBg else TrafficLightRedBg,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isPaid) Icons.Default.CheckCircle else Icons.Default.Info,
                            contentDescription = null,
                            tint = if (isPaid) TrafficPaidGreen else TrafficCancelRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isPaid) "Đã thanh toán" else "Chờ thanh toán",
                            color = if (isPaid) TrafficPaidGreen else TrafficCancelRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HoaDonInfoRow(
    label: String,
    value: String,
    valueColor: Color = TrafficTextSlateCharcoal,
    isBoldValue: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            color = TrafficTextLabelGray,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = 14.sp,
            fontWeight = if (isBoldValue) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.5f)
        )
    }
}