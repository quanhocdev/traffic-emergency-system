package com.example.canhbao.ui.components.goi

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canhbao.data.model.sos.goi.GoiResponseDto
import com.example.canhbao.data.model.sos.goi.MuaGoiUserResponseDto
import com.example.canhbao.ui.theme.TrafficActiveGreen
import com.example.canhbao.ui.theme.TrafficBlue
import com.example.canhbao.ui.theme.TrafficDisabledButton
import com.example.canhbao.ui.theme.TrafficPendingYellow
import com.example.canhbao.ui.theme.TrafficTextNavy
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun GoiPackageCard(
    goi: GoiResponseDto,
    userPkg: MuaGoiUserResponseDto?,
    onBuyClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOwned = userPkg != null
    val isPending = userPkg?.trangThai == "PENDING"

    val statusColor = when {
        isPending -> TrafficPendingYellow
        isOwned -> TrafficActiveGreen
        else -> TrafficBlue
    }

    var timeLeft by remember { mutableLongStateOf(60L) }
    LaunchedEffect(isPending, userPkg?.ngayMua) {
        if (isPending && userPkg?.ngayMua != null) {
            val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
            val purchaseTime = LocalDateTime.parse(userPkg.ngayMua, formatter)
            while (true) {
                val now = LocalDateTime.now()
                val diff = Duration.between(purchaseTime, now).seconds
                timeLeft = (60 - diff).coerceAtLeast(0)
                if (timeLeft <= 0) break
                delay(1000L)
            }
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(if (isOwned) 8.dp else 2.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = if (isOwned) BorderStroke(2.dp, statusColor) else null
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .background(statusColor)
            )

            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (isOwned) {
                            Surface(
                                color = statusColor.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (isPending) "CHỜ THANH TOÁN (${timeLeft}s)" else "GÓI ĐANG HIỆU LỰC",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                        Text(
                            text = goi.ten,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TrafficTextNavy
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${String.format("%,d", goi.gia?.toLong() ?: 0L)}đ",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = statusColor
                        )
                        Text(
                            text = "${goi.thoiHan} ngày",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 16.dp),
                    thickness = 0.5.dp,
                    color = Color.LightGray
                )

                GoiBenefitItem(Icons.Default.DirectionsCar, "Cứu hộ miễn phí: ${goi.khoangCachMienPhi}km")
                GoiBenefitItem(Icons.Default.VerifiedUser, goi.uuDai)
                GoiBenefitItem(Icons.Default.Update, "Hỗ trợ ưu tiên 24/7")

                if (isOwned && !isPending) {
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.EventAvailable,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = Color.Gray
                        )
                        Text(
                            text = " Hạn dùng: ${userPkg?.ngayHetHan?.replace("T", " ")}",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                if (isPending) {
                    OutlinedButton(
                        onClick = onCancelClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                        border = BorderStroke(1.dp, Color.Red)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("HỦY ĐĂNG KÝ", fontWeight = FontWeight.Bold)
                    }
                } else if (!isOwned) {
                    Button(
                        onClick = onBuyClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = statusColor)
                    ) {
                        Text("MUA NGAY", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                } else {
                    Button(
                        onClick = {},
                        enabled = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TrafficDisabledButton)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.Gray)
                        Spacer(Modifier.width(8.dp))
                        Text("ĐANG SỞ HỮU", color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}