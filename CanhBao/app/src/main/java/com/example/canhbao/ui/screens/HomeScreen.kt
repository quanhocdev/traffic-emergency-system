package com.example.canhbao.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.canhbao.ui.components.home.CharityFinanceRow
import com.example.canhbao.ui.components.home.HistoryCategoryItem
import com.example.canhbao.ui.components.home.HomeProfileHeader
import com.example.canhbao.ui.components.home.LogoutBottomButton
import com.example.canhbao.ui.components.home.UnauthenticatedHomeView
import com.example.canhbao.ui.components.home.UserStatsCard
import com.example.canhbao.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    userEmail: String?,
    userPhotoUrl: String?,
    uid: String?,
    navController: NavController,
    viewModel: HomeViewModel = viewModel(),
    onLogout: () -> Unit
) {
    LaunchedEffect(Unit) {
        viewModel.initUserData()
    }

    val userDetail = viewModel.userDetail
    val isLoading = viewModel.isLoading

    if (userEmail.isNullOrEmpty()) {
        UnauthenticatedHomeView(
            onLoginClick = { navController.navigate("login") }
        )
    } else {
        Scaffold(
            bottomBar = {
                LogoutBottomButton(onLogout = onLogout)
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                item {
                    HomeProfileHeader(
                        name = userDetail?.name,
                        email = userDetail?.email ?: userEmail,
                        photoUrl = userPhotoUrl,
                        tenGoi = userDetail?.tenGoi
                    )
                }

                item {
                    Spacer(Modifier.height(8.dp))
                    if (isLoading && userDetail == null) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    } else {
                        UserStatsCard(
                            points = userDetail?.totalPoints ?: 0,
                            spam = userDetail?.spamCount ?: 0
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                }

                item {
                    Text(
                        text = "Quản lý hoạt động",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(16.dp))

                    HistoryCategoryItem(
                        title = "Túi đồ",
                        description = "Vật phẩm đã đổi",
                        icon = Icons.Default.Inventory,
                        onClick = { navController.navigate("tui_screen") }
                    )
                    Spacer(Modifier.height(12.dp))

                    HistoryCategoryItem(
                        title = "Lịch sử báo cáo",
                        description = "Sự cố và cứu trợ",
                        icon = Icons.Default.History,
                        onClick = { navController.navigate("lich_su") }
                    )
                    Spacer(Modifier.height(12.dp))

                    HistoryCategoryItem(
                        title = "Gói đặc quyền ",
                        description = "Trải nghiệm cứu trợ tốt nhất",
                        icon = Icons.Default.CardMembership,
                        onClick = { navController.navigate("goi_screen") }
                    )
                    Spacer(Modifier.height(12.dp))

                    HistoryCategoryItem(
                        title = "Cửa hàng đổi quà",
                        description = "Dùng điểm đổi quà và voucher",
                        icon = Icons.Default.CardGiftcard,
                        onClick = { navController.navigate("qua_screen") }
                    )
                    Spacer(Modifier.height(12.dp))

                    CharityFinanceRow(
                        onVinhDanhClick = { navController.navigate("thong_ke_quy_screen") },
                        onDoiTienClick = { navController.navigate("doitien_screen") },
                        onQuyenGopClick = { navController.navigate("quyen_gop_screen") }
                    )
                }
            }
        }
    }
}