package com.example.canhbao.ui.components.lichsu

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canhbao.ui.theme.TrafficBackground
import com.example.canhbao.ui.theme.TrafficBlue
import com.example.canhbao.ui.theme.TrafficRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LichSuTopHeader(
    selectedMainTab: Int,
    mainTabs: List<String>,
    onSelectMainTab: (Int) -> Unit,
    selectedStatusTab: Int,
    statusFilters: List<String>,
    onSelectStatusTab: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeColor = if (selectedMainTab == 1) TrafficRed else TrafficBlue

    Surface(
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Column(modifier = Modifier.background(Color.White)) {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "LỊCH SỬ HOẠT ĐỘNG",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Quay lại",
                            tint = TrafficBlue
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )

            TabRow(
                selectedTabIndex = selectedMainTab,
                containerColor = Color.White,
                contentColor = activeColor,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedMainTab]),
                        color = activeColor,
                        height = 3.dp
                    )
                }
            ) {
                mainTabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedMainTab == index,
                        onClick = { onSelectMainTab(index) },
                        text = {
                            Text(
                                text = title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    )
                }
            }

            ScrollableTabRow(
                selectedTabIndex = selectedStatusTab,
                edgePadding = 12.dp,
                containerColor = TrafficBackground,
                divider = {},
                indicator = {}
            ) {
                statusFilters.forEachIndexed { index, label ->
                    val isSelected = selectedStatusTab == index
                    Tab(
                        selected = isSelected,
                        onClick = { onSelectStatusTab(index) },
                        text = {
                            Surface(
                                color = if (isSelected) activeColor else Color.Transparent,
                                shape = RoundedCornerShape(20.dp),
                                border = if (isSelected) null else BorderStroke(1.dp, Color.LightGray),
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                            ) {
                                Text(
                                    text = label,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    fontSize = 12.sp,
                                    color = if (isSelected) Color.White else Color.Gray
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}