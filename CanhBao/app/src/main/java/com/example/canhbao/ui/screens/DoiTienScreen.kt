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
import com.example.canhbao.ui.components.doitien.DoiTienExchangeCard
import com.example.canhbao.ui.components.doitien.DoiTienInvalidPointsDialog
import com.example.canhbao.ui.components.doitien.DoiTienPointsCard
import com.example.canhbao.ui.components.doitien.DoiTienRulesCard
import com.example.canhbao.ui.components.doitien.DoiTienTopBar
import com.example.canhbao.ui.theme.TrafficScreenSlateBg
import com.example.canhbao.viewmodel.tienich.DoiTienViewModel

@Composable
fun DoiTienScreen(
    navController: NavController,
    viewModel: DoiTienViewModel = viewModel()
) {
    val user = viewModel.userDetail
    val currentPoints = user?.totalPoints ?: 0
    var pointInput by remember { mutableStateOf("") }
    var showErrorDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.init()
    }

    Scaffold(
        topBar = {
            DoiTienTopBar(
                onBack = { navController.popBackStack() },
                onHistoryClick = { navController.navigate("lich_su_doi_tien") }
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
            DoiTienPointsCard(currentPoints = currentPoints)

            Spacer(modifier = Modifier.height(20.dp))

            DoiTienRulesCard()

            Spacer(modifier = Modifier.height(20.dp))

            DoiTienExchangeCard(
                pointInput = pointInput,
                onPointInputChange = { pointInput = it },
                message = viewModel.message,
                isLoading = viewModel.isLoading,
                onConfirmClick = {
                    val pts = pointInput.toIntOrNull()
                    if (pts != null && pts >= 100 && pts <= currentPoints) {
                        viewModel.thucHienDoiTien(pts)
                    } else {
                        showErrorDialog = true
                    }
                }
            )
        }
    }

    if (showErrorDialog) {
        DoiTienInvalidPointsDialog(
            onDismiss = { showErrorDialog = false }
        )
    }
}