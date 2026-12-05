package com.itera.pam.p9.latihan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p9.getPlatformName
import com.itera.pam.p9.vibrate

// Hands-on 1: expect/actual Lanjutan — Getar Perangkat

@Composable
fun Handson1Screen() {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Hands-on 1: Getar Perangkat (expect/actual)")
        Text("Platform saat ini: ${getPlatformName()}")
        Button(onClick = { vibrate() }) {
            Text("Getar!")
        }
        Text("Android & iOS bergetar sungguhan (200 ms / haptic); Desktop hanya mencetak log ke console.")
    }
}
