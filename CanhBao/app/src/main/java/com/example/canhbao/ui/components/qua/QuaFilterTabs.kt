package com.example.canhbao.ui.components.qua

import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.canhbao.ui.theme.TrafficBlue

@Composable
fun QuaFilterTabs(
    tabs: List<String>,
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    TabRow(
        selectedTabIndex = selectedIndex,
        containerColor = Color.Transparent,
        divider = {},
        indicator = { tabPositions ->
            val indicatorIdx = tabs.indexOf(selectedTab).coerceAtLeast(0)
            TabRowDefaults.Indicator(
                modifier = Modifier.tabIndicatorOffset(tabPositions[indicatorIdx]),
                color = TrafficBlue,
                height = 3.dp
            )
        },
        modifier = modifier
    ) {
        tabs.forEach { tab ->
            val isSelected = selectedTab == tab
            Tab(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                text = {
                    Text(
                        text = if (tab == "SAN_PHAM") "SẢN PHẨM" else tab,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) TrafficBlue else Color.Gray
                    )
                }
            )
        }
    }
}