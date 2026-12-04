package com.itera.pam.p5.laporkampus

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute

private data class TabMenu(val label: String, val rute: Any)

@Composable
fun LaporKampusNavApp() {
    val nav = rememberNavController()
    val daftarTab = listOf(
        TabMenu("Beranda", RuteBeranda),
        TabMenu("Asisten", RuteAsisten),
        TabMenu("Profil", RuteProfil)
    )
    val entry by nav.currentBackStackEntryAsState()
    val tujuan = entry?.destination

    Scaffold(
        bottomBar = {
            if (daftarTab.any { tujuan?.hasRoute(it.rute::class) == true }) {
                NavigationBar {
                    daftarTab.forEach { tab ->
                        NavigationBarItem(
                            selected = tujuan?.hasRoute(tab.rute::class) == true,
                            onClick = { pindahTab(nav, tab.rute) },
                            icon = { Text(tab.label.take(1)) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = RuteBeranda,
            modifier = Modifier.padding(padding)
        ) {
            composable<RuteBeranda> {
                LayarDaftarLaporan(
                    onKlikLaporan = { id -> nav.navigate(RuteDetail(id)) },
                    onTambah = { nav.navigate(RuteForm) }
                )
            }
            composable<RuteDetail> { backStackEntry ->
                val rute = backStackEntry.toRoute<RuteDetail>()
                val vm = viewModel(key = "detail_${rute.id}") { DetailViewModel(rute.id) }
                LayarDetailLaporan(vm = vm, onKembali = { nav.popBackStack() })
            }
            composable<RuteForm> {
                LayarFormLaporan(onBerhasilSimpan = { nav.popBackStack() })
            }
            composable<RuteAsisten> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Layar Asisten")
                }
            }
            composable<RuteProfil> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Layar Profil")
                }
            }
        }
    }
}

@Composable
fun LayarDaftarLaporan(
    onKlikLaporan: (Int) -> Unit,
    onTambah: () -> Unit
) {
    val daftar by PenyimpananLaporan.daftar.collectAsState()
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onTambah) { Text("+") }
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(daftar, key = { it.id }) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onKlikLaporan(item.id) }
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("[#${item.id}] ${item.judul}")
                        Text("${item.lokasi} • ${item.status}")
                    }
                }
            }
        }
    }
}

@Composable
fun LayarFormLaporan(onBerhasilSimpan: () -> Unit) {
    var judul by remember { mutableStateOf("") }
    var lokasi by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var selesai by remember { mutableStateOf(false) }

    LaunchedEffect(selesai) {
        if (selesai) {
            onBerhasilSimpan()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(value = judul, onValueChange = { judul = it }, label = { Text("Judul") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = lokasi, onValueChange = { lokasi = it }, label = { Text("Lokasi") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = deskripsi, onValueChange = { deskripsi = it }, label = { Text("Deskripsi") }, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = {
                PenyimpananLaporan.tambah(judul, lokasi, deskripsi)
                selesai = true
            },
            enabled = judul.trim().length >= 3 && lokasi.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Kirim Laporan")
        }
    }
}

@Composable
fun LayarDetailLaporan(
    vm: DetailViewModel,
    onKembali: () -> Unit
) {
    val state by vm.uiState.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (val s = state) {
            DetailUiState.Memuat -> CircularProgressIndicator()
            DetailUiState.TidakDitemukan -> {
                Text("Laporan tidak ditemukan")
                Button(onClick = onKembali) { Text("< Kembali") }
            }
            is DetailUiState.Berhasil -> {
                Text("[#${s.laporan.id}] ${s.laporan.judul}")
                Text("Lokasi: ${s.laporan.lokasi}")
                Text("Status: ${s.laporan.status}")
                Text(s.laporan.deskripsi)
                Button(onClick = {
                    PenyimpananLaporan.ubahStatus(s.laporan.id, StatusLaporan.Selesai)
                }) {
                    Text("Tandai Selesai")
                }
                Button(onClick = onKembali) { Text("< Kembali") }
            }
        }
    }
}
