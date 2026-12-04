package com.itera.pam.p5.laporkampus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface DetailUiState {
    data object Memuat : DetailUiState
    data class Berhasil(val laporan: Laporan) : DetailUiState
    data object TidakDitemukan : DetailUiState
}

class DetailViewModel(
    idLaporan: Int,
    daftarFlow: StateFlow<List<Laporan>> = PenyimpananLaporan.daftar
) : ViewModel() {
    val uiState: StateFlow<DetailUiState> = daftarFlow
        .map { daftar ->
            val item = daftar.find { it.id == idLaporan }
            if (item != null) DetailUiState.Berhasil(item) else DetailUiState.TidakDitemukan
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DetailUiState.Memuat
        )
}
