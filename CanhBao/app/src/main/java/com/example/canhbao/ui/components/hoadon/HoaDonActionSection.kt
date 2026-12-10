package com.example.canhbao.ui.components.hoadon

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canhbao.ui.theme.TrafficCancelRed
import com.example.canhbao.ui.theme.TrafficSuccessGreen

@Composable
fun HoaDonActionSection(
    trangThai: String?,
    onPayClick: () -> Unit,
    onViewPaymentDetailClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(top = 32.dp)
    ) {
        when (trangThai) {
            "PENDING" -> {
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    onClick = onPayClick,
                    colors = ButtonDefaults.buttonColors(containerColor = TrafficCancelRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Tiến hành thanh toán",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            "SUCCESS" -> {
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    onClick = onViewPaymentDetailClick,
                    colors = ButtonDefaults.buttonColors(containerColor = TrafficSuccessGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Xem chi tiết thanh toán",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}