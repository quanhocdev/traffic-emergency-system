package com.example.canhbao.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.canhbao.data.model.qua.doiqua.TuiQuaResponseDTO
import com.example.canhbao.ui.components.hoadon.ThanhToanBottomBar
import com.example.canhbao.ui.components.hoadon.ThanhToanMethodSection
import com.example.canhbao.ui.components.hoadon.ThanhToanTopBar
import com.example.canhbao.ui.components.hoadon.ThanhToanVoucherSection
import com.example.canhbao.ui.theme.TrafficCancelRed
import com.example.canhbao.ui.theme.TrafficSuccessGreen
import com.example.canhbao.viewmodel.hoadon.ThanhToanViewModel
import kotlinx.coroutines.delay

@Composable
fun ThanhToanScreen(
    hoaDonId: Long,
    navController: NavController,
    viewModel: ThanhToanViewModel = viewModel()
) {
    var selectedVoucher by remember { mutableStateOf<TuiQuaResponseDTO?>(null) }
    var paymentMethod by remember { mutableStateOf("MOMO") }

    val hoaDon by remember {
        derivedStateOf { viewModel.hoaDonDetail }
    }

    LaunchedEffect(hoaDonId) {
        viewModel.resetPayment()
        viewModel.loadVoucher()
        viewModel.loadHoaDonDetail(hoaDonId)
    }

    val giaGoc = hoaDon?.thanhTien?.toDouble() ?: 0.0
    val phanTramGiam = (selectedVoucher?.qua?.giaTriGiamPercent ?: 0) / 100.0
    val soTienGiam = giaGoc * phanTramGiam
    val tongThanhToanHienTai = (giaGoc - soTienGiam).coerceAtLeast(0.0)

    LaunchedEffect(Unit) {
        snapshotFlow { viewModel.paymentSuccess }
            .collect { success ->
                if (success) {
                    delay(1500)
                    viewModel.resetPayment()
                    navController.navigate("chi_tiet_hoa_don/$hoaDonId") {
                        popUpTo("thanh_toan/$hoaDonId") { inclusive = true }
                    }
                }
            }
    }

    val vouchers = remember(viewModel.listVoucher) {
        viewModel.listVoucher.filter {
            it.qua?.loai == "VOUCHER" && (it.soLuong ?: 0) > 0
        }
    }

    Scaffold(
        topBar = {
            ThanhToanTopBar(onBack = { navController.popBackStack() })
        },
        bottomBar = {
            ThanhToanBottomBar(
                giaGoc = giaGoc,
                hasSelectedVoucher = selectedVoucher != null,
                soTienGiam = soTienGiam,
                tongThanhToan = tongThanhToanHienTai,
                loading = viewModel.loading,
                onConfirmPayment = {
                    viewModel.thanhToan(
                        hoaDonId = hoaDonId,
                        quaId = selectedVoucher?.qua?.id,
                        phuongThuc = paymentMethod
                    )
                }
            )
        },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            ThanhToanVoucherSection(
                vouchers = vouchers,
                selectedVoucher = selectedVoucher,
                onSelectVoucher = { selectedVoucher = it },
                onNavigateExchangeGift = { navController.navigate("qua_screen") }
            )

            Spacer(Modifier.height(28.dp))

            ThanhToanMethodSection(
                paymentMethod = paymentMethod,
                onSelectMethod = { paymentMethod = it }
            )

            Spacer(Modifier.height(20.dp))

            if (viewModel.loading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = TrafficCancelRed)
                }
            }

            if (viewModel.errorMessage != null) {
                Text(
                    text = viewModel.errorMessage!!,
                    color = TrafficCancelRed,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }

            if (viewModel.paymentSuccess) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = TrafficSuccessGreen
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Thanh toán thành công!",
                        color = TrafficSuccessGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}