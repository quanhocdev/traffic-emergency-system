package com.example.canhbao.ui.components.thongke

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canhbao.ui.theme.TrafficBlue
import com.example.canhbao.ui.theme.TrafficBorder
import com.example.canhbao.viewmodel.tienich.FilterMode
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun ThongKeQuyFilterBar(
    filterMode: FilterMode,
    selectedDate: LocalDate,
    onSelectDayMode: () -> Unit,
    onSelectMonthMode: () -> Unit,
    onSelectYearMode: () -> Unit,
    onPrevPeriod: () -> Unit,
    onNextPeriod: () -> Unit,
    onOpenDatePicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedMenu by remember { mutableStateOf(false) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
    val monthFormatter = remember { DateTimeFormatter.ofPattern("MM / yyyy") }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Bảng đóng góp công khai 🏆",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Box {
                TextButton(onClick = { expandedMenu = true }) {
                    val label = when (filterMode) {
                        FilterMode.DAY -> "Ngày"
                        FilterMode.MONTH -> "Tháng"
                        FilterMode.YEAR -> "Năm"
                    }
                    Text(label, fontWeight = FontWeight.ExtraBold, color = TrafficBlue)
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = TrafficBlue
                    )
                }
                DropdownMenu(
                    expanded = expandedMenu,
                    onDismissRequest = { expandedMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Theo Ngày (Xem chi tiết đóng góp)") },
                        onClick = {
                            expandedMenu = false
                            onSelectDayMode()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Theo Tháng") },
                        onClick = {
                            expandedMenu = false
                            onSelectMonthMode()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Theo Năm") },
                        onClick = {
                            expandedMenu = false
                            onSelectYearMode()
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            IconButton(onClick = onPrevPeriod) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Trước",
                    tint = TrafficBlue
                )
            }

            Surface(
                onClick = onOpenDatePicker,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, TrafficBorder)
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color.Gray
                    )
                    Spacer(Modifier.width(8.dp))
                    val timeText = when (filterMode) {
                        FilterMode.DAY -> selectedDate.format(dateFormatter)
                        FilterMode.MONTH -> "Tháng " + selectedDate.format(monthFormatter)
                        FilterMode.YEAR -> "Năm " + selectedDate.year.toString()
                    }
                    Text(
                        text = timeText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                }
            }

            IconButton(onClick = onNextPeriod) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Sau",
                    tint = TrafficBlue
                )
            }
        }
    }
}