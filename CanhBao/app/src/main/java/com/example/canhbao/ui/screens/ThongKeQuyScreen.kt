package com.example.canhbao.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.canhbao.ui.components.thongke.ThongKeQuyFilterBar
import com.example.canhbao.ui.components.thongke.ThongKeQuySummaryCard
import com.example.canhbao.ui.components.thongke.ThongKeQuyTopBar
import com.example.canhbao.ui.components.thongke.VinhDanhListRow
import com.example.canhbao.ui.theme.TrafficBlue
import com.example.canhbao.ui.theme.TrafficScreenSlateBg
import com.example.canhbao.viewmodel.tienich.FilterMode
import com.example.canhbao.viewmodel.tienich.ThongKeQuyViewModel
import java.time.LocalDate

@Composable
fun ThongKeQuyScreen(
    navController: NavController,
    viewModel: ThongKeQuyViewModel = viewModel()
) {
    val context = LocalContext.current
    val thongKe = viewModel.thongKe

    val datePickerDialog = remember(context, viewModel.selectedDate) {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                viewModel.selectedDate = LocalDate.of(year, month + 1, dayOfMonth)
                viewModel.fetchThongKe()
                navController.navigate("quyen_gop_cong_dong")
            },
            viewModel.selectedDate.year,
            viewModel.selectedDate.monthValue - 1,
            viewModel.selectedDate.dayOfMonth
        )
    }

    LaunchedEffect(Unit) {
        viewModel.init()
    }

    Scaffold(
        topBar = {
            ThongKeQuyTopBar(onBack = { navController.popBackStack() })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(TrafficScreenSlateBg)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ThongKeQuySummaryCard(tongGiaTri = thongKe.tongGiaTri.toLong())

            Spacer(modifier = Modifier.height(16.dp))

            ThongKeQuyFilterBar(
                filterMode = viewModel.filterMode,
                selectedDate = viewModel.selectedDate,
                onSelectDayMode = {
                    viewModel.filterMode = FilterMode.DAY
                    datePickerDialog.show()
                },
                onSelectMonthMode = {
                    viewModel.filterMode = FilterMode.MONTH
                    viewModel.fetchThongKe()
                },
                onSelectYearMode = {
                    viewModel.filterMode = FilterMode.YEAR
                    viewModel.fetchThongKe()
                },
                onPrevPeriod = { viewModel.prevPeriod() },
                onNextPeriod = { viewModel.nextPeriod() },
                onOpenDatePicker = { datePickerDialog.show() }
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (viewModel.isLoading) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = TrafficBlue)
                }
            } else if (thongKe.bangVinhDanh.isEmpty()) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Không có dữ liệu vinh danh",
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .padding(horizontal = 16.dp)
                ) {
                    items(thongKe.bangVinhDanh) { item ->
                        VinhDanhListRow(item = item)
                    }
                }
            }
        }
    }
}