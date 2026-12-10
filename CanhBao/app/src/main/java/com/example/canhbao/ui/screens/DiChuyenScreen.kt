package com.example.canhbao.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.canhbao.ui.components.dichuyen.DiChuyenTopBar
import com.example.canhbao.ui.components.dichuyen.RecentPlacesCard
import com.example.canhbao.ui.components.dichuyen.RouteInputCard
import com.example.canhbao.ui.components.dichuyen.StartNavigationButton
import com.example.canhbao.ui.components.dichuyen.VehicleSelectorSection
import com.example.canhbao.ui.theme.TrafficBackground
import com.example.canhbao.viewmodel.MapViewModel
import com.example.canhbao.viewmodel.helper.SearchViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.mapbox.geojson.Point
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun DiChuyenScreen(
    mapViewModel: MapViewModel,
    searchViewModel: SearchViewModel = viewModel(),
    navController: NavController
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    var startText by remember { mutableStateOf("") }
    var endText by remember { mutableStateOf("") }
    var activeField by remember { mutableIntStateOf(1) }
    var selectedVehicle by remember { mutableStateOf("Xe máy") }

    val recentHistory = remember {
        listOf(
            "Trường Đại học Bách Khoa",
            "Quận 1, TP.HCM",
            "Sân bay Tân Sơn Nhất"
        )
    }

    val performSearch: suspend (String) -> List<Pair<String, LatLng>> = { query ->
        searchViewModel.onSearchQueryChanged(query)
        searchViewModel.placeSuggestions.value.map { name ->
            val pt = searchViewModel.getPointForName(name) ?: Point.fromLngLat(0.0, 0.0)
            name to LatLng(pt.latitude(), pt.longitude())
        }
    }

    Scaffold(
        topBar = {
            DiChuyenTopBar(onBack = { navController.popBackStack() })
        },
        containerColor = TrafficBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            RouteInputCard(
                startText = startText,
                endText = endText,
                onStartTextChange = {
                    startText = it
                    searchViewModel.onSearchQueryChanged(it)
                },
                onEndTextChange = {
                    endText = it
                    searchViewModel.onSearchQueryChanged(it)
                },
                onSearch = performSearch,
                onStartPlaceSelected = { latLng, name ->
                    startText = name
                    mapViewModel.setStartPoint(
                        Point.fromLngLat(latLng.longitude, latLng.latitude),
                        name
                    )
                },
                onEndPlaceSelected = { latLng, name ->
                    endText = name
                    mapViewModel.setEndPoint(
                        Point.fromLngLat(latLng.longitude, latLng.latitude),
                        name
                    )
                },
                onFocusStart = { activeField = 1 },
                onFocusEnd = { activeField = 2 },
                onUseCurrentLocation = {
                    if (ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        scope.launch {
                            val loc = fusedLocationClient.lastLocation.await()
                            loc?.let {
                                val point = Point.fromLngLat(it.longitude, it.latitude)
                                startText = "Vị trí của tôi"
                                mapViewModel.setStartPoint(point, "Vị trí của tôi")
                            }
                        }
                    }
                }
            )

            Spacer(Modifier.height(24.dp))

            VehicleSelectorSection(
                selectedVehicle = selectedVehicle,
                onSelectVehicle = { selectedVehicle = it }
            )

            Spacer(Modifier.height(16.dp))

            RecentPlacesCard(
                recentHistory = recentHistory,
                onPlaceClick = { loc ->
                    searchViewModel.onSearchQueryChanged(loc)
                    val pt = searchViewModel.getPointForName(loc)
                    if (pt != null) {
                        if (activeField == 1) {
                            startText = loc
                            mapViewModel.setStartPoint(pt, loc)
                        } else {
                            endText = loc
                            mapViewModel.setEndPoint(pt, loc)
                        }
                    } else {
                        if (activeField == 1) startText = loc else endText = loc
                    }
                },
                modifier = Modifier.weight(1f)
            )

            StartNavigationButton(
                enabled = startText.isNotEmpty() && endText.isNotEmpty(),
                onClick = {
                    scope.launch {
                        mapViewModel.setTravelMode(selectedVehicle)
                        mapViewModel.getFreeDirections()
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}