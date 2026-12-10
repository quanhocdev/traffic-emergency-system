package com.example.canhbao.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.canhbao.ui.components.doitien.LichSuDoiTienItemRow
import com.example.canhbao.ui.components.doitien.LichSuDoiTienTopBar
import com.example.canhbao.ui.theme.TrafficScreenSlateBg
import com.example.canhbao.viewmodel.tienich.DoiTienViewModel

@Composable
fun LichSuDoiTienScreen(
    navController: NavController,
    viewModel: DoiTienViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.fetchLichSu()
    }

    Scaffold(
        topBar = {
            LichSuDoiTienTopBar(onBack = { navController.popBackStack() })
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(TrafficScreenSlateBg)
                .padding(16.dp)
        ) {
            if (viewModel.lichSu.isEmpty()) {
                Text(
                    text = "Bạn chưa thực hiện bất kỳ giao dịch đổi tiền nào.",
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center),
                    textAlign = TextAlign.Center,
                    color = Color.Gray
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .padding(horizontal = 16.dp)
                ) {
                    items(viewModel.lichSu) { item ->
                        LichSuDoiTienItemRow(
                            soDiemDoi = item.soDiemDoi,
                            ngayDoi = item.ngayDoi,
                            giaTri = item.giaTri.toLong()
                        )
                    }
                }
            }
        }
    }
}