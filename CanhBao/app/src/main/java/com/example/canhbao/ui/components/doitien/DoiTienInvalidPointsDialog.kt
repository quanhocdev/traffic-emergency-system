package com.example.canhbao.ui.components.doitien

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun DoiTienInvalidPointsDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Số điểm không hợp lệ") },
        text = {
            Text("Vui lòng đảm bảo số điểm lớn hơn 100 và không vượt quá số dư tài khoản khả dụng của bạn.")
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Đã hiểu")
            }
        }
    )
}