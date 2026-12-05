package com.itera.pam.p11.laporkampus

import kotlinx.coroutines.test.runTest
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.koin.test.KoinTest
import org.koin.test.get
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

val modulUji = module {
    single<Sumber<Laporan>> { SumberUji() }
    single<AsistenLaporan> { AsistenGagal() }
}

class ModulAplikasiTest : KoinTest {

    @BeforeTest
    fun mulai() {
        startKoin { modules(uiModule, modulUji) }
    }

    @AfterTest
    fun selesai() {
        stopKoin()
    }

    @Test
    fun formViewModelDirakitKoin() {
        val vm = get<FormLaporanViewModel>()
        assertFalse(vm.uiState.value.bisaKirim)
    }

    @Test
    fun asistenViewModelDirakitKoin() {
        val vm = get<AsistenViewModel>()
        assertFalse(vm.ui.value is AsistenUiState.Saran)
    }

    @Test
    fun sumberLaporanPalsuMenyimpanLaporanBaru() = runTest {
        val sumber = SumberLaporanPalsu()
        val awal = sumber.semua().size

        val tersimpan = sumber.kirim(Laporan(judul = "Proyektor mati", lokasi = "GKU 2"))

        assertEquals(awal + 1, tersimpan.id)
        assertEquals(awal + 1, sumber.semua().size)
    }
}
