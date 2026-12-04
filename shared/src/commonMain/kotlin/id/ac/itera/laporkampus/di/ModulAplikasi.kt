package id.ac.itera.laporkampus.di

import id.ac.itera.laporkampus.ai.AsistenGemini
import id.ac.itera.laporkampus.ai.AsistenLaporan
import id.ac.itera.laporkampus.ai.AsistenPalsu
import id.ac.itera.laporkampus.data.DriverFactory
import id.ac.itera.laporkampus.data.LaporanApi
import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.data.SumberLaporanJaringan
import id.ac.itera.laporkampus.data.SumberLaporanOffline
import id.ac.itera.laporkampus.data.buatClient
import id.ac.itera.laporkampus.db.DrafQueries
import id.ac.itera.laporkampus.db.LaporKampusDb
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.ui.AsistenViewModel
import id.ac.itera.laporkampus.ui.DaftarViewModel
import id.ac.itera.laporkampus.ui.DetailViewModel
import id.ac.itera.laporkampus.ui.FormLaporanViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val dataModule: Module = buatDataModule()

fun buatDataModule(
    driverFactory: DriverFactory? = null,
    kunciGemini: String = "",
): Module = module {
    single { buatClient() }
    single { LaporanApi(get()) }
    val db: LaporKampusDb? = driverFactory?.let { LaporKampusDb(it.createDriver()) }
    if (db != null) {
        single { db }
        single<DrafQueries> { db.drafQueries }
    }
    single<Sumber<Laporan>> {
        if (db != null) SumberLaporanOffline(get(), db) else SumberLaporanJaringan(get())
    }
    single<AsistenLaporan> {
        if (kunciGemini.isNotBlank()) AsistenGemini(get(), kunciGemini) else AsistenPalsu()
    }
}

val uiModule: Module = module {
    viewModel { DaftarViewModel(get()) }
    viewModel { FormLaporanViewModel(get(), getOrNull()) }
    viewModel { AsistenViewModel(get()) }
    viewModel { (id: Int) -> DetailViewModel(id) }
}
