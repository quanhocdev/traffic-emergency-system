package com.example.canhbao.ui.screens

import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.canhbao.ui.components.call.CallActionDock
import com.example.canhbao.ui.components.call.CallRippleAvatar
import com.example.canhbao.ui.components.call.CallStatusHeader
import com.example.canhbao.ui.theme.TrafficCallConnectedTop
import com.example.canhbao.ui.theme.TrafficCallDarkBg
import com.example.canhbao.ui.theme.TrafficCallDefaultTop
import com.example.canhbao.ui.theme.TrafficCallIncomingTop
import com.example.canhbao.viewmodel.call.WebRTCViewModel

@Composable
fun CallScreen(
    navController: NavController,
    webrtcViewModel: WebRTCViewModel
) {
    val context = LocalContext.current
    val callState by webrtcViewModel.callState.collectAsState()
    val callerName by webrtcViewModel.callerName.collectAsState()
    var isMicroMuted by remember { mutableStateOf(false) }

    val maThietBi = remember {
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    }

    DisposableEffect(callState) {
        var ringtone: Ringtone? = null

        if (callState == "INCOMING") {
            try {
                val ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ringtone = RingtoneManager.getRingtone(context, ringtoneUri)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ringtone?.isLooping = true
                }
                ringtone?.play()
                Log.d("CallSound", "Đang đổ chuông cuộc gọi khẩn cấp...")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        onDispose {
            if (ringtone?.isPlaying == true) {
                ringtone.stop()
                Log.w("CallSound", "Đã tắt chuông cuộc gọi.")
            }
        }
    }

    LaunchedEffect(callState) {
        if (callState == "IDLE") {
            navController.popBackStack()
        }
    }

    val backgroundBrush = remember(callState) {
        val baseColors = when (callState) {
            "INCOMING" -> listOf(TrafficCallIncomingTop, TrafficCallDarkBg)
            "CONNECTED" -> listOf(TrafficCallConnectedTop, TrafficCallDarkBg)
            else -> listOf(TrafficCallDefaultTop, TrafficCallDarkBg)
        }
        Brush.verticalGradient(baseColors)
    }

    Surface(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .padding(vertical = 60.dp, horizontal = 24.dp)
        ) {
            CallStatusHeader(
                callState = callState,
                callerName = callerName
            )

            CallRippleAvatar(callState = callState)

            CallActionDock(
                callState = callState,
                isMicroMuted = isMicroMuted,
                onToggleMic = {
                    isMicroMuted = !isMicroMuted
                    webrtcViewModel.toggleMic(isMicroMuted)
                },
                onAcceptCall = { webrtcViewModel.acceptCall(maThietBi) },
                onEndCall = { webrtcViewModel.endCall(maThietBi) }
            )
        }
    }
}