package com.example.canhbao.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.canhbao.ui.components.baocao.BaoCaoCaptureBox
import com.example.canhbao.ui.components.baocao.BaoCaoLoaiSuCoSelector
import com.example.canhbao.ui.components.baocao.BaoCaoLocationCard
import com.example.canhbao.ui.components.baocao.BaoCaoSubmitBar
import com.example.canhbao.ui.components.baocao.BaoCaoTopBar
import com.example.canhbao.ui.theme.TrafficBackground
import com.example.canhbao.ui.theme.TrafficGreen
import com.example.canhbao.ui.theme.TrafficRed
import com.example.canhbao.viewmodel.suco.BaoCaoSuCoViewModel
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.delay
import com.example.canhbao.ui.screens.CameraXScreen

@Composable
fun BaoCaoSuCoScreen(
    viewModel: BaoCaoSuCoViewModel = viewModel(),
    navController: NavController,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var moTa by remember { mutableStateOf("") }
    var showCamera by remember { mutableStateOf(false) }

    var lat by remember { mutableStateOf<Double?>(null) }
    var lng by remember { mutableStateOf<Double?>(null) }
    val fusedLocationClient = remember(context) {
        LocationServices.getFusedLocationProviderClient(context)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showCamera = true
        } else {
            Toast.makeText(context, "Cần quyền Camera", Toast.LENGTH_SHORT).show()
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                loc?.let {
                    lat = it.latitude
                    lng = it.longitude
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                loc?.let {
                    lat = it.latitude
                    lng = it.longitude
                }
            }
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    LaunchedEffect(viewModel.uploadStatus) {
        if (viewModel.uploadStatus.contains("AI_APPROVED")) {
            Toast.makeText(context, "Gửi báo cáo thành công!", Toast.LENGTH_SHORT).show()
            delay(800)
            navController.navigate("lich_su") {
                popUpTo("bao_cao_su_co") { inclusive = true }
            }
        }
    }

    if (showCamera) {
        CameraXScreen(
            onImageCaptured = { bitmap ->
                capturedBitmap = bitmap
                Handler(Looper.getMainLooper()).postDelayed({ showCamera = false }, 300)
            },
            onError = { showCamera = false }
        )
        return
    }

    Scaffold(
        topBar = {
            BaoCaoTopBar(onBack = onBack)
        },
        bottomBar = {
            BaoCaoSubmitBar(
                isSubmitting = viewModel.uploadStatus.contains("Đang"),
                onSubmitClick = {
                    if (capturedBitmap == null || lat == null || lng == null || viewModel.selectedLoaiSuCo == null) {
                        Toast.makeText(
                            context,
                            "Thiếu ảnh, vị trí hoặc loại sự cố!",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        viewModel.guiBaoCao(capturedBitmap!!, moTa, lat!!, lng!!)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(TrafficBackground)
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            BaoCaoCaptureBox(
                capturedBitmap = capturedBitmap,
                onClickCapture = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        showCamera = true
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }
            )

            Spacer(Modifier.height(24.dp))

            BaoCaoLocationCard(lat = lat, lng = lng)

            Spacer(Modifier.height(24.dp))

            BaoCaoLoaiSuCoSelector(
                items = viewModel.listLoaiSuCo,
                selectedItem = viewModel.selectedLoaiSuCo,
                itemName = { it.ten },
                itemIconUrl = { it.iconUrl },
                onSelectItem = { viewModel.onLoaiSuCoSelected(it) }
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = "MÔ TẢ CHI TIẾT",
                fontWeight = FontWeight.Black,
                color = Color.Gray,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = moTa,
                onValueChange = { moTa = it },
                placeholder = { Text("Mô tả thêm về tình trạng...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TrafficRed,
                    unfocusedBorderColor = Color.LightGray,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                ),
                minLines = 4
            )

            if (viewModel.uploadStatus.isNotEmpty()) {
                Text(
                    text = viewModel.uploadStatus,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    textAlign = TextAlign.Center,
                    color = if (viewModel.uploadStatus.contains("thành công")) {
                        TrafficGreen
                    } else {
                        Color.Red
                    },
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}