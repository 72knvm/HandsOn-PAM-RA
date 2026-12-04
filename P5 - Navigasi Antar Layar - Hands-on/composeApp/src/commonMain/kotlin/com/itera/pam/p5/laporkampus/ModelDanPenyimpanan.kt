package com.itera.pam.p5.laporkampus

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class StatusLaporan {
    Baru,
    Diproses,
    Selesai
}

data class Laporan(
    val id: Int,
    val judul: String,
    val lokasi: String,
    val deskripsi: String,
    val status: StatusLaporan = StatusLaporan.Baru
)

object PenyimpananLaporan {
    private val _daftar = MutableStateFlow(
        listOf(
            Laporan(7, "Proyektor Ruang E101 Mati", "Gedung E", "Tidak mau menyala saat kuliah pagi", StatusLaporan.Baru),
            Laporan(6, "AC Labtek 3 Bocor", "Labtek 3", "Air menetes ke meja depan", StatusLaporan.Diproses),
            Laporan(5, "Lampu Koridor Redup", "GKU 1", "Lampu lantai 2 berkedip", StatusLaporan.Selesai)
        )
    )
    val daftar: StateFlow<List<Laporan>> = _daftar.asStateFlow()

    fun tambah(judul: String, lokasi: String, deskripsi: String) {
        _daftar.update { current ->
            val nextId = (current.maxOfOrNull { it.id } ?: 0) + 1
            listOf(Laporan(nextId, judul, lokasi, deskripsi)) + current
        }
    }

    fun ubahStatus(id: Int, statusBaru: StatusLaporan) {
        _daftar.update { current ->
            current.map { if (it.id == id) it.copy(status = statusBaru) else it }
        }
    }
}
