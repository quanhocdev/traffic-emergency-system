package com.example.canhbao.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.canhbao.data.model.info.camera.CameraMapDto
import com.example.canhbao.data.model.info.truso.TruSoMapDto
import com.example.canhbao.data.model.suco.baocao.UserSuCoDetailResponseDTO
import com.example.canhbao.data.network.SocketClientProvider
import com.example.canhbao.ui.components.map.MapBottomBar
import com.example.canhbao.ui.components.map.MapFloatingControls
import com.example.canhbao.ui.components.map.MapSearchHeader
import com.example.canhbao.ui.components.map.MarkerDetailBottomSheet
import com.example.canhbao.ui.components.map.RouteInfoUI
import com.example.canhbao.ui.components.map.SosHoldButton
import com.example.canhbao.ui.components.map.SosResponseBanner
import com.example.canhbao.ui.components.map.createCirclePoints
import com.example.canhbao.viewmodel.MapViewModel
import com.example.canhbao.viewmodel.call.WebRTCViewModel
import com.example.canhbao.viewmodel.camera.CameraViewModel
import com.example.canhbao.viewmodel.helper.AlertViewModel
import com.example.canhbao.viewmodel.helper.SearchViewModel
import com.example.canhbao.viewmodel.tinhieu.SOSViewModel
import com.example.canhbao.viewmodel.truso.TruSoViewModel
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.MapView
import com.mapbox.maps.Style
import com.mapbox.maps.plugin.animation.MapAnimationOptions
import com.mapbox.maps.plugin.animation.camera
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.OnPointAnnotationClickListener
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.PolygonAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.PolygonAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.PolylineAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.PolylineAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.createPointAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.createPolygonAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.createPolylineAnnotationManager
import com.mapbox.maps.plugin.gestures.addOnMapClickListener
import com.mapbox.maps.plugin.locationcomponent.OnIndicatorBearingChangedListener
import com.mapbox.maps.plugin.locationcomponent.OnIndicatorPositionChangedListener
import com.mapbox.maps.plugin.locationcomponent.location
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun MapScreen(
    navController: NavController,
    mapViewModel: MapViewModel,
    truSoViewModel: TruSoViewModel,
    cameraViewModel: CameraViewModel,
    webrtcViewModel: WebRTCViewModel,
    alertViewModel: AlertViewModel = viewModel(),
    searchViewModel: SearchViewModel = viewModel(),
    sosViewModel: SOSViewModel = viewModel(),
    isLoggedIn: Boolean,
    onReportClick: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()

    val callState by webrtcViewModel.callState.collectAsState()
    val maThietBi = remember {
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    }
    val mapView = remember { MapView(context) }
    var lastUserLocation by remember { mutableStateOf<Point?>(null) }

    var showBottomSheet by remember { mutableStateOf(false) }
    var selectedMarkerType by remember { mutableStateOf("") }
    var selectedSuCoDetail by remember { mutableStateOf<UserSuCoDetailResponseDTO?>(null) }
    var selectedTruSo by remember { mutableStateOf<TruSoMapDto?>(null) }
    var selectedCamera by remember { mutableStateOf<CameraMapDto?>(null) }

    val routePoints by mapViewModel.routePoints.collectAsState()
    val distance by mapViewModel.routeDistance.collectAsState()
    val duration by mapViewModel.routeDuration.collectAsState()
    val mode by mapViewModel.travelMode.collectAsState()
    val allRoutes by mapViewModel.allRoutes.collectAsState()
    val selectedIndex by mapViewModel.selectedRouteIndex.collectAsState()
    val suCoWithIcons by mapViewModel.suCoWithIcons.collectAsState()
    val suCoList by mapViewModel.suCoList.collectAsState()
    val showSuCo by mapViewModel.showSuCo.collectAsState()

    val truSoWithIcons by truSoViewModel.truSoWithIcons.collectAsState()
    val showTruSo by truSoViewModel.showTruSo.collectAsState()

    val cameraWithIcons by cameraViewModel.cameraWithIcons.collectAsState()
    val showCamera by cameraViewModel.showCamera.collectAsState()

    val suggestions by searchViewModel.placeSuggestions.collectAsState()
    var searchText by remember { mutableStateOf("") }

    val sosMessage by sosViewModel.sosResponse.collectAsState()
    val handlingTruSoId by sosViewModel.currentHandlingTruSoId.collectAsState()
    val isSoundOn by alertViewModel.isSoundEnabled.collectAsState()

    var showRangeCircle by remember { mutableStateOf(true) }
    var userHeading by remember { mutableFloatStateOf(0f) }

    val modeIcon = when (mode) {
        "Xe máy" -> Icons.Default.DirectionsBike
        "Ô tô" -> Icons.Default.DirectionsCar
        else -> Icons.Default.DirectionsWalk
    }

    var bearingListener by remember { mutableStateOf<OnIndicatorBearingChangedListener?>(null) }
    var polygonManager: PolygonAnnotationManager? by remember { mutableStateOf(null) }
    var pointManager: PointAnnotationManager? by remember { mutableStateOf(null) }
    var polylineManager: PolylineAnnotationManager? by remember { mutableStateOf(null) }
    var truSoManager: PointAnnotationManager? by remember { mutableStateOf(null) }
    var cameraManager: PointAnnotationManager? by remember { mutableStateOf(null) }

    val tts = remember {
        TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                println("TTS: Khởi tạo thành công!")
            }
        }
    }

    LaunchedEffect(tts) {
        tts.language = Locale("vi", "VN")
        alertViewModel.ttsCommand.collect { message ->
            tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "MessageID")
        }
    }

    LaunchedEffect(callState) {
        if (callState == "INCOMING") {
            navController.navigate("call_screen")
        }
    }

    LaunchedEffect(Unit) {
        mapViewModel.loadSuCoForMap(context)
        truSoViewModel.loadTruSoData()
        cameraViewModel.loadCameraData()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val audioGranted = permissions[Manifest.permission.RECORD_AUDIO] ?: false
        if (!audioGranted) {
            Toast.makeText(context, "Bạn cần cấp quyền Micro để đàm thoại!", Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
    }

    val positionListener = remember(suCoList) {
        OnIndicatorPositionChangedListener { point ->
            lastUserLocation = point
            alertViewModel.checkProximityAndAlert(point, suCoList)
        }
    }

    LaunchedEffect(lastUserLocation, showRangeCircle) {
        val manager = polygonManager ?: return@LaunchedEffect
        manager.deleteAll()
        if (showRangeCircle && lastUserLocation != null) {
            val circlePoints = createCirclePoints(lastUserLocation!!, 100.0)
            val polygonOptions = PolygonAnnotationOptions()
                .withPoints(listOf(circlePoints))
                .withFillColor("#4285F4")
                .withFillOpacity(0.15)
                .withFillOutlineColor("#4285F4")
            manager.create(polygonOptions)
        }
    }

    LaunchedEffect(suCoWithIcons, pointManager, showSuCo) {
        val manager = pointManager ?: return@LaunchedEffect
        try {
            manager.deleteAll()
            if (showSuCo && suCoWithIcons.isNotEmpty()) {
                val labeledOptions = suCoWithIcons.map { (suCo, bmp) ->
                    PointAnnotationOptions()
                        .withPoint(Point.fromLngLat(suCo.kinhDo, suCo.viDo))
                        .withIconImage(bmp)
                        .withIconSize(1.0)
                        .withTextField("Sự cố #${suCo.id}")
                        .withTextOffset(listOf(0.0, 2.3))
                        .withTextColor(android.graphics.Color.RED)
                        .withTextSize(11.0)
                        .withTextHaloColor(android.graphics.Color.WHITE)
                        .withTextHaloWidth(2.0)
                }
                manager.create(labeledOptions)
            }
            mapView.invalidate()
        } catch (e: Exception) {
            Log.e("MAP_ERROR", "Lỗi khi cập nhật Marker: ${e.message}")
        }
    }

    LaunchedEffect(truSoWithIcons, truSoManager, showTruSo) {
        val manager = truSoManager ?: return@LaunchedEffect
        manager.deleteAll()
        if (showTruSo) {
            val options = truSoWithIcons.map { (ts, bmp) ->
                PointAnnotationOptions()
                    .withPoint(Point.fromLngLat(ts.kinhDo, ts.viDo))
                    .withIconImage(bmp)
                    .withIconSize(1.0)
                    .withTextField(ts.tenTruSo)
                    .withTextOffset(listOf(0.0, 2.0))
                    .withTextColor(android.graphics.Color.rgb(0, 82, 204))
                    .withTextSize(12.0)
                    .withTextHaloColor(android.graphics.Color.WHITE)
                    .withTextHaloWidth(2.0)
            }
            manager.create(options)
        }
    }

    LaunchedEffect(cameraWithIcons, cameraManager, showCamera) {
        val manager = cameraManager ?: return@LaunchedEffect
        manager.deleteAll()
        if (showCamera) {
            val options = cameraWithIcons.map { (cam, bmp) ->
                PointAnnotationOptions()
                    .withPoint(Point.fromLngLat(cam.kinhDo, cam.viDo))
                    .withIconImage(bmp)
                    .withIconSize(1.0)
                    .withTextField(cam.tenCamera)
                    .withTextSize(10.0)
                    .withTextOffset(listOf(0.0, 2.0))
                    .withTextColor(android.graphics.Color.DKGRAY)
                    .withTextHaloColor(android.graphics.Color.WHITE)
                    .withTextHaloWidth(1.5)
            }
            manager.create(options)
            mapView.invalidate()
        }
    }

    LaunchedEffect(allRoutes, selectedIndex) {
        polylineManager?.deleteAll()
        allRoutes.forEachIndexed { idx, pts ->
            val color = if (idx == selectedIndex) "#4285F4" else "#888888"
            polylineManager?.create(
                PolylineAnnotationOptions()
                    .withPoints(pts)
                    .withLineColor(color)
                    .withLineWidth(5.0)
            )
        }
    }

    DisposableEffect(mapView) {
        val map = mapView
        onDispose {
            map.location.removeOnIndicatorPositionChangedListener(positionListener)
            bearingListener?.let {
                map.location.removeOnIndicatorBearingChangedListener(it)
            }
            map.location.updateSettings {
                enabled = false
            }
            map.onStop()
            map.onDestroy()
            Log.d("GPS_DEBUG", "Đã cleanup Mapbox location")
        }
    }

    Scaffold(
        bottomBar = {
            MapBottomBar(
                isLoggedIn = isLoggedIn,
                onReportClick = {
                    if (isLoggedIn) {
                        onReportClick()
                    } else {
                        Toast.makeText(context, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show()
                    }
                },
                onProfileClick = { navController.navigate("home") }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { _: Context ->
                    mapView.apply {
                        mapboxMap.setCamera(
                            CameraOptions.Builder()
                                .center(Point.fromLngLat(106.6297, 10.8231))
                                .zoom(12.0)
                                .build()
                        )
                        mapboxMap.loadStyleUri(Style.MAPBOX_STREETS) {
                            mapboxMap.addOnMapClickListener {
                                focusManager.clearFocus()
                                true
                            }
                            pointManager = annotations.createPointAnnotationManager()
                            polylineManager = annotations.createPolylineAnnotationManager()
                            truSoManager = annotations.createPointAnnotationManager()
                            cameraManager = annotations.createPointAnnotationManager()
                            polygonManager = annotations.createPolygonAnnotationManager()

                            pointManager?.addClickListener(
                                OnPointAnnotationClickListener { annotation ->
                                    suCoWithIcons.find {
                                        it.first.kinhDo == annotation.point.longitude() &&
                                                it.first.viDo == annotation.point.latitude()
                                    }?.first?.let { mapSuCo ->
                                        val foundSuCo = suCoList.find { it.id == mapSuCo.id } ?: mapSuCo
                                        selectedSuCoDetail = UserSuCoDetailResponseDTO(
                                            id = foundSuCo.id,
                                            viDo = foundSuCo.viDo,
                                            kinhDo = foundSuCo.kinhDo,
                                            moTa = "Không có mô tả chi tiết",
                                            tenLoai = "Sự cố giao thông",
                                            iconUrl = foundSuCo.iconUrl,
                                            trangThaiXuLy = foundSuCo.trangThaiXuLy,
                                            mucDoNghiemTrong = foundSuCo.mucDoSuCo,
                                            hinhAnhUrl = null,
                                            doTinCay = null,
                                            tenNguoiBao = null,
                                            diaChi = null,
                                            thoiGianTao = null
                                        )
                                        selectedMarkerType = "SU_CO"
                                        showBottomSheet = true
                                    }
                                    true
                                }
                            )

                            truSoManager?.addClickListener(
                                OnPointAnnotationClickListener { annotation ->
                                    truSoWithIcons.find {
                                        it.first.kinhDo == annotation.point.longitude() &&
                                                it.first.viDo == annotation.point.latitude()
                                    }?.first?.let { item ->
                                        selectedTruSo = item
                                        selectedMarkerType = "TRU_SO"
                                        showBottomSheet = true
                                    }
                                    true
                                }
                            )

                            cameraManager?.addClickListener(
                                OnPointAnnotationClickListener { annotation ->
                                    cameraWithIcons.find {
                                        it.first.kinhDo == annotation.point.longitude() &&
                                                it.first.viDo == annotation.point.latitude()
                                    }?.first?.let { item ->
                                        selectedCamera = item
                                        selectedMarkerType = "CAMERA"
                                        showBottomSheet = true
                                    }
                                    true
                                }
                            )
                        }

                        if (ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                        ) {
                            location.updateSettings {
                                enabled = true
                                pulsingEnabled = true
                            }

                            val listener = OnIndicatorBearingChangedListener { bearing ->
                                userHeading = bearing.toFloat()
                            }
                            bearingListener = listener
                            location.addOnIndicatorBearingChangedListener(listener)
                            location.addOnIndicatorPositionChangedListener(positionListener)
                        }
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                if (routePoints.isEmpty()) {
                    MapSearchHeader(
                        searchText = searchText,
                        onSearchTextChange = {
                            searchText = it
                            searchViewModel.onSearchQueryChanged(it)
                        },
                        suggestions = suggestions,
                        onSuggestionSelected = { name ->
                            searchViewModel.getPointForName(name)?.let { pt ->
                                mapView.camera.easeTo(
                                    CameraOptions.Builder().center(pt).zoom(15.0).build(),
                                    MapAnimationOptions.mapAnimationOptions { duration(1200) }
                                )
                            }
                            focusManager.clearFocus()
                        },
                        onMyLocationClick = {
                            lastUserLocation?.let { currentPoint ->
                                mapView.camera.easeTo(
                                    CameraOptions.Builder().center(currentPoint).zoom(16.0).build(),
                                    MapAnimationOptions.mapAnimationOptions { duration(1000) }
                                )
                            } ?: Toast.makeText(context, "Đang chờ GPS...", Toast.LENGTH_SHORT).show()
                        },
                        showSuCo = showSuCo,
                        onToggleSuCo = { mapViewModel.toggleFilter("SU_CO") },
                        showTruSo = showTruSo,
                        onToggleTruSo = { truSoViewModel.toggleFilter() },
                        showCamera = showCamera,
                        onToggleCamera = { cameraViewModel.toggleFilter() }
                    )
                }
            }

            MapFloatingControls(
                showRangeCircle = showRangeCircle,
                onToggleRangeCircle = { showRangeCircle = !showRangeCircle },
                isSoundOn = isSoundOn,
                onToggleSound = { alertViewModel.toggleSound() },
                onDirectionsClick = { navController.navigate("di_chuyen") },
                modifier = Modifier.align(Alignment.BottomEnd)
            )

            if (routePoints.isNotEmpty()) {
                RouteInfoUI(
                    mode = mode,
                    icon = modeIcon,
                    duration = duration,
                    distance = distance,
                    onBack = { mapViewModel.clearRoute() },
                    onStartNav = {}
                )
            }

            sosMessage?.let { message ->
                SosResponseBanner(
                    message = message,
                    handlingTruSoId = handlingTruSoId,
                    callState = callState,
                    onCallTruSo = { rawId ->
                        val targetId = if (rawId.startsWith("TRU_SO_")) rawId else "TRU_SO_$rawId"
                        if (SocketClientProvider.stompClient.isConnected) {
                            webrtcViewModel.startCall(targetId = targetId, myId = maThietBi)
                        } else {
                            Toast.makeText(
                                context,
                                "Kết nối máy chủ bận, hãy thử lại",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    onDismiss = {
                        webrtcViewModel.endCall(maThietBi)
                        sosViewModel.clear()
                    },
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }

            SosHoldButton(
                lastUserLocation = lastUserLocation,
                onSosTriggered = { lat, lng ->
                    navController.navigate("tin_hieu_sos/$lat/$lng")
                },
                onTooShortRelease = {
                    Toast.makeText(context, "Giữ thêm một chút nữa!", Toast.LENGTH_SHORT).show()
                }
            )

            if (showBottomSheet) {
                MarkerDetailBottomSheet(
                    markerType = selectedMarkerType,
                    suCoDetail = selectedSuCoDetail,
                    truSo = selectedTruSo,
                    camera = selectedCamera,
                    onDismiss = { showBottomSheet = false },
                    onNavigateToSuCo = { targetPoint, label ->
                        mapViewModel.setEndPoint(targetPoint, label)
                        coroutineScope.launch {
                            mapViewModel.getFreeDirections()
                        }
                    },
                    onCallTruSo = { truSo ->
                        if (SocketClientProvider.stompClient.isConnected) {
                            webrtcViewModel.startCall("TRU_SO_${truSo.id}", maThietBi)
                        } else {
                            Toast.makeText(context, "Mất kết nối máy chủ", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onNavigateToTruSo = { truSo ->
                        mapViewModel.setEndPoint(
                            Point.fromLngLat(truSo.kinhDo, truSo.viDo),
                            truSo.tenTruSo
                        )
                        coroutineScope.launch {
                            mapViewModel.getFreeDirections()
                        }
                    },
                    onWatchCameraLive = { camera ->
                        webrtcViewModel.startCall(
                            targetId = "CAMERA_${camera.id}",
                            myId = maThietBi
                        )
                    }
                )
            }
        }
    }
}