package com.itera.pam.p9.laporkampus

import kotlin.math.pow

interface Pemberitahu {
    fun tampilkan(judul: String, isi: String)
}

class PemberitahuPalsu : Pemberitahu {
    val pesan = mutableListOf<String>()

    override fun tampilkan(judul: String, isi: String) {
        pesan.add("$judul: $isi")
    }
}

data class Koordinat(val lat: Double, val lon: Double)

interface PenyediaLokasi {
    suspend fun sekarang(): Koordinat?
}

class PenyediaLokasiPalsu(
    private val hasil: Koordinat? = Koordinat(1.2, 2.4)
) : PenyediaLokasi {
    override suspend fun sekarang(): Koordinat? = hasil
}

fun gedungTerdekat(posisi: Koordinat, gedung: Map<String, Koordinat>): String? =
    gedung.minByOrNull { (_, g) ->
        (g.lat - posisi.lat).pow(2) + (g.lon - posisi.lon).pow(2)
    }?.key
