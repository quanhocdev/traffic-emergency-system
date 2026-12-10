package com.example.canhbao.ui.components.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canhbao.data.model.info.camera.CameraMapDto
import com.example.canhbao.data.model.info.truso.TruSoMapDto
import com.example.canhbao.data.model.suco.baocao.UserSuCoDetailResponseDTO
import com.example.canhbao.ui.theme.TrafficActiveGreen
import com.example.canhbao.ui.theme.TrafficGoogleBlue
import com.example.canhbao.ui.theme.TrafficTruSoBlue
import com.mapbox.geojson.Point

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarkerDetailBottomSheet(
    markerType: String,
    suCoDetail: UserSuCoDetailResponseDTO?,
    truSo: TruSoMapDto?,
    camera: CameraMapDto?,
    onDismiss: () -> Unit,
    onNavigateToSuCo: (Point, String) -> Unit,
    onCallTruSo: (TruSoMapDto) -> Unit,
    onNavigateToTruSo: (TruSoMapDto) -> Unit,
    onWatchCameraLive: (CameraMapDto) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false),
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, bottom = 32.dp, top = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(45.dp)
                    .height(5.dp)
                    .background(Color.LightGray, RoundedCornerShape(3.dp))
            )

            Spacer(modifier = Modifier.height(20.dp))

            when (markerType) {
                "SU_CO" -> {
                    suCoDetail?.let { suCo ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color.Red,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "THÔNG TIN SỰ CỐ",
                                fontSize = 14.sp,
                                color = Color.Red,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = suCo.tenLoai ?: "Sự cố không xác định",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Text(
                            text = "Mô tả: ${suCo.moTa ?: "Không có mô tả chi tiết từ người dân."}",
                            color = Color.DarkGray,
                            fontSize = 15.sp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        AssistChip(
                            onClick = {},
                            label = { Text("Mức độ: ${suCo.mucDoNghiemTrong ?: "Chưa đánh giá"}") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = Color.Red
                                )
                            }
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                onNavigateToSuCo(
                                    Point.fromLngLat(suCo.kinhDo, suCo.viDo),
                                    "Sự cố: ${suCo.tenLoai}"
                                )
                                onDismiss()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TrafficGoogleBlue),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Navigation, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("TỚI HIỆN TRƯỜNG SỰ CỐ", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                "TRU_SO" -> {
                    truSo?.let { item ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Business,
                                contentDescription = null,
                                tint = TrafficTruSoBlue,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "HỆ THỐNG CỨU HỘ",
                                fontSize = 14.sp,
                                color = TrafficTruSoBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = item.tenTruSo,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = item.diaChi ?: "",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onCallTruSo(item)
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Gọi cứu hộ")
                            }

                            Button(
                                onClick = {
                                    onNavigateToTruSo(item)
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TrafficTruSoBlue),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Directions, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Chỉ đường")
                            }
                        }
                    }
                }

                "CAMERA" -> {
                    camera?.let { item ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Videocam,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "CAMERA AN NINH GIAO THÔNG",
                                fontSize = 14.sp,
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = item.tenCamera,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        if (!item.moTa.isNullOrBlank()) {
                            Text(
                                text = item.moTa,
                                color = Color.Gray,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }

                        val isLiveAvailable = !item.videoUrl.isNullOrBlank()
                        val statusColor = if (isLiveAvailable) TrafficActiveGreen else Color.Red
                        val statusText = if (isLiveAvailable) {
                            "Đang hoạt động (Sẵn sàng kết nối)"
                        } else {
                            "Ngoại tuyến (Không có luồng phát)"
                        }

                        Text(
                            text = "Trạng thái: $statusText",
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                onWatchCameraLive(item)
                                onDismiss()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                            shape = RoundedCornerShape(12.dp),
                            enabled = isLiveAvailable
                        ) {
                            Icon(Icons.Default.LiveTv, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("XEM STREAM LIVE REALTIME", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}