package com.example.canhbao.ui.components.map

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canhbao.ui.theme.TrafficGoogleBlue
import com.example.canhbao.ui.theme.TrafficTruSoBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapSearchHeader(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    suggestions: List<String>,
    onSuggestionSelected: (String) -> Unit,
    onMyLocationClick: () -> Unit,
    showSuCo: Boolean,
    onToggleSuCo: () -> Unit,
    showTruSo: Boolean,
    onToggleTruSo: () -> Unit,
    showCamera: Boolean,
    onToggleCamera: () -> Unit,
    modifier: Modifier = Modifier
) {
    var active by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SearchBar(
                    query = searchText,
                    onQueryChange = onSearchTextChange,
                    onSearch = {
                        active = false
                        onSuggestionSelected(searchText)
                    },
                    active = active,
                    onActiveChange = { active = it },
                    placeholder = { Text("Tìm kiếm vị trí, sự cố...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchText.isNotEmpty()) {
                            IconButton(onClick = { onSearchTextChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = null)
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    suggestions.forEach { suggestion ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onTap = {
                                            onSearchTextChange(suggestion)
                                            onSuggestionSelected(suggestion)
                                            active = false
                                        }
                                    )
                                }
                                .padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Place,
                                contentDescription = null,
                                tint = Color.Gray
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(text = suggestion)
                        }
                    }
                }

                if (!active) {
                    Spacer(modifier = Modifier.width(8.dp))
                    FloatingActionButton(
                        onClick = onMyLocationClick,
                        containerColor = Color.White,
                        contentColor = TrafficGoogleBlue,
                        shape = CircleShape,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "Vị trí của tôi"
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                modifier = Modifier.weight(1f),
                selected = showSuCo,
                onClick = onToggleSuCo,
                label = { Text("Sự cố", fontSize = 11.sp, maxLines = 1) },
                leadingIcon = {
                    Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.White,
                    labelColor = Color.Red,
                    iconColor = Color.Red,
                    selectedContainerColor = Color.Red,
                    selectedLabelColor = Color.White
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = showSuCo,
                    borderColor = Color.Red,
                    borderWidth = 1.dp
                )
            )

            FilterChip(
                modifier = Modifier.weight(1f),
                selected = showTruSo,
                onClick = onToggleTruSo,
                label = { Text("Trụ sở", fontSize = 11.sp, maxLines = 1) },
                leadingIcon = {
                    Icon(Icons.Default.Business, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.White,
                    labelColor = TrafficTruSoBlue,
                    iconColor = TrafficTruSoBlue,
                    selectedContainerColor = TrafficTruSoBlue,
                    selectedLabelColor = Color.White
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = showTruSo,
                    borderColor = TrafficTruSoBlue,
                    borderWidth = 1.dp
                )
            )

            FilterChip(
                modifier = Modifier.weight(1f),
                selected = showCamera,
                onClick = onToggleCamera,
                label = { Text("Camera", fontSize = 11.sp, maxLines = 1) },
                leadingIcon = {
                    Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.White,
                    labelColor = Color.Black,
                    iconColor = Color.Black,
                    selectedContainerColor = Color.Black,
                    selectedLabelColor = Color.White
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = showCamera,
                    borderColor = Color.Black,
                    borderWidth = 1.dp
                )
            )
        }
    }
}