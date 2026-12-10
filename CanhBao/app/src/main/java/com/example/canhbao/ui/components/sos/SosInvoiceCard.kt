package com.example.canhbao.ui.components.sos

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
import androidx.compose.material.icons.filled.ReceiptLong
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canhbao.ui.theme.TrafficCancelRed
import com.example.canhbao.ui.theme.TrafficReceiptAmber
import com.example.canhbao.ui.theme.TrafficSuccessGreen
import com.example.canhbao.ui.theme.TrafficSurfaceCardMuted
import com.example.canhbao.ui.theme.TrafficTextMutedGray
import com.example.canhbao.ui.theme.TrafficTextSlateCharcoal

@Composable
fun SosInvoiceCard(
    trangThaiHoaDon: String?,
    hoaDonId: Long?,
    thanhTien: Double?,
    onViewInvoiceDetail: (Long) -> Unit,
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
                    imageVector = Icons.Default.ReceiptLong,
                    contentDescription = null,
                    tint = TrafficReceiptAmber,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Hóa Đơn Chi Phí",
                    fontWeight = FontWeight.Bold,
                    color = TrafficTextSlateCharcoal,
                    fontSize = 15.sp
                )
            }

            HorizontalDivider(color = TrafficSurfaceCardMuted)

            if (trangThaiHoaDon != null) {
                val isPaid = trangThaiHoaDon == "PAID"

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Trạng thái hóa đơn:", fontSize = 14.sp)
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isPaid) TrafficSuccessGreen else TrafficCancelRed,
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isPaid) "ĐÃ THANH TOÁN" else "CHỜ GIAO DỊCH",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Mã số hóa đơn:", fontSize = 14.sp)
                    Text(
                        text = "#${hoaDonId ?: "---"}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Số tiền cần trả:", fontSize = 14.sp)
                    Text(
                        text = "${String.format("%,d", (thanhTien ?: 0.0).toLong())} VNĐ",
                        color = TrafficCancelRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Button(
                    onClick = { hoaDonId?.let { onViewInvoiceDetail(it) } },
                    colors = ButtonDefaults.buttonColors(containerColor = TrafficCancelRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Xem chi tiết hóa đơn")
                }
            } else {
                Text(
                    text = "Hiện tại chưa phát sinh hóa đơn chi phí cho cuộc cứu hộ này.",
                    fontSize = 13.sp,
                    color = TrafficTextMutedGray
                )
            }
        }
    }
}