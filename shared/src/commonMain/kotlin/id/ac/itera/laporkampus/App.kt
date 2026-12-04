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
import id.ac.itera.laporkampus.data.LaporanApi
import id.ac.itera.laporkampus.data.SumberLaporanJaringan
import id.ac.itera.laporkampus.data.buatClient
import id.ac.itera.laporkampus.nav.RuteAsisten
import id.ac.itera.laporkampus.nav.RuteBeranda
import id.ac.itera.laporkampus.nav.RuteDetail
import id.ac.itera.laporkampus.nav.RuteForm
import id.ac.itera.laporkampus.nav.RuteProfil
import id.ac.itera.laporkampus.nav.TAB_UTAMA
import id.ac.itera.laporkampus.nav.apakahTabUtama
import id.ac.itera.laporkampus.nav.pindahTab
import id.ac.itera.laporkampus.ui.DaftarScreen
import id.ac.itera.laporkampus.ui.DaftarViewModel
import id.ac.itera.laporkampus.ui.FormLaporanScreen
import id.ac.itera.laporkampus.ui.FormLaporanViewModel
import id.ac.itera.laporkampus.ui.LayarDetail

@Composable
@Preview
fun App() {
    MaterialTheme {
        val nav = rememberNavController()
        val entry by nav.currentBackStackEntryAsState()
        val client = remember { buatClient() }
        val sumberJaringan = remember(client) { SumberLaporanJaringan(LaporanApi(client)) }
        DisposableEffect(client) {
            onDispose { client.close() }
        }
        val daftarVm = viewModel { DaftarViewModel(sumberJaringan) }
        val formVm = viewModel { FormLaporanViewModel(sumberJaringan) }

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
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Asisten AI LaporKampus", style = MaterialTheme.typography.headlineSmall)
                        Text("Halaman asisten AI untuk pertemuan 9.")
                    }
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
