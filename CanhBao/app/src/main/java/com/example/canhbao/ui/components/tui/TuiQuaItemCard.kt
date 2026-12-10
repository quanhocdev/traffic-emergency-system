package com.example.canhbao.ui.components.tui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canhbao.data.model.qua.doiqua.TuiQuaResponseDTO
import com.example.canhbao.ui.theme.TrafficBlue
import com.example.canhbao.ui.theme.TrafficBlueSoft
import com.example.canhbao.ui.theme.TrafficOrange
import com.example.canhbao.ui.theme.TrafficOrangeSoft
import com.example.canhbao.ui.theme.TrafficTextPrimary
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun TuiQuaItemCard(
    item: TuiQuaResponseDTO,
    onNhanNgayClick: () -> Unit,
    onDungVoucherClick: (TuiQuaResponseDTO) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isVoucher = item.qua?.loai == "VOUCHER"
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    val isExpired = item.qua?.ngayKetThuc?.let { date ->
        LocalDateTime.parse(date, formatter).isBefore(LocalDateTime.now())
    } ?: false

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (isVoucher) TrafficBlueSoft else TrafficOrangeSoft,
                shape = CircleShape,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = if (isVoucher) Icons.Default.ConfirmationNumber else Icons.Default.Inventory2,
                    contentDescription = null,
                    tint = if (isVoucher) TrafficBlue else TrafficOrange,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.qua?.ten ?: "",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TrafficTextPrimary
                    )
                    if ((item.soLuong?.toInt() ?: 0) > 1) {
                        Text(
                            text = " x${item.soLuong}",
                            color = TrafficOrange,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (isExpired) {
                    Text(
                        text = "Hết hạn",
                        color = Color.Red,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    item.qua?.ngayKetThuc?.let {
                        Text(
                            text = "HSD: ${it.take(16).replace("T", " ")}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            Button(
                onClick = {
                    if (isVoucher) {
                        onDungVoucherClick(item)
                    } else {
                        onNhanNgayClick()
                    }
                },
                enabled = !isExpired,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isVoucher) TrafficBlue else TrafficOrange
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text(
                    text = if (isVoucher) "Dùng ngay" else "Nhận ngay",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}