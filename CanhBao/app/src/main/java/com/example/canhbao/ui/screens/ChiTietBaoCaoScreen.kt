package com.example.canhbao.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.canhbao.ui.components.baocao.ChiTietTopBar
import com.example.canhbao.ui.components.baocao.HandlingStationCard
import com.example.canhbao.ui.components.baocao.IncidentDetailCard
import com.example.canhbao.ui.components.baocao.ReporterInfoCard
import com.example.canhbao.ui.theme.TrafficBlue
import com.example.canhbao.ui.theme.TrafficDetailScreenBg
import com.example.canhbao.viewmodel.suco.TheoDoiBaoCaoViewModel

@Composable
fun ChiTietBaoCaoScreen(
    suCoId: Long,
    navController: NavController,
    viewModel: TheoDoiBaoCaoViewModel
) {
    LaunchedEffect(suCoId) {
        viewModel.fetchDetailSuCo(suCoId)
    }

    val suCoDetail = viewModel.detailUiStateMap[suCoId]

    Scaffold(
        topBar = {
            ChiTietTopBar(onBack = { navController.popBackStack() })
        }
    ) { paddingValues ->
        if (suCoDetail == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = TrafficBlue)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(TrafficDetailScreenBg)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ReporterInfoCard(
                userName = suCoDetail.user?.name,
                userEmail = suCoDetail.user?.email,
                isVip = suCoDetail.user?.vip == true
            )

            IncidentDetailCard(suCoDetail = suCoDetail)

            HandlingStationCard(
                trangThaiXuLy = suCoDetail.trangThaiXuLy,
                truSo = suCoDetail.truSo
            )
        }
    }
}