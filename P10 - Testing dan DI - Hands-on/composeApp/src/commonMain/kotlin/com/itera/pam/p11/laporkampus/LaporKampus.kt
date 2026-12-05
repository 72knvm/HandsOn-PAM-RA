package com.itera.pam.p11.laporkampus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class Laporan(
    val id: Int = 0,
    val judul: String,
    val lokasi: String
)

interface Sumber<T> {
    suspend fun semua(): List<T>
    suspend fun kirim(baru: T): T
}

class SumberLaporanPalsu : Sumber<Laporan> {
    private val daftar = mutableListOf(
        Laporan(id = 1, judul = "AC bocor", lokasi = "GKU 1 R201"),
        Laporan(id = 2, judul = "Lampu berkedip", lokasi = "Labtek 3")
    )

    override suspend fun semua(): List<Laporan> = daftar.toList()

    override suspend fun kirim(baru: Laporan): Laporan {
        val hasil = baru.copy(id = daftar.size + 1)
        daftar += hasil
        return hasil
    }
}

data class FormLaporanUiState(
    val judul: String = "",
    val lokasi: String = "",
    val sedangMengirim: Boolean = false,
    val pesan: String? = null
) {
    val bisaKirim: Boolean
        get() = judul.isNotBlank() && lokasi.isNotBlank() && !sedangMengirim
}

fun ringkasJudul(teks: String, maksPanjang: Int = 40): String =
    teks.trim().take(maksPanjang)

class FormLaporanViewModel(
    private val sumber: Sumber<Laporan>
) : ViewModel() {

    private val _uiState = MutableStateFlow(FormLaporanUiState())
    val uiState: StateFlow<FormLaporanUiState> = _uiState.asStateFlow()

    fun ubahJudul(nilai: String) {
        _uiState.update { it.copy(judul = nilai, pesan = null) }
    }

    fun ubahLokasi(nilai: String) {
        _uiState.update { it.copy(lokasi = nilai, pesan = null) }
    }

    fun kirim() {
        val sekarang = _uiState.value
        if (!sekarang.bisaKirim) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMengirim = true, pesan = null) }
            runCatching {
                sumber.kirim(
                    Laporan(
                        judul = ringkasJudul(sekarang.judul),
                        lokasi = sekarang.lokasi.trim()
                    )
                )
            }.onSuccess {
                _uiState.value = FormLaporanUiState(pesan = "Laporan terkirim")
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        sedangMengirim = false,
                        pesan = err.message ?: "Gagal mengirim laporan"
                    )
                }
            }
        }
    }
}

data class SaranLaporan(
    val kategori: String,
    val gedung: String,
    val urgensi: String,
    val alasan: String = ""
)

interface AsistenLaporan {
    suspend fun sarankan(isi: String): Result<SaranLaporan>
}

class AsistenPalsu : AsistenLaporan {
    override suspend fun sarankan(isi: String): Result<SaranLaporan> {
        delay(1000)
        return Result.success(SaranLaporan("AC", "GKU 1", "Sedang", "data palsu"))
    }
}

sealed interface AsistenUiState {
    data object Kosong : AsistenUiState
    data object Memuat : AsistenUiState
    data class Saran(val isi: SaranLaporan) : AsistenUiState
    data class Gagal(val pesan: String) : AsistenUiState
}

class AsistenViewModel(
    private val asisten: AsistenLaporan
) : ViewModel() {

    private val _ui = MutableStateFlow<AsistenUiState>(AsistenUiState.Kosong)
    val ui: StateFlow<AsistenUiState> = _ui.asStateFlow()

    fun minta(deskripsi: String) {
        if (_ui.value == AsistenUiState.Memuat) return
        viewModelScope.launch {
            _ui.value = AsistenUiState.Memuat
            _ui.value = asisten.sarankan(deskripsi).fold(
                onSuccess = { AsistenUiState.Saran(it) },
                onFailure = { AsistenUiState.Gagal("Saran AI belum bisa dibuat. Isi form secara manual.") }
            )
        }
    }

    fun abaikan() {
        _ui.value = AsistenUiState.Kosong
    }
}
