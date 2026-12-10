package com.example.canhbao.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.canhbao.ui.components.sos.SosDetailTopBar
import com.example.canhbao.ui.components.sos.SosHandlingStationCard
import com.example.canhbao.ui.components.sos.SosIncidentCard
import com.example.canhbao.ui.components.sos.SosInvoiceCard
import com.example.canhbao.ui.components.sos.SosPaymentQrDialog
import com.example.canhbao.ui.components.sos.SosReporterCard
import com.example.canhbao.ui.theme.TrafficCancelRed
import com.example.canhbao.ui.theme.TrafficDetailScreenBg
import com.example.canhbao.viewmodel.tinhieu.TheoDoiTinHieuViewModel

@Composable
fun ChiTietSosScreen(
    sosId: Long,
    navController: NavController,
    viewModel: TheoDoiTinHieuViewModel
) {
    var showPayDialog by remember { mutableStateOf(false) }

    LaunchedEffect(sosId) {
        viewModel.fetchDetailSOS(sosId)
    }

    val sosDetail = viewModel.detailUiStateMap[sosId]

    Scaffold(
        topBar = {
            SosDetailTopBar(onBack = { navController.popBackStack() })
        }
    ) { paddingValues ->
        if (sosDetail == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = TrafficCancelRed)
            }
            return@Scaffold
        }

        val isPlaying = viewModel.currentlyPlayingId == sosDetail.id

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(TrafficDetailScreenBg)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SosReporterCard(
                userName = sosDetail.user.name,
                userEmail = sosDetail.user.email,
                isVip = sosDetail.user.vip == true
            )

            SosIncidentCard(
                sosId = sosDetail.id,
                createdAt = sosDetail.createdAt,
                hinhAnh = sosDetail.hinhAnh,
                ghiChu = sosDetail.ghiChu,
                diaChi = sosDetail.diaChi,
                viDo = sosDetail.viDo,
                kinhDo = sosDetail.kinhDo,
                ghiAm = sosDetail.ghiAm,
                isPlaying = isPlaying,
                onPlayRecording = { url, id ->
                    viewModel.playRecording(url, id)
                }
            )

            SosHandlingStationCard(
                trangThai = sosDetail.trangThai,
                truSo = sosDetail.truSo
            )

            SosInvoiceCard(
                trangThaiHoaDon = sosDetail.trangThaiHoaDon,
                hoaDonId = sosDetail.hoaDonId,
                thanhTien = sosDetail.thanhTien,
                onViewInvoiceDetail = { hoaDonId ->
                    navController.navigate("chi_tiet_hoa_don/$hoaDonId")
                }
            )

            if (sosDetail.trangThai == "CHO_XU_LY" || sosDetail.trangThai == "PENDING") {
                OutlinedButton(
                    onClick = {
                        viewModel.cancelSOS(sosDetail.id)
                        navController.popBackStack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(top = 8.dp),
                    border = BorderStroke(1.5.dp, TrafficCancelRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TrafficCancelRed),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Hủy Yêu Cầu Cứu Hộ", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showPayDialog && sosDetail != null) {
        val vouchers = remember(viewModel.listTuiQua) {
            viewModel.listTuiQua.filter { it.qua?.loai == "VOUCHER" && (it.soLuong ?: 0) > 0 }
        }
        SosPaymentQrDialog(
            thanhTien = sosDetail.thanhTien,
            vouchers = vouchers,
            onDismiss = { showPayDialog = false },
            onConfirmTransfer = { showPayDialog = false }
        )
    }
}