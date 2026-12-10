package com.example.canhbao.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.canhbao.ui.components.hoadon.HoaDonActionSection
import com.example.canhbao.ui.components.hoadon.HoaDonInfoCard
import com.example.canhbao.ui.components.hoadon.HoaDonTopBar
import com.example.canhbao.ui.theme.TrafficCancelRed
import com.example.canhbao.ui.theme.TrafficDetailScreenBg
import com.example.canhbao.viewmodel.hoadon.ChiTietHoaDonViewModel

@Composable
fun ChiTietHoaDonScreen(
    hoaDonId: Long,
    navController: NavController,
    viewModel: ChiTietHoaDonViewModel = viewModel()
) {
    val hoaDon by remember {
        derivedStateOf { viewModel.hoaDon }
    }

    LaunchedEffect(hoaDonId) {
        viewModel.loadHoaDonDetail(hoaDonId)
    }

    Scaffold(
        topBar = {
            HoaDonTopBar(onBack = { navController.popBackStack() })
        },
        containerColor = TrafficDetailScreenBg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                viewModel.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = TrafficCancelRed)
                    }
                }

                viewModel.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = viewModel.errorMessage ?: "Đã xảy ra lỗi không xác định",
                            color = TrafficCancelRed,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                hoaDon != null -> {
                    val detail = hoaDon!!
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        HoaDonInfoCard(
                            hoaDonId = detail.id,
                            truSoId = detail.truSo?.id,
                            tenTruSo = detail.truSo?.tenTruSo,
                            userName = detail.user?.name,
                            userEmail = detail.user?.email,
                            noiDungXuLy = detail.noiDungXuLy,
                            thanhTien = detail.thanhTien,
                            createdAt = detail.createdAt,
                            trangThai = detail.trangThai
                        )

                        HoaDonActionSection(
                            trangThai = detail.trangThai,
                            onPayClick = {
                                navController.navigate("thanh_toan/${detail.id}")
                            },
                            onViewPaymentDetailClick = {
                                navController.navigate("chi_tiet_thanh_toan/${detail.id}")
                            }
                        )
                    }
                }
            }
        }
    }
}