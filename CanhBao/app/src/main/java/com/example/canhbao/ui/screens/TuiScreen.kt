package com.example.canhbao.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.canhbao.ui.components.tui.NhanQuaDialog
import com.example.canhbao.ui.components.tui.TuiQuaFilterTabs
import com.example.canhbao.ui.components.tui.TuiQuaItemCard
import com.example.canhbao.ui.components.tui.TuiQuaTopBar
import com.example.canhbao.ui.theme.TrafficBackground
import com.example.canhbao.viewmodel.tienich.QuaViewModel

@Composable
fun TuiScreen(
    viewModel: QuaViewModel,
    uid: String,
    onBack: () -> Unit
) {
    val tabs = listOf("TẤT CẢ", "SAN_PHAM", "VOUCHER")
    var selectedTabIdx by remember { mutableIntStateOf(0) }

    var showForm by remember { mutableStateOf(false) }
    var selectedItemName by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.loadTuiQua()
    }

    val filteredList = if (tabs[selectedTabIdx] == "TẤT CẢ") {
        viewModel.listTuiQua
    } else {
        viewModel.listTuiQua.filter { it.qua?.loai == tabs[selectedTabIdx] }
    }

    Scaffold(
        topBar = {
            TuiQuaTopBar(onBack = onBack)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(TrafficBackground)
        ) {
            TuiQuaFilterTabs(
                tabs = tabs,
                selectedTabIdx = selectedTabIdx,
                onTabSelected = { selectedTabIdx = it }
            )

            if (viewModel.isTuiLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Bạn chưa có vật phẩm nào trong mục này",
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredList) { item ->
                        TuiQuaItemCard(
                            item = item,
                            onNhanNgayClick = {
                                selectedItemName = item.qua?.ten ?: "Quà không tên"
                                showForm = true
                            }
                        )
                    }
                }
            }
        }

        if (showForm) {
            NhanQuaDialog(
                itemName = selectedItemName,
                onDismiss = { showForm = false },
                onConfirm = { _, _, _ ->
                    showForm = false
                }
            )
        }
    }
}