package com.example.canhbao.ui.components.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.canhbao.ui.theme.TrafficStarGold
import com.example.canhbao.ui.theme.TrafficTextDark
import com.example.canhbao.ui.theme.TrafficVipBackground

@Composable
fun HomeProfileHeader(
    name: String?,
    email: String,
    photoUrl: String?,
    tenGoi: String?,
    modifier: Modifier = Modifier
) {
    val hasPackage = tenGoi != null

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp)
            .background(
                color = if (hasPackage) TrafficVipBackground else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(contentAlignment = Alignment.TopCenter) {
            AsyncImage(
                model = photoUrl ?: "https://via.placeholder.com/150",
                contentDescription = "Avatar",
                modifier = Modifier
                    .padding(top = 10.dp)
                    .size(70.dp)
                    .clip(CircleShape)
                    .border(
                        width = if (hasPackage) 3.dp else 1.dp,
                        color = if (hasPackage) TrafficStarGold else Color.LightGray,
                        shape = CircleShape
                    ),
                contentScale = ContentScale.Crop
            )

            if (hasPackage) {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = "Premium",
                    tint = TrafficStarGold,
                    modifier = Modifier
                        .size(30.dp)
                        .offset(y = (-8).dp)
                )
            }
        }

        Spacer(Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name ?: "Người dùng",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = TrafficTextDark
            )

            Text(
                text = email,
                fontSize = 13.sp,
                color = Color.Gray
            )

            if (hasPackage) {
                Surface(
                    color = TrafficStarGold,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    Text(
                        text = tenGoi?.uppercase() ?: "VIP",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }
    }
}