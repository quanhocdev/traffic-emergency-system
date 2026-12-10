package com.example.canhbao.ui.screens.theodoi

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.canhbao.ui.components.sos.TinHieuItemUI
import com.example.canhbao.ui.components.baocao.BaoCaoItemUI
import com.example.canhbao.ui.components.lichsu.LichSuEmptyState
import com.example.canhbao.ui.components.lichsu.LichSuErrorState
import com.example.canhbao.ui.components.lichsu.LichSuTopHeader
import com.example.canhbao.ui.theme.TrafficBlue
import com.example.canhbao.ui.theme.TrafficRed
import com.example.canhbao.ui.theme.TrafficSurfaceMuted
import com.example.canhbao.viewmodel.suco.TheoDoiBaoCaoUiState
import com.example.canhbao.viewmodel.suco.TheoDoiBaoCaoViewModel
import com.example.canhbao.viewmodel.tinhieu.TheoDoiTinHieuUiState
import com.example.canhbao.viewmodel.tinhieu.TheoDoiTinHieuViewModel

@Composable
fun LichSuScreen(
    navController: NavController,
    baoCaoViewModel: TheoDoiBaoCaoViewModel,
    tinHieuViewModel: TheoDoiTinHieuViewModel
) {
    var selectedMainTab by remember { mutableIntStateOf(0) }
    val mainTabs = remember { listOf("SỰ CỐ", "SOS") }
    var selectedStatusTab by remember { mutableIntStateOf(0) }

    val statusFilters = remember {
        listOf("Đã tiếp nhận", "Đang di chuyển", "Đang xử lý", "Đã xong", "Đã hủy")
    }

    LaunchedEffect(Unit) {
        baoCaoViewModel.fetchData()
        tinHieuViewModel.fetchData()
    }

    Scaffold(
        topBar = {
            LichSuTopHeader(
                selectedMainTab = selectedMainTab,
                mainTabs = mainTabs,
                onSelectMainTab = { selectedMainTab = it },
                selectedStatusTab = selectedStatusTab,
                statusFilters = statusFilters,
                onSelectStatusTab = { selectedStatusTab = it },
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(TrafficSurfaceMuted)
        ) {
            if (selectedMainTab == 0) {
                when (val state = baoCaoViewModel.uiState) {
                    is TheoDoiBaoCaoUiState.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = TrafficBlue
                        )
                    }

                    is TheoDoiBaoCaoUiState.Error -> {
                        LichSuErrorState(
                            message = state.message,
                            onRetry = { baoCaoViewModel.fetchData() },
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    is TheoDoiBaoCaoUiState.Success -> {
                        val filtered = state.data.filter { item ->
                            val status = item.trangThaiXuLy?.trim() ?: ""
                            when (selectedStatusTab) {
                                0 -> status == "Đã tiếp nhận"
                                1 -> status == "Đang di chuyển"
                                2 -> status == "Đang xử lý"
                                3 -> status == "Đã hoàn thành" || status == "Đã xong"
                                4 -> status == "Đã hủy"
                                else -> true
                            }
                        }

                        if (filtered.isEmpty()) {
                            LichSuEmptyState(modifier = Modifier.align(Alignment.Center))
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 4.dp)
                            ) {
                                items(filtered, key = { it.id ?: it.hashCode() }) { item ->
                                    Log.d(
                                        "DATA_CHECK",
                                        "ID: ${item.id} -> Trang thai thuc te: ${item.trangThaiXuLy}"
                                    )
                                    BaoCaoItemUI(
                                        item = item,
                                        onDetailClick = { suCoId ->
                                            navController.navigate("chi_tiet_bao_cao/$suCoId")
                                        },
                                        onCancelClick = { id ->
                                            baoCaoViewModel.cancelSuCo(id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                when (val state = tinHieuViewModel.uiState) {
                    is TheoDoiTinHieuUiState.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = TrafficRed
                        )
                    }

                    is TheoDoiTinHieuUiState.Error -> {
                        LichSuErrorState(
                            message = state.message,
                            onRetry = { tinHieuViewModel.fetchData() },
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    is TheoDoiTinHieuUiState.Success -> {
                        val filtered = state.data.filter { item ->
                            when (selectedStatusTab) {
                                0 -> item.trangThai == "DA_TIEP_NHAN"
                                1 -> item.trangThai == "DANG_DI_CHUYEN"
                                2 -> item.trangThai == "DANG_XU_LY"
                                3 -> item.trangThai == "HOAN_THANH"
                                4 -> item.trangThai == "HUY_BO"
                                else -> true
                            }
                        }

                        if (filtered.isEmpty()) {
                            LichSuEmptyState(modifier = Modifier.align(Alignment.Center))
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 4.dp)
                            ) {
                                items(filtered, key = { it.id ?: it.hashCode() }) { item ->
                                    TinHieuItemUI(
                                        item = item,
                                        onDetailClick = { sosId ->
                                            navController.navigate("chi_tiet_sos/$sosId")
                                        },
                                        onCancelClick = { id ->
                                            tinHieuViewModel.cancelSOS(id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}