package id.ac.itera.laporkampus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.nav.RuteAsisten
import id.ac.itera.laporkampus.nav.RuteBeranda
import id.ac.itera.laporkampus.nav.RuteDetail
import id.ac.itera.laporkampus.nav.RuteForm
import id.ac.itera.laporkampus.nav.RuteProfil
import id.ac.itera.laporkampus.nav.TAB_UTAMA
import id.ac.itera.laporkampus.nav.apakahTabUtama
import id.ac.itera.laporkampus.nav.pindahTab
import id.ac.itera.laporkampus.ui.FormLaporanScreen
import id.ac.itera.laporkampus.ui.LayarUtama

@Composable
@Preview
fun App() {
    MaterialTheme {
        val nav = rememberNavController()
        val entry by nav.currentBackStackEntryAsState()
        val daftar by PenyimpananLaporan.daftar.collectAsState()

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
                    Column {
                        Row(
                            modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(onClick = { nav.navigate(RuteForm) }) {
                                Text("+ Buat Laporan")
                            }
                            OutlinedButton(onClick = { nav.navigate(RuteDetail(7)) }) {
                                Text("Uji Detail #7")
                            }
                        }
                        LayarUtama(
                            semua = daftar,
                            onPilihLaporan = { id -> nav.navigate(RuteDetail(id)) }
                        )
                    }
                }
                composable<RuteDetail> { detailEntry ->
                    val rute = detailEntry.toRoute<RuteDetail>()
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Detail Laporan #${rute.id}", style = MaterialTheme.typography.headlineSmall)
                        Button(onClick = { nav.popBackStack() }) {
                            Text("Kembali")
                        }
                    }
                }
                composable<RuteForm> {
                    FormLaporanScreen(
                        onKembali = { nav.popBackStack() },
                        selesai = { nav.popBackStack() },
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
