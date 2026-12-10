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
import com.example.canhbao.ui.components.quyengop.QuyenGopLichSuItemRow
import com.example.canhbao.ui.components.quyengop.QuyenGopLichSuTopBar
import com.example.canhbao.ui.theme.TrafficScreenSlateBg
import com.example.canhbao.viewmodel.tienich.QuyenGopViewModel

@Composable
fun QuyenGopCaNhanScreen(
    navController: NavController,
    viewModel: QuyenGopViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.fetchLichSu()
    }

    Scaffold(
        topBar = {
            QuyenGopLichSuTopBar(onBack = { navController.popBackStack() })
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
                    text = "Bạn chưa thực hiện lượt đóng góp thiện nguyện nào.",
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
                        QuyenGopLichSuItemRow(
                            soDiemQuyenGop = item.soDiemQuyenGop,
                            noiDung = item.noiDung,
                            ngayQuyenGop = item.ngayQuyenGop,
                            giaTri = item.giaTri.toLong()
                        )
                    }
                }
            }
        }
    }
}