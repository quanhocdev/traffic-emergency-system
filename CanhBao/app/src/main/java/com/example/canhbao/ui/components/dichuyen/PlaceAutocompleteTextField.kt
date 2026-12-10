package com.example.canhbao.ui.components.dichuyen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.canhbao.ui.theme.TrafficBlue
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PlaceAutocompleteTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    onSearch: suspend (String) -> List<Pair<String, LatLng>>,
    onPlaceSelected: (LatLng, String) -> Unit,
    modifier: Modifier = Modifier,
    extraTrailingIcon: @Composable (() -> Unit)? = null
) {
    var suggestions by remember { mutableStateOf<List<Pair<String, LatLng>>>(emptyList()) }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    Column(modifier = modifier) {
        TextField(
            value = value,
            onValueChange = {
                onValueChange(it)
                scope.launch {
                    delay(400)
                    if (it.length > 2) {
                        suggestions = onSearch(it)
                    } else {
                        suggestions = emptyList()
                    }
                }
            },
            placeholder = { Text(label, color = Color.Gray, fontSize = 14.sp) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (value.isNotEmpty()) {
                        IconButton(onClick = {
                            onValueChange("")
                            suggestions = emptyList()
                            focusManager.clearFocus()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Xóa",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    extraTrailingIcon?.invoke()
                }
            }
        )

        if (suggestions.isNotEmpty()) {
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .heightIn(max = 250.dp)
                    .zIndex(100f),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(12.dp)
            ) {
                LazyColumn {
                    items(suggestions, key = { "${it.first}_${it.second.latitude}_${it.second.longitude}" }) { (name, latLng) ->
                        ListItem(
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = TrafficBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            headlineContent = {
                                Text(
                                    text = name,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )
                            },
                            modifier = Modifier.clickable {
                                onPlaceSelected(latLng, name)
                                suggestions = emptyList()
                                focusManager.clearFocus()
                            }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            thickness = 0.5.dp,
                            color = Color.LightGray.copy(0.5f)
                        )
                    }
                }
            }
        }
    }
}