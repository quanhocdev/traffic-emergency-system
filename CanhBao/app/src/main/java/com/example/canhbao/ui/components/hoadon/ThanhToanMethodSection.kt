package com.example.canhbao.ui.components.hoadon

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canhbao.ui.theme.TrafficCancelRed
import com.example.canhbao.ui.theme.TrafficDetailScreenBg
import com.example.canhbao.ui.theme.TrafficLightRedBg
import com.example.canhbao.ui.theme.TrafficTextSlateCharcoal

@Composable
fun ThanhToanMethodSection(
    paymentMethod: String,
    onSelectMethod: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val methods = remember {
        listOf(
            "MOMO" to "Ví điện tử MoMo",
            "BANKING" to "Chuyển khoản ngân hàng",
            "TIEN_MAT" to "Tiền mặt"
        )
    }

    Column(modifier = modifier) {
        Text(
            text = "Phương thức thanh toán",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = TrafficTextSlateCharcoal
            )
        )

        Spacer(Modifier.height(12.dp))

        methods.forEach { (code, name) ->
            val isSelected = paymentMethod == code
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .background(
                        color = if (isSelected) TrafficLightRedBg else TrafficDetailScreenBg,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { onSelectMethod(code) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = isSelected,
                    onClick = { onSelectMethod(code) },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = TrafficCancelRed,
                        unselectedColor = Color.Gray
                    )
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = name,
                    color = if (isSelected) TrafficCancelRed else TrafficTextSlateCharcoal,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 15.sp
                )
            }
        }
    }
}