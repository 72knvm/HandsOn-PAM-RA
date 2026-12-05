package com.itera.pam.p11.laporkampus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FormLaporanUiStateTest {

    @Test
    fun formKosongTidakBisaDikirim() {
        val state = FormLaporanUiState()
        val hasil = state.bisaKirim
        assertFalse(hasil)
    }

    @Test
    fun judulHanyaSpasiTidakBisaDikirim() {
        val state = FormLaporanUiState(judul = "   ", lokasi = "GKU 1 R201")
        assertFalse(state.bisaKirim)
    }

    @Test
    fun judulDanLokasiTerisiBisaDikirim() {
        val state = FormLaporanUiState(judul = "AC mati", lokasi = "GKU 1 R201")
        assertTrue(state.bisaKirim)
    }

    @Test
    fun sedangMengirimTidakBisaDikirimLagi() {
        val state = FormLaporanUiState(
            judul = "AC mati",
            lokasi = "GKU 1 R201",
            sedangMengirim = true
        )
        assertFalse(state.bisaKirim)
    }

    @Test
    fun judulLebihDari40KarakterDipotong() {
        val input = "AC ruang kelas GKU 1 lantai 2 bocor parah sekali sampai banjir"
        val hasil = ringkasJudul(input)
        assertEquals(40, hasil.length)
        assertEquals("AC ruang kelas GKU 1 lantai 2 bocor para", hasil)
    }
}
