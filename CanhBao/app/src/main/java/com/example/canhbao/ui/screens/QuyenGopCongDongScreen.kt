package com.example.canhbao.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.canhbao.ui.components.thongke.QuyenGopCongDongItemRow
import com.example.canhbao.ui.components.thongke.QuyenGopCongDongTopBar
import com.example.canhbao.ui.theme.TrafficScreenSlateBg
import com.example.canhbao.viewmodel.tienich.ThongKeQuyViewModel
import java.time.format.DateTimeFormatter

@Composable
fun QuyenGopCongDongScreen(
    navController: NavController,
    viewModel: ThongKeQuyViewModel = viewModel()
) {
    val formatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
    val sortedList = remember(viewModel.thongKe.bangVinhDanh) {
        viewModel.thongKe.bangVinhDanh.sortedBy { it.tongDongGop }
    }

    Scaffold(
        topBar = {
            QuyenGopCongDongTopBar(
                formattedDate = viewModel.selectedDate.format(formatter),
                onBack = { navController.popBackStack() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(TrafficScreenSlateBg)
                .padding(16.dp)
        ) {
            Text(
                text = "Danh sách tấm lòng vàng đóng góp trong ngày. Sắp xếp từ sớm đến trễ dựa vào luồng xử lý thời gian thực.",
                fontSize = 13.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (sortedList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Không có hoạt động quyên góp nào vào ngày này.",
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .padding(horizontal = 16.dp)
                ) {
                    items(sortedList) { item ->
                        QuyenGopCongDongItemRow(item = item)
                    }
                }
            }
        }
    }
}