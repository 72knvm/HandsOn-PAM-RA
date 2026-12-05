package com.itera.pam.p11.laporkampus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FormLaporanScreen(
    selesai: () -> Unit = {},
    vm: FormLaporanViewModel = koinViewModel()
) {
    val state by vm.uiState.collectAsState()

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Form LaporKampus (Koin DI)")
        OutlinedTextField(
            value = state.judul,
            onValueChange = vm::ubahJudul,
            label = { Text("Judul") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.lokasi,
            onValueChange = vm::ubahLokasi,
            label = { Text("Lokasi") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                vm.kirim()
                selesai()
            },
            enabled = state.bisaKirim,
            modifier = Modifier.testTag("tombolKirim")
        ) {
            Text("Kirim")
        }
        state.pesan?.let { Text(it) }
    }
}
