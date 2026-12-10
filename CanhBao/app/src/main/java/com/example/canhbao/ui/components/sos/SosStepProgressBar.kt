package com.example.canhbao.ui.components.sos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.canhbao.ui.theme.TrafficRed

@Composable
fun SosStepProgressBar(
    step: Int,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Tiến độ: $step/3",
                style = MaterialTheme.typography.labelLarge,
                color = TrafficRed
            )
            Text(
                text = if (step == 3) "Bước cuối" else "Tiếp theo: Bước ${step + 1}",
                style = MaterialTheme.typography.labelSmall
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        @Suppress("DEPRECATION")
        LinearProgressIndicator(
            progress = step / 3f,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(Color.LightGray, CircleShape),
            color = TrafficRed,
            trackColor = Color.LightGray.copy(alpha = 0.3f)
        )
    }
}