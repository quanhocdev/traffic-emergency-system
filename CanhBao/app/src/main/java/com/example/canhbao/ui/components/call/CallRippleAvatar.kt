package com.example.canhbao.ui.components.call

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.canhbao.ui.theme.TrafficActiveGreen
import com.example.canhbao.ui.theme.TrafficCallAvatarSurface
import com.example.canhbao.ui.theme.TrafficCallIncomingAmber

@Composable
fun CallRippleAvatar(
    callState: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "Ripple")
    val rippleScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RippleScale"
    )
    val rippleAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RippleAlpha"
    )

    val waveColor = if (callState == "INCOMING") TrafficCallIncomingAmber else TrafficActiveGreen

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(240.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .scale(rippleScale)
                .background(
                    color = waveColor.copy(alpha = rippleAlpha),
                    shape = CircleShape
                )
        )

        if (callState == "INCOMING") {
            val rippleScale2 by infiniteTransition.animateFloat(
                initialValue = 1f,
                targetValue = 1.5f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1500, delayMillis = 400, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "RippleScale2"
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(rippleScale2)
                    .background(
                        color = TrafficCallIncomingAmber.copy(alpha = rippleAlpha),
                        shape = CircleShape
                    )
            )
        }

        Box(
            modifier = Modifier
                .size(130.dp)
                .background(TrafficCallAvatarSurface, CircleShape)
                .border(3.dp, Color.White.copy(alpha = 0.8f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Business,
                contentDescription = "Trụ sở",
                tint = Color.White,
                modifier = Modifier.size(60.dp)
            )
        }
    }
}