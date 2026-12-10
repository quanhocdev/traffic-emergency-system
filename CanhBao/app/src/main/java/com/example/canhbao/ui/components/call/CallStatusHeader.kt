package com.example.canhbao.ui.components.call

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canhbao.ui.theme.TrafficActiveGreen
import com.example.canhbao.ui.theme.TrafficCallConnectedText
import com.example.canhbao.ui.theme.TrafficCallIncomingAmber
import com.example.canhbao.ui.theme.TrafficCallIncomingText

@Composable
fun CallStatusHeader(
    callState: String,
    callerName: String?,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(top = 20.dp)
    ) {
        Surface(
            color = when (callState) {
                "INCOMING" -> TrafficCallIncomingAmber.copy(alpha = 0.15f)
                "CONNECTED" -> TrafficActiveGreen.copy(alpha = 0.15f)
                else -> Color.White.copy(alpha = 0.1f)
            },
            shape = CircleShape,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Text(
                text = when (callState) {
                    "INCOMING" -> "CUỘC GỌI ĐẾN ĐANG CHỜ"
                    "CONNECTED" -> "ĐANG ĐÀM THOẠI REALTIME"
                    else -> "ĐANG KẾT NỐI MẠNG"
                },
                color = if (callState == "INCOMING") TrafficCallIncomingText else TrafficCallConnectedText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        Text(
            text = callerName ?: "Trụ sở cứu hộ",
            color = Color.White,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )
    }
}