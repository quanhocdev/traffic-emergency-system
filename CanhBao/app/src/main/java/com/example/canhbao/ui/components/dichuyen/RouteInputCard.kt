package com.example.canhbao.ui.components.dichuyen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.canhbao.ui.theme.TrafficBlue
import com.example.canhbao.ui.theme.TrafficCancelRed
import com.google.android.gms.maps.model.LatLng

@Composable
fun RouteInputCard(
    startText: String,
    endText: String,
    onStartTextChange: (String) -> Unit,
    onEndTextChange: (String) -> Unit,
    onSearch: suspend (String) -> List<Pair<String, LatLng>>,
    onStartPlaceSelected: (LatLng, String) -> Unit,
    onEndPlaceSelected: (LatLng, String) -> Unit,
    onFocusStart: () -> Unit,
    onFocusEnd: () -> Unit,
    onUseCurrentLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.RadioButtonChecked,
                    contentDescription = null,
                    tint = TrafficBlue,
                    modifier = Modifier.size(16.dp)
                )
                Column(
                    modifier = Modifier
                        .width(1.dp)
                        .height(40.dp)
                        .background(Color.LightGray)
                ) {}
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = TrafficCancelRed,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                PlaceAutocompleteTextField(
                    label = "Điểm đi",
                    value = startText,
                    onValueChange = onStartTextChange,
                    onSearch = onSearch,
                    onPlaceSelected = onStartPlaceSelected,
                    modifier = Modifier.onFocusChanged {
                        if (it.isFocused) onFocusStart()
                    },
                    extraTrailingIcon = {
                        IconButton(onClick = onUseCurrentLocation) {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = "Vị trí của tôi",
                                tint = TrafficBlue
                            )
                        }
                    }
                )

                Spacer(Modifier.height(8.dp))

                PlaceAutocompleteTextField(
                    label = "Điểm đến",
                    value = endText,
                    onValueChange = onEndTextChange,
                    onSearch = onSearch,
                    onPlaceSelected = onEndPlaceSelected,
                    modifier = Modifier.onFocusChanged {
                        if (it.isFocused) onFocusEnd()
                    }
                )
            }
        }
    }
}