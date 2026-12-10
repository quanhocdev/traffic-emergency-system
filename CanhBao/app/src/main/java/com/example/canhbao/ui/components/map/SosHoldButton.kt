package com.example.canhbao.ui.components.map

import android.content.Context
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.canhbao.ui.theme.TrafficRed
import com.mapbox.geojson.Point
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BoxScope.SosHoldButton(
    lastUserLocation: Point?,
    onSosTriggered: (lat: Double, lng: Double) -> Unit,
    onTooShortRelease: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var isPressingSOS by remember { mutableStateOf(false) }
    var countdown by remember { mutableIntStateOf(5) }
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as android.os.Vibrator

    val sosScale by animateFloatAsState(
        targetValue = if (isPressingSOS) 2.5f else 1f,
        animationSpec = if (isPressingSOS) tween(5000, easing = LinearEasing) else tween(300),
        label = "SOSScale"
    )
    val sosBlurAlpha by animateFloatAsState(
        targetValue = if (isPressingSOS) 0.6f else 0f,
        animationSpec = tween(500),
        label = "BlurAlpha"
    )

    if (isPressingSOS) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = sosBlurAlpha))
                .zIndex(5f)
                .pointerInput(Unit) {}
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(6f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = countdown.toString(),
                modifier = Modifier.offset(y = (-100).dp),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 130.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.Red
                )
            )
        }
    }

    Box(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 100.dp)
            .size(80.dp)
            .scale(sosScale)
            .background(if (isPressingSOS) Color.Red else TrafficRed, CircleShape)
            .zIndex(7f)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressingSOS = true
                        countdown = 5
                        val timerJob = coroutineScope.launch {
                            for (i in 5 downTo 1) {
                                countdown = i
                                delay(1000)
                            }
                        }
                        val startTime = System.currentTimeMillis()
                        try {
                            val released = try {
                                awaitRelease()
                                true
                            } catch (_: Exception) {
                                false
                            }
                            val duration = System.currentTimeMillis() - startTime
                            timerJob.cancel()
                            if (released && duration >= 5000) {
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                    vibrator.vibrate(
                                        android.os.VibrationEffect.createOneShot(
                                            500,
                                            android.os.VibrationEffect.DEFAULT_AMPLITUDE
                                        )
                                    )
                                } else {
                                    @Suppress("DEPRECATION")
                                    vibrator.vibrate(500)
                                }
                                val lat = lastUserLocation?.latitude() ?: 0.0
                                val lng = lastUserLocation?.longitude() ?: 0.0
                                if (lat != 0.0) {
                                    onSosTriggered(lat, lng)
                                }
                            } else if (released) {
                                onTooShortRelease()
                            }
                        } finally {
                            isPressingSOS = false
                            countdown = 5
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isPressingSOS) "THẢ ĐỂ GỬI" else "SOS",
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (isPressingSOS) 10.sp else 18.sp
        )
    }
}