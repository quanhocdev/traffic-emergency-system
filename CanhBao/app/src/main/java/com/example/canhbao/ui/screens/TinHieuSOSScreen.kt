package com.example.canhbao.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.canhbao.ui.components.sos.SosConfirmStepCard
import com.example.canhbao.ui.components.sos.SosDescriptionStepCard
import com.example.canhbao.ui.components.sos.SosRecordStepCard
import com.example.canhbao.ui.components.sos.SosStepProgressBar
import com.example.canhbao.ui.components.sos.SosTopBar
import com.example.canhbao.ui.theme.TrafficBackground
import com.example.canhbao.viewmodel.tinhieu.TinHieuSOSViewModel
import java.io.File

@Composable
fun TinHieuSOSScreen(
    navController: NavController,
    viewModel: TinHieuSOSViewModel,
    lat: Double,
    lng: Double,
    userId: String
) {
    val context = LocalContext.current
    val step by viewModel.currentStep.collectAsState()

    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var isRecording by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(context, "Ứng dụng cần quyền Micro để ghi âm!", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            if (lat == 0.0 || lng == 0.0) {
                Toast.makeText(context, "Lỗi tọa độ!", Toast.LENGTH_LONG).show()
            } else {
                viewModel.guiSOS(context, lat, lng, bitmap) { success ->
                    if (success) {
                        Toast.makeText(
                            context,
                            "Đã gửi cứu hộ thành công!",
                            Toast.LENGTH_SHORT
                        ).show()
                        navController.popBackStack()
                    }
                }
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch()
        } else {
            Toast.makeText(
                context,
                "Ứng dụng cần quyền Camera để chụp ảnh cứu hộ!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.resetState()
    }

    DisposableEffect(Unit) {
        onDispose {
            recorder?.apply {
                try {
                    stop()
                } catch (_: Exception) {
                }
                release()
            }
            recorder = null
        }
    }

    Scaffold(
        topBar = {
            SosTopBar(onBack = { navController.popBackStack() })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(TrafficBackground)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SosStepProgressBar(step = step)

            Spacer(modifier = Modifier.height(32.dp))

            when (step) {
                1 -> {
                    SosRecordStepCard(
                        isRecording = isRecording,
                        onMicClick = {
                            if (ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) != PackageManager.PERMISSION_GRANTED
                            ) {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                return@SosRecordStepCard
                            }

                            if (!isRecording) {
                                try {
                                    val file = File(context.cacheDir, "sos_audio.m4a")
                                    recorder = MediaRecorder().apply {
                                        setAudioSource(MediaRecorder.AudioSource.MIC)
                                        setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                                        setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                                        setAudioSamplingRate(44100)
                                        setAudioEncodingBitRate(96000)
                                        setOutputFile(file.absolutePath)
                                        prepare()
                                        start()
                                    }
                                    viewModel.recordedFile = file
                                    isRecording = true
                                } catch (e: Exception) {
                                    Toast.makeText(
                                        context,
                                        "Lỗi Micro: ${e.localizedMessage}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            } else {
                                try {
                                    recorder?.stop()
                                    recorder?.release()
                                    recorder = null
                                    isRecording = false
                                    viewModel.nextStep()
                                } catch (_: Exception) {
                                    isRecording = false
                                }
                            }
                        },
                        onSkipClick = { viewModel.nextStep() }
                    )
                }

                2 -> {
                    SosDescriptionStepCard(
                        noteText = viewModel.noteText,
                        onNoteTextChange = { viewModel.noteText = it },
                        onNextClick = { viewModel.nextStep() }
                    )
                }

                3 -> {
                    SosConfirmStepCard(
                        isSubmitting = viewModel.isSubmitting,
                        statusText = viewModel.statusSOS,
                        onCaptureAndSendClick = {
                            val permissionCheck = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            )
                            if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
                                cameraLauncher.launch()
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Vị trí của bạn sẽ được gửi kèm theo yêu cầu này",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}