package com.example.canhbao.ui.components.hoadon

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canhbao.ui.theme.TrafficBorderRed
import com.example.canhbao.ui.theme.TrafficCancelRed
import com.example.canhbao.ui.theme.TrafficNeutralBadgeBg
import com.example.canhbao.ui.theme.TrafficSuccessGreen
import com.example.canhbao.ui.theme.TrafficTextLabelGray
import com.example.canhbao.ui.theme.TrafficTextSlateCharcoal

@Composable
fun ThanhToanBottomBar(
    giaGoc: Double,
    hasSelectedVoucher: Boolean,
    soTienGiam: Double,
    tongThanhToan: Double,
    loading: Boolean,
    onConfirmPayment: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Giá gốc:", color = TrafficTextLabelGray, fontSize = 14.sp)
                    Text(
                        text = "${String.format("%,d", giaGoc.toLong())} VNĐ",
                        fontWeight = FontWeight.Medium,
                        color = TrafficTextSlateCharcoal,
                        fontSize = 14.sp
                    )
                }

                if (hasSelectedVoucher && soTienGiam > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Giảm giá (Voucher):", color = TrafficSuccessGreen, fontSize = 14.sp)
                        Text(
                            text = "-${String.format("%,d", soTienGiam.toLong())} VNĐ",
                            color = TrafficSuccessGreen,
                            fontSize = 14.sp
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = TrafficNeutralBadgeBg
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Tổng thanh toán:",
                        fontWeight = FontWeight.Bold,
                        color = TrafficTextSlateCharcoal,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "${String.format("%,d", tongThanhToan.toLong())} VNĐ",
                        color = TrafficCancelRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = !loading,
                onClick = onConfirmPayment,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TrafficCancelRed,
                    disabledContainerColor = TrafficBorderRed
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.5.dp,
                        color = Color.White
                    )
                } else {
                    Text(
                        text = "Xác nhận thanh toán",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}