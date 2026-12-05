package com.itera.pam.p9.latihan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p9.hasCameraPermission

// Hands-on 2: Permission Check (Platform-Aware)

@Composable
fun Handson2Screen() {
    var izinDiberikan by remember { mutableStateOf(hasCameraPermission()) }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Hands-on 2: Permission Check")
        Text(
            if (izinDiberikan) {
                "Status izin kamera: Diizinkan — fitur kamera siap digunakan."
            } else {
                "Status izin kamera: Ditolak — fitur kamera tidak aktif, form tetap dapat dikirim tanpa foto."
            }
        )
        Button(onClick = { izinDiberikan = hasCameraPermission() }) {
            Text("Periksa Ulang Izin")
        }
    }
}
