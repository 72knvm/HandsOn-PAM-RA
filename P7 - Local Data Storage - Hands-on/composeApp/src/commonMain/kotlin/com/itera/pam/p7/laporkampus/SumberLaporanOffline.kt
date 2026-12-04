package com.itera.pam.p7.laporkampus

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.itera.pam.p7.db.AppDatabase
import com.itera.pam.p7.db.Draf
import com.itera.pam.p7.db.Laporan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow

interface LaporanApi {
    suspend fun semua(): List<Laporan>
}

class SumberLaporanOffline(
    private val db: AppDatabase,
    private val api: LaporanApi
) {
    fun pantauSemua(): Flow<List<Laporan>> {
        return db.laporanQueries
            .semua()
            .asFlow()
            .mapToList(Dispatchers.Default)
    }

    suspend fun segarkan() {
        // Ambil dari API dulu sebelum transaksi hapus + simpan agar cache lama aman saat offline.
        val dariJaringan = api.semua()
        db.transaction {
            db.laporanQueries.hapusSemua()
            dariJaringan.forEach { item ->
                db.laporanQueries.simpan(
                    id = item.id,
                    judul = item.judul,
                    lokasi = item.lokasi,
                    deskripsi = item.deskripsi,
                    status = item.status,
                    petugas = item.petugas
                )
            }
        }
    }

    fun pantauDraf(): Flow<Draf?> {
        return db.drafQueries
            .ambil()
            .asFlow()
            .mapToOneOrNull(Dispatchers.Default)
    }

    fun simpanDraf(judul: String, lokasi: String, deskripsi: String) {
        db.drafQueries.simpan(judul, lokasi, deskripsi)
    }

    fun hapusDraf() {
        db.drafQueries.hapus()
    }
}
