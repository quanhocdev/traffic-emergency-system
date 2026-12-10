package com.example.canhbao.ui.components.sos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canhbao.R
import com.example.canhbao.data.model.qua.doiqua.TuiQuaResponseDTO
import com.example.canhbao.ui.theme.TrafficCardBorderNeutral
import com.example.canhbao.ui.theme.TrafficGreen
import com.example.canhbao.ui.theme.TrafficPendingYellow

@Composable
fun SosPaymentQrDialog(
    thanhTien: Double?,
    vouchers: List<TuiQuaResponseDTO>,
    onDismiss: () -> Unit,
    onConfirmTransfer: () -> Unit
) {
    var selectedVoucher by remember { mutableStateOf<TuiQuaResponseDTO?>(null) }

    val giaGoc = (thanhTien ?: 0.0)
    val soTienGiam = if (selectedVoucher != null) giaGoc * 0.1 else 0.0
    val tongThanhToanHienTai = (giaGoc - soTienGiam).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    selectedVoucher = null
                    onConfirmTransfer()
                },
                colors = ButtonDefaults.buttonColors(containerColor = TrafficGreen)
            ) {
                Text("Tôi đã chuyển khoản")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng")
            }
        },
        title = {
            Text("Thanh toán cứu hộ", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Quét mã QR để thanh toán", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Image(
                    painter = painterResource(id = R.drawable.qr_goi),
                    contentDescription = null,
                    modifier = Modifier
                        .size(200.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Fit
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Áp dụng Voucher giảm giá",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Start)
                )

                vouchers.forEach { voucher ->
                    val isSelected = selectedVoucher?.qua?.id == voucher.qua?.id

                    OutlinedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                selectedVoucher = if (isSelected) null else voucher
                            },
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) TrafficPendingYellow else TrafficCardBorderNeutral
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = isSelected, onClick = null)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = voucher.qua?.ten ?: "Không có tên",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Số lượng hiện có: ${voucher.soLuong}",
                                    fontSize = 11.sp,
                                    color = TrafficGreen
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(Modifier.padding(vertical = 12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tổng cộng:")
                    Text(
                        text = "${String.format("%,d", tongThanhToanHienTai.toLong())} VNĐ",
                        color = Color.Red,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    )
}