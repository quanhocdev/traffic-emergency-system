package com.example.canhbao.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.canhbao.ui.components.quyengop.QuyenGopFormCard
import com.example.canhbao.ui.components.quyengop.QuyenGopInvalidPointsDialog
import com.example.canhbao.ui.components.quyengop.QuyenGopPointsCard
import com.example.canhbao.ui.components.quyengop.QuyenGopRulesCard
import com.example.canhbao.ui.components.quyengop.QuyenGopTopBar
import com.example.canhbao.ui.theme.TrafficScreenSlateBg
import com.example.canhbao.viewmodel.tienich.QuyenGopViewModel

@Composable
fun QuyenGopScreen(
    navController: NavController,
    viewModel: QuyenGopViewModel = viewModel()
) {
    val user = viewModel.userDetail
    val currentPoints = user?.totalPoints ?: 0
    var pointInput by remember { mutableStateOf("") }
    var messageInput by remember { mutableStateOf("") }
    var showErrorDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.init()
    }

    Scaffold(
        topBar = {
            QuyenGopTopBar(
                onBack = { navController.popBackStack() },
                onHistoryClick = { navController.navigate("lich_su_quyen_gop_ca_nhan") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(TrafficScreenSlateBg)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            QuyenGopPointsCard(currentPoints = currentPoints)

            Spacer(modifier = Modifier.height(20.dp))

            QuyenGopRulesCard()

            Spacer(modifier = Modifier.height(20.dp))

            QuyenGopFormCard(
                pointInput = pointInput,
                onPointInputChange = { pointInput = it },
                messageInput = messageInput,
                onMessageInputChange = { messageInput = it },
                statusMessage = viewModel.message,
                isLoading = viewModel.isLoading,
                onConfirmClick = {
                    val pts = pointInput.toIntOrNull()
                    if (pts != null && pts >= 10 && pts <= currentPoints) {
                        viewModel.thucHienQuyenGop(pts, messageInput)
                    } else {
                        showErrorDialog = true
                    }
                }
            )
        }
    }

    if (showErrorDialog) {
        QuyenGopInvalidPointsDialog(
            onDismiss = { showErrorDialog = false }
        )
    }
}