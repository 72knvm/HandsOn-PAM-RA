package com.itera.pam.p11.laporkampus

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val dataModule = module {
    single<Sumber<Laporan>> { SumberLaporanPalsu() }
    single<AsistenLaporan> { AsistenPalsu() }
}

val uiModule = module {
    viewModel { FormLaporanViewModel(get()) }
    viewModel { AsistenViewModel(get()) }
}
