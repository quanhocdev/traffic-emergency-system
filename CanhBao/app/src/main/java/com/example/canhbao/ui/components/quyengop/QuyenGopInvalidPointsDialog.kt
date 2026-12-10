package com.example.canhbao.ui.components.quyengop

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun QuyenGopInvalidPointsDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Số điểm không hợp lệ") },
        text = {
            Text("Vui lòng đảm bảo số điểm quyên góp từ 10 điểm trở lên và không vượt quá số dư tài khoản của bạn.")
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Đã hiểu")
            }
        }
    )
}