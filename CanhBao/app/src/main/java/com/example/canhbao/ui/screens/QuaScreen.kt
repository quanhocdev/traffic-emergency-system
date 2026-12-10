package com.example.canhbao.ui.screens

import android.widget.Toast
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.canhbao.ui.components.qua.QuaFilterTabs
import com.example.canhbao.ui.components.qua.QuaItemCard
import com.example.canhbao.ui.components.qua.QuaPointsBanner
import com.example.canhbao.ui.components.qua.QuaTopBar
import com.example.canhbao.ui.theme.TrafficBackground
import com.example.canhbao.viewmodel.tienich.QuaViewModel

@Composable
fun QuaScreen(
    viewModel: QuaViewModel,
    navController: NavController
) {
    val tabs = listOf("TẤT CẢ", "SAN_PHAM", "VOUCHER")
    val context = LocalContext.current
    val userPoints = viewModel.userProfile?.totalPoints ?: 0

    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

    Scaffold(
        topBar = {
            QuaTopBar(onBack = { navController.popBackStack() })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(TrafficBackground)
        ) {
            QuaPointsBanner(userPoints = userPoints)

            QuaFilterTabs(
                tabs = tabs,
                selectedTab = viewModel.selectedTab,
                onTabSelected = { viewModel.filterQua(it) }
            )

            if (viewModel.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(viewModel.filteredQua, key = { it.id }) { qua ->
                        QuaItemCard(
                            qua = qua,
                            userPoints = userPoints,
                            onExchange = {
                                viewModel.thucHienDoiQua(qua) { _, message ->
                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}