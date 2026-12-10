package com.example.canhbao.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.canhbao.data.model.sos.goi.GoiResponseDto
import com.example.canhbao.ui.components.goi.GoiPackageCard
import com.example.canhbao.ui.components.goi.GoiQrPaymentDialog
import com.example.canhbao.ui.components.goi.GoiTopBar
import com.example.canhbao.ui.theme.TrafficBackground
import com.example.canhbao.ui.theme.TrafficTextDark
import com.example.canhbao.viewmodel.goi.GoiViewModel

@Composable
fun GoiScreen(
    viewModel: GoiViewModel,
    navController: NavController
) {
    val context = LocalContext.current
    val dsGoi by viewModel.goiList.collectAsState()
    val myPackages by viewModel.myPackages.collectAsState()
    val socketError by viewModel.socketErrorMessage.collectAsState()

    var selectedGoiToBuy by remember { mutableStateOf<GoiResponseDto?>(null) }
    var showQR by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.fetchGoi()
        viewModel.fetchMyPackages()
        viewModel.connectSocket()
    }

    LaunchedEffect(socketError) {
        socketError?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearSocketError()
        }
    }

    Scaffold(
        topBar = {
            GoiTopBar(onBack = { navController.popBackStack() })
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(TrafficBackground)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Column(modifier = Modifier.padding(bottom = 8.dp)) {
                        Text(
                            text = "Đặc quyền bảo vệ",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = TrafficTextDark
                        )
                        Text(
                            text = "An tâm trên mọi nẻo đường cùng trợ thủ SOS",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }

                items(dsGoi, key = { it.id }) { goi ->
                    val userPackage = myPackages.find {
                        it.goi.id == goi.id && it.trangThai != "CANCELLED"
                    }

                    GoiPackageCard(
                        goi = goi,
                        userPkg = userPackage,
                        onBuyClick = {
                            selectedGoiToBuy = goi
                            showQR = true
                        },
                        onCancelClick = {
                            userPackage?.let { pkg ->
                                viewModel.huyGoi(pkg.goi.id) { success, message ->
                                    if (success) {
                                        Toast.makeText(
                                            context,
                                            "Đã hủy yêu cầu thành công",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            message ?: "Không thể hủy gói",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        }
                    )
                }

                item {
                    Text(
                        text = "* Lưu ý: Bạn chỉ có thể sở hữu 1 gói dịch vụ tại một thời điểm.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                    )
                }
            }
        }
    }

    val currentGoi = selectedGoiToBuy
    if (showQR && currentGoi != null) {
        GoiQrPaymentDialog(
            goi = currentGoi,
            onDismiss = { showQR = false },
            onConfirmTransferred = {
                viewModel.muaGoi(currentGoi.id) { success, message ->
                    if (success) {
                        Toast.makeText(
                            context,
                            "Hệ thống đang xử lý giao dịch!",
                            Toast.LENGTH_SHORT
                        ).show()
                        showQR = false
                    } else {
                        Toast.makeText(
                            context,
                            message ?: "Lỗi đăng ký",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        )
    }
}