package id.ac.itera.laporkampus

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import id.ac.itera.laporkampus.ai.AsistenGemini
import id.ac.itera.laporkampus.ai.AsistenLaporan
import id.ac.itera.laporkampus.ai.AsistenPalsu
import id.ac.itera.laporkampus.data.DriverFactory
import id.ac.itera.laporkampus.data.LaporanApi
import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.data.SumberLaporanJaringan
import id.ac.itera.laporkampus.data.SumberLaporanOffline
import id.ac.itera.laporkampus.data.buatClient
import id.ac.itera.laporkampus.db.LaporKampusDb
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.nav.RuteAsisten
import id.ac.itera.laporkampus.nav.RuteBeranda
import id.ac.itera.laporkampus.nav.RuteDetail
import id.ac.itera.laporkampus.nav.RuteForm
import id.ac.itera.laporkampus.nav.RuteProfil
import id.ac.itera.laporkampus.nav.TAB_UTAMA
import id.ac.itera.laporkampus.nav.apakahTabUtama
import id.ac.itera.laporkampus.nav.pindahTab
import id.ac.itera.laporkampus.ui.AsistenViewModel
import id.ac.itera.laporkampus.ui.DaftarScreen
import id.ac.itera.laporkampus.ui.DaftarViewModel
import id.ac.itera.laporkampus.ui.FormLaporanScreen
import id.ac.itera.laporkampus.ui.FormLaporanViewModel
import id.ac.itera.laporkampus.ui.LayarAsisten
import id.ac.itera.laporkampus.ui.LayarDetail

@Composable
@Preview
fun App(
    driverFactory: DriverFactory? = null,
    kunciGemini: String = "",
) {
    MaterialTheme {
        val nav = rememberNavController()
        val entry by nav.currentBackStackEntryAsState()
        val client = remember { buatClient() }
        val api = remember(client) { LaporanApi(client) }
        val sqlDriver = remember(driverFactory) { driverFactory?.createDriver() }
        val db = remember(sqlDriver) { sqlDriver?.let { LaporKampusDb(it) } }
        val sumber: Sumber<Laporan> = remember(api, db) {
            if (db != null) SumberLaporanOffline(api, db) else SumberLaporanJaringan(api)
        }
        val asisten: AsistenLaporan = remember(client, kunciGemini) {
            if (kunciGemini.isNotBlank()) AsistenGemini(client, kunciGemini) else AsistenPalsu()
        }
        DisposableEffect(client, sqlDriver) {
            onDispose {
                client.close()
                sqlDriver?.close()
            }
        }
        val daftarVm = viewModel { DaftarViewModel(sumber) }
        val formVm = viewModel { FormLaporanViewModel(sumber, db?.drafQueries) }
        val asistenVm = viewModel { AsistenViewModel(asisten) }

        Scaffold(
            bottomBar = {
                if (entry?.destination.apakahTabUtama()) {
                    NavigationBar {
                        TAB_UTAMA.forEach { tab ->
                            NavigationBarItem(
                                selected = entry?.destination?.hasRoute(tab.rute::class) == true,
                                onClick = { pindahTab(nav, tab.rute) },
                                icon = { Icon(tab.ikon, contentDescription = null) },
                                label = { Text(tab.label) },
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = nav,
                startDestination = RuteBeranda,
                modifier = Modifier.fillMaxSize().padding(innerPadding)
            ) {
                composable<RuteBeranda> {
                    DaftarScreen(
                        vm = daftarVm,
                        bukaDetail = { id -> nav.navigate(RuteDetail(id)) },
                        bukaForm = { nav.navigate(RuteForm) },
                    )
                }
                composable<RuteDetail> { detailEntry ->
                    val rute = detailEntry.toRoute<RuteDetail>()
                    LayarDetail(
                        id = rute.id,
                        kembali = { nav.popBackStack() },
                    )
                }
                composable<RuteForm> {
                    FormLaporanScreen(
                        vm = formVm,
                        onKembali = { nav.popBackStack() },
                        selesai = {
                            daftarVm.muat()
                            nav.popBackStack()
                        },
                    )
                }
                composable<RuteAsisten> {
                    LayarAsisten(
                        vm = asistenVm,
                        onPakaiSaran = { saran, deskripsiAsli ->
                            formVm.terapkanSaran(
                                judulSaran = "[${saran.urgensi}] ${saran.kategori}",
                                lokasiSaran = saran.gedung,
                                deskripsiAsli = deskripsiAsli,
                            )
                            nav.navigate(RuteForm)
                        },
                    )
                }
                composable<RuteProfil> {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Profil Pelapor", style = MaterialTheme.typography.headlineSmall)
                        Text("Ripaldy Saputra Lumbantoruan - 123140179")
                    }
                }
            }
        }
    }
}
